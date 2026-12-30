# Design Document — Time's Up! Android App (French Pass-and-Play)

**Date:** 2026-12-30  
**Repository (planned):** `MatthieuHanania/times-up-android` (Public, MIT License)  
**Status:** Draft — Pending User Approval

---

## 1. Intent & Why

Build a fast, playful, rock-solid **French Time's Up!** party game for Android built specifically for **single-phone pass-and-play** sessions with friends and family.

Alongside the game itself, the project is structured around two engineering pillars requested by the owner:
1. **Multi-agent specialization** with clear layer ownership and strict quality/visual verification gates so every part of the app (game rules, curated French word bank, Compose animations, performance, and testing) reaches production quality.
2. **Hermes-style Git-tracked memory** (`AGENTS.md` + `.agent/memory/`) hosted on GitHub so any brand-new Antigravity chat—or another computer—reconstructs full project context in seconds and continues seamlessly.

---

## 2. Goals, Non-Goals & Anti-Goals

### Goals
- **Ultra-fast party launch:** Open app → tap **`Nouvelle partie`** → pick word count → start playing in under 10 seconds.
- **Classic 3-round Time's Up progression:** Same shuffled word pool reused across Round 1 (*Description libre*), Round 2 (*Un seul mot*), and Round 3 (*Mime*), driven by a clear 3-button vertical column hub where Rounds 2 and 3 unlock sequentially.
- **Playful, tactile game UI:** Vibrant party-game aesthetic in French, buttery 60–120fps physics-based card swipes (right = guessed, left = pass), haptics, and crisp sound effects.
- **Thousands of playable French words:** 2,500–3,500+ curated, concrete, mime-friendly French words bundled 100% offline, with recently-played tracking so back-to-back games stay fresh.
- **Best-practice Android engineering:** Clean Architecture (UDF/MVVM), pure Kotlin unit-tested game engine (TDD), Compose performance discipline, automated CI, and live visual verification via **Android Compose Preview** and **Android Device Hub**.
- **Seamless cross-computer continuity:** Public GitHub repository + Hermes-style persistent memory updated at every milestone.

### Non-Goals (v1)
- Online multiplayer, accounts, login, cloud sync, or backend servers.
- Theme/category picker screens during setup (explicitly excluded to keep setup ultra-fast).
- Custom user-authored card decks (possible v2 enhancement).
- More than 2 teams (v1 is strictly 2 teams).
- Localization outside French (all UI strings and cards are in French for v1).
- Ads, analytics SDKs, or monetization.

### Anti-Goals (Failure Even If Technically Working)
- Obscure, abstract, or un-mimeable dictionary words (e.g., *"administratif"*, *"conjoncture"*) that ruin Round 3.
- Accidental glimpses of the next word during phone handoff, or accidental double-swipes from hurried gestures.
- Janky swipe frames (recomposition during drag) or losing a live party match if the phone locks or briefly goes to the background.
- Cluttered setup screens or unclickable/ambiguous round progression.

---

## 3. Constraints

- **Platform:** Native Android (`minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`), JDK 21, matching the local Android SDK 35 & `Medium_Phone_API_35` emulator.
- **Orientation:** Locked to Portrait (`screenOrientation="portrait"`) for consistent one-handed pass-and-play swiping.
- **Offline Runtime:** 100% offline; the APK does **not** request `android.permission.INTERNET`.
- **Language Split:** All user-facing UI strings, accessibility descriptions, and card words are in **French**. Source code, comments, technical docs, and memory files are in **English**.
- **Repository & Licensing:** Public GitHub repository `MatthieuHanania/times-up-android` under the **MIT License**. No keystores, credentials, or share-alike (GPL/CC-BY-SA) assets may be committed.

---

## 4. Approaches Considered

| Approach | Summary | Trade-offs | Decision |
|---|---|---|---|
| **A. Native Kotlin + Jetpack Compose + Clean Architecture (UDF/MVVM)** | Pure Kotlin game engine, Compose UI with `Animatable`/`graphicsLayer` swipe physics, DataStore + bundled JSON word bank, manual `AppContainer` DI. | Android-only (no iOS export). Native 60–120fps physics, direct **Android Compose Preview** & **Android Device Hub** integration, official Google `android` CLI skills, clean multi-agent layer boundaries. | **Selected** |
| **B. Flutter (Dart)** | Cross-platform Dart/Flutter app with custom card-swipe widget. | Adds iOS capability, but Flutter SDK is not installed locally and it loses Antigravity's native Android Compose Preview sidecar workflow. | Rejected |
| **C. Single-Layer Compose Prototype** | Flat module, hardcoded words, in-memory state only. | Fast initial hack, but poor modularity for parallel agents, weak state recovery, and conflicts with best-practice architecture. | Rejected |

