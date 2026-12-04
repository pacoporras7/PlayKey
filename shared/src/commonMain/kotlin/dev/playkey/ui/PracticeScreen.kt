package dev.playkey.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.content.Lessons
import dev.playkey.engine.Feedback
import dev.playkey.engine.PracticeState
import dev.playkey.engine.QuestionSource
import dev.playkey.i18n.Strings
import dev.playkey.model.AnswerFormat
import dev.playkey.model.Avatar
import dev.playkey.model.Difficulty

/** One question at a time, with instant feedback, Bip's reactions and an optional hint. */
@Composable
fun PracticeScreen(controller: AppController, state: PracticeState) {
    val strings = controller.strings
    val exercise = state.exercise
    val color = PlayKeyColors.forSubject(state.subject)
    val feedback = state.feedback
    var typed by remember(state.index) { mutableStateOf("") }
    var showHint by remember(state.index) { mutableStateOf(false) }
    var breathing by remember { mutableStateOf(false) }
    val lesson = state.fix?.takeIf { state.showLesson }?.let { Lessons.forMistake(it.kind, controller.data.language) }
    val avatar = controller.data.child?.avatar ?: Avatar()
    val level = controller.data.skillState(exercise.skill).level

    Box(Modifier.fillMaxSize()) {
        AdaptiveColumns(
            header = {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        strings.questionOf(state.index + 1, state.total),
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.muted,
                    )
                    TextButton(onClick = controller::goHome) { Text(strings.quit, fontWeight = FontWeight.Bold) }
                }
                AnimatedMeter((state.index + if (feedback != null) 1 else 0).toFloat() / state.total, color)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (state.boss) Pill(strings.bossTitle, PlayKeyColors.Purple)
                    when (state.source) {
                        QuestionSource.REVIEW -> if (!state.boss) Pill(strings.reviewBadge, PlayKeyColors.Orange)
                        QuestionSource.TARGETED -> Pill(strings.targetedBadge, PlayKeyColors.Orange)
                        QuestionSource.SECOND_CHANCE -> Pill(strings.secondChanceBadge, PlayKeyColors.Sky)
                        QuestionSource.NEW -> Unit
                    }
                    Pill(strings.skillName(exercise.skill), color)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Pill(strings.levelOf(level, Difficulty.MAX), PlayKeyColors.Purple)
                        LevelStars(level, size = 14.dp)
                    }
                }
            },
            first = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MascotSays(
                        avatar = avatar,
                        mood = when {
                            feedback == null -> Mood.IDLE
                            feedback.levelUp != null || feedback.secondChanceWon -> Mood.PARTY
                            feedback.correct -> Mood.HAPPY
                            else -> Mood.CHEER
                        },
                        text = mascotLine(strings, state.index, feedback),
                        size = 76.dp,
                        description = strings.mascotName,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (lesson != null) {
                    LessonCard(controller, lesson, questions = state.targetedLeft + 1, color = color)
                } else {
                    QuestionCard(controller, state, showHint, onShowHint = { showHint = true })
                }
            },
            second = {
                if (lesson == null) {
                    if (state.canUseHelp) {
                        Chunky(
                            color = palette.surface,
                            borderColor = PlayKeyColors.Sky.copy(alpha = 0.6f),
                            onClick = controller::useHelp,
                            corner = 20.dp,
                            depth = 4.dp,
                            fillWidth = false,
                        ) {
                            Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                ShieldIcon(size = 18.dp)
                                Text(" ${strings.helpButton}", fontWeight = FontWeight.ExtraBold, color = PlayKeyColors.Sky)
                            }
                        }
                    }
                    Answers(controller, state, color, typed, onTyped = { typed = it })
                    AnimatedVisibility(visible = feedback != null, enter = fadeIn() + expandVertically()) {
                        if (feedback != null) FeedbackCard(controller, state, feedback, onBreathe = { breathing = true })
                    }
                }
            },
        )
        val celebrate = feedback?.let { it.correct } == true
        ConfettiBurst(if (celebrate) state.index + 1 else 0, pieces = if (feedback?.levelUp != null) 120 else 60)
        if (breathing) BreathingOverlay(controller) { breathing = false }
    }
}

private fun mascotLine(strings: Strings, index: Int, feedback: Feedback?): String = when {
    feedback == null -> strings.mascotThinking[index % strings.mascotThinking.size]
    feedback.levelUp != null -> strings.levelUpFeedback(feedback.levelUp)
    feedback.secondChanceWon -> strings.secondChanceWonFeedback
    feedback.correct -> strings.mascotCheers[index % strings.mascotCheers.size]
    else -> strings.mascotEncourage[index % strings.mascotEncourage.size]
}

