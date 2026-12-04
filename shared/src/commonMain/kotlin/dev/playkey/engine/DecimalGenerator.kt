package dev.playkey.engine

import dev.playkey.model.AnswerFormat
import dev.playkey.model.Exercise
import dev.playkey.model.MistakeKind

/**
 * Decimals from 4º (tenths) to 6º (operations with hundredths).
 * Values are kept as whole hundredths, so there are no rounding errors.
 * Spanish uses a decimal comma and English a decimal point.
 */
internal object DecimalGenerator {

    fun generate(r: ExerciseRequest): Exercise = when (r.grade) {
        0, 1, 2, 3, 4 -> when (r.difficulty) {
            1 -> add(r, tenthsOnly = true, carry = false)
            2 -> add(r, tenthsOnly = true, carry = true)
            3 -> subtract(r, tenthsOnly = true)
            4 -> compare(r, maxHundredths = 1_000, tenthsOnly = true)
            else -> add(r, tenthsOnly = false, carry = true)
        }
        5 -> when (r.difficulty) {
            1 -> add(r, tenthsOnly = false, carry = true)
            2 -> subtract(r, tenthsOnly = false)
            3 -> multiplyByPowerOfTen(r, listOf(10, 100))
            4 -> divideByTen(r)
            else -> compare(r, maxHundredths = 300, tenthsOnly = false)
        }
        else -> when (r.difficulty) {
            1 -> subtract(r, tenthsOnly = false)
            2 -> multiplyByPowerOfTen(r, listOf(10, 100, 1_000))
            3 -> multiplyByWhole(r)
            4 -> divideByTen(r)
            else -> compare(r, maxHundredths = 300, tenthsOnly = false)
        }
    }

    private fun value(r: ExerciseRequest, tenthsOnly: Boolean, max: Int = 9_000): Int {
        val raw = r.random.nextInt(110, max)
        return if (tenthsOnly) raw / 10 * 10 else raw
    }

    private fun add(r: ExerciseRequest, tenthsOnly: Boolean, carry: Boolean): Exercise {
        val l = r.language
        var a: Int
        var b: Int
        do {
            a = value(r, tenthsOnly)
            b = value(r, tenthsOnly)
        } while (!carry && (a / 10 % 10 + b / 10 % 10 >= 10 || a / 100 % 10 + b / 100 % 10 >= 10))
        val sum = a + b
        return choice(
            r,
            "${l.dec(a)} + ${l.dec(b)} = ?",
            sum,
            listOf(sum * 10 to MistakeKind.DECIMAL_PLACE, sum - 100 to MistakeKind.FORGOT_CARRY, sum + 10 to MistakeKind.OFF_BY_ONE),
            l.pick("Line up the decimal points and add as usual.", "Coloca las comas una debajo de otra y suma como siempre."),
        )
    }

    private fun subtract(r: ExerciseRequest, tenthsOnly: Boolean): Exercise {
        val l = r.language
        val a = value(r, tenthsOnly)
        val b = r.random.nextInt(50, a).let { if (tenthsOnly) it / 10 * 10 else it }.coerceAtLeast(10)
        val difference = a - b
        return choice(
            r,
            "${l.dec(a)} − ${l.dec(b)} = ?",
            difference,
            listOf(difference * 10 to MistakeKind.DECIMAL_PLACE, difference + 100 to MistakeKind.BORROWING_ERROR, a + b to MistakeKind.WRONG_OPERATION),
            l.pick("Line up the decimal points. Borrow when the top digit is smaller.", "Coloca las comas una debajo de otra. Pide prestado si la cifra de arriba es menor."),
        )
    }

    private fun multiplyByPowerOfTen(r: ExerciseRequest, factors: List<Int>): Exercise {
        val l = r.language
        val a = value(r, tenthsOnly = false, max = 2_000)
        val factor = factors.random(r.random)
        val product = a * factor
        return choice(
            r,
            "${l.dec(a)} × ${l.num(factor)} = ?",
            product,
            listOf(product / 10 to MistakeKind.DECIMAL_PLACE, product * 10 to MistakeKind.DECIMAL_PLACE, a + factor * 100 to MistakeKind.WRONG_OPERATION),
            l.pick("Move the decimal point one place right for each zero.", "Mueve la coma un lugar a la derecha por cada cero."),
        )
    }

    private fun divideByTen(r: ExerciseRequest): Exercise {
        val l = r.language
        val a = r.random.nextInt(11, 999) * 10
        val result = a / 10
        return choice(
            r,
            "${l.dec(a)} ÷ 10 = ?",
            result,
            listOf(result * 100 to MistakeKind.DECIMAL_PLACE, result / 10 to MistakeKind.DECIMAL_PLACE, a * 10 to MistakeKind.WRONG_OPERATION),
            l.pick("Dividing by 10 moves the decimal point one place left.", "Dividir entre 10 mueve la coma un lugar a la izquierda."),
        )
    }

    private fun multiplyByWhole(r: ExerciseRequest): Exercise {
        val l = r.language
        val a = r.random.nextInt(11, 99) * 10
        val factor = r.random.nextInt(2, 10)
        val product = a * factor
        return choice(
            r,
            "${l.dec(a)} × $factor = ?",
            product,
            listOf(product * 10 to MistakeKind.DECIMAL_PLACE, product / 10 to MistakeKind.DECIMAL_PLACE, a + factor * 100 to MistakeKind.WRONG_OPERATION),
            l.pick("Multiply without the decimal point, then put it back.", "Multiplica sin la coma y después vuelve a ponerla."),
        )
    }

    private fun compare(r: ExerciseRequest, maxHundredths: Int, tenthsOnly: Boolean): Exercise {
        val l = r.language
        val values = mutableSetOf<Int>()
        while (values.size < 4) {
            val v = r.random.nextInt(1, maxHundredths)
            values += if (tenthsOnly || r.random.nextBoolean()) v / 10 * 10 else v
        }
        val labels = values.associateWith { l.dec(it) }
        val max = values.max()
        val wrong = labels.filterKeys { it != max }.values
        return Exercise(
            skill = r.skill,
            difficulty = r.difficulty,
            prompt = l.pick("Which is the biggest number?", "¿Cuál es el número mayor?"),
            format = AnswerFormat.MultipleChoice(labels.values.shuffled(r.random)),
            answer = labels.getValue(max),
            hint = l.pick("Compare the whole part first, then tenths, then hundredths.", "Compara primero la parte entera, luego las décimas y después las centésimas."),
            mistakeHints = wrong.associateWith { MistakeKind.DECIMAL_PLACE },
        )
    }

    private fun choice(r: ExerciseRequest, prompt: String, answer: Int, wrong: List<Pair<Int, MistakeKind>>, hint: String): Exercise {
        val l = r.language
        val correct = l.dec(answer)
        val mistakes = LinkedHashMap<String, MistakeKind>()
        for ((v, kind) in wrong) {
            val label = l.dec(v)
            if (v >= 0 && label != correct && label !in mistakes) mistakes[label] = kind
        }
        val fallback = listOf(answer + 1, answer + 100, answer - 10).filter { it >= 0 }.map { l.dec(it) }
        return Exercise(
            skill = r.skill,
            difficulty = r.difficulty,
            prompt = prompt,
            format = AnswerFormat.MultipleChoice(buildOptions(correct, mistakes.keys.toList() + fallback, r.random)),
            answer = correct,
            hint = hint,
            mistakeHints = mistakes,
        )
    }
}
