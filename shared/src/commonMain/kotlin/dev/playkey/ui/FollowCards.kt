package dev.playkey.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.data.canShareText
import dev.playkey.data.shareText
import dev.playkey.engine.InsightsAnalyzer

/** Family tab: send this child's progress to another adult's phone, or follow a child from another phone. */
@Suppress("DEPRECATION") // LocalClipboardManager is the plain-text clipboard on every platform.
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun OtherPhoneCard(controller: AppController) {
    val strings = controller.strings
    val clipboard = LocalClipboardManager.current
    var pasted by remember { mutableStateOf("") }
    var note by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    val name = controller.data.child?.name.orEmpty()
    SectionCard {
        Text(strings.otherPhoneTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Subtitle(strings.otherPhoneBody(name))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (canShareText) {
                OutlinedButton(onClick = { shareText("PlayKey · $name", controller.exportProgress()) }) { Text(strings.otherPhoneShare) }
            }
            OutlinedButton(onClick = {
                clipboard.setText(AnnotatedString(controller.exportProgress()))
                note = strings.backupCopied to true
            }) { Text(strings.otherPhoneCopy) }
        }
        Text(strings.followTitle, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = pasted,
            onValueChange = { pasted = it },
            placeholder = { Text(strings.followHint) },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(onClick = {
            val followed = controller.followProgress(pasted)
            note = if (followed != null) strings.followDone(followed) to true else strings.restoreInvalid to false
            if (followed != null) pasted = ""
        }, enabled = pasted.isNotBlank()) { Text(strings.followButton) }
        note?.let { (text, ok) -> Text(text, color = if (ok) palette.correct else palette.wrong, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
    }
}

/** Progress tab: the children followed from other phones, each with its weekly report. */
@Composable
internal fun FollowedChildren(controller: AppController) {
    val strings = controller.strings
    controller.family.followed.forEach { followed ->
        val name = followed.data.child?.name ?: return@forEach
        val days = ((controller.now() - followed.sharedAtMillis) / InsightsAnalyzer.DAY_MILLIS).toInt().coerceAtLeast(0)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Pill(strings.followedFrom(name, days), PlayKeyColors.Sky, Modifier.weight(1f, fill = false))
            TextButton(onClick = { controller.unfollow(name) }) { Text(strings.unfollow) }
        }
        WeeklyReportCard(strings, name, controller.weeklySummaryOf(followed))
    }
}
