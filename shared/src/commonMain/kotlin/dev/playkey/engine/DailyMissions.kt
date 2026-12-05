package dev.playkey.engine

import dev.playkey.model.AppData
import dev.playkey.model.Attempt
import dev.playkey.model.MissionLog
import dev.playkey.model.Subject
import kotlinx.datetime.LocalDate
import kotlin.random.Random

enum class MissionKind {
    /** Finish [Mission.target] challenges. */
    CHALLENGES,

    /** Get [Mission.target] answers right. */
    CORRECT,

    /** Get [Mission.target] answers right in a row. */
    RUN,

    /** Finish a challenge of [Mission.subject]. */
    SUBJECT,

    /** Finish a challenge with every answer right. */
    PERFECT,
}

data class Mission(val kind: MissionKind, val target: Int, val subject: Subject? = null)

data class MissionProgress(val mission: Mission, val progress: Int) {
    val done: Boolean get() = progress >= mission.target
    val fraction: Float get() = (progress.toFloat() / mission.target).coerceIn(0f, 1f)
}

/** What finishing a session paid out from the daily missions. */
data class MissionReward(val completed: List<Mission>, val stars: Int, val allDone: Boolean, val ticket: Boolean)

/**
 * Three small goals a day. They change every day, are the same all day, and their progress
 * is worked out from the day's sessions and answers, so nothing extra has to be recorded
 * apart from which ones were already paid.
 */
object DailyMissions {
    const val COUNT = 3
    const val STARS_PER_MISSION = 3

    /** Extra stars when all three are done, plus a ticket for the memory game. */
    const val ALL_DONE_STARS = 5

    fun forDay(day: LocalDate, data: AppData): List<Mission> {
        val random = Random(day.toEpochDays().toInt() * 31 + (data.child?.name?.hashCode() ?: 0))
        val young = (data.child?.grade ?: 1) <= 1
        val perSession = data.settings.exercisesPerSession
        val subjects = data.settings.enabledSubjects.sortedBy { it.ordinal }.ifEmpty { Subject.entries }

        val first = Mission(MissionKind.CHALLENGES, if (random.nextInt(3) == 0) 2 else 1)
        val second = if (random.nextBoolean()) {
            Mission(MissionKind.CORRECT, minOf(if (young) 5 else listOf(6, 8, 10).random(random), perSession * 2))
        } else {
            Mission(MissionKind.RUN, minOf(if (young) 3 else listOf(3, 4, 5).random(random), perSession))
        }
        val third = if (random.nextInt(4) == 0) {
            Mission(MissionKind.PERFECT, 1)
        } else {
            Mission(MissionKind.SUBJECT, 1, subjects.random(random))
        }
        return listOf(first, second, third)
    }

    fun progress(data: AppData, nowMillis: Long, insights: InsightsAnalyzer): List<MissionProgress> {
        val today = insights.dayOf(nowMillis)
        val sessions = data.sessions.filter { insights.dayOf(it.timestampMillis) == today }
        val attempts = data.attempts.filter { insights.dayOf(it.timestampMillis) == today }.sortedBy { it.timestampMillis }
        return forDay(today, data).map { mission ->
            val value = when (mission.kind) {
                MissionKind.CHALLENGES -> sessions.size
                MissionKind.CORRECT -> attempts.count { it.correct }
                MissionKind.RUN -> attempts.longestRun()
                MissionKind.SUBJECT -> sessions.count { it.subject == mission.subject }
                MissionKind.PERFECT -> sessions.count { it.answered >= PracticeCoordinator.MIN_PERFECT && it.correct == it.answered }
            }
            MissionProgress(mission, value.coerceAtMost(mission.target))
        }
    }

    /** Pays the missions completed since the last call. Called when a session finishes. */
    fun claim(data: AppData, nowMillis: Long, insights: InsightsAnalyzer): Pair<AppData, MissionReward> {
        val today = insights.dayOf(nowMillis).toString()
        val log = if (data.missions.day == today) data.missions else MissionLog(today)
        val progress = progress(data, nowMillis, insights)
        val newlyDone = progress.indices.filter { progress[it].done && it !in log.claimed }
        val claimed = log.claimed + newlyDone
        val allDone = newlyDone.isNotEmpty() && claimed.size == COUNT
        val stars = newlyDone.size * STARS_PER_MISSION + if (allDone) ALL_DONE_STARS else 0
        val newData = data.copy(
            missions = log.copy(claimed = claimed),
            stats = data.stats.copy(bonusStars = data.stats.bonusStars + stars),
            island = if (allDone) data.island.copy(tickets = (data.island.tickets + 1).coerceAtMost(Island.MAX_TICKETS)) else data.island,
        )
        return newData to MissionReward(newlyDone.map { progress[it].mission }, stars, allDone, allDone)
    }

    private fun List<Attempt>.longestRun(): Int {
        var best = 0
        var run = 0
        forEach {
            run = if (it.correct) run + 1 else 0
            best = maxOf(best, run)
        }
        return best
    }
}
