package dev.playkey.engine

import dev.playkey.model.ParentSettings
import kotlin.math.roundToInt

/**
 * Turns a finished practice session into play minutes.
 *
 * The key idea of PlayKey: children earn time for *getting better*, not only for being right.
 * A child who struggles but improves earns a growth bonus, while a child repeating
 * what they already master does not farm unlimited minutes.
 */
class RewardCalculator {

    fun calculate(input: RewardInput): Reward {
        val settings = input.settings
        val accuracy = if (input.answered == 0) 0.0 else input.correct.toDouble() / input.answered
        val passed = input.answered > 0 && accuracy * 100 >= settings.passPercent
        val base = input.correct * settings.minutesPerCorrect

        val ratingGrowth = (input.ratingAfter - input.ratingBefore).coerceAtLeast(0.0)
        val accuracyGain = input.baselineAccuracy?.let { (accuracy - it).coerceAtLeast(0.0) } ?: 0.0
        val growthScore = (ratingGrowth / FULL_RATING_GROWTH * 0.6 + accuracyGain / FULL_ACCURACY_GAIN * 0.4)
            .coerceIn(0.0, 1.0)
        val growthBonus = (growthScore * settings.maxGrowthBonus).roundToInt()

        val earned = if (passed) base + growthBonus + input.bonusMinutes else 0
        val remainingToday = (settings.dailyCapMinutes - input.minutesAlreadyToday).coerceAtLeast(0)
        val granted = earned.coerceAtMost(remainingToday)

        return Reward(
            passed = passed,
            accuracy = accuracy,
            baseMinutes = if (passed) base else 0,
            growthBonus = if (passed) growthBonus else 0,
            extraBonus = if (passed) input.bonusMinutes else 0,
            grantedMinutes = granted,
            limitedByDailyCap = granted < earned,
        )
    }

    companion object {
        /** Rating gain in one session that earns the full growth bonus. */
        const val FULL_RATING_GROWTH = 0.6

        /** Accuracy gain over the recent baseline that earns the full growth bonus. */
        const val FULL_ACCURACY_GAIN = 0.3
    }
}

data class RewardInput(
    val settings: ParentSettings,
    val answered: Int,
    val correct: Int,
    val ratingBefore: Double,
    val ratingAfter: Double,
    /** Accuracy in this subject over the last days, or null when there is no history yet. */
    val baselineAccuracy: Double?,
    val minutesAlreadyToday: Int,
    /** Minutes for recovering old mistakes and fixing a repeated one (see [SpacedReview] and [MistakeCoach]). */
    val bonusMinutes: Int = 0,
)

data class Reward(
    val passed: Boolean,
    val accuracy: Double,
    val baseMinutes: Int,
    val growthBonus: Int,
    val extraBonus: Int = 0,
    val grantedMinutes: Int,
    val limitedByDailyCap: Boolean,
)
