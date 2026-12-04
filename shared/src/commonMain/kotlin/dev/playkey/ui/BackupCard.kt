package dev.playkey.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.data.canShareText
import dev.playkey.data.shareText

/** Parent area, Family tab: works offline, plus copying and restoring a backup of everything. */
@Suppress("DEPRECATION") // LocalClipboardManager is the plain-text clipboard on every platform.
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BackupCard(controller: AppController) {
    val strings = controller.strings
    val clipboard = LocalClipboardManager.current
    var note by remember { mutableStateOf<String?>(null) }
    var pasted by remember { mutableStateOf("") }
    var confirming by remember { mutableStateOf(false) }

    SectionCard {
        Text(strings.backupTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Pill(strings.offlineNote, palette.correct)
        Subtitle(strings.backupBody)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                clipboard.setText(AnnotatedString(controller.exportBackup()))
                note = strings.backupCopied
            }) { Text(strings.backupCopy) }
            if (canShareText) {
                OutlinedButton(onClick = { shareText("PlayKey", controller.exportBackup()) }) { Text(strings.backupShare) }
            }
        }
        note?.let { Text(it, color = palette.correct, fontWeight = FontWeight.Bold, fontSize = 14.sp) }

        Text(strings.restoreTitle, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = pasted,
            onValueChange = { pasted = it },
            placeholder = { Text(strings.restoreHint) },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(onClick = { confirming = true }, enabled = pasted.isNotBlank()) { Text(strings.restoreButton) }
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(strings.restoreTitle) },
            text = { Text(strings.restoreConfirm) },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    val ok = controller.restoreBackup(pasted)
                    note = if (ok) strings.restoreDone else strings.restoreInvalid
                    if (ok) pasted = ""
                }) { Text(strings.restoreButton, color = palette.wrong) }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text(strings.cancel) } },
        )
    }
}
