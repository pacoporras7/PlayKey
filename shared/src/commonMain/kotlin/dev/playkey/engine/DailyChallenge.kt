package dev.playkey.engine

import dev.playkey.model.AppData
import dev.playkey.model.Subject
import kotlinx.datetime.LocalDate

/**
 * The challenge of the day: one subject per day, the same for every child in the family
 * (questions still match each child's grade). Finishing it pays extra stars, and the
 * days it was done unlock stickers that can only be won this way.
 */
object DailyChallenge {
    const val STARS = 5
    const val MAX_DAYS_KEPT = 400

    /** Today's subject: it rotates through all subjects by date, skipping the ones the parent turned off. */
    fun subjectFor(day: LocalDate, enabled: Set<Subject>): Subject {
        val all = Subject.entries
        val start = (day.toEpochDays() % all.size).toInt().let { if (it < 0) it + all.size else it }
        return (all.indices).map { all[(start + it) % all.size] }.firstOrNull { it in enabled } ?: all[start]
    }

    fun subjectFor(data: AppData, nowMillis: Long, insights: InsightsAnalyzer): Subject =
        subjectFor(insights.dayOf(nowMillis), data.settings.enabledSubjects)

    fun isDone(data: AppData, nowMillis: Long, insights: InsightsAnalyzer): Boolean =
        insights.dayOf(nowMillis).toString() in data.dailyChallenges

    /** Records today's challenge when it was passed. Returns the new data and whether it counted. */
    fun complete(data: AppData, passed: Boolean, nowMillis: Long, insights: InsightsAnalyzer): Pair<AppData, Boolean> {
        if (!passed || isDone(data, nowMillis, insights)) return data to false
        val today = insights.dayOf(nowMillis).toString()
        return data.copy(
            dailyChallenges = (data.dailyChallenges + today).takeLast(MAX_DAYS_KEPT),
            stats = data.stats.copy(bonusStars = data.stats.bonusStars + STARS),
        ) to true
    }
}
