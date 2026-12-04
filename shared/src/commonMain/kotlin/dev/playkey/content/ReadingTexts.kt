package dev.playkey.content

import dev.playkey.model.Skill

/**
 * Reading comprehension: very short original texts, each with a few questions about it.
 * The prompt is the text, a blank line and the question, so the question screen can show the
 * text in its own box. Longer texts and questions that need inferring come in higher years.
 * Each question line is "question | correct | wrong | wrong | wrong".
 */
internal object ReadingTexts {
    private class Story(
        val grades: IntRange,
        val difficulty: Int,
        val en: String,
        val es: String,
        val questions: List<Pair<String, String>>,
    )

    private fun story(grades: IntRange, difficulty: Int, en: String, es: String, vararg questions: Pair<String, String>) =
        Story(grades, difficulty, en.trimIndent().replace("\n", " "), es.trimIndent().replace("\n", " "), questions.toList())

    private val stories = listOf(
        story(
            1..2, 1,
            "Leo has a red ball. He plays with his dog Tom in the park. Tom runs fast and brings the ball back.",
            "Leo tiene una pelota roja. Juega con su perro Tom en el parque. Tom corre rápido y le trae la pelota.",
            "What colour is the ball? | red | blue | green | yellow" to "¿De qué color es la pelota? | roja | azul | verde | amarilla",
            "What is the dog called? | Tom | Leo | Max | Bip" to "¿Cómo se llama el perro? | Tom | Leo | Max | Bip",
            "Where do they play? | in the park | at school | on the beach | at home" to "¿Dónde juegan? | en el parque | en el colegio | en la playa | en casa",
        ),
        story(
            1..2, 1,
            "Sara wakes up early. She eats toast and drinks milk. Then she puts on her yellow coat and walks to school with her grandma.",
            "Sara se despierta temprano. Desayuna tostadas y bebe leche. Luego se pone su abrigo amarillo y va andando al colegio con su abuela.",
            "What does Sara drink? | milk | juice | water | tea" to "¿Qué bebe Sara? | leche | zumo | agua | té",
            "Who goes with Sara to school? | her grandma | her dad | her brother | her teacher" to "¿Con quién va Sara al colegio? | con su abuela | con su padre | con su hermano | con su profesora",
            "What colour is her coat? | yellow | red | black | pink" to "¿De qué color es su abrigo? | amarillo | rojo | negro | rosa",
        ),
        story(
            1..3, 2,
            "A little frog lived in a pond. Every night she sang to the moon. One night the moon hid behind a cloud, and the frog sang louder until the cloud moved away.",
            "Una ranita vivía en una charca. Cada noche le cantaba a la luna. Una noche la luna se escondió detrás de una nube, y la rana cantó más fuerte hasta que la nube se marchó.",
            "Where did the frog live? | in a pond | in a tree | in a house | in the sea" to "¿Dónde vivía la rana? | en una charca | en un árbol | en una casa | en el mar",
            "Who did the frog sing to? | the moon | the sun | a bird | the cloud" to "¿A quién le cantaba la rana? | a la luna | al sol | a un pájaro | a la nube",
            "What did the frog do when the moon hid? | she sang louder | she went to sleep | she cried | she swam away" to "¿Qué hizo la rana cuando la luna se escondió? | cantó más fuerte | se fue a dormir | lloró | se fue nadando",
        ),
        story(
            2..3, 2,
            "On Saturday, Pablo and his mum made a cake. They needed eggs, flour and sugar. Pablo broke the eggs very carefully. The cake was in the oven for forty minutes, and it smelled wonderful.",
            "El sábado, Pablo y su madre hicieron un bizcocho. Necesitaban huevos, harina y azúcar. Pablo rompió los huevos con mucho cuidado. El bizcocho estuvo en el horno cuarenta minutos y olía de maravilla.",
            "What day did they make the cake? | Saturday | Monday | Sunday | Friday" to "¿Qué día hicieron el bizcocho? | el sábado | el lunes | el domingo | el viernes",
            "What did Pablo do? | he broke the eggs | he bought the sugar | he turned on the oven | he washed the plates" to "¿Qué hizo Pablo? | rompió los huevos | compró el azúcar | encendió el horno | fregó los platos",
            "How long was the cake in the oven? | forty minutes | ten minutes | two hours | four minutes" to "¿Cuánto tiempo estuvo en el horno? | cuarenta minutos | diez minutos | dos horas | cuatro minutos",
        ),
        story(
            2..4, 3,
            "Nora found a small bird on the ground. It could not fly because one wing was hurt. She put it in a box with a soft towel and called the animal doctor. A week later, the bird flew away from her window.",
            "Nora encontró un pajarito en el suelo. No podía volar porque tenía un ala herida. Lo metió en una caja con una toalla suave y llamó a la veterinaria. Una semana después, el pájaro salió volando desde su ventana.",
            "Why couldn't the bird fly? | one wing was hurt | it was too small | it was asleep | it was cold" to "¿Por qué no podía volar el pájaro? | tenía un ala herida | era muy pequeño | estaba dormido | tenía frío",
            "Who did Nora call? | the animal doctor | her friend | the police | her teacher" to "¿A quién llamó Nora? | a la veterinaria | a su amiga | a la policía | a su profesora",
            "How do you think Nora felt at the end? | happy | angry | bored | scared" to "¿Cómo crees que se sintió Nora al final? | contenta | enfadada | aburrida | asustada",
        ),
        story(
            3..4, 2,
            "Camels live in deserts, where there is very little water. They can walk for days without drinking. Their humps store fat, not water, and that fat gives them energy when there is no food.",
            "Los camellos viven en desiertos, donde hay muy poca agua. Pueden caminar días sin beber. Sus jorobas guardan grasa, no agua, y esa grasa les da energía cuando no hay comida.",
            "Where do camels live? | in deserts | in forests | in the snow | in rivers" to "¿Dónde viven los camellos? | en desiertos | en bosques | en la nieve | en ríos",
            "What do camels' humps store? | fat | water | sand | milk" to "¿Qué guardan las jorobas de los camellos? | grasa | agua | arena | leche",
            "What is the text mainly about? | how camels survive | how to ride a camel | the colours of the desert | camel races" to "¿De qué trata sobre todo el texto? | cómo sobreviven los camellos | cómo montar en camello | los colores del desierto | las carreras de camellos",
        ),
        story(
            3..5, 3,
            "Every year, the class planted a tree in the playground. This year it was Lucía's turn to choose. She chose an orange tree, because in winter, when the other trees have no leaves, it would still be green and full of fruit.",
            "Cada año, la clase plantaba un árbol en el patio. Este año le tocaba elegir a Lucía. Eligió un naranjo, porque en invierno, cuando los demás árboles no tienen hojas, seguiría verde y lleno de fruta.",
            "Who chose the tree this year? | Lucía | the teacher | the whole class | the head teacher" to "¿Quién eligió el árbol este año? | Lucía | la profesora | toda la clase | el director",
            "Why did she choose an orange tree? | it stays green in winter | it grows very fast | it is very tall | it has pink flowers" to "¿Por qué eligió un naranjo? | sigue verde en invierno | crece muy rápido | es muy alto | tiene flores rosas",
            "How often does the class plant a tree? | every year | every week | once only | every month" to "¿Cada cuánto planta un árbol la clase? | cada año | cada semana | solo una vez | cada mes",
        ),
        story(
            3..5, 3,
            "Marco was nervous about the swimming race. His legs were shaking. His coach told him: \"Don't look at the others. Just swim your best.\" Marco did not win, but he swam faster than ever before, and he smiled all the way home.",
            "Marco estaba nervioso por la carrera de natación. Le temblaban las piernas. Su entrenadora le dijo: «No mires a los demás. Nada lo mejor que puedas». Marco no ganó, pero nadó más rápido que nunca y volvió a casa sonriendo.",
            "How did Marco feel before the race? | nervous | sleepy | angry | bored" to "¿Cómo se sentía Marco antes de la carrera? | nervioso | dormido | enfadado | aburrido",
            "Did Marco win the race? | no | yes | it doesn't say | he didn't swim" to "¿Ganó Marco la carrera? | no | sí | no lo dice | no nadó",
            "Why was Marco smiling? | he swam faster than ever | he won a medal | the race was cancelled | his friend lost" to "¿Por qué sonreía Marco? | nadó más rápido que nunca | ganó una medalla | se suspendió la carrera | perdió su amigo",
        ),
        story(
            4..5, 3,
            "Bees visit flowers to collect nectar. While they move from flower to flower, tiny grains of pollen stick to their bodies and fall on other flowers. This helps plants make seeds and fruit. Without bees, many of the fruits we eat would be much harder to grow.",
            "Las abejas visitan las flores para recoger néctar. Al ir de flor en flor, granitos de polen se les pegan al cuerpo y caen en otras flores. Esto ayuda a las plantas a formar semillas y frutos. Sin abejas, muchas de las frutas que comemos serían mucho más difíciles de cultivar.",
            "Why do bees visit flowers? | to collect nectar | to sleep | to hide from rain | to eat leaves" to "¿Para qué visitan las abejas las flores? | para recoger néctar | para dormir | para esconderse de la lluvia | para comer hojas",
            "What sticks to the bees' bodies? | pollen | honey | water | sand" to "¿Qué se pega al cuerpo de las abejas? | polen | miel | agua | arena",
            "What would happen without bees? | many fruits would be harder to grow | there would be more flowers | plants would grow faster | nothing would change" to "¿Qué pasaría sin abejas? | muchas frutas serían más difíciles de cultivar | habría más flores | las plantas crecerían más rápido | no cambiaría nada",
        ),
        story(
            4..6, 4,
            "The old lighthouse had been dark for years. When a storm broke the town's electricity, Elena remembered the oil lamp her grandfather kept in the shed. She climbed the stairs with her father, and soon a warm light was turning over the sea again. That night, two fishing boats found their way home.",
            "El viejo faro llevaba años apagado. Cuando una tormenta dejó al pueblo sin luz, Elena se acordó del farol de aceite que su abuelo guardaba en el cobertizo. Subió las escaleras con su padre y pronto una luz cálida volvía a girar sobre el mar. Esa noche, dos barcas de pesca encontraron el camino a casa.",
            "Why was the town without electricity? | a storm broke it | the lighthouse used it all | it was a holiday | the power plant closed" to "¿Por qué se quedó el pueblo sin luz? | por una tormenta | el faro la gastó toda | era fiesta | cerró la central",
            "Where was the oil lamp? | in the shed | in the lighthouse | in the kitchen | on a boat" to "¿Dónde estaba el farol de aceite? | en el cobertizo | en el faro | en la cocina | en una barca",
            "Which word best describes Elena? | resourceful | lazy | careless | shy" to "¿Qué palabra describe mejor a Elena? | ingeniosa | perezosa | descuidada | tímida",
        ),
        story(
            5..6, 4,
            "For centuries, people believed the Earth was the centre of the universe and that the Sun moved around it. In the sixteenth century, Nicolaus Copernicus proposed the opposite: the Earth and the other planets travel around the Sun. His idea was not accepted at first, but later observations with telescopes showed he was right.",
            "Durante siglos, la gente creyó que la Tierra era el centro del universo y que el Sol giraba a su alrededor. En el siglo XVI, Nicolás Copérnico propuso lo contrario: la Tierra y los demás planetas giran alrededor del Sol. Al principio su idea no fue aceptada, pero observaciones posteriores con telescopios demostraron que tenía razón.",
            "What did people believe for centuries? | the Sun moved around the Earth | the Earth was flat and still | the Moon was a planet | there were no stars" to "¿Qué creyó la gente durante siglos? | que el Sol giraba alrededor de la Tierra | que la Tierra era plana y quieta | que la Luna era un planeta | que no había estrellas",
            "When did Copernicus propose his idea? | in the sixteenth century | in the year 2000 | in ancient Egypt | last century" to "¿Cuándo propuso Copérnico su idea? | en el siglo XVI | en el año 2000 | en el antiguo Egipto | el siglo pasado",
            "What proved Copernicus right? | observations with telescopes | a vote | a famous book | a king's order" to "¿Qué demostró que Copérnico tenía razón? | observaciones con telescopios | una votación | un libro famoso | la orden de un rey",
        ),
        story(
            5..6, 5,
            "When Ines moved to a new city, she did not know anyone at her school. At break she sat alone, drawing in her notebook. One day a boy stopped and stared at her drawing of a dragon. \"Can you teach me?\" he asked. By the end of the month, six children were drawing dragons with her at the same table.",
            "Cuando Inés se mudó a otra ciudad, no conocía a nadie en el colegio. En el recreo se sentaba sola a dibujar en su cuaderno. Un día un niño se paró a mirar su dibujo de un dragón. «¿Me enseñas?», le preguntó. A final de mes, seis niños dibujaban dragones con ella en la misma mesa.",
            "Why did Ines sit alone at first? | she did not know anyone | she was punished | she did not like games | she was ill" to "¿Por qué se sentaba Inés sola al principio? | no conocía a nadie | estaba castigada | no le gustaban los juegos | estaba enferma",
            "What changed things for Ines? | a boy asked her to teach him | the teacher moved her desk | she won a prize | she moved again" to "¿Qué cambió las cosas para Inés? | un niño le pidió que le enseñara | la profesora la cambió de sitio | ganó un premio | se volvió a mudar",
            "What is the main message of the story? | sharing what you love can make friends | drawing is a waste of time | new schools are always bad | dragons are real" to "¿Cuál es el mensaje principal de la historia? | compartir lo que te gusta ayuda a hacer amigos | dibujar es perder el tiempo | los colegios nuevos siempre son malos | los dragones existen",
        ),
        story(
            6..6, 5,
            "Plastic bottles can take hundreds of years to break down. Some towns now have machines that give a small reward for every bottle returned, and in those places far fewer bottles end up on beaches. Recycling helps, but experts agree that the best solution is to use fewer single-use bottles in the first place.",
            "Las botellas de plástico pueden tardar cientos de años en descomponerse. Algunas ciudades tienen ya máquinas que dan una pequeña recompensa por cada botella devuelta, y en esos lugares llegan muchas menos botellas a las playas. Reciclar ayuda, pero los expertos coinciden en que la mejor solución es usar menos botellas de un solo uso desde el principio.",
            "How long can a plastic bottle take to break down? | hundreds of years | a few days | one month | ten years" to "¿Cuánto puede tardar en descomponerse una botella de plástico? | cientos de años | unos días | un mes | diez años",
            "What do the machines in some towns do? | give a reward for returned bottles | make new bottles | clean the beaches | sell water" to "¿Qué hacen las máquinas de algunas ciudades? | dan una recompensa por botella devuelta | fabrican botellas nuevas | limpian las playas | venden agua",
            "According to experts, what is the best solution? | using fewer single-use bottles | recycling everything | burning plastic | building more machines" to "Según los expertos, ¿cuál es la mejor solución? | usar menos botellas de un solo uso | reciclarlo todo | quemar el plástico | construir más máquinas",
        ),
        story(
            1..2, 2,
            "It is raining. Ana puts on her boots and jumps in the puddles. Splash! Her little brother laughs. Then the sun comes out and they see a rainbow.",
            "Está lloviendo. Ana se pone las botas y salta en los charcos. ¡Chof! Su hermano pequeño se ríe. Luego sale el sol y ven un arcoíris.",
            "What is the weather like at the start? | it is raining | it is snowing | it is very hot | it is windy" to "¿Qué tiempo hace al principio? | llueve | nieva | hace mucho calor | hace viento",
            "What does Ana jump in? | puddles | the sea | the sand | the grass" to "¿Dónde salta Ana? | en los charcos | en el mar | en la arena | en la hierba",
            "What do they see at the end? | a rainbow | a plane | a cat | the moon" to "¿Qué ven al final? | un arcoíris | un avión | un gato | la luna",
        ),
    )

