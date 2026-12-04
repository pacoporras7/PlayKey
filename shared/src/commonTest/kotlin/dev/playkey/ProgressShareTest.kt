package dev.playkey

import dev.playkey.data.FamilyRepository
import dev.playkey.data.MemoryKeyValueStore
import dev.playkey.data.ProgressShare
import dev.playkey.gate.InAppGate
import dev.playkey.sound.SilentSoundPlayer
import dev.playkey.sound.SilentSpeaker
import dev.playkey.ui.AppController
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Following a child's progress from another phone. */
class ProgressShareTest {
    private fun controller() = AppController(FamilyRepository(MemoryKeyValueStore()), InAppGate, sounds = SilentSoundPlayer, speaker = SilentSpeaker)

    @Test
    fun progressSentFromOnePhoneCanBeFollowedOnAnother() {
        val child = controller()
        child.completeOnboarding("Ana", 8, 3)
        child.grantMinutes(5)
        val line = child.exportProgress()

        val parent = controller()
        parent.completeOnboarding("Leo", 6, 1)
        assertEquals("Ana", parent.followProgress("  $line\n"))
        assertEquals(1, parent.family.followed.size)
        // Sending again replaces the old copy instead of adding a second one.
        assertEquals("Ana", parent.followProgress(child.exportProgress()))
        assertEquals(1, parent.family.followed.size)
        // The parent's own child is untouched.
        assertEquals("Leo", parent.data.child?.name)
        parent.unfollow("Ana")
        assertEquals(0, parent.family.followed.size)
    }

    @Test
    fun otherTextIsRejected() {
        assertNull(ProgressShare.import("hello"))
        assertNull(ProgressShare.import(ProgressShare.PREFIX + "!!!"))
        assertNull(controller().followProgress("PLAYKEY-BACKUP-1:abc"))
    }
}
