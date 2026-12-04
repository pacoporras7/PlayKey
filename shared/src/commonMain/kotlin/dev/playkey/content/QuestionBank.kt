package dev.playkey.content

import dev.playkey.model.AppLanguage
import dev.playkey.model.Skill

/** A hand-written multiple-choice question for one exact school year. */
data class BankQuestion(
    val skill: Skill,
    /** 0 = Infantil (5 años), 1..6 = 1º..6º de Primaria. */
    val grade: Int,
    val difficulty: Int,
    val prompt: String,
    val correct: String,
    val wrong: List<String>,
    val hint: String? = null,
)

/**
 * Language, science and geometry questions: a few hundred written by hand plus thousands
 * built from fact tables and word lists ([ScienceFacts], [SocietyAndShapes], [SpanishLanguage],
 * [EnglishLanguage]), so a child meets different questions every day.
 * Language questions are written separately for each app language;
 * science and geometry are written once with both translations side by side.
 */
object QuestionBank {
    private val english by lazy {
        EnglishQuestions.all + BilingualQuestions.english +
            ScienceFacts.built.english + SocietyAndShapes.built.english + EnglishLanguage.built.english
    }
    private val spanish by lazy {
        SpanishQuestions.all + BilingualQuestions.spanish +
            ScienceFacts.built.spanish + SocietyAndShapes.built.spanish + SpanishLanguage.built.spanish
    }

    fun questions(language: AppLanguage): List<BankQuestion> = when (language) {
        AppLanguage.ENGLISH -> english
        AppLanguage.SPANISH -> spanish
    }
}

/** Small DSL so the question lists stay readable. */
internal class QuestionListBuilder {
    private val questions = mutableListOf<BankQuestion>()

    fun q(
        skill: Skill,
        grade: Int,
        difficulty: Int,
        prompt: String,
        correct: String,
        vararg wrong: String,
        hint: String? = null,
    ) {
        questions += BankQuestion(skill, grade, difficulty, prompt, correct, wrong.toList(), hint)
    }

    fun build(): List<BankQuestion> = questions.toList()
}

internal fun questionList(block: QuestionListBuilder.() -> Unit): List<BankQuestion> =
    QuestionListBuilder().apply(block).build()

/**
 * Builds the same question in both languages.
 * Each text is "prompt | correct | wrong | wrong | wrong".
 */
internal class BilingualListBuilder {
    val english = mutableListOf<BankQuestion>()
    val spanish = mutableListOf<BankQuestion>()

    fun b(skill: Skill, grade: Int, difficulty: Int, en: String, es: String) {
        english += parse(skill, grade, difficulty, en)
        spanish += parse(skill, grade, difficulty, es)
    }

    private fun parse(skill: Skill, grade: Int, difficulty: Int, text: String): BankQuestion {
        val parts = text.split("|").map { it.trim() }
        require(parts.size == 5) { "Expected prompt, correct and three wrong answers: $text" }
        return BankQuestion(skill, grade, difficulty, parts[0], parts[1], parts.drop(2))
    }
}
