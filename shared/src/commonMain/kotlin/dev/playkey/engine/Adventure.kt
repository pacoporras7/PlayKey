package dev.playkey.engine

import dev.playkey.model.AppData
import dev.playkey.model.ReviewItem
import dev.playkey.model.Subject
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** The zones of the adventure map, in the order Bip walks through them. */
enum class Zone { FOREST, BEACH, MOUNTAIN, DESERT, VOLCANO, SPACE }

/**
 * Bip's adventure map: every passed challenge moves Bip one square, and every
 * [STEPS_PER_ZONE] squares open a new zone. The position is kept in [AppData.adventureSteps]
 * so trimming the session history never moves Bip back.
 */
object Adventure {
    const val STEPS_PER_ZONE = 8
    val TOTAL_STEPS = STEPS_PER_ZONE * Zone.entries.size

    /** Squares walked so far, at most [TOTAL_STEPS]. */
    fun steps(data: AppData): Int =
        maxOf(data.adventureSteps, data.sessions.count { it.passed }).coerceAtMost(TOTAL_STEPS)

    fun zoneOf(steps: Int): Zone = Zone.entries[(steps / STEPS_PER_ZONE).coerceAtMost(Zone.entries.lastIndex)]

    /** Squares walked inside the current zone (0 until [STEPS_PER_ZONE]). */
    fun stepInZone(steps: Int): Int = if (steps >= TOTAL_STEPS) STEPS_PER_ZONE else steps % STEPS_PER_ZONE

    fun isFinished(data: AppData): Boolean = steps(data) >= TOTAL_STEPS

    /** One step forward after a passed challenge. Returns the new data and the zone just opened, if any. */
    fun advance(data: AppData, passed: Boolean): Pair<AppData, Zone?> {
        if (!passed) return data to null
        val before = steps(data)
        if (before >= TOTAL_STEPS) return data.copy(adventureSteps = TOTAL_STEPS) to null
        val after = before + 1
        val opened = if (after % STEPS_PER_ZONE == 0 && after < TOTAL_STEPS) zoneOf(after) else null
        return data.copy(adventureSteps = after) to opened
    }
}

/**
 * The weekly boss: a special challenge made only of the questions the child got wrong in
 * the last 7 days and has not recovered yet. It can be beaten once a week, for extra stars.
 */
object WeeklyBoss {
    const val MIN_QUESTIONS = 3
    const val MAX_QUESTIONS = 8
    const val STARS = 10
    private const val WEEK_MILLIS = 7 * InsightsAnalyzer.DAY_MILLIS

    /** The Monday of the week, as an ISO date: the key that says the boss was beaten this week. */
    fun weekOf(day: LocalDate): String = day.minus(DatePeriod(days = day.dayOfWeek.ordinal)).toString()

    /** Wrong answers of the last 7 days still waiting to be recovered, in the child's language and year, newest first. */
    fun questions(data: AppData, nowMillis: Long): List<ReviewItem> {
        val grade = data.child?.grade ?: 1
        return data.reviews
            .filter { it.language == data.language && it.grade == grade && nowMillis - it.id / 1_000 <= WEEK_MILLIS }
            .sortedByDescending { it.id }
            .take(MAX_QUESTIONS)
    }

    fun isBeaten(data: AppData, nowMillis: Long, insights: InsightsAnalyzer): Boolean =
        weekOf(insights.dayOf(nowMillis)) in data.bossWeeks

    fun isReady(data: AppData, nowMillis: Long, insights: InsightsAnalyzer): Boolean =
        !isBeaten(data, nowMillis, insights) && questions(data, nowMillis).size >= MIN_QUESTIONS

    /** The subject most of the boss's questions come from (a session needs one). */
    fun subject(items: List<ReviewItem>): Subject =
        items.groupingBy { it.exercise.skill.subject }.eachCount().maxByOrNull { it.value }?.key ?: Subject.MATH

    /** Records a beaten boss. Returns the new data and whether it counted. */
    fun complete(data: AppData, passed: Boolean, nowMillis: Long, insights: InsightsAnalyzer): Pair<AppData, Boolean> {
        if (!passed || isBeaten(data, nowMillis, insights)) return data to false
        return data.copy(
            bossWeeks = (data.bossWeeks + weekOf(insights.dayOf(nowMillis))).takeLast(MAX_WEEKS_KEPT),
            stats = data.stats.copy(bonusStars = data.stats.bonusStars + STARS),
        ) to true
    }

    private const val MAX_WEEKS_KEPT = 60
}
