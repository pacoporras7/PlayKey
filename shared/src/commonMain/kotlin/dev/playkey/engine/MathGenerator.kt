package dev.playkey.engine

import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppLanguage
import dev.playkey.model.Exercise
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import kotlin.math.abs
import kotlin.random.Random

/**
 * Procedural maths exercises for every school year, from Infantil (grade 0) to 6º (grade 6).
 *
 * Each grade has its own content (number range, which times tables, fractions, decimals...),
 * and the adaptive difficulty 1..5 moves the child inside that grade's content.
 * Every exercise also predicts the wrong answers that common misconceptions produce,
 * which powers the parent "mistake detective".
 */
class MathGenerator : ExerciseGenerator {

    override fun generate(request: ExerciseRequest): Exercise = when (request.skill) {
        Skill.NUMBERS -> numbers(request)
        Skill.ADDITION -> addition(request)
        Skill.SUBTRACTION -> subtraction(request)
        Skill.MULTIPLICATION -> multiplication(request)
        Skill.DIVISION -> division(request)
        Skill.FRACTIONS -> FractionGenerator.generate(request)
        Skill.DECIMALS -> DecimalGenerator.generate(request)
        Skill.PERCENTAGES -> percentages(request)
        Skill.POWERS -> powers(request)
        Skill.MEASUREMENT -> MeasurementGenerator.generate(request)
        else -> error("MathGenerator cannot build ${request.skill}")
    }

    // ---------------------------------------------------------------- Numbers

    private fun numbers(r: ExerciseRequest): Exercise {
        val random = r.random
        val l = r.language
        return when (r.grade) {
            0 -> when (r.difficulty) {
                1, 2, 3 -> {
                    val range = listOf(1..5, 3..7, 5..10)[r.difficulty - 1]
                    val n = range.random(random)
                    numeric(
                        r,
                        l.pick("How many dots are there?", "¿Cuántos puntos hay?") + "\n" + dots(n),
                        n,
                        mistakes(n + 1 to MistakeKind.OFF_BY_ONE, n - 1 to MistakeKind.OFF_BY_ONE),
                        l.pick("Touch each dot as you count it.", "Toca cada punto mientras cuentas."),
                    )
                }
                4 -> {
                    val n = random.nextInt(1, 10)
                    numeric(
                        r,
                        l.pick("Which number comes after $n?", "¿Qué número va después del $n?"),
                        n + 1,
                        mistakes(n - 1 to MistakeKind.OFF_BY_ONE, n to MistakeKind.OFF_BY_ONE, n + 2 to MistakeKind.OFF_BY_ONE),
                        l.pick("Count: ..., $n, ...", "Cuenta: ..., $n, ..."),
                    )
                }
                else -> {
                    val n = random.nextInt(2, 11)
                    numeric(
                        r,
                        l.pick("Which number comes before $n?", "¿Qué número va antes del $n?"),
                        n - 1,
                        mistakes(n + 1 to MistakeKind.OFF_BY_ONE, n to MistakeKind.OFF_BY_ONE, n - 2 to MistakeKind.OFF_BY_ONE),
                        l.pick("Count backwards from $n.", "Cuenta hacia atrás desde el $n."),
                    )
                }
            }

            1, 2, 3 -> placeValue(r, digits = r.grade + 1)

            4 -> when (r.difficulty) {
                1 -> digitValue(r, digits = 5)
                2 -> rounding(r, random.nextInt(1_000, 99_999), 10)
                3 -> rounding(r, random.nextInt(1_000, 99_999), 100)
                4 -> romanToNumber(r, random.nextInt(4, 40))
                else -> numberToRoman(r, random.nextInt(4, 40))
            }

            5 -> when (r.difficulty) {
                1 -> digitValue(r, digits = 7)
                2 -> rounding(r, random.nextInt(10_000, 9_999_999), 1_000)
                3 -> romanToNumber(r, random.nextInt(40, 400))
                4 -> numberToRoman(r, random.nextInt(40, 400))
                else -> biggest(r, digits = 6)
            }

            else -> when (r.difficulty) {
                1 -> rounding(r, random.nextInt(1_000_000, 99_999_999), 100_000)
                2 -> negatives(r)
                3 -> {
                    val n = listOf(9_999, 99_999, 999_999, 1_999_999).random(random)
                    numeric(
                        r,
                        l.pick("Which number comes after ${l.num(n)}?", "¿Qué número va después del ${l.num(n)}?"),
                        n + 1,
                        mistakes(n * 10 to MistakeKind.PLACE_VALUE, n + 10 to MistakeKind.PLACE_VALUE),
                        l.pick("Every 9 becomes 0 and you carry one.", "Cada 9 se convierte en 0 y te llevas una."),
                        choice = true,
                    )
                }
                4 -> romanToNumber(r, random.nextInt(400, 3_000))
                else -> digitValue(r, digits = 9)
            }
        }
    }

