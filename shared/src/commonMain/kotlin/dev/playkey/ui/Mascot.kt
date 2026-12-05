package dev.playkey.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.model.Accessory
import dev.playkey.model.Avatar
import dev.playkey.model.Buddy
import dev.playkey.model.Hat
import dev.playkey.model.Skin
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** How Bip feels. */
enum class Mood { IDLE, HAPPY, CHEER, PARTY, SLEEP }

/**
 * Bip, the child's companion: a round little creature with an antenna, drawn entirely in code
 * so it scales to any screen and looks the same on every platform.
 * It bounces gently, blinks, and reacts to the child's answers.
 */
@Composable
fun Mascot(
    avatar: Avatar,
    mood: Mood,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    description: String? = null,
    animate: Boolean = true,
) {
    @Suppress("NAME_SHADOWING")
    val animate = animate && !LocalReduceMotion.current
    val color = PlayKeyColors.Avatar.getOrElse(avatar.color) { PlayKeyColors.Indigo }
    val transition = rememberInfiniteTransition()
    val bounce by transition.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(if (mood == Mood.PARTY) 520 else 1_600, easing = LinearEasing), RepeatMode.Restart),
    )
    val blink by transition.animateFloat(
        1f, 1f,
        infiniteRepeatable(
            keyframes {
                durationMillis = 3_600
                1f at 3_300
                0.1f at 3_400
                1f at 3_500
            },
        ),
    )
    val jump = if (!animate) 0f else when (mood) {
        Mood.PARTY -> -abs(sin(bounce * PI.toFloat())) * 0.16f
        Mood.HAPPY -> -abs(sin(bounce * PI.toFloat())) * 0.07f
        else -> sin(bounce * 2 * PI.toFloat()) * 0.025f
    }
    Canvas(
        modifier
            .size(size)
            .semantics { if (description != null) contentDescription = description }
            .graphicsLayer { translationY = jump * this.size.height },
    ) {
        drawMascot(color, avatar.hat, mood, if (animate) blink else 1f, bounce, avatar.skin, avatar.accessory, avatar.buddy)
    }
}

