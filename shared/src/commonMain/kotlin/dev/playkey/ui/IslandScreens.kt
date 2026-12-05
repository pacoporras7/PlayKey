package dev.playkey.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.Island
import dev.playkey.engine.IslandItem
import dev.playkey.engine.Season
import dev.playkey.model.Avatar
import dev.playkey.sound.Sound
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Bip's island, which grows with every finished challenge, and the door to the memory game. */
@Composable
fun IslandScreen(controller: AppController) {
    val strings = controller.strings
    val data = controller.data
    val built = Island.built(data).toSet()
    val next = Island.next(data)
    val avatar = data.child?.avatar ?: Avatar()
    val season = controller.season()
    AdaptiveColumns(
        header = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = controller::goHome) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = palette.ink)
                }
                Title(strings.islandTitle, Modifier.weight(1f))
            }
        },
        first = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.35f)
                    .clip(RoundedCornerShape(28.dp))
                    .semantics { contentDescription = built.joinToString(", ") { strings.islandItemName(it) } },
            ) {
                IslandArt(built, Modifier.fillMaxSize(), season)
                // Bip stands on the sand, in front of the grass.
                BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    Mascot(
                        avatar,
                        if (built.isEmpty()) Mood.IDLE else Mood.HAPPY,
                        size = maxHeight * 0.3f,
                        description = strings.mascotName,
                        modifier = Modifier.padding(bottom = maxHeight * 0.17f),
                    )
                }
            }
            SectionCard {
                strings.seasonLine(season)?.let { Text(it, fontWeight = FontWeight.ExtraBold, color = PlayKeyColors.Purple) }
                Subtitle(strings.islandBody)
                if (next != null) {
                    val left = next.challenges - Island.challenges(data)
                    Text(strings.islandNext(next, left), fontWeight = FontWeight.Bold)
                    val previous = IslandItem.entries.getOrNull(next.ordinal - 1)?.challenges ?: 0
                    AnimatedMeter(
                        (Island.challenges(data) - previous).toFloat() / (next.challenges - previous),
                        PlayKeyColors.Green,
                        height = 12.dp,
                    )
                } else {
                    Text(strings.islandComplete, fontWeight = FontWeight.Bold, color = PlayKeyColors.Green)
                }
            }
        },
        second = {
            SectionCard {
                Text(strings.memoryTitle, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = PlayKeyColors.Purple)
                Subtitle(strings.memoryBody)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(Island.MAX_TICKETS) { i ->
                        TicketIcon(active = i < data.island.tickets)
                    }
                    Text(strings.memoryTickets(data.island.tickets), fontWeight = FontWeight.Bold)
                }
                if (data.island.bestMoves > 0) Text(strings.memoryBest(data.island.bestMoves), color = palette.muted, fontSize = 13.sp)
                if (data.island.tickets > 0) {
                    BigButton(strings.memoryPlay, onClick = controller::startMemoryGame, color = PlayKeyColors.Purple)
                } else {
                    Text(strings.memoryNoTickets, color = palette.muted)
                }
            }
        },
    )
}

@Composable
private fun TicketIcon(active: Boolean) {
    val color = if (active) PlayKeyColors.Purple else palette.muted.copy(alpha = 0.3f)
    val notch = palette.surface
    Canvas(Modifier.size(width = 34.dp, height = 24.dp)) {
        drawRoundRect(color, cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height * 0.2f))
        drawCircle(notch, radius = size.height * 0.18f, center = Offset(0f, size.height / 2))
        drawCircle(notch, radius = size.height * 0.18f, center = Offset(size.width, size.height / 2))
        drawStar(Offset(size.width / 2, size.height / 2), size.height * 0.28f, Color.White)
    }
}

