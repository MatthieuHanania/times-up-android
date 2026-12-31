# MEMORY.md — Living Project Snapshot

- **Project:** *Time's Up!* Android App (French single-phone pass-and-play party game)
- **Repository:** `https://github.com/MatthieuHanania/times-up-android` (Public, MIT License)
- **Status:** **v1.3.0** — Milestones 0–5 ALL `[x]`, `RulesDialog` added, French word bank overhauled & Pro-audited to **1,121** mime-first cards (verbified objects/foods, zero collisions, zero voiceless names), signed GitHub Releases published.

## Local Environment

- **OS:** Windows (PowerShell 5.1)
- **Android SDK:** `C:\Users\Matthieu\AppData\Local\Android\Sdk` (API 35, `build-tools 35.0.0` / `35.0.1`)
- **AVD:** `Medium_Phone_API_35` (note: launch headless with `-no-snapshot-load -gpu swiftshader_indirect` on NVIDIA hosts to avoid stale GL snapshot black frames)
- **JDK:** Java 21 LTS (`21.0.2`)
- **Android CLI:** `C:\Users\Matthieu\AppData\AndroidCLI` (`1.1.17205650`)

## Toolchain Snapshot

- **Gradle:** `8.11.1` (SHA-256 pinned in `gradle-wrapper.properties`, `gradlew` mode `100755`)
- **AGP / Kotlin:** `8.8.2` / `2.1.20` (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, JDK 21)
- **Key libs:** Compose BOM `2025.04.01`, `core-ktx` `1.15.0`, `activity-compose` `1.10.1`, `lifecycle` `2.8.7`, `navigation-compose` `2.8.9`, `datastore-preferences` `1.1.4`, `kotlinx-serialization-json` `1.8.0`, `kotlinx-coroutines` `1.10.1`, `material-icons-extended`
- **Build types:** `debug` (17.90 MB), `minifiedDebug` (R8 + resource shrinking, debug-signed, 1.44 MB), `release` (optional gitignored `keystore.properties`)
- **Word bank:** `app/src/main/assets/words_fr.json` — **1,121** unique curated mime-first French cards (MIT, original seed packs under `tools/wordbank/seeds/`, verbified everyday objects/foods, Pro 10-second silent mime audit polish, zero collisions, ligature-folded sort/dedup, `MIN_WORD_COUNT = 1000`, deterministic SHA-256 `30f907ee6def39dc3cedcf5fc577acff36d27fb8f2773703721d469699cef178`)
- **Audio SFX:** 6 synthesized CC0 WAV files in `app/src/main/res/raw/sfx_*.wav` generated via `tools/audio/generate_sfx.py` (`guessed`, `passed`, `tick`, `buzzer`, `round_win`, `victory`)

## Architecture Snapshot

- Single `:app` Gradle module (`com.timesup.app`), Kotlin + Jetpack Compose (Material 3), manual DI (`AppContainer`), DataStore Preferences, `SoundPool` + haptics.
- Strict package Clean Architecture:
  - `domain` (pure Kotlin, ZERO `android.*` imports)
  - `data` (asset word bank + DataStore preferences/snapshot recovery)
  - `audio` (`SoundFeedbackManager` + `AndroidSoundFeedbackManager` `SoundPool`/haptics impl)
  - `di` (`AppContainer`)
  - `ui` (`GameViewModel` + 7 stateless French Compose screens + `RulesDialog` + 11 `@Preview`s)

## Core Non-Negotiable Invariants

1. `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`, JDK 21, `portrait` orientation locked.
2. Zero `android.permission.INTERNET` in `AndroidManifest.xml` (only `VIBRATE` + AndroidX signature permission; 100% offline).
3. All user-facing strings, accessibility labels, and card words are **French**; code, comments, docs, and memory are **English**.
4. Zero `android.*` imports in `com.timesup.app.domain`.
5. Swipe card `translationX`, `rotationZ`, and stamp alpha read `Animatable.value` strictly inside `Modifier.graphicsLayer { ... }`.
6. Unlimited swipe-left passing in all 3 rounds (single-card bounce when 1 card remains).
7. Trailing team starts Rounds 2 & 3 (on tie, opponent of last-turn team starts); deck resets & reshuffles between rounds.
8. Save JSON match snapshot after every turn/round transition; corrupt snapshot clears safely to `null`.
9. Never commit keystores, `local.properties`, `keystore.properties`, `.superpowers/`, or CC-BY-SA/GPL corpora.
10. Verify R8 with `assembleMinifiedDebug` and live emulator walkthroughs.

## Key Pointers

- Design Spec: `docs/superpowers/specs/2026-12-30-times-up-design.md`
- Implementation Plan: `docs/superpowers/plans/2026-12-30-times-up-implementation.md`
- Architecture & State Machine: `.agent/memory/ARCHITECTURE.md`
- Decisions (ADRs 001–006): `.agent/memory/DECISIONS.md`
- Roadmap: `.agent/memory/ROADMAP.md`
- Next-Session Handoff: `.agent/memory/SESSION_HANDOFF.md`
