package dev.playkey

import dev.playkey.data.FamilyRepository
import dev.playkey.data.MemoryKeyValueStore
import dev.playkey.gate.InAppGate
import dev.playkey.model.ActivityKind
import dev.playkey.sound.SilentSoundPlayer
import dev.playkey.ui.AppController
import kotlin.test.Test
import kotlin.test.assertEquals

class ActivityTest {
    @Test
    fun parentActionsAndTimeRunningOutAreLogged() {
        var clock = 1_000_000_000L
        val controller = AppController(FamilyRepository(MemoryKeyValueStore()), InAppGate, clock = { clock }, sounds = SilentSoundPlayer)
        controller.completeOnboarding("Ana", 8, 3)
        controller.grantMinutes(15)
        controller.pollGate()
        clock += 16 * 60_000L
        controller.pollGate()
        controller.grantMinutes(5)
        controller.lockNow()
        controller.pollGate()
        assertEquals(
            listOf(ActivityKind.GIVEN, ActivityKind.TIME_UP, ActivityKind.GIVEN, ActivityKind.LOCKED),
            controller.data.activity.map { it.kind },
        )
        assertEquals(15, controller.data.activity.first().minutes)
    }
}

class GroupLimitsTest {
    @Test
    fun limitsAreSavedAndZeroMeansNoLimit() {
        val controller = AppController(FamilyRepository(MemoryKeyValueStore()), InAppGate, sounds = SilentSoundPlayer)
        controller.completeOnboarding("Ana", 8, 3)
        controller.setGroupLimit(dev.playkey.model.AppGroup.VIDEO, 30)
        controller.setGroupLimit(dev.playkey.model.AppGroup.GAMES, 60)
        controller.setGroupLimit(dev.playkey.model.AppGroup.GAMES, 0)
        assertEquals(mapOf(dev.playkey.model.AppGroup.VIDEO to 30), controller.data.settings.groupLimits)
    }
}
