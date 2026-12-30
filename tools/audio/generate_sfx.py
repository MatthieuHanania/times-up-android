"""Deterministic offline synthesizer for Time's Up! game sound effects.

Generates six mono, 22050 Hz, 16-bit signed PCM WAV files into
``app/src/main/res/raw/`` using only the Python 3.12 standard library.
"""

from __future__ import annotations

import math
import struct
import wave
from pathlib import Path
from typing import Sequence

SAMPLE_RATE = 22050
MAX_INT16 = 32767
TARGET_MAX_PEAK = 0.85

REPO_ROOT = Path(__file__).resolve().parents[2]
OUTPUT_DIR = REPO_ROOT / "app" / "src" / "main" / "res" / "raw"


def _cosine_fade(samples: list[float], fade_in_ms: float, fade_out_ms: float) -> list[float]:
    n = len(samples)
    if n == 0:
        return samples
    in_len = min(n, int(SAMPLE_RATE * fade_in_ms / 1000.0))
    out_len = min(n, int(SAMPLE_RATE * fade_out_ms / 1000.0))
    for i in range(in_len):
        t = i / max(1, in_len - 1) if in_len > 1 else 1.0
        samples[i] *= 0.5 * (1.0 - math.cos(math.pi * t))
    for i in range(out_len):
        t = i / max(1, out_len - 1) if out_len > 1 else 1.0
        samples[n - 1 - i] *= 0.5 * (1.0 - math.cos(math.pi * t))
    return samples


def _normalize(samples: list[float], target_peak: float) -> list[float]:
    peak = max((abs(s) for s in samples), default=0.0)
    clamped_target = min(target_peak, TARGET_MAX_PEAK)
    if peak <= 1e-9:
        return samples
    scale = clamped_target / peak
    return [s * scale for s in samples]


def _write_wav(filename: str, samples: Sequence[float]) -> Path:
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    path = OUTPUT_DIR / filename
    pcm_frames = bytearray()
    for s in samples:
        clamped = max(-1.0, min(1.0, s))
        pcm_frames.extend(struct.pack("<h", int(round(clamped * MAX_INT16))))

    with wave.open(str(path), "wb") as wav_file:
        wav_file.setnchannels(1)
        wav_file.setsampwidth(2)
        wav_file.setframerate(SAMPLE_RATE)
        wav_file.writeframes(bytes(pcm_frames))
    return path


def _mix_tone_into(
    buffer: list[float],
    start_s: float,
    duration_s: float,
    freq_hz: float,
    amplitude: float,
    decay_rate: float,
    attack_ms: float = 4.0,
    release_ms: float = 18.0,
    harmonics: Sequence[tuple[float, float]] = ((1.0, 1.0),),
) -> None:
    start_idx = int(round(start_s * SAMPLE_RATE))
    length = int(round(duration_s * SAMPLE_RATE))
    attack_n = max(1, int(round(attack_ms * SAMPLE_RATE / 1000.0)))
    release_n = max(1, int(round(release_ms * SAMPLE_RATE / 1000.0)))

    for i in range(length):
        idx = start_idx + i
        if idx >= len(buffer):
            break
        t = i / SAMPLE_RATE
        env = math.exp(-decay_rate * t)
        if i < attack_n:
            env *= 0.5 * (1.0 - math.cos(math.pi * i / attack_n))
        rem = length - 1 - i
        if rem < release_n:
            env *= 0.5 * (1.0 - math.cos(math.pi * rem / release_n))

        val = 0.0
        for mult, weight in harmonics:
            val += weight * math.sin(2.0 * math.pi * freq_hz * mult * t)
        buffer[idx] += amplitude * env * val


def synth_guessed() -> list[float]:
    """~180 ms bright ascending 2-note chime (E5 -> A5)."""
    total = int(round(0.180 * SAMPLE_RATE))
    buf = [0.0] * total
    harmonics = ((1.0, 1.0), (2.0, 0.30), (3.0, 0.08))
    _mix_tone_into(
        buf,
        start_s=0.0,
        duration_s=0.095,
        freq_hz=659.25,  # E5
        amplitude=0.85,
        decay_rate=16.0,
        attack_ms=3.0,
        release_ms=20.0,
        harmonics=harmonics,
    )
    _mix_tone_into(
        buf,
        start_s=0.060,
        duration_s=0.120,
        freq_hz=880.00,  # A5
        amplitude=1.0,
        decay_rate=13.0,
        attack_ms=3.0,
        release_ms=30.0,
        harmonics=harmonics,
    )
    return _normalize(_cosine_fade(buf, 2.0, 10.0), target_peak=0.78)


def synth_passed() -> list[float]:
    """~140 ms soft downward whoosh/pop pitch sweep."""
    total = int(round(0.140 * SAMPLE_RATE))
    buf = [0.0] * total
    phase = 0.0
    start_freq = 470.0
    end_freq = 165.0
    for i in range(total):
        u = i / max(1, total - 1)
        freq = start_freq * ((end_freq / start_freq) ** (u ** 0.85))
        phase += 2.0 * math.pi * freq / SAMPLE_RATE
        # Blend fundamental with a gentle second harmonic for a soft pop character.
        tone = math.sin(phase) + 0.18 * math.sin(2.0 * phase) * (1.0 - u)
        env = math.sin(math.pi * (u ** 0.55)) * math.exp(-2.8 * u)
        buf[i] = tone * env
    return _normalize(_cosine_fade(buf, 4.0, 16.0), target_peak=0.68)


