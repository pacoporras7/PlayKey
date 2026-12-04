package dev.playkey.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** A round button with a loudspeaker: reads the question aloud. */
@Composable
fun SpeakerButton(description: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Chunky(
        color = PlayKeyColors.Sky,
        onClick = onClick,
        modifier = modifier.size(52.dp).semantics { contentDescription = description },
        corner = 26.dp,
        depth = 4.dp,
        fillWidth = false,
        fillHeight = true,
    ) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { SpeakerIcon(Color.White, Modifier.size(28.dp)) }
    }
}

@Composable
fun SpeakerIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val body = Path().apply {
            moveTo(w * 0.08f, h * 0.36f)
            lineTo(w * 0.28f, h * 0.36f)
            lineTo(w * 0.52f, h * 0.14f)
            lineTo(w * 0.52f, h * 0.86f)
            lineTo(w * 0.28f, h * 0.64f)
            lineTo(w * 0.08f, h * 0.64f)
            close()
        }
        drawPath(body, color)
        val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
        drawArc(color, -50f, 100f, false, Offset(w * 0.42f, h * 0.3f), Size(w * 0.3f, h * 0.4f), style = stroke)
        drawArc(color, -55f, 110f, false, Offset(w * 0.4f, h * 0.14f), Size(w * 0.52f, h * 0.72f), style = stroke)
    }
}
