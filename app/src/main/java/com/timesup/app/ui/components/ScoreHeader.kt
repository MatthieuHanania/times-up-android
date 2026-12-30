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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timesup.app.domain.model.TeamId
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.PanelCardShape
import com.timesup.app.ui.theme.Team1Coral
import com.timesup.app.ui.theme.Team1CoralBorder
import com.timesup.app.ui.theme.Team1CoralSoft
import com.timesup.app.ui.theme.Team2Teal
import com.timesup.app.ui.theme.Team2TealBorder
import com.timesup.app.ui.theme.Team2TealSoft

@Composable
fun ScoreHeader(
    team1Name: String,
    team1Score: Int,
    team2Name: String,
    team2Score: Int,
    modifier: Modifier = Modifier,
    leadingTeam: TeamId? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TeamScoreCard(
            name = team1Name,
            score = team1Score,
            accentColor = Team1Coral,
            containerColor = Team1CoralSoft,
            borderColor = if (leadingTeam == TeamId.TEAM_1) Team1Coral else Team1CoralBorder,
            isHighlighted = leadingTeam == TeamId.TEAM_1,
            modifier = Modifier.weight(1f),
        )
        TeamScoreCard(
            name = team2Name,
            score = team2Score,
            accentColor = Team2Teal,
            containerColor = Team2TealSoft,
            borderColor = if (leadingTeam == TeamId.TEAM_2) Team2Teal else Team2TealBorder,
            isHighlighted = leadingTeam == TeamId.TEAM_2,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TeamScoreCard(
    name: String,
    score: Int,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = PanelCardShape,
        color = containerColor,
        border = BorderStroke(if (isHighlighted) 2.5.dp else 1.5.dp, borderColor),
        shadowElevation = if (isHighlighted) 5.dp else 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = accentColor,
                maxLines = 1,
            )
            Text(
                text = if (score <= 1) "point" else "points",
                style = MaterialTheme.typography.labelSmall,
                color = DeepInk.copy(alpha = 0.65f),
            )
        }
    }
}
