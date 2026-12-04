package dev.playkey.engine

import dev.playkey.model.AppLanguage
import dev.playkey.model.Exercise
import dev.playkey.model.MistakeKind

/**
 * Measurement from 1º to 6º: money, time, length, mass, capacity,
 * perimeter, area, volume and speed, following the usual school progression.
 */
internal object MeasurementGenerator {

    fun generate(r: ExerciseRequest): Exercise = when (r.grade) {
        0, 1 -> when (r.difficulty) {
            1, 2 -> coins(r)
            else -> oClock(r)
        }
        2 -> when (r.difficulty) {
            1 -> coins(r)
            2 -> halfOrQuarter(r)
            3 -> convert(r, Unit.EURO_CENT, max = 5)
            4 -> convert(r, Unit.METRE_CM, max = 5)
            else -> convert(r, Unit.WEEK_DAY, max = 6)
        }
        3 -> when (r.difficulty) {
            1 -> convert(r, Unit.METRE_CM, max = 9)
            2 -> convert(r, Unit.KILO_GRAM, max = 9)
            3 -> convert(r, Unit.HOUR_MINUTE, max = 5)
            4 -> perimeter(r, maxSide = 12)
            else -> convert(r, Unit.WEEK_DAY, max = 9)
        }
        4 -> when (r.difficulty) {
            1 -> convert(r, Unit.KM_METRE, max = 9)
            2 -> convert(r, Unit.LITRE_ML, max = 9)
            3 -> perimeter(r, maxSide = 25)
            4 -> convert(r, Unit.MINUTE_SECOND, max = 9)
            else -> squaresArea(r)
        }
        5 -> when (r.difficulty) {
            1 -> decimalUnit(r)
            2 -> rectangleArea(r, maxSide = 15)
            3 -> perimeter(r, maxSide = 40)
            4 -> triangleArea(r)
            else -> convert(r, Unit.KM_METRE, max = 20)
        }
        else -> when (r.difficulty) {
            1 -> rectangleArea(r, maxSide = 25)
            2 -> convert(r, Unit.SQUARE_M_DM, max = 9)
            3 -> triangleArea(r)
            4 -> cubeVolume(r)
            else -> speed(r)
        }
    }

    /** [en]/[es]: big unit (singular, plural) and small unit (plural). */
    private enum class Unit(val factor: Int, val en: Triple<String, String, String>, val es: Triple<String, String, String>) {
        EURO_CENT(100, Triple("euro", "euros", "cents"), Triple("euro", "euros", "céntimos")),
        METRE_CM(100, Triple("metre", "metres", "centimetres"), Triple("metro", "metros", "centímetros")),
        KILO_GRAM(1_000, Triple("kilogram", "kilograms", "grams"), Triple("kilo", "kilos", "gramos")),
        HOUR_MINUTE(60, Triple("hour", "hours", "minutes"), Triple("hora", "horas", "minutos")),
        WEEK_DAY(7, Triple("week", "weeks", "days"), Triple("semana", "semanas", "días")),
        KM_METRE(1_000, Triple("kilometre", "kilometres", "metres"), Triple("kilómetro", "kilómetros", "metros")),
        LITRE_ML(1_000, Triple("litre", "litres", "millilitres"), Triple("litro", "litros", "mililitros")),
        MINUTE_SECOND(60, Triple("minute", "minutes", "seconds"), Triple("minuto", "minutos", "segundos")),
        SQUARE_M_DM(100, Triple("square metre", "square metres", "square decimetres"), Triple("metro cuadrado", "metros cuadrados", "decímetros cuadrados")),
    }

    private fun convert(r: ExerciseRequest, unit: Unit, max: Int): Exercise {
        val l = r.language
        val n = r.random.nextInt(2, max + 1)
        val (one, many, small) = if (l == AppLanguage.SPANISH) unit.es else unit.en
        val answer = n * unit.factor
        val wrongFactor = if (unit.factor == 1_000) 100 else 10
        return numeric(
            r,
            l.pick("How many $small are $n $many?", "¿Cuántos $small son $n $many?"),
            answer,
            mistakes(n * wrongFactor to MistakeKind.UNIT_CONVERSION, n + unit.factor to MistakeKind.WRONG_OPERATION, answer * 10 to MistakeKind.UNIT_CONVERSION),
            "1 $one = ${l.num(unit.factor)} $small.",
            choice = true,
        )
    }

