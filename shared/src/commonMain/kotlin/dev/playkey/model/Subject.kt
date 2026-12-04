package dev.playkey.model

import kotlinx.serialization.Serializable

/** A school subject the child can practise before unlocking play time. */
@Serializable
enum class Subject {
    MATH,
    LOGIC,
    LANGUAGE,
    SCIENCE,
}

/**
 * A fine-grained skill inside a [Subject], taught from [minGrade] to [maxGrade].
 *
 * Grades follow the Spanish school system: 0 is the last year of Infantil (age 5),
 * 1..6 are the six years of Primaria (ages 6 to 12).
 * Difficulty adapts per skill, and parent insights are reported per skill.
 */
@Serializable
enum class Skill(val subject: Subject, val minGrade: Int, val maxGrade: Int = Grades.MAX) {
    NUMBERS(Subject.MATH, 0),
    ADDITION(Subject.MATH, 0),
    SUBTRACTION(Subject.MATH, 0),
    MULTIPLICATION(Subject.MATH, 2),
    DIVISION(Subject.MATH, 3),
    FRACTIONS(Subject.MATH, 3),
    DECIMALS(Subject.MATH, 4),
    PERCENTAGES(Subject.MATH, 5),
    POWERS(Subject.MATH, 6),
    MEASUREMENT(Subject.MATH, 1),
    GEOMETRY(Subject.MATH, 0),

    NUMBER_SEQUENCES(Subject.LOGIC, 0),
    LETTER_PATTERNS(Subject.LOGIC, 0),
    COMPARISONS(Subject.LOGIC, 0),

    LETTERS_AND_SOUNDS(Subject.LANGUAGE, 0, 1),
    SPELLING(Subject.LANGUAGE, 1),
    VOCABULARY(Subject.LANGUAGE, 0),
    GRAMMAR(Subject.LANGUAGE, 1),
    /** Short texts with questions about them. */
    READING(Subject.LANGUAGE, 1),

    NATURE(Subject.SCIENCE, 0),
    HUMAN_BODY(Subject.SCIENCE, 0),
    EARTH_AND_SPACE(Subject.SCIENCE, 0),
    SOCIETY(Subject.SCIENCE, 1),
    ;

    fun isTaughtIn(grade: Int): Boolean = grade in minGrade..maxGrade

    companion object {
        fun forSubject(subject: Subject, grade: Int): List<Skill> =
            entries.filter { it.subject == subject && it.isTaughtIn(grade) }
    }
}

/** School years: 0 = Infantil 5 años, 1..6 = 1º..6º de Primaria. */
object Grades {
    const val MIN = 0
    const val MAX = 6
    const val MIN_AGE = 4
    const val MAX_AGE = 12

    /** Usual school year for an age: 5 years → Infantil, 6 → 1º, ..., 11 → 6º. */
    fun forAge(age: Int): Int = (age - 5).coerceIn(MIN, MAX)
}