    /** "3 hundreds, 4 tens and 5 units", digit positions and ordering, for 1º to 3º. */
    private fun placeValue(r: ExerciseRequest, digits: Int): Exercise {
        val random = r.random
        val l = r.language
        return when (r.difficulty) {
            1 -> {
                val n = random.nextInt(pow10(digits - 1), pow10(digits) - 1)
                numeric(
                    r,
                    l.pick("Which number comes after ${l.num(n)}?", "¿Qué número va después del ${l.num(n)}?"),
                    n + 1,
                    mistakes(n - 1 to MistakeKind.OFF_BY_ONE, n + 10 to MistakeKind.PLACE_VALUE),
                    l.pick("Add one to the units.", "Suma uno a las unidades."),
                    choice = true,
                )
            }
            2 -> {
                val parts = List(digits) { if (it == 0) random.nextInt(1, 10) else random.nextInt(0, 10) }
                val n = parts.fold(0) { acc, d -> acc * 10 + d }
                val names = placeNames(l).take(digits).reversed()
                val text = parts.mapIndexed { i, d -> "$d ${names[i]}" }.joinToString(", ")
                numeric(
                    r,
                    l.pick("Which number is $text?", "¿Qué número es $text?"),
                    n,
                    mistakes(
                        parts.reversed().fold(0) { acc, d -> acc * 10 + d } to MistakeKind.PLACE_VALUE,
                        parts.sum() to MistakeKind.PLACE_VALUE,
                    ),
                    l.pick("Write the digits in order: biggest place first.", "Escribe las cifras en orden, de la mayor a la menor."),
                    choice = true,
                )
            }
            3 -> digitValue(r, digits)
            4 -> biggest(r, digits)
            else -> {
                val n = random.nextInt(pow10(digits - 1) + 1, pow10(digits) - 1)
                numeric(
                    r,
                    l.pick(
                        "Which number goes between ${l.num(n - 1)} and ${l.num(n + 1)}?",
                        "¿Qué número va entre el ${l.num(n - 1)} y el ${l.num(n + 1)}?",
                    ),
                    n,
                    mistakes(n + 2 to MistakeKind.OFF_BY_ONE, n - 2 to MistakeKind.OFF_BY_ONE, n + 10 to MistakeKind.PLACE_VALUE),
                    l.pick("Count from the first number.", "Cuenta desde el primer número."),
                    choice = true,
                )
            }
        }
    }

    private fun digitValue(r: ExerciseRequest, digits: Int): Exercise {
        val random = r.random
        val l = r.language
        var n: Int
        do {
            n = random.nextInt(pow10(digits - 1), pow10(digits) - 1)
        } while (n.toString().toSet().size < minOf(digits, 3) || '0' in n.toString().take(digits - 1))
        val text = n.toString()
        val position = random.nextInt(0, digits - 1)
        val digit = text[position].digitToInt()
        val placeIndex = digits - 1 - text.indexOf(text[position])
        val value = digit * pow10(placeIndex)
        return numeric(
            r,
            l.pick("How much is the $digit worth in ${l.num(n)}?", "¿Cuánto vale el $digit en el ${l.num(n)}?"),
            value,
            mistakes(
                digit to MistakeKind.PLACE_VALUE,
                digit * pow10(placeIndex + 1) to MistakeKind.PLACE_VALUE,
                digit * pow10((placeIndex - 1).coerceAtLeast(0)) to MistakeKind.PLACE_VALUE,
            ),
            l.pick(
                "Count the places from the right: units, tens, hundreds...",
                "Cuenta las posiciones desde la derecha: unidades, decenas, centenas...",
            ),
            choice = true,
        )
    }

