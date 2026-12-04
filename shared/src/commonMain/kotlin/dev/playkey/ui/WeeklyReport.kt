package dev.playkey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.WeeklySummary
import dev.playkey.i18n.Strings
import dev.playkey.i18n.percent

/** The weekly report at the top of the parent's Progress tab: a headline, four numbers and what went well or not. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WeeklyReportCard(strings: Strings, name: String, weekly: WeeklySummary) {
    val uriHandler = LocalUriHandler.current
    SectionCard(color = PlayKeyColors.Indigo) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(strings.weeklyReportTitle.uppercase(), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Text(strings.weeklyPeriod, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
        Text(strings.weeklyHeadline(name, weekly.sessions), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = Color.White, lineHeight = 28.sp)
        if (weekly.isEmpty) {
            Text(strings.weeklyEmptyTip, color = Color.White, fontSize = 15.sp)
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ReportNumber(weekly.sessions.toString(), strings.statChallenges, Modifier.weight(1f))
                ReportNumber(weekly.answered.toString(), strings.statQuestions, Modifier.weight(1f))
                ReportNumber(weekly.accuracy?.let { "${percent(it)}%" } ?: "–", strings.statAccuracy, Modifier.weight(1f))
                ReportNumber(weekly.streakDays.toString(), strings.statStreak, Modifier.weight(1f))
            }
            weekly.accuracyChange?.let { change ->
                val points = percent(change)
                if (points != 0) {
                    Text(
                        strings.weeklyVsLast(points),
                        color = if (points > 0) Color(0xFFB9F6CA) else Color(0xFFFFE0B2),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }

    if (weekly.isEmpty) return
    // A skill that is still hard is shown only under "finds it hard", never as improved too.
    val improved = (listOfNotNull(weekly.mostImproved) + weekly.climbed.keys).distinct() - setOfNotNull(weekly.needsHelp)
    if (improved.isNotEmpty() || weekly.needsHelp != null || weekly.fixedThisWeek.isNotEmpty() || weekly.stickersThisWeek > 0) {
        SectionCard {
            if (improved.isNotEmpty()) {
                ReportHeading(strings.weeklyImproved, palette.correct)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    improved.forEach { skill ->
                        val level = weekly.climbed[skill]
                        Pill(if (level != null) "${strings.skillName(skill)} · ${strings.levelOf(level, 5)}" else strings.skillName(skill), palette.correct)
                    }
                }
            }
            weekly.needsHelp?.let { skill ->
                ReportHeading(strings.weeklyStruggles, PlayKeyColors.Orange)
                Pill(strings.skillName(skill), PlayKeyColors.Orange)
                Text(strings.weeklyStrugglesTip, fontSize = 14.sp, color = palette.muted)
            }
            if (weekly.fixedThisWeek.isNotEmpty()) {
                ReportHeading(strings.weeklyFixed, PlayKeyColors.Sky)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    weekly.fixedThisWeek.distinct().forEach { Pill(strings.mistakeName(it), PlayKeyColors.Sky) }
                }
            }
            if (weekly.stickersThisWeek > 0) {
                ReportHeading(strings.weeklyStickers(weekly.stickersThisWeek), PlayKeyColors.Pink)
            }
            TextButton(onClick = {
                val body = strings.weeklyHeadline(name, weekly.sessions) + ".\n\n" + strings.weeklyLines(weekly).joinToString("\n") { "- $it" }
                runCatching { uriHandler.openUri(mailto("${strings.weeklyReportTitle} · $name", body, to = "")) }
            }) { Text(strings.weeklyShare, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun ReportNumber(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.16f)).padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 2, lineHeight = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ReportHeading(text: String, color: Color) {
    Text(text, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = color)
}
