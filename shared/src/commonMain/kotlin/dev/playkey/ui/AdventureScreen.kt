package dev.playkey.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.Adventure
import dev.playkey.engine.WeeklyBoss
import dev.playkey.engine.Zone
import kotlin.math.sin

/** The adventure map: one card per zone, with Bip standing on the square reached so far. */
@Composable
fun AdventureScreen(controller: AppController) {
    val strings = controller.strings
    val data = controller.data
    val steps = Adventure.steps(data)
    val current = Adventure.zoneOf(steps)
    val avatar = controller.avatar
    ScreenColumn {
        BackHeader(strings.adventureTitle(controller.buddyName), controller::goHome, strings.back)
        SectionCard {
            Text(
                if (Adventure.isFinished(data)) strings.adventureFinished else strings.adventureBody(strings.zoneName(current)),
                fontWeight = FontWeight.Bold,
            )
            AnimatedMeter(steps.toFloat() / Adventure.TOTAL_STEPS, PlayKeyColors.Green, height = 12.dp)
            Text(strings.adventureProgress(steps, Adventure.TOTAL_STEPS), fontSize = 13.sp, color = palette.muted)
        }
        Zone.entries.forEach { zone ->
            val first = zone.ordinal * Adventure.STEPS_PER_ZONE
            val open = steps >= first
            val walked = (steps - first).coerceIn(0, Adventure.STEPS_PER_ZONE)
            val here = zone == current && !Adventure.isFinished(data)
            SectionCard(Modifier.alpha(if (open) 1f else 0.55f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CardTitle(strings.zoneName(zone), color = zoneColor(zone), modifier = Modifier.weight(1f))
                    Text(
                        if (open) "$walked/${Adventure.STEPS_PER_ZONE}" else strings.adventureLocked(first - steps),
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.muted,
                    )
                }
                ZoneMap(zone, walked, if (here) avatar else null, strings.zoneName(zone))
            }
        }
    }
}

internal fun zoneColor(zone: Zone): Color = when (zone) {
    Zone.FOREST -> PlayKeyColors.Green
    Zone.BEACH -> PlayKeyColors.Sky
    Zone.MOUNTAIN -> PlayKeyColors.Purple
    Zone.DESERT -> PlayKeyColors.Orange
    Zone.VOLCANO -> PlayKeyColors.Red
    Zone.SPACE -> PlayKeyColors.Indigo
}

/** Where square [i] of a zone sits, as fractions of the map. */
private fun squareAt(i: Int): Offset {
    val x = 0.08f + 0.84f * i / (Adventure.STEPS_PER_ZONE - 1)
    val y = 0.70f + 0.12f * sin(i * 1.3f)
    return Offset(x, y)
}

@Composable
private fun ZoneMap(zone: Zone, walked: Int, bip: dev.playkey.model.Avatar?, description: String) {
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(18.dp)).semantics { contentDescription = description },
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawZone(zone)
            val points = (0 until Adventure.STEPS_PER_ZONE).map { squareAt(it).let { p -> Offset(p.x * size.width, p.y * size.height) } }
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path,
                Color.White.copy(alpha = 0.8f),
                style = Stroke(size.height * 0.03f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))),
            )
            points.forEachIndexed { i, p ->
                val done = i < walked
                val r = size.height * 0.065f
                drawCircle(Color.Black.copy(alpha = 0.18f), r, p + Offset(0f, r * 0.25f))
                drawCircle(if (done) PlayKeyColors.Yellow else Color.White, r, p)
                if (done) drawStar(p, r * 0.6f, Color.White)
            }
        }
        if (bip != null) {
            val spot = squareAt(walked.coerceAtMost(Adventure.STEPS_PER_ZONE - 1))
            val bipSize = 56.dp
            Box(Modifier.offset(x = maxWidth * spot.x - bipSize / 2, y = maxHeight * spot.y - bipSize * 0.95f)) {
                Mascot(bip, Mood.HAPPY, size = bipSize)
            }
        }
    }
}

