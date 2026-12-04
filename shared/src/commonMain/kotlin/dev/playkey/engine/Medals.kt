package dev.playkey.engine

import dev.playkey.model.AppData

/**
 * Medals for keeping at it. Each kind has four tiers (bronze, silver, gold, diamond) worked out
 * from the child's data, so nothing extra is stored.
 */
enum class MedalKind(val thresholds: List<Int>, val value: (AppData) -> Int) {
    /** Best run of days in a row. */
    STREAK(listOf(3, 7, 14, 30), { it.stats.bestStreakDays }),
    CHALLENGES(listOf(10, 25, 50, 100), { it.sessions.size }),
    STARS(listOf(50, 150, 400, 1000), { AvatarShop.stars(it) }),

    /** Skills taken to the top of the ladder, like mastering the 7 times table. */
    MASTERY(listOf(1, 3, 6, 10), { it.diplomas.size }),
    PERFECT(listOf(1, 5, 15, 30), { it.stats.perfectSessions }),
    DAILY(listOf(3, 7, 15, 30), { it.dailyChallenges.size }),
}

data class MedalProgress(val kind: MedalKind, val tier: Int, val value: Int) {
    /** The number needed for the next tier, or null at diamond. */
    val nextTarget: Int? get() = kind.thresholds.getOrNull(tier)
    val fraction: Float get() = nextTarget?.let { (value.toFloat() / it).coerceIn(0f, 1f) } ?: 1f
}

object Medals {
    const val MAX_TIER = 4

    fun tier(kind: MedalKind, data: AppData): Int {
        val value = kind.value(data)
        return kind.thresholds.count { value >= it }
    }

    fun all(data: AppData): List<MedalProgress> = MedalKind.entries.map { MedalProgress(it, tier(it, data), it.value(data)) }

    /** Medals that went up a tier between [before] and [after], with the new tier. */
    fun newlyWon(before: AppData, after: AppData): List<Pair<MedalKind, Int>> =
        MedalKind.entries.mapNotNull { kind ->
            val tier = tier(kind, after)
            if (tier > tier(kind, before)) kind to tier else null
        }
}