    private fun biggest(r: ExerciseRequest, digits: Int): Exercise {
        val random = r.random
        val l = r.language
        var parts: List<Int>
        do {
            parts = List(digits) { random.nextInt(1, 10) }
        } while (parts.toSet().size < minOf(digits, 3))
        val candidates = mutableSetOf<Int>()
        // Same digits in a different order first; few digits have few orders, so add close numbers too.
        repeat(30) { if (candidates.size < 4) candidates += parts.shuffled(random).fold(0) { acc, d -> acc * 10 + d } }
        val low = pow10(digits - 1)
        val high = pow10(digits) - 1
        while (candidates.size < 4) candidates += (candidates.first() + random.nextInt(-9, 10)).coerceIn(low, high)
        val max = candidates.max()
        val options = candidates.map { l.num(it) }
        return Exercise(
            skill = r.skill,
            difficulty = r.difficulty,
            prompt = l.pick("Which is the biggest number?", "¿Cuál es el número mayor?"),
            format = AnswerFormat.MultipleChoice(options.shuffled(random)),
            answer = l.num(max),
            hint = l.pick("Compare the first digit, then the next one.", "Compara la primera cifra; si es igual, la siguiente."),
            mistakeHints = options.filter { it != l.num(max) }.associateWith { MistakeKind.PLACE_VALUE },
        )
    }

    private fun rounding(r: ExerciseRequest, n: Int, to: Int): Exercise {
        val l = r.language
        val rounded = ((n + to / 2) / to) * to
        val down = (n / to) * to
        val placeName = when (to) {
            10 -> l.pick("the nearest ten", "las decenas")
            100 -> l.pick("the nearest hundred", "las centenas")
            1_000 -> l.pick("the nearest thousand", "los millares")
            else -> l.pick("the nearest hundred thousand", "las centenas de millar")
        }
        return numeric(
            r,
            l.pick("Round ${l.num(n)} to $placeName.", "Redondea ${l.num(n)} a $placeName."),
            rounded,
            mistakes(
                (if (rounded == down) down + to else down) to MistakeKind.PLACE_VALUE,
                ((n + to * 5) / (to * 10)) * (to * 10) to MistakeKind.PLACE_VALUE,
                n to MistakeKind.PLACE_VALUE,
            ),
            l.pick("Look at the next digit: 5 or more rounds up.", "Mira la cifra siguiente: si es 5 o más, se redondea hacia arriba."),
            choice = true,
        )
    }

    private fun romanToNumber(r: ExerciseRequest, n: Int): Exercise {
        val l = r.language
        return numeric(
            r,
            l.pick("Which number is ${roman(n)}?", "¿Qué número es ${roman(n)}?"),
            n,
            mistakes(n + 2 to MistakeKind.PLACE_VALUE, n - 2 to MistakeKind.PLACE_VALUE, n + 10 to MistakeKind.PLACE_VALUE),
            l.pick(
                "A smaller letter before a bigger one is subtracted: IV = 5 − 1.",
                "Una letra menor delante de una mayor resta: IV = 5 − 1.",
            ),
            choice = true,
        )
    }

    private fun numberToRoman(r: ExerciseRequest, n: Int): Exercise {
        val l = r.language
        val answer = roman(n)
        val wrong = listOf(
            roman(n + 1),
            roman(n - 1),
            answer.replace("IV", "IIII").replace("IX", "VIIII").replace("XL", "XXXX"),
            roman(n + 10),
        ).filter { it != answer }.distinct()
        return Exercise(
            skill = r.skill,
            difficulty = r.difficulty,
            prompt = l.pick("How do you write ${l.num(n)} in Roman numerals?", "¿Cómo se escribe ${l.num(n)} en números romanos?"),
            format = AnswerFormat.MultipleChoice(buildOptions(answer, wrong, r.random)),
            answer = answer,
            hint = l.pick(
                "I=1, V=5, X=10, L=50, C=100. Never write the same letter four times.",
                "I=1, V=5, X=10, L=50, C=100. Nunca se repite una letra cuatro veces.",
            ),
            mistakeHints = wrong.associateWith { MistakeKind.PLACE_VALUE },
        )
    }

