package dev.playkey

import dev.playkey.data.AppDataRepository
import dev.playkey.data.MemoryKeyValueStore
import dev.playkey.engine.PracticeCoordinator
import dev.playkey.model.AppData
import dev.playkey.model.ChildProfile
import dev.playkey.model.Subject
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeFlowTest {

    @Test
    fun perfectSessionUnlocksPlayTimeAndIsSaved() {
        val coordinator = PracticeCoordinator(random = Random(11))
        var data = AppData(child = ChildProfile("Ana", 8, 3))
        val now = 1_700_000_000_000L
        var state = coordinator.start(data, Subject.MATH, now)

        while (true) {
            val (answered, newData) = coordinator.submit(state, data, state.exercise.answer, now + 1_000)
            data = newData
            state = answered
            if (state.isLast) break
            state = coordinator.next(state, data, now + 2_000)
        }
        val (outcome, finalData) = coordinator.finish(state, data, now + 3_000)

        assertEquals(data.settings.exercisesPerSession, outcome.correct)
        assertTrue(outcome.reward.passed)
        assertTrue(outcome.reward.grantedMinutes >= data.settings.exercisesPerSession * data.settings.minutesPerCorrect)
        assertTrue(finalData.unlockedUntilMillis > now)
        assertTrue(outcome.ratingAfter > outcome.ratingBefore)

        val repository = AppDataRepository(MemoryKeyValueStore())
        repository.save(finalData)
        assertEquals(finalData, repository.load())
    }

    @Test
    fun wrongAnswerRecordsTheMistake() {
        val coordinator = PracticeCoordinator(random = Random(2))
        val data = AppData(child = ChildProfile("Leo", 7, 2))
        val state = coordinator.start(data, Subject.MATH, 0)
        val (feedbackState, newData) = coordinator.submit(state, data, "-1", 500)
        assertEquals(false, feedbackState.feedback?.correct)
        assertTrue(newData.attempts.single().mistake != null)
    }
}
