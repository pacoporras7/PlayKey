package dev.playkey.content

import dev.playkey.model.AppLanguage
import dev.playkey.model.MistakeKind

/**
 * A 30-second explanation shown before practising a repeated mistake.
 *
 * Text inside square brackets is highlighted, for example `"2[7]"` highlights the 7.
 */
data class Lesson(val title: String, val steps: List<LessonStep>)

/**
 * One step of a [Lesson].
 *
 * @property grid lines drawn in aligned columns, one character per cell (for written sums).
 * A line made only of `-` is drawn as the result line.
 * @property example a single highlighted example line.
 */
data class LessonStep(
    val text: String,
    val grid: List<String>? = null,
    val example: String? = null,
)

/** Lessons for every coachable [MistakeKind], in English and Spanish. */
object Lessons {

    fun forMistake(kind: MistakeKind, language: AppLanguage): Lesson? {
        val pair = all[kind] ?: return null
        return if (language == AppLanguage.SPANISH) pair.second else pair.first
    }

    private fun lesson(title: String, vararg steps: LessonStep) = Lesson(title, steps.toList())

    private fun step(text: String, example: String? = null, grid: List<String>? = null) = LessonStep(text, grid, example)

    private val all: Map<MistakeKind, Pair<Lesson, Lesson>> = mapOf(
        MistakeKind.FORGOT_CARRY to (
            lesson(
                "Don't forget to carry",
                step("7 + 5 = 12. Write the 2 and carry the 1 to the tens.", grid = listOf(" [1]", " 27", "+15", "---", "  2")),
                step("Now add the tens and the 1 you carried: 2 + 1 + 1 = 4.", grid = listOf(" [1]", " 27", "+15", "---", " [4]2")),
            ) to lesson(
                "No te olvides de llevarte",
                step("7 + 5 = 12. Escribe el 2 y llévate 1 a las decenas.", grid = listOf(" [1]", " 27", "+15", "---", "  2")),
                step("Ahora suma las decenas y la que te llevas: 2 + 1 + 1 = 4.", grid = listOf(" [1]", " 27", "+15", "---", " [4]2")),
            )
            ),
        MistakeKind.BORROWING_ERROR to (
            lesson(
                "Borrow from the next column",
                step("2 − 7 can't be done. Borrow 1 ten: the 4 becomes 3 and the 2 becomes 12.", grid = listOf(" [3]", " 42", "−17", "---")),
                step("12 − 7 = 5, and 3 − 1 = 2. The answer is 25.", grid = listOf(" [3]", " 42", "−17", "---", " 2[5]")),
            ) to lesson(
                "Pide prestado a la columna de al lado",
                step("2 − 7 no se puede. Pide 1 decena: el 4 pasa a 3 y el 2 pasa a 12.", grid = listOf(" [3]", " 42", "−17", "---")),
                step("12 − 7 = 5 y 3 − 1 = 2. El resultado es 25.", grid = listOf(" [3]", " 42", "−17", "---", " 2[5]")),
            )
            ),
        MistakeKind.WRONG_OPERATION to (
            lesson(
                "Look at the sign first",
                step("Before you start, point at the sign. + joins, − takes away, × is groups of, ÷ shares.", example = "8 [+] 2 = 10    8 [−] 2 = 6    8 [×] 2 = 16"),
                step("In word problems, look for clues: \"in total\" adds, \"left\" takes away, \"each\" often multiplies or divides."),
            ) to lesson(
                "Mira primero el signo",
                step("Antes de empezar, señala el signo. + junta, − quita, × son grupos de, ÷ reparte.", example = "8 [+] 2 = 10    8 [−] 2 = 6    8 [×] 2 = 16"),
                step("En los problemas busca pistas: «en total» suma, «quedan» resta, «cada uno» suele multiplicar o repartir."),
            )
            ),
        MistakeKind.OFF_BY_ONE to (
            lesson(
                "Count carefully, one by one",
                step("Touch each thing only once while you count.", example = "• • • • •  » 1, 2, 3, 4, [5]"),
                step("To work out 7 − 3, jump back 3 times from 7: 6, 5, 4. Don't count the 7 itself.", example = "7 » 6 » 5 » [4]"),
            ) to lesson(
                "Cuenta con cuidado, de uno en uno",
                step("Toca cada cosa una sola vez mientras cuentas.", example = "• • • • •  » 1, 2, 3, 4, [5]"),
                step("Para 7 − 3, da 3 saltos hacia atrás desde el 7: 6, 5, 4. El 7 no se cuenta.", example = "7 » 6 » 5 » [4]"),
            )
            ),
        MistakeKind.MULTIPLICATION_TABLE to (
            lesson(
                "Times tables are repeated sums",
                step("Multiplying is adding the same number several times.", example = "3 × 4 = 4 + 4 + 4 = [12]"),
                step("Forgot one? Start from one you know and add one more group.", example = "6 × 7 = 5 × 7 + 7 = 35 + 7 = [42]"),
            ) to lesson(
                "Las tablas son sumas repetidas",
                step("Multiplicar es sumar el mismo número varias veces.", example = "3 × 4 = 4 + 4 + 4 = [12]"),
                step("¿No te acuerdas? Parte de una que sepas y suma un grupo más.", example = "6 × 7 = 5 × 7 + 7 = 35 + 7 = [42]"),
            )
            ),
        MistakeKind.REMAINDER_IGNORED to (
            lesson(
                "Dividing means sharing equally",
                step("The divisor is how many groups. The answer is how many go in each group.", example = "12 ÷ 3 = [4]   (3 groups of 4)"),
                step("Check it by multiplying back: answer × divisor must give the number you started with.", example = "4 × 3 = [12]"),
            ) to lesson(
                "Dividir es repartir en partes iguales",
                step("El divisor dice cuántos grupos hay. El resultado es cuántos van en cada grupo.", example = "12 ÷ 3 = [4]   (3 grupos de 4)"),
                step("Compruébalo multiplicando: resultado × divisor tiene que dar el número del principio.", example = "4 × 3 = [12]"),
            )
            ),
        MistakeKind.FRACTION_PARTS_CONFUSED to (
            lesson(
                "The two numbers of a fraction",
                step("The bottom number says into how many equal parts the whole is cut. The top number says how many parts you take.", example = "[3]/4 » cut into 4, take [3]"),
                step("To add fractions with the same bottom number, add only the top numbers.", example = "1/5 + 2/5 = [3]/5   (not 3/10)"),
            ) to lesson(
                "Los dos números de una fracción",
                step("El de abajo (denominador) dice en cuántas partes iguales se corta. El de arriba (numerador), cuántas partes coges.", example = "[3]/4 » se corta en 4, coges [3]"),
                step("Para sumar fracciones con el mismo denominador, suma solo los de arriba.", example = "1/5 + 2/5 = [3]/5   (no 3/10)"),
            )
            ),
        MistakeKind.SIGN_CONFUSED to (
            lesson(
                "The hungry mouth",
                step("The open side of < and > always faces the bigger number: it wants to eat it.", example = "9 [>] 4      2 [<] 7"),
                step("If both sides are worth the same, use =. Work out each side first.", example = "3 + 2 [=] 5"),
            ) to lesson(
                "La boca hambrienta",
                step("La parte abierta de < y > siempre mira al número más grande: se lo quiere comer.", example = "9 [>] 4      2 [<] 7"),
                step("Si los dos lados valen lo mismo, usa =. Calcula primero cada lado.", example = "3 + 2 [=] 5"),
            )
            ),
        MistakeKind.DECIMAL_PLACE to (
            lesson(
                "Line up the decimal points",
                step("Write the numbers with the decimal points one under the other. Fill the gaps with 0.", grid = listOf(" 2[.]50", "+1[.]25", "------", " 3[.]75")),
                step("The more places to the right, the smaller the part: 0.5 is bigger than 0.25.", example = "0.[5]0 > 0.[2]5"),
            ) to lesson(
                "Pon las comas en columna",
                step("Escribe los números con las comas una debajo de la otra. Rellena los huecos con 0.", grid = listOf(" 2[,]50", "+1[,]25", "------", " 3[,]75")),
                step("Cuanto más a la derecha, más pequeña es la parte: 0,5 es mayor que 0,25.", example = "0,[5]0 > 0,[2]5"),
            )
            ),
        MistakeKind.PERCENT_CONFUSED to (
            lesson(
                "Percent means \"out of 100\"",
                step("To find a percentage, divide by 100 and multiply by the percent.", example = "25% of 80 = 80 ÷ 100 × 25 = [20]"),
                step("Shortcuts: 50% is half, 25% is a quarter, 10% is dividing by 10."),
            ) to lesson(
                "Por ciento quiere decir «de cada 100»",
                step("Para calcular un porcentaje, divide entre 100 y multiplica por el tanto por ciento.", example = "25 % de 80 = 80 ÷ 100 × 25 = [20]"),
                step("Atajos: el 50 % es la mitad, el 25 % es la cuarta parte y el 10 % es dividir entre 10."),
            )
            ),
        MistakeKind.POWER_CONFUSED to (
            lesson(
                "Powers multiply a number by itself",
                step("The small number says how many times the number is multiplied by itself.", example = "5² = 5 × 5 = [25]   (not 5 × 2)"),
                step("Cubed means three times.", example = "4³ = 4 × 4 × 4 = [64]"),
            ) to lesson(
                "Una potencia multiplica el número por sí mismo",
                step("El número pequeño dice cuántas veces se multiplica el número por sí mismo.", example = "5² = 5 × 5 = [25]   (no 5 × 2)"),
                step("Al cubo es tres veces.", example = "4³ = 4 × 4 × 4 = [64]"),
            )
            ),
        MistakeKind.UNIT_CONVERSION to (
            lesson(
                "Changing units",
                step("To a smaller unit, multiply. To a bigger unit, divide.", example = "1 m = 100 cm » 3 m = 3 × 100 = [300] cm"),
                step("Remember: 1 km = 1,000 m · 1 kg = 1,000 g · 1 L = 1,000 ml · 1 h = 60 min."),
            ) to lesson(
                "Cambiar de unidad",
                step("Para pasar a una unidad más pequeña, multiplica. Para pasar a una más grande, divide.", example = "1 m = 100 cm » 3 m = 3 × 100 = [300] cm"),
                step("Recuerda: 1 km = 1.000 m · 1 kg = 1.000 g · 1 l = 1.000 ml · 1 h = 60 min."),
            )
            ),
        MistakeKind.AREA_PERIMETER_CONFUSED to (
            lesson(
                "Perimeter or area?",
                step("The perimeter is the edge: add up all the sides.", example = "5 × 3 rectangle: 5 + 3 + 5 + 3 = [16] cm"),
                step("The area is the inside: length × width, in square units.", example = "5 × 3 rectangle: 5 × 3 = [15] cm²"),
            ) to lesson(
                "¿Perímetro o área?",
                step("El perímetro es el borde: suma todos los lados.", example = "Rectángulo de 5 × 3: 5 + 3 + 5 + 3 = [16] cm"),
                step("El área es lo de dentro: largo × ancho, en unidades cuadradas.", example = "Rectángulo de 5 × 3: 5 × 3 = [15] cm²"),
            )
            ),
        MistakeKind.PLACE_VALUE to (
            lesson(
                "Every digit has a place",
                step("Units, tens, hundreds... A digit is worth more the further left it is.", grid = listOf("HTU", "3[4]7")),
                step("347 = 3 hundreds + 4 tens + 7 units.", example = "347 = 300 + [40] + 7"),
            ) to lesson(
                "Cada cifra tiene su sitio",
                step("Unidades, decenas, centenas... Una cifra vale más cuanto más a la izquierda está.", grid = listOf("CDU", "3[4]7")),
                step("347 = 3 centenas + 4 decenas + 7 unidades.", example = "347 = 300 + [40] + 7"),
            )
            ),
        MistakeKind.PATTERN_STEP to (
            lesson(
                "Find the jump",
                step("Look at how much it changes from one number to the next.", example = "2 » 5 » 8 » 11   ([+3] each time)"),
                step("Then do the same jump once more.", example = "11 + 3 = [14]"),
            ) to lesson(
                "Encuentra el salto",
                step("Fíjate en cuánto cambia de un número al siguiente.", example = "2 » 5 » 8 » 11   ([+3] cada vez)"),
                step("Después da el mismo salto una vez más.", example = "11 + 3 = [14]"),
            )
            ),
        MistakeKind.SPELLING_RULE to (
            lesson(
                "Spell it slowly",
                step("Say the word slowly, sound by sound, and check every letter.", example = "be-[cau]-se"),
                step("Not sure? Think of a word from the same family.", example = "help » [help]ful"),
            ) to lesson(
                "Escríbela despacio",
                step("Di la palabra despacio, por sílabas, y mira cada letra.", example = "gui-ta-[rr]a"),
                step("¿Dudas? Piensa en una palabra de la misma familia.", example = "[h]ormiga » [h]ormiguero"),
            )
            ),
        MistakeKind.WORD_MEANING to (
            lesson(
                "What does it mean?",
                step("Read the whole sentence and imagine the word in it."),
                step("Try putting each option in place of the word: the right one still makes sense.", example = "very big = [enormous]"),
            ) to lesson(
                "¿Qué significa?",
                step("Lee la frase entera e imagina la palabra dentro de ella."),
                step("Prueba a cambiar la palabra por cada opción: la buena sigue teniendo sentido.", example = "muy grande = [gigantesco]"),
            )
            ),
        MistakeKind.GRAMMAR_RULE to (
            lesson(
                "Listen to the sentence",
                step("Read the sentence aloud with each option. Which one sounds right?"),
                step("To find the subject, ask \"who?\".", example = "Who eats bones? [My dog] eats bones."),
            ) to lesson(
                "Escucha la frase",
                step("Lee la frase en voz alta con cada opción. ¿Cuál suena bien?"),
                step("Para encontrar el sujeto, pregunta «¿quién?».", example = "¿Quién come pienso? [Mi perro] come pienso."),
            )
            ),
        MistakeKind.READING_DETAIL to (
            lesson(
                "Go back to the text",
                step("Read the question first, so you know what to look for."),
                step("Then find the sentence in the text that answers it. The answer is written there, or can be worked out from it.", example = "Where did they play? ... in [the park]"),
            ) to lesson(
                "Vuelve al texto",
                step("Lee primero la pregunta, para saber qué tienes que buscar."),
                step("Luego busca la frase del texto que la responde. La respuesta está escrita ahí o se deduce de ella.", example = "¿Dónde juegan? ... en [el parque]"),
            )
            ),
        MistakeKind.FACT_RECALL to (
            lesson(
                "Facts are learned by repeating them",
                step("This fact will come back in a few days, so you can remember it better each time."),
                step("Not sure? Rule out the options that make no sense first, then pick from the rest."),
            ) to lesson(
                "Los datos se aprenden repasando",
                step("Este dato volverá a salir dentro de unos días, para que cada vez lo recuerdes mejor."),
                step("¿No estás seguro? Descarta primero las opciones que no tienen sentido y elige entre las demás."),
            )
            ),
    )

    /** Splits text into (segment, highlighted) pairs using the `[...]` markers. */
    fun segments(text: String): List<Pair<String, Boolean>> {
        val result = mutableListOf<Pair<String, Boolean>>()
        var rest = text
        while (rest.isNotEmpty()) {
            val open = rest.indexOf('[')
            val close = if (open >= 0) rest.indexOf(']', open) else -1
            if (open < 0 || close < 0) {
                result += rest to false
                break
            }
            if (open > 0) result += rest.substring(0, open) to false
            result += rest.substring(open + 1, close) to true
            rest = rest.substring(close + 1)
        }
        return result
    }
}
