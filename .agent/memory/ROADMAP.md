# ROADMAP.md — Phased Milestones

- [x] **Milestone 0 — Environment, Repo & Memory Bootstrap (Task 1)**
  - Install `android` CLI, initialize SDK & official skills, create `.gitignore`, `LICENSE`, `NOTICE`, `README.md`, `.github/workflows/ci.yml`, `AGENTS.md`, `.agent/memory/*`, and push public repo `MatthieuHanania/times-up-android`.
- [x] **Milestone 1 — Project Scaffolding & First Visual Render (Task 2)**
  - Scaffold Gradle Kotlin DSL + `libs.versions.toml`, `TimesUpApplication`, `AppContainer`, `minifiedDebug` R8 build type, `AndroidManifest.xml` (portrait, no `INTERNET`), French placeholder `HomeScreen` + `@Preview`, verify `./gradlew testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug`, render first preview in Android Compose Preview.
- [x] **Milestone 2 — Game Engine & Data Layer (Tasks 3 & 4)**
  - Task 3: Pure Kotlin `domain/` (`GameModels`, `WordSelector`, `GameEngine`) via strict TDD.
  - Task 4: `WordBankRepository`, `GamePreferencesRepository` (DataStore + corrupt-safe snapshot recovery), `SoundFeedbackManager`, and `GameViewModel` timer/lifecycle loop with JVM unit tests.
- [x] **Milestone 3 — Curated French Word Bank (Task 5)**
  - Authored 6 original curated mimeable French seed packs (`tools/wordbank/seeds/`), `build_wordbank.py` (Python 3.12 stdlib, ligature/accent/case-folded dedup & sorting), and `SOURCES.md`, updated `NOTICE`, bundled `app/src/main/assets/words_fr.json` (**5,176** unique cards, length `2..32`, deterministic SHA-256), and passed `WordBankIntegrityTest` + full Gradle gate (`testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleMinifiedDebug`).
- [x] **Milestone 4 — Playful Compose UI & Swipe Physics (Task 6)**
  - Build `TimesUpTheme`, `SwipeableWordCard` (`graphicsLayer` drag physics), reusable components, and all 7 French screens + `@Preview`s visually verified via Android Compose Preview.
- [x] **Milestone 5 — Audio, Haptics, R8 Verification & Live Emulator Walkthrough (Tasks 7 & 8)**
  - Task 7: Generated 6 CC0 WAV SFX (`tools/audio/generate_sfx.py`), implemented `AndroidSoundFeedbackManager` (`SoundPool` + `VIBRATE` haptics), tightened ProGuard/R8 serialization keep rules, added `SfxAssetsIntegrityTest`, verified `assembleMinifiedDebug`.
  - Task 8: Added `FullGameFlowTest` Compose UI test, passed `connectedDebugAndroidTest` on `Medium_Phone_API_35`, walked through a live 3-round game (with real left/right touch swipes, pause, trailing-team rule, and 9 inspected screenshots) on the R8 `minifiedDebug` APK with zero app errors in `logcat`, audited merged manifest (zero `INTERNET`), finalized memory & pushed v1.0.0.
