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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.TheaterComedy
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timesup.app.R
import com.timesup.app.ui.components.RulesDialog
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.MutedInk
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SunshineGold
import com.timesup.app.ui.theme.SunshineGoldDark
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.Team1Coral
import com.timesup.app.ui.theme.Team1CoralDark
import com.timesup.app.ui.theme.Team1CoralSoft
import com.timesup.app.ui.theme.Team2Teal
import com.timesup.app.ui.theme.Team2TealDark
import com.timesup.app.ui.theme.TimesUpTheme
import com.timesup.app.ui.theme.WordCardShape

@Composable
fun HomeScreen(
    onNewGameClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasSavedMatch: Boolean = false,
    onResumeGameClick: () -> Unit = {},
    soundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
) {
    var showRulesDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
        ) {
            // Subtle decorative background dots
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 80.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(SunshineGold.copy(alpha = 0.55f)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(bottom = 180.dp, end = 8.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Team2Teal.copy(alpha = 0.45f)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 160.dp, start = 10.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Team1Coral.copy(alpha = 0.25f)),
            )

            // Overlap-safe vertical flow for top bar, hero, and bottom CTAs
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top bar with Sound toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = PillShape,
                        color = Team1CoralSoft,
                        border = BorderStroke(1.5.dp, Team1Coral.copy(alpha = 0.35f)),
                    ) {
                        Text(
                            text = "JEU DE SOIRÉE · 3 MANCHES",
                            style = MaterialTheme.typography.labelSmall,
                            color = Team1CoralDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = SurfaceWhite,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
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

                // Center hero
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    PlayfulCardStack()

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp),
                        color = DeepInk,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = PillShape,
                        color = SurfaceWhite,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Text(
                            text = "Décris  ·  Un mot  ·  Mime",
                            style = MaterialTheme.typography.titleMedium,
                            color = Team1Coral,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        )
                    }
                }

                // Bottom CTAs
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = onNewGameClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .testTag("home_start_button"),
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
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Nouvelle partie",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }

                    if (hasSavedMatch) {
                        OutlinedButton(
                            onClick = onResumeGameClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = PillShape,
                            border = BorderStroke(2.dp, Team2Teal),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SurfaceWhite,
                                contentColor = Team2TealDark,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Restore,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reprendre la partie",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showRulesDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("home_rules_button"),
                        shape = PillShape,
                        border = BorderStroke(1.5.dp, SoftOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceWhite,
                            contentColor = DeepInk,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = SunshineGoldDark,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Règles du jeu",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        )
                    }
                }
            }
        }
    }

    if (showRulesDialog) {
        RulesDialog(onDismiss = { showRulesDialog = false })
    }
}

@Composable
private fun PlayfulCardStack() {
    Box(
        modifier = Modifier
            .width(260.dp)
            .height(210.dp),
        contentAlignment = Alignment.Center,
    ) {
        DecorativeMiniCard(
            label = "Mime !",
            icon = Icons.Rounded.TheaterComedy,
            containerColor = Team2Teal,
            borderColor = Team2TealDark,
            contentColor = Color.White,
            modifier = Modifier
                .offset(x = 34.dp, y = 10.dp)
                .graphicsLayer { rotationZ = 14f },
        )
        DecorativeMiniCard(
            label = "Décris !",
            icon = Icons.Rounded.RecordVoiceOver,
            containerColor = Team1Coral,
            borderColor = Team1CoralDark,
            contentColor = Color.White,
            modifier = Modifier
                .offset(x = (-34).dp, y = 14.dp)
                .graphicsLayer { rotationZ = -13f },
        )
        Surface(
            modifier = Modifier
                .width(160.dp)
                .height(178.dp)
                .graphicsLayer { rotationZ = -2f },
            shape = WordCardShape,
            color = SunshineGold,
            border = BorderStroke(3.dp, SunshineGoldDark),
            shadowElevation = 10.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = DeepInk,
                    modifier = Modifier.size(34.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "1 seul\nmot !",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = DeepInk,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun DecorativeMiniCard(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .width(136.dp)
            .height(158.dp),
        shape = WordCardShape,
        color = containerColor,
        border = BorderStroke(2.5.dp, borderColor),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(30.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = contentColor,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    TimesUpTheme {
        HomeScreen(
            onNewGameClick = {},
            hasSavedMatch = true,
            soundEnabled = true,
        )
    }
}
