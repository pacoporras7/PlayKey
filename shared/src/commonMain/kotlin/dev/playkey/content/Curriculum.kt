package dev.playkey.content

import dev.playkey.model.AppLanguage
import dev.playkey.model.Subject

/**
 * What each school year practises, following the Spanish LOMLOE curriculum
 * (Real Decreto 157/2022 for Primaria, Real Decreto 95/2022 for Infantil)
 * and the usual order of topics in Spanish school programmes.
 * The exercise generators and question banks use the same ranges.
 */
object Curriculum {

    fun topics(grade: Int, subject: Subject, language: AppLanguage): List<String> {
        val pair = table.getValue(subject)[grade.coerceIn(0, 6)]
        return if (language == AppLanguage.SPANISH) pair.first else pair.second
    }

    private fun t(spanish: String, english: String) = spanish.split(";").map { it.trim() } to english.split(";").map { it.trim() }

    private val table: Map<Subject, List<Pair<List<String>, List<String>>>> = mapOf(
        Subject.MATH to listOf(
            t(
                "Contar hasta 10; número anterior y siguiente; sumar y quitar con números pequeños; formas: círculo, cuadrado, triángulo",
                "Counting to 10; number before and after; adding and taking away small numbers; shapes: circle, square, triangle",
            ),
            t(
                "Números hasta 99 (decenas y unidades); sumas y restas sin llevar; monedas de euro; las horas en punto; figuras y cuerpos",
                "Numbers to 99 (tens and units); adding and subtracting without carrying; euro coins; o'clock times; shapes and solids",
            ),
            t(
                "Números hasta 999; sumas y restas llevando; tablas del 2, 3, 4, 5 y 10; metros, euros y céntimos; y media e y cuarto",
                "Numbers to 999; adding and subtracting with carrying; 2, 3, 4, 5 and 10 times tables; metres, euros and cents; half past and quarter past",
            ),
            t(
                "Números hasta 9.999; todas las tablas; divisiones exactas; mitad, tercio y cuarto; m, kg, l y horas; ángulos y rectas",
                "Numbers to 9,999; all times tables; exact division; halves, thirds and quarters; m, kg, l and hours; angles and lines",
            ),
            t(
                "Números hasta 99.999 y redondeo; números romanos; multiplicar por dos cifras; dividir entre una cifra; fracciones equivalentes; décimas; perímetro",
                "Numbers to 99,999 and rounding; Roman numerals; multiplying by two digits; dividing by one digit; equivalent fractions; tenths; perimeter",
            ),
            t(
                "Millones; dividir entre dos cifras; sumar y restar fracciones; decimales hasta las centésimas; porcentajes sencillos; áreas",
                "Millions; dividing by two digits; adding and subtracting fractions; decimals to hundredths; simple percentages; areas",
            ),
            t(
                "Números grandes; potencias y raíces; operar con fracciones y decimales; porcentajes y descuentos; área del triángulo; volumen",
                "Large numbers; powers and square roots; operations with fractions and decimals; percentages and discounts; triangle area; volume",
            ),
        ),
        Subject.LOGIC to listOf(
            t("Series de uno en uno; patrones de dos letras; más y menos hasta 10", "Counting-on sequences; two-letter patterns; more and less up to 10"),
            t("Series de 2 en 2 y de 10 en 10; patrones de tres; comparar números hasta 99", "Counting in 2s and 10s; three-item patterns; comparing numbers to 99"),
            t("Series con saltos; patrones más largos; comparar sumas", "Sequences with jumps; longer patterns; comparing sums"),
            t("Series que alternan; comparar productos y sumas", "Alternating sequences; comparing products and sums"),
            t("Series que se duplican; patrones de cinco; expresiones con números grandes", "Doubling sequences; five-item patterns; expressions with large numbers"),
            t("Series complejas; comparar expresiones con varias operaciones", "Complex sequences; comparing expressions with several operations"),
            t("Series y regularidades avanzadas; razonamiento con expresiones", "Advanced sequences and patterns; reasoning with expressions"),
        ),
        Subject.LANGUAGE to listOf(
            t(
                "Vocales y primeras letras; sílabas; rimas; palabras de animales, frutas y objetos",
                "Letters and first sounds; syllables; rhymes; words for animals, fruit and objects",
            ),
            t(
                "Sílabas y palabras; mayúsculas; m antes de p y b; r y rr; c y qu; nombre, masculino y femenino, singular y plural; contrarios; comprensión lectora",
                "Syllables and words; capital letters; short vowel words; nouns; singular and plural; opposites; reading comprehension",
            ),
            t(
                "ge, gi, gue, gui; z y c; br y bl; ¿? y ¡!; adjetivos y verbos; sinónimos; diminutivos y palabras compuestas; comprensión lectora",
                "Silent e; ck and k; question marks; adjectives and verbs; synonyms; compound words; reading comprehension",
            ),
            t(
                "-aba con b; h inicial; ll e y; tildes en palabras agudas; tiempos verbales; nombres propios; pronombres; prefijos y sufijos; comprensión lectora",
                "Past tense -ed; plurals -es and -ies; verb tenses; proper nouns; pronouns; prefixes and suffixes; reading comprehension",
            ),
            t(
                "Palabras llanas y esdrújulas; diéresis; z → ces; sujeto y predicado; conjugaciones; adverbios; gentilicios y homófonos; comprensión lectora",
                "Homophones; apostrophes; subject and predicate; adverbs; irregular verbs; word families; reading comprehension",
            ),
            t(
                "Tilde diacrítica; -ción y -sión; g en -ger y -gir; tiempos compuestos; preposiciones; superlativos; frases hechas; comprensión lectora",
                "Tricky spellings; perfect tenses; prepositions; comparatives and superlatives; idioms; reading comprehension",
            ),
            t(
                "Hiatos; porque, porqué, por qué; haber y a ver; hecho y echo; complementos del verbo; subjuntivo; refranes; comprensión lectora",
                "Their, there and they're; its and it's; relative clauses; passive voice; conditionals; proverbs; reading comprehension",
            ),
        ),
        Subject.SCIENCE to listOf(
            t("Partes del cuerpo y sentidos; animales y plantas cercanos; el día y la noche; el tiempo que hace", "Body parts and senses; everyday animals and plants; day and night; the weather"),
            t("Sentidos y hábitos sanos; animales domésticos y salvajes; partes de la planta; estaciones y meses; la familia y las profesiones", "Senses and healthy habits; pets and wild animals; parts of a plant; seasons and months; family and jobs"),
            t("Alimentación saludable; animales ovíparos y vivíparos, herbívoros y carnívoros; el agua y sus estados; la localidad y los transportes", "Healthy eating; egg-laying and live-bearing animals, herbivores and carnivores; water and its states; the town and transport"),
            t("Huesos y músculos; vertebrados e invertebrados; el sistema solar; rotación y traslación; España, provincias y la Prehistoria", "Bones and muscles; vertebrates and invertebrates; the solar system; rotation and orbit; Spain, its provinces and prehistory"),
            t("Aparatos digestivo, respiratorio y circulatorio; ecosistemas y cadenas alimentarias; rocas y minerales; comunidades autónomas; la Edad Antigua", "Digestive, respiratory and circulatory systems; ecosystems and food chains; rocks and minerals; Spain's regions; ancient history"),
            t("Sistema nervioso y excretor; reinos de los seres vivos y la célula; la materia y la energía; la Constitución; la Edad Media; Europa", "Nervous and excretory systems; kingdoms of living things and cells; matter and energy; the Spanish Constitution; the Middle Ages; Europe"),
            t("Células, tejidos y órganos; la salud; electricidad, magnetismo y energías renovables; la Unión Europea; Edad Moderna y Contemporánea", "Cells, tissues and organs; health; electricity, magnetism and renewable energy; the European Union; modern history"),
        ),
    )
}
