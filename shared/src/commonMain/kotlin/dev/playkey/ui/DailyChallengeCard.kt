package dev.playkey.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.DailyChallenge
import dev.playkey.engine.Sticker

/** Today's challenge of the day on the home screen, with the exclusive sticker it leads to. */
@Composable
internal fun DailyChallengeCard(controller: AppController) {
    val strings = controller.strings
    val done = controller.dailyChallengeDone()
    val subject = controller.dailySubject()
    val nextSticker = Sticker.entries.filter { it.name.startsWith("DAILY_") }.firstOrNull { it.name !in controller.data.stickers }
    SectionCard(color = if (done) palette.surface else PlayKeyColors.Yellow) {
        val ink = if (done) palette.ink else Color(0xFF3D2C00)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.dailyTitle, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = ink)
                Text(
                    if (done) strings.dailyDone else strings.dailyBody(strings.subjectName(subject)),
                    fontSize = 15.sp,
                    color = ink,
                )
                if (!done) Text(strings.dailyReward(DailyChallenge.STARS), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ink.copy(alpha = 0.8f))
            }
            if (nextSticker != null) StickerBadge(nextSticker, owned = done, size = 64.dp)
        }
        if (!done) BigButton(strings.dailyGo, onClick = controller::startDailyChallenge, color = PlayKeyColors.forSubject(subject))
    }
}