    private fun coins(r: ExerciseRequest): Exercise {
        val l = r.language
        val twos = r.random.nextInt(0, if (r.grade <= 1) 3 else 5)
        val ones = r.random.nextInt(1, if (r.grade <= 1) 4 else 6)
        val total = twos * 2 + ones
        return numeric(
            r,
            l.pick(
                "You have $twos coins of 2 € and $ones coins of 1 €. How many euros do you have?",
                "Tienes $twos monedas de 2 € y $ones monedas de 1 €. ¿Cuántos euros tienes?",
            ),
            total,
            mistakes(twos + ones to MistakeKind.WRONG_OPERATION, total - 1 to MistakeKind.OFF_BY_ONE, total + 1 to MistakeKind.OFF_BY_ONE),
            l.pick("Each 2 € coin counts twice.", "Cada moneda de 2 € cuenta dos veces."),
            choice = true,
            suffix = " €",
        )
    }

    private fun oClock(r: ExerciseRequest): Exercise {
        val l = r.language
        val hour = r.random.nextInt(1, 13)
        return numeric(
            r,
            l.pick(
                "The short hand points to $hour and the long hand points to 12. What time is it?",
                "La aguja corta señala el $hour y la larga señala el 12. ¿Qué hora es?",
            ),
            hour,
            mistakes(12 to MistakeKind.FACT_RECALL, hour + 1 to MistakeKind.OFF_BY_ONE, hour - 1 to MistakeKind.OFF_BY_ONE),
            l.pick("The short hand tells the hour.", "La aguja corta marca la hora."),
            choice = true,
            suffix = l.pick(" o'clock", " en punto"),
        )
    }

    private fun halfOrQuarter(r: ExerciseRequest): Exercise {
        val l = r.language
        val hour = r.random.nextInt(1, 12)
        val (minutes, en, es) = listOf(
            Triple(30, "half past $hour", "las $hour y media"),
            Triple(15, "quarter past $hour", "las $hour y cuarto"),
            Triple(45, "quarter to ${hour + 1}", "las ${hour + 1} menos cuarto"),
        ).random(r.random)
        return numeric(
            r,
            l.pick("It is $en. How many minutes past $hour is it?", "Son $es. ¿Cuántos minutos han pasado desde las $hour?"),
            minutes,
            mistakes(minutes / 3 to MistakeKind.UNIT_CONVERSION, 60 - minutes to MistakeKind.FACT_RECALL, 50 to MistakeKind.UNIT_CONVERSION),
            l.pick("An hour has 60 minutes: half is 30, a quarter is 15.", "Una hora tiene 60 minutos: media hora son 30 y un cuarto, 15."),
            choice = true,
        )
    }

    private fun perimeter(r: ExerciseRequest, maxSide: Int): Exercise {
        val l = r.language
        val a = r.random.nextInt(2, maxSide + 1)
        val b = r.random.nextInt(2, maxSide + 1)
        val answer = 2 * (a + b)
        return numeric(
            r,
            l.pick(
                "A rectangle is $a cm long and $b cm wide. What is its perimeter?",
                "Un rectángulo mide $a cm de largo y $b cm de ancho. ¿Cuál es su perímetro?",
            ),
            answer,
            mistakes(a * b to MistakeKind.AREA_PERIMETER_CONFUSED, a + b to MistakeKind.FACT_RECALL, answer + 2 to MistakeKind.OFF_BY_ONE),
            l.pick("Perimeter = add all four sides.", "Perímetro = suma de los cuatro lados."),
            suffix = " cm",
        )
    }

    private fun squaresArea(r: ExerciseRequest): Exercise {
        val l = r.language
        val rows = r.random.nextInt(2, 7)
        val columns = r.random.nextInt(2, 9)
        return numeric(
            r,
            l.pick(
                "A floor has $rows rows of $columns square tiles. How many tiles are there?",
                "Un suelo tiene $rows filas de $columns baldosas cuadradas. ¿Cuántas baldosas hay?",
            ),
            rows * columns,
            mistakes(2 * (rows + columns) to MistakeKind.AREA_PERIMETER_CONFUSED, rows + columns to MistakeKind.WRONG_OPERATION, rows * columns + rows to MistakeKind.MULTIPLICATION_TABLE),
            l.pick("The area is rows × columns.", "El área es filas × columnas."),
            choice = true,
        )
    }

