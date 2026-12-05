package dev.playkey.desktop

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.playkey.data.platformKeyValueStore
import dev.playkey.gate.DeviceGate
import dev.playkey.gate.GateMode
import dev.playkey.ui.App
import dev.playkey.ui.BipIconPainter
import kotlinx.coroutines.delay
import java.awt.Dimension

/** Desktop "kiosk" gate: while locked, the window fills the screen and stays on top. */
class DesktopKioskGate : DeviceGate {
    override val mode = GateMode.KIOSK_WINDOW

    var enabled by mutableStateOf(false)
        private set
    var unlockedUntil by mutableLongStateOf(0L)
        private set

    override fun onLockChanged(enabled: Boolean, unlockedUntilMillis: Long) {
        this.enabled = enabled
        unlockedUntil = unlockedUntilMillis
    }

    fun isLocked(now: Long) = enabled && now >= unlockedUntil
}

fun main() {
    val store = platformKeyValueStore()
    val gate = DesktopKioskGate()

    application {
        val windowState = rememberWindowState(width = 480.dp, height = 860.dp)
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(Unit) {
            while (true) {
                now = System.currentTimeMillis()
                delay(1_000)
            }
        }
        // Read the clock inside derivedStateOf: the window only recomposes when the lock flips.
        val locked by remember { derivedStateOf { gate.isLocked(now) } }
        LaunchedEffect(locked) {
            windowState.placement = if (locked) WindowPlacement.Fullscreen else WindowPlacement.Floating
        }

        Window(
            // While locked, closing the window is ignored: a parent must unlock or disable the lock first.
            onCloseRequest = { if (!gate.isLocked(System.currentTimeMillis())) exitApplication() },
            state = windowState,
            title = "PlayKey",
            icon = remember { BipIconPainter() },
            alwaysOnTop = locked,
        ) {
            // Below this size the challenge cards and the keypad no longer fit.
            LaunchedEffect(Unit) { window.minimumSize = Dimension(MIN_WIDTH, MIN_HEIGHT) }
            App(store = store, gate = gate)
        }
    }
}

private const val MIN_WIDTH = 360
private const val MIN_HEIGHT = 600
