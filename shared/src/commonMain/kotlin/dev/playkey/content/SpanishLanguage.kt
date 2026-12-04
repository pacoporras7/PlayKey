package dev.playkey.content

import dev.playkey.model.Skill.GRAMMAR
import dev.playkey.model.Skill.LETTERS_AND_SOUNDS
import dev.playkey.model.Skill.SPELLING
import dev.playkey.model.Skill.VOCABULARY

/**
 * Lengua castellana built from word lists and rules: syllables, rhymes, spelling with
 * realistic misspellings, vocabulary and a regular-verb conjugator for the verb tenses.
 */
internal object SpanishLanguage {

    private fun stripAccents(text: String): String = text
        .replace('á', 'a').replace('é', 'e').replace('í', 'i').replace('ó', 'o').replace('ú', 'u')
        .replace('Á', 'A').replace('É', 'E').replace('Í', 'I').replace('Ó', 'O').replace('Ú', 'U')

    // ------------------------------------------------------------------ letters and sounds

    private val syllables = listOf(
        "ca-sa", "pe-lo-ta", "sol", "ma-má", "pa-pá", "lu-na", "ga-to", "pe-rro", "me-sa", "si-lla", "ma-ri-po-sa", "za-pa-to",
        "ca-ra-col", "plá-ta-no", "ár-bol", "flor", "pan", "mar", "sa-po", "ra-tón", "ca-mión", "glo-bo", "te-lé-fo-no",
        "bi-ci-cle-ta", "cho-co-la-te", "pa-ra-guas", "e-le-fan-te", "ji-ra-fa", "mo-no", "pez", "tren", "ca-ba-llo",
        "man-za-na", "fre-sa", "u-va", "pi-ña", "o-so", "a-vión", "co-ne-jo", "to-ma-te", "ven-ta-na", "puer-ta",
        "es-tre-lla", "ca-mi-se-ta", "ga-lle-ta", "li-bro", "lá-piz", "go-ma", "mo-chi-la", "ca-me-llo", "tor-tu-ga",
        "hi-po-pó-ta-mo", "co-co-dri-lo", "pa-ya-so", "nu-be", "bo-ca", "di-no-sau-rio", "se-má-fo-ro", "a-be-ja",
        "mu-ñe-ca", "pe-lu-che", "le-che", "dien-te", "ne-ve-ra", "ca-ma", "sa-po", "ro-sa", "pa-ta-ta", "na-ran-ja",
    ).distinct()

    private val rhymes = listOf(
        listOf("gato", "pato", "zapato", "plato", "rato"),
        listOf("luna", "cuna", "aceituna", "laguna"),
        listOf("ratón", "camión", "balón", "melón", "avión", "botón"),
        listOf("mesa", "fresa", "princesa", "sorpresa"),
        listOf("silla", "ardilla", "rodilla", "mantequilla"),
        listOf("rosa", "mariposa", "osa", "baldosa"),
        listOf("cohete", "juguete", "paquete", "chupete"),
        listOf("ventana", "manzana", "rana", "campana"),
        listOf("helado", "pescado", "tejado", "soldado"),
    )

    private fun GeneratedBuilder.lettersAndSounds() {
        val words = syllables.map { it.replace("-", "") }
        val letters = "ABCDEFGHIJLMNOPRSTUVZ".map { it.toString() }
        syllables.forEach { split ->
            val word = split.replace("-", "")
            val parts = split.split("-")
            val first = stripAccents(word.first().uppercase())
            es(LETTERS_AND_SOUNDS, 0..0, if (parts.size <= 2) 1 else 2, "¿Con qué letra empieza «$word»?", first, pick(letters - first, word),
                hint = "Di la palabra despacio y escucha el primer sonido.")
            es(LETTERS_AND_SOUNDS, 0..0, 3, "¿Con qué letra termina «$word»?", stripAccents(word.last().uppercase()), pick(letters - stripAccents(word.last().uppercase()), word + "fin"))
            val count = parts.size
            val counts = listOf("1", "2", "3", "4", "5").filter { it != "$count" }
            es(LETTERS_AND_SOUNDS, if (count <= 3) 0..1 else 1..1, minOf(count, 5), "¿Cuántas sílabas tiene «$word»?", "$count", pick(counts, word),
                hint = "Da una palmada por cada trozo: ${parts.joinToString("-")}.")
            if (count >= 2) {
                val firstSyllables = syllables.map { it.split("-").first() }.distinct().filter { it != parts.first() }
                es(LETTERS_AND_SOUNDS, 1..1, 2, "¿Con qué sílaba empieza «$word»?", parts.first(), pick(firstSyllables, word))
                val lastSyllables = syllables.map { it.split("-").last() }.distinct().filter { it != parts.last() }
                es(LETTERS_AND_SOUNDS, 1..1, 3, "¿Con qué sílaba termina «$word»?", parts.last(), pick(lastSyllables, word + "!"))
                val otherCounts = syllables.filter { it.split("-").size != count }.map { it.replace("-", "") }
                es(LETTERS_AND_SOUNDS, 1..1, 4, "¿Qué palabra tiene $count sílabas?", word, pick(otherCounts, word + count))
            }
            val sameStart = words.filter { it != word && stripAccents(it.first().toString()) != stripAccents(word.first().toString()) }
            es(LETTERS_AND_SOUNDS, 0..0, 2, "¿Qué palabra empieza por ${first}?", word, pick(sameStart, word + "?"))
        }
        for (group in rhymes) {
            val others = rhymes.filter { it !== group }.flatten()
            for (word in group) for (partner in group) {
                if (word == partner) continue
                es(LETTERS_AND_SOUNDS, 0..1, 3, "¿Qué palabra rima con «$word»?", partner, pick(others, word + partner),
                    hint = "Las palabras que riman terminan igual.")
            }
        }
    }

    // ------------------------------------------------------------------ spelling

