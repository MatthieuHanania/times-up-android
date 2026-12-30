# SESSION_HANDOFF.md — Milestone 3 -> Milestone 4

- **Date:** 2026-12-30
- **Completed Milestone:** Milestone 3 — Curated French Word Bank Pipeline (Task 5 + Fix Round 1)
- **Repository:** `https://github.com/MatthieuHanania/times-up-android` (`main` branch, Public, MIT License)

## What Shipped in Milestone 3

1. **6 Original Curated French Seed Packs (`tools/wordbank/seeds/`):**
   - `personnalites.txt`: 1,083 unique kept entries (historical figures, artists, musicians, actors, directors, athletes, scientists, writers, TV/web icons)
   - `cinema_series_fictions.txt`: 1,052 unique kept entries (movies, TV series, Disney/Pixar/DreamWorks, anime/manga, comics/BD, superheroes, video games, fairy tales & fictional characters)
   - `lieux_nourriture_culture.txt`: 869 unique kept entries (landmarks, cities/countries/places, dishes, desserts, fruits/veggies, drinks, instruments, music styles, vehicles & holidays)
   - `objets_quotidien.txt`: 764 unique kept entries (kitchen, bathroom, house/furniture, clothing/accessories, tools, tech/office, toys, camping & sports gear)
   - `animaux_nature.txt`: 740 unique kept entries (animals, birds, sea life, reptiles, insects, dinosaurs, mythical creatures, plants, trees, flowers, landscapes, weather & space)
   - `metiers_actions_sports.txt`: 668 unique kept entries (professions, sports, board games, hobbies & concrete mimeable actions)
2. **Deterministic Builder (`tools/wordbank/build_wordbank.py`):**
   - Python 3.12 stdlib only; NFC display normalization, straight ASCII apostrophes, collapsed whitespace, French ligature folding (`œ`/`Œ -> oe`, `æ`/`Æ -> ae`) before NFD accent/case-insensitive deduplication & sorting, token-split regex `[\W_]+` aligned with Kotlin `[^\p{L}\p{Nd}]+`, length `2..32`, control-char / profanity / abstract-term filtering (with explicit safe-phrase allowlist for `"chili con carne"` and `"pique-nique"`).
   - Generated `app/src/main/assets/words_fr.json`: **5,176 unique cards** (`w_0001`..`w_5176`), length `min=2`, `median=10`, `max=32`, 44 cross-seed duplicates dropped, 0 validation rejections.
   - Verified byte-for-byte determinism across two runs: SHA-256 `b7bf78b4192929dc5e18adcb615a76c7ce0cfd284fcd7d348891dc19ed5b2cc0`.
   - Verified `"Œuf"` sorts properly next to `"Ocelot"` (`w_3498` -> `w_3499`), ending at `"Zurich"` (`w_5176`).
3. **Provenance & Attribution:**
   - Added `tools/wordbank/SOURCES.md` and updated `NOTICE` (MIT License, original seed packs only, zero CC-BY-SA/GPL corpora).
4. **Strict TDD Unit Tests (`WordBankIntegrityTest`):**
   - Added `app/src/test/java/com/timesup/app/data/WordBankIntegrityTest.kt` (3 tests: minimum size & sequential schema, duplicate IDs/normalized texts with ligature folding & `Locale.ROOT`, cleanliness/NFC/length/control-char/profanity).
   - RED confirmed against 30-word placeholder (`AssertionError` at `WordBankIntegrityTest.kt:52`).
   - GREEN confirmed across full suite: **27/27 tests passed**.

## Verification State

- `python tools/wordbank/build_wordbank.py --verify` -> exit 0, **5,176 unique cards**, 0 validation rejections.
- Two-run SHA-256 determinism check -> identical (`B7BF78B4192929DC5E18ADCB615A76C7CE0CFD284FCD7D348891DC19ED5B2CC0`).
- `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug` -> `BUILD SUCCESSFUL` (**27/27 tests pass**, **0 Lint errors**, 34 pre-existing baseline warnings, debug & R8 `minifiedDebug` APKs built).
- Pushed to `origin/main` (Milestone 3 complete).

## Gotchas & Notes

- `PROFANITY_BLOCKLIST` and `SAFE_NORMALIZED_PHRASES` are intentionally mirrored between `tools/wordbank/build_wordbank.py` and `WordBankIntegrityTest.kt`; keep both in sync if ever edited.
- `"Pique-nique"` and `"Chili con carne"` are allowlisted because splitting on `-`/spaces otherwise matches `"nique"` and `"con"`.
- Zero external corpora were downloaded or ingested, keeping `tools/wordbank/sources/cache/` empty and licensing 100% pure MIT.

## Exact Next Step

Execute **Task 6 (Milestone 4 — Playful Compose UI & Swipe Physics)** from `docs/superpowers/plans/2026-12-30-times-up-implementation.md`:
- Build `TimesUpTheme`, `SwipeableWordCard` (reading `Animatable.value` strictly inside `Modifier.graphicsLayer { ... }`), reusable components, and all 7 French Compose screens + `@Preview`s.
- Verify previews via Android Compose Preview and run `testDebugUnitTest`, `lintDebug`, `assembleDebug`, and `assembleMinifiedDebug`.
