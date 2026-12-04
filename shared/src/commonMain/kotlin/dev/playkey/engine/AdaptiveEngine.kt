package dev.playkey.engine

import dev.playkey.model.AppData
import dev.playkey.model.Difficulty
import dev.playkey.model.Grades
import dev.playkey.model.Skill
import dev.playkey.model.SkillState
import dev.playkey.model.Subject
import kotlin.math.exp
import kotlin.random.Random

/**
 * Adapts difficulty to each child, skill by skill, inside the child's own school year.
 *
 * Questions follow a **difficulty ladder** of five steps ([Difficulty.MIN]..[Difficulty.MAX]).
 * Every skill starts on the first, easiest step. [STEP_UP_STREAK] correct answers in a row
 * climb one step, and [STEP_DOWN_MISSES] wrong answers in a row go back one, so a child
 * always moves from the easiest content of their year towards the hardest, never to another year.
 *
 * Alongside the ladder an Elo-style rating on the same 1..5 scale measures ability more finely.
 * The parent dashboard and the growth bonus use it.
 */
class AdaptiveEngine(
    private val learningRate: Double = 0.5,
) {

    /** Probability that a child with [rating] answers a question of [difficulty] correctly. */
    fun expectedSuccess(rating: Double, difficulty: Int): Double =
        1.0 / (1.0 + exp(difficulty - rating))

    /** New state after answering a question of [difficulty]: the rating moves and the ladder may change step. */
    fun update(state: SkillState, difficulty: Int, correct: Boolean, helped: Boolean = false): SkillState {
        val expected = expectedSuccess(state.rating, difficulty)
        val outcome = if (correct) 1.0 else 0.0
        val rating = (state.rating + learningRate * (outcome - expected)).coerceIn(MIN_RATING, MAX_RATING)
        return climb(state, difficulty, correct, helped).copy(
            rating = rating,
            answered = state.answered + 1,
            correct = state.correct + if (correct) 1 else 0,
            recent = (state.recent + correct).takeLast(SkillState.RECENT_WINDOW),
        )
    }

    /**
     * Moves along the ladder. A correct answer only counts towards climbing when the question
     * was at least as hard as the current step, so easy review questions cannot push the level up.
     * A right answer found with help (two options taken away) is good, but does not count for climbing.
     */
    private fun climb(state: SkillState, difficulty: Int, correct: Boolean, helped: Boolean): SkillState = when {
        correct && helped -> state.copy(downStreak = 0)
        correct && difficulty >= state.level -> {
            val streak = state.upStreak + 1
            if (streak >= STEP_UP_STREAK && state.level < Difficulty.MAX) {
                state.copy(level = state.level + 1, upStreak = 0, downStreak = 0)
            } else {
                state.copy(upStreak = streak.coerceAtMost(STEP_UP_STREAK), downStreak = 0)
            }
        }
        correct -> state.copy(downStreak = 0)
        else -> {
            val misses = state.downStreak + 1
            if (misses >= STEP_DOWN_MISSES && state.level > Difficulty.MIN) {
                state.copy(level = state.level - 1, upStreak = 0, downStreak = 0)
            } else {
                state.copy(downStreak = misses.coerceAtMost(STEP_DOWN_MISSES), upStreak = 0)
            }
        }
    }

    /** Difficulty of the next new question: the child's current step on the ladder. */
    fun nextDifficulty(state: SkillState): Int = state.level.coerceIn(Difficulty.MIN, Difficulty.MAX)

    /**
     * Chooses the next skill to practise inside [subject].
     * Weak and never-practised skills are picked more often, so practice goes where it helps most.
     */
    fun pickSkill(subject: Subject, grade: Int, data: AppData, random: Random, avoid: Skill? = null): Skill {
        val candidates = Skill.forSubject(subject, grade.coerceIn(Grades.MIN, Grades.MAX))
        val pool = if (candidates.size > 1 && avoid != null) candidates - avoid else candidates
        // Skills not practised in the last answers get more weight, so a challenge covers
        // the whole year over the days instead of always the same topics.
        val lately = data.attempts.takeLast(RECENT_ATTEMPTS).map { it.skill }.toSet()
        val weights = pool.map { weight(data.skillState(it)) * if (it in lately) 1.0 else FORGOTTEN_BOOST }
        var roll = random.nextDouble() * weights.sum()
        pool.forEachIndexed { index, skill ->
            roll -= weights[index]
            if (roll <= 0) return skill
        }
        return pool.last()
    }

    /** Overall level of a subject, as the average rating of its practised skills. */
    fun subjectRating(subject: Subject, grade: Int, data: AppData): Double {
        val practised = Skill.forSubject(subject, grade).map { data.skillState(it) }.filter { it.answered > 0 }
        return if (practised.isEmpty()) SkillState().rating else practised.map { it.rating }.average()
    }

    /** Average ladder step of a subject's skills, from 1.0 to 5.0. Shown on the child's map. */
    fun subjectLevel(subject: Subject, grade: Int, data: AppData): Double {
        val skills = Skill.forSubject(subject, grade)
        return if (skills.isEmpty()) 1.0 else skills.map { data.skillState(it).level }.average()
    }

    private fun weight(state: SkillState): Double {
        val accuracy = state.recentAccuracy ?: return 2.5
        return 1.0 + 2.0 * (1.0 - accuracy) + (MAX_RATING - state.rating) / MAX_RATING
    }

    companion object {
        private const val RECENT_ATTEMPTS = 40
        private const val FORGOTTEN_BOOST = 1.6
        const val MIN_RATING = 0.5
        const val MAX_RATING = 6.0

        /** Correct answers in a row needed to climb one step. */
        const val STEP_UP_STREAK = 3

        /** Wrong answers in a row that send the child one step back. */
        const val STEP_DOWN_MISSES = 2
    }
}
