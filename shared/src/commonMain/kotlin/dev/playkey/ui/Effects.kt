package dev.playkey.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** Whether taps should vibrate (parent setting). */
val LocalVibration = staticCompositionLocalOf { true }

/** Vibrates lightly when the parent has vibration on. */
@Composable
fun rememberTapFeedback(): () -> Unit {
    val haptics = LocalHapticFeedback.current
    val enabled = LocalVibration.current
    return remember(haptics, enabled) { { if (enabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress) } }
}

/**
 * A chunky, toy-like surface: a coloured face sitting on a darker edge.
 * When pressed, the face sinks onto the edge, like a real button.
 */
@Composable
fun Chunky(
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    depth: Dp = 6.dp,
    corner: Dp = 22.dp,
    borderColor: Color? = null,
    role: Role = Role.Button,
    contentAlignment: Alignment = Alignment.Center,
    fillWidth: Boolean = true,
    /** Fill the height given by [modifier], for fixed-size round buttons. */
    fillHeight: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val sink by animateFloatAsState(if (pressed && enabled) 1f else 0f, spring(stiffness = 1_400f))
    val tap = rememberTapFeedback()
    val shape = RoundedCornerShape(corner)
    val edge = if (enabled) PlayKeyColors.shade(borderColor ?: color, 0.25f) else color.copy(alpha = 0.4f)
    Box(modifier.padding(bottom = depth)) {
        Box(
            Modifier
                .matchParentSize()
                .offset { IntOffset(0, depth.roundToPx()) }
                .clip(shape)
                .background(edge),
        )
        Box(
            Modifier
                .offset { IntOffset(0, (depth.toPx() * sink).roundToInt()) }
                .let { if (fillWidth) it.fillMaxWidth() else it }
                .let { if (fillHeight) it.fillMaxHeight() else it }
                .clip(shape)
                .background(if (enabled) color else color.copy(alpha = 0.5f))
                .let { if (borderColor != null) it.border(2.dp, borderColor, shape) else it }
                .let {
                    if (onClick != null) {
                        it.clickable(interactionSource = interaction, indication = null, enabled = enabled, role = role) {
                            tap()
                            onClick()
                        }
                    } else {
                        it
                    }
                },
            contentAlignment = contentAlignment,
            content = content,
        )
    }
}

/** Shakes sideways each time [trigger] changes to a new positive value: "not quite!". */
@Composable
fun Modifier.shakeOn(trigger: Int): Modifier {
    val offset = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            for (x in listOf(-14f, 12f, -9f, 6f, -3f, 0f)) offset.animateTo(x, tween(55))
        }
    }
    return this.graphicsLayer { translationX = offset.value * density }
}

/** Gently pops in when it first appears. */
@Composable
fun Modifier.popIn(key: Any?): Modifier {
    val scale = remember(key) { Animatable(0.85f) }
    LaunchedEffect(key) { scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f)) }
    return this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

private class Piece(val angle: Double, val speed: Float, val spin: Float, val color: Color, val size: Float, val drift: Float)

/** A burst of confetti each time [trigger] changes to a new positive value. Draws over its parent. */
@Composable
fun ConfettiBurst(trigger: Int, modifier: Modifier = Modifier, pieces: Int = 70) {
    if (trigger <= 0) return
    val progress = remember(trigger) { Animatable(0f) }
    val confetti = remember(trigger) {
        val random = Random(trigger * 7919)
        val colors = listOf(PlayKeyColors.Indigo, PlayKeyColors.Orange, PlayKeyColors.Pink, PlayKeyColors.Green, PlayKeyColors.Yellow, PlayKeyColors.Sky)
        List(pieces) {
            Piece(
                angle = -PI / 2 + (random.nextDouble() - 0.5) * PI * 0.9,
                speed = 0.55f + random.nextFloat() * 0.6f,
                spin = random.nextFloat() * 720f - 360f,
                color = colors[it % colors.size],
                size = 6f + random.nextFloat() * 8f,
                drift = random.nextFloat() - 0.5f,
            )
        }
    }
    LaunchedEffect(trigger) { progress.animateTo(1f, tween(1_400, easing = LinearEasing)) }
    Canvas(modifier.fillMaxSize()) {
        val t = progress.value
        if (t >= 1f) return@Canvas
        val origin = Offset(size.width / 2, size.height * 0.55f)
        val reach = size.minDimension * 0.9f
        confetti.forEach { piece ->
            val distance = reach * piece.speed * t
            val gravity = size.height * 0.9f * t * t
            val position = Offset(
                origin.x + (cos(piece.angle) * distance).toFloat() + piece.drift * 80f * t,
                origin.y + (sin(piece.angle) * distance).toFloat() + gravity,
            )
            rotate(piece.spin * t, position) {
                drawRoundRect(
                    color = piece.color.copy(alpha = (1f - t * t).coerceIn(0f, 1f)),
                    topLeft = position - Offset(piece.size * density / 2, piece.size * density / 4),
                    size = Size(piece.size * density, piece.size * density / 2),
                    cornerRadius = CornerRadius(2f, 2f),
                )
            }
        }
    }
}

/** A thick, rounded progress bar that fills smoothly. */
@Composable
fun AnimatedMeter(fraction: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 14.dp) {
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(600, easing = FastOutSlowInEasing))
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(color),
        ) {
            // Shine on top of the bar.
            Box(
                Modifier
                    .padding(horizontal = 6.dp, vertical = 3.dp)
                    .fillMaxWidth()
                    .height(height / 4)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.35f)),
            )
        }
    }
}

/** Soft, slowly floating shapes behind every screen. */
@Composable
fun PlayfulBackground(modifier: Modifier = Modifier) {
    val dark = palette.isDark
    val transition = rememberInfiniteTransition()
    val drift by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Reverse))
    Canvas(modifier.fillMaxSize()) {
        val alpha = if (dark) 0.10f else 0.09f
        val blobs = listOf(
            Triple(Offset(0.08f, 0.12f), 0.22f, PlayKeyColors.Indigo),
            Triple(Offset(0.92f, 0.22f), 0.16f, PlayKeyColors.Orange),
            Triple(Offset(0.85f, 0.78f), 0.26f, PlayKeyColors.Pink),
            Triple(Offset(0.12f, 0.88f), 0.18f, PlayKeyColors.Green),
            Triple(Offset(0.5f, 0.5f), 0.10f, PlayKeyColors.Yellow),
        )
        blobs.forEachIndexed { index, (center, radius, color) ->
            val wobble = sin((drift * 2 * PI + index).toFloat()) * 0.025f
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = size.minDimension * radius,
                center = Offset(size.width * (center.x + wobble), size.height * (center.y - wobble)),
            )
        }
    }
}
