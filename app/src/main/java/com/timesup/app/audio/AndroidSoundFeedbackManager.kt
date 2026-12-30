package com.timesup.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.timesup.app.R
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Low-latency [SoundPool] and [Vibrator] feedback implementation for Time's Up!.
 * Honors [setEnabled] for both sound effects and haptic pulses.
 */
class AndroidSoundFeedbackManager(
    context: Context,
) : SoundFeedbackManager {

    private val appContext = context.applicationContext

    @Volatile
    private var enabled: Boolean = true

    private val released = AtomicBoolean(false)
    private val loadedSoundIds = ConcurrentHashMap.newKeySet<Int>()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
        .apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0 && !released.get()) {
                    loadedSoundIds.add(sampleId)
                }
            }
        }

    private val vibrator: Vibrator? = resolveVibrator(appContext)

    private val guessedSoundId: Int = soundPool.load(appContext, R.raw.sfx_guessed, 1)
    private val passedSoundId: Int = soundPool.load(appContext, R.raw.sfx_passed, 1)
    private val tickSoundId: Int = soundPool.load(appContext, R.raw.sfx_tick, 1)
    private val buzzerSoundId: Int = soundPool.load(appContext, R.raw.sfx_buzzer, 1)
    private val roundWinSoundId: Int = soundPool.load(appContext, R.raw.sfx_round_win, 1)
    private val victorySoundId: Int = soundPool.load(appContext, R.raw.sfx_victory, 1)

    override fun onGuessed() {
        playSound(guessedSoundId)
        vibrateOneShot(durationMs = 25L, amplitude = 160)
    }

    override fun onPassed() {
        playSound(passedSoundId)
        vibrateOneShot(durationMs = 15L, amplitude = 90)
    }

    override fun onCountdownTick() {
        playSound(tickSoundId)
        vibrateOneShot(durationMs = 12L, amplitude = 80)
    }

    override fun onTimeUp() {
        playSound(buzzerSoundId)
        vibrateWaveform(
            timings = TIME_UP_TIMINGS,
            amplitudes = TIME_UP_AMPLITUDES,
        )
    }

    override fun onRoundComplete() {
        playSound(roundWinSoundId)
        vibrateWaveform(
            timings = ROUND_COMPLETE_TIMINGS,
            amplitudes = ROUND_COMPLETE_AMPLITUDES,
        )
    }

    override fun onVictory() {
        playSound(victorySoundId)
        vibrateWaveform(
            timings = VICTORY_TIMINGS,
            amplitudes = VICTORY_AMPLITUDES,
        )
    }

    override fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    override fun release() {
        if (released.compareAndSet(false, true)) {
            loadedSoundIds.clear()
            runCatching {
                soundPool.release()
            }
        }
    }

    private fun playSound(soundId: Int) {
        if (!enabled || released.get() || !loadedSoundIds.contains(soundId)) return
        runCatching {
            soundPool.play(soundId, 1.0f, 1.0f, /* priority = */ 1, /* loop = */ 0, /* rate = */ 1.0f)
        }
    }

    private fun vibrateOneShot(durationMs: Long, amplitude: Int) {
        if (!enabled || released.get()) return
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            val effectiveAmplitude = if (vib.hasAmplitudeControl()) {
                amplitude
            } else {
                VibrationEffect.DEFAULT_AMPLITUDE
            }
            vib.vibrate(VibrationEffect.createOneShot(durationMs, effectiveAmplitude))
        }
    }

    private fun vibrateWaveform(timings: LongArray, amplitudes: IntArray) {
        if (!enabled || released.get()) return
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            val effect = if (vib.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(timings, amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(timings, -1)
            }
            vib.vibrate(effect)
        }
    }

    private companion object {
        const val MAX_STREAMS = 4

        val TIME_UP_TIMINGS = longArrayOf(0L, 120L, 60L, 160L)
        val TIME_UP_AMPLITUDES = intArrayOf(0, 220, 0, 255)

        val ROUND_COMPLETE_TIMINGS = longArrayOf(0L, 35L, 50L, 55L)
        val ROUND_COMPLETE_AMPLITUDES = intArrayOf(0, 150, 0, 200)

        val VICTORY_TIMINGS = longArrayOf(0L, 45L, 45L, 45L, 45L, 85L)
        val VICTORY_AMPLITUDES = intArrayOf(0, 150, 0, 190, 0, 240)

        fun resolveVibrator(context: Context): Vibrator? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                    ?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
    }
}
