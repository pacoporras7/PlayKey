package dev.playkey.engine

import dev.playkey.model.AnswerFormat
import dev.playkey.model.Exercise
import dev.playkey.model.MistakeKind

/**
 * Fractions from 3º to 6º: parts of a number, comparing, equivalent fractions,
 * adding and subtracting, turning fractions into decimals and multiplying.
 */
internal object FractionGenerator {

    fun generate(r: ExerciseRequest): Exercise = when (r.grade) {
        0, 1, 2, 3 -> unitFractionOf(r, denominators = listOf(listOf(2), listOf(2, 4), listOf(2, 3, 4, 5))[minOf(r.difficulty, 3) - 1])
        4 -> when (r.difficulty) {
            1 -> unitFractionOf(r, listOf(2, 3, 4, 5))
            2 -> fractionOf(r, maxUnit = 6)
            3 -> compareSameDenominator(r)
            4 -> equivalent(r)
            else -> fractionOf(r, maxUnit = 12)
        }
        5 -> when (r.difficulty) {
            1 -> fractionOf(r, maxUnit = 12)
            2 -> addSameDenominator(r)
            3 -> subtractSameDenominator(r)
            4 -> equivalent(r)
            else -> compareDifferent(r)
        }
        else -> when (r.difficulty) {
            1 -> addSameDenominator(r)
            2 -> simplify(r)
            3 -> addDifferent(r)
            4 -> toDecimal(r)
            else -> multiply(r)
        }
    }

    private fun unitFractionOf(r: ExerciseRequest, denominators: List<Int>): Exercise {
        val l = r.language
        val d = denominators.random(r.random)
        val unit = r.random.nextInt(2, 11)
        val whole = d * unit
        val name = when (d) {
            2 -> l.pick("half of", "la mitad de")
            3 -> l.pick("a third of", "un tercio de")
            4 -> l.pick("a quarter of", "un cuarto de")
            else -> l.pick("a fifth of", "un quinto de")
        }
        return numeric(
            r,
            l.pick("What is $name $whole?", "¿Cuánto es $name $whole?"),
            unit,
            mistakes(whole * d to MistakeKind.WRONG_OPERATION, whole - d to MistakeKind.FRACTION_PARTS_CONFUSED, unit + 1 to MistakeKind.OFF_BY_ONE),
            l.pick("Share $whole into $d equal groups.", "Reparte $whole en $d grupos iguales."),
            choice = true,
        )
    }

    private fun fractionOf(r: ExerciseRequest, maxUnit: Int): Exercise {
        val l = r.language
        val d = listOf(3, 4, 5, 6, 8, 10).random(r.random)
        val n = r.random.nextInt(2, d)
        val unit = r.random.nextInt(2, maxUnit + 1)
        val whole = d * unit
        return numeric(
            r,
            l.pick("What is $n/$d of $whole?", "¿Cuánto es $n/$d de $whole?"),
            n * unit,
            mistakes(unit to MistakeKind.FRACTION_PARTS_CONFUSED, whole - n * unit to MistakeKind.FRACTION_PARTS_CONFUSED, n * unit + unit to MistakeKind.OFF_BY_ONE),
            l.pick("Divide $whole by $d, then multiply by $n.", "Divide $whole entre $d y multiplica por $n."),
            choice = true,
        )
    }

    private fun compareSameDenominator(r: ExerciseRequest): Exercise {
        val l = r.language
        val d = r.random.nextInt(5, 13)
        val (a, b) = (1 until d).shuffled(r.random).take(2)
        val bigger = "${maxOf(a, b)}/$d"
        val smaller = "${minOf(a, b)}/$d"
        val same = l.pick("They are equal", "Son iguales")
        return Exercise(
            skill = r.skill,
            difficulty = r.difficulty,
            prompt = l.pick("Which fraction is bigger: $a/$d or $b/$d?", "¿Qué fracción es mayor: $a/$d o $b/$d?"),
            format = AnswerFormat.MultipleChoice(listOf("$a/$d", "$b/$d", same)),
            answer = bigger,
            hint = l.pick("Same parts: the one with more pieces is bigger.", "Si las partes son iguales, es mayor la que tiene más trozos."),
            mistakeHints = mapOf(smaller to MistakeKind.FRACTION_PARTS_CONFUSED, same to MistakeKind.FRACTION_PARTS_CONFUSED),
        )
    }

