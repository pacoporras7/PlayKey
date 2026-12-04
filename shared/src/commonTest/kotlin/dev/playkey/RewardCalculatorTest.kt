package dev.playkey

import dev.playkey.engine.RewardCalculator
import dev.playkey.engine.RewardInput
import dev.playkey.model.ParentSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RewardCalculatorTest {
    private val calculator = RewardCalculator()
    private val settings = ParentSettings(minutesPerCorrect = 2, maxGrowthBonus = 10, dailyCapMinutes = 60, passPercent = 50)

    private fun input(
        correct: Int,
        ratingBefore: Double = 2.0,
        ratingAfter: Double = 2.0,
        baseline: Double? = null,
        alreadyToday: Int = 0,
    ) = RewardInput(settings, answered = 6, correct = correct, ratingBefore, ratingAfter, baseline, alreadyToday)

    @Test
    fun correctAnswersEarnBaseMinutes() {
        val reward = calculator.calculate(input(correct = 4))
        assertTrue(reward.passed)
        assertEquals(8, reward.baseMinutes)
        assertEquals(0, reward.growthBonus)
        assertEquals(8, reward.grantedMinutes)
    }

    @Test
    fun improvingEarnsAGrowthBonus() {
        val flat = calculator.calculate(input(correct = 4, baseline = 0.66))
        val improving = calculator.calculate(input(correct = 4, ratingBefore = 2.0, ratingAfter = 2.6, baseline = 0.3))
        assertTrue(improving.growthBonus > 0)
        assertTrue(improving.grantedMinutes > flat.grantedMinutes)
    }

    @Test
    fun belowPassMarkEarnsNothing() {
        val reward = calculator.calculate(input(correct = 2))
        assertFalse(reward.passed)
        assertEquals(0, reward.grantedMinutes)
    }

    @Test
    fun dailyCapLimitsMinutes() {
        val reward = calculator.calculate(input(correct = 6, alreadyToday = 55))
        assertEquals(5, reward.grantedMinutes)
        assertTrue(reward.limitedByDailyCap)
    }
}