    private val spellingWords: Map<Int, List<String>> = mapOf(
        1 to listOf(
            "campo", "tambor", "sombrero", "bombero", "trompeta", "lámpara", "hombre", "tiempo", "embudo", "perro", "carro", "torre",
            "gorra", "burro", "queso", "quince", "máquina", "paquete", "casa", "cuna", "mosquito", "pequeño", "ratón", "rueda",
            "barco", "ventana", "camión", "jamón", "cocodrilo",
        ),
        2 to listOf(
            "gigante", "girasol", "gente", "guerra", "juguete", "hoguera", "águila", "guisante", "jirafa", "zapato", "cereza",
            "cielo", "cine", "zorro", "taza", "azúcar", "cena", "cocina", "brazo", "libro", "blanco", "tabla", "mueble", "cable",
            "bruja", "abrigo", "nube", "manzana", "cerilla",
        ),
        3 to listOf(
            "cantaba", "jugaba", "saltaba", "bailaba", "estudiaba", "hormiga", "hielo", "huevo", "hueso", "helado", "hoja", "hilo",
            "humo", "hermano", "hospital", "lluvia", "llave", "calle", "gallina", "caballo", "playa", "yema", "rayo", "payaso",
            "ayer", "mayo", "canción", "sofá", "café", "jabón", "autobús", "también", "avión", "caracol",
        ),
        4 to listOf(
            "árbol", "lápiz", "fácil", "difícil", "césped", "azúcar", "móvil", "pájaro", "música", "número", "plátano", "teléfono",
            "médico", "sábado", "miércoles", "pingüino", "cigüeña", "paragüero", "vergüenza", "bilingüe", "murciélago", "brújula",
            "búho", "lágrima", "relámpago",
        ),
        5 to listOf(
            "canción", "estación", "atención", "televisión", "explosión", "decisión", "ilusión", "excursión", "emoción", "invitación",
            "recoger", "proteger", "elegir", "dirigir", "corregir", "escoger", "escribir", "recibir", "subir", "describir", "prohibir",
            "nevera", "viajar", "joven", "biblioteca", "llovizna",
        ),
        6 to listOf(
            "país", "maíz", "baúl", "día", "tío", "río", "oído", "frío", "poesía", "zanahoria", "almohada", "prohibido", "ahorrar",
            "exterior", "examen", "extraño", "excelente", "hierba", "huésped", "vehículo", "deshacer", "búsqueda", "geografía",
            "jirafa", "herramienta", "inmediatamente",
        ),
    )

    /** Realistic wrong spellings of a correct word, from the usual confusions in Spanish. */
    private fun misspellings(word: String): List<String> {
        val out = LinkedHashSet<String>()
        fun each(target: String, replacement: String, guard: (Int) -> Boolean = { true }) {
            var index = word.indexOf(target)
            while (index >= 0) {
                if (guard(index)) out += word.substring(0, index) + replacement + word.substring(index + target.length)
                index = word.indexOf(target, index + 1)
            }
        }
        fun next(i: Int, length: Int) = word.getOrNull(i + length)
        each("ción", "sión"); each("ción", "cion"); each("sión", "ción"); each("sión", "sion")
        each("mp", "np"); each("mb", "nb")
        each("rr", "r")
        each("gü", "gu")
        each("gue", "ge"); each("gui", "gi")
        each("ge", "je"); each("gi", "ji"); each("je", "ge"); each("ji", "gi")
        each("qu", "k"); each("qu", "c")
        each("ll", "y"); each("y", "ll") { it > 0 && it < word.length - 1 }
        each("b", "v"); each("v", "b")
        each("z", "s"); each("ce", "se"); each("ci", "si"); each("ce", "ze"); each("ci", "zi")
        each("c", "k") { next(it, 1) in listOf('a', 'o', 'u') }
        each("x", "s")
        if (word.startsWith("h")) out += word.drop(1)
        if (word.first() in "aeiouáéíóú") out += "h$word"
        if (word.contains('h') && !word.startsWith("h") && !word.contains("ch")) out += word.replaceFirst("h", "")
        val plain = stripAccents(word)
        if (plain != word) {
            out += plain
            val vowels = plain.indices.filter { plain[it] in "aeiou" }
            val accented = word.indexOfFirst { it in "áéíóú" }
            vowels.filter { it != accented }.take(2).forEach { i -> out += plain.substring(0, i) + accent(plain[i]) + plain.substring(i + 1) }
        } else {
            val vowels = word.indices.filter { word[it] in "aeiou" }
            vowels.take(2).forEach { i -> out += word.substring(0, i) + accent(word[i]) + word.substring(i + 1) }
        }
        out -= word
        return out.toList()
    }

    private fun accent(vowel: Char): Char = when (vowel) {
        'a' -> 'á'; 'e' -> 'é'; 'i' -> 'í'; 'o' -> 'ó'; 'u' -> 'ú'; else -> vowel
    }

    private fun spellingHint(word: String): String? = when {
        word.contains("mp") || word.contains("mb") -> "Antes de p y b siempre se escribe m."
        word.contains("gü") -> "La diéresis (ü) hace que suene la u entre la g y la e o la i."
        word.contains("gue") || word.contains("gui") -> "Para el sonido suave «gue» o «gui» escribimos gu."
        word.contains("rr") -> "Entre vocales, el sonido fuerte de la r se escribe rr."
        word.endsWith("aba") -> "El pasado en -aba se escribe siempre con b."
        word.endsWith("ción") -> "Muchas palabras acaban en -ción: canción, estación, atención."
        word.endsWith("sión") -> "Palabras como televisión o explosión acaban en -sión."
        word.endsWith("ger") || word.endsWith("gir") -> "Los verbos en -ger y -gir se escriben con g (menos tejer y crujir)."
        word.endsWith("bir") -> "Los verbos en -bir se escriben con b (menos hervir, servir y vivir)."
        word.startsWith("h") -> "Esta palabra empieza por h, aunque la h no suena."
        word.contains("qu") -> "Delante de e y de i, el sonido «k» se escribe qu."
        word.contains("ll") -> "Esta palabra se escribe con ll."
        word.any { it in "áéíóú" } -> "Fíjate en la tilde: ¿qué sílaba suena más fuerte?"
        word.contains('z') -> "Con a, o y u se escribe z; con e e i, normalmente c."
        word.contains('j') || word.contains("ge") || word.contains("gi") -> "Ojo con g y j: suenan igual delante de e y de i."
        else -> null
    }

