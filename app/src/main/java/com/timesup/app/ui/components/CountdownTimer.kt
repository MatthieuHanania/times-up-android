package com.timesup.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.UrgentRose
import com.timesup.app.ui.theme.UrgentRoseSoft

private const val URGENT_THRESHOLD_SECONDS = 5

@Composable
fun CountdownTimer(
    remainingSeconds: Int,
    totalSeconds: Int,
    isPaused: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val isUrgent = remainingSeconds in 1..URGENT_THRESHOLD_SECONDS
    val safeRemaining = remainingSeconds.coerceAtLeast(0)

    val containerColor by animateColorAsState(
        targetValue = when {
            isUrgent -> UrgentRoseSoft
            else -> SurfaceWhite
        },
        animationSpec = tween(220),
        label = "timer_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isUrgent -> UrgentRose
            else -> DeepInk
        },
        animationSpec = tween(220),
        label = "timer_fg",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isUrgent -> UrgentRose
            totalSeconds > 0 && safeRemaining <= totalSeconds / 3 -> accentColor
            else -> SoftOutline
        },
        animationSpec = tween(220),
        label = "timer_border",
    )

    val staticScale = remember { mutableFloatStateOf(1f) }
    val pulseScale: State<Float> = if (isUrgent && !isPaused) {
        val pulseTransition = rememberInfiniteTransition(label = "timer_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.09f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "timer_pulse_scale",
        )
    } else {
        staticScale
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                val scale = pulseScale.value
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                val unit = if (safeRemaining <= 1) "seconde" else "secondes"
                contentDescription = "Temps restant : $safeRemaining $unit"
            },
        shape = PillShape,
        color = containerColor,
        border = BorderStroke(2.dp, borderColor),
        shadowElevation = if (isUrgent) 6.dp else 3.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = if (isUrgent) UrgentRose else accentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "${safeRemaining} s",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}
