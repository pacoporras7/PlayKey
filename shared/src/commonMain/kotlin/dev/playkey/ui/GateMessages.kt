package dev.playkey.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.i18n.Strings
import dev.playkey.model.AppGroup
import dev.playkey.model.Avatar

/**
 * Shown when the child tries to open a blocked app with no play time left:
 * PlayKey comes to the front and Bip cheers them on to earn more minutes.
 */
@Composable
fun BlockedAppDialog(controller: AppController, app: String) {
    val strings = controller.strings
    AlertDialog(
        onDismissRequest = { controller.dismissBlockedNotice(startChallenge = false) },
        containerColor = palette.surface,
        icon = { Mascot(controller.data.child?.avatar ?: Avatar(), Mood.CHEER, size = 110.dp, description = strings.mascotName) },
        title = {
            Text(
                strings.blockedTitle,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = palette.ink,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            Text(strings.blockedBody(app), fontSize = 17.sp, textAlign = TextAlign.Center, color = palette.ink, lineHeight = 23.sp)
        },
        confirmButton = {
            Button(
                onClick = { controller.dismissBlockedNotice(startChallenge = true) },
                colors = ButtonDefaults.buttonColors(containerColor = PlayKeyColors.Orange, contentColor = Color.White),
            ) { Text(strings.blockedGo, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
        },
        dismissButton = {
            TextButton(onClick = { controller.dismissBlockedNotice(startChallenge = false) }) { Text(strings.blockedLater) }
        },
    )
}

/** The child used up today's minutes for one kind of app (games, videos or social networks). */
@Composable
fun LimitReachedDialog(controller: AppController, group: AppGroup) {
    val strings = controller.strings
    val minutes = controller.data.settings.groupLimits[group] ?: 0
    AlertDialog(
        onDismissRequest = controller::dismissLimitNotice,
        containerColor = palette.surface,
        title = { Text(strings.limitReachedTitle(group), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = palette.ink) },
        text = { Text(strings.limitReachedBody(group, minutes), fontSize = 16.sp, color = palette.ink) },
        confirmButton = { Button(onClick = controller::dismissLimitNotice) { Text(strings.gotIt, fontWeight = FontWeight.Bold) } },
    )
}

/** A short confirmation after a parent locks play time or gives minutes. */
@Composable
fun ParentActionDialog(title: String, body: String, ok: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = palette.ink) },
        text = { Text(body, fontSize = 16.sp, color = palette.ink) },
        confirmButton = { Button(onClick = onDismiss) { Text(ok, fontWeight = FontWeight.Bold) } },
    )
}

/** "More subjects coming soon", with the next ones as greyed-out chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComingSoonSubjects(strings: Strings, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
        Text(strings.comingSoonTitle, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = palette.ink)
        Text(strings.comingSoonBody, fontSize = 13.sp, color = palette.muted)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            strings.comingSoonSubjects.forEach { Pill(it, palette.muted) }
        }
    }
}
