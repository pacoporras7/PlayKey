package dev.playkey.engine

import dev.playkey.model.AppData
import dev.playkey.model.Attempt
import dev.playkey.model.MistakeFix
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import dev.playkey.model.Subject
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** What the parent dashboard shows. */
data class ParentReport(
    val minutesToday: Int,
    val minutesThisWeek: Int,
    val sessionsThisWeek: Int,
    val streakDays: Int,
    val skills: List<SkillInsight>,
    val mistakes: List<MistakePattern>,
    val dailyAccuracy: List<DayAccuracy>,
    /** Mistakes being worked on and already fixed ([MistakeCoach]). */
    val fixes: List<MistakeFix> = emptyList(),
    /** Wrong answers waiting to come back ([SpacedReview]). */
    val pendingReviews: Int = 0,
) {
    fun fixFor(pattern: MistakePattern): MistakeFix? = fixes.firstOrNull { it.kind == pattern.kind && it.skill == pattern.skill }

    val fixedMistakes: List<MistakeFix> get() = fixes.filter { it.isFixed }.sortedByDescending { it.fixedAtMillis }

    val needsHelp: List<SkillInsight> get() = skills.filter { it.needsHelp }.sortedBy { it.accuracy ?: 0.0 }
    val strengths: List<SkillInsight> get() = skills.filter { it.isStrength }.sortedByDescending { it.rating }
}

data class SkillInsight(
    val skill: Skill,
    val rating: Double,
    /** Step of the difficulty ladder, 1 to 5. */
    val level: Int,
    val answered: Int,
    /** Accuracy over the last 7 days, or null when not practised. */
    val accuracy: Double?,
    /** Change in accuracy compared to the 7 days before, or null when there is nothing to compare. */
    val trend: Double?,
) {
    val needsHelp: Boolean get() = answered >= MIN_ANSWERS_FOR_HELP && (accuracy ?: 1.0) < NEEDS_HELP_BELOW
    val isStrength: Boolean get() = answered >= MIN_ANSWERS_FOR_STRENGTH && (accuracy ?: 0.0) >= STRENGTH_FROM

    companion object {
        /** Below this accuracy a skill is flagged for the parent as "needs help". */
        const val NEEDS_HELP_BELOW = 0.6

        /** From this accuracy a skill counts as a strength. */
        const val STRENGTH_FROM = 0.85
        private const val MIN_ANSWERS_FOR_HELP = 3
        private const val MIN_ANSWERS_FOR_STRENGTH = 5
    }
}

data class MistakePattern(val kind: MistakeKind, val skill: Skill, val count: Int)

data class DayAccuracy(val date: LocalDate, val answered: Int, val correct: Int) {
    val accuracy: Double get() = if (answered == 0) 0.0 else correct.toDouble() / answered
}

/** Builds [ParentReport]s and the day-based numbers that the reward rules need. */
class InsightsAnalyzer(private val timeZone: TimeZone = TimeZone.currentSystemDefault()) {

    fun dayOf(millis: Long): LocalDate =
        Instant.fromEpochMilliseconds(millis).toLocalDateTime(timeZone).date

    fun minutesEarnedOn(data: AppData, day: LocalDate): Int =
        data.sessions.filter { dayOf(it.timestampMillis) == day }.sumOf { it.minutesEarned }

    /** Accuracy in [subject] over the 7 days before [nowMillis], used as the growth baseline. */
    fun baselineAccuracy(data: AppData, subject: Subject, nowMillis: Long): Double? {
        val recent = data.attempts.filter {
            it.skill.subject == subject && it.timestampMillis in (nowMillis - WEEK_MILLIS)..nowMillis
        }
        return if (recent.size < 3) null else recent.accuracy()
    }

    fun report(data: AppData, nowMillis: Long): ParentReport {
        val today = dayOf(nowMillis)
        val weekStart = nowMillis - WEEK_MILLIS
        val thisWeek = data.attempts.filter { it.timestampMillis >= weekStart }
        val previousWeek = data.attempts.filter { it.timestampMillis in (weekStart - WEEK_MILLIS) until weekStart }
        val grade = data.child?.grade ?: 1
        val enabled = data.settings.enabledSubjects

        val skills = Skill.entries
            .filter { it.subject in enabled && it.isTaughtIn(grade) }
            .map { skill ->
                val now = thisWeek.filter { it.skill == skill }
                val before = previousWeek.filter { it.skill == skill }
                val accuracy = now.accuracy()
                val previous = before.accuracy()
                SkillInsight(
                    skill = skill,
                    rating = data.skillState(skill).rating,
                    level = data.skillState(skill).level,
                    answered = now.size,
                    accuracy = accuracy,
                    trend = if (accuracy != null && previous != null) accuracy - previous else null,
                )
            }

        val mistakes = thisWeek
            .filter { !it.correct }
            .mapNotNull { attempt -> attempt.mistake?.let { it to attempt.skill } }
            .groupingBy { it }
            .eachCount()
            .map { (key, count) -> MistakePattern(key.first, key.second, count) }
            .sortedByDescending { it.count }

        val days = (6 downTo 0).map { offset -> today.minus(DatePeriod(days = offset)) }
        val byDay = data.attempts.groupBy { dayOf(it.timestampMillis) }
        val dailyAccuracy = days.map { day ->
            val list = byDay[day].orEmpty()
            DayAccuracy(day, list.size, list.count { it.correct })
        }

        val streak = streakDays(data, nowMillis)

        val weekSessions = data.sessions.filter { it.timestampMillis >= weekStart }
        return ParentReport(
            minutesToday = minutesEarnedOn(data, today),
            minutesThisWeek = weekSessions.sumOf { it.minutesEarned },
            sessionsThisWeek = weekSessions.size,
            streakDays = streak,
            skills = skills,
            mistakes = mistakes,
            dailyAccuracy = dailyAccuracy,
            fixes = data.fixes.filter { it.skill.isTaughtIn(grade) },
            pendingReviews = SpacedReview.pending(data, grade),
        )
    }

    /**
     * Days in a row with at least one session, ending today.
     * If the child has not practised yet today, the streak from yesterday still counts,
     * and missed days covered by a streak shield keep it going ([StreakShields]).
     */
    fun streakDays(data: AppData, nowMillis: Long): Int = StreakShields.walk(data, nowMillis, this).streak

    companion object {
        const val DAY_MILLIS = 24L * 60 * 60 * 1000
        const val WEEK_MILLIS = 7 * DAY_MILLIS
    }
}

/** Share of correct answers, or null when there are none. */
internal fun List<Attempt>.accuracy(): Double? =
    if (isEmpty()) null else count { it.correct }.toDouble() / size