/** The island and everything built on it, drawn in code. Waves, the windmill, the boat and the balloon move. */
@Composable
fun IslandArt(built: Set<IslandItem>, modifier: Modifier = Modifier, season: Season = Season.NONE) {
    val transition = rememberInfiniteTransition()
    val t by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(6_000, easing = LinearEasing), RepeatMode.Restart))
    val dark = palette.isDark
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val wave = sin(t * 2 * PI.toFloat())

        // Sky and sea.
        drawRect(
            Brush.verticalGradient(
                if (dark) listOf(Color(0xFF1B2350), Color(0xFF34407A)) else listOf(Color(0xFF8FD3FF), Color(0xFFD7F0FF)),
                endY = h * 0.6f,
            ),
        )
        if (dark) {
            listOf(0.1f to 0.1f, 0.3f to 0.18f, 0.7f to 0.08f, 0.9f to 0.22f).forEach { (x, y) ->
                drawStar(Offset(w * x, h * y), h * 0.018f, Color.White.copy(alpha = 0.8f))
            }
        } else {
            drawCircle(Color(0xFFFFE066), radius = h * 0.08f, center = Offset(w * 0.12f, h * 0.15f))
        }
        if (IslandItem.RAINBOW in built) drawRainbow(w, h)
        val seaTop = h * 0.6f
        drawRect(if (dark) Color(0xFF1E5A8C) else Color(0xFF3FA9F5), topLeft = Offset(0f, seaTop), size = Size(w, h - seaTop))
        repeat(4) { i ->
            val y = seaTop + h * (0.08f + 0.09f * i)
            val shift = wave * w * 0.02f * (if (i % 2 == 0) 1 else -1)
            drawLine(Color.White.copy(alpha = 0.35f), Offset(w * 0.05f + shift, y), Offset(w * 0.2f + shift, y), h * 0.012f, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.35f), Offset(w * 0.78f - shift, y), Offset(w * 0.95f - shift, y), h * 0.012f, StrokeCap.Round)
        }

        // The island: sand, grass and a little hill.
        drawOval(Color(0xFFF3D99B), topLeft = Offset(w * 0.1f, h * 0.55f), size = Size(w * 0.8f, h * 0.3f))
        drawOval(Color(0xFF6CCB5F), topLeft = Offset(w * 0.16f, h * 0.52f), size = Size(w * 0.68f, h * 0.22f))
        drawOval(Color(0xFF58B84C), topLeft = Offset(w * 0.32f, h * 0.42f), size = Size(w * 0.36f, h * 0.2f))

        if (IslandItem.BALLOON in built) drawBalloon(w * 0.8f, h * (0.2f + wave * 0.02f), h)
        if (IslandItem.LIGHTHOUSE in built) drawLighthouse(w * 0.17f, h * 0.62f, h, t)
        if (IslandItem.PALM in built) drawPalm(w * 0.27f, h * 0.6f, h, wave)
        if (IslandItem.WINDMILL in built) drawWindmill(w * 0.38f, h * 0.48f, h, t)
        if (IslandItem.CASTLE in built) drawCastle(w * 0.6f, h * 0.47f, h)
        if (IslandItem.FLAG in built) drawFlag(w * 0.5f, h * 0.43f, h, wave)
        if (IslandItem.HOUSE in built) drawHouse(w * 0.73f, h * 0.6f, h)
        if (IslandItem.TENT in built) drawTent(w * 0.64f, h * 0.67f, h)
        if (IslandItem.BUSH in built) drawBush(w * 0.8f, h * 0.68f, h)
        if (IslandItem.FLOWERS in built) drawFlowers(w * 0.33f, h * 0.7f, h)
        if (IslandItem.BOAT in built) drawBoat(w * (0.88f + wave * 0.01f), h * (0.86f + wave * 0.01f), h)

        when (season) {
            Season.WINTER_HOLIDAYS -> {
                drawHolidayTree(w * 0.6f, h * 0.5f, h * 1.3f)
                drawSnow(w, h, t)
            }
            Season.AUTUMN -> {
                drawPumpkin(w * 0.64f, h * 0.78f, h)
                drawLeaves(w, h, t)
            }
            Season.SPRING -> drawButterflies(w, h, t)
            Season.SUMMER -> drawUmbrella(w * 0.22f, h * 0.76f, h)
            Season.NONE -> Unit
        }
    }
}

