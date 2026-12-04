package dev.playkey.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.playkey.data.AndroidPlatform
import dev.playkey.data.platformKeyValueStore
import dev.playkey.ui.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AndroidPlatform.init(this)
        val store = platformKeyValueStore()
        val gate = AndroidAccessibilityGate(this)

        // While play time is locked, "back" must not leave the challenge.
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (!GateState.isLocked(this@MainActivity)) {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            },
        )

        setContent {
            App(store = store, gate = gate)
        }
    }
}