def synth_tick() -> list[float]:
    """~55 ms crisp woodblock tick for the final 5-second countdown."""
    total = int(round(0.055 * SAMPLE_RATE))
    buf = [0.0] * total
    for i in range(total):
        t = i / SAMPLE_RATE
        body = math.sin(2.0 * math.pi * 1160.0 * t) * math.exp(-95.0 * t)
        click = 0.55 * math.sin(2.0 * math.pi * 1980.0 * t) * math.exp(-150.0 * t)
        sub = 0.25 * math.sin(2.0 * math.pi * 740.0 * t) * math.exp(-80.0 * t)
        buf[i] = body + click + sub
    return _normalize(_cosine_fade(buf, 1.0, 8.0), target_peak=0.65)


def synth_buzzer() -> list[float]:
    """~420 ms friendly game-show double-tone buzzer."""
    total = int(round(0.420 * SAMPLE_RATE))
    buf = [0.0] * total
    pulses = (
        (0.000, 0.175),
        (0.215, 0.205),
    )
    for start_s, dur_s in pulses:
        start_idx = int(round(start_s * SAMPLE_RATE))
        length = int(round(dur_s * SAMPLE_RATE))
        phase_a = 0.0
        phase_b = 0.0
        attack_n = int(round(0.008 * SAMPLE_RATE))
        release_n = int(round(0.025 * SAMPLE_RATE))
        for i in range(length):
            idx = start_idx + i
            if idx >= total:
                break
            t = i / SAMPLE_RATE
            vibrato = 1.0 + 0.012 * math.sin(2.0 * math.pi * 24.0 * t)
            freq_a = 220.0 * vibrato
            freq_b = 277.18 * vibrato  # C#4 warm interval
            phase_a += 2.0 * math.pi * freq_a / SAMPLE_RATE
            phase_b += 2.0 * math.pi * freq_b / SAMPLE_RATE

            raw = (
                0.65 * math.sin(phase_a)
                + 0.28 * math.sin(3.0 * phase_a)
                + 0.12 * math.sin(5.0 * phase_a)
                + 0.50 * math.sin(phase_b)
                + 0.20 * math.sin(3.0 * phase_b)
            )
            env = 1.0
            if i < attack_n:
                env *= 0.5 * (1.0 - math.cos(math.pi * i / max(1, attack_n)))
            rem = length - 1 - i
            if rem < release_n:
                env *= 0.5 * (1.0 - math.cos(math.pi * rem / max(1, release_n)))
            buf[idx] += raw * env
    return _normalize(_cosine_fade(buf, 3.0, 15.0), target_peak=0.74)


def synth_round_win() -> list[float]:
    """~380 ms triumphant 3-note ascending arpeggio (C5 -> E5 -> G5)."""
    total = int(round(0.380 * SAMPLE_RATE))
    buf = [0.0] * total
    harmonics = ((1.0, 1.0), (2.0, 0.26), (3.0, 0.07))
    notes = (
        (0.000, 0.180, 523.25, 0.85, 9.5),  # C5
        (0.090, 0.200, 659.25, 0.92, 9.0),  # E5
        (0.180, 0.200, 783.99, 1.00, 7.5),  # G5
    )
    for start_s, dur_s, freq, amp, decay in notes:
        _mix_tone_into(
            buf,
            start_s=start_s,
            duration_s=dur_s,
            freq_hz=freq,
            amplitude=amp,
            decay_rate=decay,
            attack_ms=4.0,
            release_ms=35.0,
            harmonics=harmonics,
        )
    return _normalize(_cosine_fade(buf, 3.0, 18.0), target_peak=0.80)


def synth_victory() -> list[float]:
    """~650 ms celebratory 4-note major fanfare chord (C5 -> E5 -> G5 -> C6)."""
    total = int(round(0.650 * SAMPLE_RATE))
    buf = [0.0] * total
    lead_harmonics = ((1.0, 1.0), (2.0, 0.30), (3.0, 0.10))
    pad_harmonics = ((1.0, 1.0), (2.0, 0.18))
    notes = (
        (0.000, 0.650, 523.25, 0.62, 4.2, lead_harmonics),  # C5
        (0.105, 0.545, 659.25, 0.68, 4.3, lead_harmonics),  # E5
        (0.210, 0.440, 783.99, 0.74, 4.4, lead_harmonics),  # G5
        (0.315, 0.335, 1046.50, 0.90, 4.8, lead_harmonics), # C6
        (0.315, 0.335, 261.63, 0.32, 4.5, pad_harmonics),   # C4 warm bass tail
    )
    for start_s, dur_s, freq, amp, decay, harmonics in notes:
        _mix_tone_into(
            buf,
            start_s=start_s,
            duration_s=dur_s,
            freq_hz=freq,
            amplitude=amp,
            decay_rate=decay,
            attack_ms=5.0,
            release_ms=55.0,
            harmonics=harmonics,
        )
    return _normalize(_cosine_fade(buf, 4.0, 28.0), target_peak=0.82)


def generate_all() -> list[Path]:
    assets = (
        ("sfx_guessed.wav", synth_guessed()),
        ("sfx_passed.wav", synth_passed()),
        ("sfx_tick.wav", synth_tick()),
        ("sfx_buzzer.wav", synth_buzzer()),
        ("sfx_round_win.wav", synth_round_win()),
        ("sfx_victory.wav", synth_victory()),
    )
    written: list[Path] = []
    for filename, samples in assets:
        written.append(_write_wav(filename, samples))
    return written


def main() -> None:
    paths = generate_all()
    total_bytes = 0
    for path in paths:
        size = path.stat().st_size
        total_bytes += size
        duration_ms = ((size - 44) / 2.0) / SAMPLE_RATE * 1000.0
        print(f"{path.name}: {size} bytes ({duration_ms:.1f} ms)")
    print(f"Total: {total_bytes} bytes ({total_bytes / 1024.0:.2f} KB)")


if __name__ == "__main__":
    main()