    private fun rectangleArea(r: ExerciseRequest, maxSide: Int): Exercise {
        val l = r.language
        val a = r.random.nextInt(3, maxSide + 1)
        val b = r.random.nextInt(2, maxSide + 1)
        return numeric(
            r,
            l.pick(
                "A rectangle is $a m long and $b m wide. What is its area?",
                "Un rectángulo mide $a m de largo y $b m de ancho. ¿Cuál es su área?",
            ),
            a * b,
            mistakes(2 * (a + b) to MistakeKind.AREA_PERIMETER_CONFUSED, a + b to MistakeKind.WRONG_OPERATION, a * b + a to MistakeKind.MULTIPLICATION_TABLE),
            l.pick("Area of a rectangle = length × width.", "Área del rectángulo = largo × ancho."),
            suffix = " m²",
        )
    }

    private fun triangleArea(r: ExerciseRequest): Exercise {
        val l = r.language
        val base = r.random.nextInt(2, 11) * 2
        val height = r.random.nextInt(2, 13)
        val answer = base * height / 2
        return numeric(
            r,
            l.pick(
                "A triangle has a base of $base cm and a height of $height cm. What is its area?",
                "Un triángulo tiene $base cm de base y $height cm de altura. ¿Cuál es su área?",
            ),
            answer,
            mistakes(base * height to MistakeKind.FACT_RECALL, base + height to MistakeKind.AREA_PERIMETER_CONFUSED, answer + base to MistakeKind.OFF_BY_ONE),
            l.pick("Triangle area = base × height ÷ 2.", "Área del triángulo = base × altura ÷ 2."),
            suffix = " cm²",
        )
    }

    private fun decimalUnit(r: ExerciseRequest): Exercise {
        val l = r.language
        val tenths = r.random.nextInt(11, 100).let { if (it % 10 == 0) it + 5 else it }
        val answer = tenths * 10
        return numeric(
            r,
            l.pick("How many centimetres are ${l.dec(tenths * 10)} m?", "¿Cuántos centímetros son ${l.dec(tenths * 10)} m?"),
            answer,
            mistakes(tenths to MistakeKind.DECIMAL_PLACE, answer * 10 to MistakeKind.UNIT_CONVERSION, tenths / 10 * 100 + tenths % 10 to MistakeKind.DECIMAL_PLACE),
            l.pick("1 m = 100 cm: move the decimal point two places right.", "1 m = 100 cm: mueve la coma dos lugares a la derecha."),
            choice = true,
            suffix = " cm",
        )
    }

    private fun cubeVolume(r: ExerciseRequest): Exercise {
        val l = r.language
        val side = r.random.nextInt(2, 8)
        val answer = side * side * side
        return numeric(
            r,
            l.pick("A cube has edges of $side cm. What is its volume?", "Un cubo tiene aristas de $side cm. ¿Cuál es su volumen?"),
            answer,
            mistakes(side * side to MistakeKind.POWER_CONFUSED, side * 3 to MistakeKind.POWER_CONFUSED, side * side * 6 to MistakeKind.AREA_PERIMETER_CONFUSED),
            l.pick("Volume of a cube = edge × edge × edge.", "Volumen del cubo = arista × arista × arista."),
            suffix = " cm³",
        )
    }

    private fun speed(r: ExerciseRequest): Exercise {
        val l = r.language
        val kmh = r.random.nextInt(4, 13) * 10
        val hours = r.random.nextInt(2, 6)
        val answer = kmh * hours
        return numeric(
            r,
            l.pick(
                "A train goes at $kmh km/h. How many kilometres does it travel in $hours hours?",
                "Un tren va a $kmh km/h. ¿Cuántos kilómetros recorre en $hours horas?",
            ),
            answer,
            mistakes(kmh / hours to MistakeKind.WRONG_OPERATION, kmh + hours to MistakeKind.WRONG_OPERATION, answer + kmh to MistakeKind.OFF_BY_ONE),
            l.pick("Distance = speed × time.", "Distancia = velocidad × tiempo."),
            suffix = " km",
        )
    }
}
