package com.timesup.app.data

import com.timesup.app.domain.model.GameConfig
import com.timesup.app.domain.model.GamePhase
import com.timesup.app.domain.model.MatchState
import com.timesup.app.domain.model.RoundScore
import com.timesup.app.domain.model.RoundType
import com.timesup.app.domain.model.Team
import com.timesup.app.domain.model.TeamId
import com.timesup.app.domain.model.TurnState
import com.timesup.app.domain.model.WordCard
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GamePreferencesSnapshotTest {

    private fun sampleMatchState(): MatchState {
        val words = listOf(
            WordCard(id = "w_1", text = "Tour Eiffel"),
            WordCard(id = "w_2", text = "Croissant"),
            WordCard(id = "w_3", text = "Astronaute"),
        )
        return MatchState(
            config = GameConfig(
                wordCount = 10,
                turnDurationSeconds = 45,
                team1Name = "Les Lions",
                team2Name = "Les Aigles",
            ),
            team1 = Team(id = TeamId.TEAM_1, name = "Les Lions"),
            team2 = Team(id = TeamId.TEAM_2, name = "Les Aigles"),
            matchPool = words,
            currentRound = RoundType.ONE_WORD,
            completedRounds = listOf(
                RoundScore(roundType = RoundType.FREE_DESCRIPTION, team1Points = 2, team2Points = 1),
            ),
            currentRoundDeck = listOf(words[1], words[2]),
            currentRoundTeam1Points = 1,
            currentRoundTeam2Points = 0,
            lastTurnTeam = TeamId.TEAM_2,
            phase = GamePhase.TurnPlay(
                TurnState(
                    activeTeam = TeamId.TEAM_1,
                    remainingSeconds = 17,
                    guessedThisTurn = 1,
                    isPaused = false,
                ),
            ),
        )
    }

    @Test
    fun corruptSnapshotJsonClearsStorageAndReturnsNull() = runTest {
        var clearCalls = 0
        val corruptedPayloads = listOf(
            "{not valid json",
            """{"config":{"wordCount":40},"phase":{"type":"UNKNOWN_PHASE"}}""",
            """{"unexpected":true}""",
        )

        corruptedPayloads.forEach { payload ->
            clearCalls = 0
            val recovered = MatchSnapshotCodec.loadAndRecover(
                readRaw = { payload },
                clearStored = { clearCalls++ },
            )
            assertNull("Expected null for corrupt payload: $payload", recovered)
            assertEquals("Expected storage clear for corrupt payload: $payload", 1, clearCalls)
        }
    }

    @Test
    fun validMatchStateRoundTripsThroughJson() = runTest {
        val original = sampleMatchState()
        val encoded = MatchSnapshotCodec.encode(original)
        assertTrue(encoded.isNotBlank())

        var clearCalls = 0
        val decoded = MatchSnapshotCodec.loadAndRecover(
            readRaw = { encoded },
            clearStored = { clearCalls++ },
        )

        assertNotNull(decoded)
        assertEquals(original, decoded)
        assertEquals(0, clearCalls)
    }

    @Test
    fun blankOrMissingSnapshotReturnsNullWithoutClearingError() = runTest {
        var clearCalls = 0

        val missingResult = MatchSnapshotCodec.loadAndRecover(
            readRaw = { null },
            clearStored = { clearCalls++ },
        )
        assertNull(missingResult)
        assertEquals(0, clearCalls)
        assertFalse(MatchSnapshotCodec.decode(null).shouldClearStoredSnapshot)

        val blankResult = MatchSnapshotCodec.loadAndRecover(
            readRaw = { "   \n\t  " },
            clearStored = { clearCalls++ },
        )
        assertNull(blankResult)
        assertEquals(0, clearCalls)
        assertFalse(MatchSnapshotCodec.decode("   ").shouldClearStoredSnapshot)
    }
}
