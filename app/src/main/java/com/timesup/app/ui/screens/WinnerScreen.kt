package com.timesup.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timesup.app.domain.model.GameConfig
import com.timesup.app.domain.model.GamePhase
import com.timesup.app.domain.model.MatchState
import com.timesup.app.domain.model.RoundScore
import com.timesup.app.domain.model.RoundType
import com.timesup.app.domain.model.Team
import com.timesup.app.domain.model.TeamId
import com.timesup.app.ui.components.ConfettiOverlay
import com.timesup.app.ui.components.ScoreHeader
import com.timesup.app.ui.components.roundDisplayMeta
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.MutedInk
import com.timesup.app.ui.theme.PanelCardShape
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SubtleDivider
import com.timesup.app.ui.theme.SunshineGold
import com.timesup.app.ui.theme.SunshineGoldDark
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.Team1Coral
import com.timesup.app.ui.theme.Team1CoralDark
import com.timesup.app.ui.theme.Team2Teal
import com.timesup.app.ui.theme.TimesUpTheme
import com.timesup.app.ui.theme.teamAccentColor
import com.timesup.app.ui.theme.teamDarkColor

@Composable
fun WinnerScreen(
    matchState: MatchState,
    onPlayAgain: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val winnerId = matchState.winnerTeamId()
    val team1Total = matchState.totalScore(TeamId.TEAM_1)
    val team2Total = matchState.totalScore(TeamId.TEAM_2)
    val winnerName = when (winnerId) {
        TeamId.TEAM_1 -> matchState.team1.name
        TeamId.TEAM_2 -> matchState.team2.name
        null -> null
    }
    val bannerColor = if (winnerId != null) teamAccentColor(winnerId) else SunshineGold
    val bannerBorder = if (winnerId != null) teamDarkColor(winnerId) else SunshineGoldDark
    val bannerTextColor = if (winnerId != null) Color.White else DeepInk

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Smooth celebratory confetti canvas behind content
            ConfettiOverlay(modifier = Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Spacer(modifier = Modifier.height(6.dp))

                    // Trophy Banner
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("winner_banner"),
                        shape = PanelCardShape,
                        color = bannerColor,
                        border = BorderStroke(3.dp, bannerBorder),
                        shadowElevation = 10.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(bannerTextColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (winnerId != null) {
                                        Icons.Rounded.EmojiEvents
                                    } else {
                                        Icons.Rounded.Handshake
                                    },
                                    contentDescription = null,
                                    tint = if (winnerId != null) SunshineGold else DeepInk,
                                    modifier = Modifier.size(44.dp),
                                )
                            }
                            Text(
                                text = if (winnerName != null) {
                                    "$winnerName remporte la partie !"
                                } else {
                                    "Égalité parfaite !"
                                },
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                ),
                                color = bannerTextColor,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = if (winnerId != null) "Bravo pour cette super partie !" else "Une revanche s'impose !",
                                style = MaterialTheme.typography.bodyMedium,
                                color = bannerTextColor.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    // Final cumulative scores
                    ScoreHeader(
                        team1Name = matchState.team1.name,
                        team1Score = team1Total,
                        team2Name = matchState.team2.name,
                        team2Score = team2Total,
                        leadingTeam = winnerId,
                    )

                    // Full round-by-round breakdown table
                    Surface(
                        shape = PanelCardShape,
                        color = SurfaceWhite.copy(alpha = 0.96f),
                        border = BorderStroke(1.5.dp, SoftOutline),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Détail des manches",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepInk,
                            )

                            // Table Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Manche",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedInk,
                                    modifier = Modifier.weight(1.6f),
                                )
                                Text(
                                    text = matchState.team1.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Team1Coral,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = matchState.team2.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Team2Teal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            HorizontalDivider(color = SubtleDivider)

                            for (roundType in RoundType.entries) {
                                val roundScore = matchState.completedRounds
                                    .firstOrNull { it.roundType == roundType }
                                val meta = roundDisplayMeta(roundType)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "M${roundType.number} · ${meta.shortTitle}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DeepInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1.6f),
                                    )
                                    Text(
                                        text = (roundScore?.team1Points ?: 0).toString(),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = DeepInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = (roundScore?.team2Points ?: 0).toString(),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = DeepInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }

                            HorizontalDivider(color = SoftOutline, thickness = 1.5.dp)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = DeepInk,
                                    modifier = Modifier.weight(1.6f),
                                )
                                Text(
                                    text = team1Total.toString(),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = Team1Coral,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = team2Total.toString(),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = Team2Teal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // Bottom CTAs
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("winner_replay_button"),
                        shape = PillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Team1Coral,
                            contentColor = Color.White,
                        ),
                        border = BorderStroke(2.dp, Team1CoralDark),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 2.dp,
                        ),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Nouvelle partie",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }

                    OutlinedButton(
                        onClick = onGoHome,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = PillShape,
                        border = BorderStroke(2.dp, SoftOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceWhite,
                            contentColor = DeepInk,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Accueil",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }
    }
}

private fun sampleWinnerState(scores: List<RoundScore>): MatchState = MatchState(
    config = GameConfig(wordCount = 40, turnDurationSeconds = 30),
    team1 = Team(TeamId.TEAM_1, "Les Lions"),
    team2 = Team(TeamId.TEAM_2, "Les Pandas"),
    matchPool = emptyList(),
    currentRound = RoundType.MIME,
    completedRounds = scores,
    currentRoundDeck = emptyList(),
    currentRoundTeam1Points = 0,
    currentRoundTeam2Points = 0,
    lastTurnTeam = TeamId.TEAM_1,
    phase = GamePhase.Winner,
)

@Preview(showBackground = true)
@Composable
fun WinnerScreenPreview() {
    TimesUpTheme {
        WinnerScreen(
            matchState = sampleWinnerState(
                listOf(
                    RoundScore(RoundType.FREE_DESCRIPTION, 22, 18),
                    RoundScore(RoundType.ONE_WORD, 19, 21),
                    RoundScore(RoundType.MIME, 24, 16),
                ),
            ),
            onPlayAgain = {},
            onGoHome = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WinnerScreenTiePreview() {
    TimesUpTheme {
        WinnerScreen(
            matchState = sampleWinnerState(
                listOf(
                    RoundScore(RoundType.FREE_DESCRIPTION, 20, 20),
                    RoundScore(RoundType.ONE_WORD, 18, 22),
                    RoundScore(RoundType.MIME, 22, 18),
                ),
            ),
            onPlayAgain = {},
            onGoHome = {},
        )
    }
}
