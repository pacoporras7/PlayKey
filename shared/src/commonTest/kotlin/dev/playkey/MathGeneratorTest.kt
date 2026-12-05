package dev.playkey

import dev.playkey.engine.ExerciseFactory
import dev.playkey.engine.ExerciseRequest
import dev.playkey.engine.MathGenerator
import dev.playkey.engine.QuestionBankGenerator
import dev.playkey.engine.num
import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppLanguage
import dev.playkey.model.Exercise
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MathGeneratorTest {

    @Test
    fun addingWithoutCarryDropsTheCarriedOne() {
        assertEquals(35, MathGenerator.addWithoutCarry(17, 28))
        assertTrue(MathGenerator.needsCarry(17, 28))
        assertFalse(MathGenerator.needsCarry(12, 13))
    }

    @Test
    fun subtractingWithoutBorrowSubtractsSmallerDigit() {
        assertEquals(23, MathGenerator.subtractDigitsWithoutBorrow(42, 25))
        assertTrue(MathGenerator.needsBorrow(42, 25))
    }

    @Test
    fun forgettingToCarryIsDetected() {
        val random = Random(1)
        repeat(200) {
            val exercise = MathGenerator().generate(request(Skill.ADDITION, grade = 3, difficulty = 4, random))
            val (a, b) = exercise.prompt.removeSuffix(" = ?").split(" + ").map { part -> part.filter { it.isDigit() }.toInt() }
            if (MathGenerator.needsCarry(a, b)) {
                assertEquals(MistakeKind.FORGOT_CARRY, exercise.mistakeHint(MathGenerator.addWithoutCarry(a, b)))
            }
        }
    }

    @Test
    fun everyExerciseHasItsAnswerAmongTheOptions() {
        val random = Random(7)
        val factory = ExerciseFactory()
        for (language in AppLanguage.entries) for (grade in 0..6) for (skill in Skill.entries.filter { it.isTaughtIn(grade) }) for (difficulty in 1..5) repeat(5) {
            val exercise = factory.generate(ExerciseRequest(skill, grade, difficulty, language, random))
            val format = exercise.format
            if (format is AnswerFormat.MultipleChoice) {
                assertTrue(exercise.answer in format.options, "$skill g$grade d$difficulty: ${exercise.prompt}")
                assertTrue(format.options.size >= 2, "too few options for ${exercise.prompt}")
                assertEquals(format.options.size, format.options.distinct().size, "duplicate options for ${exercise.prompt}")
            }
            assertFalse(exercise.answer in exercise.mistakeHints, "answer listed as mistake: ${exercise.prompt}")
        }
    }

    @Test
    fun arithmeticAnswersAreRight() {
        val random = Random(3)
        repeat(100) {
            val exercise = MathGenerator().generate(request(Skill.DIVISION, grade = 4, difficulty = 3, random))
            val (dividend, divisor) = exercise.prompt.removeSuffix(" = ?").split(" ÷ ").map { it.toInt() }
            assertEquals(0, dividend % divisor)
            assertEquals((dividend / divisor).toString(), exercise.answer)
        }
    }

    @Test
    fun infantilSumsStayWithinTen() {
        val random = Random(11)
        repeat(300) {
            val exercise = MathGenerator().generate(request(Skill.ADDITION, grade = 0, difficulty = 5, random))
            assertTrue(exercise.answer.toInt() <= 10, "Infantil sum too big: ${exercise.prompt}")
        }
    }

    @Test
    fun olderChildrenGetBiggerNumbers() {
        val random = Random(12)
        val infantil = List(200) { MathGenerator().generate(request(Skill.ADDITION, 0, 3, random)).answer.toInt() }
        val fourth = List(200) { MathGenerator().generate(request(Skill.ADDITION, 4, 3, random)).answer.filter { it.isDigit() }.toInt() }
        assertTrue(infantil.max() <= 10)
        assertTrue(fourth.average() > 100, "4º sums average ${fourth.average()}")
    }

    @Test
    fun questionBankUsesTheChildsYear() {
        val random = Random(13)
        val bank = QuestionBankGenerator()
        val first = List(30) { bank.generate(request(Skill.NATURE, 0, 2, random)).prompt }.toSet()
        val sixth = List(30) { bank.generate(request(Skill.NATURE, 6, 2, random)).prompt }.toSet()
        assertTrue(first.intersect(sixth).isEmpty(), "Infantil and 6º share questions: ${first.intersect(sixth)}")
    }

    /** Typed answers are plain digits; multiple-choice labels use the language's number format. */
    private fun Exercise.mistakeHint(value: Int) =
        mistakeHints[value.toString()] ?: mistakeHints[AppLanguage.ENGLISH.num(value)]

    private fun request(skill: Skill, grade: Int, difficulty: Int, random: Random) =
        ExerciseRequest(skill, grade, difficulty, AppLanguage.ENGLISH, random)
}
