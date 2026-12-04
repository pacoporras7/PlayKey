package dev.playkey.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.InsightsAnalyzer
import dev.playkey.engine.LightningRound
import dev.playkey.model.AnswerFormat
import dev.playkey.model.Avatar
import dev.playkey.model.Exercise
import dev.playkey.model.Hat
import dev.playkey.model.Skill
import dev.playkey.sound.Sound
import kotlinx.coroutines.delay
import kotlin.time.TimeSource

// ------------------------------------------------------------------------------------------ Lightning round

private enum class RoundPhase { READY, PLAYING, DONE }

/** 60 seconds of quick sums, with a personal record. */
@Composable
fun LightningScreen(controller: AppController) {
    val strings = controller.strings
    val avatar = controller.data.child?.avatar ?: Avatar()
    var phase by remember { mutableStateOf(RoundPhase.READY) }
    var score by remember { mutableIntStateOf(0) }
    var left by remember { mutableFloatStateOf(1f) }
    var record by remember { mutableStateOf(false) }
    var flash by remember { mutableIntStateOf(0) }
    var lastRight by remember { mutableStateOf(true) }
    var shown by remember { mutableStateOf(setOf<String>()) }
    var question by remember { mutableStateOf<Exercise?>(null) }

    fun nextQuestion() {
        val q = controller.lightningQuestion(shown)
        shown = (shown + q.prompt).toList().takeLast(30).toSet()
        question = q
    }

    // The card flashes green or red for a moment after each answer.
    var tinted by remember { mutableStateOf(false) }
    LaunchedEffect(flash) {
        if (flash == 0) return@LaunchedEffect
        tinted = true
        delay(280)
        tinted = false
    }

    LaunchedEffect(phase) {
        if (phase != RoundPhase.PLAYING) return@LaunchedEffect
        val start = TimeSource.Monotonic.markNow()
        val total = LightningRound.SECONDS * 1000.0
        while (true) {
            val elapsed = start.elapsedNow().inWholeMilliseconds
            left = (1.0 - elapsed / total).coerceAtLeast(0.0).toFloat()
            if (left <= 0f) break
            delay(50)
        }
        record = controller.finishLightning(score)
        phase = RoundPhase.DONE
    }

    Box(Modifier.fillMaxSize()) {
        ScreenColumn(maxWidth = 620.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = controller::goHome) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = palette.ink)
                }
                BoltIcon(28.dp)
                Title(" ${strings.lightningTitle}", Modifier.weight(1f))
            }
            when (phase) {
                RoundPhase.READY -> {
                    MascotSays(avatar, Mood.HAPPY, strings.lightningBody, size = 96.dp, description = strings.mascotName)
                    if (controller.data.lightning.best > 0) Pill(strings.lightningBest(controller.data.lightning.best), PlayKeyColors.Orange)
                    BigButton(strings.lightningStart, onClick = {
                        score = 0
                        shown = emptySet()
                        nextQuestion()
                        phase = RoundPhase.PLAYING
                    }, color = PlayKeyColors.Orange)
                }

                RoundPhase.PLAYING -> {
                    val q = question ?: return@ScreenColumn
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Pill(strings.lightningScore(score), PlayKeyColors.Green, Modifier.popIn(score))
                        Box(Modifier.weight(1f))
                        Text(
                            "${(left * LightningRound.SECONDS).toInt() + if (left > 0f) 1 else 0}s",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = if (left < 0.17f) palette.wrong else palette.ink,
                        )
                    }
                    AnimatedMeter(left, if (left < 0.17f) palette.wrong else PlayKeyColors.Orange, height = 12.dp)
                    val tint = if (!tinted) null else if (lastRight) palette.correct else palette.wrong
                    SectionCard(Modifier.shakeOn(if (!lastRight) flash else 0), color = tint?.copy(alpha = 0.18f)?.let { lerpOver(it) } ?: palette.surface) {
                        Box(Modifier.fillMaxWidth().heightIn(min = 110.dp), contentAlignment = Alignment.Center) {
                            val big = q.prompt.length <= 30
                            Text(
                                q.prompt,
                                fontSize = if (big) 40.sp else 24.sp,
                                lineHeight = if (big) 50.sp else 31.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    val options = (q.format as? AnswerFormat.MultipleChoice)?.options.orEmpty()
                    options.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { option ->
                                Chunky(
                                    color = palette.surface,
                                    borderColor = PlayKeyColors.Orange.copy(alpha = 0.55f),
                                    onClick = {
                                        val right = q.isCorrect(option)
                                        lastRight = right
                                        flash++
                                        if (right) score++
                                        controller.play(if (right) Sound.CORRECT else Sound.WRONG)
                                        nextQuestion()
                                    },
                                    corner = 22.dp,
                                    depth = 6.dp,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        option,
                                        fontSize = if (option.length > 10) 18.sp else 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PlayKeyColors.Orange,
                                        modifier = Modifier.padding(vertical = 18.dp),
                                    )
                                }
                            }
                            if (row.size == 1) Box(Modifier.weight(1f))
                        }
                    }
                }

                RoundPhase.DONE -> {
                    MascotSays(
                        avatar,
                        if (record) Mood.PARTY else Mood.HAPPY,
                        "${strings.lightningTimeUp} ${strings.lightningResult(score, record)}",
                        size = 110.dp,
                        description = strings.mascotName,
                    )
                    val stars = score / LightningRound.ANSWERS_PER_STAR
                    if (stars > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StarIcon(size = 22.dp)
                            Text(" ${strings.lightningStars(stars)}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                    Pill(strings.lightningBest(controller.data.lightning.best), PlayKeyColors.Orange)
                    BigButton(strings.lightningAgain, onClick = { phase = RoundPhase.READY }, color = PlayKeyColors.Orange)
                    BigButton(strings.backHome, onClick = controller::goHome, color = PlayKeyColors.Indigo)
                }
            }
        }
        ConfettiBurst(if (phase == RoundPhase.DONE && record) 1 else 0, pieces = 140)
    }
}

