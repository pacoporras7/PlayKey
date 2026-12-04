package dev.playkey

import dev.playkey.data.FamilyRepository
import dev.playkey.data.MemoryKeyValueStore
import dev.playkey.gate.InAppGate
import dev.playkey.i18n.stringsFor
import dev.playkey.model.AppLanguage
import dev.playkey.sound.SilentSoundPlayer
import dev.playkey.ui.AppController
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingTourTest {
    @Test
    fun theTourIsShownOnlyOnFirstInstall() {
        val store = MemoryKeyValueStore()
        val first = AppController(FamilyRepository(store), InAppGate, sounds = SilentSoundPlayer)
        assertFalse(first.family.tourSeen, "a new install has not seen the tour")
        first.markTourSeen()
        first.completeOnboarding("Ana", 8, 3)

        val reopened = AppController(FamilyRepository(store), InAppGate, sounds = SilentSoundPlayer)
        assertTrue(reopened.family.tourSeen, "opening the app again does not show the tour")
    }

    @Test
    fun everyTourPageHasATitleAndAText() {
        AppLanguage.entries.forEach { language ->
            val strings = stringsFor(language)
            assertEquals(strings.tourTitles.size, strings.tourBodies.size, "$language tour")
            assertTrue(strings.comingSoonLanguages.isNotEmpty())
        }
    }
}
