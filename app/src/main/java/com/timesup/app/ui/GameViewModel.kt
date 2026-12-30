package com.timesup.app.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timesup.app.audio.NoOpSoundFeedbackManager
import com.timesup.app.audio.SoundFeedbackManager
import com.timesup.app.data.GamePreferencesRepository
import com.timesup.app.data.WordBankRepository
import com.timesup.app.domain.engine.GameEngine
import com.timesup.app.domain.engine.WordSelector
import com.timesup.app.domain.model.GameConfig
import com.timesup.app.domain.model.GamePhase
import com.timesup.app.domain.model.MatchState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

enum class AppScreen {
    HOME,
    SETUP,
    ROUND_HUB,
    TURN_HANDOFF,
    TURN_PLAY,
    ROUND_SUMMARY,
    WINNER,
}

@Immutable
data class GameUiState(
    val screen: AppScreen = AppScreen.HOME,
    val soundEnabled: Boolean = true,
    val hasSavedMatch: Boolean = false,
    val setupConfig: GameConfig = GameConfig(),
    val matchState: MatchState? = null,
    val singleCardBounceEventId: Long = 0L,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class GameViewModel(
    private val wordBankRepository: WordBankRepository,
    private val preferencesRepository: GamePreferencesRepository,
    private val gameEngine: GameEngine = GameEngine(),
    private val wordSelector: WordSelector = WordSelector(),
    private val soundFeedbackManager: SoundFeedbackManager = NoOpSoundFeedbackManager(),
    private val tickerDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    private val random: Random = Random.Default,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var pendingTransitionJob: Job? = null
    private val snapshotMutex = Mutex()
    private var currentSeenWordIds: Set<String> = emptySet()
    private var hasUserEditedSetup: Boolean = false

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                currentSeenWordIds = prefs.seenWordIds
                soundFeedbackManager.setEnabled(prefs.soundEnabled)
                _uiState.update { current ->
                    val shouldHydrateSetup = current.screen == AppScreen.HOME &&
                        !hasUserEditedSetup &&
                        current.matchState == null
                    current.copy(
                        soundEnabled = prefs.soundEnabled,
                        setupConfig = if (shouldHydrateSetup) {
                            GameConfig(
                                wordCount = prefs.lastWordCount,
                                turnDurationSeconds = prefs.lastTurnDurationSeconds,
                                team1Name = prefs.team1Name,
                                team2Name = prefs.team2Name,
                            )
                        } else {
                            current.setupConfig
                        },
                    )
                }
            }
        }

        viewModelScope.launch {
            val savedSnapshot = preferencesRepository.loadMatchSnapshot()
            _uiState.update { current ->
                if (current.matchState == null && current.screen == AppScreen.HOME) {
                    current.copy(hasSavedMatch = savedSnapshot != null)
                } else {
                    current
                }
            }
        }
    }

    fun openSetup() {
        cancelPendingTransition()
        _uiState.update { it.copy(screen = AppScreen.SETUP, isLoading = false, errorMessage = null) }
    }

    fun resumeSavedMatch() {
        if (_uiState.value.isLoading) return
        cancelPendingTransition()
        cancelTimer()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        pendingTransitionJob = viewModelScope.launch {
            try {
                val rawSaved = preferencesRepository.loadMatchSnapshot()
                ensureActive()

                if (rawSaved == null) {
                    _uiState.update { it.copy(hasSavedMatch = false, isLoading = false) }
                    return@launch
                }

                // Never expose the active word card immediately when resuming a mid-turn snapshot.
                val restored = if (rawSaved.phase is GamePhase.TurnPlay && !rawSaved.phase.turn.isPaused) {
                    gameEngine.pauseTurn(rawSaved).also { pausedState ->
                        ensureActive()
                        persistSnapshotLocked(pausedState)
                    }
                } else {
                    rawSaved
                }
                ensureActive()

                _uiState.update {
                    it.copy(
                        screen = mapPhaseToScreen(restored.phase),
                        matchState = restored,
                        hasSavedMatch = true,
                        isLoading = false,
                        errorMessage = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Impossible de reprendre la partie.",
                    )
                }
            }
        }
    }

    fun toggleSound() {
        val newEnabled = !_uiState.value.soundEnabled
        soundFeedbackManager.setEnabled(newEnabled)
        _uiState.update { it.copy(soundEnabled = newEnabled) }
        viewModelScope.launch {
            preferencesRepository.setSoundEnabled(newEnabled)
        }
    }

    fun updateSetupConfig(
        wordCount: Int = _uiState.value.setupConfig.wordCount,
        turnDurationSeconds: Int = _uiState.value.setupConfig.turnDurationSeconds,
        team1Name: String = _uiState.value.setupConfig.team1Name,
        team2Name: String = _uiState.value.setupConfig.team2Name,
    ) {
        hasUserEditedSetup = true
        _uiState.update { current ->
            current.copy(
                setupConfig = current.setupConfig.copy(
                    wordCount = wordCount.coerceIn(
                        WordSelector.MIN_WORD_COUNT,
                        WordSelector.MAX_WORD_COUNT,
                    ),
                    turnDurationSeconds = turnDurationSeconds.coerceAtLeast(1),
                    team1Name = team1Name.take(GameEngine.MAX_TEAM_NAME_LENGTH),
                    team2Name = team2Name.take(GameEngine.MAX_TEAM_NAME_LENGTH),
                ),
            )
        }
    }

    fun startNewMatch() {
        if (_uiState.value.isLoading) return
        cancelPendingTransition()
        cancelTimer()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        pendingTransitionJob = viewModelScope.launch {
            try {
                val allWords = wordBankRepository.loadWords()
                ensureActive()

                val config = _uiState.value.setupConfig
                val selection = wordSelector.selectWords(
                    allWords = allWords,
                    seenWordIds = currentSeenWordIds,
                    count = config.wordCount,
                    random = random,
                )
                val matchState = gameEngine.startMatch(
                    config = config,
                    selectedWords = selection.selectedWords,
                    random = random,
                )
                ensureActive()

                currentSeenWordIds = selection.updatedSeenIds
                preferencesRepository.updateSeenWordIds(selection.updatedSeenIds)
                preferencesRepository.saveLastConfig(matchState.config)
                ensureActive()

                persistSnapshotLocked(matchState)
                ensureActive()

                _uiState.update {
                    it.copy(
                        screen = AppScreen.ROUND_HUB,
                        setupConfig = matchState.config,
                        matchState = matchState,
                        hasSavedMatch = true,
                        isLoading = false,
                        errorMessage = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Impossible de démarrer la partie.",
                    )
                }
            }
        }
    }

    fun startActiveRound() {
        val current = _uiState.value.matchState ?: return
        val next = gameEngine.enterCurrentRound(current)
        if (next == current) return

        _uiState.update {
            it.copy(
                screen = AppScreen.TURN_HANDOFF,
                matchState = next,
                hasSavedMatch = true,
            )
        }
        persistSnapshot(next)
    }

    fun startTurn() {
        val current = _uiState.value.matchState ?: return
        val next = gameEngine.startTurn(current)
        if (next == current) return

        _uiState.update {
            it.copy(
                screen = AppScreen.TURN_PLAY,
                matchState = next,
                hasSavedMatch = true,
            )
        }
        persistSnapshot(next)
        startTimer()
    }

    fun onSwipeGuessed() {
        val current = _uiState.value.matchState ?: return
        val turn = (current.phase as? GamePhase.TurnPlay)?.turn ?: return
        if (turn.isPaused) return

        val next = gameEngine.swipeGuessed(current)
        if (next == current) return

        when (next.phase) {
            is GamePhase.RoundSummary -> {
                cancelTimer()
                soundFeedbackManager.onRoundComplete()
                _uiState.update {
                    it.copy(
                        screen = AppScreen.ROUND_SUMMARY,
                        matchState = next,
                        hasSavedMatch = true,
                    )
                }
                persistSnapshot(next)
            }

            GamePhase.Winner -> {
                cancelTimer()
                soundFeedbackManager.onVictory()
                _uiState.update {
                    it.copy(
                        screen = AppScreen.WINNER,
                        matchState = next,
                        hasSavedMatch = false,
                    )
                }
                clearSnapshot()
            }

            else -> {
                soundFeedbackManager.onGuessed()
                _uiState.update { it.copy(matchState = next) }
            }
        }
    }

    fun onSwipePassed() {
        val current = _uiState.value.matchState ?: return
        val turn = (current.phase as? GamePhase.TurnPlay)?.turn ?: return
        if (turn.isPaused) return

        val result = gameEngine.swipePassed(current)
        if (result.singleCardBounce) {
            _uiState.update { it.copy(singleCardBounceEventId = it.singleCardBounceEventId + 1L) }
        } else if (result.state != current) {
            soundFeedbackManager.onPassed()
            _uiState.update { it.copy(matchState = result.state) }
        }
    }

    fun pauseTurn() {
        cancelTimer()
        val current = _uiState.value.matchState ?: return
        val next = gameEngine.pauseTurn(current)
        if (next == current) return

        _uiState.update { it.copy(matchState = next) }
        persistSnapshot(next)
    }

    fun resumeTurn() {
        val current = _uiState.value.matchState ?: return
        val next = gameEngine.resumeTurn(current)
        if (next == current) return

        _uiState.update { it.copy(matchState = next) }
        persistSnapshot(next)
        startTimer()
    }

    fun onAppBackgrounded() {
        val turn = (_uiState.value.matchState?.phase as? GamePhase.TurnPlay)?.turn ?: return
        if (!turn.isPaused) {
            pauseTurn()
        }
    }

    fun continueAfterRoundSummary() {
        val current = _uiState.value.matchState ?: return
        val next = gameEngine.continueAfterRoundSummary(current, random)
        if (next == current) return

        _uiState.update {
            it.copy(
                screen = AppScreen.ROUND_HUB,
                matchState = next,
                hasSavedMatch = true,
            )
        }
        persistSnapshot(next)
    }

    fun playAgain() {
        cancelPendingTransition()
        cancelTimer()
        val previousConfig = _uiState.value.matchState?.config ?: _uiState.value.setupConfig
        hasUserEditedSetup = true
        _uiState.update {
            it.copy(
                screen = AppScreen.SETUP,
                setupConfig = previousConfig,
                matchState = null,
                hasSavedMatch = false,
                isLoading = false,
                errorMessage = null,
            )
        }
        clearSnapshot()
    }

    fun quitToHome() {
        cancelPendingTransition()
        cancelTimer()
        _uiState.update {
            it.copy(
                screen = AppScreen.HOME,
                matchState = null,
                hasSavedMatch = false,
                isLoading = false,
                errorMessage = null,
            )
        }
        clearSnapshot()
    }

    private fun startTimer() {
        cancelTimer()
        timerJob = viewModelScope.launch(tickerDispatcher) {
            while (isActive) {
                delay(TICK_INTERVAL_MILLIS)
                val current = _uiState.value.matchState ?: break
                val turn = (current.phase as? GamePhase.TurnPlay)?.turn ?: break
                if (turn.isPaused) break

                val ticked = gameEngine.onTimerTick(current)
                val tickedTurn = (ticked.phase as? GamePhase.TurnPlay)?.turn ?: break

                if (tickedTurn.remainingSeconds <= 0) {
                    // Double-check the turn has not been paused before expiring it.
                    val latestTurn = (_uiState.value.matchState?.phase as? GamePhase.TurnPlay)?.turn ?: break
                    if (latestTurn.isPaused) break

                    soundFeedbackManager.onTimeUp()
                    val expired = gameEngine.onTimerExpired(ticked)
                    _uiState.update {
                        it.copy(
                            screen = AppScreen.TURN_HANDOFF,
                            matchState = expired,
                            hasSavedMatch = true,
                        )
                    }
                    persistSnapshot(expired)
                    break
                } else {
                    _uiState.update { it.copy(matchState = ticked) }
                    if (tickedTurn.remainingSeconds in 1..URGENT_TICK_THRESHOLD_SECONDS) {
                        soundFeedbackManager.onCountdownTick()
                    }
                }
            }
        }
    }

    private fun persistSnapshot(state: MatchState) {
        viewModelScope.launch {
            persistSnapshotLocked(state)
        }
    }

    private suspend fun persistSnapshotLocked(state: MatchState) {
        try {
            snapshotMutex.withLock {
                preferencesRepository.saveMatchSnapshot(state)
            }
        } catch (e: CancellationException) {
            throw e
        }
    }

    private fun clearSnapshot() {
        viewModelScope.launch {
            try {
                snapshotMutex.withLock {
                    preferencesRepository.clearMatchSnapshot()
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    private fun cancelPendingTransition() {
        pendingTransitionJob?.cancel()
        pendingTransitionJob = null
    }

    private fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun mapPhaseToScreen(phase: GamePhase): AppScreen = when (phase) {
        GamePhase.RoundHub -> AppScreen.ROUND_HUB
        is GamePhase.TurnHandoff -> AppScreen.TURN_HANDOFF
        is GamePhase.TurnPlay -> AppScreen.TURN_PLAY
        is GamePhase.RoundSummary -> AppScreen.ROUND_SUMMARY
        GamePhase.Winner -> AppScreen.WINNER
    }

    override fun onCleared() {
        cancelPendingTransition()
        cancelTimer()
        // SoundFeedbackManager is owned by AppContainer and intentionally not released here
        // so configuration changes and Activity recreations do not kill the shared SoundPool.
        super.onCleared()
    }

    companion object {
        private const val TICK_INTERVAL_MILLIS = 1_000L
        private const val URGENT_TICK_THRESHOLD_SECONDS = 5
    }
}
