package dev.playkey.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.DailyMissions
import dev.playkey.engine.FamilyGoals
import dev.playkey.engine.PracticeCoordinator
import dev.playkey.model.Subject
import kotlin.math.roundToInt

/** The child's home: Bip, the lock status and a path of challenges. */
@Composable
fun HomeScreen(controller: AppController) {
    val strings = controller.strings
    val data = controller.data
    // The clock ticks every second, but these only change (and recompose the screen) when
    // their value flips, so the rest of the home screen is not rebuilt every second.
    val now = rememberNow(controller)
    val locked by remember(controller) { derivedStateOf { controller.isLocked(now.value) } }
    val bedtime by remember(controller) { derivedStateOf { controller.isBedtime(now.value) } }
    val school by remember(controller) { derivedStateOf { !bedtime && controller.isSchoolTime(now.value) } }
    val avatar = controller.avatar
    val streak = remember(data) { controller.streakDays() }
    val bossReady = remember(data) { controller.bossReady() }
    val resting = bedtime || school
    var breathing by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
    AdaptiveColumns(
        header = {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Title(strings.hello(data.child?.name.orEmpty()))
                    Subtitle(strings.tagline)
                }
                RoundAction(Icons.Default.Lock, strings.parentArea, onClick = controller::openParentArea)
            }
            // First the child's progress, then the places to visit, all the same size and in one grid.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StatChip({ StarIcon(size = 20.dp) }, controller.stars().toString(), description = strings.starsCount(controller.stars()))
                StatChip({ FlameIcon(size = 20.dp) }, strings.streakDays(streak))
                if (controller.shields() > 0) {
                    StatChip({ ShieldIcon(size = 20.dp) }, controller.shields().toString(), description = strings.shieldCount(controller.shields()))
                }
            }
            val actions = buildList {
                add(HomeAction(Icons.Default.Place, strings.adventureButton, PlayKeyColors.Red, controller::openAdventure))
                add(HomeAction(Icons.Default.Home, strings.islandButton, PlayKeyColors.Green, controller::openIsland))
                add(HomeAction(Icons.Default.Face, strings.avatarButton, PlayKeyColors.Pink, controller::openAvatar))
                add(HomeAction(Icons.Default.Star, strings.albumButton, PlayKeyColors.Orange, controller::openStickers))
                add(HomeAction(Icons.Default.FavoriteBorder, strings.breatheButton, PlayKeyColors.Sky) { breathing = true })
                if (controller.family.children.size > 1) {
                    add(HomeAction(Icons.Default.Person, strings.switchChild, PlayKeyColors.Purple, controller::openChildPicker))
                }
            }
            actions.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { action -> ActionTile(action, Modifier.weight(1f)) }
                    repeat(4 - row.size) { Box(Modifier.weight(1f)) }
                }
            }
        },
        first = {
            if (bedtime) {
                MascotSays(
                    avatar = avatar,
                    mood = Mood.SLEEP,
                    text = strings.goodNight,
                    size = 96.dp,
                    description = strings.sleepingTitle(controller.buddyName),
                )
                SleepCard(controller)
            } else if (school) {
                MascotSays(
                    avatar = avatar,
                    mood = Mood.IDLE,
                    text = strings.schoolBubble,
                    size = 96.dp,
                    description = strings.schoolTitle,
                )
                SchoolCard(controller)
            } else {
                MascotSays(
                    avatar = avatar,
                    mood = if (locked) Mood.IDLE else Mood.HAPPY,
                    text = strings.homeBubble(locked, streak),
                    size = 96.dp,
                    description = strings.mascotName(controller.buddyName),
                )
                LockCard(controller, locked) { now.value }
                DailyChallengeCard(controller)
                if (bossReady) WeeklyBossCard(controller)
            }
            MissionsCard(controller)
            if (!resting) LightningCard(controller)
            if (data.goals.isNotEmpty()) GoalsCard(controller)
        },
        second = {
            Text(strings.mapTitle, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            // While Bip sleeps the path rests too: dimmed, and challenges wait until the morning.
            Column(Modifier.alpha(if (resting) 0.4f else 1f)) { SubjectPath(controller) }
            SectionCard { ComingSoonSubjects(controller.strings) }
        },
    )
    if (breathing) BreathingOverlay(controller) { breathing = false }
    }
}

