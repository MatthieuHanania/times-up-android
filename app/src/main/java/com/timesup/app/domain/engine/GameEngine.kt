package com.timesup.app.domain.engine

import com.timesup.app.domain.model.GameConfig
import com.timesup.app.domain.model.GamePhase
import com.timesup.app.domain.model.MatchState
import com.timesup.app.domain.model.RoundScore
import com.timesup.app.domain.model.RoundType
import com.timesup.app.domain.model.Team
import com.timesup.app.domain.model.TeamId
import com.timesup.app.domain.model.TurnState
import com.timesup.app.domain.model.WordCard
import kotlin.random.Random

data class SwipeResult(
    val state: MatchState,
    val singleCardBounce: Boolean = false,
)

class GameEngine {

    fun normalizeTeamName(raw: String, fallback: String): String {
        val trimmed = raw.trim()
        return if (trimmed.isEmpty()) fallback else trimmed.take(MAX_TEAM_NAME_LENGTH)
    }

    fun startMatch(
        config: GameConfig,
        selectedWords: List<WordCard>,
        random: Random = Random.Default,
    ): MatchState {
        val team1Name = normalizeTeamName(config.team1Name, DEFAULT_TEAM_1_NAME)
        val team2Name = normalizeTeamName(config.team2Name, DEFAULT_TEAM_2_NAME)
        val normalizedConfig = config.copy(
            team1Name = team1Name,
            team2Name = team2Name,
        )
        return MatchState(
            config = normalizedConfig,
            team1 = Team(id = TeamId.TEAM_1, name = team1Name),
            team2 = Team(id = TeamId.TEAM_2, name = team2Name),
            matchPool = selectedWords.toList(),
            currentRound = RoundType.FREE_DESCRIPTION,
            completedRounds = emptyList(),
            currentRoundDeck = selectedWords.shuffled(random),
            currentRoundTeam1Points = 0,
            currentRoundTeam2Points = 0,
            lastTurnTeam = null,
            phase = GamePhase.RoundHub,
        )
    }

    fun enterCurrentRound(state: MatchState): MatchState {
        if (state.phase !is GamePhase.RoundHub) return state

        val nextTeam = if (state.currentRound == RoundType.FREE_DESCRIPTION) {
            TeamId.TEAM_1
        } else {
            val team1Total = state.totalScore(TeamId.TEAM_1)
            val team2Total = state.totalScore(TeamId.TEAM_2)
            when {
                team1Total < team2Total -> TeamId.TEAM_1
                team2Total < team1Total -> TeamId.TEAM_2
                else -> state.lastTurnTeam?.opponent() ?: TeamId.TEAM_1
            }
        }

        return state.copy(
            phase = GamePhase.TurnHandoff(
                nextTeam = nextTeam,
                previousTeam = null,
                previousTurnGuessed = null,
            ),
        )
    }

    fun startTurn(state: MatchState): MatchState {
        val handoff = state.phase as? GamePhase.TurnHandoff ?: return state
        return state.copy(
            phase = GamePhase.TurnPlay(
                TurnState(
                    activeTeam = handoff.nextTeam,
                    remainingSeconds = state.config.turnDurationSeconds,
                    guessedThisTurn = 0,
                    isPaused = false,
                ),
            ),
        )
    }