---

## 5. Product & Gameplay Specification (French UI)

### 5.1 Screen Flow

```text
[ Accueil ] ──("Nouvelle partie")──▶ [ Configuration rapide ]
                                              │ ("C'est parti !")
                                              ▼
                                    [ Hub des 3 Manches ]  ◀──────────────┐
                                      ├─ 1. Description libre             │
                                      ├─ 2. Un seul mot (grisé → actif)   │
                                      └─ 3. Mime        (grisé → actif)   │
                                              │ (tap manche active)       │
                                              ▼                           │
                                   [ Passage du téléphone ]               │
                                              │ ("Prêt ! Lancer")         │
                                              ▼                           │
                                    [ Tour de jeu (Cartes) ]              │
                                      ├─ Swipe droite : Trouvé (+1)       │
                                      ├─ Swipe gauche : Passer (illimité) │
                                      ├─ Chrono à 0 ──▶ Passage (autre éq)│
                                      └─ 0 carte restante                 │
                                              │                           │
                        ┌─────────────────────┴──────────────────────┐    │
                        ▼ (après M1 & M2)                            ▼ (après M3)
             [ Scores de la manche ] ────("Continuer")───────────────┘  [ Écran du Vainqueur ]
```

### 5.2 Screen-by-Screen Details

1. **Accueil (`HomeScreen`)**
   - Playful *Time's Up!* header with animated decorative card stack.
   - Primary CTA: **`Nouvelle partie`**.
   - Conditional secondary CTA: **`Reprendre la partie`** (shown only when an unfinished match snapshot exists in local storage).
   - Top-bar Sound On/Off icon toggle.

2. **Configuration rapide (`SetupScreen`)**
   - **Word count (hero control):** Preset chips `20`, `30`, `40` *(default)*, `60`, plus a compact `- / +` stepper covering `10..100` in steps of 5.
   - **Quick optional defaults (pre-filled so players can start in 1 tap):**
     - Editable team names: `Équipe 1` (Coral/Orange theme) & `Équipe 2` (Electric Teal/Blue theme), max 20 chars.
     - Turn duration chips: `30 s` *(default)*, `45 s`, `60 s`.
   - Primary CTA: **`C'est parti !`** (draws `N` unseen words and opens the Round Hub).

3. **Hub des 3 Manches (`RoundHubScreen`)**
   - Top cumulative scoreboard showing both teams with their accent colors and scores.
   - **3 large playful buttons stacked in a vertical column:**
     1. **`Manche 1 — Description libre`** — *Décris le mot avec autant de mots que tu veux*
     2. **`Manche 2 — Un seul mot`** — *Un seul mot autorisé pour faire deviner*
     3. **`Manche 3 — Mime`** — *Interdit de parler, place au mime !*
   - Visual & interactive states:
     - **Active / Unlocked:** Full vibrant styling, elevated, clickable → enters `TurnHandoffScreen`.
     - **Locked:** Desaturated / grayed out with padlock icon, `enabled = false` (non-clickable).
     - **Completed:** Checkmark badge + round score summary (`Éq. 1 : X · Éq. 2 : Y`), `enabled = false`.
   - Top bar includes Sound toggle and Home/Quit icon (with French confirmation dialog: `"Quitter la partie en cours ?"`).

4. **Passage du téléphone (`TurnHandoffScreen`)**
   - Full team-colored banner: **`Au tour de [Nom Équipe] !`**
   - Active round chip (`Manche X · [Nom de la manche]`) + remaining cards badge (`Il reste X cartes`).
   - If following another turn in the same round, shows a brief summary pill (`[Équipe précédente] a trouvé X mots !`).
   - **Never displays any word card** so players cannot accidentally peek while handing over the phone.
   - Large CTA: **`Prêt ! Lancer le chrono`**.

