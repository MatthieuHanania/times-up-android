#!/usr/bin/env python3
"""Deterministic curated French word bank builder for Time's Up!.

Uses Python 3.12 standard library only. Reads UTF-8 seed files from
tools/wordbank/seeds/*.txt, normalizes, deduplicates (case- and
accent-insensitively), filters unplayable entries, and writes
app/src/main/assets/words_fr.json with sequential IDs w_0001..w_NNNN.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import random
import re
import statistics
import sys
import unicodedata
from dataclasses import dataclass
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
DEFAULT_SEEDS_DIR = Path(__file__).resolve().parent / "seeds"
DEFAULT_OUTPUT_PATH = REPO_ROOT / "app" / "src" / "main" / "assets" / "words_fr.json"

MIN_WORDS_REQUIRED = 1800
MIN_TEXT_LEN = 2
MAX_TEXT_LEN = 32
SAMPLE_SEED = 20261230
SAMPLE_SIZE = 30

# Keep in sync with WordBankIntegrityTest.kt
PROFANITY_BLOCKLIST = frozenset({
    "baise", "baiser", "bite", "bites", "bordel", "branler", "branlette",
    "chatte", "chier", "chiotte", "con", "conne", "connard", "connasse",
    "couille", "couilles", "cul", "encule", "enculer", "fdp", "foutre",
    "merde", "nique", "niquer", "pd", "pede", "petasse", "putain", "pute",
    "salope", "salopard", "suce", "sucer", "taffiole", "zob",
})

# Harmless French expressions whose split tokens happen to match the blocklist.
SAFE_NORMALIZED_PHRASES = frozenset({
    "chili con carne",
    "pique-nique",
})

# Abstract / bureaucratic terms that are miserable to mime in Round 3.
ABSTRACT_BLOCKLIST = frozenset({
    "administratif", "administration", "ambiguite", "bureaucratie", "conjoncture",
    "contingence", "correlation", "democratie", "deontologie", "economie",
    "epistemologie", "fiscalite", "gouvernance", "hegemonie", "ideologie",
    "infrastructure", "jurisprudence", "legislatif", "macroeconomie", "methodologie",
    "ontologie", "paradigme", "pragmatisme", "reglementation", "rentabilite",
    "subsidiarite", "transcendance",
})

WHITESPACE_RE = re.compile(r"\s+")
TOKEN_SPLIT_RE = re.compile(r"[\W_]+", re.UNICODE)
ID_RE = re.compile(r"^w_\d{4,}$")


@dataclass(frozen=True)
class SeedEntry:
    text: str
    norm_key: str
    source: str


def normalize_display(raw: str) -> str:
    """Normalize display text to NFC, ASCII apostrophe, trimmed, single spaces."""
    cleaned = raw.replace("\u2019", "'").replace("\u2018", "'")
    cleaned = unicodedata.normalize("NFC", cleaned)
    cleaned = WHITESPACE_RE.sub(" ", cleaned).strip()
    return cleaned


def normalize_key(text: str) -> str:
    """Ligature-, accent-, and case-insensitive key for deduplication and sorting."""
    folded = (
        text.replace("\u0153", "oe")
        .replace("\u0152", "oe")
        .replace("\u00e6", "ae")
        .replace("\u00c6", "ae")
    )
    nfd = unicodedata.normalize("NFD", folded)
    stripped = "".join(ch for ch in nfd if unicodedata.category(ch) != "Mn")
    return WHITESPACE_RE.sub(" ", stripped.casefold()).strip()


def has_control_char(text: str) -> bool:
    return any(unicodedata.category(ch).startswith("C") for ch in text)


def validate_candidate(text: str, norm_key: str) -> str | None:
    """Return a rejection reason string, or None if the entry is valid."""
    if len(text) < MIN_TEXT_LEN:
        return f"too_short ({len(text)})"
    if len(text) > MAX_TEXT_LEN:
        return f"too_long ({len(text)})"
    if has_control_char(text):
        return "control_char"
    tokens = [tok for tok in TOKEN_SPLIT_RE.split(norm_key) if tok]
    if not tokens:
        return "empty_tokens"
    if norm_key not in SAFE_NORMALIZED_PHRASES:
        for tok in tokens:
            if tok in PROFANITY_BLOCKLIST:
                return f"profanity ({tok})"
    if norm_key in ABSTRACT_BLOCKLIST or any(tok in ABSTRACT_BLOCKLIST for tok in tokens):
        return "abstract_term"
    return None


def load_seed_files(seeds_dir: Path) -> tuple[list[SeedEntry], dict[str, int], list[tuple[str, str, str]]]:
    """Load, filter, and deduplicate entries from *.txt seed files."""
    if not seeds_dir.is_dir():
        raise FileNotFoundError(f"Seeds directory not found: {seeds_dir}")

    seed_files = sorted(seeds_dir.glob("*.txt"))
    if not seed_files:
        raise FileNotFoundError(f"No .txt seed files found in {seeds_dir}")

    seen: dict[str, SeedEntry] = {}
    per_seed_kept: dict[str, int] = {}
    dropped: list[tuple[str, str, str]] = []

    for seed_file in seed_files:
        kept_count = 0
        raw_lines = seed_file.read_text(encoding="utf-8").splitlines()
        for raw_line in raw_lines:
            stripped = raw_line.strip()
            if not stripped or stripped.startswith("#"):
                continue
            text = normalize_display(stripped)
            key = normalize_key(text)
            reason = validate_candidate(text, key)
            if reason is not None:
                dropped.append((seed_file.name, text, reason))
                continue
            if key in seen:
                dropped.append((seed_file.name, text, f"duplicate_of ({seen[key].source}: {seen[key].text})"))
                continue
            seen[key] = SeedEntry(text=text, norm_key=key, source=seed_file.name)
            kept_count += 1
        per_seed_kept[seed_file.name] = kept_count

    entries = sorted(seen.values(), key=lambda e: (e.norm_key, e.text))
    return entries, per_seed_kept, dropped


def write_word_bank(entries: list[SeedEntry], output_path: Path) -> str:
    """Write deterministic formatted JSON array and return its SHA-256 hex digest."""
    output_path.parent.mkdir(parents=True, exist_ok=True)
    lines = ["["]
    total = len(entries)
    for idx, entry in enumerate(entries, start=1):
        comma = "," if idx < total else ""
        item = {"id": f"w_{idx:04d}", "text": entry.text}
        serialized = json.dumps(item, ensure_ascii=False)
        lines.append(f"  {serialized}{comma}")
    lines.append("]")
    payload = "\n".join(lines) + "\n"
    output_path.write_text(payload, encoding="utf-8", newline="\n")
    return hashlib.sha256(payload.encode("utf-8")).hexdigest()


def verify_output_file(output_path: Path) -> list[dict[str, str]]:
    """Validate the generated JSON file strictly against app invariants."""
    raw = output_path.read_text(encoding="utf-8")
    data = json.loads(raw)
    if not isinstance(data, list):
        raise ValueError("Expected top-level JSON array")
    if len(data) < MIN_WORDS_REQUIRED:
        raise ValueError(f"Word bank has {len(data)} entries; minimum required is {MIN_WORDS_REQUIRED}")

    seen_ids: set[str] = set()
    seen_keys: dict[str, str] = {}
    for idx, item in enumerate(data, start=1):
        if not isinstance(item, dict) or set(item.keys()) != {"id", "text"}:
            raise ValueError(f"Item #{idx} has invalid schema: {item!r}")
        card_id = item["id"]
        text = item["text"]
        if not isinstance(card_id, str) or not isinstance(text, str):
            raise ValueError(f"Item #{idx} has non-string values: {item!r}")
        expected_id = f"w_{idx:04d}"
        if not ID_RE.match(card_id) or card_id != expected_id:
            raise ValueError(f"Item #{idx} has bad ID {card_id!r}, expected {expected_id!r}")
        if card_id in seen_ids:
            raise ValueError(f"Duplicate ID: {card_id}")
        seen_ids.add(card_id)

        if text != normalize_display(text):
            raise ValueError(f"{card_id}: non-normalized text {text!r}")
        key = normalize_key(text)
        reason = validate_candidate(text, key)
        if reason is not None:
            raise ValueError(f"{card_id} ({text!r}): failed validation ({reason})")
        if key in seen_keys:
            raise ValueError(f"{card_id} ({text!r}): duplicate normalized text of {seen_keys[key]!r}")
        seen_keys[key] = text

    return data


def print_report(
    output_path: Path,
    sha256_hex: str,
    data: list[dict[str, str]],
    per_seed_kept: dict[str, int],
    dropped: list[tuple[str, str, str]],
    show_dropped: bool,
) -> None:
    lengths = [len(item["text"]) for item in data]
    min_len = min(lengths)
    med_len = statistics.median(lengths)
    max_len = max(lengths)

    print(f"Word bank built: {output_path}")
    print(f"Total unique cards: {len(data)}")
    print(f"SHA-256: {sha256_hex}")
    print(f"Length stats: min={min_len}, median={med_len:g}, max={max_len}")
    print("\nPer-seed kept counts:")
    for seed_name, count in per_seed_kept.items():
        print(f"  - {seed_name}: {count}")

    dups = [d for d in dropped if d[2].startswith("duplicate_of")]
    other_drops = [d for d in dropped if not d[2].startswith("duplicate_of")]
    print(f"\nDropped entries: {len(dropped)} total ({len(dups)} duplicates, {len(other_drops)} validation rejections)")
    if other_drops:
        print("Validation rejections (fix in seed files):")
        for seed_name, text, reason in other_drops[:40]:
            print(f"  [{seed_name}] {text!r} -> {reason}")
        if len(other_drops) > 40:
            print(f"  ... and {len(other_drops) - 40} more")
    if show_dropped and dups:
        print("Duplicates dropped:")
        for seed_name, text, reason in dups[:60]:
            print(f"  [{seed_name}] {text!r} -> {reason}")
        if len(dups) > 60:
            print(f"  ... and {len(dups) - 60} more")

    rng = random.Random(SAMPLE_SEED)
    sample = rng.sample(data, k=min(SAMPLE_SIZE, len(data)))
    print(f"\nSeeded random sample ({len(sample)} words, seed={SAMPLE_SEED}):")
    for idx, item in enumerate(sample, start=1):
        print(f"  {idx:02d}. {item['id']} — {item['text']}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Build curated French Time's Up! word bank JSON.")
    parser.add_argument("--seeds-dir", type=Path, default=DEFAULT_SEEDS_DIR)
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT_PATH)
    parser.add_argument("--verify", action="store_true", help="Run strict validation and print quality audit report.")
    parser.add_argument("--show-dropped", action="store_true", help="Print dropped duplicate entries.")
    args = parser.parse_args()

    # Ensure clean UTF-8 output on Windows consoles
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")

    entries, per_seed_kept, dropped = load_seed_files(args.seeds_dir)
    sha256_hex = write_word_bank(entries, args.output)

    if args.verify:
        data = verify_output_file(args.output)
        print_report(args.output, sha256_hex, data, per_seed_kept, dropped, args.show_dropped)
        non_dup_drops = [d for d in dropped if not d[2].startswith("duplicate_of")]
        if non_dup_drops:
            print("\nWARNING: Validation rejections were found in seed files above.")
    else:
        print(f"Wrote {len(entries)} cards to {args.output} (SHA-256: {sha256_hex})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