private fun DrawScope.drawHolidayTree(x: Float, y: Float, h: Float) {
    drawRect(Color(0xFF7A4E2A), topLeft = Offset(x - h * 0.012f, y - h * 0.02f), size = Size(h * 0.024f, h * 0.03f))
    listOf(0f, 0.045f, 0.085f).forEachIndexed { i, dy ->
        val half = h * (0.06f - i * 0.013f)
        drawPath(
            Path().apply {
                moveTo(x - half, y - h * 0.02f - h * dy)
                lineTo(x, y - h * 0.08f - h * dy)
                lineTo(x + half, y - h * 0.02f - h * dy)
                close()
            },
            Color(0xFF1E8C45),
        )
    }
    listOf(Offset(-0.03f, -0.04f) to Color(0xFFFF5A5F), Offset(0.025f, -0.06f) to Color(0xFFFFE066), Offset(-0.01f, -0.09f) to Color(0xFF3FA9F5), Offset(0.02f, -0.03f) to Color(0xFFFF8DC7))
        .forEach { (o, color) -> drawCircle(color, h * 0.009f, Offset(x + h * o.x, y + h * o.y)) }
    drawStar(Offset(x, y - h * 0.175f), h * 0.022f, Color(0xFFFFE066))
}

private fun DrawScope.drawSnow(w: Float, h: Float, t: Float) {
    repeat(28) { i ->
        val seed = (i * 37 % 100) / 100f
        val x = w * ((seed + i * 0.031f) % 1f) + sin((t + seed) * 2 * PI.toFloat()) * w * 0.01f
        val y = h * ((t * (0.6f + seed * 0.4f) + seed) % 1f)
        drawCircle(Color.White.copy(alpha = 0.85f), h * (0.006f + seed * 0.006f), Offset(x, y))
    }
}

private fun DrawScope.drawPumpkin(x: Float, y: Float, h: Float) {
    val orange = Color(0xFFFF8A3D)
    drawOval(orange, topLeft = Offset(x - h * 0.05f, y - h * 0.06f), size = Size(h * 0.06f, h * 0.06f))
    drawOval(orange, topLeft = Offset(x - h * 0.01f, y - h * 0.06f), size = Size(h * 0.06f, h * 0.06f))
    drawOval(Color(0xFFFFA25F), topLeft = Offset(x - h * 0.03f, y - h * 0.062f), size = Size(h * 0.06f, h * 0.064f))
    drawRect(Color(0xFF2E9E4F), topLeft = Offset(x - h * 0.004f, y - h * 0.078f), size = Size(h * 0.01f, h * 0.02f))
}

private fun DrawScope.drawLeaves(w: Float, h: Float, t: Float) {
    val colors = listOf(Color(0xFFFF8A3D), Color(0xFFE2574C), Color(0xFFFFC83D))
    repeat(10) { i ->
        val seed = (i * 53 % 100) / 100f
        val x = w * ((seed * 0.9f + 0.05f) + sin((t * 2 + seed) * 2 * PI.toFloat()) * 0.03f)
        val y = h * ((t * 0.5f + seed) % 1f) * 0.65f
        drawOval(colors[i % 3], topLeft = Offset(x, y), size = Size(h * 0.022f, h * 0.012f))
    }
}

private fun DrawScope.drawButterflies(w: Float, h: Float, t: Float) {
    listOf(Triple(0.3f, 0.35f, Color(0xFFFF8DC7)), Triple(0.7f, 0.3f, Color(0xFFFFE066)), Triple(0.55f, 0.22f, Color(0xFF7C5CFF))).forEachIndexed { i, (bx, by, color) ->
        val phase = (t * 2 + i * 0.3f) * 2 * PI.toFloat()
        val x = w * bx + sin(phase) * w * 0.04f
        val y = h * by + cos(phase * 1.3f) * h * 0.03f
        val flap = 0.5f + 0.5f * abs(sin(phase * 4))
        drawOval(color, topLeft = Offset(x - h * 0.025f * flap, y - h * 0.015f), size = Size(h * 0.025f * flap, h * 0.03f))
        drawOval(color, topLeft = Offset(x, y - h * 0.015f), size = Size(h * 0.025f * flap, h * 0.03f))
        drawLine(Color(0xFF3B2A1A), Offset(x, y - h * 0.015f), Offset(x, y + h * 0.015f), h * 0.005f)
    }
}