    private fun GeneratedBuilder.spelling() {
        for ((grade, words) in spellingWords) {
            val range = grade..minOf(grade + 1, 6)
            words.forEachIndexed { i, word ->
                val wrong = pick(misspellings(word), word)
                if (wrong.size < 2) return@forEachIndexed
                val difficulty = 1 + i * 5 / words.size
                es(SPELLING, range, difficulty, "¿Qué palabra está bien escrita?", word, wrong, spellingHint(word))
            }
        }
        val plurals = listOf(
            "lápiz" to "lápices", "pez" to "peces", "luz" to "luces", "nariz" to "narices", "voz" to "voces", "raíz" to "raíces",
            "cruz" to "cruces", "actriz" to "actrices", "disfraz" to "disfraces", "lombriz" to "lombrices", "perdiz" to "perdices",
            "avestruz" to "avestruces", "capataz" to "capataces", "vez" to "veces",
        )
        for ((single, plural) in plurals) {
            es(SPELLING, 3..4, 3, "¿Cuál es el plural de «$single»?", plural, listOf(single + "es", single + "s", plural.replace('c', 's')),
                hint = "Cuando una palabra acaba en z, el plural cambia la z por c: -ces.")
        }
        val tricky = listOf(
            Triple("Este regalo es para ___.", "mí", listOf("mi", "me")) to "«mí» con tilde es pronombre; «mi» sin tilde va delante de un nombre.",
            Triple("___ hermano se llama Pablo.", "Mi", listOf("Mí", "Me")) to "«mi» sin tilde va delante de un nombre.",
            Triple("¿___ quieres agua?", "Tú", listOf("Tu", "Te")) to "«tú» con tilde es la persona: tú quieres.",
            Triple("___ mochila es azul.", "Tu", listOf("Tú", "Te")) to "«tu» sin tilde va delante de un nombre: tu mochila.",
            Triple("Se lo di a ___.", "él", listOf("el", "le")) to "«él» con tilde es la persona.",
            Triple("___ perro ladra mucho.", "El", listOf("Él", "Le")) to "«el» sin tilde es un artículo.",
            Triple("Quiero un poco ___ té.", "de", listOf("dé", "del")) to "«de» sin tilde es una preposición.",
            Triple("Me gusta el ___ con limón.", "té", listOf("te", "tè")) to "«té» con tilde es la bebida.",
            Triple("___ que sí iré a tu fiesta.", "Sé", listOf("Se", "Cé")) to "«sé» con tilde viene del verbo saber.",
            Triple("Quiero ir, ___ no puedo.", "mas", listOf("más", "mash")) to "«mas» sin tilde significa «pero».",
            Triple("Quiero ___ tarta, por favor.", "más", listOf("mas", "mäs")) to "«más» con tilde indica cantidad.",
            Triple("No vino ___ estaba enfermo.", "porque", listOf("por qué", "porqué")) to "«porque» junto y sin tilde explica la causa.",
            Triple("¿___ no vienes al parque?", "Por qué", listOf("Porque", "Porqué")) to "En las preguntas se escribe «por qué», separado y con tilde.",
            Triple("Vamos ___ la película.", "a ver", listOf("haber", "aver")) to "«a ver» viene del verbo ver.",
            Triple("Puede ___ tormenta esta tarde.", "haber", listOf("a ver", "aver")) to "«haber» es un verbo: puede haber, debe haber.",
            Triple("He ___ los deberes.", "hecho", listOf("echo", "exo")) to "«hecho» viene del verbo hacer.",
            Triple("Siempre ___ de menos a mi abuela.", "echo", listOf("hecho", "eco")) to "«echar de menos» se escribe sin h.",
            Triple("Mi hermano ___ al fútbol los sábados.", "juega", listOf("jüega", "guega")) to "«juega» viene de jugar y se escribe con j.",
            Triple("La ___ del perro es muy suave.", "lana", listOf("llana", "hlana")) to "«lana» se escribe con una sola l.",
            Triple("Voy a ___ la puerta.", "abrir", listOf("havrir", "abrír")) to "«abrir» se escribe con b y sin h.",
        )
        tricky.forEachIndexed { i, (q, hint) ->
            es(SPELLING, if (i < 11) 4..6 else 5..6, 3 + i % 3, q.first, q.second, q.third, hint)
        }
    }

    // ------------------------------------------------------------------ vocabulary

    private class Pair2(val a: String, val b: String, val grade: Int, val group: Int)