    private fun parse(grade: Int, difficulty: Int, text: String, line: String): BankQuestion {
        val parts = line.split("|").map { it.trim() }
        require(parts.size == 5) { "Expected question, correct and three wrong answers: $line" }
        return BankQuestion(
            Skill.READING, grade, difficulty, "$text\n\n${parts[0]}", parts[1], parts.drop(2),
            hint = null,
        )
    }

    private fun build(english: Boolean): List<BankQuestion> = stories.flatMap { story ->
        story.grades.flatMap { grade ->
            story.questions.mapIndexed { i, (en, es) ->
                // The last question of a text is usually the one that needs thinking.
                val difficulty = (story.difficulty + if (i == story.questions.lastIndex) 1 else 0).coerceAtMost(5)
                parse(grade, difficulty, if (english) story.en else story.es, if (english) en else es)
            }
        }
    }

    // ------------------------------------------------------------------ texts built from parts
    // Short stories made from a few templates and word lists, so every year has plenty of texts.

    private class Kid(val name: String, val girl: Boolean)
    private class Bi(val en: String, val es: String)

    private val kids = listOf(Kid("Lola", true), Kid("Hugo", false), Kid("Mia", true), Kid("Dani", false), Kid("Vera", true), Kid("Iker", false), Kid("Alba", true), Kid("Leo", false))
    private val places = listOf(
        Bi("the park", "al parque"), Bi("the beach", "a la playa"), Bi("the library", "a la biblioteca"),
        Bi("the zoo", "al zoo"), Bi("the market", "al mercado"), Bi("the mountains", "a la montaña"),
    )
    private val companions = listOf(
        Bi("their dog", "su perro"), Bi("their grandpa", "su abuelo"), Bi("their aunt", "su tía"),
        Bi("their best friend", "su mejor amigo"), Bi("their cousin", "su prima"), Bi("their dad", "su padre"),
    )
    private val things = listOf(
        Bi("a kite", "una cometa"), Bi("a ball", "una pelota"), Bi("a backpack", "una mochila"),
        Bi("an umbrella", "un paraguas"), Bi("a camera", "una cámara"), Bi("a hat", "un sombrero"),
    )
    private val colours = listOf(Bi("red", "rojo"), Bi("blue", "azul"), Bi("green", "verde"), Bi("yellow", "amarillo"), Bi("orange", "naranja"), Bi("purple", "morado"))
    private val feelings = listOf(Triple("happy", "contento", "contenta"), Triple("tired", "cansado", "cansada"), Triple("proud", "orgulloso", "orgullosa"), Triple("calm", "tranquilo", "tranquila"))
    private val days = listOf(Bi("Monday", "el lunes"), Bi("Tuesday", "el martes"), Bi("Wednesday", "el miércoles"), Bi("Thursday", "el jueves"), Bi("Friday", "el viernes"), Bi("Sunday", "el domingo"))

