package com.timesup.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import com.timesup.app.ui.theme.ConfettiPalette
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val xFraction: Float,
    val startYOffset: Float,
    val speed: Float,
    val widthDp: Float,
    val heightDp: Float,
    val swayAmplitudeDp: Float,
    val swayFrequency: Float,
    val phase: Float,
    val rotationSpeed: Float,
    val color: Color,
    val isCircle: Boolean,
)

@Composable
fun ConfettiOverlay(
    modifier: Modifier = Modifier,
    particleCount: Int = 56,
) {
    val particles = remember(particleCount) {
        val rng = Random(2026)
        List(particleCount) { index ->
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                startYOffset = rng.nextFloat(),
                speed = if (rng.nextFloat() < 0.65f) 1f else 2f,
                widthDp = 6f + rng.nextFloat() * 7f,
                heightDp = 9f + rng.nextFloat() * 8f,
                swayAmplitudeDp = 10f + rng.nextFloat() * 18f,
                swayFrequency = (1 + rng.nextInt(3)).toFloat(),
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                rotationSpeed = (if (rng.nextBoolean()) 1f else -1f) * (1 + rng.nextInt(2)) * 360f,
                color = ConfettiPalette[index % ConfettiPalette.size],
                isCircle = index % 4 == 0,
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confetti_progress",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val density = this.density

        for (p in particles) {
            val cycle = (p.startYOffset + progress * p.speed) % 1f
            val y = -40f * density + cycle * (h + 80f * density)
            val sway = sin((progress * p.swayFrequency * 2f * PI.toFloat()) + p.phase) *
                p.swayAmplitudeDp * density
            val x = p.xFraction * w + sway
            val rotation = p.rotationSpeed * progress + p.phase * 40f
            val alpha = when {
                cycle < 0.08f -> (cycle / 0.08f).coerceIn(0f, 1f)
                cycle > 0.88f -> ((1f - cycle) / 0.12f).coerceIn(0f, 1f)
                else -> 0.9f
            }
            val color = p.color.copy(alpha = alpha)

            if (p.isCircle) {
                drawCircle(
                    color = color,
                    radius = (p.widthDp * 0.5f) * density,
                    center = Offset(x, y),
                )
            } else {
                val rectW = p.widthDp * density
                val rectH = p.heightDp * density
                withTransform({
                    translate(left = x, top = y)
                    rotate(degrees = rotation)
                }) {
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(-rectW / 2f, -rectH / 2f),
                        size = Size(rectW, rectH),
                        cornerRadius = CornerRadius(2f * density, 2f * density),
                    )
                }
            }
        }
    }
}
