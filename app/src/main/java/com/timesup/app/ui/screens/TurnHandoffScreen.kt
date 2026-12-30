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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timesup.app.domain.model.RoundType
import com.timesup.app.domain.model.TeamId
import com.timesup.app.ui.components.roundDisplayMeta
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.EmeraldGuessed
import com.timesup.app.ui.theme.EmeraldSoft
import com.timesup.app.ui.theme.MutedInk
import com.timesup.app.ui.theme.PanelCardShape
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.TimesUpTheme
import com.timesup.app.ui.theme.WordCardShape
import com.timesup.app.ui.theme.teamAccentColor
import com.timesup.app.ui.theme.teamDarkColor
import com.timesup.app.ui.theme.teamSoftColor

@Composable
fun TurnHandoffScreen(
    nextTeamId: TeamId,
    nextTeamName: String,
    currentRound: RoundType,
    remainingCardsCount: Int,
    previousTeamName: String?,
    previousTurnGuessed: Int?,
    onStartTurn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = teamAccentColor(nextTeamId)
    val teamDark = teamDarkColor(nextTeamId)
    val teamSoft = teamSoftColor(nextTeamId)
    val roundMeta = roundDisplayMeta(currentRound)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp),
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
                // Top round chip + previous turn pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                Surface(
                    shape = PillShape,
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, SoftOutline),
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = roundMeta.icon,
                            contentDescription = null,
                            tint = roundMeta.accentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Manche ${currentRound.number} · ${roundMeta.shortTitle}",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepInk,
                        )
                    }
                }

                if (previousTeamName != null && previousTurnGuessed != null) {
                    Surface(
                        shape = PillShape,
                        color = EmeraldSoft,
                        border = BorderStroke(1.5.dp, EmeraldGuessed.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldGuessed,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "$previousTeamName a trouvé $previousTurnGuessed ${if (previousTurnGuessed <= 1) "mot" else "mots"} !",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Center vibrant team banner — NEVER displays any word card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Hidden card-back silhouette motif
                Box(
                    modifier = Modifier.size(width = 168.dp, height = 112.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier
                            .size(width = 132.dp, height = 92.dp)
                            .graphicsLayer {
                                rotationZ = -9f
                                translationX = -16.dp.toPx()
                            },
                        shape = WordCardShape,
                        color = teamSoft,
                        border = BorderStroke(2.dp, teamColor.copy(alpha = 0.45f)),
                    ) {}
                    Surface(
                        modifier = Modifier
                            .size(width = 138.dp, height = 96.dp)
                            .graphicsLayer { rotationZ = 4f },
                        shape = WordCardShape,
                        color = SurfaceWhite,
                        border = BorderStroke(2.5.dp, teamColor),
                        shadowElevation = 6.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = teamColor,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Mot caché",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedInk,
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = PanelCardShape,
                    color = teamColor,
                    border = BorderStroke(3.dp, teamDark),
                    shadowElevation = 10.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Text(
                            text = "Au tour de",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Text(
                            text = "$nextTeamName !",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black,
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    shape = PillShape,
                    color = teamSoft,
                    border = BorderStroke(1.5.dp, teamColor.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            tint = teamDark,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Il reste $remainingCardsCount ${if (remainingCardsCount <= 1) "carte" else "cartes"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepInk,
                        )
                    }
                }

                Text(
                    text = "Passe le téléphone à $nextTeamName avant de lancer le chrono.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Start Turn CTA
            Button(
                onClick = onStartTurn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("handoff_start_button"),
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = teamColor,
                    contentColor = Color.White,
                ),
                border = BorderStroke(2.dp, teamDark),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 7.dp,
                    pressedElevation = 2.dp,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Prêt ! Lancer le chrono",
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TurnHandoffScreenPreview() {
    TimesUpTheme {
        TurnHandoffScreen(
            nextTeamId = TeamId.TEAM_2,
            nextTeamName = "Les Pandas",
            currentRound = RoundType.FREE_DESCRIPTION,
            remainingCardsCount = 27,
            previousTeamName = "Les Lions",
            previousTurnGuessed = 6,
            onStartTurn = {},
        )
    }
}