    private fun compareDifferent(r: ExerciseRequest): Exercise {
        val l = r.language
        var a: Int
        var b: Int
        var c: Int
        var d: Int
        do {
            b = r.random.nextInt(3, 9)
            d = r.random.nextInt(3, 9)
            a = r.random.nextInt(1, b)
            c = r.random.nextInt(1, d)
        } while (b == d || a * d == c * b)
        val first = "$a/$b"
        val second = "$c/$d"
        val answer = if (a * d > c * b) first else second
        val wrong = if (answer == first) second else first
        return Exercise(
            skill = r.skill,
            difficulty = r.difficulty,
            prompt = l.pick("Which fraction is bigger: $first or $second?", "¿Qué fracción es mayor: $first o $second?"),
            format = AnswerFormat.MultipleChoice(listOf(first, second, l.pick("They are equal", "Son iguales"))),
            answer = answer,
            hint = l.pick("Turn them into fractions with the same denominator.", "Pásalas a fracciones con el mismo denominador."),
            mistakeHints = mapOf(wrong to MistakeKind.FRACTION_PARTS_CONFUSED),
        )
    }

    private fun equivalent(r: ExerciseRequest): Exercise {
        val l = r.language
        val (a, b) = listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4, 2 to 5, 3 to 5).random(r.random)
        val k = r.random.nextInt(2, 6)
        return numeric(
            r,
            "$a/$b = ?/${b * k}",
            a * k,
            mistakes(a + (b * k - b) to MistakeKind.FRACTION_PARTS_CONFUSED, a to MistakeKind.FRACTION_PARTS_CONFUSED, b * k - a to MistakeKind.FRACTION_PARTS_CONFUSED),
            l.pick("Multiply the top and the bottom by the same number.", "Multiplica el numerador y el denominador por el mismo número."),
            choice = true,
        )
    }

    private fun addSameDenominator(r: ExerciseRequest): Exercise {
        val l = r.language
        val d = r.random.nextInt(5, 13)
        val a = r.random.nextInt(1, d - 1)
        val b = r.random.nextInt(1, d - a)
        return fractionChoice(
            r,
            "$a/$d + $b/$d = ?",
            "${a + b}/$d",
            mapOf(
                "${a + b}/${2 * d}" to MistakeKind.FRACTION_PARTS_CONFUSED,
                "${a * b}/$d" to MistakeKind.WRONG_OPERATION,
                "${a + b + 1}/$d" to MistakeKind.OFF_BY_ONE,
            ),
            l.pick("Same denominator: add the numerators and keep the denominator.", "Mismo denominador: suma los numeradores y deja el denominador."),
        )
    }

    private fun subtractSameDenominator(r: ExerciseRequest): Exercise {
        val l = r.language
        val d = r.random.nextInt(5, 13)
        val a = r.random.nextInt(3, d)
        val b = r.random.nextInt(1, a)
        return fractionChoice(
            r,
            "$a/$d − $b/$d = ?",
            "${a - b}/$d",
            mapOf(
                "${a - b}/0" to MistakeKind.FRACTION_PARTS_CONFUSED,
                "${a + b}/$d" to MistakeKind.WRONG_OPERATION,
                "${a - b + 1}/$d" to MistakeKind.OFF_BY_ONE,
            ),
            l.pick("Same denominator: subtract the numerators and keep the denominator.", "Mismo denominador: resta los numeradores y deja el denominador."),
        )
    }

    private fun simplify(r: ExerciseRequest): Exercise {
        val l = r.language
        val (a, b) = listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4, 2 to 5, 3 to 5, 4 to 5, 5 to 6).random(r.random)
        val k = r.random.nextInt(2, 6)
        return fractionChoice(
            r,
            l.pick("Simplify ${a * k}/${b * k} as much as possible.", "Simplifica ${a * k}/${b * k} todo lo posible."),
            "$a/$b",
            mapOf(
                "${a * k}/$b" to MistakeKind.FRACTION_PARTS_CONFUSED,
                "$a/${b * k}" to MistakeKind.FRACTION_PARTS_CONFUSED,
                "${a + 1}/$b" to MistakeKind.OFF_BY_ONE,
            ),
            l.pick("Divide the top and the bottom by the same number.", "Divide el numerador y el denominador entre el mismo número."),
        )
    }

    private fun addDifferent(r: ExerciseRequest): Exercise {
        val l = r.language
        val b = listOf(2, 3, 4, 5).random(r.random)
        val m = r.random.nextInt(2, 4)
        val a = r.random.nextInt(1, b)
        val c = r.random.nextInt(1, b * m)
        val numerator = a * m + c
        val denominator = b * m
        val g = gcd(numerator, denominator)
        val answer = "${numerator / g}/${denominator / g}"
        return fractionChoice(
            r,
            "$a/$b + $c/$denominator = ?",
            answer,
            mapOf(
                "${a + c}/${b + denominator}" to MistakeKind.FRACTION_PARTS_CONFUSED,
                "${a + c}/$denominator" to MistakeKind.FRACTION_PARTS_CONFUSED,
                "${numerator / g + 1}/${denominator / g}" to MistakeKind.OFF_BY_ONE,
            ),
            l.pick("First write both fractions with denominator $denominator.", "Primero escribe las dos fracciones con denominador $denominator."),
        )
    }

    private fun toDecimal(r: ExerciseRequest): Exercise {
        val l = r.language
        val (a, b) = listOf(1 to 2, 1 to 4, 3 to 4, 1 to 5, 2 to 5, 3 to 10, 7 to 10, 1 to 20).random(r.random)
        val hundredths = a * 100 / b
        return fractionChoice(
            r,
            l.pick("Write $a/$b as a decimal.", "Escribe $a/$b como número decimal."),
            l.dec(hundredths),
            mapOf(
                l.dec(a * 100 + b) to MistakeKind.DECIMAL_PLACE,
                l.dec(hundredths * 10) to MistakeKind.DECIMAL_PLACE,
                l.dec(hundredths / 10) to MistakeKind.DECIMAL_PLACE,
            ),
            l.pick("Divide the numerator by the denominator.", "Divide el numerador entre el denominador."),
        )
    }

    private fun multiply(r: ExerciseRequest): Exercise {
        val l = r.language
        val b = r.random.nextInt(2, 7)
        val d = r.random.nextInt(2, 7)
        val a = r.random.nextInt(1, b)
        val c = r.random.nextInt(1, d)
        val answer = "${a * c}/${b * d}"
        return fractionChoice(
            r,
            "$a/$b × $c/$d = ?",
            answer,
            mapOf(
                "${a * d}/${b * c}" to MistakeKind.WRONG_OPERATION,
                "${a + c}/${b + d}" to MistakeKind.FRACTION_PARTS_CONFUSED,
                "${a * c}/${b + d}" to MistakeKind.FRACTION_PARTS_CONFUSED,
            ),
            l.pick("Multiply top by top and bottom by bottom.", "Multiplica numerador por numerador y denominador por denominador."),
        )
    }

    private fun fractionChoice(r: ExerciseRequest, prompt: String, answer: String, wrong: Map<String, MistakeKind>, hint: String): Exercise {
        val clean = wrong.filterKeys { it != answer }
        return Exercise(
            skill = r.skill,
            difficulty = r.difficulty,
            prompt = prompt,
            format = AnswerFormat.MultipleChoice(buildOptions(answer, clean.keys.toList(), r.random)),
            answer = answer,
            hint = hint,
            mistakeHints = clean,
        )
    }

    private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
}
