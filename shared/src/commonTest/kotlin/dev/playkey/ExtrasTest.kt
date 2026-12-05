package dev.playkey

import dev.playkey.engine.AdaptiveEngine
import dev.playkey.engine.Diplomas
import dev.playkey.engine.ExerciseFactory
import dev.playkey.engine.ExerciseGenerator
import dev.playkey.engine.LightningRound
import dev.playkey.engine.PracticeCoordinator
import dev.playkey.engine.Season
import dev.playkey.engine.Seasons
import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppData
import dev.playkey.model.ChildProfile
import dev.playkey.model.Difficulty
import dev.playkey.model.Exercise
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import dev.playkey.model.SkillState
import dev.playkey.model.Subject
import kotlinx.datetime.LocalDate
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Lightning round, diplomas, seasons and the breathing break trigger. */
class ExtrasTest {
    private val child = ChildProfile("Ana", 8, 3)
    private val now = 1_796_292_000_000L

    @Test
    fun lightningQuestionsAreAlwaysMultipleChoiceWithTheAnswerInside() {
        val data = AppData(child = child)
        val factory = ExerciseFactory()
        val random = Random(5)
        repeat(60) {
            val q = LightningRound.question(data, factory, random, emptySet())
            val options = (q.format as AnswerFormat.MultipleChoice).options
            assertTrue(q.answer in options, "the answer is offered: ${q.prompt}")
            assertEquals(options.size, options.toSet().size, "no repeated options: $options")
            assertTrue(q.skill in LightningRound.skills(child.grade))
        }
    }

    @Test
    fun typedQuestionsGetFourOptionsUsingKnownMistakes() {
        val typed = Exercise(Skill.ADDITION, 3, "17 + 28 = ?", AnswerFormat.NumberInput, "45", mistakeHints = mapOf("35" to MistakeKind.FORGOT_CARRY))
        val options = (LightningRound.asChoice(typed, Random(1)).format as AnswerFormat.MultipleChoice).options
        assertEquals(4, options.size)
        assertTrue("45" in options && "35" in options)
    }

    @Test
    fun lightningKeepsTheRecordAndPaysStarsWithoutTouchingLevels() {
        val data = AppData(child = child)
        val (first, record) = LightningRound.record(data, 12)
        assertTrue(record)
        assertEquals(12, first.lightning.best)
        assertEquals(12 / LightningRound.ANSWERS_PER_STAR, first.stats.bonusStars)
        val (second, again) = LightningRound.record(first, 7)
        assertFalse(again)
        assertEquals(12, second.lightning.best)
        assertEquals(2, second.lightning.played)
        assertEquals(data.skills, second.skills)
    }

    @Test
    fun reachingLevelFiveWinsADiplomaWithItsDate() {
        var n = 0
        val generator = ExerciseGenerator { r ->
            n++
            Exercise(r.skill, r.difficulty, "q$n", AnswerFormat.NumberInput, "1")
        }
        val coordinator = PracticeCoordinator(factory = generator, random = Random(2))
        val almost = SkillState(level = Difficulty.MAX - 1, upStreak = AdaptiveEngine.STEP_UP_STREAK - 1)
        val data = AppData(child = child, skills = Skill.forSubject(Subject.MATH, child.grade).associateWith { almost })
        val state = coordinator.start(data, Subject.MATH, now)
        val (_, after) = coordinator.submit(state, data, "1", now)
        val diploma = Diplomas.list(after).single()
        assertEquals(state.exercise.skill, diploma.skill)
        assertEquals(now, diploma.wonAtMillis)
    }

    @Test
    fun skillsAlreadyAtTheTopShowADiplomaWithoutDate() {
        val data = AppData(child = child, skills = mapOf(Skill.ADDITION to SkillState(level = Difficulty.MAX)))
        assertEquals(listOf(Diplomas.Diploma(Skill.ADDITION, child.grade, null)), Diplomas.list(data))
    }

    @Test
    fun theIslandCelebratesTheSeasons() {
        assertEquals(Season.WINTER_HOLIDAYS, Seasons.of(LocalDate(2026, 12, 3)))
        assertEquals(Season.WINTER_HOLIDAYS, Seasons.of(LocalDate(2027, 1, 6)))
        assertEquals(Season.NONE, Seasons.of(LocalDate(2027, 1, 7)))
        assertEquals(Season.AUTUMN, Seasons.of(LocalDate(2026, 10, 31)))
        assertEquals(Season.SPRING, Seasons.of(LocalDate(2026, 4, 10)))
        assertEquals(Season.SUMMER, Seasons.of(LocalDate(2026, 8, 1)))
    }

    @Test
    fun twoMissesInARowOfferABreathingBreak() {
        val coordinator = PracticeCoordinator(random = Random(9))
        var data = AppData(child = child)
        var state = coordinator.start(data, Subject.MATH, now)
        val (first, d1) = coordinator.submit(state, data, "wrong", now)
        assertEquals(1, first.missStreak)
        data = d1
        state = coordinator.next(first, data, now)
        val (second, d2) = coordinator.submit(state, data, "wrong", now)
        assertEquals(2, second.missStreak)
        state = coordinator.next(second, d2, now)
        val (third, _) = coordinator.submit(state, d2, state.exercise.answer, now)
        assertEquals(0, third.missStreak)
    }
}
