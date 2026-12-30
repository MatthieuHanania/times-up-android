package com.timesup.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.timesup.app.domain.model.RoundType
import com.timesup.app.domain.model.TeamId
import com.timesup.app.domain.model.TurnState
import com.timesup.app.domain.model.WordCard
import com.timesup.app.ui.components.CountdownTimer
import com.timesup.app.ui.components.SwipeActionRequest
import com.timesup.app.ui.components.SwipeDirection
import com.timesup.app.ui.components.SwipeableWordCard
import com.timesup.app.ui.components.roundDisplayMeta
import com.timesup.app.ui.theme.AmberDark
import com.timesup.app.ui.theme.AmberPass
import com.timesup.app.ui.theme.AmberSoft
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.EmeraldDark
import com.timesup.app.ui.theme.EmeraldGuessed
import com.timesup.app.ui.theme.MutedInk
import com.timesup.app.ui.theme.PanelCardShape
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.TimesUpTheme
import com.timesup.app.ui.theme.UrgentRose
import com.timesup.app.ui.theme.WordCardShape
import com.timesup.app.ui.theme.teamAccentColor
import com.timesup.app.ui.theme.teamSoftColor

@Composable
fun TurnPlayScreen(
    turn: TurnState,
    activeTeamName: String,
    currentRound: RoundType,
    totalTurnSeconds: Int,
    currentCard: WordCard?,
    remainingCardsCount: Int,
    singleCardBounceEventId: Long,
    onGuessed: () -> Unit,
    onPassed: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onQuitToHome: () -> Unit,
    onAppBackgrounded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = teamAccentColor(turn.activeTeam)
    val teamSoft = teamSoftColor(turn.activeTeam)
    val roundMeta = roundDisplayMeta(currentRound)

    var nextTriggerId by remember { mutableLongStateOf(0L) }
    var swipeTrigger by remember { mutableStateOf<SwipeActionRequest?>(null) }

    LaunchedEffect(turn.isPaused) {
        if (turn.isPaused) {
            swipeTrigger = null
        }
    }

    BackHandler {
        if (!turn.isPaused) {
            onPause()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        onAppBackgrounded()
    }

    fun requestSwipe(direction: SwipeDirection) {
        if (turn.isPaused || currentCard == null) return
        val newId = nextTriggerId + 1L
        nextTriggerId = newId
        swipeTrigger = SwipeActionRequest(id = newId, direction = direction)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top HUD
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Active team pill
                        Surface(
                            shape = PillShape,
                            color = teamSoft,
                            border = BorderStroke(1.5.dp, teamColor.copy(alpha = 0.65f)),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(teamColor),
                                )
                                Text(
                                    text = activeTeamName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        CountdownTimer(
                            remainingSeconds = turn.remainingSeconds,
                            totalSeconds = totalTurnSeconds,
                            isPaused = turn.isPaused,
                            accentColor = teamColor,
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = CircleShape,
                            color = SurfaceWhite,
                            border = BorderStroke(1.5.dp, SoftOutline),
                            shadowElevation = 2.dp,
                        ) {
                            IconButton(
                                onClick = onPause,
                                modifier = Modifier.testTag("turn_pause_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Pause,
                                    contentDescription = "Mettre en pause",
                                    tint = DeepInk,
                                )
                            }
                        }
                    }

                    // Round badge + remaining cards counter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                                color = MutedInk,
                            )
                        }

                        Surface(
                            shape = PillShape,
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, SoftOutline),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Style,
                                    contentDescription = null,
                                    tint = teamColor,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = "$remainingCardsCount ${if (remainingCardsCount <= 1) "restante" else "restantes"}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = DeepInk,
                                )
                            }
                        }
                    }
                }

                // Center card stage — completely obscures word text when paused!
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (turn.isPaused) {
                        PausedCardPlaceholder(teamColor = teamColor)
                    } else if (currentCard != null) {
                        SwipeableWordCard(
                            card = currentCard,
                            teamColor = teamColor,
                            isInteractionEnabled = true,
                            isSingleCard = remainingCardsCount <= 1,
                            singleCardBounceEventId = singleCardBounceEventId,
                            swipeTrigger = swipeTrigger,
                            onGuessed = onGuessed,
                            onPassed = onPassed,
                            onSwipeTriggerConsumed = { consumedId ->
                                if (swipeTrigger?.id == consumedId) {
                                    swipeTrigger = null
                                }
                            },
                            modifier = Modifier.testTag("turn_word_card"),
                        )
                    }

                    // Swipe legend
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                tint = AmberDark,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Glisse : Passer",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedInk,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Glisse : Trouvé",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedInk,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = EmeraldDark,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                // Bottom accessible action buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Button(
                        onClick = { requestSwipe(SwipeDirection.PASSED) },
                        enabled = !turn.isPaused && currentCard != null,
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                            .testTag("turn_pass_button"),
                        shape = PillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberSoft,
                            contentColor = DeepInk,
                        ),
                        border = BorderStroke(2.5.dp, AmberPass),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 3.dp,
                            pressedElevation = 1.dp,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = AmberDark,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Passer",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        )
                    }

                    Button(
                        onClick = { requestSwipe(SwipeDirection.GUESSED) },
                        enabled = !turn.isPaused && currentCard != null,
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                            .testTag("turn_guessed_button"),
                        shape = PillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGuessed,
                            contentColor = Color.White,
                        ),
                        border = BorderStroke(2.5.dp, EmeraldDark),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 5.dp,
                            pressedElevation = 2.dp,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Trouvé",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        )
                    }
                }
            }
        }

        // Modal pause overlay obscuring entire screen
        if (turn.isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepInk.copy(alpha = 0.72f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(horizontal = 28.dp)
                    .testTag("pause_overlay"),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = PanelCardShape,
                    color = SurfaceWhite,
                    border = BorderStroke(2.5.dp, teamColor),
                    shadowElevation = 14.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(teamSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = null,
                                tint = teamColor,
                                modifier = Modifier.size(34.dp),
                            )
                        }

                        Text(
                            text = "Partie en pause",
                            style = MaterialTheme.typography.headlineLarge,
                            color = DeepInk,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Le chrono est arrêté et la carte est masquée.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = onResume,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = PillShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = teamColor,
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reprendre",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            )
                        }

                        OutlinedButton(
                            onClick = onQuitToHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = PillShape,
                            border = BorderStroke(1.5.dp, UrgentRose.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = UrgentRose),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Quitter la partie",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PausedCardPlaceholder(teamColor: Color) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(330.dp),
        shape = WordCardShape,
        color = SurfaceWhite,
        border = BorderStroke(2.5.dp, teamColor.copy(alpha = 0.4f)),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.VisibilityOff,
                contentDescription = "Mot masqué pendant la pause",
                tint = MutedInk,
                modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Mot masqué",
                style = MaterialTheme.typography.titleLarge,
                color = MutedInk,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TurnPlayScreenPreview() {
    TimesUpTheme {
        TurnPlayScreen(
            turn = TurnState(
                activeTeam = TeamId.TEAM_1,
                remainingSeconds = 18,
                guessedThisTurn = 4,
                isPaused = false,
            ),
            activeTeamName = "Les Lions",
            currentRound = RoundType.FREE_DESCRIPTION,
            totalTurnSeconds = 30,
            currentCard = WordCard("w_1", "Tour Eiffel"),
            remainingCardsCount = 24,
            singleCardBounceEventId = 0L,
            onGuessed = {},
            onPassed = {},
            onPause = {},
            onResume = {},
            onQuitToHome = {},
            onAppBackgrounded = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TurnPlayScreenPausedPreview() {
    TimesUpTheme {
        TurnPlayScreen(
            turn = TurnState(
                activeTeam = TeamId.TEAM_2,
                remainingSeconds = 4,
                guessedThisTurn = 2,
                isPaused = true,
            ),
            activeTeamName = "Les Pandas",
            currentRound = RoundType.ONE_WORD,
            totalTurnSeconds = 30,
            currentCard = WordCard("w_2", "Secret caché"),
            remainingCardsCount = 12,
            singleCardBounceEventId = 0L,
            onGuessed = {},
            onPassed = {},
            onPause = {},
            onResume = {},
            onQuitToHome = {},
            onAppBackgrounded = {},
        )
    }
}
