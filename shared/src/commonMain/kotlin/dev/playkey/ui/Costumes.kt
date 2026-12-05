package dev.playkey.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.playkey.model.Skin

/*
 * Bip's costumes, drawn in layers around the body in Mascot.kt:
 * behind the body, on the body (clipped to it), around the eyes, and on top.
 * All sizes are fractions of the canvas, so they scale like Bip.
 */

private val PandaBlack = Color(0xFF2E2E38)
private val TigerOrange = Color(0xFFFF9A3C)

/** Parts of a costume that sit behind Bip: ears, spikes, a cape, a mane. */
internal fun DrawScope.drawSkinBehind(skin: Skin, chosen: Color, cx: Float, w: Float, h: Float) {
    when (skin) {
        Skin.CAT, Skin.TIGER -> listOf(-1f, 1f).forEach { side ->
            val ear = Path().apply {
                moveTo(cx + side * w * 0.07f, h * 0.40f)
                lineTo(cx + side * w * 0.27f, h * 0.17f)
                lineTo(cx + side * w * 0.34f, h * 0.44f)
                close()
            }
            drawPath(ear, if (skin == Skin.TIGER) TigerOrange else chosen)
            val inner = Path().apply {
                moveTo(cx + side * w * 0.14f, h * 0.38f)
                lineTo(cx + side * w * 0.26f, h * 0.24f)
                lineTo(cx + side * w * 0.29f, h * 0.40f)
                close()
            }
            drawPath(inner, PlayKeyColors.Pink.copy(alpha = 0.8f))
        }
        Skin.PANDA -> listOf(-1f, 1f).forEach { side ->
            drawCircle(PandaBlack, radius = w * 0.10f, center = Offset(cx + side * w * 0.25f, h * 0.33f))
        }
        Skin.DINO -> listOf(-0.24f, -0.12f, 0f, 0.12f, 0.24f).forEach { dx ->
            val baseY = h * 0.32f + h * 0.32f * dx * dx / 0.15f
            val spike = Path().apply {
                moveTo(cx + w * (dx - 0.06f), baseY + h * 0.04f)
                lineTo(cx + w * dx, baseY - h * 0.10f)
                lineTo(cx + w * (dx + 0.06f), baseY + h * 0.04f)
                close()
            }
            drawPath(spike, PlayKeyColors.Orange)
        }
        Skin.SUPERHERO -> {
            val cape = Path().apply {
                moveTo(cx - w * 0.22f, h * 0.44f)
                lineTo(cx + w * 0.22f, h * 0.44f)
                quadraticTo(cx + w * 0.50f, h * 0.75f, cx + w * 0.44f, h * 0.97f)
                lineTo(cx - w * 0.44f, h * 0.97f)
                quadraticTo(cx - w * 0.50f, h * 0.75f, cx - w * 0.22f, h * 0.44f)
                close()
            }
            drawPath(cape, PlayKeyColors.Red)
        }
        Skin.UNICORN -> listOf(PlayKeyColors.Pink, PlayKeyColors.Purple, PlayKeyColors.Sky, PlayKeyColors.Yellow).forEachIndexed { i, mane ->
            drawCircle(mane, radius = w * 0.075f, center = Offset(cx - w * (0.12f + 0.08f * i), h * (0.31f + 0.09f * i)))
        }
        else -> Unit
    }
}

