package dev.playkey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.data.FamilyRepository
import dev.playkey.data.MemoryKeyValueStore
import dev.playkey.engine.DemoFamily
import dev.playkey.gate.InAppGate
import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppLanguage
import dev.playkey.model.Subject
import kotlinx.coroutines.delay

/** One stop of the demo: what to do, and how long to stay. */
private class DemoStep(val millis: Long, val action: suspend (AppController) -> Unit)

/**
 * A one-minute demo that drives the real app by itself, with a sample family kept only
 * in memory: home, a challenge with a right and a wrong answer, the adventure map, Bip's
 * wardrobe, stickers and medals, the island and the parent's weekly report.
 * A caption on top explains each stop. The real family is never touched.
 */
@Composable
fun DemoMode(language: AppLanguage, onExit: () -> Unit) {
    val demo = remember(language) {
        val store = MemoryKeyValueStore()
        val repository = FamilyRepository(store)
        val now = kotlin.time.Clock.System.now().toEpochMilliseconds()
        repository.save(DemoFamily.build(now, language))
        AppController(repository, InAppGate, isDemo = true)
    }
    val strings = demo.strings
    val steps = remember(demo) {
        listOf(
            DemoStep(6_500) { it.goHome() },
            DemoStep(7_000) {
                it.startPractice(Subject.MATH)
                delay(2_500)
                it.answerForDemo(right = true)
            },
            DemoStep(7_000) {
                it.continuePractice()
                delay(2_500)
                it.answerForDemo(right = false)
            },
            DemoStep(6_000) { it.openAdventure() },
            DemoStep(6_000) { it.openAvatar() },
            DemoStep(6_000) { it.openStickers() },
            DemoStep(6_000) { it.openIsland() },
            DemoStep(7_500) {
                it.openParentArea()
                it.skipPin()
            },
            DemoStep(6_000) { it.goHome() },
        )
    }
    var index by remember { mutableIntStateOf(0) }
    LaunchedEffect(demo) {
        while (index < steps.size) {
            val step = steps[index]
            val started = demo.now()
            step.action(demo)
            delay((step.millis - (demo.now() - started)).coerceAtLeast(500))
            if (index == steps.lastIndex) onExit() else index++
        }
    }

    Box(Modifier.fillMaxSize()) {
        App(demo)
        Column(
            Modifier.safeDrawingPadding().padding(12.dp).fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)).background(PlayKeyColors.Ink.copy(alpha = 0.9f)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(strings.demoLabel, color = PlayKeyColors.Yellow, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = onExit) { Text(strings.demoExit, color = Color.White, fontWeight = FontWeight.Bold) }
            }
            Text(strings.demoCaptions.getOrElse(index) { "" }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                steps.indices.forEach { i ->
                    Box(
                        Modifier.height(5.dp).width(if (i == index) 22.dp else 10.dp).clip(RoundedCornerShape(50))
                            .background(if (i <= index) PlayKeyColors.Yellow else Color.White.copy(alpha = 0.3f)),
                    )
                }
            }
        }
    }
}

/** Demo only: answers the current question, right or wrong, as a child would. */
internal fun AppController.answerForDemo(right: Boolean) {
    val state = (screen as? Screen.Practice)?.state ?: return
    if (state.showLesson) dismissLesson()
    val exercise = (screen as? Screen.Practice)?.state?.exercise ?: return
    val answer = when {
        right -> exercise.answer
        exercise.format is AnswerFormat.MultipleChoice -> (exercise.format as AnswerFormat.MultipleChoice).options.first { !exercise.isCorrect(it) }
        else -> ((exercise.answer.toIntOrNull() ?: 0) + 1).toString()
    }
    submitAnswer(answer)
}