5. **Tour de jeu (`TurnPlayScreen`)**
   - **Top HUD:** Active team badge, animated circular/bar countdown timer (shifts to urgent red + tick sound in final 5 seconds), remaining cards counter (`X restantes`), Pause icon button.
   - **Center Stage — Swipeable Card Stack:**
     - High-contrast playful word card with auto-sizing typography (long French phrases shrink gracefully without clipping).
     - **Swipe Right (>35% card width or fast fling):** Tilts right, displays green **`TROUVÉ !`** stamp, flies off-screen → `+1` point for active team, removes card from current round's deck, plays ding + light haptic.
     - **Swipe Left (>35% card width or fast fling):** Tilts left, displays amber/red **`PASSER`** stamp, flies off-screen → `0` points, moves card to the **bottom** of the current round's remaining deck, plays soft whoosh + subtle haptic.
     - **Unlimited passing:** Allowed freely in **all 3 rounds** *(user decision)*.
     - **Single-card edge case:** If only 1 card remains in the round and the player swipes left, spring back to center with a subtle hint (`"Dernière carte de la manche !"`).
     - **Anti-double-swipe lock:** Gesture input is locked during the ~180ms card exit animation.
   - **Accessible tap fallback:** Two icon buttons below the card (`Passer` on left, `Trouvé` on right) triggering the exact same animated swipe actions.
   - **Pause & Back handling:** Pause icon or System Back pauses the countdown and obscures the card behind a modal (`"Partie en pause"` → `Reprendre` / `Quitter la partie`).
   - **Turn / Round End:**
     - Timer reaches `0`: Buzzer sound + stronger haptic → unguessed active card returns to the bottom of the round deck → navigates to `TurnHandoffScreen` for the other team.
     - Last card guessed before `0`: Timer stops immediately → celebratory chime → navigates to `RoundSummaryScreen` (after Rounds 1 & 2) or `WinnerScreen` (after Round 3).

6. **Scores de la manche (`RoundSummaryScreen`)**
   - Header: **`Fin de la Manche X !`**
   - Displays points earned during the completed round + updated cumulative totals for both teams.
   - CTA: **`Continuer`** → returns to `RoundHubScreen` with the completed round checked off and the next round unlocked.

7. **Écran du vainqueur (`WinnerScreen`)**
   - Confetti particle animation + victory fanfare sound.
   - Winner banner with trophy (**`[Nom Équipe] remporte la partie !`**) — or graceful tie banner (**`Égalité parfaite !`**) if both teams tie.
   - Complete round-by-round score breakdown table (Manche 1, Manche 2, Manche 3, Total).
   - CTAs: **`Nouvelle partie`** (opens `SetupScreen` with previous preferences pre-filled) and **`Accueil`**.

### 5.3 Explicit Engineering Calls Made on Your Behalf
*(Marked clearly so you can approve or adjust any of them before implementation)*
- **Starting team per round:** Team 1 starts Round 1. Rounds 2 and 3 start with the team currently trailing in cumulative score (if tied, the team that did *not* take the last turn of the previous round starts).
- **Deck reshuffling:** Between rounds, the full `N`-word match pool is restored and freshly shuffled.
- **Turn/round snapshot recovery:** After every turn and round transition, save a lightweight JSON match snapshot to DataStore so process death or app closure never wipes an active party game. Clear snapshot on match finish or explicit Quit.
- **Manual DI (`AppContainer`) & DataStore instead of Hilt/Room:** Eliminates KSP/codegen build slowdown, keeps Gradle builds fast, and makes unit tests & Compose Previews effortless for a 7-screen offline app whose static 60 KB word list loads in <5ms.
- **Repository license & word bank provenance:** Public MIT License; word bank combines strictly permissive open-source datasets (MIT/CC0/Apache-2.0) + original curated French seed packs checked into `tools/wordbank/seeds/` (strictly excluding share-alike CC-BY-SA/GPL corpora).
- **R8 minification & APK signing strategy:** Add a `minifiedDebug` build type (R8 minification + resource shrinking enabled, debug-signed) so CI and live emulator testing verify `kotlinx.serialization` and Navigation Compose survive R8 at runtime. The `release` build type uses an optional gitignored local `keystore.properties` (never committing secrets to the public repo).

---

## 6. Technical Architecture & Code Best Practices

### 6.1 Tech Stack
- **Language:** Kotlin 2.x, Coroutines, `StateFlow`, `kotlinx.serialization`.
- **UI:** Jetpack Compose (Material 3 + custom `TimesUpTheme`), Navigation Compose (type-safe `@Serializable` routes).
- **Persistence:** Jetpack DataStore (Preferences) for settings (sound toggle, last config), recently-played word IDs, and active match recovery snapshot.
- **Audio & Haptics:** Android `SoundPool` (low-latency preloaded short WAV/OGG effects) + Compose `LocalHapticFeedback` / `Vibrator`.
- **Build:** Single `:app` Gradle module with strict package-level Clean Architecture boundaries, Gradle Kotlin DSL, Version Catalog (`gradle/libs.versions.toml`), Android Lint + formatting check (`ktlint`/Spotless), and GitHub Actions CI.

