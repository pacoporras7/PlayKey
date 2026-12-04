package dev.playkey

import dev.playkey.engine.AdaptiveEngine
import dev.playkey.model.AppData
import dev.playkey.model.Skill
import dev.playkey.model.SkillState
import dev.playkey.model.Subject
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdaptiveEngineTest {
    private val engine = AdaptiveEngine()

    @Test
    fun everySkillStartsOnTheEasiestStep() {
        assertEquals(1, engine.nextDifficulty(SkillState()))
    }

    @Test
    fun threeCorrectInARowClimbOneStep() {
        var state = SkillState()
        repeat(2) { state = engine.update(state, engine.nextDifficulty(state), correct = true) }
        assertEquals(1, state.level, "two correct answers are not enough")
        state = engine.update(state, engine.nextDifficulty(state), correct = true)
        assertEquals(2, state.level)
        assertEquals(0, state.upStreak)
        assertTrue(state.rating > SkillState().rating)
    }

    @Test
    fun ladderClimbsOneStepAtATimeUpToTheTop() {
        var state = SkillState()
        val steps = mutableListOf(state.level)
        repeat(30) {
            state = engine.update(state, engine.nextDifficulty(state), correct = true)
            steps += state.level
        }
        assertEquals(5, state.level)
        assertTrue(steps.zipWithNext().all { (a, b) -> b - a in 0..1 }, "never skips a step: $steps")
    }

    @Test
    fun twoMissesInARowGoOneStepBack() {
        var state = SkillState(level = 3)
        state = engine.update(state, 3, correct = false)
        assertEquals(3, state.level)
        state = engine.update(state, 3, correct = false)
        assertEquals(2, state.level)
    }

    @Test
    fun aCorrectAnswerResetsTheMissCount() {
        var state = SkillState(level = 3)
        state = engine.update(state, 3, correct = false)
        state = engine.update(state, 3, correct = true)
        state = engine.update(state, 3, correct = false)
        assertEquals(3, state.level)
    }

    @Test
    fun easyQuestionsDoNotCountTowardsClimbing() {
        var state = SkillState(level = 3)
        repeat(5) { state = engine.update(state, 1, correct = true) }
        assertEquals(3, state.level)
    }

    @Test
    fun wrongAnswersLowerRating() {
        val state = engine.update(SkillState(rating = 3.0), difficulty = 3, correct = false)
        assertTrue(state.rating < 3.0)
        assertEquals(listOf(false), state.recent)
    }

    @Test
    fun weakSkillsArePractisedMoreOften() {
        val weak = SkillState(rating = 1.0, answered = 10, correct = 2, recent = List(10) { it < 2 })
        val strong = SkillState(rating = 5.0, answered = 10, correct = 10, recent = List(10) { true })
        val data = AppData(
            skills = mapOf(
                Skill.ADDITION to weak,
                Skill.SUBTRACTION to strong,
                Skill.MULTIPLICATION to strong,
                Skill.DIVISION to strong,
                Skill.FRACTIONS to strong,
            ),
        )
        val random = Random(42)
        val picks = List(2_000) { engine.pickSkill(Subject.MATH, grade = 6, data = data, random = random) }
        val additionShare = picks.count { it == Skill.ADDITION }.toDouble() / picks.size
        val strongShare = picks.count { it == Skill.SUBTRACTION }.toDouble() / picks.size
        assertTrue(additionShare > 2 * strongShare, "weak skill ${additionShare * 100}% vs strong skill ${strongShare * 100}%")
    }

    @Test
    fun onlySkillsForTheGradeArePicked() {
        val random = Random(5)
        repeat(200) {
            val skill = engine.pickSkill(Subject.MATH, grade = 1, data = AppData(), random = random)
            assertTrue(skill.isTaughtIn(1), "$skill is not taught in 1º")
        }
    }
}