/** A light tint over the card colour. */
@Composable
private fun lerpOver(tint: Color): Color {
    val base = palette.surface
    val a = tint.alpha
    return Color(
        red = base.red * (1 - a) + tint.red * a,
        green = base.green * (1 - a) + tint.green * a,
        blue = base.blue * (1 - a) + tint.blue * a,
    )
}

/** A lightning bolt drawn in code. */
@Composable
fun BoltIcon(size: Dp = 22.dp, color: Color = PlayKeyColors.Yellow) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val bolt = Path().apply {
            moveTo(w * 0.58f, 0f)
            lineTo(w * 0.15f, h * 0.58f)
            lineTo(w * 0.47f, h * 0.58f)
            lineTo(w * 0.38f, h)
            lineTo(w * 0.85f, h * 0.38f)
            lineTo(w * 0.53f, h * 0.38f)
            close()
        }
        drawPath(bolt, color)
    }
}

// ------------------------------------------------------------------------------------------ Breathing break

/**
 * "Breathe with Bip": three slow breaths. Bip grows while the child breathes in and
 * shrinks while they breathe out. Offered after two wrong answers in a row, and from home.
 */
@Composable
fun BreathingOverlay(controller: AppController, onDone: () -> Unit) {
    val strings = controller.strings
    val avatar = controller.data.child?.avatar ?: Avatar()
    val scale = remember { Animatable(0.7f) }
    var breath by remember { mutableIntStateOf(1) }
    var inhaling by remember { mutableStateOf(true) }
    var finished by remember { mutableStateOf(false) }
    val total = 3

    LaunchedEffect(Unit) {
        repeat(total) { i ->
            breath = i + 1
            inhaling = true
            scale.animateTo(1.15f, tween(4_000, easing = FastOutSlowInEasing))
            inhaling = false
            scale.animateTo(0.7f, tween(4_000, easing = FastOutSlowInEasing))
        }
        finished = true
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(palette.background.copy(alpha = 0.97f))
            // Taps do not reach the screen underneath.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.widthIn(max = 460.dp).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(strings.breatheTitle, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = PlayKeyColors.Sky)
            Box(Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                // A soft halo that breathes with Bip.
                val halo = PlayKeyColors.Sky
                Canvas(Modifier.fillMaxSize().graphicsLayer { scaleX = scale.value; scaleY = scale.value }) {
                    drawCircle(halo.copy(alpha = 0.12f))
                    drawCircle(halo.copy(alpha = 0.18f), radius = size.minDimension * 0.38f)
                }
                Mascot(
                    avatar,
                    if (finished) Mood.HAPPY else Mood.IDLE,
                    size = 140.dp,
                    animate = false,
                    description = strings.mascotName,
                    modifier = Modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value },
                )
            }
            Text(
                if (finished) strings.breatheEnd else if (inhaling) strings.breatheIn else strings.breatheOut,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = palette.ink,
            )
            if (!finished) Subtitle(strings.breatheCount(breath, total))
            BigButton(strings.breatheDone, onClick = onDone, color = PlayKeyColors.Sky)
        }
    }
}