private fun DrawScope.drawMascot(
    chosen: Color,
    hat: Hat,
    mood: Mood,
    blink: Float,
    phase: Float,
    skin: Skin = Skin.CLASSIC,
    accessory: Accessory = Accessory.NONE,
    buddy: Buddy = Buddy.BIP,
) {
    val w = size.width
    val h = size.height
    val cx = w / 2
    val bodyTop = h * 0.30f
    val bodyBottom = h * 0.96f
    val bodyWidth = w * 0.78f
    // Some costumes change the body colour: a panda is white, a robot is metal, a tiger is orange.
    val color = when (skin) {
        Skin.PANDA -> Color(0xFFF7F7FA)
        Skin.ROBOT -> Color(0xFFB7C3CC)
        Skin.TIGER -> Color(0xFFFF9A3C)
        Skin.DINO -> Color(0xFF5CC46A)
        Skin.NINJA -> Color(0xFF2F3446)
        Skin.ASTRONAUT -> Color(0xFFF1F3F8)
        else -> chosen
    }
    val dark = if (skin == Skin.PANDA) Color(0xFF2E2E38) else PlayKeyColors.shade(color, 0.3f)
    val ink = PlayKeyColors.Ink

    // Shadow on the floor.
    drawOval(Color.Black.copy(alpha = 0.12f), topLeft = Offset(cx - w * 0.3f, h * 0.92f), size = Size(w * 0.6f, h * 0.07f))

    // On top of the head: Bip's antenna, Bop's ears or Bup's sprout, hidden by big hats and some costumes.
    val wiggle = sin(phase * 2 * PI.toFloat()) * w * 0.03f
    val headFree = (hat == Hat.NONE || hat == Hat.BOW) && skin !in setOf(Skin.UNICORN, Skin.PIRATE, Skin.CAT, Skin.PANDA, Skin.TIGER)
    if (headFree) {
        when (buddy) {
            Buddy.BIP -> {
                val tip = Offset(cx + w * 0.06f + wiggle, h * 0.10f)
                drawLine(dark, Offset(cx, bodyTop + h * 0.02f), tip, strokeWidth = w * 0.035f, cap = StrokeCap.Round)
                drawCircle(PlayKeyColors.Yellow, radius = w * 0.065f, center = tip)
                drawCircle(Color.White.copy(alpha = 0.7f), radius = w * 0.022f, center = tip - Offset(w * 0.02f, w * 0.02f))
            }
            Buddy.BOP -> listOf(-1f, 1f).forEach { side ->
                val ear = Offset(cx + side * bodyWidth * 0.36f, bodyTop + h * 0.02f)
                drawCircle(color, radius = w * 0.10f, center = ear)
                drawCircle(PlayKeyColors.tint(color, 0.55f), radius = w * 0.055f, center = ear)
            }
            Buddy.BUP -> drawSprout(Offset(cx, bodyTop + h * 0.01f), wiggle, w, h)
        }
    }

    drawSkinBehind(skin, chosen, cx, w, h)

    // Arms: down when calm, up for a party.
    val armUp = mood == Mood.PARTY
    listOf(-1f, 1f).forEach { side ->
        val shoulder = Offset(cx + side * bodyWidth * 0.46f, h * 0.62f)
        val hand = if (armUp) Offset(cx + side * w * 0.48f, h * 0.36f + wiggle) else Offset(cx + side * w * 0.47f, h * 0.76f)
        drawLine(dark, shoulder, hand, strokeWidth = w * 0.09f, cap = StrokeCap.Round)
    }

    // Body, with a lighter belly. Each buddy has its own shape; costumes are clipped to it.
    val body = buddyBody(buddy, cx, bodyTop, bodyBottom, bodyWidth, h)
    drawPath(body, color)
    if (skin != Skin.ROBOT && skin != Skin.NINJA) {
        drawOval(
            if (skin == Skin.PANDA) Color(0xFFE6E6EE) else PlayKeyColors.tint(color, 0.55f),
            topLeft = Offset(cx - bodyWidth * 0.28f, h * 0.62f),
            size = Size(bodyWidth * 0.56f, h * 0.30f),
        )
    }
    clipPath(body) { drawSkinOnBody(skin, chosen, cx, w, h) }
    // Shine.
    drawOval(Color.White.copy(alpha = 0.25f), topLeft = Offset(cx - bodyWidth * 0.34f, bodyTop + h * 0.06f), size = Size(w * 0.16f, h * 0.10f))

    drawSkinFace(skin, cx, w, h)

    // Eyes.
    val eyeY = h * 0.50f
    val lookUp = if (mood == Mood.IDLE) -h * 0.01f else 0f
    listOf(-1f, 1f).forEach { side ->
        val eye = Offset(cx + side * w * 0.14f, eyeY)
        if (mood == Mood.SLEEP) {
            // Sleeping: closed eyes, little arches pointing down.
            drawArc(
                if (skin == Skin.PANDA) Color.White else ink, 20f, 140f, useCenter = false,
                topLeft = eye - Offset(w * 0.07f, h * 0.05f), size = Size(w * 0.14f, h * 0.08f),
                style = Stroke(width = w * 0.032f, cap = StrokeCap.Round),
            )
        } else if (mood == Mood.PARTY || mood == Mood.HAPPY) {
            // Happy closed eyes: little arches.
            drawArc(
                if (skin == Skin.PANDA) Color.White else ink, 200f, 140f, useCenter = false,
                topLeft = eye - Offset(w * 0.07f, h * 0.03f), size = Size(w * 0.14f, h * 0.10f),
                style = Stroke(width = w * 0.035f, cap = StrokeCap.Round),
            )
        } else {
            val eyeHeight = h * 0.15f * blink
            drawOval(Color.White, topLeft = eye - Offset(w * 0.07f, eyeHeight / 2), size = Size(w * 0.14f, eyeHeight))
            if (blink > 0.3f) {
                drawCircle(PlayKeyColors.Ink, radius = w * 0.045f, center = eye + Offset(side * w * 0.01f, lookUp + h * 0.015f))
                drawCircle(Color.White, radius = w * 0.016f, center = eye + Offset(side * w * 0.01f - w * 0.015f, lookUp))
            }
        }
    }

    // Cheeks.
    listOf(-1f, 1f).forEach { side ->
        drawCircle(PlayKeyColors.Pink.copy(alpha = 0.45f), radius = w * 0.045f, center = Offset(cx + side * w * 0.25f, h * 0.60f))
    }

    // Mouth.
    val mouth = Offset(cx, h * 0.62f)
    when (mood) {
        Mood.PARTY, Mood.HAPPY -> {
            val open = Path().apply {
                moveTo(mouth.x - w * 0.09f, mouth.y - h * 0.01f)
                quadraticTo(mouth.x, mouth.y + h * (if (mood == Mood.PARTY) 0.14f else 0.10f), mouth.x + w * 0.09f, mouth.y - h * 0.01f)
                close()
            }
            drawPath(open, PlayKeyColors.Ink)
            drawCircle(PlayKeyColors.Pink, radius = w * 0.035f, center = Offset(mouth.x, mouth.y + h * 0.05f))
        }
        Mood.CHEER -> drawArc(
            PlayKeyColors.Ink, 20f, 140f, useCenter = false,
            topLeft = mouth - Offset(w * 0.06f, h * 0.04f), size = Size(w * 0.12f, h * 0.07f),
            style = Stroke(width = w * 0.03f, cap = StrokeCap.Round),
        )
        Mood.SLEEP -> drawCircle(PlayKeyColors.Ink, radius = w * 0.03f, center = Offset(mouth.x, mouth.y + h * 0.01f))
        Mood.IDLE -> drawArc(
            PlayKeyColors.Ink, 20f, 140f, useCenter = false,
            topLeft = mouth - Offset(w * 0.08f, h * 0.05f), size = Size(w * 0.16f, h * 0.09f),
            style = Stroke(width = w * 0.032f, cap = StrokeCap.Round),
        )
    }

    drawSkinOnTop(skin, cx, w, h)
    drawAccessory(accessory, cx, bodyTop, w, h)
    drawHat(hat, cx, bodyTop, w, h)
    if (skin == Skin.ASTRONAUT) drawHelmet(cx, w, h)

    if (mood == Mood.SLEEP) {
        // Three "z" drawn with lines, floating up and growing.
        listOf(0f, 0.33f, 0.66f).forEachIndexed { i, delay ->
            val t = (phase + delay) % 1f
            val s = w * (0.05f + 0.03f * i)
            val origin = Offset(cx + w * (0.30f + 0.08f * i), h * (0.30f - 0.10f * i) - t * h * 0.06f)
            val ink = PlayKeyColors.Indigo.copy(alpha = 1f - t * 0.6f)
            val stroke = w * 0.02f
            drawLine(ink, origin, origin + Offset(s, 0f), stroke, StrokeCap.Round)
            drawLine(ink, origin + Offset(s, 0f), origin + Offset(0f, s), stroke, StrokeCap.Round)
            drawLine(ink, origin + Offset(0f, s), origin + Offset(s, s), stroke, StrokeCap.Round)
        }
    }
}

