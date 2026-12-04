package dev.playkey

import dev.playkey.content.Lessons
import dev.playkey.data.AppDataRepository
import dev.playkey.data.MemoryKeyValueStore
import dev.playkey.engine.InsightsAnalyzer
import dev.playkey.engine.MistakeCoach
import dev.playkey.engine.PracticeCoordinator
import dev.playkey.engine.PracticeState
import dev.playkey.engine.QuestionSource
import dev.playkey.engine.SpacedReview
import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppData
import dev.playkey.model.AppLanguage
import dev.playkey.model.Attempt
import dev.playkey.model.ChildProfile
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import dev.playkey.model.Subject
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The three learning features: spaced review, the mistake coach and read-aloud text. */
class LearningLoopTest {
    private val day = InsightsAnalyzer.DAY_MILLIS
    private val start = 1_700_000_000_000L
    private val child = ChildProfile("Ana", 8, 3)

    @Test
    fun wrongAnswerComesBackAfterOneThreeAndSevenDaysThenIsRecovered() {
        val coordinator = PracticeCoordinator(random = Random(1))
        var data = AppData(child = child)
        val first = coordinator.start(data, Subject.MATH, start)
        data = coordinator.submit(first, data, "-1", start).second
        val saved = data.reviews.single()
        assertEquals(first.exercise.prompt, saved.exercise.prompt)
        assertTrue(SpacedReview.due(data, Subject.MATH, 3, start + day / 2).isEmpty(), "not due before one day")

        var now = start
        var recovered = false
        for (waitDays in SpacedReview.INTERVAL_DAYS) {
            now += waitDays * day
            val session = coordinator.start(data, Subject.MATH, now)
            val review = session.firstReview(coordinator, data, now)
            assertEquals(saved.exercise.prompt, review.exercise.prompt)
            val (answered, newData) = coordinator.submit(review, data, review.exercise.answer, now)
            data = newData
            recovered = answered.feedback!!.recovered
        }
        assertTrue(recovered)
        assertTrue(data.reviews.isEmpty())
    }

    @Test
    fun wrongReviewStartsAgainFromOneDay() {
        val coordinator = PracticeCoordinator(random = Random(2))
        var data = AppData(child = child)
        val first = coordinator.start(data, Subject.MATH, start)
        data = coordinator.submit(first, data, "-1", start).second
        val now = start + day
        val review = coordinator.start(data, Subject.MATH, now).firstReview(coordinator, data, now)
        data = coordinator.submit(review, data, "-1", now).second
        assertEquals(0, data.reviews.single().stage)
        assertEquals(now + day, data.reviews.single().dueAtMillis)
    }

    @Test
    fun repeatedMistakeGetsLessonTargetedQuestionsAndIsFixed() {
        val coordinator = PracticeCoordinator(random = Random(3))
        var data = AppData(
            child = child,
            attempts = List(2) {
                Attempt(Skill.ADDITION, 3, correct = false, timestampMillis = start - it * 1_000, responseMillis = 4_000, mistake = MistakeKind.FORGOT_CARRY)
            },
        )
        var state = coordinator.start(data, Subject.MATH, start)
        assertTrue(state.showLesson)
        assertEquals(MistakeKind.FORGOT_CARRY, state.fix?.kind)
        assertNotNull(Lessons.forMistake(MistakeKind.FORGOT_CARRY, AppLanguage.SPANISH))

        state = coordinator.dismissLesson(state, start)
        repeat(MistakeCoach.TARGETED_QUESTIONS) { index ->
            assertEquals(QuestionSource.TARGETED, state.source)
            assertEquals(Skill.ADDITION, state.exercise.skill)
            assertTrue(MistakeKind.FORGOT_CARRY in state.exercise.mistakeHints.values, "question does not test carrying: ${state.exercise.prompt}")
            (state.exercise.format as? AnswerFormat.MultipleChoice)?.let { choice ->
                val trap = state.exercise.mistakeHints.entries.first { it.value == MistakeKind.FORGOT_CARRY }.key
                assertTrue(trap in choice.options, "the carry trap $trap is not offered")
            }
            val (answered, newData) = coordinator.submit(state, data, state.exercise.answer, start + index)
            data = newData
            state = if (index < MistakeCoach.TARGETED_QUESTIONS - 1) coordinator.next(answered, data, start + index) else answered
        }
        assertEquals(MistakeKind.FORGOT_CARRY, state.feedback?.fixedMistake)
        assertTrue(data.fixes.single().isFixed)

        while (!state.isLast) {
            state = coordinator.next(state, data, start + 10)
            val (answered, newData) = coordinator.submit(state, data, state.exercise.answer, start + 10)
            state = answered
            data = newData
        }
        val (outcome, _) = coordinator.finish(state, data, start + 20)
        assertEquals(MistakeKind.FORGOT_CARRY, outcome.fixedMistake)
        assertEquals(MistakeCoach.FIX_BONUS_MINUTES, outcome.reward.extraBonus)

        // Once fixed, the same old mistakes do not start a new lesson.
        assertNull(MistakeCoach.mistakeToFix(data, Subject.MATH, 3, start + 30))
    }

    @Test
    fun guessingAndSingleMistakesDoNotStartALesson() {
        val data = AppData(
            child = child,
            attempts = listOf(
                Attempt(Skill.ADDITION, 3, false, start, 1_000, MistakeKind.GUESSING),
                Attempt(Skill.ADDITION, 3, false, start, 1_000, MistakeKind.GUESSING),
                Attempt(Skill.SUBTRACTION, 3, false, start, 1_000, MistakeKind.BORROWING_ERROR),
            ),
        )
        assertNull(MistakeCoach.mistakeToFix(data, Subject.MATH, 3, start))
    }

    @Test
    fun everyCoachableMistakeHasALessonInBothLanguages() {
        for (kind in MistakeKind.entries.filter(MistakeCoach::isCoachable)) {
            for (language in AppLanguage.entries) {
                val lesson = Lessons.forMistake(kind, language)
                assertNotNull(lesson, "no lesson for $kind in $language")
                assertTrue(lesson.steps.isNotEmpty())
            }
        }
        assertEquals(listOf("2" to false, "7" to true), Lessons.segments("2[7]"))
    }

    @Test
    fun reviewsAndFixesSurviveSaving() {
        val coordinator = PracticeCoordinator(random = Random(4))
        var data = AppData(child = child)
        val state = coordinator.start(data, Subject.LANGUAGE, start)
        data = coordinator.submit(state, data, "wrong", start).second
        val repository = AppDataRepository(MemoryKeyValueStore())
        repository.save(data)
        assertEquals(data, repository.load())
        assertFalse(data.reviews.isEmpty())
    }


    /** Moves through the session until the first review question. */
    private fun PracticeState.firstReview(coordinator: PracticeCoordinator, data: AppData, now: Long): PracticeState {
        var state = this
        while (state.source != QuestionSource.REVIEW) {
            assertFalse(state.isLast, "no review in the session")
            state = coordinator.next(state, data, now)
        }
        return state
    }
}