// ------------------------------------------------------------------------------------------ Diplomas

/** The diplomas section of the album: one card per skill at level 5. */
@Composable
fun DiplomasSection(controller: AppController) {
    val strings = controller.strings
    val diplomas = controller.diplomas()
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ScrollIcon(26.dp)
            Text(" ${strings.diplomasTitle}", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = PlayKeyColors.Purple)
        }
        if (diplomas.isEmpty()) {
            Subtitle(strings.diplomasEmpty)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                diplomas.forEach { diploma ->
                    Chunky(
                        color = Color(0xFFFFF6E0),
                        borderColor = Color(0xFFD9A93A),
                        onClick = { controller.openDiploma(diploma.skill) },
                        corner = 16.dp,
                        depth = 4.dp,
                        fillWidth = false,
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            ScrollIcon(22.dp)
                            Text(" ${strings.skillName(diploma.skill)}", fontWeight = FontWeight.ExtraBold, color = Color(0xFF6B4A12))
                        }
                    }
                }
            }
        }
    }
}

/** A diploma worth printing: ornate border, the child's name, the skill, the date and a seal. */
@Composable
fun DiplomaScreen(controller: AppController, skill: Skill) {
    val strings = controller.strings
    val data = controller.data
    val child = data.child
    val diploma = controller.diplomas().firstOrNull { it.skill == skill }
    val avatar = (child?.avatar ?: Avatar()).copy(hat = Hat.CROWN)
    val ink = Color(0xFF4A3410)
    val gold = Color(0xFFD9A93A)
    ScreenColumn(maxWidth = 620.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = controller::openStickers) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = palette.ink)
            }
            Title(strings.diplomasTitle, Modifier.weight(1f))
        }
        Box(Modifier.fillMaxWidth().popIn(skill)) {
            Canvas(Modifier.matchParentSize()) {
                drawRoundRect(Color(0xFFFFF8E7), cornerRadius = CornerRadius(28.dp.toPx()))
                val inset = 10.dp.toPx()
                drawRoundRect(
                    gold, topLeft = Offset(inset, inset), size = Size(size.width - 2 * inset, size.height - 2 * inset),
                    cornerRadius = CornerRadius(20.dp.toPx()), style = Stroke(4.dp.toPx()),
                )
                val inner = 18.dp.toPx()
                drawRoundRect(
                    gold.copy(alpha = 0.6f), topLeft = Offset(inner, inner), size = Size(size.width - 2 * inner, size.height - 2 * inner),
                    cornerRadius = CornerRadius(14.dp.toPx()), style = Stroke(1.5.dp.toPx()),
                )
                listOf(Offset(inner, inner), Offset(size.width - inner, inner), Offset(inner, size.height - inner), Offset(size.width - inner, size.height - inner))
                    .forEach { drawStar(it, 12.dp.toPx(), gold) }
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 34.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Mascot(avatar, Mood.PARTY, size = 110.dp, description = strings.mascotName)
                Text(strings.diplomaHeading, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 38.sp, letterSpacing = 6.sp, color = ink)
                Text(strings.diplomaAwardedTo, fontFamily = FontFamily.Serif, fontSize = 16.sp, color = ink.copy(alpha = 0.75f))
                Text(child?.name.orEmpty(), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 34.sp, color = PlayKeyColors.Purple, textAlign = TextAlign.Center)
                Text(
                    strings.diplomaFor(strings.skillName(skill), strings.gradeName(diploma?.grade ?: child?.grade ?: 1)),
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    color = ink,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Column(Modifier.weight(1f)) {
                        diploma?.wonAtMillis?.let {
                            Text(strings.dateLong(InsightsAnalyzer().dayOf(it)), fontFamily = FontFamily.Serif, fontSize = 14.sp, color = ink)
                        }
                        Text(strings.diplomaSigned, fontFamily = FontFamily.Serif, fontSize = 14.sp, color = ink.copy(alpha = 0.75f))
                    }
                    Seal(64.dp)
                }
            }
        }
    }
}

