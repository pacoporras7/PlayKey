package dev.playkey.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import dev.playkey.data.FamilyRepository
import dev.playkey.data.KeyValueStore
import dev.playkey.gate.DeviceGate

/** Root composable, shared by Android, iOS, desktop and web. */
@Composable
fun App(store: KeyValueStore, gate: DeviceGate) {
    val controller = remember(store, gate) { AppController(FamilyRepository(store), gate) }
    App(controller)
}

/** How deep a screen is, so moving deeper slides in from the right and going back slides from the left. */
private fun Screen.depth(): Int = when (this) {
    is Screen.Onboarding, Screen.ChildPicker, Screen.Home -> 0
    Screen.Stickers, Screen.Avatar, Screen.Island, Screen.Adventure, is Screen.Pin -> 1
    is Screen.Practice, Screen.Parent, Screen.Memory, Screen.Lightning, is Screen.Diploma -> 2
    is Screen.Result -> 3
}

@Composable
fun App(controller: AppController) {
    if (controller.demoOpen) {
        DemoMode(controller.family.language, onExit = controller::closeDemo)
        return
    }
    PlayKeyTheme(controller.appearance) {
        CompositionLocalProvider(LocalVibration provides controller.appearance.vibration) {
            Surface(Modifier.fillMaxSize(), color = palette.background, contentColor = palette.ink) {
                PlayfulBackground()
                // The device gate tells PlayKey when the child tried to open a blocked app.
                LaunchedEffect(controller) {
                    while (true) {
                        controller.pollGate()
                        delay(700)
                    }
                }
                Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                    AnimatedContent(
                        targetState = controller.screen,
                        contentKey = { it::class },
                        transitionSpec = {
                            if (controller.appearance.reduceMotion) return@AnimatedContent fadeIn(tween(150)) togetherWith fadeOut(tween(150))
                            val forward = targetState.depth() >= initialState.depth()
                            val direction = if (forward) 1 else -1
                            (slideInHorizontally(tween(320)) { direction * it / 5 } + fadeIn(tween(320)) + scaleIn(tween(320), initialScale = 0.97f)) togetherWith
                                (slideOutHorizontally(tween(220)) { -direction * it / 6 } + fadeOut(tween(220)))
                        },
                    ) { screen ->
                        when (screen) {
                            is Screen.Onboarding -> OnboardingScreen(controller, adding = screen.adding)
                            Screen.ChildPicker -> ChildPickerScreen(controller)
                            Screen.Home -> HomeScreen(controller)
                            is Screen.Practice -> PracticeScreen(controller, screen.state)
                            is Screen.Result -> ResultScreen(controller, screen.outcome)
                            Screen.Stickers -> StickersScreen(controller)
                            Screen.Avatar -> AvatarScreen(controller)
                            Screen.Island -> IslandScreen(controller)
                            Screen.Adventure -> AdventureScreen(controller)
                            Screen.Memory -> MemoryGameScreen(controller)
                            Screen.Lightning -> LightningScreen(controller)
                            is Screen.Diploma -> DiplomaScreen(controller, screen.skill)
                            is Screen.Pin -> PinScreen(controller, screen.purpose)
                            Screen.Parent -> ParentScreen(controller)
                        }
                    }
                }
                controller.blockedNotice?.let { BlockedAppDialog(controller, it) }
                controller.limitNotice?.let { LimitReachedDialog(controller, it) }
            }
        }
    }
}