@Composable
private fun QuestionCard(controller: AppController, state: PracticeState, showHint: Boolean, onShowHint: () -> Unit) {
    val strings = controller.strings
    val exercise = state.exercise
    if (controller.canReadAloud) {
        // Read each new question aloud when the parent turned that on, and stop when leaving it.
        LaunchedEffect(state.index) { if (controller.appearance.readAloud || exercise.spoken != null) controller.readAloud(exercise) }
        DisposableEffect(state.index) { onDispose { controller.stopReading() } }
    }
    SectionCard(Modifier.popIn(state.index)) {
        if (controller.canReadAloud) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                SpeakerButton(strings.readAloudButton) { controller.readAloud(exercise) }
            }
        }
        // A reading question is a text, a blank line and the question: the text goes in its own box.
        val passage = exercise.prompt.substringBeforeLast("\n\n", "").takeIf { it.isNotBlank() }
        val question = if (passage != null) exercise.prompt.substringAfterLast("\n\n") else exercise.prompt
        if (passage != null) {
            Text(
                passage,
                fontSize = 18.sp,
                lineHeight = 27.sp,
                color = palette.ink,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(palette.surfaceAlt).padding(14.dp),
            )
        }
        Box(Modifier.fillMaxWidth().heightIn(min = if (passage != null) 0.dp else 120.dp), contentAlignment = Alignment.Center) {
            Text(
                question,
                fontSize = if (question.length > 40) 23.sp else 38.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = if (question.length > 40) 30.sp else 46.sp,
                color = palette.ink,
            )
        }
        if (exercise.spoken != null && controller.canReadAloud) {
            BigButton(strings.listenAgain, onClick = { controller.readAloud(exercise) }, color = PlayKeyColors.Sky)
        }
        val hint = exercise.hint
        if (hint != null && state.feedback == null) {
            if (showHint) {
                Text(hint, color = palette.muted, fontSize = 15.sp)
            } else {
                TextButton(onClick = onShowHint) { Text(strings.hint, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun Answers(controller: AppController, state: PracticeState, color: Color, typed: String, onTyped: (String) -> Unit) {
    val strings = controller.strings
    val exercise = state.exercise
    val feedback = state.feedback
    val shake = if (feedback != null && !feedback.correct) state.index + 1 else 0
    when (val format = exercise.format) {
        is AnswerFormat.MultipleChoice -> androidx.compose.foundation.layout.Column(
            Modifier.shakeOn(shake),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            format.options.filterNot { it in state.hidden }.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { option ->
                        OptionButton(
                            text = option,
                            color = color,
                            state = when {
                                feedback == null -> OptionState.IDLE
                                exercise.isCorrect(option) -> OptionState.CORRECT
                                option == feedback.given -> OptionState.WRONG
                                else -> OptionState.DIMMED
                            },
                            strings = strings,
                            onClick = { if (feedback == null) controller.submitAnswer(option) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) Box(Modifier.weight(1f))
                }
            }
        }

        AnswerFormat.TextInput -> {
            val (fill, ink) = when {
                feedback == null -> palette.surface to color
                feedback.correct -> palette.correct to Color.White
                else -> palette.wrong to Color.White
            }
            if (feedback != null) {
                Chunky(color = fill, depth = 4.dp, modifier = Modifier.shakeOn(shake)) {
                    Text(feedback.given, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = ink, modifier = Modifier.padding(vertical = 14.dp))
                }
            } else {
                androidx.compose.material3.OutlinedTextField(
                    value = typed,
                    onValueChange = { onTyped(it.take(30)) },
                    placeholder = { Text(strings.typeWord) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        autoCorrectEnabled = false,
                        imeAction = androidx.compose.ui.text.input.ImeAction.Done,
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { if (typed.isNotBlank()) controller.submitAnswer(typed) }),
                    modifier = Modifier.fillMaxWidth(),
                )
                BigButton(strings.check, onClick = { controller.submitAnswer(typed) }, color = color, enabled = typed.isNotBlank())
            }
        }

        AnswerFormat.NumberInput -> {
            val shown = if (feedback != null) feedback.given else typed
            val (fill, ink) = when {
                feedback == null -> palette.surface to color
                feedback.correct -> palette.correct to Color.White
                else -> palette.wrong to Color.White
            }
            Chunky(color = fill, borderColor = color.copy(alpha = 0.5f), depth = 4.dp, modifier = Modifier.shakeOn(shake)) {
                Text(
                    shown.ifEmpty { strings.typeAnswer },
                    fontSize = if (shown.isEmpty()) 17.sp else 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (shown.isEmpty()) palette.muted else ink,
                    modifier = Modifier.padding(vertical = 14.dp),
                )
            }
            if (feedback == null) {
                KeyPad(
                    onDigit = { if (typed.length < 9) onTyped(typed + it) },
                    onDelete = { onTyped(typed.dropLast(1)) },
                    color = color,
                )
                BigButton(strings.check, onClick = { controller.submitAnswer(typed) }, color = color, enabled = typed.isNotEmpty())
            }
        }
    }
}

private fun feedbackLines(strings: Strings, state: PracticeState, feedback: Feedback): List<String> = buildList {
    add(if (feedback.correct) strings.correctTitles[state.index % strings.correctTitles.size] else strings.wrongTitle)
    feedback.levelUp?.let { add(strings.levelUpFeedback(it)) }
    if (feedback.secondChanceWon) add(strings.secondChanceWonFeedback)
    if (feedback.helped && feedback.correct) add(strings.helpedFeedback)
    feedback.fixedMistake?.let { add(strings.fixedFeedback(strings.mistakeName(it))) }
    if (feedback.recovered) add(strings.recoveredFeedback)
    if (!feedback.correct) add(strings.correctAnswerWas(state.exercise.answer))
    if (feedback.willRetry) add(strings.willRetryFeedback)
}

@Composable
private fun FeedbackCard(controller: AppController, state: PracticeState, feedback: Feedback, onBreathe: () -> Unit) {
    val strings = controller.strings
    val color = if (feedback.correct) palette.correct else palette.wrong
    val lines = feedbackLines(strings, state, feedback)
    SectionCard(color = color, modifier = Modifier.popIn(state.index)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                if (feedback.correct) Icons.Default.Check else Icons.Default.Close,
                contentDescription = if (feedback.correct) strings.correctLabel else strings.wrongLabel,
                tint = Color.White,
                modifier = Modifier.size(32.dp),
            )
            Text(lines.first(), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        }
        lines.drop(1).forEach { line ->
            Text(line, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        if (!feedback.correct) {
            state.exercise.hint?.let { Text(it, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp) }
        }
        // Two misses in a row: Bip offers a calm moment before going on.
        if (!feedback.correct && state.missStreak >= 2) {
            Text(strings.breatheOffer, color = Color.White, fontWeight = FontWeight.Bold)
            Chunky(color = Color.White, onClick = onBreathe, corner = 18.dp, depth = 4.dp) {
                Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = PlayKeyColors.Sky)
                    Text(" ${strings.breatheTitle}", color = PlayKeyColors.Sky, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                }
            }
        }
        BigButton(
            if (state.isLast) strings.seeResults else strings.nextQuestion,
            onClick = controller::continuePractice,
            color = PlayKeyColors.shade(color, 0.45f),
        )
    }
}

private enum class OptionState { IDLE, CORRECT, WRONG, DIMMED }

@Composable
private fun OptionButton(
    text: String,
    color: Color,
    state: OptionState,
    strings: Strings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (background, content) = when (state) {
        OptionState.IDLE -> palette.surface to color
        OptionState.CORRECT -> palette.correct to Color.White
        OptionState.WRONG -> palette.wrong to Color.White
        OptionState.DIMMED -> palette.surface.copy(alpha = 0.6f) to color.copy(alpha = 0.4f)
    }
    val status = when (state) {
        OptionState.CORRECT -> strings.correctLabel
        OptionState.WRONG -> strings.wrongLabel
        else -> null
    }
    Chunky(
        color = background,
        borderColor = if (state == OptionState.IDLE) color.copy(alpha = 0.55f) else null,
        onClick = onClick,
        corner = 22.dp,
        depth = 6.dp,
        modifier = modifier.semantics { if (status != null) stateDescription = status },
    ) {
        Row(
            Modifier.heightIn(min = 74.dp).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            // An icon as well as the colour, so the result never depends on colour alone.
            when (state) {
                OptionState.CORRECT -> Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                OptionState.WRONG -> Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                else -> Unit
            }
            Text(
                text,
                fontSize = if (text.length > 14) 17.sp else 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = content,
                textAlign = TextAlign.Center,
            )
        }
    }
}
