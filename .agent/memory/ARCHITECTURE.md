# ARCHITECTURE.md — System & Package Map

## Package Layout (`app/src/main/java/com/timesup/app/`)

- `TimesUpApplication.kt` — Holds `val container: AppContainer`.
- `MainActivity.kt` — Edge-to-edge host, `TimesUpTheme`, `TimesUpNavHost`, portrait-locked.
- `di/AppContainer.kt` — Manual dependency graph wiring repositories, `GameEngine`, `WordSelector`, and `SoundFeedbackManager`.
- `domain/` *(Pure Kotlin — ZERO `android.*` imports allowed)*
  - `model/GameModels.kt` — Immutable `@Serializable` models (`TeamId`, `RoundType`, `Team`, `WordCard`, `GameConfig`, `RoundScore`, `RoundStatus`, `TurnState`, `GamePhase`, `MatchState`).
  - `engine/WordSelector.kt` — Selects `N` words prioritizing unseen IDs; cleanly resets history without duplicates when unseen pool < `N`.
  - `engine/GameEngine.kt` — Pure deterministic state machine (`normalizeTeamName`, `startMatch`, `enterCurrentRound`, `startTurn`, `swipeGuessed`, `swipePassed`, `onTimerTick`, `onTimerExpired`, `pauseTurn`, `resumeTurn`, `continueAfterRoundSummary`).
- `data/`
  - `WordBankRepository.kt` — Loads & caches `assets/words_fr.json` on `Dispatchers.IO`.
  - `GamePreferencesRepository.kt` — Jetpack DataStore Preferences (`soundEnabled`, last config, `seenWordIds`, and `savedMatchSnapshotJson` with corrupt-JSON resilience).
- `audio/`
  - `SoundFeedbackManager.kt` — Interface + `NoOpSoundFeedbackManager` (unit tests & Compose Previews).
  - `AndroidSoundFeedbackManager.kt` — Low-latency `SoundPool` + `Vibrator`/`VibratorManager` haptics.
- `ui/`
  - `GameViewModel.kt` — Single source of truth exposing `StateFlow<GameUiState>`, countdown coroutine, lifecycle auto-pause, snapshot persistence, and audio dispatch.
  - `navigation/TimesUpNavHost.kt` — Screen transitions across the 7 `AppScreen` states.
  - `theme/` — `Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`.
  - `components/` — `SwipeableWordCard.kt` (`graphicsLayer` physics), `ScoreHeader.kt`, `CountdownTimer.kt`, `RoundButtonCard.kt`, `ConfettiOverlay.kt`.
  - `screens/` — 7 stateless French `@Composable` screens + `@Preview`s.

## 7-Screen Flow

```text
[ HomeScreen ("Accueil") ]
   ├──("Reprendre la partie")──▶ [ RoundHubScreen ] (when snapshot exists)
   └──("Nouvelle partie")──────▶ [ SetupScreen ("Configuration rapide") ]
                                        │ ("C'est parti !")
                                        ▼
                             [ RoundHubScreen ("Hub des 3 Manches") ] ◀──────┐
                               ├─ 1. Description libre (active initially)    │
                               ├─ 2. Un seul mot (locked -> active)          │
                               └─ 3. Mime        (locked -> active)          │
                                        │ (tap active round)                 │
                                        ▼                                    │
                            [ TurnHandoffScreen ("Passage du téléphone") ]   │
                                        │ ("Prêt ! Lancer le chrono")        │
                                        ▼                                    │
                             [ TurnPlayScreen ("Tour de jeu") ]              │
                               ├─ Swipe right / Trouvé (+1, remove card)     │
                               ├─ Swipe left / Passer (0, bottom of deck)    │
                               ├─ Timer = 0 -> TurnHandoff (other team)      │
                               └─ 0 cards left                               │
                                        │                                    │
                   ┌────────────────────┴─────────────────────┐              │
                   ▼ (after R1 & R2)                          ▼ (after R3)   │
        [ RoundSummaryScreen ] ────("Continuer")──────────────┘  [ WinnerScreen ]
```

## State Machine (`GamePhase`)

1. `RoundHub` — Between rounds; `currentRound` is `ACTIVE`, prior rounds `COMPLETED`, later rounds `LOCKED`.
2. `TurnHandoff(nextTeam, previousTeam, previousTurnGuessed)` — Phone handoff screen; never exposes a word card.
3. `TurnPlay(turn: TurnState)` — Active turn with `activeTeam`, `remainingSeconds`, `guessedThisTurn`, `isPaused`. Auto-pauses on `ON_PAUSE` / system back.
4. `RoundSummary(completedRound)` — End of Round 1 or Round 2; `continueAfterRoundSummary` reshuffles full `matchPool`, unlocks next round, picks trailing team to start.
5. `Winner` — End of Round 3; shows winner (or tie) + round-by-round breakdown; clears active snapshot.

## Layer Ownership & Boundaries

- `domain` knows nothing about Android, Compose, DataStore, or `SoundPool`.
- `data` implements persistence and JSON loading; never mutates UI state directly.
- `ui` screens are stateless composables receiving `GameUiState` + callbacks and declaring `@Preview`s with fake/sample state.
- `GameViewModel` coordinates `domain`, `data`, and `audio` via `AppContainer`.