    private val antonyms = listOf(
        Pair2("grande", "pequeño", 0, 1), Pair2("alto", "bajo", 1, 1), Pair2("frío", "caliente", 0, 2), Pair2("día", "noche", 0, 3),
        Pair2("abrir", "cerrar", 1, 4), Pair2("subir", "bajar", 1, 5), Pair2("rápido", "lento", 1, 6), Pair2("limpio", "sucio", 1, 7),
        Pair2("lleno", "vacío", 1, 8), Pair2("alegre", "triste", 1, 9), Pair2("encender", "apagar", 2, 10), Pair2("mojado", "seco", 1, 11),
        Pair2("fuerte", "débil", 2, 12), Pair2("ganar", "perder", 2, 13), Pair2("entrar", "salir", 1, 14), Pair2("dentro", "fuera", 1, 15),
        Pair2("cerca", "lejos", 1, 16), Pair2("nuevo", "viejo", 0, 17), Pair2("ancho", "estrecho", 2, 18), Pair2("pesado", "ligero", 2, 19),
        Pair2("dulce", "salado", 2, 20), Pair2("empezar", "terminar", 2, 21), Pair2("recordar", "olvidar", 3, 22), Pair2("verdad", "mentira", 2, 23),
        Pair2("comprar", "vender", 2, 24), Pair2("valiente", "cobarde", 3, 25), Pair2("generoso", "tacaño", 4, 26), Pair2("aparecer", "desaparecer", 3, 27),
        Pair2("obedecer", "desobedecer", 3, 28), Pair2("ordenado", "desordenado", 2, 29), Pair2("posible", "imposible", 3, 30),
        Pair2("antiguo", "moderno", 3, 17), Pair2("aceptar", "rechazar", 4, 31), Pair2("construir", "destruir", 4, 32), Pair2("ataque", "defensa", 4, 33),
        Pair2("optimista", "pesimista", 5, 34), Pair2("máximo", "mínimo", 5, 35), Pair2("público", "privado", 5, 36), Pair2("temporal", "permanente", 6, 37),
        Pair2("sencillo", "complicado", 4, 38), Pair2("exterior", "interior", 5, 39), Pair2("escaso", "abundante", 5, 40), Pair2("amigo", "enemigo", 2, 41),
        Pair2("ruidoso", "silencioso", 3, 42), Pair2("delante", "detrás", 1, 43), Pair2("arriba", "abajo", 0, 44), Pair2("joven", "anciano", 3, 17),
        Pair2("caro", "barato", 2, 45), Pair2("duro", "blando", 1, 46), Pair2("feliz", "desgraciado", 4, 9), Pair2("unir", "separar", 3, 47),
        Pair2("prohibir", "permitir", 5, 48), Pair2("ventaja", "inconveniente", 6, 49), Pair2("superficial", "profundo", 6, 50),
    )

    private val synonyms = listOf(
        Pair2("contento", "alegre", 1, 1), Pair2("bonito", "precioso", 2, 2), Pair2("empezar", "comenzar", 2, 3), Pair2("rápido", "veloz", 2, 4),
        Pair2("miedo", "temor", 3, 5), Pair2("casa", "hogar", 3, 6), Pair2("cara", "rostro", 3, 7), Pair2("andar", "caminar", 2, 8),
        Pair2("terminar", "acabar", 2, 9), Pair2("listo", "inteligente", 3, 10), Pair2("enfadado", "enojado", 3, 11), Pair2("regalo", "obsequio", 4, 12),
        Pair2("cansado", "agotado", 3, 13), Pair2("ayudar", "auxiliar", 4, 14), Pair2("valiente", "intrépido", 5, 15), Pair2("hablar", "conversar", 4, 16),
        Pair2("enorme", "gigantesco", 3, 17), Pair2("tranquilo", "sereno", 4, 18), Pair2("brillante", "reluciente", 4, 19), Pair2("observar", "contemplar", 5, 20),
        Pair2("diferente", "distinto", 3, 21), Pair2("alumno", "estudiante", 3, 22), Pair2("famoso", "célebre", 5, 23), Pair2("sabio", "erudito", 6, 24),
        Pair2("útil", "provechoso", 6, 25), Pair2("lento", "pausado", 4, 26), Pair2("perro", "can", 4, 27), Pair2("mirar", "ver", 1, 28),
        Pair2("pelo", "cabello", 2, 29), Pair2("barco", "embarcación", 4, 30), Pair2("cariño", "afecto", 4, 31), Pair2("triste", "apenado", 3, 32),
        Pair2("ancho", "amplio", 4, 33), Pair2("delgado", "flaco", 2, 34), Pair2("charlar", "platicar", 6, 16), Pair2("escoger", "elegir", 3, 35),
        Pair2("lanzar", "arrojar", 4, 36), Pair2("tirar", "lanzar", 2, 36), Pair2("vivienda", "domicilio", 5, 6), Pair2("comienzo", "inicio", 4, 3),
    )

    private val categories = mapOf(
        "una fruta" to listOf("manzana", "pera", "plátano", "naranja", "fresa", "uva", "sandía", "melón", "piña", "cereza"),
        "un animal" to listOf("perro", "gato", "león", "elefante", "pato", "caballo", "conejo", "ratón", "jirafa", "tortuga"),
        "un color" to listOf("rojo", "azul", "verde", "amarillo", "blanco", "negro", "morado", "gris"),
        "una prenda de ropa" to listOf("camiseta", "pantalón", "calcetín", "falda", "abrigo", "gorro", "bufanda", "jersey"),
        "un medio de transporte" to listOf("coche", "tren", "avión", "barco", "moto", "bicicleta", "autobús", "camión"),
        "un mueble" to listOf("mesa", "silla", "cama", "sofá", "armario", "estantería"),
        "un instrumento musical" to listOf("guitarra", "piano", "tambor", "flauta", "violín", "trompeta"),
    )

