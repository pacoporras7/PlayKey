package dev.playkey

import dev.playkey.content.QuestionBank
import dev.playkey.engine.TypedAnswers
import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppLanguage
import dev.playkey.model.Exercise
import dev.playkey.model.Skill
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** Reading comprehension texts and the "answer by typing" mode. */
class ReadingAndTypingTest {
    @Test
    fun everyYearFromFirstToSixthHasReadingInBothLanguages() {
        AppLanguage.entries.forEach { language ->
            val reading = QuestionBank.questions(language).filter { it.skill == Skill.READING }
            (1..6).forEach { grade -> assertTrue(reading.count { it.grade == grade } >= 6, "$language year $grade") }
            reading.forEach { q ->
                assertTrue("\n\n" in q.prompt, q.prompt)
                assertEquals(3, q.wrong.distinct().size, q.prompt)
                assertTrue(q.correct !in q.wrong, q.prompt)
            }
        }
    }

    private fun choice(prompt: String, answer: String, vararg wrong: String) =
        Exercise(Skill.ADDITION, 1, prompt, AnswerFormat.MultipleChoice(listOf(answer) + wrong), answer)

    @Test
    fun sumsAreTypedAndQuestionsThatNeedTheOptionsStayAsTheyAre() {
        assertIs<AnswerFormat.NumberInput>(TypedAnswers.adapt(choice("17 + 28 = ?", "45", "35", "44", "46"), AppLanguage.ENGLISH, false).format)
        assertIs<AnswerFormat.MultipleChoice>(TypedAnswers.adapt(choice("Which number is even?", "4", "3", "5", "7"), AppLanguage.ENGLISH, false).format)
        assertIs<AnswerFormat.MultipleChoice>(TypedAnswers.adapt(choice("What is the capital of France?", "Paris", "Rome", "Madrid", "Berlin"), AppLanguage.ENGLISH, true).format)
    }

    @Test
    fun spellingBecomesADictationOnlyWhereTheDeviceCanSpeak() {
        val spelling = choice("¿Qué palabra está bien escrita?", "vaca", "baca", "vacca", "baka")
        val dictation = TypedAnswers.adapt(spelling, AppLanguage.SPANISH, canDictate = true)
        assertIs<AnswerFormat.TextInput>(dictation.format)
        assertEquals("vaca", dictation.spoken)
        assertTrue(dictation.isCorrect(" Vaca "))
        assertEquals(spelling, TypedAnswers.adapt(spelling, AppLanguage.SPANISH, canDictate = false))
    }
}
