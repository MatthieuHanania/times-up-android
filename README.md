# Time's Up! — Android (French Pass-and-Play)

A fast, offline-first, playful **French Time's Up!** party game for Android built for single-phone pass-and-play sessions with two teams.

## Highlights

- **Ultra-fast launch:** Tap `Nouvelle partie`, choose word count (`20`–`60` or `10`–`100` stepper), and play in seconds.
- **Classic 3-round progression:** Same shuffled word pool across *Manche 1 — Description libre*, *Manche 2 — Un seul mot*, and *Manche 3 — Mime*, driven by a clear 3-button hub where Rounds 2 and 3 unlock sequentially.
- **60–120fps swipe physics:** Native Jetpack Compose card stack (`Animatable` + `graphicsLayer` with zero recomposition during drag), haptics, and low-latency `SoundPool` effects.
- **100% offline:** No `INTERNET` permission, bundled curated French word bank, and DataStore match snapshot recovery.

## Tech Stack

- Kotlin 2.x, Jetpack Compose (Material 3), Navigation Compose (`@Serializable` routes)
- Coroutines & `StateFlow`, `kotlinx.serialization`, Jetpack DataStore Preferences
- Pure Kotlin domain layer (`com.timesup.app.domain`) with strict TDD
- `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`, JDK 21

## Build & Verification Commands

*(Gradle wrapper will be scaffolded in Milestone 1 / Task 2.)*

```powershell
# Unit tests, Android Lint, debug APK, and R8-minified debug APK
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug

# Instrumented UI tests (with emulator running)
.\gradlew.bat connectedDebugAndroidTest

# Android CLI environment & emulator checks
android info
android emulator list
```

## Documentation & Persistent Memory

- Design Spec: [docs/superpowers/specs/2026-12-30-times-up-design.md](docs/superpowers/specs/2026-12-30-times-up-design.md)
- Implementation Plan: [docs/superpowers/plans/2026-12-30-times-up-implementation.md](docs/superpowers/plans/2026-12-30-times-up-implementation.md)
- Agent Onboarding & Hermes Memory: [AGENTS.md](AGENTS.md) and [.agent/memory/](.agent/memory/MEMORY.md)

## License

MIT License — see [LICENSE](LICENSE).
