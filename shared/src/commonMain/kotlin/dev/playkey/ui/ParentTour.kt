package dev.playkey.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.i18n.Strings

/** Which tab of the parent area each guide step talks about. */
internal val PARENT_TOUR_TABS = listOf(0, 1, 1, 1, 2, 3)

/**
 * The first time a parent opens the parent area, a short guide explains each tab
 * (and switches to it), so nobody misses app blocking or bedtime.
 */
@Composable
internal fun ParentTourCard(strings: Strings, step: Int, onNext: () -> Unit, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    val steps = minOf(strings.parentTourTitles.size, strings.parentTourBodies.size, PARENT_TOUR_TABS.size)
    val last = step >= steps - 1
    SectionCard(modifier.widthIn(max = 560.dp).fillMaxWidth(), color = PlayKeyColors.Indigo) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(strings.parentTourLabel(step + 1, steps), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            if (!last) TextButton(onClick = onSkip) { Text(strings.tourSkip, color = Color.White) }
        }
        AnimatedContent(targetState = step) { shown ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.parentTourTitles[shown], color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text(strings.parentTourBodies[shown], color = Color.White, fontSize = 15.sp, lineHeight = 21.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(steps) { i ->
                Box(
                    Modifier.height(8.dp).padding(0.dp).clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = if (i == step) 1f else 0.35f))
                        .let { if (i == step) it.widthIn(min = 22.dp) else it.widthIn(min = 8.dp) },
                )
            }
            Box(Modifier.weight(1f))
            Chunky(
                color = Color.White,
                onClick = onNext,
                fillWidth = false,
                corner = 16.dp,
                depth = 4.dp,
            ) {
                Text(
                    if (last) strings.gotIt else strings.next,
                    color = PlayKeyColors.Indigo,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
        }
    }
}
