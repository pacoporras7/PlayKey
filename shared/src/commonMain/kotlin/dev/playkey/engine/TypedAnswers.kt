package dev.playkey.engine

import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppLanguage
import dev.playkey.model.Exercise

/**
 * "Answer by typing": when the parent turns it on, questions that make sense without options
 * are asked without them, so the child cannot find the answer by ruling options out.
 * - sums and other questions whose answer is a number are typed on the keypad;
 * - "which word is spelt correctly?" becomes a dictation: the voice says the word and the child
 *   types it (only where the device can speak);
 * - "what is the plural of ...?" is typed.
 * Everything else (reading, science facts, questions that need the options) stays as it is.
 */
object TypedAnswers {
    private val spellingPrompts = setOf("¿Qué palabra está bien escrita?", "Which word is spelt correctly?")
    private val pluralPrompts = listOf("¿Cuál es el plural de", "What is the plural of")
    private val countPrompts = listOf("¿Cuánt", "How many", "How much")
    /** Words that mean the options are needed to answer. */
    private val needsOptions = listOf("cuál", "cual ", "which", "these", "estos", "estas", "mayor", "menor", "bigger", "smaller", "odd", "even", "par", "impar")

    fun adapt(exercise: Exercise, language: AppLanguage, canDictate: Boolean): Exercise {
        if (exercise.format !is AnswerFormat.MultipleChoice) return exercise
        val prompt = exercise.prompt
        return when {
            prompt in spellingPrompts && canDictate && ' ' !in exercise.answer.trim() -> exercise.copy(
                prompt = if (language == AppLanguage.SPANISH) "Escucha y escribe la palabra" else "Listen and write the word",
                format = AnswerFormat.TextInput,
                spoken = exercise.answer,
            )
            pluralPrompts.any { prompt.startsWith(it) } -> exercise.copy(format = AnswerFormat.TextInput)
            exercise.answer.trim().toIntOrNull() != null && looksLikeACalculation(prompt) -> exercise.copy(format = AnswerFormat.NumberInput)
            else -> exercise
        }
    }

    private fun looksLikeACalculation(prompt: String): Boolean {
        val lower = prompt.lowercase()
        if (needsOptions.any { it in lower }) return false
        return '=' in prompt || countPrompts.any { prompt.startsWith(it) }
    }
}
