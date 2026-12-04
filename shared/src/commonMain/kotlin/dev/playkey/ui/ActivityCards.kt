package dev.playkey.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.data.ParentNotifier
import dev.playkey.model.ActivityKind
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** Settings tab: notifications on this device when play time is earned or runs out (Android). */
@Composable
internal fun ParentNotificationsCard(controller: AppController) {
    if (!ParentNotifier.isSupported) return
    val strings = controller.strings
    val on = controller.data.settings.parentNotifications
    // The permission is granted in the system settings, so look again now and then.
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_500)
            tick++
        }
    }
    val allowed = remember(tick) { ParentNotifier.hasPermission() }
    SectionCard {
        Text(strings.notifyTitle, fontWeight = FontWeight.Bold)
        Subtitle(strings.notifyBody(controller.data.child?.name.orEmpty()))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(strings.notifySwitch, modifier = Modifier.weight(1f))
            Switch(checked = on, onCheckedChange = { enabled ->
                controller.updateSettings { it.copy(parentNotifications = enabled) }
                if (enabled && !ParentNotifier.hasPermission()) ParentNotifier.openSettings()
            })
        }
        if (on && !allowed) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(strings.notifyPermissionMissing, palette.wrong)
                Box(Modifier.weight(1f))
                TextButton(onClick = ParentNotifier::openSettings) { Text(strings.notifyPermission) }
            }
        }
    }
}

/** Progress tab: play time earned, given, locked and used up, newest first. */
@Composable
internal fun ActivityCard(controller: AppController) {
    val strings = controller.strings
    val events = controller.data.activity.asReversed().take(10)
    val zone = TimeZone.currentSystemDefault()
    val today = Instant.fromEpochMilliseconds(controller.now()).toLocalDateTime(zone).date
    SectionCard {
        Text(strings.activityTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        if (events.isEmpty()) Subtitle(strings.activityEmpty)
        events.forEach { event ->
            val time = Instant.fromEpochMilliseconds(event.timestampMillis).toLocalDateTime(zone)
            val day = if (time.date == today) strings.today else "${time.date.day}/${time.date.month.number}"
            val clock = "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
            val color = when (event.kind) {
                ActivityKind.EARNED -> palette.correct
                ActivityKind.GIVEN -> PlayKeyColors.Sky
                ActivityKind.LOCKED -> PlayKeyColors.Indigo
                ActivityKind.TIME_UP -> PlayKeyColors.Orange
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Dot(color, 10.dp)
                Text(
                    strings.activityLine(event.kind, event.minutes) + (event.by?.let { " · $it" } ?: ""),
                    modifier = Modifier.weight(1f),
                    fontSize = 15.sp,
                )
                Text("$day $clock", fontSize = 13.sp, color = palette.muted, modifier = Modifier.width(92.dp))
            }
        }
    }
}

