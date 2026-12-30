# Time's Up! Android App Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a polished, offline-first, playful French single-phone pass-and-play **Time's Up!** Android app with a curated 2,500–3,500+ French word bank, Hermes-style Git-tracked memory, public GitHub CI, and live visual verification via Android Compose Preview and Android Device Hub.

**Architecture:** Single `:app` Gradle module using Kotlin + Jetpack Compose (Material 3) with strict package-level Clean Architecture (`domain` pure Kotlin state machine, `data` DataStore + bundled JSON asset, `audio` SoundPool/haptics, `di` manual `AppContainer`, `ui` UDF `GameViewModel` + stateless Compose screens). Multi-agent execution maps each task to its specialized domain role with independent review gates.

**Tech Stack:** Kotlin 2.x, Jetpack Compose + Material 3, Navigation Compose (type-safe `@Serializable` routes), Coroutines & `StateFlow`, Jetpack DataStore Preferences, `kotlinx.serialization`, Android `SoundPool`, Gradle Kotlin DSL + Version Catalog (`libs.versions.toml`), Python 3.12 (word bank & SFX generation scripts), JUnit + `kotlinx-coroutines-test` + Compose UI Test, GitHub Actions CI.

**Spec:** `docs/superpowers/specs/2026-12-30-times-up-design.md`

---

## Global Constraints

- Platform: Native Android, `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`, JDK 21.
- Package / App ID: `com.timesup.app`; display name: `Time's Up!`; orientation locked to `portrait`.
- Offline runtime: ZERO `android.permission.INTERNET` in `AndroidManifest.xml`.
- Language split: All user-facing strings, accessibility labels, and cards are in **French**; code, comments, docs, and memory files are in **English**.
- Pure Kotlin domain: ZERO `android.*` imports anywhere under `com.timesup.app.domain`.
- Swipe performance: Card drag `translationX`, `rotationZ`, and stamp alpha MUST read `Animatable.value` strictly inside `Modifier.graphicsLayer { ... }` (zero recomposition during drag frames).
- Public GitHub repo: `MatthieuHanania/times-up-android`, **MIT License**; never commit keystores, credentials, or CC-BY-SA/GPL corpora.
- Hermes memory discipline: Update `.agent/memory/MEMORY.md`, `ROADMAP.md`, and `SESSION_HANDOFF.md` at milestone completion before pushing.

---

## Review Focus

1. **App backgrounding / screen lock during an active turn:** If the user locks the phone or switches apps mid-turn, the countdown MUST auto-pause and hide the active word behind the pause overlay so no time is lost and nobody peeks on return. *(Pinned in Task 4 & Task 6)*
2. **Corrupt or schema-mismatched saved match snapshot:** If `savedMatchSnapshotJson` in DataStore cannot be deserialized, the repository MUST safely clear it and return `null` rather than crashing the app on launch. *(Pinned in Task 4)*
3. **Rapid double-swipe or last-card race condition:** Swiping or tapping frantically while a card exits—or when 0 cards remain—MUST never consume two cards at once or throw an out-of-bounds error. *(Pinned in Task 3, Task 6 & Task 8)*
4. **Blank or overlong custom team names:** Whitespace-only team names MUST normalize to `"Équipe 1"` / `"Équipe 2"` and names over 20 characters MUST be clamped cleanly so scoreboards never overflow. *(Pinned in Task 3 & Task 6)*
5. **R8 minification stripping `kotlinx.serialization` or Navigation Compose routes at runtime:** Debug unit tests alone do not catch R8 runtime failures; `minifiedDebug` MUST be built in CI and launched/walked through live on the emulator. *(Pinned in Task 2, Task 7 & Task 8)*

---

## File Map Overview

```text
AGENTS.md                                           # Root Hermes entry point for any new chat / PC
LICENSE                                             # MIT License
NOTICE                                              # Third-party dataset attributions
README.md                                           # Project overview & setup instructions
.gitignore                                          # Android/Gradle + local.properties + keystores
.github/workflows/ci.yml                            # CI: unit tests, lint, debug + minifiedDebug
.agent/memory/
  MEMORY.md | ARCHITECTURE.md | DECISIONS.md | ROADMAP.md | SESSION_HANDOFF.md
gradle/libs.versions.toml                           # Centralized dependency catalog
settings.gradle.kts | build.gradle.kts | gradle.properties
app/
  build.gradle.kts | proguard-rules.pro
  src/main/
    AndroidManifest.xml
    assets/words_fr.json                            # 2,500–3,500+ curated French words
    res/raw/sfx_*.wav                               # Synthesized CC0 low-latency SFX
    res/values/{strings.xml, themes.xml}
    java/com/timesup/app/
      TimesUpApplication.kt | MainActivity.kt
      di/AppContainer.kt
      domain/model/GameModels.kt
      domain/engine/{WordSelector.kt, GameEngine.kt}
      data/{WordBankRepository.kt, GamePreferencesRepository.kt}
      audio/{SoundFeedbackManager.kt, AndroidSoundFeedbackManager.kt}
      ui/
        GameViewModel.kt
        navigation/TimesUpNavHost.kt
        theme/{Color.kt, Type.kt, Shape.kt, Theme.kt}
        components/{SwipeableWordCard.kt, ScoreHeader.kt, CountdownTimer.kt, RoundButtonCard.kt, ConfettiOverlay.kt}
        screens/{HomeScreen.kt, SetupScreen.kt, RoundHubScreen.kt, TurnHandoffScreen.kt, TurnPlayScreen.kt, RoundSummaryScreen.kt, WinnerScreen.kt}
  src/test/java/com/timesup/app/
    domain/{WordSelectorTest.kt, GameEngineTest.kt}
    data/{GamePreferencesSnapshotTest.kt, WordBankIntegrityTest.kt}
    ui/GameViewModelTest.kt
  src/androidTest/java/com/timesup/app/
    FullGameFlowTest.kt
tools/
  wordbank/{build_wordbank.py, SOURCES.md, seeds/*.txt}
  audio/generate_sfx.py
```

