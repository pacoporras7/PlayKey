package dev.playkey.model

import kotlinx.serialization.Serializable

/** How the child answers an exercise. */
@Serializable
sealed interface AnswerFormat {
    /** Tap one of the given options. */
    @Serializable
    data class MultipleChoice(val options: List<String>) : AnswerFormat

    /** Type a whole number on the on-screen keypad. */
    @Serializable
    data object NumberInput : AnswerFormat

    /** Type a word with the keyboard ("answer by typing" and dictation). */
    @Serializable
    data object TextInput : AnswerFormat
}

/**
 * One question shown to the child.
 *
 * @property difficulty level from [Difficulty.MIN] to [Difficulty.MAX] inside the child's grade.
 * @property mistakeHints maps a specific wrong answer to the misconception it reveals,
 * for example `"35"` → [MistakeKind.FORGOT_CARRY] when 17 + 28 is answered without carrying.
 */
@Serializable
data class Exercise(
    val skill: Skill,
    val difficulty: Int,
    val prompt: String,
    val format: AnswerFormat,
    val answer: String,
    val hint: String? = null,
    val mistakeHints: Map<String, MistakeKind> = emptyMap(),
    /** What the voice says instead of the prompt: the word of a dictation. */
    val spoken: String? = null,
) {
    fun isCorrect(given: String): Boolean = normalize(given) == normalize(answer)

    /** Identifies the question: two questions with the same prompt but a different answer are different questions. */
    val key: String get() = questionKey(prompt, answer)

    private fun normalize(value: String) = value.trim().lowercase()
}

fun questionKey(prompt: String, answer: String): String = "$prompt\u001F$answer"

object Difficulty {
    const val MIN = 1
    const val MAX = 5
}

/**
 * Typical misconceptions the "mistake detective" can recognise.
 * They are shown to parents so they know *why* the child fails, not only *that* they fail.
 */
enum class MistakeKind {
    FORGOT_CARRY,
    BORROWING_ERROR,
    WRONG_OPERATION,
    OFF_BY_ONE,
    MULTIPLICATION_TABLE,
    REMAINDER_IGNORED,
    FRACTION_PARTS_CONFUSED,
    SIGN_CONFUSED,
    DECIMAL_PLACE,
    PERCENT_CONFUSED,
    POWER_CONFUSED,
    UNIT_CONVERSION,
    AREA_PERIMETER_CONFUSED,
    PLACE_VALUE,
    PATTERN_STEP,
    SPELLING_RULE,
    WORD_MEANING,
    GRAMMAR_RULE,
    READING_DETAIL,
    FACT_RECALL,
    GUESSING,
}
