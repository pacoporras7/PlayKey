package dev.playkey.engine

import dev.playkey.content.BankQuestion
import dev.playkey.content.QuestionBank
import dev.playkey.model.AnswerFormat
import dev.playkey.model.Exercise
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import dev.playkey.model.questionKey
import kotlin.math.abs

/**
 * Serves language, science and geometry questions from [QuestionBank].
 *
 * The bank holds thousands of questions, most of them built from fact tables, so a child
 * meets different questions every day. The choice goes in this order:
 * 1. questions of the child's exact school year never asked lately (not in this session nor in [ExerciseRequest.history]);
 * 2. the same from the year below and the year above;
 * 3. questions of the exact year not asked in this session, the ones asked longest ago first.
 * Among them it picks the difficulty closest to the requested one.
 */
class QuestionBankGenerator(
    private val bank: QuestionBank = QuestionBank,
) : ExerciseGenerator {

    override fun generate(request: ExerciseRequest): Exercise {
        val all = bank.questions(request.language).filter { it.skill == request.skill }
        val byGrade = all.groupBy { it.grade }
        val earlier = request.history.withIndex().associate { (index, key) -> key to index }
        val exact = byGrade[request.grade].orEmpty()
        val neighbours = listOf(request.grade - 1, request.grade + 1).flatMap { byGrade[it].orEmpty() }

        fun BankQuestion.key() = questionKey(prompt, correct)
        fun List<BankQuestion>.unseen() = filter { it.key() !in request.recentPrompts && it.key() !in earlier }

        val candidates = exact.unseen().ifEmpty { null }
            ?: neighbours.unseen().ifEmpty { null }
            ?: exact.filter { it.key() !in request.recentPrompts }.oldestHalf { earlier[it.key()] ?: -1 }.ifEmpty { null }
            ?: all.filter { it.key() !in request.recentPrompts }.ifEmpty { null }
            ?: exact.ifEmpty { all }
        val bestDistance = candidates.minOf { abs(it.difficulty - request.difficulty) }
        val question = candidates.filter { abs(it.difficulty - request.difficulty) <= bestDistance }.random(request.random)
        return question.toExercise(request)
    }

    /** The half of the list that was asked longest ago. */
    private fun List<BankQuestion>.oldestHalf(age: (BankQuestion) -> Int): List<BankQuestion> =
        sortedBy(age).take((size + 1) / 2)

    private fun BankQuestion.toExercise(request: ExerciseRequest): Exercise {
        val mistake = when (skill) {
            Skill.SPELLING, Skill.LETTERS_AND_SOUNDS -> MistakeKind.SPELLING_RULE
            Skill.VOCABULARY -> MistakeKind.WORD_MEANING
            Skill.GRAMMAR -> MistakeKind.GRAMMAR_RULE
            else -> MistakeKind.FACT_RECALL
        }
        return Exercise(
            skill = skill,
            difficulty = difficulty,
            prompt = prompt,
            format = AnswerFormat.MultipleChoice(buildOptions(correct, wrong, request.random)),
            answer = correct,
            hint = hint,
            mistakeHints = wrong.associateWith { mistake },
        )
    }
}