    /** An activity in three steps, in order. */
    private class Plan(val goal: Bi, val steps: List<Bi>)
    private val plans = listOf(
        Plan(Bi("plant a sunflower", "plantar un girasol"), listOf(Bi("filled a pot with soil", "llenó una maceta de tierra"), Bi("put the seed in", "metió la semilla"), Bi("watered it", "la regó"))),
        Plan(Bi("make a sandwich", "hacer un bocadillo"), listOf(Bi("cut the bread", "cortó el pan"), Bi("added cheese", "puso queso"), Bi("wrapped it up", "lo envolvió"))),
        Plan(Bi("build a sandcastle", "hacer un castillo de arena"), listOf(Bi("filled a bucket with wet sand", "llenó un cubo de arena mojada"), Bi("made four towers", "hizo cuatro torres"), Bi("dug a moat", "cavó un foso"))),
        Plan(Bi("write a letter", "escribir una carta"), listOf(Bi("took a pencil", "cogió un lápiz"), Bi("wrote the words", "escribió las palabras"), Bi("put it in an envelope", "la metió en un sobre"))),
        Plan(Bi("paint a picture", "pintar un cuadro"), listOf(Bi("drew the outline", "dibujó el contorno"), Bi("mixed the colours", "mezcló los colores"), Bi("painted the sky", "pintó el cielo"))),
        Plan(Bi("wash the bike", "lavar la bici"), listOf(Bi("filled a bucket with water", "llenó un cubo de agua"), Bi("scrubbed the wheels", "frotó las ruedas"), Bi("dried it with a cloth", "la secó con un trapo"))),
    )