/** A small landscape for each zone, drawn in code like the island. */
private fun DrawScope.drawZone(zone: Zone) {
    val w = size.width
    val h = size.height
    val (top, bottom) = when (zone) {
        Zone.FOREST -> Color(0xFFBFE9B0) to Color(0xFF6BBF59)
        Zone.BEACH -> Color(0xFFBDE7FF) to Color(0xFFF7DFA3)
        Zone.MOUNTAIN -> Color(0xFFD7DBFF) to Color(0xFF9AA3C7)
        Zone.DESERT -> Color(0xFFFFE6B3) to Color(0xFFF2B866)
        Zone.VOLCANO -> Color(0xFFFFC7A8) to Color(0xFF7A4A3A)
        Zone.SPACE -> Color(0xFF1B1F4B) to Color(0xFF3B2F7A)
    }
    drawRect(Brush.verticalGradient(listOf(top, bottom)))
    when (zone) {
        Zone.FOREST -> listOf(0.12f, 0.3f, 0.55f, 0.78f, 0.93f).forEachIndexed { i, x ->
            val base = h * (0.52f + 0.04f * (i % 2))
            drawRect(Color(0xFF8A5A3C), topLeft = Offset(w * x - w * 0.01f, base - h * 0.05f), size = Size(w * 0.02f, h * 0.08f))
            val tree = Path().apply {
                moveTo(w * x, base - h * 0.38f)
                lineTo(w * x - w * 0.06f, base - h * 0.04f)
                lineTo(w * x + w * 0.06f, base - h * 0.04f)
                close()
            }
            drawPath(tree, Color(0xFF2F8F46))
        }
        Zone.BEACH -> {
            drawCircle(PlayKeyColors.Yellow, h * 0.13f, Offset(w * 0.85f, h * 0.2f))
            drawRect(Color(0xFF4FB3E8), topLeft = Offset(0f, h * 0.30f), size = Size(w, h * 0.22f))
            (0..8).forEach { i ->
                drawArc(
                    Color.White.copy(alpha = 0.7f),
                    0f,
                    180f,
                    false,
                    topLeft = Offset(w * i / 8f, h * 0.36f),
                    size = Size(w * 0.06f, h * 0.05f),
                    style = Stroke(h * 0.012f),
                )
            }
        }
        Zone.MOUNTAIN -> listOf(0.2f to 0.45f, 0.5f to 0.6f, 0.82f to 0.4f).forEach { (x, peak) ->
            val m = Path().apply {
                moveTo(w * (x - 0.2f), h * 0.6f)
                lineTo(w * x, h * (0.6f - peak))
                lineTo(w * (x + 0.2f), h * 0.6f)
                close()
            }
            drawPath(m, Color(0xFF6F7AA8))
            val snow = Path().apply {
                moveTo(w * x, h * (0.6f - peak))
                lineTo(w * (x - 0.05f), h * (0.6f - peak * 0.72f))
                lineTo(w * (x + 0.05f), h * (0.6f - peak * 0.72f))
                close()
            }
            drawPath(snow, Color.White)
        }
        Zone.DESERT -> {
            drawCircle(Color(0xFFFFB347), h * 0.12f, Offset(w * 0.15f, h * 0.2f))
            listOf(0.35f, 0.75f).forEach { x ->
                val cactus = Color(0xFF4E9F55)
                drawLine(cactus, Offset(w * x, h * 0.55f), Offset(w * x, h * 0.22f), w * 0.03f, StrokeCap.Round)
                drawLine(cactus, Offset(w * x - w * 0.04f, h * 0.42f), Offset(w * x - w * 0.04f, h * 0.30f), w * 0.022f, StrokeCap.Round)
                drawLine(cactus, Offset(w * x - w * 0.04f, h * 0.42f), Offset(w * x, h * 0.42f), w * 0.022f, StrokeCap.Round)
                drawLine(cactus, Offset(w * x + w * 0.04f, h * 0.36f), Offset(w * x + w * 0.04f, h * 0.26f), w * 0.022f, StrokeCap.Round)
                drawLine(cactus, Offset(w * x + w * 0.04f, h * 0.36f), Offset(w * x, h * 0.36f), w * 0.022f, StrokeCap.Round)
            }
        }
        Zone.VOLCANO -> {
            val cone = Path().apply {
                moveTo(w * 0.3f, h * 0.6f)
                lineTo(w * 0.45f, h * 0.18f)
                lineTo(w * 0.57f, h * 0.18f)
                lineTo(w * 0.72f, h * 0.6f)
                close()
            }
            drawPath(cone, Color(0xFF5A3A32))
            val lava = Path().apply {
                moveTo(w * 0.45f, h * 0.18f)
                lineTo(w * 0.57f, h * 0.18f)
                lineTo(w * 0.54f, h * 0.36f)
                lineTo(w * 0.49f, h * 0.30f)
                close()
            }
            drawPath(lava, Color(0xFFFF6A3D))
            listOf(0f, 1f, 2f).forEach { i -> drawCircle(Color.White.copy(alpha = 0.5f), h * (0.05f + 0.02f * i), Offset(w * (0.52f + 0.04f * i), h * (0.12f - 0.04f * i))) }
        }
        Zone.SPACE -> {
            listOf(0.1f to 0.1f, 0.25f to 0.3f, 0.4f to 0.08f, 0.6f to 0.25f, 0.72f to 0.1f, 0.9f to 0.35f, 0.05f to 0.45f, 0.5f to 0.45f).forEach { (x, y) ->
                drawStar(Offset(w * x, h * y), h * 0.03f, Color.White)
            }
            drawCircle(Color(0xFFFF9EC4), h * 0.12f, Offset(w * 0.82f, h * 0.22f))
            drawOval(Color(0xFFFFE08A), topLeft = Offset(w * 0.82f - h * 0.22f, h * 0.2f), size = Size(h * 0.44f, h * 0.06f), style = Stroke(h * 0.02f))
        }
    }
}