    private fun GeneratedBuilder.vocabulary() {
        fun pairs(list: List<Pair2>, prompt: (String) -> String, hint: String) {
            for (pair in list) {
                val others = list.filter { it.group != pair.group }.flatMap { listOf(it.a, it.b) }
                val range = pair.grade..minOf(pair.grade + 1, 6)
                es(VOCABULARY, range, 1 + (pair.a.length + pair.grade) % 4, prompt(pair.a), pair.b, pick(others, pair.a + pair.b), hint)
                es(VOCABULARY, range, 2 + (pair.b.length + pair.grade) % 4, prompt(pair.b), pair.a, pick(others, pair.b + pair.a), hint)
            }
        }
        pairs(antonyms, { "¿Cuál es lo contrario de «$it»?" }, "Busca la palabra que significa justo lo opuesto.")
        pairs(synonyms, { "¿Qué palabra significa lo mismo que «$it»?" }, "Los sinónimos son palabras que significan lo mismo.")

        for ((category, words) in categories) {
            val others = categories.filterKeys { it != category }.values.flatten()
            for (word in words) {
                es(VOCABULARY, 0..1, 1, "¿Cuál de estas palabras es $category?", word, pick(others, word + category))
            }
            for (otherCategory in categories.keys.filter { it != category }) {
                val intruders = categories.getValue(otherCategory)
                for (k in 0 until 3) {
                    val three = pick(words, category + otherCategory + k)
                    val odd = intruders[(k * 3 + category.length) % intruders.size]
                    val shown = pick(three + odd, odd + k, 4)
                    es(VOCABULARY, 1..2, 3, "¿Qué palabra sobra? ${shown.joinToString(", ")}", odd, three,
                        hint = "Tres palabras son del mismo grupo; busca la que no encaja.")
                }
            }
        }

        val diminutives = listOf(
            listOf("casa", "casita", "casona", "casucha"), listOf("perro", "perrito", "perrazo", "perrote"), listOf("gato", "gatito", "gatazo", "gatote"),
            listOf("mesa", "mesita", "mesón", "mesaza"), listOf("libro", "librito", "librote", "librazo"), listOf("coche", "cochecito", "cochazo", "cochón"),
            listOf("flor", "florecita", "florón", "florita"), listOf("pez", "pececito", "pezito", "pezón"), listOf("árbol", "arbolito", "arbolazo", "árbolita"),
            listOf("pájaro", "pajarito", "pajarraco", "pájarito"), listOf("ratón", "ratoncito", "ratonazo", "ratónito"), listOf("camión", "camioncito", "camionazo", "camiónito"),
            listOf("sol", "solecito", "solazo", "solito"), listOf("abuela", "abuelita", "abuelaza", "abuelona"), listOf("zapato", "zapatito", "zapatazo", "zapatón"),
        )
        for ((word, small, a, b) in diminutives) {
            es(VOCABULARY, 2..3, 2, "¿Cuál es el diminutivo de «$word»?", small, listOf(a, b, word),
                hint = "El diminutivo hace la palabra más pequeña: -ito, -ita, -cito.")
        }
        val compounds = listOf(
            Triple("saca", "puntas", "sacapuntas"), Triple("para", "aguas", "paraguas"), Triple("abre", "latas", "abrelatas"), Triple("cumple", "años", "cumpleaños"),
            Triple("lava", "platos", "lavaplatos"), Triple("rasca", "cielos", "rascacielos"), Triple("gira", "sol", "girasol"), Triple("pasa", "tiempo", "pasatiempo"),
            Triple("medio", "día", "mediodía"), Triple("agrio", "dulce", "agridulce"), Triple("salva", "vidas", "salvavidas"), Triple("guarda", "barros", "guardabarros"),
            Triple("corta", "césped", "cortacésped"), Triple("balón", "cesto", "baloncesto"), Triple("porta", "aviones", "portaaviones"), Triple("pinta", "labios", "pintalabios"),
        )
        val compoundWords = compounds.map { it.third }
        for ((first, second, whole) in compounds) {
            es(VOCABULARY, 2..3, 2, "¿Qué palabra compuesta se forma con «$first» y «$second»?", whole, pick(compoundWords - whole, whole))
            es(VOCABULARY, 2..3, 3, "¿Cuál de estas es una palabra compuesta?", whole, pick(listOf("mesa", "ventana", "pelota", "camino", "zapato", "cuaderno", "montaña", "jardín"), whole),
                hint = "Una palabra compuesta une dos palabras: saca + puntas.")
        }
        val prefixed = listOf(
            "hacer" to "deshacer", "atar" to "desatar", "posible" to "imposible", "útil" to "inútil", "cómodo" to "incómodo", "ordenado" to "desordenado",
            "feliz" to "infeliz", "legal" to "ilegal", "responsable" to "irresponsable", "obedecer" to "desobedecer", "abrochar" to "desabrochar",
            "visible" to "invisible", "paciente" to "impaciente", "conocido" to "desconocido", "tapar" to "destapar", "real" to "irreal",
        )
        for ((base, opposite) in prefixed) {
            val wrong = listOf("des$base", "in$base", "im$base", "ir$base", "re$base", "anti$base").filter { it != opposite }
            es(VOCABULARY, 3..4, 3, "¿Qué palabra con prefijo significa lo contrario de «$base»?", opposite, pick(wrong, base),
                hint = "Los prefijos des-, in-, im-, i- e ir- dan el significado contrario.")
        }
        val demonyms = listOf(
            "Madrid" to "madrileño", "Sevilla" to "sevillano", "Valencia" to "valenciano", "Barcelona" to "barcelonés", "Galicia" to "gallego",
            "Andalucía" to "andaluz", "Cataluña" to "catalán", "Asturias" to "asturiano", "Canarias" to "canario", "Bilbao" to "bilbaíno",
            "Málaga" to "malagueño", "Zaragoza" to "zaragozano", "Toledo" to "toledano", "Granada" to "granadino", "Cádiz" to "gaditano",
            "Murcia" to "murciano", "Burgos" to "burgalés", "Salamanca" to "salmantino", "Francia" to "francés", "Italia" to "italiano",
            "Alemania" to "alemán", "Portugal" to "portugués", "Marruecos" to "marroquí", "México" to "mexicano", "Argentina" to "argentino",
            "Huelva" to "onubense", "Extremadura" to "extremeño",
        )
        for ((place, name) in demonyms) {
            es(VOCABULARY, 4..5, if (name.startsWith(place.lowercase().take(3))) 2 else 4, "¿Cómo se llama a una persona de $place?", name,
                pick(demonyms.map { it.second } - name, place), hint = "El gentilicio dice de dónde es alguien.")
        }
        val idioms = listOf(
            "estar en las nubes" to "estar distraído", "tomar el pelo" to "burlarse de alguien", "echar una mano" to "ayudar",
            "costar un ojo de la cara" to "ser muy caro", "ser pan comido" to "ser muy fácil", "meter la pata" to "equivocarse",
            "dar la lata" to "molestar mucho", "ponerse rojo como un tomate" to "sentir vergüenza", "llover a cántaros" to "llover muchísimo",
            "quedarse en blanco" to "no acordarse de nada", "tirar la toalla" to "rendirse", "estar hecho polvo" to "estar muy cansado",
            "no tener pelos en la lengua" to "decir lo que se piensa", "estar como pez en el agua" to "estar muy a gusto",
            "ir al grano" to "hablar de lo importante sin rodeos", "con las manos en la masa" to "en el momento de hacer algo",
        )
        for ((phrase, meaning) in idioms) {
            es(VOCABULARY, 5..6, 3, "¿Qué significa «$phrase»?", meaning, pick(idioms.map { it.second } - meaning, phrase),
                hint = "Las frases hechas no se entienden palabra por palabra.")
        }
        val proverbs = listOf(
            "Más vale tarde que nunca" to "es mejor hacer algo tarde que no hacerlo",
            "A quien madruga, Dios le ayuda" to "levantarse pronto trae ventajas",
            "Perro ladrador, poco mordedor" to "quien amenaza mucho rara vez hace daño",
            "En boca cerrada no entran moscas" to "a veces es mejor callar",
            "Más vale pájaro en mano que ciento volando" to "es mejor algo seguro que mucho inseguro",
            "No hay mal que por bien no venga" to "de algo malo puede salir algo bueno",
            "Dime con quién andas y te diré quién eres" to "los amigos dicen mucho de nosotros",
            "Quien siembra, recoge" to "el esfuerzo da su fruto",
            "Ojos que no ven, corazón que no siente" to "lo que no sabemos no nos duele",
            "A buen entendedor, pocas palabras bastan" to "quien entiende no necesita largas explicaciones",
        )
        for ((proverb, meaning) in proverbs) {
            es(VOCABULARY, 6..6, 4, "¿Qué quiere decir el refrán «$proverb»?", meaning, pick(proverbs.map { it.second } - meaning, proverb))
        }
        val families = listOf(
            "mar" to (listOf("marinero", "marea", "marino") to listOf("martillo", "marcha", "mármol")),
            "pan" to (listOf("panadero", "panadería", "empanada") to listOf("pantalla", "pantalón", "pantano")),
            "flor" to (listOf("florero", "floristería", "florecer") to listOf("flojo", "flotar", "flequillo")),
            "libro" to (listOf("librería", "librero", "libreta") to listOf("libre", "liebre", "libra")),
            "zapato" to (listOf("zapatero", "zapatilla", "zapatería") to listOf("zapping", "zarza", "zanahoria")),
            "tierra" to (listOf("terreno", "terrestre", "enterrar") to listOf("terror", "ternera", "termo")),
            "agua" to (listOf("acuático", "aguacero", "desaguar") to listOf("águila", "aguja", "agudo")),
        )
        for ((root, sets) in families) {
            val (members, traps) = sets
            for (member in members) {
                es(VOCABULARY, 3..4, 4, "¿Qué palabra es de la familia de «$root»?", member, traps,
                    hint = "Las palabras de una familia comparten la raíz y el significado.")
            }
        }
    }

