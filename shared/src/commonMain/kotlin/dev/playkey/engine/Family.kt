package dev.playkey.engine

import dev.playkey.model.AppData
import dev.playkey.model.Bedtime
import dev.playkey.model.FamilyGoal
import dev.playkey.model.GivenReward
import dev.playkey.model.ParentSettings
import dev.playkey.model.SchoolTime
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * Shields that keep a streak alive. One is earned every [EVERY_DAYS] days of streak, up to [MAX].
 * A missed day uses a shield. Days covered by a shield keep the streak going but do not add to it.
 */
object StreakShields {
    const val EVERY_DAYS = 5
    const val MAX = 2
    private val ONE_DAY = DatePeriod(days = 1)

    /** Walks back from today. [covered] are missed days a spare shield would cover. */
    data class Walk(val streak: Int, val covered: List<LocalDate>)

    fun walk(data: AppData, nowMillis: Long, insights: InsightsAnalyzer): Walk {
        val active = data.sessions.map { insights.dayOf(it.timestampMillis) }.toSet()
        val protected = data.shield.protectedDays.toSet()
        var spare = data.shield.count
        // Walk calendar days, not 24-hour steps: days with a clock change have 23 or 25 hours.
        val today = insights.dayOf(nowMillis)
        var day = if (today in active) today else today.minus(ONE_DAY)
        var streak = 0
        val covered = mutableListOf<LocalDate>()
        val pending = mutableListOf<LocalDate>()
        repeat(MAX_DAYS) {
            when {
                day in active -> {
                    streak++
                    covered += pending
                    pending.clear()
                }
                day.toString() in protected -> Unit
                spare > 0 -> {
                    spare--
                    pending += day
                }
                else -> return Walk(streak, covered)
            }
            day = day.minus(ONE_DAY)
        }
        return Walk(streak, covered)
    }

    /**
     * Called when a session finishes: uses shields for the missed days of the current streak,
     * then gives a new shield every [EVERY_DAYS] days.
     * @return the new data, the shields used and whether one was earned.
     */
    fun settle(data: AppData, nowMillis: Long, insights: InsightsAnalyzer): Triple<AppData, Int, Boolean> {
        val walk = walk(data, nowMillis, insights)
        val used = walk.covered.size
        var shield = data.shield.copy(
            count = data.shield.count - used,
            protectedDays = (data.shield.protectedDays + walk.covered.map { it.toString() }).takeLast(MAX_PROTECTED),
        )
        val today = insights.dayOf(nowMillis).toString()
        val earned = walk.streak > 0 && walk.streak % EVERY_DAYS == 0 && shield.lastEarnedDay != today && shield.count < MAX
        if (earned) shield = shield.copy(count = shield.count + 1, lastEarnedDay = today)
        return Triple(data.copy(shield = shield), used, earned)
    }

    private const val MAX_DAYS = 2_000
    private const val MAX_PROTECTED = 30
}

/** Real-world rewards agreed with the family, paid in stars. */
object FamilyGoals {
    const val MAX = 5
    val STAR_CHOICES = listOf(20, 40, 60, 100, 150)

    fun progress(goal: FamilyGoal, data: AppData): Int =
        (AvatarShop.stars(data) - goal.startStars).coerceIn(0, goal.stars)

    fun add(data: AppData, title: String, stars: Int, nowMillis: Long): AppData {
        val clean = title.trim().take(40)
        if (clean.isEmpty() || data.goals.size >= MAX || stars <= 0) return data
        return data.copy(goals = data.goals + FamilyGoal(nowMillis, clean, stars, AvatarShop.stars(data)))
    }

    /** The family gave the reward (or changed their mind): it leaves the list. */
    fun remove(data: AppData, id: Long): AppData = data.copy(goals = data.goals.filterNot { it.id == id })

    /** The child asks for a reward they reached. */
    fun request(data: AppData, id: Long, nowMillis: Long): AppData =
        data.copy(goals = data.goals.map { if (it.id == id && it.isReached && !it.isRequested) it.copy(requestedAtMillis = nowMillis) else it })

    /** The parent gave a reached reward: it leaves the list and is kept in the history. */
    fun give(data: AppData, id: Long, nowMillis: Long): AppData {
        val goal = data.goals.firstOrNull { it.id == id } ?: return data
        return data.copy(
            goals = data.goals - goal,
            rewardsGiven = (data.rewardsGiven + GivenReward(goal.title, goal.stars, nowMillis)).takeLast(MAX_HISTORY),
        )
    }

