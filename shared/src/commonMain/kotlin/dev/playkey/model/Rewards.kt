package dev.playkey.model

import kotlinx.serialization.Serializable

/** Which of today's daily missions were already paid out. [day] is an ISO date, e.g. 2026-12-03. */
@Serializable
data class MissionLog(val day: String = "", val claimed: Set<Int> = emptySet())

/**
 * Streak shields: a missed day is covered by a shield so a long streak is not lost to one bad day.
 * [protectedDays] are ISO dates already covered; [lastEarnedDay] stops two shields being earned on one day.
 */
@Serializable
data class StreakShield(
    val count: Int = 0,
    val protectedDays: List<String> = emptyList(),
    val lastEarnedDay: String = "",
)

/** Bip's island: tickets for the memory game and the best game so far. */
@Serializable
data class IslandState(
    val tickets: Int = 0,
    val gamesPlayed: Int = 0,
    /** Fewest moves in a finished memory game, or 0 before the first one. */
    val bestMoves: Int = 0,
)

/**
 * A real-world reward the family agrees on, such as "a trip to the park".
 * Progress counts the stars won since the goal was created ([startStars]).
 */
@Serializable
data class FamilyGoal(
    val id: Long,
    val title: String,
    val stars: Int,
    val startStars: Int,
    val reachedAtMillis: Long? = null,
    /** When the child tapped "I want it!" on a reached reward. */
    val requestedAtMillis: Long? = null,
) {
    val isReached: Boolean get() = reachedAtMillis != null
    val isRequested: Boolean get() = requestedAtMillis != null
}

/** A family reward the parent marked as given. */
@Serializable
data class GivenReward(val title: String, val stars: Int, val givenAtMillis: Long)

/** Lightning rounds played and the best score. */
@Serializable
data class LightningStats(val best: Int = 0, val played: Int = 0)

/** Hours when the device stays locked and Bip sleeps. [startHour] may be later than [endHour] (overnight). */
@Serializable
data class Bedtime(val enabled: Boolean = false, val startHour: Int = 21, val endHour: Int = 7)

/**
 * School hours: on the chosen [days] (ISO numbers, 1 = Monday) between [startHour] and [endHour]
 * play time can be neither used nor earned. Unlike bedtime, it never crosses midnight.
 */
@Serializable
data class SchoolTime(
    val enabled: Boolean = false,
    val startHour: Int = 9,
    val endHour: Int = 14,
    val days: Set<Int> = setOf(1, 2, 3, 4, 5),
)
