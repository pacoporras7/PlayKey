package dev.playkey.web

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import dev.playkey.data.platformKeyValueStore
import dev.playkey.gate.InAppGate
import dev.playkey.ui.App

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val store = platformKeyValueStore()
    ComposeViewport(viewportContainerId = "composeTarget") {
        App(store = store, gate = InAppGate)
    }
}
