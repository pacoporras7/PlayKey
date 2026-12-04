package dev.playkey

import androidx.compose.ui.window.ComposeUIViewController
import dev.playkey.data.platformKeyValueStore
import dev.playkey.gate.DeviceGate
import dev.playkey.ui.App

/**
 * Entry point used by the SwiftUI wrapper in `iosApp`.
 * The [gate] is written in Swift (`ScreenTimeGate`), because Apple's Screen Time
 * frameworks (FamilyControls, ManagedSettings, DeviceActivity) are Swift-only.
 */
fun MainViewController(gate: DeviceGate) = ComposeUIViewController {
    App(store = platformKeyValueStore(), gate = gate)
}