/**
 * The outline of each buddy: Bip is an egg, wider at the bottom; Bop a soft square;
 * Bup a little ghost with a round top and a wavy hem.
 */
private fun buddyBody(buddy: Buddy, cx: Float, top: Float, bottom: Float, width: Float, h: Float): Path = Path().apply {
    when (buddy) {
        Buddy.BIP -> {
            moveTo(cx, top)
            cubicTo(cx + width * 0.62f, top, cx + width * 0.55f, bottom, cx, bottom)
            cubicTo(cx - width * 0.55f, bottom, cx - width * 0.62f, top, cx, top)
        }
        Buddy.BOP -> addRoundRect(
            RoundRect(Rect(cx - width * 0.5f, top + h * 0.02f, cx + width * 0.5f, bottom), CornerRadius(width * 0.24f)),
        )
        Buddy.BUP -> {
            val radius = width * 0.5f
            val hem = bottom - h * 0.06f
            moveTo(cx - radius, hem)
            lineTo(cx - radius, top + radius)
            arcTo(Rect(cx - radius, top, cx + radius, top + 2 * radius), 180f, 180f, false)
            lineTo(cx + radius, hem)
            // Three soft waves along the bottom, from right to left.
            val wave = 2 * radius / 3
            repeat(3) { i ->
                val start = cx + radius - i * wave
                quadraticTo(start - wave / 2, hem + h * 0.10f, start - wave, hem)
            }
        }
    }
    close()
}