    const val MAX_HISTORY = 20

    /** Marks the goals that have just been reached. */
    fun markReached(data: AppData, nowMillis: Long): Pair<AppData, List<FamilyGoal>> {
        val reached = data.goals.filter { !it.isReached && progress(it, data) >= it.stars }
        if (reached.isEmpty()) return data to emptyList()
        val ids = reached.map { it.id }.toSet()
        return data.copy(goals = data.goals.map { if (it.id in ids) it.copy(reachedAtMillis = nowMillis) else it }) to reached
    }
}

/** School hours: on school days between the two hours play time is neither used nor earned. */
object SchoolRules {
    fun isSchoolTime(school: SchoolTime, nowMillis: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): Boolean {
        if (!school.enabled || school.startHour >= school.endHour) return false
        val now = Instant.fromEpochMilliseconds(nowMillis).toLocalDateTime(timeZone)
        return now.dayOfWeek.ordinal + 1 in school.days && now.hour >= school.startHour && now.hour < school.endHour
    }

    /** The next moment school time starts (within a week), or null when it is off. */
    fun nextStart(school: SchoolTime, nowMillis: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): Long? {
        if (!school.enabled || school.startHour >= school.endHour || school.days.isEmpty()) return null
        val today = Instant.fromEpochMilliseconds(nowMillis).toLocalDateTime(timeZone).date
        for (offset in 0..7) {
            val day = today.plus(DatePeriod(days = offset))
            if (day.dayOfWeek.ordinal + 1 !in school.days) continue
            val start = LocalDateTime(day, LocalTime(school.startHour, 0)).toInstant(timeZone).toEpochMilliseconds()
            if (start > nowMillis) return start
        }
        return null
    }

    /** When today's school time ends, for the child's message. */
    fun endHour(school: SchoolTime): Int = school.endHour

    /** Play time actually usable: none during school time, and it stops when school starts. */
    fun usableUntil(school: SchoolTime, unlockedUntilMillis: Long, nowMillis: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): Long {
        if (isSchoolTime(school, nowMillis, timeZone)) return minOf(unlockedUntilMillis, nowMillis)
        val start = nextStart(school, nowMillis, timeZone) ?: return unlockedUntilMillis
        return minOf(unlockedUntilMillis, start)
    }
}

/** Bedtime and school time together. */
object QuietTimes {
    fun usableUntil(settings: ParentSettings, unlockedUntilMillis: Long, nowMillis: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): Long =
        SchoolRules.usableUntil(settings.schoolTime, BedtimeRules.usableUntil(settings.bedtime, unlockedUntilMillis, nowMillis, timeZone), nowMillis, timeZone)
}

/** Bedtime: between [Bedtime.startHour] and [Bedtime.endHour] the device stays locked and practice waits. */
object BedtimeRules {
    fun isBedtime(bedtime: Bedtime, nowMillis: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): Boolean {
        if (!bedtime.enabled || bedtime.startHour == bedtime.endHour) return false
        val hour = Instant.fromEpochMilliseconds(nowMillis).toLocalDateTime(timeZone).hour
        return if (bedtime.startHour < bedtime.endHour) {
            hour >= bedtime.startHour && hour < bedtime.endHour
        } else {
            hour >= bedtime.startHour || hour < bedtime.endHour
        }
    }

    /** The next moment bedtime starts, so earned play time ends then at the latest. */
    fun nextStart(bedtime: Bedtime, nowMillis: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): Long? {
        if (!bedtime.enabled || bedtime.startHour == bedtime.endHour) return null
        val today = Instant.fromEpochMilliseconds(nowMillis).toLocalDateTime(timeZone).date
        fun startOn(day: LocalDate) = LocalDateTime(day, LocalTime(bedtime.startHour, 0)).toInstant(timeZone).toEpochMilliseconds()
        val todayStart = startOn(today)
        // Tomorrow's start is worked out on the calendar, so a 23- or 25-hour day still starts bedtime on time.
        return if (todayStart > nowMillis) todayStart else startOn(today.plus(DatePeriod(days = 1)))
    }

    /** Play time actually usable: it stops at bedtime and is zero during it. */
    fun usableUntil(bedtime: Bedtime, unlockedUntilMillis: Long, nowMillis: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): Long {
        if (isBedtime(bedtime, nowMillis, timeZone)) return minOf(unlockedUntilMillis, nowMillis)
        val start = nextStart(bedtime, nowMillis, timeZone) ?: return unlockedUntilMillis
        return minOf(unlockedUntilMillis, start)
    }
}
