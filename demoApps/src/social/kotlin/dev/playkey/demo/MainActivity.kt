package dev.playkey.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Demo social network: an endless feed of made-up photos. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Feed() }
    }
}

private val users = listOf("lucia_skate", "dino_fan", "gatitos_24", "marcos.futbol", "sol_y_playa")
private val emojis = listOf("🐶", "⚽", "🍕", "🌋", "🐱", "🎸", "🏖️", "🚀")
private val colors = listOf(0xFFFF9A8B, 0xFF8EC5FC, 0xFFA1FFCE, 0xFFFFD86F, 0xFFD4A5FF).map { Color(it) }

@Composable
private fun Feed() {
    LazyColumn(Modifier.fillMaxSize().background(Color.White)) {
        item {
            BasicText(
                "FotoChat", Modifier.padding(start = 16.dp, top = 40.dp, bottom = 8.dp),
                style = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE1306C)),
            )
        }
        items(count = 1000) { Post(it) }
    }
}

@Composable
private fun Post(index: Int) {
    var liked by remember { mutableStateOf(false) }
    val color = colors[index % colors.size]
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(32.dp).background(color, CircleShape))
            BasicText(users[index % users.size], style = TextStyle(fontWeight = FontWeight.Bold))
        }
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).background(Brush.linearGradient(listOf(color, Color.White))),
            contentAlignment = Alignment.Center,
        ) { BasicText(emojis[index % emojis.size], style = TextStyle(fontSize = 96.sp)) }
        BasicText(
            if (liked) "❤️ ${index * 7 % 300 + 13} Me gusta" else "🤍 ${index * 7 % 300 + 12} Me gusta",
            Modifier.padding(16.dp, 8.dp).clickable { liked = !liked },
            style = TextStyle(fontSize = 16.sp),
        )
    }
}
