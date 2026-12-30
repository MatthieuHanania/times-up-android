package com.timesup.app.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.timesup.app.domain.model.GamePhase
import com.timesup.app.domain.model.RoundScore
import com.timesup.app.domain.model.TeamId
import com.timesup.app.ui.AppScreen
import com.timesup.app.ui.GameViewModel
import com.timesup.app.ui.screens.HomeScreen
import com.timesup.app.ui.screens.RoundHubScreen
import com.timesup.app.ui.screens.RoundSummaryScreen
import com.timesup.app.ui.screens.SetupScreen
import com.timesup.app.ui.screens.TurnHandoffScreen
import com.timesup.app.ui.screens.TurnPlayScreen
import com.timesup.app.ui.screens.WinnerScreen

@Composable
fun TimesUpNavHost(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = uiState.screen,
        transitionSpec = {
            if (initialState == AppScreen.TURN_PLAY && targetState != AppScreen.TURN_PLAY) {
                // Instant privacy-safe transition so the active word never lingers over handoff/summary.
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.98f, animationSpec = tween(220))) togetherWith
                    fadeOut(animationSpec = tween(160))
            }
        },
        label = "timesup_screen_transition",
        modifier = modifier.fillMaxSize(),
    ) { screen ->
        val matchState = uiState.matchState

        when (screen) {
            AppScreen.HOME -> {
                HomeScreen(
                    onNewGameClick = viewModel::openSetup,
                    hasSavedMatch = uiState.hasSavedMatch,
                    onResumeGameClick = viewModel::resumeSavedMatch,
                    soundEnabled = uiState.soundEnabled,
                    onToggleSound = viewModel::toggleSound,
                )
            }

            AppScreen.SETUP -> {
                SetupScreen(
                    config = uiState.setupConfig,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    onBackClick = viewModel::quitToHome,
                    onWordCountChange = { viewModel.updateSetupConfig(wordCount = it) },
                    onTurnDurationChange = { viewModel.updateSetupConfig(turnDurationSeconds = it) },
                    onTeam1NameChange = { viewModel.updateSetupConfig(team1Name = it) },
                    onTeam2NameChange = { viewModel.updateSetupConfig(team2Name = it) },
                    onStartClick = viewModel::startNewMatch,
                )
            }

            AppScreen.ROUND_HUB -> {
                if (matchState != null) {
                    RoundHubScreen(
                        matchState = matchState,
                        soundEnabled = uiState.soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onStartActiveRound = viewModel::startActiveRound,
                        onQuitToHome = viewModel::quitToHome,
                    )
                } else {
                    Spacer(modifier = Modifier.fillMaxSize())
                }
            }

            AppScreen.TURN_HANDOFF -> {
                val handoff = matchState?.phase as? GamePhase.TurnHandoff
                if (matchState != null && handoff != null) {
                    val nextTeamName = teamName(matchState.team1.name, matchState.team2.name, handoff.nextTeam)
                    val previousTeamName = handoff.previousTeam?.let {
                        teamName(matchState.team1.name, matchState.team2.name, it)
                    }
                    TurnHandoffScreen(
                        nextTeamId = handoff.nextTeam,
                        nextTeamName = nextTeamName,
                        currentRound = matchState.currentRound,
                        remainingCardsCount = matchState.currentRoundDeck.size,
                        previousTeamName = previousTeamName,
                        previousTurnGuessed = handoff.previousTurnGuessed,
                        onStartTurn = viewModel::startTurn,
                    )
                } else {
                    Spacer(modifier = Modifier.fillMaxSize())
                }
            }

            AppScreen.TURN_PLAY -> {
                val turnPhase = matchState?.phase as? GamePhase.TurnPlay
                if (matchState != null && turnPhase != null) {
                    val activeTeamName = teamName(
                        matchState.team1.name,
                        matchState.team2.name,
                        turnPhase.turn.activeTeam,
                    )
                    TurnPlayScreen(
                        turn = turnPhase.turn,
                        activeTeamName = activeTeamName,
                        currentRound = matchState.currentRound,
                        totalTurnSeconds = matchState.config.turnDurationSeconds,
                        currentCard = matchState.currentRoundDeck.firstOrNull(),
                        remainingCardsCount = matchState.currentRoundDeck.size,
                        singleCardBounceEventId = uiState.singleCardBounceEventId,
                        onGuessed = viewModel::onSwipeGuessed,
                        onPassed = viewModel::onSwipePassed,
                        onPause = viewModel::pauseTurn,
                        onResume = viewModel::resumeTurn,
                        onQuitToHome = viewModel::quitToHome,
                        onAppBackgrounded = viewModel::onAppBackgrounded,
                    )
                } else {
                    Spacer(modifier = Modifier.fillMaxSize())
                }
            }

            AppScreen.ROUND_SUMMARY -> {
                val summaryPhase = matchState?.phase as? GamePhase.RoundSummary
                if (matchState != null && summaryPhase != null) {
                    val score = matchState.completedRounds
                        .firstOrNull { it.roundType == summaryPhase.completedRound }
                        ?: RoundScore(summaryPhase.completedRound, 0, 0)
                    RoundSummaryScreen(
                        completedRound = summaryPhase.completedRound,
                        roundScore = score,
                        team1Name = matchState.team1.name,
                        team1TotalScore = matchState.totalScore(TeamId.TEAM_1),
                        team2Name = matchState.team2.name,
                        team2TotalScore = matchState.totalScore(TeamId.TEAM_2),
                        onContinue = viewModel::continueAfterRoundSummary,
                    )
                } else {
                    Spacer(modifier = Modifier.fillMaxSize())
                }
            }

            AppScreen.WINNER -> {
                if (matchState != null) {
                    WinnerScreen(
                        matchState = matchState,
                        onPlayAgain = viewModel::playAgain,
                        onGoHome = viewModel::quitToHome,
                    )
                } else {
                    Spacer(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

private fun teamName(team1Name: String, team2Name: String, teamId: TeamId): String = when (teamId) {
    TeamId.TEAM_1 -> team1Name
    TeamId.TEAM_2 -> team2Name
}