private fun DrawScope.drawUmbrella(x: Float, y: Float, h: Float) {
    drawLine(Color(0xFF7A4E2A), Offset(x, y), Offset(x + h * 0.02f, y - h * 0.14f), h * 0.008f)
    val top = Offset(x + h * 0.02f, y - h * 0.14f)
    listOf(Color(0xFFFF5A5F), Color.White, Color(0xFFFF5A5F), Color.White).forEachIndexed { i, color ->
        drawArc(color, 180f + i * 45f, 45f, useCenter = true, topLeft = Offset(top.x - h * 0.09f, top.y - h * 0.06f), size = Size(h * 0.18f, h * 0.12f))
    }
    drawOval(Color(0xFF3FA9F5), topLeft = Offset(x + h * 0.04f, y - h * 0.012f), size = Size(h * 0.08f, h * 0.02f))
}

private fun DrawScope.drawRainbow(w: Float, h: Float) {
    val colors = listOf(Color(0xFFFF5A5F), Color(0xFFFFA62B), Color(0xFFFFE066), Color(0xFF6CCB5F), Color(0xFF3FA9F5), Color(0xFF7C5CFF))
    colors.forEachIndexed { i, color ->
        val r = h * (0.5f - i * 0.035f)
        drawArc(color.copy(alpha = 0.75f), 180f, 180f, useCenter = false, topLeft = Offset(w * 0.5f - r, h * 0.62f - r), size = Size(r * 2, r * 2), style = Stroke(h * 0.035f))
    }
}

private fun DrawScope.drawPalm(x: Float, y: Float, h: Float, wave: Float) {
    val top = Offset(x + h * 0.04f, y - h * 0.24f)
    val trunk = Path().apply {
        moveTo(x, y)
        quadraticTo(x - h * 0.02f, y - h * 0.12f, top.x, top.y)
    }
    drawPath(trunk, Color(0xFF9C6B3C), style = Stroke(h * 0.035f, cap = StrokeCap.Round))
    listOf(-150f, -110f, -60f, -20f, 20f).forEach { angle ->
        rotate(angle + wave * 4f, top) {
            drawOval(Color(0xFF2E9E4F), topLeft = Offset(top.x, top.y - h * 0.025f), size = Size(h * 0.14f, h * 0.05f))
        }
    }
    drawCircle(Color(0xFF7A4E2A), radius = h * 0.018f, center = top + Offset(h * 0.01f, h * 0.02f))
}

private fun DrawScope.drawWindmill(x: Float, y: Float, h: Float, t: Float) {
    val tower = Path().apply {
        moveTo(x - h * 0.05f, y + h * 0.1f)
        lineTo(x - h * 0.03f, y - h * 0.08f)
        lineTo(x + h * 0.03f, y - h * 0.08f)
        lineTo(x + h * 0.05f, y + h * 0.1f)
        close()
    }
    drawPath(tower, Color(0xFFF5F0E6))
    val hub = Offset(x, y - h * 0.08f)
    rotate(t * 360f, hub) {
        repeat(4) { i ->
            rotate(i * 90f, hub) {
                drawRect(Color(0xFFB5523B), topLeft = Offset(hub.x - h * 0.012f, hub.y - h * 0.13f), size = Size(h * 0.024f, h * 0.13f))
            }
        }
    }
    drawCircle(Color(0xFF5A3A2A), radius = h * 0.016f, center = hub)
}

private fun DrawScope.drawCastle(x: Float, y: Float, h: Float) {
    val stone = Color(0xFFB9B4C9)
    val dark = Color(0xFF8D88A3)
    drawRect(stone, topLeft = Offset(x - h * 0.1f, y - h * 0.08f), size = Size(h * 0.2f, h * 0.12f))
    listOf(-0.1f, 0.06f).forEach { dx ->
        drawRect(dark, topLeft = Offset(x + h * dx, y - h * 0.16f), size = Size(h * 0.04f, h * 0.2f))
        drawPath(
            Path().apply {
                moveTo(x + h * dx - h * 0.01f, y - h * 0.16f)
                lineTo(x + h * dx + h * 0.02f, y - h * 0.22f)
                lineTo(x + h * dx + h * 0.05f, y - h * 0.16f)
                close()
            },
            Color(0xFFFF5A5F),
        )
    }
    drawArc(Color(0xFF5A3A2A), 180f, 180f, useCenter = true, topLeft = Offset(x - h * 0.025f, y - h * 0.02f), size = Size(h * 0.05f, h * 0.06f))
    drawRect(Color(0xFF5A3A2A), topLeft = Offset(x - h * 0.025f, y + h * 0.01f), size = Size(h * 0.05f, h * 0.03f))
}