    private fun negatives(r: ExerciseRequest): Exercise {
        val l = r.language
        val values = (-12..8).shuffled(r.random).take(4)
        val coldest = values.min()
        val options = values.map { "$it °C" }
        return Exercise(
            skill = r.skill,
            difficulty = r.difficulty,
            prompt = l.pick("Which temperature is the coldest?", "¿Qué temperatura es la más fría?"),
            format = AnswerFormat.MultipleChoice(options),
            answer = "$coldest °C",
            hint = l.pick(
                "Below zero, the bigger the number after the minus, the colder.",
                "Bajo cero, cuanto mayor es el número tras el signo menos, más frío hace.",
            ),
            mistakeHints = options.filter { it != "$coldest °C" }.associateWith { MistakeKind.SIGN_CONFUSED },
        )
    }

    // ---------------------------------------------------------------- Addition and subtraction

    private fun addition(r: ExerciseRequest): Exercise {
        val random = r.random
        val (a, b) = when {
            r.grade == 0 -> {
                val max = listOf(3, 5, 6, 8, 10)[r.difficulty - 1]
                val first = random.nextInt(1, max)
                first to random.nextInt(1, max - first + 1)
            }
            r.grade == 1 && r.difficulty == 1 -> random.nextInt(1, 9).let { it to random.nextInt(1, 11 - it) }
            r.grade == 1 && r.difficulty == 2 -> random.nextInt(2, 10) to random.nextInt(2, 10)
            r.grade == 1 -> withoutCarry(random, bothTwoDigits = r.difficulty >= 4)
            else -> {
                val max = operandMax(r.grade, r.difficulty)
                var first: Int
                var second: Int
                do {
                    first = random.nextInt(max / 5 + 1, max + 1)
                    second = random.nextInt(max / 5 + 1, max + 1)
                } while (r.difficulty >= 3 && !needsCarry(first, second) && random.nextInt(4) != 0)
                first to second
            }
        }
        val sum = a + b
        val l = r.language
        val prompt = "${l.num(a)} + ${l.num(b)} = ?" + if (r.grade == 0) "\n${dots(a)}   +   ${dots(b)}" else ""
        return numeric(
            r,
            prompt,
            sum,
            mistakes(
                addWithoutCarry(a, b) to MistakeKind.FORGOT_CARRY,
                abs(a - b) to MistakeKind.WRONG_OPERATION,
                sum + 1 to MistakeKind.OFF_BY_ONE,
                sum - 1 to MistakeKind.OFF_BY_ONE,
                // Carrying is taught from 2º; a "+10" option makes no sense for younger children.
                (if (r.grade >= 2) sum + 10 else -1) to MistakeKind.FORGOT_CARRY,
            ),
            if (r.grade == 0) {
                l.pick("Count all the dots together.", "Cuenta todos los puntos juntos.")
            } else {
                l.pick(
                    "Add the units first, then the tens. Carry when you pass 9!",
                    "Suma primero las unidades y luego las decenas. ¡Si pasas de 9, te llevas una!",
                )
            },
        )
    }

