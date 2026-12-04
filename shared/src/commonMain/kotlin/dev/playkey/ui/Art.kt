package dev.playkey.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.playkey.engine.Sticker
import dev.playkey.model.Subject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** A white drawing that says what each subject is about, drawn in code. */
@Composable
fun SubjectArt(subject: Subject, modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.09f
        when (subject) {
            Subject.MATH -> {
                // A plus, a times and an equals sign.
                drawLine(color, Offset(w * 0.12f, h * 0.30f), Offset(w * 0.44f, h * 0.30f), stroke, StrokeCap.Round)
                drawLine(color, Offset(w * 0.28f, h * 0.14f), Offset(w * 0.28f, h * 0.46f), stroke, StrokeCap.Round)
                drawLine(color, Offset(w * 0.58f, h * 0.16f), Offset(w * 0.86f, h * 0.44f), stroke, StrokeCap.Round)
                drawLine(color, Offset(w * 0.86f, h * 0.16f), Offset(w * 0.58f, h * 0.44f), stroke, StrokeCap.Round)
                drawLine(color, Offset(w * 0.30f, h * 0.66f), Offset(w * 0.70f, h * 0.66f), stroke, StrokeCap.Round)
                drawLine(color, Offset(w * 0.30f, h * 0.84f), Offset(w * 0.70f, h * 0.84f), stroke, StrokeCap.Round)
            }
            Subject.LOGIC -> {
                // A puzzle piece.
                val piece = Path().apply {
                    moveTo(w * 0.18f, h * 0.30f)
                    lineTo(w * 0.40f, h * 0.30f)
                    cubicTo(w * 0.34f, h * 0.10f, w * 0.66f, h * 0.10f, w * 0.60f, h * 0.30f)
                    lineTo(w * 0.82f, h * 0.30f)
                    lineTo(w * 0.82f, h * 0.48f)
                    cubicTo(w * 1.0f, h * 0.42f, w * 1.0f, h * 0.72f, w * 0.82f, h * 0.66f)
                    lineTo(w * 0.82f, h * 0.86f)
                    lineTo(w * 0.18f, h * 0.86f)
                    close()
                }
                drawPath(piece, color)
            }
            Subject.LANGUAGE -> {
                // An open book with lines of text.
                val left = Path().apply {
                    moveTo(w * 0.5f, h * 0.26f)
                    quadraticTo(w * 0.3f, h * 0.16f, w * 0.08f, h * 0.22f)
                    lineTo(w * 0.08f, h * 0.82f)
                    quadraticTo(w * 0.3f, h * 0.76f, w * 0.5f, h * 0.86f)
                    close()
                }
                val right = Path().apply {
                    moveTo(w * 0.5f, h * 0.26f)
                    quadraticTo(w * 0.7f, h * 0.16f, w * 0.92f, h * 0.22f)
                    lineTo(w * 0.92f, h * 0.82f)
                    quadraticTo(w * 0.7f, h * 0.76f, w * 0.5f, h * 0.86f)
                    close()
                }
                drawPath(left, color)
                drawPath(right, color.copy(alpha = 0.85f))
                listOf(0.38f, 0.52f, 0.66f).forEach { y ->
                    drawLine(Color.Black.copy(alpha = 0.18f), Offset(w * 0.16f, h * y), Offset(w * 0.42f, h * y), w * 0.035f, StrokeCap.Round)
                }
            }
            Subject.SCIENCE -> {
                // A planet with a ring and a little star.
                drawCircle(color, radius = w * 0.24f, center = Offset(w * 0.5f, h * 0.54f))
                drawOval(
                    color,
                    topLeft = Offset(w * 0.08f, h * 0.44f),
                    size = Size(w * 0.84f, h * 0.22f),
                    style = Stroke(width = w * 0.06f),
                )
                drawStar(Offset(w * 0.82f, h * 0.18f), w * 0.1f, color)
            }
        }
    }
}

/** A filled star icon, drawn so it renders on every platform. */
@Composable
fun StarIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, color: Color = PlayKeyColors.Yellow) {
    Canvas(modifier.size(size)) {
        drawStar(center, this.size.minDimension / 2, PlayKeyColors.shade(color, 0.15f))
        drawStar(center - Offset(0f, this.size.minDimension * 0.03f), this.size.minDimension / 2.25f, color)
    }
}

/** A little flame for the daily streak. */
@Composable
fun FlameIcon(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        fun flame(scale: Float, color: Color) {
            val path = Path().apply {
                moveTo(w * 0.5f, h * (1 - 0.95f * scale))
                cubicTo(w * (0.5f + 0.45f * scale), h * (1 - 0.6f * scale), w * (0.5f + 0.4f * scale), h * 0.98f, w * 0.5f, h * 0.98f)
                cubicTo(w * (0.5f - 0.4f * scale), h * 0.98f, w * (0.5f - 0.45f * scale), h * (1 - 0.55f * scale), w * 0.5f, h * (1 - 0.95f * scale))
                close()
            }
            drawPath(path, color)
        }
        flame(1f, PlayKeyColors.Orange)
        flame(0.55f, PlayKeyColors.Yellow)
    }
}

