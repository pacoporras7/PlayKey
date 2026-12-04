package dev.playkey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.ParentPin
import dev.playkey.model.ParentLock

/** Enter or create the 4-digit parent PIN. */
@Composable
fun PinScreen(controller: AppController, purpose: PinPurpose) {
    val strings = controller.strings
    var digits by remember(purpose) { mutableStateOf("") }
    var firstPin by remember(purpose) { mutableStateOf<String?>(null) }
    var message by remember(purpose) { mutableStateOf<String?>(null) }
    var shake by remember(purpose) { mutableIntStateOf(0) }
    var forgot by remember(purpose) { mutableStateOf<ParentPin.AdultQuestion?>(null) }
    var solved by remember(purpose) { mutableIntStateOf(0) }

    fun fail(text: String) {
        message = text
        digits = ""
        shake++
    }

    fun onComplete(pin: String) {
        when (purpose) {
            PinPurpose.ENTER -> when (val result = controller.enterPin(pin)) {
                ParentPin.Check.Correct -> Unit
                is ParentPin.Check.Wrong -> fail(strings.pinWrong(result.triesLeft))
                is ParentPin.Check.Blocked -> fail(strings.pinBlocked(((result.untilMillis - controller.now()) / 1000).toInt().coerceAtLeast(1)))
            }
            PinPurpose.CREATE, PinPurpose.RECREATE -> {
                val first = firstPin
                if (first == null) {
                    firstPin = pin
                    digits = ""
                    message = null
                } else if (first == pin) {
                    controller.createPin(pin)
                } else {
                    firstPin = null
                    fail(strings.pinMismatch)
                }
            }
        }
    }

    ScreenColumn(maxWidth = 460.dp) {
        Icon(Icons.Default.Lock, contentDescription = null, tint = PlayKeyColors.Indigo, modifier = Modifier.padding(top = 16.dp).size(48.dp))
        val question = forgot
        if (question != null) {
            Title(strings.pinForgot)
            Subtitle(strings.pinForgotBody(ParentPin.ADULT_QUESTIONS))
            Pill(strings.pinForgotStep(solved + 1, ParentPin.ADULT_QUESTIONS), PlayKeyColors.Indigo)
            Text(strings.pinForgotQuestion(question.a, question.b), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            PinField(digits.ifEmpty { "?" })
            message?.let { Text(it, color = palette.wrong, fontWeight = FontWeight.Bold) }
            KeyPad(
                onDigit = { if (digits.length < 4) digits += it },
                onDelete = { digits = digits.dropLast(1) },
                deleteDescription = strings.back,
            )
            BigButton(strings.check, onClick = {
                if (digits.toIntOrNull() == question.answer) {
                    solved++
                    if (solved >= ParentPin.ADULT_QUESTIONS) {
                        controller.resetPin()
                    } else {
                        forgot = ParentPin.adultQuestion()
                        digits = ""
                        message = null
                    }
                } else {
                    // A wrong answer starts again with new numbers.
                    solved = 0
                    forgot = ParentPin.adultQuestion()
                    fail(strings.pinForgotWrong)
                }
            }, enabled = digits.isNotEmpty())
            TextButton(onClick = { forgot = null; solved = 0; digits = ""; message = null }) { Text(strings.back) }
            return@ScreenColumn
        }

        Title(
            when {
                purpose == PinPurpose.ENTER -> strings.pinEnterTitle
                purpose == PinPurpose.RECREATE && firstPin == null -> strings.pinResetTitle
                firstPin == null -> strings.pinCreateTitle
                else -> strings.pinRepeat
            },
        )
        Subtitle(
            when (purpose) {
                PinPurpose.ENTER -> strings.pinEnterBody
                PinPurpose.RECREATE -> strings.pinResetBody
                PinPurpose.CREATE -> strings.pinCreateBody
            },
        )
        PinDots(digits.length, Modifier.shakeOn(shake))
        message?.let { Text(it, color = palette.wrong, fontWeight = FontWeight.Bold) }
        KeyPad(
            onDigit = {
                if (digits.length < ParentLock.PIN_LENGTH) {
                    digits += it
                    if (digits.length == ParentLock.PIN_LENGTH) onComplete(digits)
                }
            },
            onDelete = { digits = digits.dropLast(1) },
            deleteDescription = strings.back,
        )
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = {
                if (purpose == PinPurpose.CREATE && controller.family.parentLock.hasPin) controller.returnToParentArea() else controller.goHome()
            }) { Text(strings.back) }
            when {
                purpose == PinPurpose.ENTER -> TextButton(onClick = {
                    forgot = ParentPin.adultQuestion()
                    digits = ""
                    message = null
                }) { Text(strings.pinForgot) }
                !controller.family.parentLock.hasPin -> TextButton(onClick = controller::skipPin) { Text(strings.pinSkip) }
            }
        }
    }
}

/** Four circles that fill in as the PIN is typed. Never shows the digits. */
@Composable
private fun PinDots(filled: Int, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().semantics { contentDescription = "$filled / ${ParentLock.PIN_LENGTH}" },
        horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
    ) {
        repeat(ParentLock.PIN_LENGTH) { index ->
            Box(
                Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (index < filled) PlayKeyColors.Indigo else palette.surface)
                    .border(2.dp, PlayKeyColors.Indigo, CircleShape),
            )
        }
    }
}

@Composable
private fun PinField(text: String) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(text, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = PlayKeyColors.Indigo)
    }
}