---

### Task 1: Environment, Android CLI, Public GitHub Repo & Hermes Memory Bootstrap (Milestone 0)

**Specialist Role:** Architect & Memory Keeper

**Files:**
- Create: `.gitignore`, `LICENSE`, `NOTICE`, `README.md`, `AGENTS.md`, `.github/workflows/ci.yml`
- Create: `.agent/memory/MEMORY.md`, `.agent/memory/ARCHITECTURE.md`, `.agent/memory/DECISIONS.md`, `.agent/memory/ROADMAP.md`, `.agent/memory/SESSION_HANDOFF.md`

**Interfaces:**
- Consumes: `docs/superpowers/specs/2026-12-30-times-up-design.md`, GitHub CLI plugin (`MatthieuHanania`)
- Produces: Installed `android` CLI + official Android skills; initialized public repo `MatthieuHanania/times-up-android`; active Hermes memory system + CI workflow skeleton

- [ ] **Step 1: Install `android` CLI and initialize official Android skills**

Run on Windows PowerShell:
```powershell
curl.exe -fsSL https://dl.google.com/android/cli/latest/windows_x86_64/install.cmd -o "$env:TEMP\install_android_cli.cmd"
& "$env:TEMP\install_android_cli.cmd"
```
Verify `android --version`, run `android init` (pointing `--sdk` to `C:\Users\Matthieu\AppData\Local\Android\Sdk` if prompted), and check `android skills list` to note/install relevant Compose & Android best-practice skills.
Expected: `android --version` exits 0 and `android info` detects SDK at `C:\Users\Matthieu\AppData\Local\Android\Sdk`.

- [ ] **Step 2: Create repository root hygiene files (`.gitignore`, `LICENSE`, `NOTICE`, `README.md`, `.github/workflows/ci.yml`)**

- `.gitignore`: standard Android/Gradle ignores plus explicit `local.properties`, `keystore.properties`, `*.jks`, `*.keystore`, `tools/wordbank/sources/cache/`.
- `LICENSE`: MIT License (Copyright 2026 Matthieu Hanania).
- `NOTICE`: attribution stub ready for Task 5 word bank datasets.
- `README.md`: concise project overview, build/test commands, and link to `AGENTS.md`.
- `.github/workflows/ci.yml`: triggers on `push` & `pull_request` to `main`, sets up JDK 21 (Temurin) + Gradle cache, runs `./gradlew testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug` (guarded with `if [ -f ./gradlew ]` so Task 1 initial push stays green before Task 2 adds the wrapper).

- [ ] **Step 3: Create Hermes-style persistent memory (`AGENTS.md` + `.agent/memory/*`)**

- `AGENTS.md`: concise agent onboarding guide (read order: `AGENTS.md` → `.agent/memory/MEMORY.md` → `.agent/memory/SESSION_HANDOFF.md`, coding & performance rules, exact Gradle & `android` CLI commands, and mandatory milestone memory-update protocol).
- `.agent/memory/MEMORY.md`: compact (<150 lines) living state snapshot pointing to Milestone 0 complete / Milestone 1 next.
- `.agent/memory/ARCHITECTURE.md`: package map, state machine phases, layer ownership, and zero-`android.*`-in-domain rule.
- `.agent/memory/DECISIONS.md`: ADRs 001–006 recording every call from Spec Section 5.3 (Approach A, manual DI + DataStore, trailing-team-starts rule, unlimited passing, MIT + hybrid permissive word bank, `minifiedDebug` R8 + gitignored local keystore).
- `.agent/memory/ROADMAP.md`: Milestone 0–5 checklist with Milestone 0 marked `[x]`.
- `.agent/memory/SESSION_HANDOFF.md`: initial handoff noting installed `android` CLI version, SDK 35, and Task 2 as immediate next step.

- [ ] **Step 4: Initialize Git, create public GitHub repository, commit, and push**

Run:
```powershell
git init -b main
git add .gitignore LICENSE NOTICE README.md AGENTS.md .github .agent docs
git commit -m "chore: bootstrap repo, CI skeleton, design spec, plan, and Hermes memory"
& "C:\Users\Matthieu\.gemini\config\plugins\github\skills\github\scripts\gh.cmd" repo create MatthieuHanania/times-up-android --public --source=. --remote=origin --push
```
Expected: `gh repo view MatthieuHanania/times-up-android --json name,isPrivate,url` returns `isPrivate: false` and live GitHub URL.

---

### Task 2: Android Project Scaffolding, Build Types & First Compose Preview (Milestone 1)

