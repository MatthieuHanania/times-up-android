package com.timesup.app.ui

import com.timesup.app.audio.SoundFeedbackManager
import com.timesup.app.data.GamePreferencesRepository
import com.timesup.app.data.UserPreferences
import com.timesup.app.data.WordBankRepository
import com.timesup.app.domain.model.GameConfig
import com.timesup.app.domain.model.GamePhase
import com.timesup.app.domain.model.MatchState
import com.timesup.app.domain.model.RoundScore
import com.timesup.app.domain.model.RoundType
import com.timesup.app.domain.model.Team
import com.timesup.app.domain.model.TeamId
import com.timesup.app.domain.model.TurnState
import com.timesup.app.domain.model.WordCard
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private lateinit var testDispatcher: TestDispatcher
    private lateinit var wordBank: FakeWordBankRepository
    private lateinit var prefsRepo: FakeGamePreferencesRepository
    private lateinit var soundManager: FakeSoundFeedbackManager

    @Before
    fun setUp() {
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        wordBank = FakeWordBankRepository(buildWords(30))
        prefsRepo = FakeGamePreferencesRepository()
        soundManager = FakeSoundFeedbackManager()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): GameViewModel = GameViewModel(
        wordBankRepository = wordBank,
        preferencesRepository = prefsRepo,
        soundFeedbackManager = soundManager,
        tickerDispatcher = testDispatcher,
        random = Random(42),
    )

    private fun buildWords(count: Int): List<WordCard> =
        (1..count).map { WordCard(id = "w_$it", text = "Mot $it") }

    private fun buildMatchInTurnPlay(
        roundType: RoundType = RoundType.FREE_DESCRIPTION,
        deck: List<WordCard> = buildWords(3),
        remainingSeconds: Int = 7,
        isPaused: Boolean = false,
        completedRounds: List<RoundScore> = emptyList(),
        activeTeam: TeamId = TeamId.TEAM_1,
    ): MatchState = MatchState(
        config = GameConfig(
            wordCount = 10,
            turnDurationSeconds = remainingSeconds,
            team1Name = "Équipe Alpha",
            team2Name = "Équipe Bêta",
        ),
        team1 = Team(TeamId.TEAM_1, "Équipe Alpha"),
        team2 = Team(TeamId.TEAM_2, "Équipe Bêta"),
        matchPool = deck,
        currentRound = roundType,
        completedRounds = completedRounds,
        currentRoundDeck = deck,
        currentRoundTeam1Points = 0,
        currentRoundTeam2Points = 0,
        lastTurnTeam = null,
        phase = GamePhase.TurnPlay(
            TurnState(
                activeTeam = activeTeam,
                remainingSeconds = remainingSeconds,
                guessedThisTurn = 0,
                isPaused = isPaused,
            ),
        ),
    )

    @Test
    fun countdownTicksEverySecondFiresUrgentTicksAt5SecondsAndExpiresAtZero() = runTest(testDispatcher) {
        val vm = createViewModel()
        runCurrent()

        vm.openSetup()
        vm.updateSetupConfig(wordCount = 10, turnDurationSeconds = 7)
        vm.startNewMatch()
        runCurrent()

        assertEquals(AppScreen.ROUND_HUB, vm.uiState.value.screen)
        assertNotNull(prefsRepo.savedSnapshot)

        vm.startActiveRound()
        runCurrent()
        assertEquals(AppScreen.TURN_HANDOFF, vm.uiState.value.screen)

        vm.startTurn()
        runCurrent()
        assertEquals(AppScreen.TURN_PLAY, vm.uiState.value.screen)
        assertEquals(7, (vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.remainingSeconds)

        // 1s -> 6s (not urgent yet)
        advanceTimeBy(1_000L)
        runCurrent()
        assertEquals(6, (vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.remainingSeconds)
        assertEquals(0, soundManager.countdownTickCount)

        // 2s -> 5s (urgent tick #1)
        advanceTimeBy(1_000L)
        runCurrent()
        assertEquals(5, (vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.remainingSeconds)
        assertEquals(1, soundManager.countdownTickCount)

        // Next 4s -> 4, 3, 2, 1 (urgent ticks #2..#5)
        advanceTimeBy(4_000L)
        runCurrent()
        assertEquals(1, (vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.remainingSeconds)
        assertEquals(5, soundManager.countdownTickCount)
        assertEquals(0, soundManager.timeUpCount)

        // Final 1s -> 0 (time up + handoff to opponent + snapshot saved)
        advanceTimeBy(1_000L)
        runCurrent()
        assertEquals(AppScreen.TURN_HANDOFF, vm.uiState.value.screen)
        assertEquals(1, soundManager.timeUpCount)
        val handoff = vm.uiState.value.matchState?.phase as GamePhase.TurnHandoff
        assertEquals(TeamId.TEAM_2, handoff.nextTeam)
        assertEquals(TeamId.TEAM_1, handoff.previousTeam)
        assertEquals(handoff, prefsRepo.savedSnapshot?.phase)
    }

    @Test
    fun onAppBackgroundedAutoPausesActiveTurnAndFreezesTimer() = runTest(testDispatcher) {
        val vm = createViewModel()
        runCurrent()

        vm.updateSetupConfig(wordCount = 10, turnDurationSeconds = 10)
        vm.startNewMatch()
        runCurrent()
        vm.startActiveRound()
        vm.startTurn()
        runCurrent()

        advanceTimeBy(2_000L)
        runCurrent()
        assertEquals(8, (vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.remainingSeconds)

        vm.onAppBackgrounded()
        runCurrent()
        assertTrue((vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.isPaused)
        assertTrue((prefsRepo.savedSnapshot?.phase as GamePhase.TurnPlay).turn.isPaused)

        // Timer stays frozen while paused
        advanceTimeBy(5_000L)
        runCurrent()
        assertEquals(8, (vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.remainingSeconds)
        assertEquals(0, soundManager.timeUpCount)

        // Resuming continues countdown from frozen time
        vm.resumeTurn()
        runCurrent()
        assertFalse((vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.isPaused)
        advanceTimeBy(1_000L)
        runCurrent()
        assertEquals(7, (vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.remainingSeconds)
    }

    @Test
    fun resumeSavedMatchRestoresSnapshotFromHome() = runTest(testDispatcher) {
        val activeSnapshot = buildMatchInTurnPlay(
            roundType = RoundType.ONE_WORD,
            remainingSeconds = 14,
            isPaused = false,
        )
        prefsRepo.savedSnapshot = activeSnapshot

        val vm = createViewModel()
        runCurrent()

        assertEquals(AppScreen.HOME, vm.uiState.value.screen)
        assertTrue(vm.uiState.value.hasSavedMatch)

        vm.resumeSavedMatch()
        runCurrent()

        assertEquals(AppScreen.TURN_PLAY, vm.uiState.value.screen)
        val restoredPhase = vm.uiState.value.matchState?.phase as GamePhase.TurnPlay
        assertTrue("Resumed TurnPlay must be forced paused to hide card", restoredPhase.turn.isPaused)
        assertEquals(14, restoredPhase.turn.remainingSeconds)
        assertTrue(
            "Persisted snapshot must also be forced paused",
            (prefsRepo.savedSnapshot?.phase as GamePhase.TurnPlay).turn.isPaused,
        )

        // Timer must not tick until player explicitly resumes
        advanceTimeBy(3_000L)
        runCurrent()
        assertEquals(14, (vm.uiState.value.matchState?.phase as GamePhase.TurnPlay).turn.remainingSeconds)
    }

    @Test
    fun quitToHomeClearsSavedSnapshotAndStopsTimer() = runTest(testDispatcher) {
        val vm = createViewModel()
        runCurrent()

        vm.updateSetupConfig(wordCount = 10, turnDurationSeconds = 5)
        vm.startNewMatch()
        runCurrent()
        vm.startActiveRound()
        vm.startTurn()
        runCurrent()
        assertNotNull(prefsRepo.savedSnapshot)

        vm.quitToHome()
        runCurrent()

        assertEquals(AppScreen.HOME, vm.uiState.value.screen)
        assertNull(vm.uiState.value.matchState)
        assertFalse(vm.uiState.value.hasSavedMatch)
        assertNull(prefsRepo.savedSnapshot)
        assertTrue(prefsRepo.clearSnapshotCount >= 1)

        // Advance well past turn duration to verify timer was cancelled
        advanceTimeBy(10_000L)
        runCurrent()
        assertEquals(0, soundManager.timeUpCount)
        assertEquals(0, soundManager.countdownTickCount)
    }

    @Test
    fun lastCardGuessedTriggersRoundCompleteSoundAndPersistsSnapshot() = runTest(testDispatcher) {
        // Case 1: Round 1 last card -> RoundSummary + onRoundComplete() + snapshot persisted
        val r1Snapshot = buildMatchInTurnPlay(
            roundType = RoundType.FREE_DESCRIPTION,
            deck = listOf(WordCard("w_1", "Soleil")),
            remainingSeconds = 20,
        )
        prefsRepo.savedSnapshot = r1Snapshot
        val vmR1 = createViewModel()
        runCurrent()
        vmR1.resumeSavedMatch()
        runCurrent()
        vmR1.resumeTurn()
        runCurrent()

        vmR1.onSwipeGuessed()
        runCurrent()

        assertEquals(AppScreen.ROUND_SUMMARY, vmR1.uiState.value.screen)
        assertEquals(1, soundManager.roundCompleteCount)
        assertEquals(0, soundManager.victoryCount)
        assertNotNull(prefsRepo.savedSnapshot)
        assertEquals(GamePhase.RoundSummary(RoundType.FREE_DESCRIPTION), prefsRepo.savedSnapshot?.phase)
        advanceTimeBy(25_000L)
        runCurrent()
        assertEquals(0, soundManager.timeUpCount)

        // Case 2: Round 3 (MIME) last card -> Winner + onVictory() + snapshot cleared
        val r3Sound = FakeSoundFeedbackManager()
        val r3Prefs = FakeGamePreferencesRepository().apply {
            savedSnapshot = buildMatchInTurnPlay(
                roundType = RoundType.MIME,
                deck = listOf(WordCard("w_last", "Lune")),
                remainingSeconds = 20,
                completedRounds = listOf(
                    RoundScore(RoundType.FREE_DESCRIPTION, 5, 5),
                    RoundScore(RoundType.ONE_WORD, 4, 6),
                ),
            )
        }
        val vmR3 = GameViewModel(
            wordBankRepository = wordBank,
            preferencesRepository = r3Prefs,
            soundFeedbackManager = r3Sound,
            tickerDispatcher = testDispatcher,
            random = Random(7),
        )
        runCurrent()
        vmR3.resumeSavedMatch()
        runCurrent()
        vmR3.resumeTurn()
        runCurrent()

        vmR3.onSwipeGuessed()
        runCurrent()

        assertEquals(AppScreen.WINNER, vmR3.uiState.value.screen)
        assertEquals(0, r3Sound.roundCompleteCount)
        assertEquals(1, r3Sound.victoryCount)
        assertFalse(vmR3.uiState.value.hasSavedMatch)
        assertNull(r3Prefs.savedSnapshot)
        assertTrue(r3Prefs.clearSnapshotCount >= 1)
    }

    @Test
    fun singleCardSwipePassedIncrementsBounceEventWithoutPlayingPassSound() = runTest(testDispatcher) {
        prefsRepo.savedSnapshot = buildMatchInTurnPlay(
            roundType = RoundType.ONE_WORD,
            deck = listOf(WordCard("w_only", "Unique")),
            remainingSeconds = 15,
        )
        val vm = createViewModel()
        runCurrent()
        vm.resumeSavedMatch()
        runCurrent()
        vm.resumeTurn()
        runCurrent()

        val initialBounceId = vm.uiState.value.singleCardBounceEventId
        vm.onSwipePassed()
        runCurrent()

        assertEquals(initialBounceId + 1L, vm.uiState.value.singleCardBounceEventId)
        assertEquals(0, soundManager.passedCount)
        assertEquals(1, vm.uiState.value.matchState?.currentRoundDeck?.size)
    }

    @Test
    fun openSetupWhileLoadingWordsCancelsTransitionAndDoesNotHijackScreen() = runTest(testDispatcher) {
        val gate = CompletableDeferred<List<WordCard>>()
        wordBank.loadWordsDeferred = gate
        val vm = createViewModel()
        runCurrent()

        vm.openSetup()
        vm.updateSetupConfig(wordCount = 10, turnDurationSeconds = 30)
        vm.startNewMatch()
        runCurrent()
        assertTrue(vm.uiState.value.isLoading)

        vm.openSetup()
        assertFalse(vm.uiState.value.isLoading)
        assertEquals(AppScreen.SETUP, vm.uiState.value.screen)

        gate.complete(buildWords(20))
        runCurrent()

        assertEquals(AppScreen.SETUP, vm.uiState.value.screen)
        assertFalse(vm.uiState.value.isLoading)
        assertNull(vm.uiState.value.matchState)
        assertNull(prefsRepo.savedSnapshot)
        assertEquals(0, prefsRepo.updateSeenWordIdsCount)
        assertEquals(0, prefsRepo.saveLastConfigCount)
    }

    @Test
    fun quitToHomeWhileLoadingSnapshotCancelsResumeAndDoesNotResurrectSnapshot() = runTest(testDispatcher) {
        val activeSnapshot = buildMatchInTurnPlay(
            roundType = RoundType.FREE_DESCRIPTION,
            remainingSeconds = 12,
            isPaused = false,
        )
        prefsRepo.savedSnapshot = activeSnapshot
        val vm = createViewModel()
        runCurrent()
        assertTrue(vm.uiState.value.hasSavedMatch)

        val gate = CompletableDeferred<MatchState?>()
        prefsRepo.loadSnapshotDeferred = gate

        vm.resumeSavedMatch()
        runCurrent()
        assertTrue(vm.uiState.value.isLoading)

        vm.quitToHome()
        runCurrent()
        assertEquals(AppScreen.HOME, vm.uiState.value.screen)
        assertFalse(vm.uiState.value.isLoading)
        assertFalse(vm.uiState.value.hasSavedMatch)
        assertNull(prefsRepo.savedSnapshot)

        gate.complete(activeSnapshot)
        runCurrent()

        assertEquals(AppScreen.HOME, vm.uiState.value.screen)
        assertFalse(vm.uiState.value.isLoading)
        assertFalse(vm.uiState.value.hasSavedMatch)
        assertNull(vm.uiState.value.matchState)
        assertNull(prefsRepo.savedSnapshot)
        assertEquals(0, prefsRepo.saveSnapshotCount)
    }
}

private class FakeWordBankRepository(
    private val words: List<WordCard>,
) : WordBankRepository {
    var loadWordsDeferred: CompletableDeferred<List<WordCard>>? = null

    override suspend fun loadWords(): List<WordCard> =
        loadWordsDeferred?.await() ?: words
}

private class FakeGamePreferencesRepository(
    initialPreferences: UserPreferences = UserPreferences(),
) : GamePreferencesRepository {

    private val prefsFlow = MutableStateFlow(initialPreferences)
    override val preferences: Flow<UserPreferences> = prefsFlow.asStateFlow()

    var savedSnapshot: MatchState? = null
    var loadSnapshotDeferred: CompletableDeferred<MatchState?>? = null
    var saveSnapshotCount: Int = 0
    var clearSnapshotCount: Int = 0
    var updateSeenWordIdsCount: Int = 0
    var saveLastConfigCount: Int = 0

    override suspend fun setSoundEnabled(enabled: Boolean) {
        prefsFlow.update { it.copy(soundEnabled = enabled) }
    }

    override suspend fun saveLastConfig(config: GameConfig) {
        saveLastConfigCount++
        prefsFlow.update {
            it.copy(
                lastWordCount = config.wordCount,
                lastTurnDurationSeconds = config.turnDurationSeconds,
                team1Name = config.team1Name,
                team2Name = config.team2Name,
            )
        }
    }

    override suspend fun updateSeenWordIds(ids: Set<String>) {
        updateSeenWordIdsCount++
        prefsFlow.update { it.copy(seenWordIds = ids) }
    }

    override suspend fun saveMatchSnapshot(state: MatchState) {
        savedSnapshot = state
        saveSnapshotCount++
    }

    override suspend fun loadMatchSnapshot(): MatchState? =
        loadSnapshotDeferred?.await() ?: savedSnapshot

    override suspend fun clearMatchSnapshot() {
        savedSnapshot = null
        clearSnapshotCount++
    }
}

private class FakeSoundFeedbackManager : SoundFeedbackManager {
    var guessedCount = 0
    var passedCount = 0
    var countdownTickCount = 0
    var timeUpCount = 0
    var roundCompleteCount = 0
    var victoryCount = 0
    var soundEnabled: Boolean = true
        private set
    var releaseCount = 0

    override fun onGuessed() { guessedCount++ }
    override fun onPassed() { passedCount++ }
    override fun onCountdownTick() { countdownTickCount++ }
    override fun onTimeUp() { timeUpCount++ }
    override fun onRoundComplete() { roundCompleteCount++ }
    override fun onVictory() { victoryCount++ }
    override fun setEnabled(enabled: Boolean) { this.soundEnabled = enabled }
    override fun release() { releaseCount++ }
}