    // ------------------------------------------------------------------ grammar

    private enum class Tense(val label: String, val simple: String) {
        PRESENT("presente", "presente"),
        PRETERITE("pretérito perfecto simple", "pasado"),
        IMPERFECT("pretérito imperfecto", "pasado"),
        FUTURE("futuro", "futuro"),
        CONDITIONAL("condicional", "condicional"),
        PERFECT("pretérito perfecto compuesto", "pasado"),
    }

    private val persons = listOf("yo", "tú", "él", "nosotros", "vosotros", "ellos")
    private val personLabels = listOf(
        "primera persona del singular (yo)", "segunda persona del singular (tú)", "tercera persona del singular (él, ella)",
        "primera persona del plural (nosotros)", "segunda persona del plural (vosotros)", "tercera persona del plural (ellos, ellas)",
    )

    private val verbs = listOf(
        "cantar", "saltar", "bailar", "hablar", "pintar", "nadar", "caminar", "mirar", "escuchar", "ayudar", "estudiar", "cocinar",
        "dibujar", "trabajar", "lavar", "comer", "beber", "correr", "aprender", "vender", "barrer", "comprender", "temer",
        "vivir", "subir", "partir", "decidir", "recibir", "compartir", "escribir", "abrir", "permitir",
    )

    private fun conjugate(verb: String, tense: Tense, person: Int): String {
        val stem = verb.dropLast(2)
        val type = verb.takeLast(2)
        val endings = when (tense) {
            Tense.PRESENT -> when (type) {
                "ar" -> listOf("o", "as", "a", "amos", "áis", "an")
                "er" -> listOf("o", "es", "e", "emos", "éis", "en")
                else -> listOf("o", "es", "e", "imos", "ís", "en")
            }
            Tense.PRETERITE -> if (type == "ar") listOf("é", "aste", "ó", "amos", "asteis", "aron") else listOf("í", "iste", "ió", "imos", "isteis", "ieron")
            Tense.IMPERFECT -> if (type == "ar") listOf("aba", "abas", "aba", "ábamos", "abais", "aban") else listOf("ía", "ías", "ía", "íamos", "íais", "ían")
            Tense.FUTURE -> return verb + listOf("é", "ás", "á", "emos", "éis", "án")[person]
            Tense.CONDITIONAL -> return verb + listOf("ía", "ías", "ía", "íamos", "íais", "ían")[person]
            Tense.PERFECT -> {
                val participle = when (verb) {
                    "escribir" -> "escrito"
                    "abrir" -> "abierto"
                    else -> stem + if (type == "ar") "ado" else "ido"
                }
                return listOf("he", "has", "ha", "hemos", "habéis", "han")[person] + " " + participle
            }
        }
        return stem + endings[person]
    }