### 6.2 Package Structure & Layer Ownership
- `com.timesup.app.domain` *(Pure Kotlin — ZERO `android.*` imports)*
  - `model/`: Immutable data classes (`Team`, `TeamId`, `RoundType`, `WordCard`, `GameConfig`, `MatchState`, `RoundState`, `TurnState`, `GamePhase`).
  - `engine/`: Pure state machine `GameEngine` (`startMatch`, `startRound`, `startTurn`, `swipeGuessed`, `swipePassed`, `onTimerExpired`, `pauseTurn`, `resumeTurn`) and `WordSelector` (prioritizes unseen words; resets seen history cleanly when fewer than `N` unseen words remain) with injectable `Random`.
- `com.timesup.app.data`
  - `WordBankRepository`: Loads and caches `assets/words_fr.json` on `Dispatchers.IO`.
  - `GamePreferencesRepository`: DataStore persistence for settings, recently-played IDs, and match snapshots.
- `com.timesup.app.audio`
  - `SoundFeedbackManager`: Interface + `SoundPool`/haptics implementation + no-op fake for unit tests & Compose Previews.
- `com.timesup.app.di`
  - `AppContainer`: Lightweight manual DI wiring repositories, engine, and audio manager.
- `com.timesup.app.ui`
  - `theme/`: Vibrant playful light/party color palette, rounded display typography, bouncy shapes.
  - `components/`: `SwipeableWordCard`, `ScoreHeader`, `CountdownTimer`, `RoundButtonCard`, `ConfettiOverlay`.
  - `screens/`: `home`, `setup`, `roundhub`, `handoff`, `turnplay`, `roundsummary`, `winner` — stateless `@Composable` UIs + `@Preview` functions for **Android Compose Preview**.
  - `GameViewModel`: Single source of truth holding `StateFlow<GameUiState>`, countdown coroutine with injectable ticker/clock, snapshot persistence, and sound/haptic dispatch.

### 6.3 Performance & Testing Standards
- **Zero recomposition during swipe drags:** Card `translationX`, `rotationZ`, and overlay alpha read `Animatable.value` strictly inside `Modifier.graphicsLayer { ... }` (draw/layout phase).
- **Stable Compose state:** Every UI state class is immutable and annotated `@Immutable`.
- **Strict TDD on `domain`:** Full unit test suite covering every transition and edge case (unlimited passing in all 3 rounds, single-card pass bounce, timer expiry returning active card to deck, round deck reshuffle, trailing-team-first rule, tie winner, seen-word pool exhaustion & reset) using JUnit + `kotlinx-coroutines-test`.
- **End-to-end UI tests:** Compose UI tests verifying Home → Setup → 3-round Hub lock/unlock progression → Swiping right/left → Round Summary → Winner.
- **R8 runtime safety:** Explicit ProGuard/R8 keep rules for `kotlinx.serialization` models and Navigation routes, verified by installing and running `minifiedDebug` on the emulator.
- **CI (GitHub Actions):** Runs `./gradlew testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug` on every push and PR.

---

## 7. Curated French Word Bank Pipeline

- **Target:** **2,500–3,500+ fun, concrete, mime-friendly French words & cultural references** (animals, everyday objects, jobs, actions/verbs, sports, foods, landmarks, movies/series, fictional characters, well-known personalities).
- **Provenance & Licensing:** Hybrid strictly-permissive strategy:
  1. Permissive open-source French party-game datasets (e.g., `Naereen/Free-dictionnaries-for-Pictionnary`, MIT License) filtered for Time's Up playability.
  2. Original curated French seed packs checked into `tools/wordbank/seeds/` covering modern pop culture, cinema, characters, landmarks, and mimeable everyday concepts.
  3. All external sources and licenses documented in `tools/wordbank/SOURCES.md` and root `NOTICE`. No CC-BY-SA or GPL corpora ingested.
- **Repeatable Build & Validation Script (`tools/wordbank/build_wordbank.py`):**
  - Normalizes Unicode to NFC, trims whitespace, standardizes capitalization.
  - Deduplicates case-insensitively and accent-insensitively while preserving proper French accents.
  - Filters out invalid entries (length < 2 or > 32 chars, profanity/slurs, abstract/non-mimeable blocklist).
  - Emits deterministic sorted `app/src/main/assets/words_fr.json` (`[{"id": "...", "text": "..."}]`) + summary quality report.
  - Enforced by an automated JVM unit test verifying valid JSON, count >= 2,000, zero duplicates, and non-empty text.

---

## 8. Hermes-Style Persistent Memory System

Git-tracked memory layout so every new Antigravity chat or second computer reconstructs full context in <30 seconds:

