package com.timesup.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.timesup.app.domain.model.GameConfig
import com.timesup.app.domain.model.GamePhase
import com.timesup.app.domain.model.MatchState
import com.timesup.app.domain.model.RoundScore
import com.timesup.app.domain.model.RoundType
import com.timesup.app.domain.model.Team
import com.timesup.app.domain.model.TeamId
import com.timesup.app.domain.model.WordCard
import com.timesup.app.ui.components.RoundButtonCard
import com.timesup.app.ui.components.ScoreHeader
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.MutedInk
import com.timesup.app.ui.theme.PanelCardShape
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.Team1Coral
import com.timesup.app.ui.theme.TimesUpTheme
import com.timesup.app.ui.theme.UrgentRose

@Composable
fun RoundHubScreen(
    matchState: MatchState,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onStartActiveRound: () -> Unit,
    onQuitToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showQuitDialog by remember { mutableStateOf(false) }

    val team1Total = matchState.totalScore(TeamId.TEAM_1)
    val team2Total = matchState.totalScore(TeamId.TEAM_2)
    val leadingTeam = when {
        team1Total > team2Total -> TeamId.TEAM_1
        team2Total > team1Total -> TeamId.TEAM_2
        else -> null
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, SoftOutline),
                    shadowElevation = 2.dp,
                ) {
                    IconButton(onClick = { showQuitDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Quitter la partie",
                            tint = DeepInk,
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Les 3 manches",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = DeepInk,
                    )
                    Text(
                        text = "${matchState.matchPool.size} cartes · ${matchState.config.turnDurationSeconds} s / tour",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedInk,
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, SoftOutline),
                    shadowElevation = 2.dp,
                ) {
                    IconButton(onClick = onToggleSound) {
                        Icon(
                            imageVector = if (soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = if (soundEnabled) "Couper le son" else "Activer le son",
                            tint = if (soundEnabled) DeepInk else MutedInk,
                        )
                    }
                }
            }

            // Cumulative Scoreboard
            ScoreHeader(
                team1Name = matchState.team1.name,
                team1Score = team1Total,
                team2Name = matchState.team2.name,
                team2Score = team2Total,
                leadingTeam = leadingTeam,
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Appuie sur la manche active pour jouer",
                style = MaterialTheme.typography.labelLarge,
                color = MutedInk,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
            )

            // 3 vertical column round cards
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                for (roundType in RoundType.entries) {
                    val status = matchState.roundStatus(roundType)
                    val score = matchState.completedRounds.firstOrNull { it.roundType == roundType }
                    RoundButtonCard(
                        roundType = roundType,
                        status = status,
                        completedScore = score,
                        team1Name = matchState.team1.name,
                        team2Name = matchState.team2.name,
                        onClick = onStartActiveRound,
                        modifier = Modifier.testTag("round_button_${roundType.number}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            shape = PanelCardShape,
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Quitter la partie en cours ?",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepInk,
                )
            },
            text = {
                Text(
                    text = "Les scores et la progression de cette partie seront perdus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showQuitDialog = false
                        onQuitToHome()
                    },
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UrgentRose,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Quitter")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showQuitDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Team1Coral),
                ) {
                    Text(
                        text = "Continuer",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
        )
    }
}

private fun sampleMatchStateForHub(
    currentRound: RoundType,
    completed: List<RoundScore>,
): MatchState {
    val pool = List(40) { WordCard(id = "w_$it", text = "Mot $it") }
    return MatchState(
        config = GameConfig(wordCount = 40, turnDurationSeconds = 30),
        team1 = Team(TeamId.TEAM_1, "Les Lions"),
        team2 = Team(TeamId.TEAM_2, "Les Pandas"),
        matchPool = pool,
        currentRound = currentRound,
        completedRounds = completed,
        currentRoundDeck = pool,
        currentRoundTeam1Points = 0,
        currentRoundTeam2Points = 0,
        lastTurnTeam = if (completed.isNotEmpty()) TeamId.TEAM_1 else null,
        phase = GamePhase.RoundHub,
    )
}

@Preview(showBackground = true)
@Composable
fun RoundHubScreenPreview() {
    TimesUpTheme {
        RoundHubScreen(
            matchState = sampleMatchStateForHub(
                currentRound = RoundType.FREE_DESCRIPTION,
                completed = emptyList(),
            ),
            soundEnabled = true,
            onToggleSound = {},
            onStartActiveRound = {},
            onQuitToHome = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RoundHubScreenRound2Preview() {
    TimesUpTheme {
        RoundHubScreen(
            matchState = sampleMatchStateForHub(
                currentRound = RoundType.ONE_WORD,
                completed = listOf(RoundScore(RoundType.FREE_DESCRIPTION, team1Points = 22, team2Points = 18)),
            ),
            soundEnabled = false,
            onToggleSound = {},
            onStartActiveRound = {},
            onQuitToHome = {},
        )
    }
}
