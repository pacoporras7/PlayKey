package dev.playkey.engine

import dev.playkey.model.AnswerFormat
import dev.playkey.model.Exercise
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import kotlin.random.Random

/** Procedural logic puzzles: number sequences, letter patterns and comparisons. */
class LogicGenerator : ExerciseGenerator {

    override fun generate(request: ExerciseRequest): Exercise = when (request.skill) {
        Skill.NUMBER_SEQUENCES -> numberSequence(request)
        Skill.LETTER_PATTERNS -> letterPattern(request)
        Skill.COMPARISONS -> comparison(request)
        else -> error("LogicGenerator cannot build ${request.skill}")
    }

    private fun numberSequence(request: ExerciseRequest): Exercise {
        val random = request.random
        val start = random.nextInt(1, 5 + request.grade * 3)
        // Infantil counts one by one; from 1º the step grows with grade and difficulty.
        val maxStep = if (request.grade == 0) 1 else 1 + request.grade + request.difficulty
        val step = random.nextInt(1, maxStep + 1)
        val kind = when {
            request.difficulty >= 4 && request.grade >= 3 -> random.nextInt(3)
            request.difficulty >= 3 && request.grade >= 1 -> random.nextInt(2)
            else -> 0
        }
        val terms = mutableListOf(start)
        val secondStep = step + random.nextInt(1, 4)
        repeat(4) { index ->
            val last = terms.last()
            terms += when (kind) {
                // Alternating steps: +2, +5, +2, +5 ...
                1 -> last + if (index % 2 == 0) step else secondStep
                // Doubling
                2 -> last * 2
                else -> last + step
            }
        }
        val answer = terms.removeAt(terms.lastIndex)
        val shown = terms.joinToString(", ")
        val lastDifference = terms[terms.lastIndex] - terms[terms.lastIndex - 1]
        val mistakes = buildMap {
            offer((terms.last() + lastDifference).toString(), MistakeKind.PATTERN_STEP)
            offer((terms.last() + step).toString(), MistakeKind.PATTERN_STEP)
            offer((answer + 1).toString(), MistakeKind.OFF_BY_ONE)
            offer((answer - 1).toString(), MistakeKind.OFF_BY_ONE)
        }.filterKeys { it != answer.toString() }
        val format = if (request.difficulty <= 3 || request.grade <= 1) {
            AnswerFormat.MultipleChoice(
                buildOptions(answer.toString(), mistakes.keys.toList() + (answer + 2).toString(), random),
            )
        } else {
            AnswerFormat.NumberInput
        }
        return Exercise(
            skill = request.skill,
            difficulty = request.difficulty,
            prompt = "$shown, ?",
            format = format,
            answer = answer.toString(),
            hint = request.language.pick(
                english = "Look at how much each number changes from the one before.",
                spanish = "Fíjate en cuánto cambia cada número respecto al anterior.",
            ),
            mistakeHints = mistakes,
        )
    }

    private fun letterPattern(request: ExerciseRequest): Exercise {
        val random = request.random
        val alphabet = "ABCDEFGHJKLMNPRSTUXYZ".toList().shuffled(random)
        val unitLength = if (request.grade == 0) 2 else (1 + request.difficulty).coerceIn(2, 5)
        val distinct = (unitLength - random.nextInt(0, 2)).coerceIn(2, unitLength)
        val symbols = alphabet.take(distinct)
        val unit = List(unitLength) { index -> if (index < distinct) symbols[index] else symbols.random(random) }
        val total = unitLength * 2 + random.nextInt(1, unitLength + 1)
        val sequence = List(total) { unit[it % unitLength] }
        val answer = unit[total % unitLength].toString()
        val options = buildOptions(
            correct = answer,
            distractors = (symbols.map { it.toString() } + alphabet.drop(distinct).take(2).map { it.toString() }),
            random = random,
        )
        return Exercise(
            skill = request.skill,
            difficulty = request.difficulty,
            prompt = sequence.joinToString(" ") + " ?",
            format = AnswerFormat.MultipleChoice(options),
            answer = answer,
            hint = request.language.pick(
                english = "Find the group of letters that repeats.",
                spanish = "Busca el grupo de letras que se repite.",
            ),
            mistakeHints = options.filter { it != answer }.associateWith { MistakeKind.PATTERN_STEP },
        )
    }

    private fun comparison(request: ExerciseRequest): Exercise {
        val random = request.random
        val max = if (request.grade == 0) 10 else MathGenerator.operandMax(request.grade, request.difficulty)
        val left: Pair<String, Int>
        val right: Pair<String, Int>
        if (request.difficulty <= 2) {
            val a = random.nextInt(0, max + 1)
            val b = if (random.nextInt(5) == 0) a else random.nextInt(0, max + 1)
            left = a.toString() to a
            right = b.toString() to b
        } else {
            left = expression(max, request.grade, random)
            right = if (random.nextInt(4) == 0) {
                // Same value written differently, so "=" is sometimes the answer.
                val value = left.second
                val part = random.nextInt(0, value + 1)
                "$part + ${value - part}" to value
            } else {
                expression(max, request.grade, random)
            }
        }
        val answer = when {
            left.second < right.second -> "<"
            left.second > right.second -> ">"
            else -> "="
        }
        return Exercise(
            skill = request.skill,
            difficulty = request.difficulty,
            prompt = "${left.first}  ?  ${right.first}",
            format = AnswerFormat.MultipleChoice(listOf("<", "=", ">")),
            answer = answer,
            hint = request.language.pick(
                english = "Work out each side first. The open mouth eats the bigger number.",
                spanish = "Calcula cada lado primero. La boca abierta se come al número más grande.",
            ),
            mistakeHints = listOf("<", "=", ">").filter { it != answer }.associateWith { MistakeKind.SIGN_CONFUSED },
        )
    }

    private fun expression(max: Int, grade: Int, random: Random): Pair<String, Int> {
        val a = random.nextInt(1, max / 2 + 2)
        val b = random.nextInt(1, max / 2 + 2)
        return if (grade >= 2 && random.nextBoolean()) {
            val x = random.nextInt(2, 10)
            val y = random.nextInt(2, 10)
            "$x × $y" to x * y
        } else {
            "$a + $b" to a + b
        }
    }
}
