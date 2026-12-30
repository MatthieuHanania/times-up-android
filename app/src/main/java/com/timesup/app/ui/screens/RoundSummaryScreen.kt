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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.timesup.app.domain.model.RoundScore
import com.timesup.app.domain.model.RoundType
import com.timesup.app.domain.model.TeamId
import com.timesup.app.ui.components.ScoreHeader
import com.timesup.app.ui.components.roundDisplayMeta
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.MutedInk
import com.timesup.app.ui.theme.PanelCardShape
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SunshineGold
import com.timesup.app.ui.theme.SunshineGoldSoft
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.Team1Coral
import com.timesup.app.ui.theme.Team1CoralDark
import com.timesup.app.ui.theme.Team1CoralSoft
import com.timesup.app.ui.theme.Team2Teal
import com.timesup.app.ui.theme.Team2TealSoft
import com.timesup.app.ui.theme.TimesUpTheme

@Composable
fun RoundSummaryScreen(
    completedRound: RoundType,
    roundScore: RoundScore,
    team1Name: String,
    team1TotalScore: Int,
    team2Name: String,
    team2TotalScore: Int,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val roundMeta = roundDisplayMeta(completedRound)
    val nextRound = when (completedRound) {
        RoundType.FREE_DESCRIPTION -> RoundType.ONE_WORD
        RoundType.ONE_WORD -> RoundType.MIME
        RoundType.MIME -> null
    }
    val leadingTeam = when {
        team1TotalScore > team2TotalScore -> TeamId.TEAM_1
        team2TotalScore > team1TotalScore -> TeamId.TEAM_2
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
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
            ) {
                // Header banner
                Surface(
                    shape = PanelCardShape,
                    color = roundMeta.accentColor,
                    border = BorderStroke(3.dp, roundMeta.borderColor),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(roundMeta.onAccentColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Celebration,
                                contentDescription = null,
                                tint = roundMeta.onAccentColor,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Text(
                            text = "Fin de la Manche ${completedRound.number} !",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                            color = roundMeta.onAccentColor,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = roundMeta.shortTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = roundMeta.onAccentColor.copy(alpha = 0.9f),
                        )
                    }
                }

                // Points earned in this round
                Surface(
                    shape = PanelCardShape,
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, SoftOutline),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "Points de la manche",
                            style = MaterialTheme.typography.titleMedium,
                            color = MutedInk,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            RoundPointsPill(
                                teamName = team1Name,
                                points = roundScore.team1Points,
                                accentColor = Team1Coral,
                                containerColor = Team1CoralSoft,
                                modifier = Modifier.weight(1f),
                            )
                            RoundPointsPill(
                                teamName = team2Name,
                                points = roundScore.team2Points,
                                accentColor = Team2Teal,
                                containerColor = Team2TealSoft,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Cumulative totals
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Score cumulé",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                    ScoreHeader(
                        team1Name = team1Name,
                        team1Score = team1TotalScore,
                        team2Name = team2Name,
                        team2Score = team2TotalScore,
                        leadingTeam = leadingTeam,
                    )
                }

                if (nextRound != null) {
                    val nextMeta = roundDisplayMeta(nextRound)
                    Surface(
                        shape = PillShape,
                        color = SunshineGoldSoft,
                        border = BorderStroke(1.5.dp, SunshineGold),
                    ) {
                        Text(
                            text = "Suivante : Manche ${nextRound.number} — ${nextMeta.shortTitle}",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepInk,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Continue button
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .testTag("summary_continue_button"),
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
                Text(
                    text = "Continuer",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun RoundPointsPill(
    teamName: String,
    points: Int,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = PanelCardShape,
        color = containerColor,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = teamName,
                style = MaterialTheme.typography.labelMedium,
                color = DeepInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "+$points",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                ),
                color = accentColor,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RoundSummaryScreenPreview() {
    TimesUpTheme {
        RoundSummaryScreen(
            completedRound = RoundType.FREE_DESCRIPTION,
            roundScore = RoundScore(RoundType.FREE_DESCRIPTION, team1Points = 23, team2Points = 17),
            team1Name = "Les Lions",
            team1TotalScore = 23,
            team2Name = "Les Pandas",
            team2TotalScore = 17,
            onContinue = {},
        )
    }
}
