# AGENTS.md — Onboarding & Operating Guide

This repository uses **Hermes-style Git-tracked memory** so any new chat or second computer can reconstruct full project context in seconds and continue cleanly.

## Mandatory Read Order (Every New Chat / PC)

1. `AGENTS.md` (this file)
2. `.agent/memory/MEMORY.md` (living project snapshot & invariants)
3. `.agent/memory/SESSION_HANDOFF.md` (last completed work, verification state, exact next step)
4. Reference as needed: `.agent/memory/ARCHITECTURE.md`, `.agent/memory/DECISIONS.md`, `.agent/memory/ROADMAP.md`, `docs/superpowers/specs/2026-12-30-times-up-design.md`, `docs/superpowers/plans/2026-12-30-times-up-implementation.md`.

## Global Constraints

- **Platform:** Native Android, `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`, JDK 21.
- **Package / App ID:** `com.timesup.app`; display name: `Time's Up!`; orientation locked to `portrait`.
- **Offline runtime:** ZERO `android.permission.INTERNET` in `AndroidManifest.xml`.
- **Language split:** All user-facing strings, accessibility labels, and cards are in **French**; code, comments, docs, and memory files are in **English**.
- **Pure Kotlin domain:** ZERO `android.*` imports anywhere under `com.timesup.app.domain`.
- **Swipe performance:** Card drag `translationX`, `rotationZ`, and stamp alpha MUST read `Animatable.value` strictly inside `Modifier.graphicsLayer { ... }` (zero recomposition during drag frames).
- **Public GitHub repo:** `MatthieuHanania/times-up-android`, **MIT License**; never commit keystores, credentials, or CC-BY-SA/GPL corpora.
- **Hermes memory discipline:** Update `.agent/memory/MEMORY.md`, `ROADMAP.md`, and `SESSION_HANDOFF.md` at milestone completion before pushing.

## Key Commands

### Gradle (Windows PowerShell / Linux / macOS)
```powershell
# Full local verification gate (from Milestone 1 onward)
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug

# Targeted unit tests
.\gradlew.bat testDebugUnitTest --tests "com.timesup.app.domain.*"

# Instrumented UI tests on connected emulator/device
.\gradlew.bat connectedDebugAndroidTest
```

### Android CLI (`android`)
```powershell
android --version
android info
android emulator list
android emulator start Medium_Phone_API_35
android layout --pretty
android screen capture -o screen.png
android skills list
```

### Word Bank Pipeline (Milestone 3 / Task 5)
```powershell
python tools/wordbank/build_wordbank.py --verify
```

## Mandatory Milestone Memory-Update Protocol

Before concluding any milestone and pushing to `origin/main`:
1. Run all milestone verification checks (`testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleMinifiedDebug`, and Compose Preview / Device Hub checks where applicable).
2. Update `.agent/memory/MEMORY.md` (keep strictly under 150 lines).
3. Check off the completed milestone in `.agent/memory/ROADMAP.md`.
4. Rewrite `.agent/memory/SESSION_HANDOFF.md` with what shipped, commands verified, any gotchas, and the exact next task.
5. Commit the memory updates alongside (or immediately finalizing) the milestone commit before pushing.
