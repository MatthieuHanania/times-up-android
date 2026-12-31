# SESSION_HANDOFF.md — v1.0.0 Complete (Milestones 0–5 Shipped)

- **Date:** 2026-12-30
- **Status:** **v1.0.0 COMPLETE** (Milestones 0, 1, 2, 3, 4 & 5 ALL `[x]`)
- **Repository:** `https://github.com/MatthieuHanania/times-up-android` (`main` branch, Public, MIT License)

## What Shipped in v1.0.0 (Including Milestone 5)

- **Pure Kotlin Game Engine (`domain/`):** Zero `android.*` imports; deterministic 3-round state machine (`Description libre`, `Un seul mot`, `Mime`), unlimited swipe-left passing with single-card bounce, trailing-team-starts rule (opponent of last-turn team on ties), unseen-first `WordSelector`.
- **Offline French Word Bank (`assets/words_fr.json`):** **1,933** unique curated French cards (MIT, original seed packs in `tools/wordbank/seeds/`, ligature-folded dedup/sorting, deterministic SHA-256 `18020faecbda3621822a73e1bf96447d94e8e3adc215d9d25fe4fed32e8d3fa9`).
- **Persistence (`data/`):** `GamePreferencesRepository` via Jetpack DataStore Preferences (`times_up_prefs`) with JSON match snapshot recovery and corrupt-snapshot auto-clear.
- **Playful French Compose UI (`ui/`):** Custom Material 3 `TimesUpTheme`, `SwipeableWordCard` (`Animatable` strictly read inside `Modifier.graphicsLayer { ... }`), reusable components (`ScoreHeader`, `CountdownTimer`, `RoundButtonCard`, `ConfettiOverlay`), 7 stateless screens + 10 `@Preview`s, edge-to-edge `WindowInsets.safeDrawing`.
- **Audio, Haptics & R8 (Task 7):** 6 synthesized CC0 WAV SFX in `app/src/main/res/raw/sfx_*.wav` (`tools/audio/generate_sfx.py`), `AndroidSoundFeedbackManager` (`SoundPool` + `Vibrator`/`VibratorManager` using `android.permission.VIBRATE`), tightened `proguard-rules.pro` serialization keep rules, `SfxAssetsIntegrityTest`.
- **E2E Instrumented Test & Live R8 Emulator Walkthrough (Task 8):**
  - `app/src/androidTest/java/com/timesup/app/FullGameFlowTest.kt`: Clears DataStore via `RuleChain`, drives full 3-round / 10-card match (`Home` -> `Setup` -> `RoundHub` locks -> `TurnHandoff` hidden word -> `TurnPlay` pause/resume/pass/10 guesses -> `RoundSummary` -> M2 -> M3 -> `Winner`).
  - Live R8 `minifiedDebug` walkthrough executed on `emulator-5554` (`Medium_Phone_API_35`) with real touch swipes left (pass) and right (guess), pause/resume, trailing-team rule (Équipe 2 started M2 after trailing 10–0, tie 10–10 after M2, Équipe 1 started M3 -> won 20–10), and all 9 screenshots visually inspected.

## Verification Snapshot (Verified 2026-12-30)

- **JVM Unit Tests (`.\gradlew.bat testDebugUnitTest`):** **28/28 PASS** (`0` failures, `0` errors, `0` skipped)
  - `SfxAssetsIntegrityTest` (1), `GamePreferencesSnapshotTest` (3), `WordBankIntegrityTest` (3), `GameEngineTest` (10), `WordSelectorTest` (3), `GameViewModelTest` (8)
- **Instrumented UI Test (`.\gradlew.bat connectedDebugAndroidTest`):** **1/1 PASS** (`FullGameFlowTest` on `Medium_Phone_API_35`)
- **Lint (`lintDebug`):** **0 errors, 0 fatal**, 34 baseline warnings
- **APKs (`assembleDebug`, `assembleMinifiedDebug`):**
  - `app/build/outputs/apk/debug/app-debug.apk` — **17.90 MB** (`18,773,417` bytes)
  - `app/build/outputs/apk/minifiedDebug/app-minifiedDebug.apk` — **1.44 MB** (`1,511,471` bytes, R8 + resource shrinking, 92% smaller)