private fun DrawScope.drawFlag(x: Float, y: Float, h: Float, wave: Float) {
    drawLine(Color(0xFF5A3A2A), Offset(x, y), Offset(x, y - h * 0.16f), h * 0.01f, StrokeCap.Round)
    drawPath(
        Path().apply {
            moveTo(x, y - h * 0.16f)
            quadraticTo(x + h * 0.05f, y - h * (0.15f + wave * 0.01f), x + h * 0.09f, y - h * 0.13f)
            lineTo(x, y - h * 0.10f)
            close()
        },
        Color(0xFFFFA62B),
    )
}

private fun DrawScope.drawHouse(x: Float, y: Float, h: Float) {
    drawRect(Color(0xFFFFF3E0), topLeft = Offset(x - h * 0.07f, y - h * 0.08f), size = Size(h * 0.14f, h * 0.1f))
    drawPath(
        Path().apply {
            moveTo(x - h * 0.09f, y - h * 0.08f)
            lineTo(x, y - h * 0.16f)
            lineTo(x + h * 0.09f, y - h * 0.08f)
            close()
        },
        Color(0xFFE2574C),
    )
    drawRect(Color(0xFF9C6B3C), topLeft = Offset(x - h * 0.018f, y - h * 0.045f), size = Size(h * 0.036f, h * 0.065f))
    drawRect(Color(0xFF8FD3FF), topLeft = Offset(x + h * 0.03f, y - h * 0.06f), size = Size(h * 0.03f, h * 0.03f))
}

private fun DrawScope.drawTent(x: Float, y: Float, h: Float) {
    drawPath(
        Path().apply {
            moveTo(x - h * 0.08f, y)
            lineTo(x, y - h * 0.11f)
            lineTo(x + h * 0.08f, y)
            close()
        },
        Color(0xFFFFA62B),
    )
    drawPath(
        Path().apply {
            moveTo(x - h * 0.02f, y)
            lineTo(x, y - h * 0.05f)
            lineTo(x + h * 0.02f, y)
            close()
        },
        Color(0xFF7A4E2A),
    )
}

private fun DrawScope.drawBush(x: Float, y: Float, h: Float) {
    val green = Color(0xFF3FAF55)
    drawCircle(green, h * 0.035f, Offset(x - h * 0.03f, y))
    drawCircle(green, h * 0.045f, Offset(x, y - h * 0.02f))
    drawCircle(green, h * 0.035f, Offset(x + h * 0.035f, y))
    drawCircle(Color(0xFFFF5A5F), h * 0.008f, Offset(x - h * 0.01f, y - h * 0.03f))
    drawCircle(Color(0xFFFF5A5F), h * 0.008f, Offset(x + h * 0.025f, y - h * 0.005f))
}

private fun DrawScope.drawFlowers(x: Float, y: Float, h: Float) {
    listOf(Color(0xFFFF5A5F) to -0.06f, Color(0xFFFFE066) to 0f, Color(0xFFFF8DC7) to 0.06f).forEach { (color, dx) ->
        val center = Offset(x + h * dx, y - h * 0.04f)
        drawLine(Color(0xFF2E9E4F), Offset(center.x, y), center, h * 0.008f)
        repeat(5) { i ->
            val angle = i * 72f * PI.toFloat() / 180f
            drawCircle(color, h * 0.012f, center + Offset(cos(angle) * h * 0.014f, sin(angle) * h * 0.014f))
        }
        drawCircle(Color(0xFFFFF3E0), h * 0.008f, center)
    }
}