    private fun GeneratedBuilder.grammar() {
        val types = listOf("un sustantivo (nombre)", "un adjetivo", "un verbo", "un adverbio")
        val words = listOf(
            listOf("mesa", "perro", "niña", "ciudad", "árbol", "libro", "montaña", "amigo", "ventana", "río", "pelota", "maestra", "alegría", "Lucía"),
            listOf("alto", "bonita", "rojo", "feliz", "rápido", "suave", "enorme", "divertido", "tranquila", "amable", "fría", "valiente"),
            listOf("correr", "saltar", "comer", "escribir", "cantar", "dormir", "leer", "jugar", "pintar", "nadar", "pensar", "llover"),
            listOf("rápidamente", "ayer", "aquí", "muy", "nunca", "siempre", "lejos", "despacio", "bien", "pronto", "allí", "tampoco"),
        )
        words.forEachIndexed { type, list ->
            val grades = if (type == 3) 4..5 else 2..4
            val choices = if (type == 3) types else types.take(3) + "un adverbio"
            for (word in list) {
                es(GRAMMAR, grades, if (type == 3) 4 else 2, "¿Qué clase de palabra es «$word»?", types[type], choices - types[type],
                    hint = "Sustantivo: nombra. Adjetivo: dice cómo es. Verbo: dice lo que se hace.")
                val others = words.filterIndexed { i, _ -> i != type && (i != 3 || type == 3) }.flatten()
                es(GRAMMAR, grades, 3, "¿Cuál de estas palabras es ${types[type]}?", word, pick(others, word))
            }
        }
        val articles = listOf(
            "mesa" to "la", "perro" to "el", "casas" to "las", "libros" to "los", "niña" to "la", "árboles" to "los", "flores" to "las", "sol" to "el",
            "luna" to "la", "coches" to "los", "manos" to "las", "día" to "el", "mapa" to "el", "sillas" to "las", "lápiz" to "el", "nariz" to "la",
            "leche" to "la", "nubes" to "las", "zapatos" to "los", "canción" to "la", "camión" to "el", "problema" to "el", "foto" to "la", "moto" to "la",
        )
        for ((noun, article) in articles) {
            es(GRAMMAR, 1..2, if (noun in listOf("día", "mapa", "problema", "foto", "moto", "mano")) 4 else 1, "¿Qué artículo va delante de «$noun»?", article,
                listOf("el", "la", "los", "las") - article, hint = "Fíjate si la palabra es masculina o femenina, y si es una o son varias.")
        }
        val plurals = listOf(
            "árbol" to "árboles", "flor" to "flores", "camión" to "camiones", "sofá" to "sofás", "casa" to "casas", "ratón" to "ratones", "mar" to "mares",
            "reloj" to "relojes", "papel" to "papeles", "pared" to "paredes", "león" to "leones", "jardín" to "jardines", "avión" to "aviones", "rey" to "reyes",
            "examen" to "exámenes", "joven" to "jóvenes", "autobús" to "autobuses", "lunes" to "lunes", "mamá" to "mamás", "color" to "colores",
        )
        for ((single, plural) in plurals) {
            val wrong = listOf(single + "s", single + "es", stripAccents(plural), plural + "s").filter { it != plural }
            es(GRAMMAR, if (single in listOf("examen", "joven", "autobús", "lunes")) 3..4 else 1..2, 2, "¿Cuál es el plural de «$single»?", plural, wrong)
        }
        val feminine = listOf(
            "niño" to "niña", "gato" to "gata", "león" to "leona", "actor" to "actriz", "caballo" to "yegua", "toro" to "vaca", "gallo" to "gallina",
            "rey" to "reina", "príncipe" to "princesa", "padre" to "madre", "profesor" to "profesora", "hombre" to "mujer", "tigre" to "tigresa",
            "héroe" to "heroína", "emperador" to "emperatriz", "carnero" to "oveja", "yerno" to "nuera",
        )
        for ((male, female) in feminine) {
            val wrong = (feminine.map { it.second } - female).let { pick(it, male, 2) } + (male.dropLast(1) + "a").takeIf { it != female && it != male }
            es(GRAMMAR, 1..2, if (female.startsWith(male.take(3))) 1 else 3, "¿Cuál es el femenino de «$male»?", female, wrong.filterNotNull())
        }

        // Verb tenses, built with the conjugator.
        val timeClues = mapOf(
            Tense.PRESENT to "Todos los días",
            Tense.PRETERITE to "Ayer",
            Tense.FUTURE to "Mañana",
        )
        for (verb in verbs) {
            val all = Tense.entries.associateWith { tense -> persons.indices.map { conjugate(verb, tense, it) } }
            val formsByText = all.flatMap { (tense, forms) -> forms.mapIndexed { p, f -> f to (tense to p) } }.groupBy({ it.first }, { it.second })
            persons.indices.forEach { p ->
                for ((tense, clue) in timeClues) {
                    val correct = all.getValue(tense)[p]
                    val wrong = Tense.entries.filter { it != tense }.map { all.getValue(it)[p] } + all.getValue(tense)[(p + 3) % 6]
                    es(GRAMMAR, 3..4, if (tense == Tense.PRESENT) 1 else 2, "$clue ${persons[p]} ___ ($verb).", correct, pick(wrong, verb + p + tense),
                        hint = "La palabra «${clue.lowercase()}» indica cuándo pasa la acción.")
                }
                for (tense in listOf(Tense.IMPERFECT, Tense.CONDITIONAL, Tense.PERFECT)) {
                    val correct = all.getValue(tense)[p]
                    val wrong = Tense.entries.filter { it != tense }.map { all.getValue(it)[p] }
                    es(GRAMMAR, 4..6, if (tense == Tense.PERFECT) 3 else 4, "¿Cuál es el ${tense.label} de «$verb» con «${persons[p]}»?", correct, pick(wrong, verb + p + tense))
                }
                for (tense in Tense.entries) {
                    val form = all.getValue(tense)[p]
                    val owners = formsByText.getValue(form)
                    if (owners.map { it.first }.distinct().size == 1) {
                        if (tense in listOf(Tense.PRESENT, Tense.PRETERITE, Tense.FUTURE)) {
                            es(GRAMMAR, 3..4, 2, "¿En qué tiempo está «$form»?", tense.simple, listOf("presente", "pasado", "futuro") - tense.simple,
                                hint = "¿La acción pasa ahora, ya pasó o pasará?")
                        }
                        es(GRAMMAR, 5..6, 4, "¿En qué tiempo verbal está «$form»?", tense.label, pick(Tense.entries.map { it.label } - tense.label, form))
                    }
                    if (owners.map { it.second }.distinct().size == 1) {
                        es(GRAMMAR, 4..6, 3, "¿En qué persona está «$form»?", personLabels[p], pick(personLabels - personLabels[p], form))
                    }
                }
            }
        }

        val sentences = listOf(
            listOf("Mi hermana come manzanas en el parque.", "Mi hermana", "come", "manzanas", "el parque"),
            listOf("El perro de Luis ladra por las noches.", "El perro de Luis", "ladra", "las noches", "Luis"),
            listOf("Los niños juegan al fútbol en el recreo.", "Los niños", "juegan", "al fútbol", "el recreo"),
            listOf("Mañana viajará mi abuelo a Sevilla.", "mi abuelo", "viajará", "Mañana", "Sevilla"),
            listOf("La profesora explica la lección con calma.", "La profesora", "explica", "la lección", "con calma"),
            listOf("Ana y Pedro pintan un mural precioso.", "Ana y Pedro", "pintan", "un mural", "precioso"),
            listOf("En otoño caen las hojas de los árboles.", "las hojas de los árboles", "caen", "En otoño", "los árboles"),
            listOf("Mi gata duerme encima del sofá.", "Mi gata", "duerme", "encima", "del sofá"),
            listOf("Los pájaros construyen nidos en primavera.", "Los pájaros", "construyen", "nidos", "en primavera"),
            listOf("El cartero trae cartas todas las mañanas.", "El cartero", "trae", "cartas", "todas las mañanas"),
            listOf("Mis primos visitan el museo hoy.", "Mis primos", "visitan", "el museo", "hoy"),
            listOf("Por la tarde llegó un paquete enorme.", "un paquete enorme", "llegó", "Por la tarde", "enorme"),
        )
        for ((sentence, subject, verb, a, b) in sentences) {
            es(GRAMMAR, 4..5, if (sentence.startsWith(subject)) 2 else 4, "¿Cuál es el sujeto de «$sentence»?", subject, listOf(verb, a, b),
                hint = "El sujeto es quien hace la acción. Pregunta al verbo: ¿quién $verb?")
            es(GRAMMAR, 3..4, 2, "¿Cuál es el verbo de «$sentence»?", verb, listOf(subject, a, b), hint = "El verbo es la palabra que dice la acción.")
        }
        val pronouns = listOf(
            "María y yo" to "nosotros", "Pedro" to "él", "Las niñas" to "ellas", "Tú y Ana" to "vosotros", "Mis primos" to "ellos",
            "La profesora" to "ella", "Luis y Marta" to "ellos", "Mi madre y mi tía" to "ellas", "Tú y yo" to "nosotros", "El abuelo" to "él",
        )
        val pronounSet = listOf("yo", "tú", "él", "ella", "nosotros", "vosotros", "ellos", "ellas")
        for ((phrase, pronoun) in pronouns) {
            es(GRAMMAR, 3..4, 2, "¿Por qué pronombre cambiamos «$phrase»?", pronoun, pick(pronounSet - pronoun, phrase))
        }
        val prepositions = listOf("a", "ante", "bajo", "con", "contra", "de", "desde", "en", "entre", "hacia", "hasta", "para", "por", "según", "sin", "sobre", "tras")
        val notPrepositions = listOf("mesa", "azul", "correr", "muy", "ayer", "nosotros", "bonito", "y", "pero", "el")
        for (preposition in prepositions) {
            es(GRAMMAR, 5..6, 3, "¿Cuál de estas palabras es una preposición?", preposition, pick(notPrepositions, preposition),
                hint = "Las preposiciones unen palabras: a, ante, bajo, con, contra, de, desde...")
        }
        val superlatives = listOf(
            "grande" to "grandísimo", "alto" to "altísimo", "rápido" to "rapidísimo", "feliz" to "felicísimo", "bueno" to "buenísimo", "fácil" to "facilísimo",
            "lento" to "lentísimo", "rico" to "riquísimo", "largo" to "larguísimo", "amable" to "amabilísimo", "fuerte" to "fortísimo", "limpio" to "limpísimo",
        )
        for ((base, superlative) in superlatives) {
            val wrong = listOf("muy $superlative", base + "ísimo", base.dropLast(1) + "ísimo", "más $base").filter { it != superlative }
            es(GRAMMAR, 5..6, if (base in listOf("rico", "largo", "feliz", "fuerte", "amable")) 4 else 2, "¿Cuál es el superlativo de «$base»?", superlative, pick(wrong, base))
        }
        val sentenceTypes = listOf("enunciativa", "interrogativa", "exclamativa", "exhortativa")
        val typed = listOf(
            "Hoy hace sol." to 0, "Mi casa tiene jardín." to 0, "Los gatos duermen mucho." to 0,
            "¿Vienes mañana al parque?" to 1, "¿Cómo te llamas?" to 1, "¿Dónde está mi mochila?" to 1,
            "¡Qué bonito es el mar!" to 2, "¡Hemos ganado!" to 2, "¡Cuánto has crecido!" to 2,
            "Cierra la puerta, por favor." to 3, "Recoge tus juguetes." to 3, "Lávate las manos antes de comer." to 3,
        )
        for ((sentence, type) in typed) {
            es(GRAMMAR, 2..3, if (type == 3) 4 else 2, "¿Qué clase de oración es «$sentence»?", sentenceTypes[type], sentenceTypes - sentenceTypes[type])
        }
    }

    val built: GeneratedBuilder = generated {
        lettersAndSounds()
        spelling()
        vocabulary()
        grammar()
    }
}