    /** Clues in a text and what can be worked out from them. */
    private class Clue(val clue: Bi, val answer: Bi, val wrong: List<Bi>)
    private val clues = listOf(
        Clue(Bi("dark clouds in the sky and people opening their umbrellas", "nubes oscuras en el cielo y gente abriendo el paraguas"), Bi("it was raining", "estaba lloviendo"), listOf(Bi("it was very hot", "hacía mucho calor"), Bi("it was snowing", "estaba nevando"), Bi("it was night", "era de noche"))),
        Clue(Bi("white roofs and children throwing snowballs", "tejados blancos y niños tirándose bolas de nieve"), Bi("it had snowed", "había nevado"), listOf(Bi("it was summer", "era verano"), Bi("it was raining", "estaba lloviendo"), Bi("there was a party", "había una fiesta"))),
        Clue(Bi("people in shorts eating ice cream in the shade", "gente en pantalón corto comiendo helados a la sombra"), Bi("it was hot", "hacía calor"), listOf(Bi("it was cold", "hacía frío"), Bi("it was raining", "estaba lloviendo"), Bi("it was night", "era de noche"))),
        Clue(Bi("the street lamps on and the stars shining", "las farolas encendidas y las estrellas brillando"), Bi("it was night", "era de noche"), listOf(Bi("it was midday", "era mediodía"), Bi("it was snowing", "estaba nevando"), Bi("it was very windy", "hacía mucho viento"))),
        Clue(Bi("leaves flying everywhere and a hat rolling down the street", "hojas volando por todas partes y un sombrero rodando por la calle"), Bi("it was very windy", "hacía mucho viento"), listOf(Bi("it was snowing", "estaba nevando"), Bi("it was night", "era de noche"), Bi("it was very hot", "hacía mucho calor"))),
        Clue(Bi("a cake with candles and balloons on the door", "una tarta con velas y globos en la puerta"), Bi("there was a birthday party", "había un cumpleaños"), listOf(Bi("someone was ill", "alguien estaba enfermo"), Bi("it was a school day", "era día de colegio"), Bi("the shop was closed", "la tienda estaba cerrada"))),
    )