/** On the home screen when the weekly boss is ready: last week's mistakes, all at once. */
@Composable
internal fun WeeklyBossCard(controller: AppController) {
    val strings = controller.strings
    val count = controller.bossQuestions()
    SectionCard(color = PlayKeyColors.Purple) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BossMonster(Modifier.size(70.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CardTitle(strings.bossTitle, color = Color.White)
                Text(strings.bossBody(count), fontSize = 15.sp, color = Color.White)
                Text(strings.bossReward(WeeklyBoss.STARS), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
            }
        }
        BigButton(strings.bossGo, onClick = controller::startBoss, color = PlayKeyColors.Red)
    }
}

/** A friendly round monster with horns: the weekly boss. */
@Composable
internal fun BossMonster(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        listOf(-1f, 1f).forEach { side ->
            val horn = Path().apply {
                moveTo(w / 2 + side * w * 0.18f, h * 0.30f)
                lineTo(w / 2 + side * w * 0.34f, h * 0.04f)
                lineTo(w / 2 + side * w * 0.36f, h * 0.36f)
                close()
            }
            drawPath(horn, Color(0xFFFFE08A))
        }
        drawCircle(Color(0xFF7CD957), w * 0.4f, Offset(w / 2, h * 0.58f))
        listOf(-1f, 1f).forEach { side ->
            drawCircle(Color.White, w * 0.1f, Offset(w / 2 + side * w * 0.15f, h * 0.5f))
            drawCircle(PlayKeyColors.Ink, w * 0.045f, Offset(w / 2 + side * w * 0.13f, h * 0.52f))
        }
        drawArc(
            PlayKeyColors.Ink,
            20f,
            140f,
            false,
            topLeft = Offset(w * 0.36f, h * 0.6f),
            size = Size(w * 0.28f, h * 0.16f),
            style = Stroke(w * 0.04f, cap = StrokeCap.Round),
        )
        listOf(0.43f, 0.53f).forEach { x ->
            val tooth = Path().apply {
                moveTo(w * x, h * 0.715f)
                lineTo(w * (x + 0.04f), h * 0.715f)
                lineTo(w * (x + 0.02f), h * 0.77f)
                close()
            }
            drawPath(tooth, Color.White)
        }
    }
}
