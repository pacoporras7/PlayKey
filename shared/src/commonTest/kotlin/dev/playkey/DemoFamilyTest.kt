package dev.playkey

import dev.playkey.engine.Adventure
import dev.playkey.engine.AvatarShop
import dev.playkey.engine.DemoFamily
import dev.playkey.model.AppLanguage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The demo's sample family has something to show on every screen. */
class DemoFamilyTest {
    @Test
    fun theDemoFamilyHasTwoWeeksOfProgress() {
        AppLanguage.entries.forEach { language ->
            val family = DemoFamily.build(1_780_000_000_000L, language)
            val child = family.children.single()
            assertEquals(28, child.sessions.size)
            assertTrue(AvatarShop.stars(child) >= AvatarShop.ACCESSORY_STARS[1], "enough stars for the glasses")
            assertTrue(child.stickers.isNotEmpty())
            assertTrue(Adventure.steps(child) > Adventure.STEPS_PER_ZONE, "beyond the first zone")
            assertTrue(family.tourSeen && family.parentTourSeen)
        }
    }
}