- **Merged `minifiedDebug` Manifest:** ZERO `android.permission.INTERNET` — only `android.permission.VIBRATE` + `com.timesup.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- **Live R8 Logcat (`--pid=<app_pid> *:E`):** ZERO app exceptions, ZERO `SerializationException`, ZERO `SecurityException`, ZERO `FATAL EXCEPTION`.

## Post-v1.0.0 Updates

- **Curated mime-first word bank overhaul & Pro audit polish (pushed to `origin/main`):** Simplified `app/src/main/assets/words_fr.json` from `1,933` → `1,153` → **`1,121`** pure 10-second silent-mime cards (`−42.0%`, `MIN_WORDS_REQUIRED` / `MIN_WORD_COUNT = 1000`). Upgraded bare objects/foods/nouns to vivid verb+noun cards, resolved all 14 auditor-flagged collisions + low-priority overlaps, dropped weak/slow cards & 6 voiceless personalities (`animaux_nature`: 124, `cinema_series_fictions`: 169, `lieux_nourriture_culture`: 148, `metiers_actions_sports`: 359, `objets_quotidien`: 235, `personnalites`: 86; 0 duplicates, 0 validation rejections, `min=2, median=14, max=30`, deterministic SHA-256 `30f907ee6def39dc3cedcf5fc577acff36d27fb8f2773703721d469699cef178`).
- **Mime-first word bank overhaul (`v1.3.0`):** Overhauled `app/src/main/assets/words_fr.json` from `1,933` → `1,121` cards (`−42.0%`, `MIN_WORD_COUNT = 1000`), collapsing look-alike clusters, turning tricky bare nouns into vivid `Verb + Noun` actions (`Mettre un manteau`, `Râper du fromage`, `Déboucher les toilettes`…), eliminating cross-file collisions, and removing 6 voiceless personalities (SHA-256 `30f907ee6def39dc3cedcf5fc577acff36d27fb8f2773703721d469699cef178`, `versionCode = 4`, `versionName = "1.3.0"`).
- **Curated word bank audit (`v1.2.0`):** Pruned `app/src/main/assets/words_fr.json` from `5,176` → `1,933` cards (`−62.7%`, `MIN_WORD_COUNT = 1800`) tailored for ~26-year-old French players, removing obscure names, Round 3 mime clusters, FR/EN duplicates, collisions, and homonyms (SHA-256 `18020faecbda3621822a73e1bf96447d94e8e3adc215d9d25fe4fed32e8d3fa9`, `versionCode = 3`, `versionName = "1.2.0"`).
- **`Règles du jeu` button & modal (`RulesDialog` — `v1.1.0`):** Added `home_rules_button` on `HomeScreen` (refactored into an overlap-safe `Column` layout) opening `RulesDialog` (`rules_dialog` / `rules_close_button`), explaining turn mechanics and all 3 color-coded rounds (`Manche 1 · Description libre`, `Manche 2 · Un seul mot`, `Manche 3 · Mime`). Verified via Compose Preview (`HomeScreenPreview` + `RulesDialogPreview`), full Gradle gate (`testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug`), `FullGameFlowTest` (**2/2 PASS** on `Medium_Phone_API_35`), and signed release APK (`versionCode = 2`, `versionName = "1.1.0"`).
- **Word bank curation pass (Rounds 1 + 2 complete, pushed to `origin/main`):** Tightened `tools/wordbank/seeds/*.txt` from `5,176` bloated entries down to **`1,933`** high-recognition, Round 3 mimeable cards for ~26-year-old French players after independent 26yo French Party-Game Audit (`personnalites`: 176, `cinema_series_fictions`: 331, `animaux_nature`: 231, `objets_quotidien`: 380, `metiers_actions_sports`: 460, `lieux_nourriture_culture`: 355; 0 duplicates, 0 validation rejections, deterministic SHA-256 `18020faecbda3621822a73e1bf96447d94e8e3adc215d9d25fe4fed32e8d3fa9`, `min=2, median=10, max=29`). Lowered `MIN_WORDS_REQUIRED` / `MIN_WORD_COUNT` from `2500` to `1800`.

## Gotchas & Minor Follow-Up Ideas

- **Headless emulator GPU snapshot quirk (Windows NVIDIA hosts):** If `Medium_Phone_API_35` restores an older NVIDIA GL snapshot while running headless under SwiftShader, `screencap` returns black frames (`glUniformMatrix3fv error 0x502`). Start cleanly with:
  `emulator.exe -avd Medium_Phone_API_35 -no-window -no-snapshot-load -no-boot-anim -gpu swiftshader_indirect`
- **Minor UI polish candidate for v1.1:** On `SetupScreen`, while `isLoading == true` (`C'est parti !` tapped), the disabled button container switches to M3 gray with a Coral border and white spinner; using a Coral `disabledContainerColor` when loading will look even cleaner.

## How to Open & Continue on Another Computer

1. Clone & enter repo: `git clone https://github.com/MatthieuHanania/times-up-android.git && cd times-up-android`
2. Ensure **JDK 21** + **Android SDK API 35** (`local.properties` or `ANDROID_HOME`).
3. Verify everything: `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug`
4. Optional word bank check: `python tools/wordbank/build_wordbank.py --verify`
5. Run on device/emulator: `.\gradlew.bat installMinifiedDebug` (or open in Android Studio / Android Device Hub -> Mirror).
6. For future features (e.g., v1.1 custom card packs, team avatars, dark mode, or Play Store release signing via gitignored `keystore.properties`), read `AGENTS.md`, `MEMORY.md`, and `ARCHITECTURE.md` first.