```text
AGENTS.md                         # Auto-read root briefing: pointers, coding rules, commands, memory protocol
.agent/
  memory/
    MEMORY.md                     # Compact living snapshot (<150 lines): current state, invariants, next step
    ARCHITECTURE.md               # Package map, state machine diagram, data schemas, ownership map
    DECISIONS.md                  # Numbered ADRs (why key decisions were made so new chats don't undo them)
    ROADMAP.md                    # Phased milestone checklist ([ ] / [/] / [x])
    SESSION_HANDOFF.md            # Updated after each milestone: what shipped, tests run, gotchas, exact next task
```

**Protocol:** At the start of any new chat, read `AGENTS.md` + `MEMORY.md` + `SESSION_HANDOFF.md`. Before completing any milestone and pushing to GitHub, update `MEMORY.md`, `ROADMAP.md`, and `SESSION_HANDOFF.md` in the same commit.

---

## 9. Multi-Agent Specialization & Visualization Workflow

| Specialist Role | Ownership | Primary Verification |
|---|---|---|
| **1. Architect & Memory Keeper** | `AGENTS.md`, `.agent/memory/`, specs, ADRs, Gradle/CI contracts | Architecture & contract review |
| **2. Game Engine Specialist** | `domain/`, `data/`, `GameViewModel` + JVM unit tests | Strict TDD (`testDebugUnitTest`) |
| **3. Word Bank Curator** | `tools/wordbank/`, `assets/words_fr.json`, `SOURCES.md`, dataset tests | Validation script + dataset integrity test |
| **4. UI & Motion Specialist** | `ui/`, `audio/`, Compose `@Preview`s | Live visual review in **Android Compose Preview** pane |
| **5. QA, Performance & Visual Verifier** | Compose UI tests, Lint, R8 `minifiedDebug`, emulator testing | Boot `Medium_Phone_API_35` in **Android Device Hub**, walk full 3-round game via `android layout` & `android screen capture`, final code review |

---

## 10. Phased Roadmap

- **Milestone 0 — Environment, Repo & Memory Bootstrap**
  - Install `android` CLI, discover & install relevant official `android skills`, initialize Git + public GitHub repo `MatthieuHanania/times-up-android` (MIT License), create `AGENTS.md`, `.agent/memory/`, and GitHub Actions CI skeleton.
- **Milestone 1 — Project Scaffolding & First Visual Render**
  - Scaffold Kotlin + Compose Android project (API 35, `minSdk = 26`, portrait lock, `libs.versions.toml`, `AppContainer`, placeholder French `HomeScreen` + `@Preview`), verify `./gradlew assembleDebug`, render first preview in **Android Compose Preview**, and push to GitHub.
- **Milestone 2 — Game Engine & Data Layer (TDD)**
  - Implement `domain/` (`GameEngine`, `WordSelector`) and `data/` (`WordBankRepository`, `GamePreferencesRepository` with DataStore + match snapshot recovery) + `GameViewModel` with comprehensive unit tests.
- **Milestone 3 — Curated French Word Bank (2,500–3,500+ Words)**
  - Build `tools/wordbank/build_wordbank.py`, combine MIT open-source French party-game words + curated mimeable French seed packs, validate dataset quality, bundle `assets/words_fr.json`, and pass integrity tests.
- **Milestone 4 — Playful Compose UI & Swipe Physics**
  - Build `TimesUpTheme`, `SwipeableWordCard` (`graphicsLayer` physics), and all 7 French screens (`Home`, `Setup`, `RoundHub` with 3-button column, `TurnHandoff`, `TurnPlay`, `RoundSummary`, `Winner` with confetti) with `@Preview` renders visually reviewed in **Android Compose Preview**.
- **Milestone 5 — Audio, Haptics, R8 Verification & Live Emulator Walkthrough**
  - Wire `SoundPool` + haptics, run Compose UI tests + Android Lint + `minifiedDebug` R8 verification, boot `Medium_Phone_API_35` in **Android Device Hub**, run a full 3-round visual walkthrough via `android layout` & `android screen capture` (and mirror live for user), finalize memory handoff, and push to GitHub.

---

## 11. What's Left to the Builder

- Exact hex palette values, bundled rounded font selection (e.g., `Fredoka` / `Nunito` or Material expressive defaults), and swipe spring stiffness/damping curves.
- Specific CC0 or programmatically synthesized WAV/OGG sound effect assets for ding, whoosh, countdown tick, buzzer, and victory fanfare.
- Exact latest compatible Gradle, AGP, Kotlin, and Compose BOM patch versions (checked during Milestone 1).
- Internal Compose `testTag` naming and private helper structure within each package.
