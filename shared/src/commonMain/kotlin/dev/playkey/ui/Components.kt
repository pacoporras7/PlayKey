package dev.playkey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Width from which screens switch to two columns (tablets in landscape, desktop, web). */
val WIDE_LAYOUT = 900.dp

/** Centered, scrollable column with a comfortable max width for tablets, desktop and web. */
@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    maxWidth: Dp = 640.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = modifier
                .widthIn(max = maxWidth)
                .fillMaxWidth()
                .let { if (scrollable) it.verticalScroll(rememberScrollState()) else it.fillMaxHeight() }
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

/**
 * Two columns side by side on wide screens, one under the other on phones.
 * Both columns scroll together.
 */
@Composable
fun AdaptiveColumns(
    first: @Composable ColumnScope.() -> Unit,
    second: @Composable ColumnScope.() -> Unit,
    header: @Composable ColumnScope.() -> Unit = {},
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth >= WIDE_LAYOUT) {
            ScreenColumn(maxWidth = 1180.dp) {
                header()
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp), content = first)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp), content = second)
                }
            }
        } else {
            ScreenColumn {
                header()
                first()
                second()
            }
        }
    }
}

/** The main, chunky call-to-action button. */
@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = PlayKeyColors.Indigo,
    enabled: Boolean = true,
) {
    Chunky(color = color, onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth(), corner = 20.dp, depth = 5.dp) {
        Text(
            text,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
        )
    }
}

/** A rounded card with a soft "3D" edge. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    color: Color = palette.surface,
    /** Fill the height given by [modifier], so cards in a grid line up. */
    fillHeight: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val edge = if (color == palette.surface) palette.surfaceAlt else color
    Chunky(
        color = color,
        borderColor = if (color == palette.surface) edge else null,
        modifier = modifier.fillMaxWidth(),
        depth = 4.dp,
        corner = 24.dp,
        fillHeight = fillHeight,
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

/**
 * Title row of a screen with a back arrow. [leading] goes between the arrow and the title
 * (an icon), [trailing] after the title (a counter or a pill).
 */
@Composable
fun BackHeader(
    title: String,
    onBack: () -> Unit,
    backLabel: String,
    leading: @Composable () -> Unit = {},
    trailing: @Composable () -> Unit = {},
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backLabel, tint = palette.ink)
        }
        leading()
        Title(title, Modifier.weight(1f))
        trailing()
    }
}

/**
 * A label with a switch. The whole row can be tapped, and screen readers read it as one
 * switch with its label instead of an unlabelled switch next to some text.
 */
@Composable
fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** Big title at the top of a screen. */
@Composable
fun Title(text: String, modifier: Modifier = Modifier, color: Color = palette.ink) {
    Text(text, modifier = modifier, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = color, lineHeight = 34.sp)
}

/** Big coloured title at the top of a child-facing card (missions, rewards, medals...). */
@Composable
fun CardTitle(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    Text(text, modifier = modifier, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = color)
}

/** Heading of a section in the parent area. */
@Composable
fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, fontSize = 18.sp, fontWeight = FontWeight.Bold)
}

/** Muted line under a [Title]. */
@Composable
fun Subtitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, fontSize = 15.sp, color = palette.muted)
}

/** Rounded bar used for levels and accuracy. */
@Composable
fun MeterBar(fraction: Float, color: Color, modifier: Modifier = Modifier) = AnimatedMeter(fraction, color, modifier, height = 10.dp)

/**
 * Current time that updates every second, for countdowns. It is returned as a [State] so
 * that only the composables that read it recompose every second, not the whole screen.
 */
@Composable
fun rememberNow(controller: AppController): State<Long> {
    val now = remember { mutableLongStateOf(controller.now()) }
    LaunchedEffect(controller) {
        while (true) {
            now.longValue = controller.now()
            delay(1_000)
        }
    }
    return now
}

/** Play time left as "mm:ss", or "h:mm:ss" from one hour. Negative values show "00:00". */
fun formatCountdown(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val mm = minutes.toString().padStart(2, '0')
    val ss = seconds.toString().padStart(2, '0')
    return if (hours > 0) "$hours:$mm:$ss" else "$mm:$ss"
}

/** Big keypad used for the parent PIN and for typed numeric answers. */
@Composable
fun KeyPad(
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = PlayKeyColors.Indigo,
    deleteDescription: String = "Delete",
) {
    val rows = listOf("123", "456", "789", " 0<")
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { key ->
                    Box(Modifier.weight(1f)) {
                        when (key) {
                            ' ' -> Spacer(Modifier.height(58.dp))
                            '<' -> Chunky(
                                color = palette.surfaceAlt,
                                onClick = onDelete,
                                depth = 4.dp,
                                corner = 18.dp,
                                modifier = Modifier.semantics { contentDescription = deleteDescription },
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    tint = palette.ink,
                                    modifier = Modifier.padding(vertical = 17.dp),
                                )
                            }
                            else -> Chunky(color = palette.surface, borderColor = color.copy(alpha = 0.35f), onClick = { onDigit(key) }, depth = 4.dp, corner = 18.dp) {
                                Text(
                                    key.toString(),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = color,
                                    modifier = Modifier.heightIn(min = 54.dp).padding(vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** "−  value  +" control used in parent settings. */
@Composable
fun Stepper(label: String, value: Int, range: IntRange, step: Int = 1, onChange: (Int) -> Unit) {
    // Kept locally so quick taps add up even before the new value comes back from the screen.
    var current by remember(value) { androidx.compose.runtime.mutableIntStateOf(value) }
    fun change(delta: Int) {
        current = (current + delta).coerceIn(range)
        onChange(current)
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), fontSize = 15.sp)
        FilledTonalIconButton(onClick = { change(-step) }, enabled = current > range.first) {
            Text("−", fontSize = 20.sp)
        }
        Text(
            current.toString(),
            modifier = Modifier.width(52.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
        )
        FilledTonalIconButton(onClick = { change(step) }, enabled = current < range.last) {
            Text("+", fontSize = 20.sp)
        }
    }
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = if (palette.isDark) 0.28f else 0.15f))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        color = if (palette.isDark) PlayKeyColors.tint(color, 0.45f) else color,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
    )
}

/** A small chip with an icon and a value, such as stars or the streak. */
@Composable
fun StatChip(icon: @Composable () -> Unit, text: String, modifier: Modifier = Modifier, description: String = text) {
    Row(
        modifier
            .clip(CircleShape)
            .background(palette.surface)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        icon()
        Text(text, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = palette.ink)
    }
}

/** Five little stars showing a step of the difficulty ladder. */
@Composable
fun LevelStars(level: Int, modifier: Modifier = Modifier, size: Dp = 16.dp, max: Int = 5) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(max) { index ->
            StarIcon(size = size, color = if (index < level) PlayKeyColors.Yellow else palette.muted.copy(alpha = 0.3f))
        }
    }
}

/** Round icon spacer used to keep rows aligned. */
@Composable
fun Dot(color: Color, size: Dp = 10.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(color))
}