**Specialist Role:** Architect & UI Foundation

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties`
- Create: `local.properties` *(gitignored, points `sdk.dir` to `C:\\Users\\Matthieu\\AppData\\Local\\Android\\Sdk`)*
- Create: `app/build.gradle.kts`, `app/proguard-rules.pro`, `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/res/values/strings.xml`, `app/src/main/res/values/themes.xml`
- Create: `app/src/main/java/com/timesup/app/TimesUpApplication.kt`, `app/src/main/java/com/timesup/app/di/AppContainer.kt`, `app/src/main/java/com/timesup/app/MainActivity.kt`
- Create: `app/src/main/java/com/timesup/app/ui/theme/Theme.kt`, `app/src/main/java/com/timesup/app/ui/screens/HomeScreen.kt` (initial placeholder + `@Preview`)
- Create: `app/src/main/assets/words_fr.json` (tiny 30-word valid French placeholder replaced in Task 5)
- Modify: `.github/workflows/ci.yml` (remove `gradlew` guard now that wrapper exists)

**Interfaces:**
- Consumes: SDK 35 + JDK 21 + `android` CLI
- Produces:
  - `TimesUpApplication.container: AppContainer`
  - `AppContainer` class in `com.timesup.app.di`
  - Gradle build types: `debug`, `minifiedDebug` (`isMinifyEnabled = true`, `isShrinkResources = true`, debug-signed), `release` (optional `keystore.properties` signing)
  - Working **Android Compose Preview** session for `com.timesup.app.ui.screens.HomeScreenKt.HomeScreenPreview`

- [ ] **Step 1: Scaffold Gradle Kotlin DSL + Version Catalog + Wrapper**

Create root Gradle configuration using latest stable versions compatible with `compileSdk = 35` and JDK 21 (verify compatibility with `android docs` or Gradle resolution): AGP 8.7+, Kotlin 2.1+, Compose BOM 2025+, Navigation Compose 2.8+, DataStore Preferences 1.1+, `kotlinx-serialization-json` 1.7+, `kotlinx-coroutines` 1.9+, JUnit 4 + `kotlinx-coroutines-test` + Compose UI Test.
Pin in `app/build.gradle.kts`:
- `namespace = "com.timesup.app"`, `applicationId = "com.timesup.app"`, `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`
- `buildTypes`: `debug`, `minifiedDebug` (initWith release, `signingConfig = signingConfigs.getByName("debug")`, `matchingFallbacks += listOf("release", "debug")`), `release` (reads optional `keystore.properties` if file exists, otherwise leaves unsigned without failing local/CI configure)
- Enable Compose (`kotlin.plugin.compose`) and `kotlinx.serialization`.

- [ ] **Step 2: Configure `AndroidManifest.xml`, resources, `AppContainer`, and placeholder `HomeScreen`**

- `AndroidManifest.xml`: `android:name=".TimesUpApplication"`, `MainActivity` with `android:screenOrientation="portrait"`, `android:exported="true"`, NO `INTERNET` permission.
- `strings.xml`: French `app_name = Time's Up!`.
- `HomeScreen.kt`: initial French placeholder (`"Time's Up!"`, `"Nouvelle partie"` button) + `@Preview(showBackground = true) fun HomeScreenPreview()`.

- [ ] **Step 3: Build and verify all Gradle targets**

Run:
```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug
```
Expected: `BUILD SUCCESSFUL` with 0 Lint errors.

- [ ] **Step 4: Verify live visualization in Android Compose Preview**

