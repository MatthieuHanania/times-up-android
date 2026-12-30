package com.timesup.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timesup.app.domain.model.WordCard
import com.timesup.app.ui.theme.AmberPass
import com.timesup.app.ui.theme.AmberSoft
import com.timesup.app.ui.theme.DeepInk
import com.timesup.app.ui.theme.EmeraldGuessed
import com.timesup.app.ui.theme.EmeraldSoft
import com.timesup.app.ui.theme.PillShape
import com.timesup.app.ui.theme.SoftOutline
import com.timesup.app.ui.theme.SurfaceWhite
import com.timesup.app.ui.theme.WordCardShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class SwipeDirection {
    GUESSED,
    PASSED,
}

data class SwipeActionRequest(
    val id: Long,
    val direction: SwipeDirection,
)

private class SwipeGestureLock {
    var isAnimatingOut: Boolean = false
}

private const val EXIT_ANIMATION_MS = 180
private const val SWIPE_THRESHOLD_FRACTION = 0.35f
private const val FLING_VELOCITY_THRESHOLD_DP = 950f
private const val MAX_ROTATION_DEGREES = 14f
private const val HINT_VISIBLE_MS = 1_600L

@Composable
fun SwipeableWordCard(
    card: WordCard,
    teamColor: Color,
    isInteractionEnabled: Boolean,
    isSingleCard: Boolean,
    singleCardBounceEventId: Long,
    swipeTrigger: SwipeActionRequest?,
    onGuessed: () -> Unit,
    onPassed: () -> Unit,
    modifier: Modifier = Modifier,
    onSwipeTriggerConsumed: (Long) -> Unit = {},
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val gestureLock = remember { SwipeGestureLock() }

    var cardWidthPx by remember { mutableFloatStateOf(0f) }
    var showLastCardHint by remember { mutableStateOf(false) }
    var hintTriggerId by remember { mutableLongStateOf(0L) }
    // Unkeyed remember captures the initial event ID on mount so stale events never replay.
    var lastHandledBounceId by remember { mutableLongStateOf(singleCardBounceEventId) }

    val currentCardId by rememberUpdatedState(card.id)
    val currentOnGuessed by rememberUpdatedState(onGuessed)
    val currentOnPassed by rememberUpdatedState(onPassed)
    val currentOnSwipeTriggerConsumed by rememberUpdatedState(onSwipeTriggerConsumed)
    val currentInteractionEnabled by rememberUpdatedState(isInteractionEnabled)
    val currentIsSingleCard by rememberUpdatedState(isSingleCard)
    val currentCardWidthPx by rememberUpdatedState(cardWidthPx)

    val flingThresholdPx = remember(density) { with(density) { FLING_VELOCITY_THRESHOLD_DP.dp.toPx() } }
    val stampDeadzonePx = remember(density) { with(density) { 18.dp.toPx() } }
    val stampFullAlphaPx = remember(density) { with(density) { 110.dp.toPx() } }
    val defaultExitPx = remember(density) { with(density) { 520.dp.toPx() } }
    val deckLiftPx = remember(density) { with(density) { 14.dp.toPx() } }
    val bounceAmplitudePx = remember(density) { with(density) { 26.dp.toPx() } }

    suspend fun runBounceMotionOnly() {
        hintTriggerId += 1L
        offsetX.animateTo(
            targetValue = -bounceAmplitudePx,
            animationSpec = tween(durationMillis = 75),
        )
        offsetX.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        )
    }

    suspend fun animateExitAndNotify(direction: SwipeDirection) {
        if (gestureLock.isAnimatingOut || !currentInteractionEnabled) return
        if (direction == SwipeDirection.PASSED && currentIsSingleCard) {
            gestureLock.isAnimatingOut = true
            try {
                // Advance ViewModel bounce counter while locked so the event effect does not double-bounce.
                currentOnPassed()
                runBounceMotionOnly()
            } finally {
                // Unlock immediately after spring settles (never during the hint display timer).
                gestureLock.isAnimatingOut = false
            }
            return
        }

        gestureLock.isAnimatingOut = true
        val width = currentCardWidthPx.takeIf { it > 0f } ?: defaultExitPx
        val targetX = if (direction == SwipeDirection.GUESSED) width * 1.4f else -width * 1.4f
        val expectedCardId = currentCardId
        try {
            offsetX.animateTo(
                targetValue = targetX,
                animationSpec = tween(durationMillis = EXIT_ANIMATION_MS, easing = FastOutLinearInEasing),
            )
            if (direction == SwipeDirection.GUESSED) {
                currentOnGuessed()
            } else {
                currentOnPassed()
            }
            // Wait one frame for parent state to swap cards before resetting position if unchanged.
            withFrameNanos { }
            if (currentCardId == expectedCardId) {
                offsetX.snapTo(0f)
            }
        } finally {
            gestureLock.isAnimatingOut = false
        }
    }

    LaunchedEffect(card.id) {
        offsetX.snapTo(0f)
        gestureLock.isAnimatingOut = false
    }

    LaunchedEffect(hintTriggerId) {
        if (hintTriggerId <= 0L) return@LaunchedEffect
        showLastCardHint = true
        delay(HINT_VISIBLE_MS)
        showLastCardHint = false
    }

    LaunchedEffect(singleCardBounceEventId) {
        if (singleCardBounceEventId > lastHandledBounceId) {
            lastHandledBounceId = singleCardBounceEventId
            if (currentIsSingleCard && !gestureLock.isAnimatingOut) {
                scope.launch {
                    gestureLock.isAnimatingOut = true
                    try {
                        runBounceMotionOnly()
                    } finally {
                        gestureLock.isAnimatingOut = false
                    }
                }
            }
        }
    }

    LaunchedEffect(swipeTrigger?.id) {
        val request = swipeTrigger ?: return@LaunchedEffect
        if (request.id > 0L) {
            currentOnSwipeTriggerConsumed(request.id)
            if (!gestureLock.isAnimatingOut) {
                scope.launch {
                    animateExitAndNotify(request.direction)
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Back card 2 (decorative deck depth)
            if (!isSingleCard) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(290.dp)
                        .graphicsLayer {
                            rotationZ = -4.5f
                            translationY = 18.dp.toPx()
                        },
                    shape = WordCardShape,
                    color = Color(0xFFF6EDE3),
                    border = BorderStroke(1.5.dp, SoftOutline),
                ) {}

                // Back card 1 (lifts slightly toward active scale during drag)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .height(302.dp)
                        .graphicsLayer {
                            val progress = (abs(offsetX.value) / stampFullAlphaPx.coerceAtLeast(1f))
                                .coerceIn(0f, 1f)
                            val cardScale = 0.96f + (0.04f * progress)
                            scaleX = cardScale
                            scaleY = cardScale
                            rotationZ = 2.8f * (1f - progress * 0.5f)
                            translationY = deckLiftPx * (1f - progress)
                        },
                    shape = WordCardShape,
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, SoftOutline),
                    shadowElevation = 3.dp,
                ) {}
            }

            // Active draggable card — offsetX.value is read STRICTLY inside graphicsLayer blocks.
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(312.dp)
                    .onSizeChanged { size ->
                        cardWidthPx = size.width.toFloat()
                    }
                    .graphicsLayer {
                        val dragX = offsetX.value
                        val widthPx = size.width.coerceAtLeast(1f)
                        translationX = dragX
                        rotationZ = (dragX / widthPx) * MAX_ROTATION_DEGREES
                    }
                    .pointerInput(card.id) {
                        val velocityTracker = VelocityTracker()
                        detectDragGestures(
                            onDragStart = {
                                if (!currentInteractionEnabled || gestureLock.isAnimatingOut) return@detectDragGestures
                                velocityTracker.resetTracking()
                            },
                            onDragCancel = {
                                if (gestureLock.isAnimatingOut) return@detectDragGestures
                                scope.launch {
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium,
                                        ),
                                    )
                                }
                            },
                            onDragEnd = {
                                if (!currentInteractionEnabled || gestureLock.isAnimatingOut) return@detectDragGestures
                                val velocityX = velocityTracker.calculateVelocity().x
                                val dragX = offsetX.value
                                val thresholdPx = (currentCardWidthPx.takeIf { it > 0f } ?: defaultExitPx) *
                                    SWIPE_THRESHOLD_FRACTION
                                val shouldGuess = dragX > thresholdPx || (velocityX > flingThresholdPx && dragX > 0f)
                                val shouldPass = dragX < -thresholdPx || (velocityX < -flingThresholdPx && dragX < 0f)

                                scope.launch {
                                    when {
                                        shouldGuess -> animateExitAndNotify(SwipeDirection.GUESSED)
                                        shouldPass -> animateExitAndNotify(SwipeDirection.PASSED)
                                        else -> offsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium,
                                            ),
                                        )
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                if (!currentInteractionEnabled || gestureLock.isAnimatingOut) return@detectDragGestures
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                scope.launch {
                                    val resistance = if (currentIsSingleCard && dragAmount.x < 0f) 0.45f else 1f
                                    offsetX.snapTo(offsetX.value + dragAmount.x * resistance)
                                }
                            },
                        )
                    },
                shape = WordCardShape,
                color = SurfaceWhite,
                border = BorderStroke(3.dp, teamColor.copy(alpha = 0.85f)),
                shadowElevation = 10.dp,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Subtle dynamic green tint overlay when swiping right
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val progress = ((offsetX.value - stampDeadzonePx) / stampFullAlphaPx)
                                    .coerceIn(0f, 1f)
                                alpha = progress * 0.24f
                            }
                            .background(EmeraldGuessed),
                    )

                    // Subtle dynamic amber tint overlay when swiping left
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val progress = ((-offsetX.value - stampDeadzonePx) / stampFullAlphaPx)
                                    .coerceIn(0f, 1f)
                                alpha = progress * 0.24f
                            }
                            .background(AmberPass),
                    )

                    // Top accent bar inside card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .align(Alignment.TopCenter)
                            .background(teamColor),
                    )

                    // Stamp: TROUVÉ ! (top-left)
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 18.dp, top = 24.dp)
                            .graphicsLayer {
                                val progress = ((offsetX.value - stampDeadzonePx) / stampFullAlphaPx)
                                    .coerceIn(0f, 1f)
                                alpha = progress
                                rotationZ = -10f
                                scaleX = 0.85f + 0.15f * progress
                                scaleY = 0.85f + 0.15f * progress
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldSoft,
                        border = BorderStroke(2.5.dp, EmeraldGuessed),
                    ) {
                        Text(
                            text = "TROUVÉ !",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = EmeraldGuessed,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    // Stamp: PASSER (top-right)
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 18.dp, top = 24.dp)
                            .graphicsLayer {
                                val progress = ((-offsetX.value - stampDeadzonePx) / stampFullAlphaPx)
                                    .coerceIn(0f, 1f)
                                alpha = progress
                                rotationZ = 10f
                                scaleX = 0.85f + 0.15f * progress
                                scaleY = 0.85f + 0.15f * progress
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = AmberSoft,
                        border = BorderStroke(2.5.dp, AmberPass),
                    ) {
                        Text(
                            text = "PASSER",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = AmberPass,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    // Main card word with auto-scaling font size for long French phrases
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 26.dp, vertical = 56.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AutoSizedWordText(text = card.text)
                    }

                    // Decorative subtle bottom mark
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = teamColor.copy(alpha = 0.25f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp)
                            .size(22.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showLastCardHint,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(250)),
        ) {
            Surface(
                shape = PillShape,
                color = AmberSoft,
                border = BorderStroke(1.5.dp, AmberPass),
            ) {
                Text(
                    text = "Dernière carte de la manche !",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepInk,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun AutoSizedWordText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val initialFontSize = remember(text) {
        when {
            text.length <= 12 -> 36f
            text.length <= 18 -> 31f
            text.length <= 24 -> 27f
            else -> 24f
        }
    }
    var fontSizeSp by remember(text) { mutableFloatStateOf(initialFontSize) }

    Text(
        text = text,
        style = MaterialTheme.typography.displaySmall.copy(
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * 1.18f).sp,
            fontWeight = FontWeight.Black,
        ),
        color = DeepInk,
        textAlign = TextAlign.Center,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && fontSizeSp > 22f) {
                fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(22f)
            }
        },
        modifier = modifier.fillMaxWidth(),
    )
}
