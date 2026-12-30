package com.timesup.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LooksOne
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.timesup.app.ui.theme.AmberDark
import com.timesup.app.ui.theme.CreamCanvas
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.EmeraldDark
import com.timesup.app.ui.theme.MutedInk
import com.timesup.app.ui.theme.PanelCardShape
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SunshineGold
import com.timesup.app.ui.theme.SunshineGoldBorder
import com.timesup.app.ui.theme.SunshineGoldDark
import com.timesup.app.ui.theme.SunshineGoldSoft
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.Team1Coral
import com.timesup.app.ui.theme.Team1CoralBorder
import com.timesup.app.ui.theme.Team1CoralDark
import com.timesup.app.ui.theme.Team1CoralSoft
import com.timesup.app.ui.theme.Team2Teal
import com.timesup.app.ui.theme.Team2TealBorder
import com.timesup.app.ui.theme.Team2TealDark
import com.timesup.app.ui.theme.Team2TealSoft
import com.timesup.app.ui.theme.TimesUpTheme

@Composable
fun RulesDialog(
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        RulesDialogContent(
            onDismiss = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
        )
    }
}

@Composable
fun RulesDialogContent(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.testTag("rules_dialog"),
        shape = PanelCardShape,
        color = CreamCanvas,
        border = BorderStroke(2.dp, SoftOutline),
        shadowElevation = 12.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SunshineGoldSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = SunshineGoldDark,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = "Règles du jeu",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = DeepInk,
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, SoftOutline),
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fermer les règles",
                            tint = DeepInk,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "2 équipes s'affrontent sur 3 manches avec les mêmes cartes, mélangées à chaque manche. L'équipe avec le plus de points gagne !",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = MutedInk,
                )

                // How to play a turn
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, SoftOutline),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Comment jouer un tour",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = DeepInk,
                        )
                        TurnRuleRow(
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            tint = EmeraldDark,
                            text = "Glisse à droite (Trouvé) : +1 point, la carte est gagnée pour la manche.",
                        )
                        TurnRuleRow(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            tint = AmberDark,
                            text = "Glisse à gauche (Passer) : la carte repart sous le paquet (passages illimités sur les 3 manches).",
                        )
                        TurnRuleRow(
                            icon = Icons.Rounded.Timer,
                            tint = Team1CoralDark,
                            text = "Fin du chrono : on passe le téléphone à l'autre équipe.",
                        )
                    }
                }

                // 3 Rounds
                RuleRoundCard(
                    title = "Manche 1 · Description libre",
                    description = "Décris le mot librement avec autant de mots que tu veux, sans jamais prononcer le mot écrit ni un mot de la même famille.",
                    icon = Icons.Rounded.RecordVoiceOver,
                    accentColor = Team1Coral,
                    titleColor = Team1CoralDark,
                    containerColor = Team1CoralSoft,
                    borderColor = Team1CoralBorder,
                )

                RuleRoundCard(
                    title = "Manche 2 · Un seul mot",
                    description = "Mêmes cartes ! Tu n'as droit qu'à un seul mot par carte pour faire deviner. Interdit de mimer ou de faire des phrases.",
                    icon = Icons.Rounded.LooksOne,
                    accentColor = SunshineGold,
                    titleColor = SunshineGoldDark,
                    containerColor = SunshineGoldSoft,
                    borderColor = SunshineGoldBorder,
                    iconTint = DeepInk,
                )

                RuleRoundCard(
                    title = "Manche 3 · Mime",
                    description = "Toujours les mêmes cartes ! Interdit de parler ou de faire des bruits : fais deviner uniquement en mimant !",
                    icon = Icons.Rounded.TheaterComedy,
                    accentColor = Team2Teal,
                    titleColor = Team2TealDark,
                    containerColor = Team2TealSoft,
                    borderColor = Team2TealBorder,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer CTA
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("rules_close_button"),
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Team1Coral,
                    contentColor = Color.White,
                ),
                border = BorderStroke(2.dp, Team1CoralDark),
                contentPadding = PaddingValues(horizontal = 24.dp),
            ) {
                Text(
                    text = "C'est compris !",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }
    }
}

@Composable
private fun TurnRuleRow(
    icon: ImageVector,
    tint: Color,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ),
            color = DeepInk,
        )
    }
}

@Composable
private fun RuleRoundCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    titleColor: Color,
    containerColor: Color,
    borderColor: Color,
    iconTint: Color = Color.White,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                    ),
                    color = titleColor,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    ),
                    color = DeepInk,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RulesDialogPreview() {
    TimesUpTheme {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
        ) {
            RulesDialogContent(onDismiss = {})
        }
    }
}
