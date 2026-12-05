package dev.playkey.engine

import dev.playkey.model.Accessory
import dev.playkey.model.AppData
import dev.playkey.model.Hat
import dev.playkey.model.Skin
import dev.playkey.model.Subject

/**
 * The sticker album. Each sticker is won once, by a milestone worked out from the child's data,
 * so the album never needs its own bookkeeping beyond the date each sticker was won.
 */
enum class Sticker(val isWon: (AppData) -> Boolean) {
    FIRST_STEP({ it.sessions.isNotEmpty() }),
    FIVE_CHALLENGES({ it.sessions.size >= 5 }),
    TWENTY_CHALLENGES({ it.sessions.size >= 20 }),
    PERFECT({ it.stats.perfectSessions >= 1 }),
    FIVE_PERFECT({ it.stats.perfectSessions >= 5 }),
    STREAK_3({ it.stats.bestStreakDays >= 3 }),
    STREAK_7({ it.stats.bestStreakDays >= 7 }),
    STARS_25({ it.stats.totalCorrect >= 25 }),
    STARS_100({ it.stats.totalCorrect >= 100 }),
    STARS_250({ it.stats.totalCorrect >= 250 }),
    CLIMBER({ data -> data.skills.values.any { it.level >= 3 } }),
    SUMMIT({ data -> data.skills.values.any { it.level >= 5 } }),
    SECOND_CHANCE({ it.stats.secondChancesWon >= 1 }),
    COMEBACK({ it.stats.recoveredReviews >= 1 }),
    FIXER({ data -> data.fixes.any { it.isFixed } }),
    EXPLORER({ data -> data.sessions.map { it.subject }.toSet().containsAll(Subject.entries) }),

    // Only won with the challenge of the day.
    DAILY_1({ it.dailyChallenges.size >= 1 }),
    DAILY_3({ it.dailyChallenges.size >= 3 }),
    DAILY_7({ it.dailyChallenges.size >= 7 }),
    DAILY_15({ it.dailyChallenges.size >= 15 }),
    DAILY_30({ it.dailyChallenges.size >= 30 }),
}

object Stickers {
    /** Stickers whose milestone is reached but that the child does not have yet. */
    fun newlyWon(data: AppData): List<Sticker> =
        Sticker.entries.filter { it.name !in data.stickers && it.isWon(data) }

    fun owned(data: AppData): List<Sticker> = Sticker.entries.filter { it.name in data.stickers }
}

/**
 * Unlockable looks for the child's companion. Every correct answer ever is a star, and daily missions give extra stars;
 * stars are never spent, they only unlock more choices.
 */
object AvatarShop {
    /** Stars needed for each colour, in order. */
    val COLOR_STARS = listOf(0, 0, 10, 25, 50, 80, 120, 200)

    /** Stars needed for each hat, in [Hat] order. */
    val HAT_STARS = listOf(0, 15, 30, 60, 100, 160)

    /** Stars needed for each costume, in [Skin] order. */
    val SKIN_STARS = listOf(0, 5, 20, 35, 50, 70, 90, 110, 140, 180, 250)

    /** Stars needed for each accessory, in [Accessory] order. */
    val ACCESSORY_STARS = listOf(0, 12, 30, 55, 90, 150)

    fun isAccessoryUnlocked(data: AppData, index: Int): Boolean = stars(data) >= ACCESSORY_STARS.getOrElse(index) { Int.MAX_VALUE }

    fun isSkinUnlocked(data: AppData, index: Int): Boolean = stars(data) >= SKIN_STARS.getOrElse(index) { Int.MAX_VALUE }

    fun stars(data: AppData): Int = data.stats.totalCorrect + data.stats.bonusStars

    fun isColorUnlocked(data: AppData, index: Int): Boolean = stars(data) >= COLOR_STARS.getOrElse(index) { Int.MAX_VALUE }

    fun isHatUnlocked(data: AppData, index: Int): Boolean = stars(data) >= HAT_STARS.getOrElse(index) { Int.MAX_VALUE }
}
