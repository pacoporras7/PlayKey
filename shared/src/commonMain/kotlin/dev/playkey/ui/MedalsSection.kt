package dev.playkey.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.playkey.engine.MedalKind
import dev.playkey.engine.Medals

/** Bronze, silver, gold and diamond. */
fun medalColor(tier: Int): Color = when (tier) {
    1 -> Color(0xFFCD7F32)
    2 -> Color(0xFFA7B4BE)
    3 -> Color(0xFFFFB300)
    4 -> Color(0xFF26C6DA)
    else -> Color(0xFFBDBDBD)
}

private fun medalIcon(kind: MedalKind): ImageVector = when (kind) {
    MedalKind.STREAK -> Icons.Filled.DateRange
    MedalKind.CHALLENGES -> Icons.Filled.PlayArrow
    MedalKind.STARS -> Icons.Filled.Star
    MedalKind.MASTERY -> Icons.Filled.CheckCircle
    MedalKind.PERFECT -> Icons.Filled.Done
    MedalKind.DAILY -> Icons.Filled.ThumbUp
}

/** A round medal hanging from a ribbon. Grey until the first tier is won. */
@Composable
fun MedalBadge(kind: MedalKind, tier: Int, size: Dp = 72.dp) {
    val color = medalColor(tier)
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val ribbon = if (tier > 0) PlayKeyColors.Indigo else Color(0xFFD6D6D6)
            listOf(-1f, 1f).forEach { side ->
                val path = Path().apply {
                    moveTo(w / 2 + side * w * 0.06f, h * 0.05f)
                    lineTo(w / 2 + side * w * 0.3f, h * 0.05f)
                    lineTo(w / 2 + side * w * 0.12f, h * 0.45f)
                    lineTo(w / 2 - side * w * 0.04f, h * 0.45f)
                    close()
                }
                drawPath(path, ribbon)
            }
            val center = Offset(w / 2, h * 0.62f)
            drawCircle(PlayKeyColors.shade(color, 0.25f), radius = w * 0.36f, center = center)
            drawCircle(color, radius = w * 0.3f, center = center)
            drawCircle(Color.White.copy(alpha = 0.25f), radius = w * 0.3f, center = center - Offset(w * 0.04f, w * 0.04f))
        }
        Icon(
            medalIcon(kind),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.32f).offset(y = size * 0.12f),
        )
    }
}

/** All the medals with the next goal of each, shown above the sticker album. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MedalsSection(controller: AppController) {
    val strings = controller.strings
    val medals = Medals.all(controller.data)
    SectionCard {
        Text(strings.medalsTitle, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = PlayKeyColors.Indigo)
        Subtitle(strings.medalsBody)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            medals.forEach { medal ->
                val goal = medal.nextTarget
                Column(
                    Modifier.width(100.dp).semantics(mergeDescendants = true) {
                        contentDescription = "${strings.medalName(medal.kind)}, ${strings.tierName(medal.tier)}"
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MedalBadge(medal.kind, medal.tier, 72.dp)
                    Text(strings.medalName(medal.kind), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, textAlign = TextAlign.Center)
                    Text(strings.tierName(medal.tier), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (medal.tier > 0) medalColor(medal.tier) else palette.muted)
                    if (goal != null) {
                        AnimatedMeter(medal.fraction, medalColor(medal.tier + 1), height = 8.dp)
                        Text(strings.medalGoal(medal.kind, medal.value, goal), fontSize = 11.sp, color = palette.muted, textAlign = TextAlign.Center, lineHeight = 13.sp)
                    }
                }
            }
        }
    }
}
