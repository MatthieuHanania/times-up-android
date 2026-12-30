package com.timesup.app.domain

import com.timesup.app.domain.engine.GameEngine
import com.timesup.app.domain.model.GameConfig
import com.timesup.app.domain.model.GamePhase
import com.timesup.app.domain.model.RoundScore
import com.timesup.app.domain.model.RoundStatus
import com.timesup.app.domain.model.RoundType
import com.timesup.app.domain.model.TeamId
import com.timesup.app.domain.model.TurnState
import com.timesup.app.domain.model.WordCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    private val engine = GameEngine()

    private fun buildDeck(size: Int): List<WordCard> =
        (1..size).map { index -> WordCard(id = "w$index", text = "Mot $index") }

    private fun startPlayState(
        wordCount: Int = 4,
        roundType: RoundType = RoundType.FREE_DESCRIPTION,
        activeTeam: TeamId = TeamId.TEAM_1,
        remainingSeconds: Int = 30,
        deck: List<WordCard> = buildDeck(wordCount),
        completedRounds: List<RoundScore> = emptyList(),
        team1RoundPoints: Int = 0,
        team2RoundPoints: Int = 0,
        lastTurnTeam: TeamId? = null,
        isPaused: Boolean = false,
    ) = engine.startMatch(
        config = GameConfig(wordCount = wordCount, turnDurationSeconds = 30),
        selectedWords = deck,
        random = Random(1),
    ).copy(
        currentRound = roundType,
        completedRounds = completedRounds,
        currentRoundDeck = deck,
        currentRoundTeam1Points = team1RoundPoints,
        currentRoundTeam2Points = team2RoundPoints,
        lastTurnTeam = lastTurnTeam,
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
    fun startMatchInitializesRound1ActiveAndRounds2And3Locked() {
        val words = buildDeck(10)
        val config = GameConfig(
            wordCount = 10,
            turnDurationSeconds = 45,
            team1Name = "   ",
            team2Name = "Les Super Champions de France",
        )

        val state = engine.startMatch(config, words, random = Random(123))

        assertEquals(RoundType.FREE_DESCRIPTION, state.currentRound)
        assertEquals(GamePhase.RoundHub, state.phase)
        assertEquals(RoundStatus.ACTIVE, state.roundStatus(RoundType.FREE_DESCRIPTION))
        assertEquals(RoundStatus.LOCKED, state.roundStatus(RoundType.ONE_WORD))
        assertEquals(RoundStatus.LOCKED, state.roundStatus(RoundType.MIME))
        assertEquals("Équipe 1", state.team1.name)
        assertEquals("Les Super Champions de France".take(20), state.team2.name)
        assertEquals(20, state.team2.name.length)
        assertEquals(words.size, state.matchPool.size)
        assertEquals(words.size, state.currentRoundDeck.size)
        assertEquals(words.map { it.id }.toSet(), state.currentRoundDeck.map { it.id }.toSet())
        assertEquals(0, state.totalScore(TeamId.TEAM_1))
        assertEquals(0, state.totalScore(TeamId.TEAM_2))
        assertNull(state.lastTurnTeam)

        // Entering Round 1 starts with TEAM_1
        val handoff = engine.enterCurrentRound(state)
        assertEquals(
            GamePhase.TurnHandoff(nextTeam = TeamId.TEAM_1, previousTeam = null, previousTurnGuessed = null),
            handoff.phase,
        )
    }

    @Test
    fun normalizeTeamNameHandlesBlankAndClampsAt20Chars() {
        assertEquals("Équipe 1", engine.normalizeTeamName("   \t\n ", "Équipe 1"))
        assertEquals("Équipe 2", engine.normalizeTeamName("", "Équipe 2"))
        assertEquals("Les Rois", engine.normalizeTeamName("  Les Rois  ", "Équipe 1"))

        val longName = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234"
        val normalized = engine.normalizeTeamName(longName, "Équipe 1")
        assertEquals(20, normalized.length)
        assertEquals("ABCDEFGHIJKLMNOPQRST", normalized)

        val paddedLong = "   ABCDEFGHIJKLMNOPQRSTUVWX   "
        assertEquals("ABCDEFGHIJKLMNOPQRST", engine.normalizeTeamName(paddedLong, "Équipe 1"))
    }

    @Test
    fun swipeGuessedRemovesTopCardAddsPointAndEndsRoundOnLastCard() {
        val deck = buildDeck(2)
        // Round 1: TEAM_1 guesses card 1, then card 2 (last card) with time remaining
        val r1Start = startPlayState(
            roundType = RoundType.FREE_DESCRIPTION,
            activeTeam = TeamId.TEAM_1,
            remainingSeconds = 18,
            deck = deck,
        )

        val r1AfterFirst = engine.swipeGuessed(r1Start)
        assertEquals(listOf(deck[1]), r1AfterFirst.currentRoundDeck)
        assertEquals(1, r1AfterFirst.currentRoundTeam1Points)
        assertEquals(0, r1AfterFirst.currentRoundTeam2Points)
        assertEquals(1, r1AfterFirst.totalScore(TeamId.TEAM_1))
        val firstTurn = (r1AfterFirst.phase as GamePhase.TurnPlay).turn
        assertEquals(1, firstTurn.guessedThisTurn)
        assertEquals(18, firstTurn.remainingSeconds)

        val r1AfterLast = engine.swipeGuessed(r1AfterFirst)
        assertTrue(r1AfterLast.currentRoundDeck.isEmpty())
        assertEquals(GamePhase.RoundSummary(RoundType.FREE_DESCRIPTION), r1AfterLast.phase)
        assertEquals(listOf(RoundScore(RoundType.FREE_DESCRIPTION, 2, 0)), r1AfterLast.completedRounds)
        assertEquals(0, r1AfterLast.currentRoundTeam1Points)
        assertEquals(0, r1AfterLast.currentRoundTeam2Points)
        assertEquals(2, r1AfterLast.totalScore(TeamId.TEAM_1))
        assertEquals(0, r1AfterLast.totalScore(TeamId.TEAM_2))
        assertEquals(TeamId.TEAM_1, r1AfterLast.lastTurnTeam)
        assertEquals(RoundStatus.COMPLETED, r1AfterLast.roundStatus(RoundType.FREE_DESCRIPTION))

        // Round 2: TEAM_2 guesses last card -> RoundSummary(ONE_WORD)
        val r2Last = startPlayState(
            roundType = RoundType.ONE_WORD,
            activeTeam = TeamId.TEAM_2,
            remainingSeconds = 12,
            deck = listOf(deck[0]),
            completedRounds = r1AfterLast.completedRounds,
            team1RoundPoints = 1,
            team2RoundPoints = 2,
        )
        val r2AfterLast = engine.swipeGuessed(r2Last)
        assertEquals(GamePhase.RoundSummary(RoundType.ONE_WORD), r2AfterLast.phase)
        assertEquals(3, r2AfterLast.totalScore(TeamId.TEAM_1))
        assertEquals(3, r2AfterLast.totalScore(TeamId.TEAM_2))
        assertEquals(0, r2AfterLast.currentRoundTeam1Points)
        assertEquals(0, r2AfterLast.currentRoundTeam2Points)
        assertEquals(TeamId.TEAM_2, r2AfterLast.lastTurnTeam)

        // Round 3: MIME last card -> Winner immediately even with remainingSeconds > 0
        val r3Last = startPlayState(
            roundType = RoundType.MIME,
            activeTeam = TeamId.TEAM_1,
            remainingSeconds = 25,
            deck = listOf(deck[1]),
            completedRounds = r2AfterLast.completedRounds,
            team1RoundPoints = 4,
            team2RoundPoints = 1,
        )
        val r3AfterLast = engine.swipeGuessed(r3Last)
        assertEquals(GamePhase.Winner, r3AfterLast.phase)
        assertEquals(0, r3AfterLast.currentRoundTeam1Points)
        assertEquals(0, r3AfterLast.currentRoundTeam2Points)
        assertEquals(8, r3AfterLast.totalScore(TeamId.TEAM_1))
        assertEquals(4, r3AfterLast.totalScore(TeamId.TEAM_2))
        assertEquals(TeamId.TEAM_1, r3AfterLast.winnerTeamId())
        assertEquals(3, r3AfterLast.completedRounds.size)
        assertEquals(RoundStatus.COMPLETED, r3AfterLast.roundStatus(RoundType.MIME))
    }

    @Test
    fun swipePassedAllowedInAllThreeRoundsMovesCardToBottom() {
        val deck = buildDeck(3)
        RoundType.entries.forEach { roundType ->
            val state = startPlayState(
                roundType = roundType,
                activeTeam = TeamId.TEAM_1,
                deck = deck,
            )

            val result = engine.swipePassed(state)

            assertFalse(result.singleCardBounce)
            assertEquals(listOf(deck[1], deck[2], deck[0]), result.state.currentRoundDeck)
            assertEquals(0, result.state.currentRoundTeam1Points)
            assertEquals(0, result.state.currentRoundTeam2Points)
            assertEquals(0, (result.state.phase as GamePhase.TurnPlay).turn.guessedThisTurn)
        }
    }

    @Test
    fun swipePassedOnSingleRemainingCardBouncesWithoutMutatingDeck() {
        val singleDeck = buildDeck(1)
        val state = startPlayState(roundType = RoundType.MIME, deck = singleDeck)

        val result = engine.swipePassed(state)

        assertTrue(result.singleCardBounce)
        assertEquals(state, result.state)
        assertEquals(singleDeck, result.state.currentRoundDeck)
    }

    @Test
    fun rapidSwipeWhenDeckEmptyIsNoOp() {
        val emptyDeckState = startPlayState(deck = emptyList())
        assertEquals(emptyDeckState, engine.swipeGuessed(emptyDeckState))
        val passEmpty = engine.swipePassed(emptyDeckState)
        assertFalse(passEmpty.singleCardBounce)
        assertEquals(emptyDeckState, passEmpty.state)

        val hubState = engine.startMatch(GameConfig(wordCount = 10), buildDeck(10), Random(1))
        assertEquals(hubState, engine.swipeGuessed(hubState))
        assertEquals(hubState, engine.swipePassed(hubState).state)

        val handoffState = engine.enterCurrentRound(hubState)
        assertEquals(handoffState, engine.swipeGuessed(handoffState))
        assertEquals(handoffState, engine.swipePassed(handoffState).state)

        val pausedState = startPlayState(deck = buildDeck(3), isPaused = true)
        assertEquals(pausedState, engine.swipeGuessed(pausedState))
        val passPaused = engine.swipePassed(pausedState)
        assertFalse(passPaused.singleCardBounce)
        assertEquals(pausedState, passPaused.state)
    }

    @Test
    fun onTimerExpiredReturnsActiveCardToBottomAndSwitchesTeam() {
        val deck = buildDeck(3)
        val state = startPlayState(
            activeTeam = TeamId.TEAM_1,
            remainingSeconds = 0,
            deck = deck,
        ).let { engine.swipeGuessed(it) } // TEAM_1 guesses deck[0]; deck is now [w2, w3]

        val expired = engine.onTimerExpired(state)

        assertEquals(listOf(deck[2], deck[1]), expired.currentRoundDeck)
        assertEquals(TeamId.TEAM_1, expired.lastTurnTeam)
        assertEquals(
            GamePhase.TurnHandoff(
                nextTeam = TeamId.TEAM_2,
                previousTeam = TeamId.TEAM_1,
                previousTurnGuessed = 1,
            ),
            expired.phase,
        )

        // Starting next turn uses TEAM_2 and resets guessedThisTurn & full timer duration
        val nextPlay = engine.startTurn(expired)
        val nextTurn = (nextPlay.phase as GamePhase.TurnPlay).turn
        assertEquals(TeamId.TEAM_2, nextTurn.activeTeam)
        assertEquals(30, nextTurn.remainingSeconds)
        assertEquals(0, nextTurn.guessedThisTurn)
        assertFalse(nextTurn.isPaused)
    }

    @Test
    fun pauseAndResumeTogglePauseFlagWithoutLosingSeconds() {
        val playing = startPlayState(remainingSeconds = 20)
        val ticked = engine.onTimerTick(playing)
        assertEquals(19, (ticked.phase as GamePhase.TurnPlay).turn.remainingSeconds)

        val paused = engine.pauseTurn(ticked)
        assertTrue((paused.phase as GamePhase.TurnPlay).turn.isPaused)

        val tickedWhilePaused = engine.onTimerTick(paused)
        assertEquals(19, (tickedWhilePaused.phase as GamePhase.TurnPlay).turn.remainingSeconds)

        val resumed = engine.resumeTurn(tickedWhilePaused)
        assertFalse((resumed.phase as GamePhase.TurnPlay).turn.isPaused)

        val tickedAfterResume = engine.onTimerTick(resumed)
        assertEquals(18, (tickedAfterResume.phase as GamePhase.TurnPlay).turn.remainingSeconds)

        val zeroSeconds = startPlayState(remainingSeconds = 0)
        assertEquals(0, (engine.onTimerTick(zeroSeconds).phase as GamePhase.TurnPlay).turn.remainingSeconds)
    }

    @Test
    fun continueAfterRoundSummaryReshufflesFullPoolAndTrailingTeamStartsNextRound() {
        val pool = buildDeck(20)

        // Case 1: TEAM_1 leads 12-8 after R1 -> TEAM_2 (trailing) starts R2
        val trailingSummary = engine.startMatch(GameConfig(wordCount = 20), pool, Random(1)).copy(
            currentRound = RoundType.FREE_DESCRIPTION,
            completedRounds = listOf(RoundScore(RoundType.FREE_DESCRIPTION, team1Points = 12, team2Points = 8)),
            currentRoundDeck = emptyList(),
            currentRoundTeam1Points = 0,
            currentRoundTeam2Points = 0,
            lastTurnTeam = TeamId.TEAM_2,
            phase = GamePhase.RoundSummary(RoundType.FREE_DESCRIPTION),
        )

        val r2Hub = engine.continueAfterRoundSummary(trailingSummary, random = Random(42))
        assertEquals(GamePhase.RoundHub, r2Hub.phase)
        assertEquals(RoundType.ONE_WORD, r2Hub.currentRound)
        assertEquals(RoundStatus.COMPLETED, r2Hub.roundStatus(RoundType.FREE_DESCRIPTION))
        assertEquals(RoundStatus.ACTIVE, r2Hub.roundStatus(RoundType.ONE_WORD))
        assertEquals(RoundStatus.LOCKED, r2Hub.roundStatus(RoundType.MIME))
        assertEquals(pool.size, r2Hub.currentRoundDeck.size)
        assertEquals(pool.map { it.id }.toSet(), r2Hub.currentRoundDeck.map { it.id }.toSet())
        assertNotEquals(pool, r2Hub.currentRoundDeck)

        val r2Handoff = engine.enterCurrentRound(r2Hub)
        assertEquals(
            GamePhase.TurnHandoff(nextTeam = TeamId.TEAM_2, previousTeam = null, previousTurnGuessed = null),
            r2Handoff.phase,
        )

        // Case 2: Tied 10-10 after R2 and lastTurnTeam = TEAM_1 -> TEAM_2 starts R3
        val tiedSummary = trailingSummary.copy(
            currentRound = RoundType.ONE_WORD,
            completedRounds = listOf(
                RoundScore(RoundType.FREE_DESCRIPTION, team1Points = 6, team2Points = 4),
                RoundScore(RoundType.ONE_WORD, team1Points = 4, team2Points = 6),
            ),
            lastTurnTeam = TeamId.TEAM_1,
            phase = GamePhase.RoundSummary(RoundType.ONE_WORD),
        )
        val r3Hub = engine.continueAfterRoundSummary(tiedSummary, random = Random(99))
        assertEquals(RoundType.MIME, r3Hub.currentRound)
        val r3Handoff = engine.enterCurrentRound(r3Hub)
        assertEquals(
            GamePhase.TurnHandoff(nextTeam = TeamId.TEAM_2, previousTeam = null, previousTurnGuessed = null),
            r3Handoff.phase,
        )

        // Case 3: Tied and TEAM_2 took last turn -> TEAM_1 starts
        val tiedOther = tiedSummary.copy(lastTurnTeam = TeamId.TEAM_2)
        val r3OtherHandoff = engine.enterCurrentRound(engine.continueAfterRoundSummary(tiedOther, Random(5)))
        assertEquals(
            GamePhase.TurnHandoff(nextTeam = TeamId.TEAM_1, previousTeam = null, previousTurnGuessed = null),
            r3OtherHandoff.phase,
        )
    }

    @Test
    fun winnerDetectsHigherTotalOrTie() {
        val base = engine.startMatch(GameConfig(wordCount = 10), buildDeck(10), Random(1)).copy(
            currentRound = RoundType.MIME,
            currentRoundDeck = emptyList(),
            currentRoundTeam1Points = 0,
            currentRoundTeam2Points = 0,
            phase = GamePhase.Winner,
        )

        val team1Wins = base.copy(
            completedRounds = listOf(
                RoundScore(RoundType.FREE_DESCRIPTION, 4, 6),
                RoundScore(RoundType.ONE_WORD, 5, 5),
                RoundScore(RoundType.MIME, 7, 3),
            ),
        )
        assertEquals(TeamId.TEAM_1, team1Wins.winnerTeamId())

        val team2Wins = base.copy(
            completedRounds = listOf(
                RoundScore(RoundType.FREE_DESCRIPTION, 5, 4),
                RoundScore(RoundType.ONE_WORD, 3, 6),
                RoundScore(RoundType.MIME, 4, 5),
            ),
        )
        assertEquals(TeamId.TEAM_2, team2Wins.winnerTeamId())

        val tie = base.copy(
            completedRounds = listOf(
                RoundScore(RoundType.FREE_DESCRIPTION, 4, 6),
                RoundScore(RoundType.ONE_WORD, 5, 5),
                RoundScore(RoundType.MIME, 6, 4),
            ),
        )
        assertNull(tie.winnerTeamId())
    }
}