/** Bup's sprout: a short stem with two leaves that sway. */
private fun DrawScope.drawSprout(base: Offset, wiggle: Float, w: Float, h: Float) {
    val leaf = Color(0xFF5CC46A)
    val tip = Offset(base.x + wiggle, base.y - h * 0.10f)
    drawLine(PlayKeyColors.shade(leaf, 0.3f), base, tip, strokeWidth = w * 0.03f, cap = StrokeCap.Round)
    listOf(-1f, 1f).forEach { side ->
        val leafPath = Path().apply {
            moveTo(tip.x, tip.y)
            quadraticTo(tip.x + side * w * 0.10f, tip.y - h * 0.07f, tip.x + side * w * 0.16f, tip.y + h * 0.01f)
            quadraticTo(tip.x + side * w * 0.07f, tip.y + h * 0.03f, tip.x, tip.y)
            close()
        }
        drawPath(leafPath, leaf)
    }
}

/** Glasses, a bow tie, a scarf or headphones, drawn over the costume and under the hat. */
private fun DrawScope.drawAccessory(accessory: Accessory, cx: Float, top: Float, w: Float, h: Float) {
    val eyeY = h * 0.50f
    when (accessory) {
        Accessory.NONE -> Unit
        Accessory.GLASSES, Accessory.SUNGLASSES -> {
            val frame = if (accessory == Accessory.SUNGLASSES) PlayKeyColors.Ink else Color(0xFF8A4B2A)
            listOf(-1f, 1f).forEach { side ->
                val center = Offset(cx + side * w * 0.14f, eyeY)
                if (accessory == Accessory.SUNGLASSES) {
                    drawOval(PlayKeyColors.Ink.copy(alpha = 0.92f), topLeft = center - Offset(w * 0.095f, h * 0.07f), size = Size(w * 0.19f, h * 0.13f))
                    drawOval(Color.White.copy(alpha = 0.35f), topLeft = center - Offset(w * 0.06f, h * 0.05f), size = Size(w * 0.05f, h * 0.03f))
                } else {
                    drawCircle(Color.White.copy(alpha = 0.18f), radius = w * 0.095f, center = center)
                    drawCircle(frame, radius = w * 0.095f, center = center, style = Stroke(w * 0.022f))
                }
                drawLine(frame, center + Offset(side * w * 0.095f, -h * 0.01f), center + Offset(side * w * 0.17f, -h * 0.03f), w * 0.02f, StrokeCap.Round)
            }
            drawLine(frame, Offset(cx - w * 0.045f, eyeY - h * 0.01f), Offset(cx + w * 0.045f, eyeY - h * 0.01f), w * 0.022f, StrokeCap.Round)
        }
        Accessory.BOWTIE -> {
            val knot = Offset(cx, h * 0.735f)
            listOf(-1f, 1f).forEach { side ->
                val wing = Path().apply {
                    moveTo(knot.x, knot.y)
                    lineTo(knot.x + side * w * 0.13f, knot.y - h * 0.06f)
                    lineTo(knot.x + side * w * 0.13f, knot.y + h * 0.06f)
                    close()
                }
                drawPath(wing, PlayKeyColors.Pink)
            }
            drawCircle(PlayKeyColors.shade(PlayKeyColors.Pink, 0.25f), radius = w * 0.035f, center = knot)
        }
        Accessory.SCARF -> {
            val y = h * 0.69f
            drawRoundRect(
                PlayKeyColors.Orange, topLeft = Offset(cx - w * 0.33f, y - h * 0.035f), size = Size(w * 0.66f, h * 0.075f),
                cornerRadius = CornerRadius(h * 0.04f),
            )
            listOf(-0.2f, 0f, 0.2f).forEach { dx ->
                drawLine(Color.White.copy(alpha = 0.6f), Offset(cx + w * dx, y - h * 0.03f), Offset(cx + w * dx, y + h * 0.03f), w * 0.02f)
            }
            drawRoundRect(
                PlayKeyColors.Orange, topLeft = Offset(cx + w * 0.12f, y), size = Size(w * 0.09f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.03f),
            )
        }
        Accessory.HEADPHONES -> {
            val band = PlayKeyColors.Ink
            drawArc(
                band, 180f, 180f, useCenter = false,
                topLeft = Offset(cx - w * 0.37f, top - h * 0.04f), size = Size(w * 0.74f, h * 0.48f),
                style = Stroke(w * 0.04f, cap = StrokeCap.Round),
            )
            listOf(-1f, 1f).forEach { side ->
                drawRoundRect(
                    PlayKeyColors.Sky, topLeft = Offset(cx + side * w * 0.37f - w * 0.06f, h * 0.40f), size = Size(w * 0.12f, h * 0.17f),
                    cornerRadius = CornerRadius(w * 0.05f),
                )
            }
        }
    }
}

