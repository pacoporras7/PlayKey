package dev.playkey

import dev.playkey.engine.AvatarShop
import dev.playkey.engine.FamilyGoals
import dev.playkey.model.Accessory
import dev.playkey.model.AppData
import dev.playkey.model.ChildProfile
import dev.playkey.model.ChildStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Bip's accessories, and family rewards the child asks for and the parent gives. */
class BipShopAndRewardsTest {
    private val child = AppData(child = ChildProfile("Ana", 8, 3))

    @Test
    fun accessoriesUnlockWithStars() {
        assertTrue(AvatarShop.isAccessoryUnlocked(child, Accessory.NONE.ordinal))
        assertFalse(AvatarShop.isAccessoryUnlocked(child, Accessory.GLASSES.ordinal))
        val rich = child.copy(stats = ChildStats(totalCorrect = 200))
        assertTrue(Accessory.entries.all { AvatarShop.isAccessoryUnlocked(rich, it.ordinal) })
        assertEquals(Accessory.entries.size, AvatarShop.ACCESSORY_STARS.size)
    }

    @Test
    fun aReachedRewardCanBeAskedForAndThenGiven() {
        var data = FamilyGoals.add(child, "Park", 20, 1L)
        val id = data.goals.single().id
        // Not reached yet: asking does nothing.
        assertFalse(FamilyGoals.request(data, id, 2L).goals.single().isRequested)
        data = data.copy(stats = ChildStats(totalCorrect = 25))
        data = FamilyGoals.markReached(data, 3L).first
        data = FamilyGoals.request(data, id, 4L)
        assertTrue(data.goals.single().isRequested)
        data = FamilyGoals.give(data, id, 5L)
        assertTrue(data.goals.isEmpty())
        assertEquals("Park", data.rewardsGiven.single().title)
    }
}