    private fun subtraction(r: ExerciseRequest): Exercise {
        val random = r.random
        val (a, b) = when {
            r.grade == 0 -> {
                val max = listOf(3, 5, 6, 8, 10)[r.difficulty - 1]
                val first = random.nextInt(2, max + 1)
                first to random.nextInt(1, first)
            }
            r.grade == 1 && r.difficulty == 1 -> random.nextInt(3, 11).let { it to random.nextInt(1, it) }
            r.grade == 1 && r.difficulty == 2 -> random.nextInt(11, 19).let { it to random.nextInt(2, 10) }
            r.grade == 1 -> withoutBorrow(random, bothTwoDigits = r.difficulty >= 4)
            else -> {
                val max = operandMax(r.grade, r.difficulty)
                var first: Int
                var second: Int
                do {
                    first = random.nextInt(max / 3 + 2, max + 2)
                    second = random.nextInt(1, first)
                } while (r.difficulty >= 3 && !needsBorrow(first, second) && random.nextInt(4) != 0)
                first to second
            }
        }
        val difference = a - b
        val l = r.language
        val prompt = "${l.num(a)} − ${l.num(b)} = ?" + if (r.grade == 0) "\n${dots(a)}" else ""
        return numeric(
            r,
            prompt,
            difference,
            mistakes(
                subtractDigitsWithoutBorrow(a, b) to MistakeKind.BORROWING_ERROR,
                a + b to MistakeKind.WRONG_OPERATION,
                difference + 1 to MistakeKind.OFF_BY_ONE,
                difference - 1 to MistakeKind.OFF_BY_ONE,
                (if (r.grade >= 2) difference + 10 else -1) to MistakeKind.BORROWING_ERROR,
            ),
            if (r.grade == 0) {
                l.pick("Cover $b dots with your finger. How many are left?", "Tapa $b puntos con el dedo. ¿Cuántos quedan?")
            } else {
                l.pick(
                    "If the top digit is smaller, borrow 10 from the next column.",
                    "Si la cifra de arriba es más pequeña, pide 10 prestadas a la columna de al lado.",
                )
            },
        )
    }

    // ---------------------------------------------------------------- Multiplication and division

    private fun multiplication(r: ExerciseRequest): Exercise {
        val (a, b) = factors(r.grade, r.difficulty, r.random)
        val product = a * b
        val l = r.language
        return numeric(
            r,
            "${l.num(a)} × ${l.num(b)} = ?",
            product,
            mistakes(
                a + b to MistakeKind.WRONG_OPERATION,
                product + a to MistakeKind.MULTIPLICATION_TABLE,
                product - a to MistakeKind.MULTIPLICATION_TABLE,
                product + b to MistakeKind.MULTIPLICATION_TABLE,
                product - b to MistakeKind.MULTIPLICATION_TABLE,
                product * 10 to MistakeKind.PLACE_VALUE,
            ),
            if (b <= 10) {
                l.pick("${l.num(a)} × $b means $b groups of ${l.num(a)}.", "${l.num(a)} × $b son $b grupos de ${l.num(a)}.")
            } else {
                l.pick("Multiply by each digit and add the partial results.", "Multiplica por cada cifra y suma los resultados parciales.")
            },
        )
    }

    /** Which factors each school year works with. */
    private fun factors(grade: Int, difficulty: Int, random: Random): Pair<Int, Int> {
        fun pair(first: IntRange, second: IntRange) = first.random(random) to second.random(random)
        return when (grade) {
            0, 1, 2 -> {
                val tables = when (difficulty) {
                    1 -> listOf(2, 10)
                    2 -> listOf(2, 5, 10)
                    3 -> listOf(3, 4)
                    else -> listOf(2, 3, 4, 5, 10)
                }
                tables.random(random) to random.nextInt(1, 11)
            }
            3 -> when (difficulty) {
                1 -> pair(2..5, 1..10)
                2 -> pair(6..7, 1..10)
                3 -> pair(8..9, 1..10)
                4 -> pair(2..9, 2..10)
                else -> pair(11..25, 2..5)
            }
            4 -> when (difficulty) {
                1 -> pair(2..9, 2..10)
                2 -> pair(11..99, 2..9)
                3 -> pair(100..999, 2..9)
                4 -> pair(11..50, 11..20)
                else -> pair(100..500, 11..30)
            }
            5 -> when (difficulty) {
                1 -> random.nextInt(2, 1_000) to listOf(10, 100, 1_000).random(random)
                2 -> pair(100..999, 2..9)
                3 -> pair(11..99, 11..99)
                4 -> pair(100..999, 11..60)
                else -> pair(100..999, 100..300)
            }
            else -> when (difficulty) {
                1 -> pair(11..99, 11..99)
                2 -> random.nextInt(11, 10_000) to listOf(10, 100, 1_000).random(random)
                3 -> pair(100..999, 11..99)
                4 -> pair(1_000..4_000, 11..99)
                else -> pair(100..999, 100..999)
            }
        }
    }