private fun DrawScope.drawHat(hat: Hat, cx: Float, top: Float, w: Float, h: Float) {
    when (hat) {
        Hat.NONE -> Unit
        Hat.CAP -> {
            drawArc(PlayKeyColors.Red, 180f, 180f, useCenter = true, topLeft = Offset(cx - w * 0.24f, top - h * 0.06f), size = Size(w * 0.48f, h * 0.24f))
            drawRoundRect(
                PlayKeyColors.shade(PlayKeyColors.Red),
                topLeft = Offset(cx, top + h * 0.035f),
                size = Size(w * 0.34f, h * 0.045f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.03f),
            )
            drawCircle(Color.White, radius = w * 0.025f, center = Offset(cx, top - h * 0.055f))
        }
        Hat.BOW -> listOf(-1f, 1f).forEach { side ->
            val bow = Path().apply {
                moveTo(cx + side * w * 0.20f, top + h * 0.06f)
                lineTo(cx + side * w * 0.36f, top - h * 0.02f)
                lineTo(cx + side * w * 0.36f, top + h * 0.14f)
                close()
            }
            drawPath(bow, PlayKeyColors.Pink)
            drawCircle(PlayKeyColors.shade(PlayKeyColors.Pink), radius = w * 0.04f, center = Offset(cx + side * w * 0.20f, top + h * 0.06f))
        }
        Hat.PARTY -> {
            val cone = Path().apply {
                moveTo(cx - w * 0.15f, top + h * 0.05f)
                lineTo(cx + w * 0.15f, top + h * 0.05f)
                lineTo(cx + w * 0.02f, top - h * 0.24f)
                close()
            }
            drawPath(cone, PlayKeyColors.Sky)
            listOf(0.33f, 0.66f).forEach { f ->
                val y = top + h * 0.05f - h * 0.29f * f
                val half = w * 0.15f * (1 - f)
                drawLine(PlayKeyColors.Yellow, Offset(cx - half + w * 0.02f * f, y), Offset(cx + half + w * 0.02f * f, y), strokeWidth = w * 0.03f)
            }
            drawCircle(PlayKeyColors.Pink, radius = w * 0.045f, center = Offset(cx + w * 0.02f, top - h * 0.25f))
        }
        Hat.CROWN -> {
            val crown = Path().apply {
                moveTo(cx - w * 0.2f, top + h * 0.05f)
                lineTo(cx - w * 0.22f, top - h * 0.12f)
                lineTo(cx - w * 0.1f, top - h * 0.03f)
                lineTo(cx, top - h * 0.16f)
                lineTo(cx + w * 0.1f, top - h * 0.03f)
                lineTo(cx + w * 0.22f, top - h * 0.12f)
                lineTo(cx + w * 0.2f, top + h * 0.05f)
                close()
            }
            drawPath(crown, PlayKeyColors.Yellow)
            drawPath(crown, PlayKeyColors.shade(PlayKeyColors.Yellow, 0.2f), style = Stroke(width = w * 0.015f))
            listOf(-0.1f, 0f, 0.1f).forEachIndexed { i, dx ->
                drawCircle(if (i == 1) PlayKeyColors.Red else PlayKeyColors.Sky, radius = w * 0.022f, center = Offset(cx + w * dx, top))
            }
        }
        Hat.WIZARD -> {
            val cone = Path().apply {
                moveTo(cx - w * 0.24f, top + h * 0.07f)
                lineTo(cx + w * 0.24f, top + h * 0.07f)
                lineTo(cx + w * 0.12f, top - h * 0.30f)
                close()
            }
            drawPath(cone, PlayKeyColors.Purple)
            drawOval(PlayKeyColors.shade(PlayKeyColors.Purple), topLeft = Offset(cx - w * 0.3f, top + h * 0.03f), size = Size(w * 0.6f, h * 0.07f))
            drawStar(Offset(cx + w * 0.02f, top - h * 0.08f), w * 0.05f, PlayKeyColors.Yellow)
        }
    }
}

