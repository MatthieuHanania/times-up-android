package com.timesup.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LooksOne
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.timesup.app.domain.model.RoundScore
import com.timesup.app.domain.model.RoundStatus
import com.timesup.app.domain.model.RoundType
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.EmeraldGuessed
import com.timesup.app.ui.theme.EmeraldSoft
import com.timesup.app.ui.theme.LockedBorder
import com.timesup.app.ui.theme.LockedGray
import com.timesup.app.ui.theme.LockedSurface
import com.timesup.app.ui.theme.MutedInk
import com.timesup.app.ui.theme.PanelCardShape
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SunshineGold
import com.timesup.app.ui.theme.SunshineGoldDark
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.Team1Coral
import com.timesup.app.ui.theme.Team1CoralDark
import com.timesup.app.ui.theme.Team2Teal
import com.timesup.app.ui.theme.Team2TealDark

data class RoundDisplayMeta(
    val shortTitle: String,
    val fullTitle: String,
    val ruleDescription: String,
    val accentColor: Color,
    val borderColor: Color,
    val onAccentColor: Color,
    val icon: ImageVector,
)

fun roundDisplayMeta(roundType: RoundType): RoundDisplayMeta = when (roundType) {
    RoundType.FREE_DESCRIPTION -> RoundDisplayMeta(
        shortTitle = "Description libre",
        fullTitle = "Manche 1 — Description libre",
        ruleDescription = "Décris le mot avec autant de mots que tu veux",
        accentColor = Team1Coral,
        borderColor = Team1CoralDark,
        onAccentColor = Color.White,
        icon = Icons.Rounded.RecordVoiceOver,
    )

    RoundType.ONE_WORD -> RoundDisplayMeta(
        shortTitle = "Un seul mot",
        fullTitle = "Manche 2 — Un seul mot",
        ruleDescription = "Un seul mot autorisé pour faire deviner",
        accentColor = SunshineGold,
        borderColor = SunshineGoldDark,
        onAccentColor = DeepInk,
        icon = Icons.Rounded.LooksOne,
    )

    RoundType.MIME -> RoundDisplayMeta(
        shortTitle = "Mime",
        fullTitle = "Manche 3 — Mime",
        ruleDescription = "Interdit de parler, place au mime !",
        accentColor = Team2Teal,
        borderColor = Team2TealDark,
        onAccentColor = Color.White,
        icon = Icons.Rounded.TheaterComedy,
    )
}

@Composable
fun RoundButtonCard(
    roundType: RoundType,
    status: RoundStatus,
    completedScore: RoundScore?,
    team1Name: String,
    team2Name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val meta = roundDisplayMeta(roundType)
    val isActive = status == RoundStatus.ACTIVE
    val isCompleted = status == RoundStatus.COMPLETED

    val containerColor = when (status) {
        RoundStatus.ACTIVE -> meta.accentColor
        RoundStatus.COMPLETED -> SurfaceWhite
        RoundStatus.LOCKED -> LockedSurface
    }
    val borderStroke = when (status) {
        RoundStatus.ACTIVE -> BorderStroke(2.5.dp, meta.borderColor)
        RoundStatus.COMPLETED -> BorderStroke(2.dp, EmeraldGuessed.copy(alpha = 0.55f))
        RoundStatus.LOCKED -> BorderStroke(1.5.dp, LockedBorder)
    }
    val titleColor = when (status) {
        RoundStatus.ACTIVE -> meta.onAccentColor
        RoundStatus.COMPLETED -> DeepInk
        RoundStatus.LOCKED -> LockedGray
    }
    val subtitleColor = when (status) {
        RoundStatus.ACTIVE -> meta.onAccentColor.copy(alpha = 0.9f)
        RoundStatus.COMPLETED -> MutedInk
        RoundStatus.LOCKED -> LockedGray.copy(alpha = 0.85f)
    }

    val statusDescription = when (status) {
        RoundStatus.ACTIVE -> "${meta.fullTitle}, active. Appuyer pour commencer."
        RoundStatus.COMPLETED -> "${meta.fullTitle}, terminée."
        RoundStatus.LOCKED -> "${meta.fullTitle}, verrouillée."
    }

    Surface(
        onClick = onClick,
        enabled = isActive,
        shape = PanelCardShape,
        color = containerColor,
        border = borderStroke,
        shadowElevation = if (isActive) 8.dp else if (isCompleted) 2.dp else 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = statusDescription },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        when (status) {
                            RoundStatus.ACTIVE -> meta.onAccentColor.copy(alpha = 0.2f)
                            RoundStatus.COMPLETED -> EmeraldSoft
                            RoundStatus.LOCKED -> Color.White.copy(alpha = 0.65f)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when (status) {
                        RoundStatus.ACTIVE -> meta.icon
                        RoundStatus.COMPLETED -> Icons.Rounded.CheckCircle
                        RoundStatus.LOCKED -> Icons.Rounded.Lock
                    },
                    contentDescription = null,
                    tint = when (status) {
                        RoundStatus.ACTIVE -> meta.onAccentColor
                        RoundStatus.COMPLETED -> EmeraldGuessed
                        RoundStatus.LOCKED -> LockedGray
                    },
                    modifier = Modifier.size(28.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = meta.fullTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = titleColor,
                )
                Text(
                    text = meta.ruleDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor,
                )
                if (isCompleted && completedScore != null) {
                    Surface(
                        shape = PillShape,
                        color = EmeraldSoft,
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Text(
                            text = "${abbreviateTeam(team1Name)} : ${completedScore.team1Points}  ·  ${abbreviateTeam(team2Name)} : ${completedScore.team2Points}",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (isActive) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(meta.onAccentColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Jouer",
                        tint = meta.accentColor,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}

private fun abbreviateTeam(name: String): String =
    if (name.length <= 10) name else name.take(9).trimEnd() + "…"
