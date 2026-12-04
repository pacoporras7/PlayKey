package dev.playkey.engine

import dev.playkey.model.AppLanguage
import dev.playkey.model.Exercise
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import kotlin.random.Random

/** Creates an exercise for a skill at a grade and difficulty. */
fun interface ExerciseGenerator {
    fun generate(request: ExerciseRequest): Exercise
}

data class ExerciseRequest(
    val skill: Skill,
    val grade: Int,
    val difficulty: Int,
    val language: AppLanguage,
    val random: Random,
    /** Questions already shown in this session ([dev.playkey.model.Exercise.key]), so they do not repeat. */
    val recentPrompts: Set<String> = emptySet(),
    /** Questions asked on earlier days, oldest first. Bank questions not in it are preferred. */
    val history: List<String> = emptyList(),
)

/** Routes each skill to the generator that knows how to build it. */
class ExerciseFactory(
    private val math: ExerciseGenerator = MathGenerator(),
    private val logic: ExerciseGenerator = LogicGenerator(),
    private val bank: ExerciseGenerator = QuestionBankGenerator(),
) : ExerciseGenerator {
    override fun generate(request: ExerciseRequest): Exercise = when (request.skill) {
        Skill.NUMBERS,
        Skill.ADDITION,
        Skill.SUBTRACTION,
        Skill.MULTIPLICATION,
        Skill.DIVISION,
        Skill.FRACTIONS,
        Skill.DECIMALS,
        Skill.PERCENTAGES,
        Skill.POWERS,
        Skill.MEASUREMENT,
        -> math.generate(request)

        Skill.NUMBER_SEQUENCES,
        Skill.LETTER_PATTERNS,
        Skill.COMPARISONS,
        -> logic.generate(request)

        Skill.GEOMETRY,
        Skill.LETTERS_AND_SOUNDS,
        Skill.SPELLING,
        Skill.VOCABULARY,
        Skill.GRAMMAR,
        Skill.NATURE,
        Skill.HUMAN_BODY,
        Skill.EARTH_AND_SPACE,
        Skill.SOCIETY,
        -> bank.generate(request)
    }
}

/** Picks [count] distinct wrong options, keeping the most informative ones first. */
internal fun buildOptions(
    correct: String,
    distractors: List<String>,
    random: Random,
    count: Int = 3,
): List<String> {
    val wrong = distractors.distinct().filter { it != correct }.take(count)
    return (wrong + correct).shuffled(random)
}

internal fun AppLanguage.pick(english: String, spanish: String): String =
    if (this == AppLanguage.SPANISH) spanish else english

/** Records a predicted wrong answer; when two misconceptions give the same number, the first one wins. */
internal fun MutableMap<String, MistakeKind>.offer(answer: String, kind: MistakeKind) {
    if (answer !in this) put(answer, kind)
}
