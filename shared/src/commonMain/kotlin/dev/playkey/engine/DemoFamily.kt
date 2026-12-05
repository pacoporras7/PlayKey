package dev.playkey.engine

import dev.playkey.model.Accessory
import dev.playkey.model.ActivityEvent
import dev.playkey.model.ActivityKind
import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppData
import dev.playkey.model.AppLanguage
import dev.playkey.model.Avatar
import dev.playkey.model.ChildProfile
import dev.playkey.model.Family
import dev.playkey.model.Hat
import dev.playkey.model.Subject
import kotlin.random.Random

/**
 * A believable family for the demo mode: two weeks of challenges played through the real
 * practice engine (mostly right, some wrong), so levels, stickers, medals, the island, the
 * adventure map, the weekly boss and the parent's report all have something to show.
 * It lives only in memory and never touches the real family.
 */
object DemoFamily {
    private const val HOUR = 3_600_000L
    private const val DAYS = 13

    /** Play time the demo child still has, so the countdown is visible on the home screen. */
    private const val DEMO_MINUTES_LEFT = 25

    fun build(nowMillis: Long, language: AppLanguage): Family {
        val name = if (language == AppLanguage.SPANISH) "Martina" else "Emma"
        var data = AppData(child = ChildProfile(name, 8, 3), language = language)
        val coordinator = PracticeCoordinator(random = Random(42))
        val random = Random(7)
        for (daysAgo in DAYS downTo 0) {
            repeat(2) { session ->
                val time = if (daysAgo == 0) nowMillis - (3 - session) * HOUR else nowMillis - daysAgo * InsightsAnalyzer.DAY_MILLIS + session * 2 * HOUR
                val subject = Subject.entries[(daysAgo + session) % Subject.entries.size]
                data = play(coordinator, data, subject, time, daily = session == 0, random)
            }
        }
        data = FamilyGoals.add(data, if (language == AppLanguage.SPANISH) "Ir al parque" else "A trip to the park", 20, nowMillis - 5 * InsightsAnalyzer.DAY_MILLIS)
        data = FamilyGoals.add(data, if (language == AppLanguage.SPANISH) "Peli en familia" else "Family movie", 150, nowMillis - InsightsAnalyzer.DAY_MILLIS)
        data = data.copy(
            child = data.child?.copy(avatar = Avatar(color = 3, hat = Hat.CAP, accessory = Accessory.GLASSES)),
            unlockedUntilMillis = nowMillis + DEMO_MINUTES_LEFT * PracticeCoordinator.MINUTE_MILLIS,
            activity = (data.activity + ActivityEvent(ActivityKind.GIVEN, nowMillis - 26 * HOUR, 15)).sortedBy { it.timestampMillis },
        )
        return Family(children = listOf(data), language = language, tourSeen = true, parentTourSeen = true)
    }

    /** Plays one whole challenge: about four answers in five right. */
    private fun play(coordinator: PracticeCoordinator, start: AppData, subject: Subject, time: Long, daily: Boolean, random: Random): AppData {
        var data = start
        var state = coordinator.start(data, subject, time).copy(daily = daily)
        var guard = 0
        while (guard++ < 40) {
            if (state.showLesson) state = coordinator.dismissLesson(state, time)
            val exercise = state.exercise
            val answer = if (random.nextFloat() < 0.8f) {
                exercise.answer
            } else {
                (exercise.format as? AnswerFormat.MultipleChoice)?.options?.firstOrNull { !exercise.isCorrect(it) }
                    ?: ((exercise.answer.toIntOrNull() ?: 0) + 1).toString()
            }
            val (answered, newData) = coordinator.submit(state, data, answer, time)
            data = newData
            state = answered
            if (state.isLast) break
            state = coordinator.next(state, data, time)
        }
        val (outcome, finished) = coordinator.finish(state, data, time)
        val earned = outcome.reward.grantedMinutes
        return if (earned > 0) finished.copy(activity = finished.activity + ActivityEvent(ActivityKind.EARNED, time, earned)) else finished
    }
}
