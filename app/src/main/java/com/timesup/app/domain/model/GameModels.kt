package com.timesup.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TeamId {
    TEAM_1,
    TEAM_2;

    fun opponent(): TeamId = when (this) {
        TEAM_1 -> TEAM_2
        TEAM_2 -> TEAM_1
    }
}

@Serializable
enum class RoundType(val number: Int) {
    FREE_DESCRIPTION(1),
    ONE_WORD(2),
    MIME(3),
}

@Serializable
data class Team(
    val id: TeamId,
    val name: String,
)

@Serializable
data class WordCard(
    val id: String,
    val text: String,
)

@Serializable
data class GameConfig(
    val wordCount: Int = 40,
    val turnDurationSeconds: Int = 30,
    val team1Name: String = "Équipe 1",
    val team2Name: String = "Équipe 2",
)

@Serializable
data class RoundScore(
    val roundType: RoundType,
    val team1Points: Int,
    val team2Points: Int,
)

enum class RoundStatus {
    LOCKED,
    ACTIVE,
    COMPLETED,
}

@Serializable
data class TurnState(
    val activeTeam: TeamId,
    val remainingSeconds: Int,
    val guessedThisTurn: Int,
    val isPaused: Boolean = false,
)

@Serializable
sealed interface GamePhase {
    @Serializable
    data object RoundHub : GamePhase

    @Serializable
    data class TurnHandoff(
        val nextTeam: TeamId,
        val previousTeam: TeamId? = null,
        val previousTurnGuessed: Int? = null,
    ) : GamePhase

    @Serializable
    data class TurnPlay(
        val turn: TurnState,
    ) : GamePhase

    @Serializable
    data class RoundSummary(
        val completedRound: RoundType,
    ) : GamePhase

    @Serializable
    data object Winner : GamePhase
}

@Serializable
data class MatchState(
    val config: GameConfig,
    val team1: Team,
    val team2: Team,
    val matchPool: List<WordCard>,
    val currentRound: RoundType,
    val completedRounds: List<RoundScore>,
    val currentRoundDeck: List<WordCard>,
    val currentRoundTeam1Points: Int,
    val currentRoundTeam2Points: Int,
    val lastTurnTeam: TeamId?,
    val phase: GamePhase,
) {
    fun totalScore(teamId: TeamId): Int {
        val completedTotal = completedRounds.sumOf { round ->
            when (teamId) {
                TeamId.TEAM_1 -> round.team1Points
                TeamId.TEAM_2 -> round.team2Points
            }
        }
        val currentTotal = when (teamId) {
            TeamId.TEAM_1 -> currentRoundTeam1Points
            TeamId.TEAM_2 -> currentRoundTeam2Points
        }
        return completedTotal + currentTotal
    }

    fun roundStatus(roundType: RoundType): RoundStatus = when {
        completedRounds.any { it.roundType == roundType } -> RoundStatus.COMPLETED
        roundType == currentRound -> RoundStatus.ACTIVE
        else -> RoundStatus.LOCKED
    }

    fun winnerTeamId(): TeamId? {
        val team1Total = totalScore(TeamId.TEAM_1)
        val team2Total = totalScore(TeamId.TEAM_2)
        return when {
            team1Total > team2Total -> TeamId.TEAM_1
            team2Total > team1Total -> TeamId.TEAM_2
            else -> null
        }
    }
}
