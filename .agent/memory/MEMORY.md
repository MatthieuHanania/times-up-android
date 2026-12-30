# MEMORY.md — Living Project Snapshot

- **Project:** *Time's Up!* Android App (French single-phone pass-and-play party game)
- **Repository:** `https://github.com/MatthieuHanania/times-up-android` (Public, MIT License)
- **Current Milestone:** Milestone 0 complete (`[x]`); **Milestone 1 (Task 2: Android Compose Scaffolding & First Visual Render) is NEXT**.

## Local Environment

- **OS:** Windows (PowerShell 5.1)
- **Android SDK:** `C:\Users\Matthieu\AppData\Local\Android\Sdk` (API 35, `build-tools 35.0.1`)
- **AVD:** `Medium_Phone_API_35`
- **JDK:** Java 21 LTS (`21.0.2`)
- **Android CLI:** Installed at `%LOCALAPPDATA%\..\AndroidCLI` / `C:\Users\Matthieu\AppData\AndroidCLI` (see `SESSION_HANDOFF.md` for exact version & installed skills)

## Architecture Snapshot

- Single `:app` Gradle module (`com.timesup.app`), Kotlin + Jetpack Compose (Material 3), manual DI (`AppContainer`), DataStore Preferences, `SoundPool` + haptics.
- Strict package Clean Architecture:
  - `domain` (pure Kotlin, ZERO `android.*` imports)
  - `data` (asset word bank + DataStore preferences/snapshot recovery)
  - `audio` (`SoundFeedbackManager` + `SoundPool` impl)
  - `di` (`AppContainer`)
  - `ui` (`GameViewModel` + 7 stateless French Compose screens + `@Preview`s)

## Core Non-Negotiable Invariants

1. `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`, JDK 21, `portrait` orientation locked.
2. Zero `android.permission.INTERNET` in `AndroidManifest.xml` (100% offline).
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