    fun swipeGuessed(state: MatchState): MatchState {
        val turn = (state.phase as? GamePhase.TurnPlay)?.turn ?: return state
        if (turn.isPaused || state.currentRoundDeck.isEmpty()) return state

        val remainingDeck = state.currentRoundDeck.drop(1)
        val updatedTeam1Points = state.currentRoundTeam1Points +
            if (turn.activeTeam == TeamId.TEAM_1) 1 else 0
        val updatedTeam2Points = state.currentRoundTeam2Points +
            if (turn.activeTeam == TeamId.TEAM_2) 1 else 0

        return if (remainingDeck.isEmpty()) {
            val roundScore = RoundScore(
                roundType = state.currentRound,
                team1Points = updatedTeam1Points,
                team2Points = updatedTeam2Points,
            )
            val nextPhase = if (state.currentRound == RoundType.MIME) {
                GamePhase.Winner
            } else {
                GamePhase.RoundSummary(completedRound = state.currentRound)
            }
            state.copy(
                completedRounds = state.completedRounds + roundScore,
                currentRoundDeck = emptyList(),
                currentRoundTeam1Points = 0,
                currentRoundTeam2Points = 0,
                lastTurnTeam = turn.activeTeam,
                phase = nextPhase,
            )
        } else {
            state.copy(
                currentRoundDeck = remainingDeck,
                currentRoundTeam1Points = updatedTeam1Points,
                currentRoundTeam2Points = updatedTeam2Points,
                phase = GamePhase.TurnPlay(
                    turn.copy(guessedThisTurn = turn.guessedThisTurn + 1),
                ),
            )
        }
    }

    fun swipePassed(state: MatchState): SwipeResult {
        val turn = (state.phase as? GamePhase.TurnPlay)?.turn ?: return SwipeResult(state)
        if (turn.isPaused || state.currentRoundDeck.isEmpty()) return SwipeResult(state)
        if (state.currentRoundDeck.size == 1) {
            return SwipeResult(state = state, singleCardBounce = true)
        }

        val rotatedDeck = state.currentRoundDeck.drop(1) + state.currentRoundDeck.first()
        return SwipeResult(
            state = state.copy(currentRoundDeck = rotatedDeck),
            singleCardBounce = false,
        )
    }

    fun onTimerTick(state: MatchState): MatchState {
        val turn = (state.phase as? GamePhase.TurnPlay)?.turn ?: return state
        if (turn.isPaused || turn.remainingSeconds <= 0) return state
        return state.copy(
            phase = GamePhase.TurnPlay(
                turn.copy(remainingSeconds = turn.remainingSeconds - 1),
            ),
        )
    }

    fun onTimerExpired(state: MatchState): MatchState {
        val turn = (state.phase as? GamePhase.TurnPlay)?.turn ?: return state
        val rotatedDeck = if (state.currentRoundDeck.size > 1) {
            state.currentRoundDeck.drop(1) + state.currentRoundDeck.first()
        } else {
            state.currentRoundDeck
        }
        return state.copy(
            currentRoundDeck = rotatedDeck,
            lastTurnTeam = turn.activeTeam,
            phase = GamePhase.TurnHandoff(
                nextTeam = turn.activeTeam.opponent(),
                previousTeam = turn.activeTeam,
                previousTurnGuessed = turn.guessedThisTurn,
            ),
        )
    }

    fun pauseTurn(state: MatchState): MatchState {
        val turn = (state.phase as? GamePhase.TurnPlay)?.turn ?: return state
        if (turn.isPaused) return state
        return state.copy(phase = GamePhase.TurnPlay(turn.copy(isPaused = true)))
    }

    fun resumeTurn(state: MatchState): MatchState {
        val turn = (state.phase as? GamePhase.TurnPlay)?.turn ?: return state
        if (!turn.isPaused) return state
        return state.copy(phase = GamePhase.TurnPlay(turn.copy(isPaused = false)))
    }

    fun continueAfterRoundSummary(
        state: MatchState,
        random: Random = Random.Default,
    ): MatchState {
        val summary = state.phase as? GamePhase.RoundSummary ?: return state
        val nextRound = when (summary.completedRound) {
            RoundType.FREE_DESCRIPTION -> RoundType.ONE_WORD
            RoundType.ONE_WORD -> RoundType.MIME
            RoundType.MIME -> return state
        }
        return state.copy(
            currentRound = nextRound,
            currentRoundDeck = state.matchPool.shuffled(random),
            currentRoundTeam1Points = 0,
            currentRoundTeam2Points = 0,
            phase = GamePhase.RoundHub,
        )
    }

    companion object {
        const val MAX_TEAM_NAME_LENGTH = 20
        const val DEFAULT_TEAM_1_NAME = "Équipe 1"
        const val DEFAULT_TEAM_2_NAME = "Équipe 2"
    }
}