    private fun others(list: List<Bi>, right: Bi, i: Int): List<Bi> = (list - right).let { rest -> List(3) { rest[(i + it * 2) % rest.size] }.distinct() }
        .let { if (it.size == 3) it else (list - right).take(3) }

    private fun built(english: Boolean): List<BankQuestion> {
        val out = mutableListOf<BankQuestion>()
        fun add(grades: IntRange, difficulty: Int, text: String, question: String, right: String, wrong: List<String>) {
            grades.forEach { out += BankQuestion(Skill.READING, it, difficulty, "$text\n\n$question", right, wrong) }
        }
        fun t(b: Bi) = if (english) b.en else b.es

        // 1. Who, where and what (years 1 to 3).
        repeat(12) { i ->
            val kid = kids[i % kids.size]
            val place = places[i % places.size]
            val with = companions[(i * 5 + 1) % companions.size]
            val thing = things[(i * 7 + 2) % things.size]
            val colour = colours[(i * 5 + 3) % colours.size]
            val feeling = feelings[i % feelings.size]
            val feel = if (english) feeling.first else if (kid.girl) feeling.third else feeling.second
            val text = if (english) {
                "${kid.name} goes to ${place.en} with ${with.en.replace("their", if (kid.girl) "her" else "his")}. They take ${thing.en}. It is ${colour.en}. At the end of the day, ${kid.name} feels very $feel."
            } else {
                "${kid.name} va ${place.es} con ${with.es}. Se llevan ${thing.es} de color ${colour.es}. Al final del día, ${kid.name} está muy $feel."
            }
            val grades = if (i < 6) 1..2 else 2..3
            add(grades, 1, text, if (english) "Where does ${kid.name} go?" else "¿Adónde va ${kid.name}?", t(place),
                others(places, place, i).map(::t))
            add(grades, 2, text, if (english) "What colour is the thing they take?" else "¿De qué color es lo que se llevan?", t(colour), others(colours, colour, i).map(::t))
            add(grades, 2, text, if (english) "How does ${kid.name} feel at the end?" else "¿Cómo está ${kid.name} al final?", feel,
                feelings.filter { it != feeling }.take(3).map { if (english) it.first else if (kid.girl) it.third else it.second })
        }

        // 2. Order of events (years 2 to 5).
        plans.forEachIndexed { i, plan ->
            val kid = kids[(i + 3) % kids.size]
            val day = days[i % days.size]
            val (a, b, c) = plan.steps.map(::t)
            val text = if (english) {
                "On ${day.en}, ${kid.name} wanted to ${plan.goal.en}. First, ${if (kid.girl) "she" else "he"} $a. Then ${if (kid.girl) "she" else "he"} $b. Finally, ${if (kid.girl) "she" else "he"} $c."
            } else {
                "${t(day).replaceFirstChar { it.uppercase() }}, ${kid.name} quería ${plan.goal.es}. Primero, $a. Después, $b. Por último, $c."
            }
            val grades = if (i < 3) 2..4 else 3..5
            add(grades, 2, text, if (english) "What did ${kid.name} want to do?" else "¿Qué quería hacer ${kid.name}?", t(plan.goal), others(plans.map { it.goal }, plan.goal, i).map(::t))
            add(grades, 3, text, if (english) "What did ${kid.name} do first?" else "¿Qué hizo primero ${kid.name}?", a, listOf(b, c, t(plans[(i + 1) % plans.size].steps[0])))
            add(grades, 3, text, if (english) "What did ${kid.name} do last?" else "¿Qué hizo al final ${kid.name}?", c, listOf(a, b, t(plans[(i + 2) % plans.size].steps[2])))
            add(grades, 2, text, if (english) "Which day was it?" else "¿Qué día era?", t(day), others(days, day, i).map(::t))
        }

        // 3. Working things out from clues (years 4 to 6).
        clues.forEachIndexed { i, clue ->
            val kid = kids[(i + 5) % kids.size]
            val text = if (english) {
                "${kid.name} looked out of the window and saw ${clue.clue.en}. \"I knew it!\" ${if (kid.girl) "she" else "he"} said, and went to tell the family."
            } else {
                "${kid.name} se asomó a la ventana y vio ${clue.clue.es}. «¡Lo sabía!», dijo, y fue a contárselo a su familia."
            }
            add(4..6, 4, text, if (english) "What can you work out from the text?" else "¿Qué se puede deducir del texto?", t(clue.answer), clue.wrong.map(::t))
            add(4..6, 3, text, if (english) "Where was ${kid.name} looking from?" else "¿Desde dónde miraba ${kid.name}?",
                if (english) "the window" else "la ventana",
                if (english) listOf("the roof", "the car", "the garden") else listOf("el tejado", "el coche", "el jardín"))
            add(5..6, 4, text, if (english) "Which clue did the text give?" else "¿Qué pista daba el texto?", t(clue.clue).substringBefore(" and ").substringBefore(" y "),
                clues.filter { it != clue }.take(3).map { t(it.clue).substringBefore(" and ").substringBefore(" y ") })
        }
        return out
    }

    val english: List<BankQuestion> by lazy { build(english = true) + built(english = true) }
    val spanish: List<BankQuestion> by lazy { build(english = false) + built(english = false) }
}
