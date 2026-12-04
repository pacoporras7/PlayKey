package dev.playkey.engine

import dev.playkey.model.AppData
import dev.playkey.model.Skill
import dev.playkey.model.MistakeKind

/** What happened in the last 7 days compared to the 7 before, for the parent's weekly summary. */
data class WeeklySummary(
    val sessions: Int,
    val answered: Int,
    val accuracy: Double?,
    val previousAccuracy: Double?,
    /** Highest step reached by each skill that climbed this week. */
    val climbed: Map<Skill, Int>,
    val mostImproved: Skill?,
    val needsHelp: Skill?,
    val fixedThisWeek: List<MistakeKind>,
    val stickersThisWeek: Int,
    val streakDays: Int,
) {
    val isEmpty: Boolean get() = answered == 0
    val accuracyChange: Double? get() = if (accuracy != null && previousAccuracy != null) accuracy - previousAccuracy else null
}

object WeeklySummaries {
    private const val MIN_ANSWERS = 3

    fun build(data: AppData, nowMillis: Long, insights: InsightsAnalyzer = InsightsAnalyzer()): WeeklySummary {
        val weekStart = nowMillis - InsightsAnalyzer.WEEK_MILLIS
        val previousStart = weekStart - InsightsAnalyzer.WEEK_MILLIS
        val week = data.attempts.filter { it.timestampMillis >= weekStart }
        val previous = data.attempts.filter { it.timestampMillis in previousStart until weekStart }

        fun accuracy(list: List<dev.playkey.model.Attempt>) =
            if (list.isEmpty()) null else list.count { it.correct }.toDouble() / list.size

        val bySkill = week.groupBy { it.skill }.filterValues { it.size >= MIN_ANSWERS }
        val previousBySkill = previous.groupBy { it.skill }
        val improvement = bySkill.mapNotNull { (skill, list) ->
            val before = previousBySkill[skill]?.takeIf { it.size >= MIN_ANSWERS } ?: return@mapNotNull null
            skill to (accuracy(list)!! - accuracy(before)!!)
        }
        val climbed = data.levelUps.filter { it.timestampMillis >= weekStart }
            .groupBy { it.skill }
            .mapValues { (_, ups) -> ups.maxOf { it.level } }

        return WeeklySummary(
            sessions = data.sessions.count { it.timestampMillis >= weekStart },
            answered = week.size,
            accuracy = accuracy(week),
            previousAccuracy = accuracy(previous),
            climbed = climbed,
            mostImproved = improvement.filter { it.second > 0.0 }.maxByOrNull { it.second }?.first
                ?: climbed.keys.firstOrNull(),
            needsHelp = bySkill.mapValues { accuracy(it.value)!! }.filterValues { it < 0.6 }.minByOrNull { it.value }?.key,
            fixedThisWeek = data.fixes.filter { (it.fixedAtMillis ?: 0) >= weekStart }.map { it.kind },
            stickersThisWeek = data.stickers.values.count { it >= weekStart },
            streakDays = insights.streakDays(data, nowMillis),
        )
    }
}
