package dev.playkey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.content.Lesson
import dev.playkey.content.LessonStep
import dev.playkey.content.Lessons

private val CELL = 30.dp

/** The short explanation shown before practising a repeated mistake. */
@Composable
fun LessonCard(controller: AppController, lesson: Lesson, questions: Int, color: Color) {
    val strings = controller.strings
    SectionCard {
        Pill(strings.lessonHeader, PlayKeyColors.Orange)
        Text(lesson.title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 32.sp)
        lesson.steps.forEachIndexed { index, step -> LessonStepView(index + 1, step, color) }
        Text(strings.lessonPractice(questions), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    BigButton(strings.lessonStart, onClick = controller::dismissLesson, color = color)
}

@Composable
private fun LessonStepView(number: Int, step: LessonStep, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center,
        ) {
            Text(number.toString(), color = Color.White, fontWeight = FontWeight.Bold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Text(step.text, fontSize = 17.sp, lineHeight = 23.sp)
            step.grid?.let { WrittenSum(it) }
            step.example?.let { Example(it) }
        }
    }
}

/** Lines drawn in fixed columns, so units sit under units and tens under tens. */
@Composable
private fun WrittenSum(lines: List<String>) {
    val rows = lines.map { line -> Lessons.segments(line).flatMap { (text, highlighted) -> text.map { it to highlighted } } }
    val width = rows.maxOf { it.size }
    Column(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        rows.forEach { cells ->
            if (cells.isNotEmpty() && cells.all { it.first == '-' }) {
                Box(Modifier.padding(vertical = 4.dp).width(CELL * width).height(3.dp).background(PlayKeyColors.Ink))
            } else {
                Row {
                    (cells + List(width - cells.size) { ' ' to false }).forEach { (char, highlighted) ->
                        Box(Modifier.width(CELL).height(36.dp), contentAlignment = Alignment.Center) {
                            Text(
                                char.toString(),
                                fontSize = if (highlighted) 28.sp else 26.sp,
                                fontWeight = if (highlighted) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (highlighted) PlayKeyColors.Orange else PlayKeyColors.Ink,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Example(text: String) {
    val annotated = buildAnnotatedString {
        Lessons.segments(text).forEach { (part, highlighted) ->
            if (highlighted) {
                withStyle(SpanStyle(color = PlayKeyColors.Orange, fontWeight = FontWeight.ExtraBold)) { append(part) }
            } else {
                append(part)
            }
        }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(annotated, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}