@Composable
private fun SleepCard(controller: AppController) {
    val strings = controller.strings
    SectionCard(color = if (palette.isDark) Color(0xFF2A2F5E) else Color(0xFF3B3F7A)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MoonIcon(34.dp)
            Text(strings.sleepingTitle(controller.buddyName), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text(strings.sleepingBody(controller.data.settings.bedtime.endHour), color = Color.White.copy(alpha = 0.85f))
    }
}

@Composable
private fun SchoolCard(controller: AppController) {
    val strings = controller.strings
    SectionCard(color = PlayKeyColors.Sky) {
        Text(strings.schoolTitle, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
        Text(strings.schoolBody(controller.data.settings.schoolTime.endHour), color = Color.White.copy(alpha = 0.9f))
    }
}

/** Today's three missions with their progress. */
@Composable
private fun MissionsCard(controller: AppController) {
    val strings = controller.strings
    val missions = remember(controller.data) { controller.missions() }
    val allDone = missions.all { it.done }
    SectionCard {
        CardTitle(strings.missionsTitle, color = PlayKeyColors.Orange)
        missions.forEachIndexed { index, item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.semantics(mergeDescendants = true) {},
            ) {
                MissionCheck(item.done, Modifier.size(28.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        strings.missionText(item.mission),
                        fontWeight = FontWeight.Bold,
                        color = if (item.done) palette.muted else palette.ink,
                    )
                    AnimatedMeter(item.fraction, if (item.done) palette.correct else PlayKeyColors.Orange, height = 8.dp)
                }
                Text("${item.progress}/${item.mission.target}", fontWeight = FontWeight.ExtraBold, color = palette.muted, fontSize = 14.sp)
            }
        }
        Text(
            if (allDone) strings.missionsAllDone else strings.missionsHint(DailyMissions.STARS_PER_MISSION, DailyMissions.ALL_DONE_STARS),
            fontSize = 13.sp,
            color = if (allDone) palette.correct else palette.muted,
            fontWeight = if (allDone) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

/** Real rewards agreed with the family, and how close the child is. */
@Composable
private fun GoalsCard(controller: AppController) {
    val strings = controller.strings
    val data = controller.data
    SectionCard {
        CardTitle(strings.goalsTitle, color = PlayKeyColors.Pink)
        data.goals.forEach { goal ->
            val progress = FamilyGoals.progress(goal, data)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(goal.title, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    StarIcon(size = 16.dp)
                    Text(" ${strings.goalProgress(progress, goal.stars)}", fontSize = 13.sp, color = palette.muted, fontWeight = FontWeight.Bold)
                }
                AnimatedMeter(progress.toFloat() / goal.stars, if (goal.isReached) palette.correct else PlayKeyColors.Pink, height = 10.dp)
                if (goal.isRequested) {
                    Text(strings.goalRequested, color = palette.correct, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                } else if (goal.isReached) {
                    Text(strings.goalReached, color = palette.correct, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    BigButton(strings.goalWantIt, onClick = { controller.requestGoal(goal.id) }, color = PlayKeyColors.Pink)
                }
            }
        }
    }
}

@Composable
private fun MissionCheck(done: Boolean, modifier: Modifier = Modifier) {
    val ring = palette.muted.copy(alpha = 0.4f)
    val fill = palette.correct
    Canvas(modifier) {
        if (done) {
            drawCircle(fill)
            val path = Path().apply {
                moveTo(size.width * 0.28f, size.height * 0.52f)
                lineTo(size.width * 0.44f, size.height * 0.68f)
                lineTo(size.width * 0.73f, size.height * 0.36f)
            }
            drawPath(path, Color.White, style = Stroke(size.width * 0.12f, cap = StrokeCap.Round))
        } else {
            drawCircle(ring, style = Stroke(size.width * 0.1f))
        }
    }
}

@Composable
private fun MoonIcon(size: androidx.compose.ui.unit.Dp) {
    val back = if (palette.isDark) Color(0xFF2A2F5E) else Color(0xFF3B3F7A)
    Canvas(Modifier.size(size)) {
        drawCircle(PlayKeyColors.Yellow, radius = this.size.minDimension * 0.42f)
        drawCircle(back, radius = this.size.minDimension * 0.36f, center = Offset(this.size.width * 0.68f, this.size.height * 0.36f))
    }
}

@Composable
private fun LockCard(controller: AppController, locked: Boolean, now: () -> Long) {
    val strings = controller.strings
    val data = controller.data
    val color = if (locked) (if (palette.isDark) Color(0xFF3A3760) else PlayKeyColors.Ink) else PlayKeyColors.Green
    SectionCard(color = color) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (locked) Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
            Text(
                if (locked) strings.lockedTitle else strings.unlockedTitle,
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
        }
        if (locked) {
            Text(strings.lockedBody, color = Color.White.copy(alpha = 0.85f))
        } else {
            Text(strings.unlockedBody, color = Color.White.copy(alpha = 0.9f))
            val left = controller.playTimeLeft(now())
            Text(formatCountdown(left), color = Color.White, fontSize = 46.sp, fontWeight = FontWeight.ExtraBold)
            if (left in 1..LOW_TIME_MILLIS) {
                Text(strings.timeAlmostOver, color = PlayKeyColors.Yellow, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            }
            if (controller.timeRunsOnlyWhilePlaying()) {
                Text(strings.timeOnlyWhilePlaying, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }
        }
        val earned = controller.minutesEarnedToday()
        AnimatedMeter(earned.toFloat() / data.settings.dailyCapMinutes.coerceAtLeast(1), PlayKeyColors.Yellow, height = 10.dp)
        Text(strings.earnedToday(earned, data.settings.dailyCapMinutes), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
    }
}

/**
 * The challenges as stops on a winding path. Each stop shows the subject's level on the
 * difficulty ladder; the suggested one bounces and says "start here".
 */
@Composable
private fun ColumnScope.SubjectPath(controller: AppController) {
    val strings = controller.strings
    val subjects = Subject.entries.filter { it in controller.data.settings.enabledSubjects }
    val suggested = controller.suggestedSubject()
    val rowHeight = 168.dp
    val pathColor = palette.muted.copy(alpha = 0.45f)
    BoxWithConstraints(Modifier.fillMaxWidth().height(rowHeight * subjects.size)) {
        val width = maxWidth
        Canvas(Modifier.fillMaxSize()) {
            val path = Path()
            subjects.indices.forEach { i ->
                val x = size.width * if (i % 2 == 0) 0.28f else 0.72f
                val y = rowHeight.toPx() * (i + 0.42f)
                if (i == 0) {
                    path.moveTo(x, y)
                } else {
                    val px = size.width * if ((i - 1) % 2 == 0) 0.28f else 0.72f
                    val py = rowHeight.toPx() * (i - 1 + 0.42f)
                    path.cubicTo(px, py + rowHeight.toPx() * 0.6f, x, y - rowHeight.toPx() * 0.6f, x, y)
                }
            }
            drawPath(
                path,
                pathColor,
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 26f))),
            )
        }
        subjects.forEachIndexed { i, subject ->
            val centerX = width * if (i % 2 == 0) 0.28f else 0.72f
            val nodeWidth = 170.dp
            Box(
                Modifier
                    .offset(x = centerX - nodeWidth / 2, y = rowHeight * i)
                    .width(nodeWidth),
                contentAlignment = Alignment.TopCenter,
            ) {
                PathStop(controller, subject, suggested == subject, strings.startHere)
            }
        }
    }
}

@Composable
private fun PathStop(controller: AppController, subject: Subject, suggested: Boolean, startHere: String) {
    val strings = controller.strings
    val color = PlayKeyColors.forSubject(subject)
    val level = controller.subjectLevel(subject)
    val shownLevel = level.roundToInt().coerceIn(1, 5)
    val transition = rememberInfiniteTransition()
    val pulse by transition.animateFloat(1f, if (suggested) 1.07f else 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse))
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(112.dp)) {
            // Progress ring: how far up the ladder this subject is.
            val track = palette.muted.copy(alpha = 0.18f)
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 8.dp.toPx()
                drawCircle(track, radius = size.minDimension / 2 - stroke / 2, style = Stroke(stroke))
                drawArc(
                    PlayKeyColors.Yellow, -90f, 360f * (level / 5.0).toFloat(), useCenter = false,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            Chunky(
                color = color,
                onClick = { controller.startPractice(subject) },
                corner = 46.dp,
                depth = 6.dp,
                fillHeight = true,
                modifier = Modifier
                    .size(92.dp)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                    }
                    .semantics { contentDescription = strings.subjectNodeDescription(strings.subjectName(subject), shownLevel) },
            ) {
                SubjectArt(subject, Modifier.size(46.dp).padding(top = 2.dp))
            }
        }
        Text(strings.subjectName(subject), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, textAlign = TextAlign.Center)
        if (suggested) Pill(startHere, color) else LevelStars(shownLevel, size = 14.dp)
    }
}

@Composable
private fun RoundAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Chunky(
        color = palette.surface,
        borderColor = palette.surfaceAlt,
        onClick = onClick,
        corner = 26.dp,
        depth = 4.dp,
        fillWidth = false,
        modifier = Modifier.semantics { contentDescription = label },
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = PlayKeyColors.Indigo, modifier = Modifier.size(20.dp))
            Text(" $label", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.ink)
        }
    }
}

private class HomeAction(val icon: ImageVector, val label: String, val color: Color, val onClick: () -> Unit)

/** A square-ish tile with a big icon and its name underneath. Every tile has the same size. */
@Composable
private fun ActionTile(action: HomeAction, modifier: Modifier = Modifier) {
    Chunky(color = action.color, onClick = action.onClick, corner = 18.dp, depth = 4.dp, role = Role.Button, modifier = modifier) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(action.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            Text(
                action.label,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
}

/** Under two minutes of play time left, the child gets a warning. */
private const val LOW_TIME_MILLIS = 2 * PracticeCoordinator.MINUTE_MILLIS
