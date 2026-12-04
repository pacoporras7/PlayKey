package dev.playkey.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.model.SuggestionKind

/**
 * Where suggestions are emailed. Empty: the parent's email app opens without an address,
 * so they can choose who to send it to.
 */
const val FEEDBACK_EMAIL = ""

/** The "Ideas" tab of the parent area: parents tell us what to improve. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SuggestionsTab(controller: AppController) {
    val strings = controller.strings
    val uriHandler = LocalUriHandler.current
    var kind by remember { mutableStateOf(SuggestionKind.IDEA) }
    var text by remember { mutableStateOf("") }
    var thanked by remember { mutableStateOf(false) }

    SectionCard {
        Text(strings.suggestionsTitle, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        Subtitle(strings.suggestionsBody)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SuggestionKind.entries.forEach { option ->
                FilterChip(
                    selected = kind == option,
                    onClick = { kind = option },
                    label = { Text(strings.suggestionKind(option)) },
                )
            }
        }
        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it.take(MAX_SUGGESTION_LENGTH)
                thanked = false
            },
            placeholder = { Text(strings.suggestionHint) },
            minLines = 4,
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
        )
        BigButton(
            strings.suggestionSend,
            onClick = {
                val sent = text.trim()
                if (sent.isEmpty()) return@BigButton
                controller.addSuggestion(kind, sent)
                runCatching { uriHandler.openUri(mailto(strings.suggestionSubject(kind), sent)) }
                text = ""
                thanked = true
            },
            color = PlayKeyColors.Indigo,
        )
        if (thanked) Text(strings.suggestionThanks, color = palette.correct, fontWeight = FontWeight.Bold)
    }

    val sent = controller.family.suggestions
    if (sent.isNotEmpty()) {
        SectionCard {
            Text(strings.suggestionsSent, fontWeight = FontWeight.Bold)
            sent.asReversed().take(10).forEach { suggestion ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Pill(strings.suggestionKind(suggestion.kind), PlayKeyColors.Indigo)
                    Text(suggestion.text, fontSize = 14.sp, color = palette.ink)
                }
            }
        }
    }
}

private const val MAX_SUGGESTION_LENGTH = 1_000

/** A mailto: link with the subject and body percent-encoded, as common code has no URL encoder. */
internal fun mailto(subject: String, body: String, to: String = FEEDBACK_EMAIL): String =
    "mailto:$to?subject=${percentEncode(subject)}&body=${percentEncode(body)}"

internal fun percentEncode(text: String): String = buildString {
    for (byte in text.encodeToByteArray()) {
        val c = byte.toInt() and 0xFF
        val safe = c in 'A'.code..'Z'.code || c in 'a'.code..'z'.code || c in '0'.code..'9'.code || c.toChar() in "-_.~"
        if (safe) append(c.toChar()) else append('%').append("0123456789ABCDEF"[c shr 4]).append("0123456789ABCDEF"[c and 15])
    }
}
