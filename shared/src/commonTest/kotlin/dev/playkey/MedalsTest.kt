package dev.playkey

import dev.playkey.engine.MedalKind
import dev.playkey.engine.Medals
import dev.playkey.model.AppData
import dev.playkey.model.ChildStats
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MedalsTest {
    @Test
    fun streakMedalsClimbFromBronzeToDiamond() {
        fun streak(days: Int) = AppData(stats = ChildStats(bestStreakDays = days))
        assertEquals(0, Medals.tier(MedalKind.STREAK, streak(2)))
        assertEquals(1, Medals.tier(MedalKind.STREAK, streak(3)))
        assertEquals(2, Medals.tier(MedalKind.STREAK, streak(7)))
        assertEquals(4, Medals.tier(MedalKind.STREAK, streak(40)))
        assertNull(Medals.all(streak(40)).first { it.kind == MedalKind.STREAK }.nextTarget)
    }

    @Test
    fun onlyMedalsThatWentUpAreAnnounced() {
        val before = AppData(stats = ChildStats(bestStreakDays = 6, totalCorrect = 40))
        val after = before.copy(stats = before.stats.copy(bestStreakDays = 7, totalCorrect = 45))
        assertEquals(listOf(MedalKind.STREAK to 2), Medals.newlyWon(before, after))
    }
}

class PinRecoveryTest {
    @Test
    fun forgotPinAsksMultiplicationsTooHardForYoungChildren() {
        repeat(50) {
            val question = dev.playkey.engine.ParentPin.adultQuestion(kotlin.random.Random(it))
            kotlin.test.assertTrue(question.a >= 23 && question.b >= 12, "two-digit by two-digit")
            kotlin.test.assertTrue(question.answer >= 276)
        }
        assertEquals(2, dev.playkey.engine.ParentPin.ADULT_QUESTIONS)
    }
}