/** Picture and colour of each sticker. */
fun stickerLook(sticker: Sticker): Pair<ImageVector, Color> = when (sticker) {
    Sticker.FIRST_STEP -> Icons.Filled.PlayArrow to PlayKeyColors.Green
    Sticker.FIVE_CHALLENGES -> Icons.Filled.ThumbUp to PlayKeyColors.Sky
    Sticker.TWENTY_CHALLENGES -> Icons.Filled.Favorite to PlayKeyColors.Pink
    Sticker.PERFECT -> Icons.Filled.CheckCircle to PlayKeyColors.Green
    Sticker.FIVE_PERFECT -> Icons.Filled.Done to PlayKeyColors.Teal
    Sticker.STREAK_3 -> Icons.Filled.DateRange to PlayKeyColors.Orange
    Sticker.STREAK_7 -> Icons.Filled.Notifications to PlayKeyColors.Red
    Sticker.STARS_25 -> Icons.Filled.Star to PlayKeyColors.Yellow
    Sticker.STARS_100 -> Icons.Filled.Star to PlayKeyColors.Orange
    Sticker.STARS_250 -> Icons.Filled.Star to PlayKeyColors.Purple
    Sticker.CLIMBER -> Icons.Filled.KeyboardArrowUp to PlayKeyColors.Indigo
    Sticker.SUMMIT -> Icons.Filled.Place to PlayKeyColors.Purple
    Sticker.SECOND_CHANCE -> Icons.Filled.Refresh to PlayKeyColors.Sky
    Sticker.COMEBACK -> Icons.Filled.Home to PlayKeyColors.Teal
    Sticker.FIXER -> Icons.Filled.Build to PlayKeyColors.Indigo
    Sticker.EXPLORER -> Icons.Filled.Search to PlayKeyColors.Pink
    Sticker.DAILY_1 -> Icons.Filled.DateRange to PlayKeyColors.Yellow
    Sticker.DAILY_3 -> Icons.Filled.Favorite to PlayKeyColors.Yellow
    Sticker.DAILY_7 -> Icons.Filled.Star to PlayKeyColors.Yellow
    Sticker.DAILY_15 -> Icons.Filled.ThumbUp to PlayKeyColors.Yellow
    Sticker.DAILY_30 -> Icons.Filled.CheckCircle to PlayKeyColors.Yellow
}

/** A round, scalloped sticker. Locked stickers are grey with a padlock. */
@Composable
fun StickerBadge(sticker: Sticker, owned: Boolean, modifier: Modifier = Modifier, size: Dp = 72.dp) {
    val (icon, color) = stickerLook(sticker)
    val fill = if (owned) color else palette.muted.copy(alpha = 0.35f)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val r = this.size.minDimension / 2
            val scallop = Path()
            val bumps = 14
            for (i in 0..bumps * 2) {
                val angle = i * PI / bumps
                val radius = if (i % 2 == 0) r else r * 0.9f
                val point = Offset(center.x + (radius * cos(angle)).toFloat(), center.y + (radius * sin(angle)).toFloat())
                if (i == 0) scallop.moveTo(point.x, point.y) else scallop.lineTo(point.x, point.y)
            }
            scallop.close()
            drawPath(scallop, PlayKeyColors.shade(fill, 0.15f))
            drawCircle(fill, radius = r * 0.8f)
            drawCircle(Color.White.copy(alpha = if (owned) 0.9f else 0.5f), radius = r * 0.8f, style = Stroke(width = r * 0.07f))
        }
        Icon(
            if (owned) icon else Icons.Filled.Lock,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.42f),
        )
    }
}

/** A little shield, for the streak shields. */
@androidx.compose.runtime.Composable
fun ShieldIcon(size: androidx.compose.ui.unit.Dp = 20.dp, color: androidx.compose.ui.graphics.Color = PlayKeyColors.Sky) {
    androidx.compose.foundation.Canvas(androidx.compose.ui.Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val shield = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            lineTo(w * 0.9f, h * 0.2f)
            quadraticTo(w * 0.88f, h * 0.75f, w * 0.5f, h * 0.97f)
            quadraticTo(w * 0.12f, h * 0.75f, w * 0.1f, h * 0.2f)
            close()
        }
        drawPath(shield, color)
        drawStar(androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.47f), w * 0.22f, androidx.compose.ui.graphics.Color.White)
    }
}