Using the `compose-preview` skill HTTP API (`POST /api/session` with `X-Sidecar-Conversation` header), render `com.timesup.app.ui.screens.HomeScreenKt.HomeScreenPreview` against `gradle://.?:app@debug`, and inspect the rendered PNG via `read_file` to confirm the preview pipeline works. (If the sidecar isn't started yet, prompt the user once to open the **Android Compose Preview** pane or verify once opened.)

- [ ] **Step 5: Update Hermes memory, commit, and push**

Update `.agent/memory/MEMORY.md`, `ROADMAP.md` (Milestone 1 `[x]`), and `SESSION_HANDOFF.md`.
Run:
```powershell
git add -A
git commit -m "feat: scaffold Android Compose project with minifiedDebug R8 build and initial preview"
git push origin main
```

---

### Task 3: Pure Kotlin Domain Layer — Models, `WordSelector` & `GameEngine` (Milestone 2A — Strict TDD)

**Specialist Role:** Game Engine Specialist

**Files:**
- Create: `app/src/main/java/com/timesup/app/domain/model/GameModels.kt`
- Create: `app/src/main/java/com/timesup/app/domain/engine/WordSelector.kt`
- Create: `app/src/main/java/com/timesup/app/domain/engine/GameEngine.kt`
- Test: `app/src/test/java/com/timesup/app/domain/WordSelectorTest.kt`
- Test: `app/src/test/java/com/timesup/app/domain/GameEngineTest.kt`

**Interfaces:**
- Consumes: Kotlin stdlib + `kotlinx.serialization` ONLY (ZERO `android.*` imports)
- Produces:
  - `@Serializable enum class TeamId { TEAM_1, TEAM_2 }` (with `fun opponent(): TeamId`)
  - `@Serializable enum class RoundType(val number: Int) { FREE_DESCRIPTION(1), ONE_WORD(2), MIME(3) }`
  - `@Serializable data class Team(val id: TeamId, val name: String)`
  - `@Serializable data class WordCard(val id: String, val text: String)`
  - `@Serializable data class GameConfig(val wordCount: Int = 40, val turnDurationSeconds: Int = 30, val team1Name: String = "Équipe 1", val team2Name: String = "Équipe 2")`
  - `@Serializable data class RoundScore(val roundType: RoundType, val team1Points: Int, val team2Points: Int)`
  - `enum class RoundStatus { LOCKED, ACTIVE, COMPLETED }`
  - `@Serializable data class TurnState(val activeTeam: TeamId, val remainingSeconds: Int, val guessedThisTurn: Int, val isPaused: Boolean = false)`
  - `@Serializable sealed interface GamePhase { RoundHub; TurnHandoff(val nextTeam: TeamId, val previousTeam: TeamId?, val previousTurnGuessed: Int?); TurnPlay(val turn: TurnState); RoundSummary(val completedRound: RoundType); Winner }`
  - `@Serializable data class MatchState(val config: GameConfig, val team1: Team, val team2: Team, val matchPool: List<WordCard>, val currentRound: RoundType, val completedRounds: List<RoundScore>, val currentRoundDeck: List<WordCard>, val currentRoundTeam1Points: Int, val currentRoundTeam2Points: Int, val lastTurnTeam: TeamId?, val phase: GamePhase)` + computed helpers `totalScore(teamId: TeamId): Int`, `roundStatus(roundType: RoundType): RoundStatus`, `winnerTeamId(): TeamId?` (`null` on tie)
  - `data class WordSelectionResult(val selectedWords: List<WordCard>, val updatedSeenIds: Set<String>, val historyWasReset: Boolean)`
  - `class WordSelector { fun selectWords(allWords: List<WordCard>, seenWordIds: Set<String>, count: Int, random: Random = Random.Default): WordSelectionResult }`
  - `data class SwipeResult(val state: MatchState, val singleCardBounce: Boolean = false)`
  - `class GameEngine { fun normalizeTeamName(raw: String, fallback: String): String; fun startMatch(config: GameConfig, selectedWords: List<WordCard>, random: Random = Random.Default): MatchState; fun enterCurrentRound(state: MatchState): MatchState; fun startTurn(state: MatchState): MatchState; fun swipeGuessed(state: MatchState): MatchState; fun swipePassed(state: MatchState): SwipeResult; fun onTimerTick(state: MatchState): MatchState; fun onTimerExpired(state: MatchState): MatchState; fun pauseTurn(state: MatchState): MatchState; fun resumeTurn(state: MatchState): MatchState; fun continueAfterRoundSummary(state: MatchState, random: Random = Random.Default): MatchState }`

- [ ] **Step 1: Write failing unit tests for `WordSelector`**

In `WordSelectorTest.kt`, assert:
- `selectsExactCountFromUnseenWordsFirst`: given 20 words and 10 seen, selecting 5 returns 5 unseen words and adds them to `updatedSeenIds` with `historyWasReset == false`.
- `resetsHistoryWithoutDuplicatesWhenUnseenPoolExhausted`: given 15 words and 12 seen, selecting 10 returns all 3 unseen + 7 distinct words from the previously seen set (`selectedWords.distinctBy { it.id }.size == 10`), `historyWasReset == true`, and `updatedSeenIds == selectedWords.map { it.id }.toSet()`.
- `rejectsCountOutOfBoundsOrExceedingPool`: throws `IllegalArgumentException` for `count < 10`, `count > 100`, or `count > allWords.size`.

- [ ] **Step 2: Run `WordSelectorTest` to verify failure**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.timesup.app.domain.WordSelectorTest"`
Expected: FAIL (unresolved symbols).

- [ ] **Step 3: Implement `GameModels.kt` and `WordSelector.kt`**

Implement the exact model signatures above and `WordSelector.selectWords` (pure Kotlin, injectable `Random`).

- [ ] **Step 4: Run `WordSelectorTest` to verify pass**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.timesup.app.domain.WordSelectorTest"`
Expected: PASS.

- [ ] **Step 5: Write failing unit tests for `GameEngine`**

In `GameEngineTest.kt`, write tests pinning every gameplay rule and Review Focus item:
- `startMatchInitializesRound1ActiveAndRounds2And3Locked`: verifies `roundStatus(FREE_DESCRIPTION) == ACTIVE`, `ONE_WORD == LOCKED`, `MIME == LOCKED`, `phase == RoundHub`, and `team1`/`team2` normalized names.
- `normalizeTeamNameHandlesBlankAndClampsAt20Chars` *(Review Focus #4)*: `"   "` → `"Équipe 1"`; 30-char string → trimmed to 20 chars.
- `swipeGuessedRemovesTopCardAddsPointAndEndsRoundOnLastCard`: guessing removes top card, increments active team's round points and `guessedThisTurn`; guessing the last remaining card transitions to `RoundSummary(FREE_DESCRIPTION)` after R1/R2 and `Winner` after R3 immediately even when `remainingSeconds > 0`.
- `swipePassedAllowedInAllThreeRoundsMovesCardToBottom`: in R1, R2, and R3 with >=2 cards, `swipePassed` moves `deck[0]` to `deck.last()`, leaves score unchanged, returns `singleCardBounce == false`.
- `swipePassedOnSingleRemainingCardBouncesWithoutMutatingDeck`: with 1 card left, `swipePassed` returns `singleCardBounce == true` and identical deck.
- `rapidSwipeWhenDeckEmptyIsNoOp` *(Review Focus #3)*: calling `swipeGuessed` or `swipePassed` outside `TurnPlay` or on an empty deck returns `state` unchanged without throwing.
- `onTimerExpiredReturnsActiveCardToBottomAndSwitchesTeam`: active card moves to bottom of `currentRoundDeck`, transitions to `TurnHandoff(nextTeam = activeTeam.opponent(), previousTeam = activeTeam, previousTurnGuessed = guessedThisTurn)`.
- `pauseAndResumeTogglePauseFlagWithoutLosingSeconds`: `pauseTurn` sets `isPaused = true`; `onTimerTick` while paused does not decrement `remainingSeconds`; `resumeTurn` restores `isPaused = false`.
- `continueAfterRoundSummaryReshufflesFullPoolAndTrailingTeamStartsNextRound`: verifies full `matchPool.size` cards restored in `currentRoundDeck`, next round becomes `ACTIVE`, completed round becomes `COMPLETED`, trailing team starts next round; when tied, `lastTurnTeam.opponent()` starts.
- `winnerDetectsHigherTotalOrTie`: verifies `winnerTeamId()` returns winning `TeamId` or `null` when totals are equal across all 3 rounds.

- [ ] **Step 6: Run `GameEngineTest` to verify failure**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.timesup.app.domain.GameEngineTest"`
Expected: FAIL.

- [ ] **Step 7: Implement `GameEngine.kt` and verify pure Kotlin isolation**

Implement all `GameEngine` transitions deterministically. Verify zero `android.*` imports exist in `app/src/main/java/com/timesup/app/domain/`.

- [ ] **Step 8: Run full domain tests and commit**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: All `WordSelectorTest` & `GameEngineTest` cases PASS.
```powershell
git add app/src/main/java/com/timesup/app/domain app/src/test/java/com/timesup/app/domain
git commit -m "feat(domain): implement pure Kotlin GameEngine and WordSelector with TDD"
```

---

### Task 4: Data Layer (`WordBankRepository`, `GamePreferencesRepository`) & `GameViewModel` (Milestone 2B — TDD)

**Specialist Role:** Game Engine Specialist

**Files:**
- Create: `app/src/main/java/com/timesup/app/data/WordBankRepository.kt`
- Create: `app/src/main/java/com/timesup/app/data/GamePreferencesRepository.kt`
- Create: `app/src/main/java/com/timesup/app/audio/SoundFeedbackManager.kt`
- Create: `app/src/main/java/com/timesup/app/ui/GameViewModel.kt`
- Modify: `app/src/main/java/com/timesup/app/di/AppContainer.kt`
- Test: `app/src/test/java/com/timesup/app/data/GamePreferencesSnapshotTest.kt`
- Test: `app/src/test/java/com/timesup/app/ui/GameViewModelTest.kt`

**Interfaces:**
- Consumes: Task 3 `domain.model.*`, `GameEngine`, `WordSelector`
- Produces:
  - `interface WordBankRepository { suspend fun loadWords(): List<WordCard> }` + `AssetWordBankRepository(context: Context, ioDispatcher: CoroutineDispatcher)`
  - `data class UserPreferences(val soundEnabled: Boolean = true, val lastWordCount: Int = 40, val lastTurnDurationSeconds: Int = 30, val team1Name: String = "Équipe 1", val team2Name: String = "Équipe 2", val seenWordIds: Set<String> = emptySet())`
  - `interface GamePreferencesRepository { val preferences: Flow<UserPreferences>; suspend fun setSoundEnabled(enabled: Boolean); suspend fun saveLastConfig(config: GameConfig); suspend fun updateSeenWordIds(ids: Set<String>); suspend fun saveMatchSnapshot(state: MatchState); suspend fun loadMatchSnapshot(): MatchState?; suspend fun clearMatchSnapshot() }` + `DataStoreGamePreferencesRepository`
  - `interface SoundFeedbackManager { fun onGuessed(); fun onPassed(); fun onCountdownTick(); fun onTimeUp(); fun onRoundComplete(); fun onVictory(); fun setEnabled(enabled: Boolean); fun release() }` + `NoOpSoundFeedbackManager`
  - `@Immutable data class GameUiState(val screen: AppScreen, val soundEnabled: Boolean, val hasSavedMatch: Boolean, val setupConfig: GameConfig, val matchState: MatchState?, val singleCardBounceEventId: Long = 0L, val isLoading: Boolean = false, val errorMessage: String? = null)`
  - `enum class AppScreen { HOME, SETUP, ROUND_HUB, TURN_HANDOFF, TURN_PLAY, ROUND_SUMMARY, WINNER }`
  - `class GameViewModel(wordBankRepository, preferencesRepository, gameEngine, wordSelector, soundFeedbackManager, tickerDispatcher)`: actions `openSetup()`, `resumeSavedMatch()`, `toggleSound()`, `updateSetupConfig(...)`, `startNewMatch()`, `startActiveRound()`, `startTurn()`, `onSwipeGuessed()`, `onSwipePassed()`, `pauseTurn()`, `resumeTurn()`, `onAppBackgrounded()`, `continueAfterRoundSummary()`, `playAgain()`, `quitToHome()`

- [ ] **Step 1: Write failing tests for corrupt snapshot resilience (`GamePreferencesSnapshotTest.kt`)**

Pin **Review Focus #2**:
- `corruptSnapshotJsonClearsStorageAndReturnsNull`: feed malformed JSON (`"{corrupt"`) to snapshot decoder helper / fake DataStore wrapper and verify `loadMatchSnapshot()` returns `null` and invokes `clearMatchSnapshot()` without throwing.
- `validMatchStateRoundTripsThroughJson`: serialize and deserialize a mid-round `MatchState` and assert equality.

- [ ] **Step 2: Write failing tests for `GameViewModel` (`GameViewModelTest.kt`)**

Using fakes (`FakeWordBankRepository`, `FakeGamePreferencesRepository`, `RecordingSoundFeedbackManager`) and `StandardTestDispatcher`:
- `countdownTicksEverySecondFiresUrgentTicksAt5SecondsAndExpiresAtZero`: start a 10s turn, `advanceTimeBy(10_000)` → verifies `onCountdownTick()` fires at 5..1s, `onTimeUp()` fires at 0s, transitions to `TURN_HANDOFF` for `TEAM_2`, and saves match snapshot.
- `onAppBackgroundedAutoPausesActiveTurnAndFreezesTimer` *(Review Focus #1)*: advance 3s into a turn, call `onAppBackgrounded()`, advance 10s → verifies `isPaused == true` and `remainingSeconds` did NOT decrease; `resumeTurn()` resumes countdown.
- `resumeSavedMatchRestoresSnapshotFromHome`: seed fake prefs with saved `MatchState` in `RoundHub` → `hasSavedMatch == true` → `resumeSavedMatch()` navigates to `ROUND_HUB` with exact scores/round intact.
- `quitToHomeClearsSavedSnapshotAndStopsTimer`: verifies `clearMatchSnapshot()` called and `hasSavedMatch == false`.
- `lastCardGuessedTriggersRoundCompleteSoundAndPersistsSnapshot`: verifies `onRoundComplete()` (R1/R2) and `onVictory()` + `clearMatchSnapshot()` (R3).

- [ ] **Step 3: Run tests to verify failure**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.timesup.app.data.*" --tests "com.timesup.app.ui.GameViewModelTest"`
Expected: FAIL.

- [ ] **Step 4: Implement `WordBankRepository`, `GamePreferencesRepository`, `SoundFeedbackManager`, `GameViewModel`, and wire `AppContainer`**

Implement clean DataStore persistence (`stringPreferencesKey`, `booleanPreferencesKey`, `intPreferencesKey`, `stringSetPreferencesKey`) with `runCatching` snapshot parsing that clears corrupt JSON, `Dispatchers.IO` JSON asset loading with in-memory cache, and `GameViewModel` timer job cancelled cleanly on pause/end/quit.

- [ ] **Step 5: Run all JVM unit tests and commit**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: All domain, data, and ViewModel tests PASS.
```powershell
git add app/src/main/java/com/timesup/app/data app/src/main/java/com/timesup/app/audio app/src/main/java/com/timesup/app/ui/GameViewModel.kt app/src/main/java/com/timesup/app/di/AppContainer.kt app/src/test
git commit -m "feat(data,vm): add DataStore persistence, snapshot recovery, and GameViewModel timer loop"
```

---

### Task 5: Curated French Word Bank Pipeline — 2,500–3,500+ Playable Words (Milestone 3)

**Specialist Role:** Word Bank Curator

**Files:**
- Create: `tools/wordbank/build_wordbank.py`
- Create: `tools/wordbank/SOURCES.md`
- Create: `tools/wordbank/seeds/personnalites.txt`, `cinema_series_fictions.txt`, `animaux_nature.txt`, `objets_quotidien.txt`, `metiers_actions_sports.txt`, `lieux_nourriture_culture.txt`
- Modify: `app/src/main/assets/words_fr.json` (generated by script, >= 2,500 curated words)
- Modify: `NOTICE` (add MIT attribution for any external permissive dataset used)
- Test: `app/src/test/java/com/timesup/app/data/WordBankIntegrityTest.kt`

**Interfaces:**
- Consumes: `WordCard` JSON schema `[{"id": "w_0001", "text": "Tour Eiffel"}, ...]`
- Produces: Validated offline `app/src/main/assets/words_fr.json` (>= 2,500 unique, concrete, mimeable French cards) + reproducible `build_wordbank.py`

- [ ] **Step 1: Write failing `WordBankIntegrityTest.kt`**

Test reads `app/src/main/assets/words_fr.json` directly via file/test resource and asserts:
- Valid JSON decoding into `List<WordCard>`.
- `words.size >= 2500` (fails against Task 2's 30-word placeholder).
- Zero duplicate IDs (`distinctBy { it.id }.size == words.size`).
- Zero duplicate normalized texts (Unicode NFD stripped diacritics + lowercase + collapsed whitespace).
- Every `text` is trimmed, length in `2..32`, contains no control characters or profanity blocklist tokens.

- [ ] **Step 2: Run `WordBankIntegrityTest` to verify failure**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.timesup.app.data.WordBankIntegrityTest"`
Expected: FAIL (`expected >= 2500 but was 30`).

- [ ] **Step 3: Build curated French seed packs + `tools/wordbank/build_wordbank.py` + `SOURCES.md`**

- Author rich, genuinely fun, mimeable French seed packs under `tools/wordbank/seeds/` (celebrities/historical figures, movies/TV/cartoons/heroes, animals/nature, everyday concrete objects, jobs/sports/actions, landmarks/foods/French pop culture) and optionally ingest filtered concrete entries from `Naereen/Free-dictionnaries-for-Pictionnary` (MIT License, documented in `SOURCES.md` & `NOTICE`; strictly NO CC-BY-SA or GPL sources).
- Implement `tools/wordbank/build_wordbank.py` (Python 3.12): NFC normalization, case/accent-insensitive deduplication preserving proper French accents, length `2..32` filter, abstract/unplayable blocklist, deterministic sorted output to `app/src/main/assets/words_fr.json`, and `--verify` flag printing count & category stats + random sample of 30 words for human spot-checking.

- [ ] **Step 4: Run builder script, spot-check sample, and pass `WordBankIntegrityTest`**

Run:
```powershell
python tools/wordbank/build_wordbank.py --verify
.\gradlew.bat testDebugUnitTest --tests "com.timesup.app.data.WordBankIntegrityTest"
```
Expected: `>= 2500` clean French words generated, random sample looks genuinely fun & mimeable, `WordBankIntegrityTest` PASS.

- [ ] **Step 5: Update Hermes memory, commit, and push**

Update `.agent/memory/MEMORY.md`, `ROADMAP.md` (Milestone 3 `[x]`), and `SESSION_HANDOFF.md`.
```powershell
git add tools/wordbank app/src/main/assets/words_fr.json NOTICE app/src/test/java/com/timesup/app/data/WordBankIntegrityTest.kt .agent/memory
git commit -m "feat(wordbank): build curated 2500+ French mimeable word bank pipeline and integrity tests"
git push origin main
```

---

### Task 6: Playful French Compose Theme, Physics Swipe Card & All 7 Screens + Compose Previews (Milestone 4)

**Specialist Role:** UI & Motion Specialist

**Files:**
- Create: `app/src/main/java/com/timesup/app/ui/theme/{Color.kt, Type.kt, Shape.kt}` (modify `Theme.kt`)
- Create: `app/src/main/java/com/timesup/app/ui/components/{SwipeableWordCard.kt, ScoreHeader.kt, CountdownTimer.kt, RoundButtonCard.kt, ConfettiOverlay.kt}`
- Modify: `app/src/main/java/com/timesup/app/ui/screens/HomeScreen.kt`
- Create: `app/src/main/java/com/timesup/app/ui/screens/{SetupScreen.kt, RoundHubScreen.kt, TurnHandoffScreen.kt, TurnPlayScreen.kt, RoundSummaryScreen.kt, WinnerScreen.kt}`
- Create: `app/src/main/java/com/timesup/app/ui/navigation/TimesUpNavHost.kt`
- Modify: `app/src/main/java/com/timesup/app/MainActivity.kt`

**Interfaces:**
- Consumes: Task 4 `GameViewModel`, `GameUiState`, `AppScreen`, `domain.model.*`
- Produces: Complete French playful Compose UI across all 7 screens + stable `testTag`s for Task 8 (`home_start_button`, `setup_word_count_20`..`60`, `setup_start_button`, `round_button_1`..`3`, `handoff_start_button`, `turn_word_card`, `turn_pass_button`, `turn_guessed_button`, `turn_pause_button`, `pause_overlay`, `summary_continue_button`, `winner_banner`, `winner_replay_button`) + `@Preview` functions for every screen

- [ ] **Step 1: Build playful `TimesUpTheme` and reusable components**

- `Color.kt` / `Type.kt` / `Shape.kt` / `Theme.kt`: warm energetic party palette, Coral (`#FF5A36`) for Team 1, Electric Teal (`#00A896`) for Team 2, Sunshine Gold (`#FFB703`) accents, bold expressive display typography, generous rounded corners (24–28dp cards, pill buttons).
- `SwipeableWordCard.kt`:
  - Uses `Animatable(0f)` for horizontal offset + `detectDragGestures`.
  - Reads offset **exclusively** inside `Modifier.graphicsLayer { translationX = ...; rotationZ = ... }` and stamp `graphicsLayer { alpha = ... }` (zero recomposition during drag!).
  - Drag right (>35% width or fast fling): tilts right, green **`TROUVÉ !`** stamp, flies out (~180ms with input lock) → invokes `onGuessed()`.
  - Drag left (>35% width or fast fling): tilts left, amber **`PASSER`** stamp, flies out (~180ms with input lock) → invokes `onPassed()`.
  - Exposes trigger hook so bottom accessible `Passer` / `Trouvé` buttons run the same animated exit.
  - Handles `singleCardBounceEventId` with spring shake + subtle French hint `"Dernière carte de la manche !"`.
  - Auto-scales card word font size (`maxLines = 3`, shrinks cleanly from `36.sp` down to `22.sp` for long phrases).
- `ScoreHeader.kt`, `CountdownTimer.kt` (smooth animated progress + urgent red pulse <=5s), `RoundButtonCard.kt` (Active vibrant / Locked grayed+padlock `enabled = false` / Completed checkmark+round score `enabled = false`), `ConfettiOverlay.kt` (`Canvas` particle celebration).

- [ ] **Step 2: Implement all 7 stateless French screens + `@Preview` functions**

Implement each screen per Spec Section 5.2 with exact French labels and `@Preview` functions:
1. `HomeScreen`: animated card motif, `Nouvelle partie`, conditional `Reprendre la partie`, sound toggle.
2. `SetupScreen`: word count chips (`20`, `30`, `40`, `60`) + `- / +` stepper (`10..100`), team name fields (max 20 chars), timer chips (`30 s`, `45 s`, `60 s`), `C'est parti !`.
3. `RoundHubScreen`: cumulative `ScoreHeader` + **3 vertical column `RoundButtonCard`s** (`Manche 1 — Description libre`, `Manche 2 — Un seul mot`, `Manche 3 — Mime`) + Quit confirmation dialog (`"Quitter la partie en cours ?"`).
4. `TurnHandoffScreen`: full team-colored banner `"Au tour de [Nom] !"`, round chip, remaining cards, previous turn summary pill, **no word card shown**, `Prêt ! Lancer le chrono`.
5. `TurnPlayScreen`: HUD + `SwipeableWordCard` + accessible `Passer` / `Trouvé` fallback buttons + Pause modal (`"Partie en pause"`) obscuring the word card + `BackHandler` → `onPause()` + `LifecycleEventEffect(Lifecycle.Event.ON_PAUSE)` → `onAppBackgrounded()` *(Review Focus #1)*.
6. `RoundSummaryScreen`: `"Fin de la Manche X !"`, round + cumulative scores, `Continuer`.
7. `WinnerScreen`: `ConfettiOverlay`, trophy winner banner (`"[Équipe] remporte la partie !"`) or tie banner (`"Égalité parfaite !"`), round-by-round breakdown table, `Nouvelle partie` & `Accueil`.

- [ ] **Step 3: Wire `TimesUpNavHost.kt` and `MainActivity.kt`**

Wire `edgeToEdge()`, `TimesUpTheme`, `GameViewModel` from `AppContainer`, and clean animated transitions driven by `GameUiState.screen`.

- [ ] **Step 4: Build and visually verify all screens via Android Compose Preview**

Run: `.\gradlew.bat assembleDebug testDebugUnitTest lintDebug`
Then render key `@Preview` functions via the **Android Compose Preview** sidecar (`POST /api/session`) and inspect the rendered PNGs with `read_file` to verify playful aesthetics, French copy legibility, locked vs. unlocked 3-button column clarity, and zero text clipping:
- `HomeScreenPreview`, `SetupScreenPreview`, `RoundHubScreenPreview`, `TurnHandoffScreenPreview`, `TurnPlayScreenPreview`, `RoundSummaryScreenPreview`, `WinnerScreenPreview`.
Fix any visual issues immediately and re-render.

- [ ] **Step 5: Update Hermes memory, commit, and push**

Update `.agent/memory/MEMORY.md`, `ROADMAP.md` (Milestone 4 `[x]`), and `SESSION_HANDOFF.md`.
```powershell
git add app/src/main/java/com/timesup/app/ui app/src/main/java/com/timesup/app/MainActivity.kt .agent/memory
git commit -m "feat(ui): implement playful French Compose theme, swipe card physics, and all 7 game screens"
git push origin main
```

---

### Task 7: Low-Latency Audio (`SoundPool`), Haptics & R8 ProGuard Hardening (Milestone 5A)

**Specialist Role:** UI & Motion Specialist / Performance Engineer

**Files:**
- Create: `tools/audio/generate_sfx.py`
- Create: `app/src/main/res/raw/{sfx_guessed.wav, sfx_passed.wav, sfx_tick.wav, sfx_buzzer.wav, sfx_round_win.wav, sfx_victory.wav}`
- Create: `app/src/main/java/com/timesup/app/audio/AndroidSoundFeedbackManager.kt`
- Modify: `app/src/main/java/com/timesup/app/di/AppContainer.kt`
- Modify: `app/proguard-rules.pro`

**Interfaces:**
- Consumes: `SoundFeedbackManager` interface from Task 4
- Produces: Preloaded low-latency `AndroidSoundFeedbackManager` + R8 keep rules for `kotlinx.serialization` & Navigation Compose

- [ ] **Step 1: Generate clean CC0 synthesized sound effects**

Create and run `tools/audio/generate_sfx.py` (Python 3.12 stdlib `wave` + `math` — zero external dependencies) producing 6 crisp, pleasant, short mono 22kHz WAV files in `app/src/main/res/raw/`:
- `sfx_guessed.wav` (bright ascending 2-note chime)
- `sfx_passed.wav` (soft downward whoosh/pop)
- `sfx_tick.wav` (subtle woodblock tick for final 5 seconds)
- `sfx_buzzer.wav` (friendly game-show time-up buzzer)
- `sfx_round_win.wav` (short triumphant arpeggio)
- `sfx_victory.wav` (celebratory fanfare chord progression)

- [ ] **Step 2: Implement `AndroidSoundFeedbackManager` and wire into `AppContainer`**

Use `SoundPool.Builder()` (`USAGE_GAME`, `CONTENT_TYPE_SONIFICATION`, `maxStreams = 4`) + `Vibrator`/`VibratorManager` haptic pulses (gracefully no-op if unavailable), honoring `setEnabled(enabled)`.

- [ ] **Step 3: Add R8 keep rules and verify `minifiedDebug` build**

Update `app/proguard-rules.pro` with explicit keep rules for `com.timesup.app.domain.model.**` serializers and Navigation Compose route classes.
Run:
```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug
```
Expected: `BUILD SUCCESSFUL` with zero errors; inspect `app/build/outputs/apk/minifiedDebug/` APK exists.

- [ ] **Step 4: Commit**

```powershell
git add tools/audio app/src/main/res/raw app/src/main/java/com/timesup/app/audio app/src/main/java/com/timesup/app/di/AppContainer.kt app/proguard-rules.pro
git commit -m "feat(audio,r8): add SoundPool game SFX, haptics, and R8 serialization keep rules"
```

---

### Task 8: Instrumented UI Tests, Live Emulator Walkthrough (Device Hub), Final Review & Release Push (Milestone 5B)

**Specialist Role:** QA, Performance & Visual Verifier

**Files:**
- Create: `app/src/androidTest/java/com/timesup/app/FullGameFlowTest.kt`
- Modify: `.agent/memory/{MEMORY.md, ARCHITECTURE.md, ROADMAP.md, SESSION_HANDOFF.md}`

**Interfaces:**
- Consumes: Complete app (`debug` + `minifiedDebug` APKs), `Medium_Phone_API_35` AVD, `android` CLI & Android Device Hub
- Produces: Passing instrumented UI test suite, verified live 3-round visual walkthrough on `minifiedDebug` (R8), final code review sign-off, and up-to-date GitHub `main`

- [ ] **Step 1: Write end-to-end Compose UI test (`FullGameFlowTest.kt`)**

Verify on-device/emulator:
- Launch Home → tap `Nouvelle partie` → select minimal count (e.g. 10 words via stepper) → tap `C'est parti !`.
- On `RoundHubScreen`: assert `round_button_1` is enabled and `round_button_2`, `round_button_3` are disabled.
- Tap `round_button_1` → verify `TurnHandoffScreen` does NOT show a word card → tap `Prêt ! Lancer le chrono`.
- On `TurnPlayScreen`: verify pause button shows `pause_overlay` and hides word card; resume; pass once (`turn_pass_button`); guess all cards (`turn_guessed_button`) → transitions to `RoundSummaryScreen`.
- Tap `Continuer` → verify `round_button_1` completed/disabled, `round_button_2` now enabled, `round_button_3` still disabled.
- Complete Rounds 2 and 3 → verify `WinnerScreen` displays `winner_banner` and `Nouvelle partie` button.

- [ ] **Step 2: Boot `Medium_Phone_API_35` emulator and run instrumented UI tests**

Check `android emulator list` / `adb devices`; start `Medium_Phone_API_35` if offline and wait for `sys.boot_completed == 1`.
Run:
```powershell
.\gradlew.bat connectedDebugAndroidTest
```
Expected: `FullGameFlowTest` PASS.

- [ ] **Step 3: Install and visually walk through `minifiedDebug` (R8) live on emulator *(Review Focus #5)***

Install `minifiedDebug` APK (`.\gradlew.bat installMinifiedDebug`) and launch `com.timesup.app/.MainActivity`.
Using `android layout` and `android screen capture` (following `android-cli/references/interact.md`), walk through a live 3-round game (Home → Setup → Round Hub → Turn Handoff → Swipe right & left → Round Summary → Round 2 unlocked → Round 3 → Winner), inspect screenshots with `read_file`, and confirm zero crashes/exceptions in `adb logcat`.

- [ ] **Step 4: Run final whole-branch verification, update Hermes memory, and push**

Run:
```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleMinifiedDebug
```
Update `.agent/memory/{MEMORY.md, ARCHITECTURE.md, ROADMAP.md, SESSION_HANDOFF.md}` marking all milestones `[x]`, recording test results, APK build commands, and how to continue from another computer.
```powershell
git add -A
git commit -m "test(e2e): add full 3-round Compose UI tests and finalize Milestone 5 verification"
git push origin main
```
Verify GitHub Actions CI run passes (`gh run list -R MatthieuHanania/times-up-android --limit 3`) and remind the user they can open the **Android Device Hub** pane and click **Mirror** on `Medium_Phone_API_35` to try the running app live!