    private fun division(r: ExerciseRequest): Exercise {
        val random = r.random
        fun pair(divisors: IntRange, quotients: IntRange) = divisors.random(random) to quotients.random(random)
        val (divisor, quotient) = when (r.grade) {
            0, 1, 2, 3 -> when (r.difficulty) {
                1, 2 -> pair(2..5, 1..10)
                else -> pair(2..9, 2..10)
            }
            4 -> when (r.difficulty) {
                1 -> pair(2..9, 2..10)
                2 -> pair(2..9, 11..30)
                3 -> pair(2..9, 11..99)
                else -> pair(2..9, 100..999)
            }
            5 -> when (r.difficulty) {
                1 -> pair(2..9, 10..99)
                2 -> pair(2..9, 100..999)
                3 -> pair(11..20, 2..20)
                4 -> pair(11..50, 2..30)
                else -> pair(11..99, 10..99)
            }
            else -> when (r.difficulty) {
                1 -> pair(11..30, 2..30)
                2 -> listOf(10, 100).random(random) to random.nextInt(2, 1_000)
                3 -> pair(11..99, 10..99)
                4 -> pair(11..99, 100..300)
                else -> pair(100..300, 10..99)
            }
        }
        val dividend = divisor * quotient
        val l = r.language
        return numeric(
            r,
            "${l.num(dividend)} ÷ ${l.num(divisor)} = ?",
            quotient,
            mistakes(
                dividend - divisor to MistakeKind.WRONG_OPERATION,
                quotient + 1 to MistakeKind.MULTIPLICATION_TABLE,
                quotient - 1 to MistakeKind.MULTIPLICATION_TABLE,
                divisor to MistakeKind.REMAINDER_IGNORED,
                quotient * 10 to MistakeKind.PLACE_VALUE,
            ),
            l.pick(
                "Which number times ${l.num(divisor)} gives ${l.num(dividend)}?",
                "¿Qué número multiplicado por ${l.num(divisor)} da ${l.num(dividend)}?",
            ),
        )
    }

    // ---------------------------------------------------------------- Percentages and powers

    private fun percentages(r: ExerciseRequest): Exercise {
        val random = r.random
        val l = r.language
        if (r.grade >= 6 && r.difficulty == 5) {
            // What percentage is a part of a whole?
            val total = listOf(20, 40, 50, 80, 200).random(random)
            val share = listOf(10, 20, 25, 50, 75).random(random)
            val part = total * share / 100
            return numeric(
                r,
                l.pick("What percentage of ${l.num(total)} is ${l.num(part)}?", "¿Qué porcentaje de ${l.num(total)} es ${l.num(part)}?"),
                share,
                mistakes(part to MistakeKind.PERCENT_CONFUSED, total - part to MistakeKind.PERCENT_CONFUSED, 100 - share to MistakeKind.PERCENT_CONFUSED),
                l.pick("Divide the part by the whole and multiply by 100.", "Divide la parte entre el total y multiplica por 100."),
                suffix = " %",
            )
        }
        val (percent, whole) = if (r.grade <= 5) {
            when (r.difficulty) {
                1 -> 50 to random.nextInt(1, 51) * 2
                2 -> 25 to random.nextInt(1, 26) * 4
                3 -> 10 to random.nextInt(1, 51) * 10
                4 -> listOf(20, 75).random(random) to random.nextInt(1, 21) * 20
                else -> 25 to random.nextInt(2, 21) * 4
            }
        } else {
            when (r.difficulty) {
                1 -> listOf(10, 50).random(random) to random.nextInt(2, 100) * 10
                2 -> listOf(25, 75).random(random) to random.nextInt(2, 50) * 4
                3 -> listOf(5, 15, 30, 40).random(random) to random.nextInt(1, 20) * 20
                else -> listOf(10, 20, 25).random(random) to random.nextInt(2, 30) * 20
            }
        }
        val part = whole * percent / 100
        val isDiscount = r.difficulty >= 4 && (r.grade >= 6 || r.difficulty == 5)
        return if (isDiscount) {
            numeric(
                r,
                l.pick(
                    "A toy costs ${l.num(whole)} €. It has a $percent % discount. How much does it cost now?",
                    "Un juguete cuesta ${l.num(whole)} €. Tiene un descuento del $percent %. ¿Cuánto cuesta ahora?",
                ),
                whole - part,
                mistakes(part to MistakeKind.PERCENT_CONFUSED, whole - percent to MistakeKind.PERCENT_CONFUSED, whole + part to MistakeKind.WRONG_OPERATION),
                l.pick("Work out the $percent % and subtract it from the price.", "Calcula el $percent % y réstalo del precio."),
                suffix = " €",
            )
        } else {
            numeric(
                r,
                l.pick("What is $percent % of ${l.num(whole)}?", "¿Cuánto es el $percent % de ${l.num(whole)}?"),
                part,
                mistakes(whole - percent to MistakeKind.PERCENT_CONFUSED, percent to MistakeKind.PERCENT_CONFUSED, whole - part to MistakeKind.PERCENT_CONFUSED),
                l.pick("$percent % means $percent out of every 100.", "El $percent % son $percent de cada 100."),
                choice = true,
            )
        }
    }

