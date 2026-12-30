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
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timesup.app.domain.engine.GameEngine
import com.timesup.app.domain.engine.WordSelector
import com.timesup.app.domain.model.GameConfig
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.MutedInk
import com.timesup.app.ui.theme.PanelCardShape
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SunshineGold
import com.timesup.app.ui.theme.SunshineGoldDark
import com.timesup.app.ui.theme.SunshineGoldSoft
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.Team1Coral
import com.timesup.app.ui.theme.Team1CoralDark
import com.timesup.app.ui.theme.Team1CoralSoft
import com.timesup.app.ui.theme.Team2Teal
import com.timesup.app.ui.theme.Team2TealSoft
import com.timesup.app.ui.theme.TimesUpTheme
import com.timesup.app.ui.theme.UrgentRose
import com.timesup.app.ui.theme.UrgentRoseSoft

private val WORD_COUNT_PRESETS = listOf(20, 30, 40, 60)
private val TURN_DURATION_OPTIONS = listOf(30, 45, 60)
private const val WORD_COUNT_STEP = 5

@Composable
fun SetupScreen(
    config: GameConfig,
    isLoading: Boolean,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onWordCountChange: (Int) -> Unit,
    onTurnDurationChange: (Int) -> Unit,
    onTeam1NameChange: (String) -> Unit,
    onTeam2NameChange: (String) -> Unit,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .padding(horizontal = 20.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, SoftOutline),
                    shadowElevation = 2.dp,
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Retour à l'accueil",
                            tint = DeepInk,
                        )
                    }
                }
                Column {
                    Text(
                        text = "Préparez la partie",
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepInk,
                    )
                    Text(
                        text = "Choisissez vos cartes, vos équipes et le chrono",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk,
                    )
                }
            }

            // Scrollable configuration cards
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (errorMessage != null) {
                    Surface(
                        shape = PanelCardShape,
                        color = UrgentRoseSoft,
                        border = BorderStroke(1.5.dp, UrgentRose),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = UrgentRose,
                            )
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = UrgentRose,
                            )
                        }
                    }
                }

                // Hero Word Count Card
                Surface(
                    shape = PanelCardShape,
                    color = SurfaceWhite,
                    border = BorderStroke(2.dp, SunshineGold),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.align(Alignment.Start),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(SunshineGoldSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Style,
                                    contentDescription = null,
                                    tint = SunshineGoldDark,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = "Nombre de cartes",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepInk,
                            )
                        }

                        // Stepper row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                        ) {
                            StepperButton(
                                icon = Icons.Rounded.Remove,
                                contentDescription = "Retirer 5 cartes",
                                enabled = config.wordCount > WordSelector.MIN_WORD_COUNT,
                                onClick = {
                                    onWordCountChange(
                                        (config.wordCount - WORD_COUNT_STEP)
                                            .coerceAtLeast(WordSelector.MIN_WORD_COUNT),
                                    )
                                },
                                modifier = Modifier.testTag("setup_word_count_minus"),
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = config.wordCount.toString(),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 46.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = DeepInk,
                                )
                                Text(
                                    text = "cartes à deviner",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedInk,
                                )
                            }

                            StepperButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Ajouter 5 cartes",
                                enabled = config.wordCount < WordSelector.MAX_WORD_COUNT,
                                onClick = {
                                    onWordCountChange(
                                        (config.wordCount + WORD_COUNT_STEP)
                                            .coerceAtMost(WordSelector.MAX_WORD_COUNT),
                                    )
                                },
                                modifier = Modifier.testTag("setup_word_count_plus"),
                            )
                        }

                        // Preset chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (preset in WORD_COUNT_PRESETS) {
                                val isSelected = config.wordCount == preset
                                SelectableChip(
                                    label = preset.toString(),
                                    selected = isSelected,
                                    selectedColor = SunshineGold,
                                    selectedContentColor = DeepInk,
                                    selectedBorderColor = SunshineGoldDark,
                                    onClick = { onWordCountChange(preset) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("setup_word_count_$preset"),
                                )
                            }
                        }
                    }
                }

                // Teams Card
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Team1CoralSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = Team1Coral,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = "Nom des équipes",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepInk,
                            )
                        }

                        TeamNameField(
                            label = "Équipe 1",
                            value = config.team1Name,
                            accentColor = Team1Coral,
                            onValueChange = { raw ->
                                onTeam1NameChange(raw.take(GameEngine.MAX_TEAM_NAME_LENGTH))
                            },
                            imeAction = ImeAction.Next,
                        )

                        TeamNameField(
                            label = "Équipe 2",
                            value = config.team2Name,
                            accentColor = Team2Teal,
                            onValueChange = { raw ->
                                onTeam2NameChange(raw.take(GameEngine.MAX_TEAM_NAME_LENGTH))
                            },
                            imeAction = ImeAction.Done,
                        )
                    }
                }

                // Turn Duration Card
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Team2TealSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = Team2Teal,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = "Durée d'un tour",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepInk,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            for (duration in TURN_DURATION_OPTIONS) {
                                val isSelected = config.turnDurationSeconds == duration
                                SelectableChip(
                                    label = "$duration s",
                                    selected = isSelected,
                                    selectedColor = Team2Teal,
                                    selectedContentColor = Color.White,
                                    selectedBorderColor = Team2Teal,
                                    onClick = { onTurnDurationChange(duration) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Start CTA
            Button(
                onClick = onStartClick,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 18.dp)
                    .height(60.dp)
                    .testTag("setup_start_button"),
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
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(24.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "C'est parti !",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = if (enabled) SunshineGoldSoft else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 2.dp,
            color = if (enabled) SunshineGoldDark else SoftOutline,
        ),
        shadowElevation = if (enabled) 2.dp else 0.dp,
        modifier = modifier.size(50.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) DeepInk else MutedInk.copy(alpha = 0.45f),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    selectedContentColor: Color,
    selectedBorderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = PillShape,
        color = if (selected) selectedColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.5.dp,
            color = if (selected) selectedBorderColor else SoftOutline,
        ),
        shadowElevation = if (selected) 3.dp else 0.dp,
        modifier = modifier.height(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) selectedContentColor else DeepInk,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TeamNameField(
    label: String,
    value: String,
    accentColor: Color,
    onValueChange: (String) -> Unit,
    imeAction: ImeAction,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        singleLine = true,
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(accentColor),
            )
        },
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor,
            unfocusedBorderColor = SoftOutline,
            focusedLabelColor = accentColor,
            cursorColor = accentColor,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color(0xFFFFFCF8),
        ),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = imeAction,
        ),
        supportingText = {
            Text(
                text = "${value.length}/${GameEngine.MAX_TEAM_NAME_LENGTH}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedInk,
            )
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true)
@Composable
fun SetupScreenPreview() {
    TimesUpTheme {
        SetupScreen(
            config = GameConfig(
                wordCount = 40,
                turnDurationSeconds = 30,
                team1Name = "Les Lions",
                team2Name = "Les Pandas",
            ),
            isLoading = false,
            errorMessage = null,
            onBackClick = {},
            onWordCountChange = {},
            onTurnDurationChange = {},
            onTeam1NameChange = {},
            onTeam2NameChange = {},
            onStartClick = {},
        )
    }
}