/** A five-pointed star, used for stars and stickers. */
fun DrawScope.drawStar(center: Offset, radius: Float, color: Color, rotation: Float = 0f) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val angle = -PI / 2 + i * PI / 5 + rotation
        val point = Offset(center.x + (r * cos(angle)).toFloat(), center.y + (r * sin(angle)).toFloat())
        if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
    drawPath(path, color)
}

/** A speech bubble pointing left, towards Bip. */
@Composable
fun SpeechBubble(text: String, modifier: Modifier = Modifier, maxWidth: Dp = 260.dp) {
    val surface = palette.surface
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(12.dp, 18.dp)) {
            val tail = Path().apply {
                moveTo(size.width, 0f)
                lineTo(0f, size.height / 2)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(tail, surface)
        }
        Box(
            Modifier
                .widthIn(max = maxWidth)
                .shadow(2.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(surface)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.ink, lineHeight = 21.sp)
        }
    }
}

/** Bip with a speech bubble next to it. */
@Composable
fun MascotSays(
    avatar: Avatar,
    mood: Mood,
    text: String,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    description: String? = null,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Mascot(avatar, mood, size = size, description = description)
        Column { SpeechBubble(text, Modifier.popIn(text)) }
    }
}

/** The app icon: Bip, happy, on a warm rounded square. Used as the desktop window icon. */
class BipIconPainter(private val avatar: Avatar = Avatar()) : androidx.compose.ui.graphics.painter.Painter() {
    override val intrinsicSize: Size = Size(256f, 256f)

    override fun DrawScope.onDraw() {
        drawRoundRect(Color(0xFFFFE9A8), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.minDimension * 0.22f))
        val inset = size.minDimension * 0.08f
        drawContext.transform.translate(inset, inset)
        drawContext.size = Size(size.width - 2 * inset, size.height - 2 * inset)
        drawMascot(PlayKeyColors.Avatar.getOrElse(avatar.color) { PlayKeyColors.Indigo }, avatar.hat, Mood.HAPPY, 1f, 0f, avatar.skin, avatar.accessory)
    }
}
