# SESSION_HANDOFF.md — Milestone 2 -> Milestone 3

- **Date:** 2026-12-30
- **Completed Milestone:** Milestone 2 — Pure Kotlin Game Engine (Task 3) & Data Layer / `GameViewModel` (Task 4)
- **Repository:** `https://github.com/MatthieuHanania/times-up-android` (`main` branch, Public, MIT License)

## What Shipped in Milestone 2

1. **Task 3 — Pure Kotlin Domain Layer (`d435056`):**
   - `domain/model/GameModels.kt`: immutable `@Serializable` models (`TeamId`, `RoundType`, `Team`, `WordCard`, `GameConfig`, `RoundScore`, `RoundStatus`, `TurnState`, `GamePhase`, `MatchState`).
   - `domain/engine/WordSelector.kt`: unseen-first selection in `10..100` bounds with duplicate-free history reset when unseen pool is exhausted.
   - `domain/engine/GameEngine.kt`: deterministic state machine (team name normalization, unlimited passing, single-card bounce, timer tick/expiry card rotation, pause/resume, trailing-team round starter with opponent tie-breaker, winner detection).
   - Zero `android.*` imports verified across `com.timesup.app.domain`.
2. **Task 4 — Data Layer, Audio Interface, `GameViewModel` & DI Wiring:**
   - `audio/SoundFeedbackManager.kt`: `SoundFeedbackManager` interface + `NoOpSoundFeedbackManager` (Task 7 adds `AndroidSoundFeedbackManager`).
   - `data/WordBankRepository.kt`: `AssetWordBankRepository` reading `assets/words_fr.json` on `Dispatchers.IO` with thread-safe `Mutex` in-memory cache.
   - `data/GamePreferencesRepository.kt`: `UserPreferences`, `GamePreferencesRepository`, pure-Kotlin `MatchSnapshotCodec` (encode/decode/`loadAndRecover` clearing corrupt or schema-mismatched JSON safely without throwing), `timesUpDataStore` delegate, and `DataStoreGamePreferencesRepository` with `IOException` fallback.
   - `ui/GameViewModel.kt`: `AppScreen`, `@Immutable GameUiState`, full action surface, preferences hydration on `HOME` before user edits, forced pause when resuming a `TurnPlay` snapshot, 1-second coroutine countdown loop with urgent ticks at `1..5`s and double-checked non-paused expiry, immediate timer cancellation on `pauseTurn()`/`onAppBackgrounded()`/`quitToHome()`/`playAgain()`/`onCleared()`.
   - `di/AppContainer.kt`: manual DI wiring for repositories, domain engines, `NoOpSoundFeedbackManager` (singleton lifecycle owned by `AppContainer`, not `GameViewModel`), and `gameViewModelFactory()`.
3. **JVM Unit Tests (Strict TDD RED -> GREEN):**
   - `GameEngineTest` (10), `WordSelectorTest` (3), `GamePreferencesSnapshotTest` (3), `GameViewModelTest` (6) — **22 tests, 0 failures, 0 errors**.

## Verification State

- `.\gradlew.bat testDebugUnitTest lintDebug assembleDebug` -> `BUILD SUCCESSFUL` (22/22 unit tests pass, 0 Lint errors, 0 Lint warnings in Task 4 files).
- `com.timesup.app.domain` verified free of `android.*` imports.
- Pushed to `origin/main` (Milestone 2 complete).

## Gotchas & Notes

- `GameViewModel.onCleared()` intentionally does **not** call `soundFeedbackManager.release()` because `AppContainer` owns the singleton instance across configuration changes / Activity recreations.
- When resuming a saved snapshot whose `phase` is `GamePhase.TurnPlay` with `isPaused == false`, `resumeSavedMatch()` forces `isPaused = true` and persists it so the word card stays hidden until the player taps Resume.
- `MatchSnapshotCodec.loadAndRecover` catches both `SerializationException` and `IllegalArgumentException`, clearing only corrupt/schema-mismatched payloads while leaving missing/blank entries untouched.
- Existing 34 Lint warnings are all pre-existing baseline warnings (API 35 dependency pins, intentional portrait lock, `allowBackup="false"`, and `mipmap-anydpi-v26`).

## Exact Next Step

Execute **Task 5 (Milestone 3 — Curated French Word Bank Pipeline)** from `docs/superpowers/plans/2026-12-30-times-up-implementation.md`:
- Author curated mimeable French seed packs (`tools/wordbank/seeds/`), `tools/wordbank/build_wordbank.py`, and `SOURCES.md`, updating `NOTICE`.
- Generate `app/src/main/assets/words_fr.json` (>= 2,500 distinct, clean, mimeable French cards) replacing the temporary 30-word file.
- Verify `python tools/wordbank/build_wordbank.py --verify` and add/pass `WordBankIntegrityTest`.