/** A golden seal with a star. */
@Composable
private fun Seal(size: Dp) {
    Canvas(Modifier.size(size).semantics { contentDescription = "" }) {
        val c = Offset(this.size.width / 2, this.size.height / 2)
        val r = this.size.minDimension / 2
        // Ribbon tails.
        listOf(-1f, 1f).forEach { side ->
            drawPath(
                Path().apply {
                    moveTo(c.x + side * r * 0.2f, c.y)
                    lineTo(c.x + side * r * 0.65f, c.y + r * 1.0f)
                    lineTo(c.x + side * r * 0.35f, c.y + r * 0.85f)
                    lineTo(c.x + side * r * 0.1f, c.y + r * 1.0f)
                    close()
                },
                PlayKeyColors.Red,
            )
        }
        drawCircle(Color(0xFFD9A93A), radius = r * 0.78f, center = c)
        drawCircle(Color(0xFFF3CF6B), radius = r * 0.62f, center = c)
        drawStar(c, r * 0.45f, Color.White)
    }
}

/** A rolled diploma. */
@Composable
fun ScrollIcon(size: Dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(Color(0xFFFFF1C9), topLeft = Offset(w * 0.1f, h * 0.22f), size = Size(w * 0.8f, h * 0.56f), cornerRadius = CornerRadius(w * 0.08f))
        drawRoundRect(Color(0xFFD9A93A), topLeft = Offset(w * 0.04f, h * 0.18f), size = Size(w * 0.14f, h * 0.64f), cornerRadius = CornerRadius(w * 0.07f))
        drawRoundRect(Color(0xFFD9A93A), topLeft = Offset(w * 0.82f, h * 0.18f), size = Size(w * 0.14f, h * 0.64f), cornerRadius = CornerRadius(w * 0.07f))
        drawLine(Color(0xFFB98A2A), Offset(w * 0.28f, h * 0.4f), Offset(w * 0.72f, h * 0.4f), h * 0.05f)
        drawLine(Color(0xFFB98A2A), Offset(w * 0.28f, h * 0.55f), Offset(w * 0.62f, h * 0.55f), h * 0.05f)
        drawCircle(PlayKeyColors.Red, radius = w * 0.09f, center = Offset(w * 0.66f, h * 0.7f))
    }
}

/** Small home card that opens the lightning round. */
@Composable
fun LightningCard(controller: AppController) {
    val strings = controller.strings
    SectionCard(color = PlayKeyColors.Orange) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BoltIcon(30.dp, Color.White)
            Column(Modifier.weight(1f)) {
                Text(strings.lightningTitle, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                val best = controller.data.lightning.best
                if (best > 0) Text(strings.lightningBest(best), color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }
            Chunky(color = Color.White, onClick = controller::openLightning, corner = 18.dp, depth = 4.dp, fillWidth = false) {
                Text(
                    strings.lightningStart,
                    color = PlayKeyColors.Orange,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}
