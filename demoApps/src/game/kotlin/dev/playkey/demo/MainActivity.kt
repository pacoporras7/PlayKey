package dev.playkey.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

/** Demo game: tap the star before it jumps away. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StarGame() }
    }
}

@androidx.compose.runtime.Composable
private fun StarGame() {
    var score by remember { mutableIntStateOf(0) }
    var x by remember { mutableFloatStateOf(0.5f) }
    var y by remember { mutableFloatStateOf(0.5f) }
    LaunchedEffect(score) {
        while (true) {
            delay(1200)
            x = Random.nextFloat(); y = Random.nextFloat()
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF1B1F4B))) {
        val size = 80.dp
        BasicText(
            "⭐ Caza Estrellas   Puntos: $score",
            Modifier.align(Alignment.TopCenter).padding(top = 48.dp),
            style = TextStyle(color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold),
        )
        Box(
            Modifier
                .offset((maxWidth - size) * x, 120.dp + (maxHeight - size - 160.dp) * y)
                .size(size)
                .background(Color(0xFFFFC83D), CircleShape)
                .clickable { score++; x = Random.nextFloat(); y = Random.nextFloat() },
            contentAlignment = Alignment.Center,
        ) { BasicText("★", style = TextStyle(fontSize = 40.sp, color = Color(0xFF1B1F4B))) }
    }
}