    private fun powers(r: ExerciseRequest): Exercise {
        val random = r.random
        val l = r.language
        return when (r.difficulty) {
            1, 5 -> {
                val n = if (r.difficulty == 1) random.nextInt(2, 11) else random.nextInt(11, 16)
                numeric(
                    r,
                    "$n² = ?",
                    n * n,
                    mistakes(n * 2 to MistakeKind.POWER_CONFUSED, n * n + n to MistakeKind.MULTIPLICATION_TABLE),
                    l.pick("$n² means $n × $n.", "$n² es $n × $n."),
                )
            }
            2 -> {
                val n = random.nextInt(2, 6)
                numeric(
                    r,
                    "$n³ = ?",
                    n * n * n,
                    mistakes(n * 3 to MistakeKind.POWER_CONFUSED, n * n to MistakeKind.POWER_CONFUSED),
                    l.pick("$n³ means $n × $n × $n.", "$n³ es $n × $n × $n."),
                )
            }
            3 -> {
                val n = random.nextInt(2, 7)
                numeric(
                    r,
                    l.pick("10 to the power of $n = ?", "10 elevado a $n = ?"),
                    pow10(n),
                    mistakes(10 * n to MistakeKind.POWER_CONFUSED, pow10(n - 1) to MistakeKind.POWER_CONFUSED, pow10(n + 1) to MistakeKind.POWER_CONFUSED),
                    l.pick("Write a 1 followed by $n zeros.", "Escribe un 1 seguido de $n ceros."),
                    choice = true,
                )
            }
            else -> {
                val n = random.nextInt(2, 13)
                numeric(
                    r,
                    l.pick("What is the square root of ${n * n}?", "¿Cuál es la raíz cuadrada de ${n * n}?"),
                    n,
                    mistakes(n * n / 2 to MistakeKind.POWER_CONFUSED, n + 1 to MistakeKind.MULTIPLICATION_TABLE, n - 1 to MistakeKind.MULTIPLICATION_TABLE),
                    l.pick("Which number times itself gives ${n * n}?", "¿Qué número multiplicado por sí mismo da ${n * n}?"),
                )
            }
        }
    }

    // ---------------------------------------------------------------- Helpers

    private fun withoutCarry(random: Random, bothTwoDigits: Boolean): Pair<Int, Int> {
        val tensA = random.nextInt(1, 9)
        val tensB = if (bothTwoDigits) random.nextInt(1, 10 - tensA) else 0
        val unitsA = random.nextInt(0, 9)
        val unitsB = random.nextInt(if (bothTwoDigits) 0 else 1, 10 - unitsA)
        return (tensA * 10 + unitsA) to (tensB * 10 + unitsB)
    }

    private fun withoutBorrow(random: Random, bothTwoDigits: Boolean): Pair<Int, Int> {
        val tensA = random.nextInt(2, 10)
        val unitsA = random.nextInt(1, 10)
        val tensB = if (bothTwoDigits) random.nextInt(1, tensA) else 0
        val unitsB = random.nextInt(if (bothTwoDigits) 0 else 1, unitsA + 1)
        return (tensA * 10 + unitsA) to (tensB * 10 + unitsB)
    }

    private fun placeNames(l: AppLanguage) = if (l == AppLanguage.SPANISH) {
        listOf("unidades", "decenas", "centenas", "unidades de millar")
    } else {
        listOf("units", "tens", "hundreds", "thousands")
    }