private fun DrawScope.drawLighthouse(x: Float, y: Float, h: Float, t: Float) {
    val tower = Path().apply {
        moveTo(x - h * 0.045f, y)
        lineTo(x - h * 0.03f, y - h * 0.24f)
        lineTo(x + h * 0.03f, y - h * 0.24f)
        lineTo(x + h * 0.045f, y)
        close()
    }
    drawPath(tower, Color.White)
    listOf(0.05f, 0.13f, 0.21f).forEach { dy ->
        drawRect(Color(0xFFE2574C), topLeft = Offset(x - h * 0.04f, y - h * (dy + 0.035f)), size = Size(h * 0.08f, h * 0.035f))
    }
    val glow = (sin(t * 4 * PI.toFloat()) + 1f) / 2f
    drawCircle(Color(0xFFFFE066).copy(alpha = 0.3f + 0.5f * glow), h * 0.05f, Offset(x, y - h * 0.27f))
    drawRect(Color(0xFFFFE066), topLeft = Offset(x - h * 0.025f, y - h * 0.29f), size = Size(h * 0.05f, h * 0.05f))
    drawPath(
        Path().apply {
            moveTo(x - h * 0.04f, y - h * 0.29f)
            lineTo(x, y - h * 0.33f)
            lineTo(x + h * 0.04f, y - h * 0.29f)
            close()
        },
        Color(0xFFE2574C),
    )
}

private fun DrawScope.drawBoat(x: Float, y: Float, h: Float) {
    drawPath(
        Path().apply {
            moveTo(x - h * 0.09f, y - h * 0.03f)
            lineTo(x + h * 0.09f, y - h * 0.03f)
            lineTo(x + h * 0.06f, y + h * 0.02f)
            lineTo(x - h * 0.06f, y + h * 0.02f)
            close()
        },
        Color(0xFF9C6B3C),
    )
    drawLine(Color(0xFF5A3A2A), Offset(x, y - h * 0.03f), Offset(x, y - h * 0.17f), h * 0.008f)
    drawPath(
        Path().apply {
            moveTo(x + h * 0.005f, y - h * 0.16f)
            lineTo(x + h * 0.08f, y - h * 0.05f)
            lineTo(x + h * 0.005f, y - h * 0.05f)
            close()
        },
        Color.White,
    )
}

private fun DrawScope.drawBalloon(x: Float, y: Float, h: Float) {
    drawLine(Color(0xFF5A3A2A), Offset(x - h * 0.03f, y + h * 0.05f), Offset(x - h * 0.02f, y + h * 0.1f), h * 0.005f)
    drawLine(Color(0xFF5A3A2A), Offset(x + h * 0.03f, y + h * 0.05f), Offset(x + h * 0.02f, y + h * 0.1f), h * 0.005f)
    drawOval(Color(0xFFFF5A5F), topLeft = Offset(x - h * 0.06f, y - h * 0.08f), size = Size(h * 0.12f, h * 0.14f))
    drawOval(Color(0xFFFFE066), topLeft = Offset(x - h * 0.025f, y - h * 0.08f), size = Size(h * 0.05f, h * 0.14f))
    drawRect(Color(0xFF9C6B3C), topLeft = Offset(x - h * 0.025f, y + h * 0.1f), size = Size(h * 0.05f, h * 0.035f))
}

// ------------------------------------------------------------------------------------------ Memory game

private enum class CardShape { CIRCLE, SQUARE, TRIANGLE, STAR, HEART, DIAMOND }

private val shapeColors = mapOf(
    CardShape.CIRCLE to PlayKeyColors.Red,
    CardShape.SQUARE to PlayKeyColors.Sky,
    CardShape.TRIANGLE to PlayKeyColors.Green,
    CardShape.STAR to PlayKeyColors.Yellow,
    CardShape.HEART to PlayKeyColors.Pink,
    CardShape.DIAMOND to PlayKeyColors.Purple,
)

/**
 * "Pairs": twelve cards face down, find the six pairs. Each card has its own shape and colour,
 * so it works for children who confuse colours too.
 */