/** Patterns painted on the body. The caller clips them to the body's shape. */
internal fun DrawScope.drawSkinOnBody(skin: Skin, chosen: Color, cx: Float, w: Float, h: Float) {
    when (skin) {
        Skin.TIGER -> {
            val stripe = Color(0xFF3A2A20)
            listOf(0.46f, 0.60f, 0.74f).forEach { y ->
                listOf(-1f, 1f).forEach { side ->
                    drawLine(
                        stripe,
                        Offset(cx + side * w * 0.42f, h * y),
                        Offset(cx + side * w * 0.27f, h * (y + 0.03f)),
                        strokeWidth = w * 0.035f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            listOf(-0.05f, 0f, 0.05f).forEach { dx ->
                drawLine(stripe, Offset(cx + w * dx, h * 0.31f), Offset(cx + w * dx, h * 0.37f), strokeWidth = w * 0.025f, cap = StrokeCap.Round)
            }
        }
        Skin.DINO -> listOf(0.68f, 0.76f, 0.84f).forEach { y ->
            drawLine(Color(0xFFB8F0A0), Offset(cx - w * 0.13f, h * y), Offset(cx + w * 0.13f, h * y), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
        }
        Skin.ROBOT -> {
            drawRoundRect(
                Color(0xFF55636E),
                topLeft = Offset(cx - w * 0.18f, h * 0.68f),
                size = Size(w * 0.36f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.04f),
            )
            listOf(PlayKeyColors.Red, PlayKeyColors.Yellow, PlayKeyColors.Green).forEachIndexed { i, light ->
                drawCircle(light, radius = w * 0.03f, center = Offset(cx + w * (-0.10f + 0.10f * i), h * 0.74f))
            }
            drawLine(Color(0xFF8FA0AC), Offset(cx - w * 0.12f, h * 0.82f), Offset(cx + w * 0.12f, h * 0.82f), strokeWidth = w * 0.015f)
            listOf(-1f, 1f).forEach { side -> drawCircle(Color(0xFF7D8B96), radius = w * 0.025f, center = Offset(cx + side * w * 0.33f, h * 0.48f)) }
        }
        Skin.NINJA -> {
            // An opening for the eyes, and a headband in the child's colour.
            drawRoundRect(
                Color(0xFFFFE0BD),
                topLeft = Offset(cx - w * 0.30f, h * 0.43f),
                size = Size(w * 0.60f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.07f),
            )
            drawRect(chosen, topLeft = Offset(cx - w * 0.5f, h * 0.36f), size = Size(w, h * 0.045f))
        }
        Skin.ASTRONAUT -> {
            drawRect(Color(0xFFD5DAE3), topLeft = Offset(0f, h * 0.70f), size = Size(w, h * 0.035f))
            drawRoundRect(chosen, topLeft = Offset(cx - w * 0.10f, h * 0.76f), size = Size(w * 0.20f, h * 0.10f), cornerRadius = CornerRadius(w * 0.03f))
        }
        Skin.SUPERHERO -> drawStar(Offset(cx, h * 0.79f), w * 0.08f, PlayKeyColors.Yellow)
        else -> Unit
    }
}

/** Costume parts around the eyes, drawn before them so the eyes stay on top. */
internal fun DrawScope.drawSkinFace(skin: Skin, cx: Float, w: Float, h: Float) {
    when (skin) {
        Skin.PANDA -> listOf(-1f, 1f).forEach { side ->
            drawOval(PandaBlack, topLeft = Offset(cx + side * w * 0.14f - w * 0.10f, h * 0.42f), size = Size(w * 0.20f, h * 0.16f))
        }
        Skin.SUPERHERO -> drawRoundRect(
            PlayKeyColors.Red, topLeft = Offset(cx - w * 0.27f, h * 0.43f), size = Size(w * 0.54f, h * 0.13f), cornerRadius = CornerRadius(w * 0.065f),
        )
        Skin.CAT -> listOf(-1f, 1f).forEach { side ->
            listOf(-0.02f, 0.02f).forEach { dy ->
                drawLine(
                    PlayKeyColors.Ink.copy(alpha = 0.6f),
                    Offset(cx + side * w * 0.20f, h * (0.62f + dy)), Offset(cx + side * w * 0.36f, h * (0.60f + dy * 2)),
                    strokeWidth = w * 0.012f, cap = StrokeCap.Round,
                )
            }
        }
        else -> Unit
    }
}

/** Costume parts on top of everything: a horn, a bandana with an eye patch. */
internal fun DrawScope.drawSkinOnTop(skin: Skin, cx: Float, w: Float, h: Float) {
    when (skin) {
        Skin.UNICORN -> {
            val horn = Path().apply {
                moveTo(cx - w * 0.06f, h * 0.35f)
                lineTo(cx + w * 0.06f, h * 0.35f)
                lineTo(cx + w * 0.02f, h * 0.10f)
                close()
            }
            drawPath(horn, PlayKeyColors.Yellow)
            listOf(0.30f, 0.24f, 0.18f).forEach { y ->
                drawLine(
                    PlayKeyColors.shade(PlayKeyColors.Yellow, 0.2f),
                    Offset(cx - w * 0.04f, h * y + h * 0.02f),
                    Offset(cx + w * 0.04f, h * y),
                    strokeWidth = w * 0.012f,
                )
            }
        }
        Skin.PIRATE -> {
            drawArc(PlayKeyColors.Red, 180f, 180f, useCenter = true, topLeft = Offset(cx - w * 0.25f, h * 0.29f), size = Size(w * 0.50f, h * 0.16f))
            listOf(-0.08f, 0.04f, 0.14f).forEach { dx -> drawCircle(Color.White, radius = w * 0.018f, center = Offset(cx + w * dx, h * 0.33f)) }
            drawLine(PlayKeyColors.Red, Offset(cx + w * 0.24f, h * 0.36f), Offset(cx + w * 0.36f, h * 0.45f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
            drawLine(PlayKeyColors.Ink, Offset(cx - w * 0.30f, h * 0.41f), Offset(cx + w * 0.32f, h * 0.55f), strokeWidth = w * 0.018f)
            drawCircle(PlayKeyColors.Ink, radius = w * 0.075f, center = Offset(cx + w * 0.14f, h * 0.50f))
        }
        else -> Unit
    }
}

/** A glass space helmet around Bip's head. */
internal fun DrawScope.drawHelmet(cx: Float, w: Float, h: Float) {
    val center = Offset(cx, h * 0.47f)
    val radius = w * 0.36f
    drawCircle(Color(0xFFBFE6FF).copy(alpha = 0.22f), radius = radius, center = center)
    drawCircle(Color(0xFFD5DAE3), radius = radius, center = center, style = Stroke(width = w * 0.035f))
    drawArc(
        Color.White.copy(alpha = 0.7f), 200f, 50f, useCenter = false,
        topLeft = center - Offset(radius * 0.8f, radius * 0.8f), size = Size(radius * 1.6f, radius * 1.6f),
        style = Stroke(width = w * 0.025f, cap = StrokeCap.Round),
    )
}
