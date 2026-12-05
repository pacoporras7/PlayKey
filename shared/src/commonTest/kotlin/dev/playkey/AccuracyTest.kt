package dev.playkey

import dev.playkey.engine.SkillInsight
import dev.playkey.engine.accuracy
import dev.playkey.model.Attempt
import dev.playkey.model.Skill
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccuracyTest {
    private fun attempts(right: Int, wrong: Int): List<Attempt> =
        List(right) { attempt(true) } + List(wrong) { attempt(false) }

    private fun attempt(correct: Boolean) = Attempt(skill = Skill.ADDITION, difficulty = 1, correct = correct, timestampMillis = 0L, responseMillis = 1_000L)

    @Test
    fun accuracyIsNullWithoutAnswers() {
        assertNull(emptyList<Attempt>().accuracy())
    }

    @Test
    fun accuracyIsTheShareOfRightAnswers() {
        assertEquals(0.75, attempts(3, 1).accuracy())
        assertEquals(0.0, attempts(0, 4).accuracy())
    }

    @Test
    fun needsHelpAndStrengthUseTheNamedThresholds() {
        fun insight(answered: Int, accuracy: Double?) = SkillInsight(Skill.ADDITION, 1.0, 1, answered, accuracy, null)
        assertTrue(insight(3, SkillInsight.NEEDS_HELP_BELOW - 0.01).needsHelp)
        assertFalse(insight(3, SkillInsight.NEEDS_HELP_BELOW).needsHelp)
        assertFalse(insight(2, 0.0).needsHelp)
        assertTrue(insight(5, SkillInsight.STRENGTH_FROM).isStrength)
        assertFalse(insight(4, 1.0).isStrength)
    }
}