@Composable
fun MemoryGameScreen(controller: AppController) {
    val strings = controller.strings
    val cards = remember { (CardShape.entries + CardShape.entries).shuffled() }
    val matched = remember { mutableStateListOf<Int>() }
    val open = remember { mutableStateListOf<Int>() }
    var moves by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var best by remember { mutableIntStateOf(0) }
    val avatar = controller.data.child?.avatar ?: Avatar()

    fun flip(index: Int) {
        if (finished || open.size == 2 || index in open || index in matched) return
        open += index
        if (open.size < 2) return
        moves++
        val (a, b) = open
        if (cards[a] == cards[b]) {
            // A pair: it stays face up straight away, so quick taps are never lost.
            matched += listOf(a, b)
            open.clear()
            controller.play(Sound.CORRECT)
            if (matched.size == cards.size) {
                controller.finishMemoryGame(moves)
                best = controller.data.island.bestMoves
                finished = true
            }
        }
    }

    // Not a pair: give the child a moment to remember both cards, then turn them back.
    LaunchedEffect(open.size) {
        if (open.size == 2) {
            delay(850)
            open.clear()
        }
    }

    Box(Modifier.fillMaxSize()) {
        ScreenColumn(maxWidth = 620.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = controller::openIsland) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = palette.ink)
                }
                Title(strings.memoryTitle, Modifier.weight(1f))
                Pill(strings.memoryMoves(moves), PlayKeyColors.Purple)
            }
            if (finished) {
                MascotSays(avatar, Mood.PARTY, strings.memoryDone(moves, best), size = 90.dp, description = strings.mascotName)
                BigButton(strings.islandTitle, onClick = controller::openIsland, color = PlayKeyColors.Green)
            }
            cards.indices.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { index ->
                        val faceUp = index in open || index in matched
                        Chunky(
                            color = if (faceUp) palette.surface else PlayKeyColors.Indigo,
                            borderColor = if (faceUp) shapeColors.getValue(cards[index]).copy(alpha = 0.6f) else null,
                            onClick = { flip(index) },
                            corner = 18.dp,
                            depth = 5.dp,
                            fillHeight = true,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.8f)
                                .semantics { if (!faceUp) contentDescription = strings.memoryCardDescription },
                        ) {
                            if (faceUp) {
                                Canvas(Modifier.fillMaxSize().padding(14.dp).popIn("card$index")) {
                                    drawCardShape(cards[index], shapeColors.getValue(cards[index]))
                                }
                            } else {
                                Text("?", color = Color.White.copy(alpha = 0.8f), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
        ConfettiBurst(if (finished) 1 else 0, pieces = 120)
    }
}

private fun DrawScope.drawCardShape(shape: CardShape, color: Color) {
    val s = size.minDimension
    val c = Offset(size.width / 2, size.height / 2)
    when (shape) {
        CardShape.CIRCLE -> drawCircle(color, s * 0.42f, c)
        CardShape.SQUARE -> drawRoundRect(
            color, topLeft = c - Offset(s * 0.38f, s * 0.38f), size = Size(s * 0.76f, s * 0.76f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.1f),
        )
        CardShape.TRIANGLE -> drawPath(
            Path().apply {
                moveTo(c.x, c.y - s * 0.42f)
                lineTo(c.x + s * 0.45f, c.y + s * 0.36f)
                lineTo(c.x - s * 0.45f, c.y + s * 0.36f)
                close()
            },
            color,
        )
        CardShape.STAR -> drawStar(c, s * 0.48f, color)
        CardShape.HEART -> drawPath(
            Path().apply {
                moveTo(c.x, c.y + s * 0.4f)
                cubicTo(c.x - s * 0.6f, c.y, c.x - s * 0.3f, c.y - s * 0.5f, c.x, c.y - s * 0.18f)
                cubicTo(c.x + s * 0.3f, c.y - s * 0.5f, c.x + s * 0.6f, c.y, c.x, c.y + s * 0.4f)
                close()
            },
            color,
        )
        CardShape.DIAMOND -> drawPath(
            Path().apply {
                moveTo(c.x, c.y - s * 0.45f)
                lineTo(c.x + s * 0.32f, c.y)
                lineTo(c.x, c.y + s * 0.45f)
                lineTo(c.x - s * 0.32f, c.y)
                close()
            },
            color,
        )
    }
}