    companion object {
        private val operandMaxima = listOf(
            listOf(5, 10, 10, 10, 10),
            listOf(20, 40, 60, 80, 99),
            listOf(50, 100, 300, 600, 999),
            listOf(500, 1_000, 3_000, 6_000, 9_999),
            listOf(5_000, 10_000, 30_000, 60_000, 99_999),
            listOf(50_000, 100_000, 300_000, 600_000, 999_999),
            listOf(100_000, 500_000, 1_000_000, 5_000_000, 9_999_999),
        )

        /** Largest operand for a grade (0..6) and difficulty (1..5). */
        fun operandMax(grade: Int, difficulty: Int): Int =
            operandMaxima[grade.coerceIn(0, 6)][difficulty.coerceIn(1, 5) - 1]

        fun needsCarry(a: Int, b: Int): Boolean = addWithoutCarry(a, b) != a + b

        fun needsBorrow(a: Int, b: Int): Boolean = subtractDigitsWithoutBorrow(a, b) != a - b

        /** What a child gets when adding each column but dropping the carried 1. */
        fun addWithoutCarry(a: Int, b: Int): Int = columnwise(a, b) { x, y -> (x + y) % 10 }

        /** What a child gets when subtracting the smaller digit from the bigger one in every column. */
        fun subtractDigitsWithoutBorrow(a: Int, b: Int): Int = columnwise(a, b) { x, y -> abs(x - y) }

        private inline fun columnwise(a: Int, b: Int, digit: (Int, Int) -> Int): Int {
            var x = a
            var y = b
            var place = 1
            var result = 0
            while (x > 0 || y > 0) {
                result += digit(x % 10, y % 10) * place
                x /= 10
                y /= 10
                place *= 10
            }
            return result
        }
    }
}

internal fun pow10(exponent: Int): Int {
    var result = 1
    repeat(exponent) { result *= 10 }
    return result
}

/** Dots for Infantil counting questions, in groups of five so they are easy to count. */
internal fun dots(count: Int): String =
    List(count) { "•" }.chunked(5).joinToString("   ") { it.joinToString(" ") }

/** Predicted wrong answers; when two misconceptions give the same number, the first one wins. */
internal fun mistakes(vararg pairs: Pair<Int, MistakeKind>): Map<Int, MistakeKind> {
    val map = LinkedHashMap<Int, MistakeKind>()
    for ((value, kind) in pairs) if (value >= 0 && value !in map) map[value] = kind
    return map
}

/**
 * Builds a numeric exercise. Infantil, 1º and easy questions are multiple choice;
 * harder ones ask the child to type the answer. Predicted mistakes are stored in the
 * same format the child will answer in.
 */
internal fun numeric(
    request: ExerciseRequest,
    prompt: String,
    answer: Int,
    mistakes: Map<Int, MistakeKind>,
    hint: String,
    choice: Boolean = false,
    suffix: String = "",
): Exercise {
    val language = request.language
    val wrong = mistakes.filterKeys { it != answer }
    val multipleChoice = choice || suffix.isNotEmpty() || request.grade <= 1 || request.difficulty <= 2
    if (!multipleChoice) {
        return Exercise(
            skill = request.skill,
            difficulty = request.difficulty,
            prompt = prompt,
            format = AnswerFormat.NumberInput,
            answer = answer.toString(),
            hint = hint,
            mistakeHints = wrong.mapKeys { it.key.toString() },
        )
    }
    fun label(value: Int) = language.num(value) + suffix
    val step = maxOf(1, pow10((answer.toString().length - 2).coerceAtLeast(0)))
    val fallback = listOf(answer + step, answer - step, answer + 2 * step, answer + 3 * step).filter { it >= 0 && it != answer }
    val options = buildOptions(
        correct = label(answer),
        distractors = wrong.keys.shuffled(request.random).map(::label) + fallback.map(::label),
        random = request.random,
    )
    return Exercise(
        skill = request.skill,
        difficulty = request.difficulty,
        prompt = prompt,
        format = AnswerFormat.MultipleChoice(options),
        answer = label(answer),
        hint = hint,
        mistakeHints = wrong.mapKeys { label(it.key) },
    )
}
