package dev.playkey.content

import dev.playkey.model.Skill.GEOMETRY
import dev.playkey.model.Skill.SOCIETY

/** Society (jobs, transport, Spain, Europe, history) and geometry questions built from tables and rules. */
internal object SocietyAndShapes {

    // ------------------------------------------------------------------ society

    private fun GeneratedBuilder.society() {
        val jobs = listOf(
            Bi("a doctor", "el médico") to Bi("looks after sick people", "cuida a las personas enfermas"),
            Bi("a firefighter", "el bombero") to Bi("puts out fires", "apaga los incendios"),
            Bi("a teacher", "la maestra") to Bi("teaches children at school", "enseña a los niños en el colegio"),
            Bi("a baker", "el panadero") to Bi("makes bread", "hace el pan"),
            Bi("a postman", "el cartero") to Bi("delivers letters", "reparte las cartas"),
            Bi("a farmer", "la agricultora") to Bi("grows fruit and vegetables", "cultiva frutas y verduras"),
            Bi("a vet", "la veterinaria") to Bi("looks after sick animals", "cura a los animales enfermos"),
            Bi("a police officer", "la policía") to Bi("keeps people safe and enforces the law", "protege a las personas y hace cumplir la ley"),
            Bi("a cook", "el cocinero") to Bi("prepares meals in a kitchen", "prepara comidas en una cocina"),
            Bi("a pilot", "la piloto") to Bi("flies planes", "conduce aviones"),
            Bi("a dentist", "el dentista") to Bi("looks after our teeth", "cuida nuestros dientes"),
            Bi("a carpenter", "el carpintero") to Bi("makes things out of wood", "hace cosas de madera"),
            Bi("a fisherman", "el pescador") to Bi("catches fish", "pesca peces"),
            Bi("a hairdresser", "la peluquera") to Bi("cuts and styles hair", "corta y peina el pelo"),
            Bi("a builder", "el albañil") to Bi("builds houses", "construye casas"),
            Bi("a librarian", "la bibliotecaria") to Bi("looks after the books in a library", "cuida los libros de la biblioteca"),
            Bi("a lifeguard", "el socorrista") to Bi("watches swimmers at the pool or beach", "vigila a los bañistas en la piscina o la playa"),
        )
        for ((job, task) in jobs) {
            bi(SOCIETY, 1..2, 1, Bi("Who ${task.en}?", "¿Quién ${task.es}?"), job, jobs.map { it.first })
            bi(SOCIETY, 1..2, 2, Bi("What does ${job.en} do?", "¿Qué hace ${job.es}?"), task, jobs.map { it.second })
        }
        val family = listOf(
            Bi("your father's mother", "la madre de tu padre") to Bi("your grandmother", "tu abuela"),
            Bi("your mother's father", "el padre de tu madre") to Bi("your grandfather", "tu abuelo"),
            Bi("your mother's sister", "la hermana de tu madre") to Bi("your aunt", "tu tía"),
            Bi("your father's brother", "el hermano de tu padre") to Bi("your uncle", "tu tío"),
            Bi("your aunt's son", "el hijo de tu tía") to Bi("your cousin", "tu primo"),
            Bi("your brother's daughter", "la hija de tu hermano") to Bi("your niece", "tu sobrina"),
            Bi("your grandmother's mother", "la madre de tu abuela") to Bi("your great-grandmother", "tu bisabuela"),
        )
        for ((who, name) in family) {
            bi(SOCIETY, 1..2, 3, Bi("Who is ${who.en}?", "¿Quién es ${who.es}?"), name, family.map { it.second })
        }
        val ways = listOf(Bi("by land", "por tierra"), Bi("by water", "por agua"), Bi("by air", "por aire"))
        val transport = listOf(
            Bi("the car", "el coche") to 0, Bi("the bus", "el autobús") to 0, Bi("the train", "el tren") to 0, Bi("the bike", "la bicicleta") to 0, Bi("the lorry", "el camión") to 0, Bi("the underground", "el metro") to 0,
            Bi("the ship", "el barco") to 1, Bi("the sailing boat", "el velero") to 1, Bi("the submarine", "el submarino") to 1, Bi("the canoe", "la canoa") to 1,
            Bi("the plane", "el avión") to 2, Bi("the helicopter", "el helicóptero") to 2, Bi("the hot-air balloon", "el globo aerostático") to 2,
        )
        for ((vehicle, way) in transport) {
            bi(SOCIETY, 1..2, 1, Bi("How does ${vehicle.en} travel?", "¿Por dónde viaja ${vehicle.es}?"), ways[way], ways)
        }
        val places = listOf(
            Bi("borrow books", "coger libros prestados") to Bi("the library", "la biblioteca"),
            Bi("buy medicine", "comprar medicinas") to Bi("the chemist's", "la farmacia"),
            Bi("post a letter", "enviar una carta") to Bi("the post office", "la oficina de correos"),
            Bi("see a doctor", "ver al médico") to Bi("the health centre", "el centro de salud"),
            Bi("buy bread", "comprar pan") to Bi("the bakery", "la panadería"),
            Bi("see a play", "ver una obra de teatro") to Bi("the theatre", "el teatro"),
            Bi("look at old objects and paintings", "ver objetos antiguos y cuadros") to Bi("the museum", "el museo"),
            Bi("talk to the mayor", "hablar con el alcalde") to Bi("the town hall", "el ayuntamiento"),
        )
        for ((action, place) in places) {
            bi(SOCIETY, 2..3, 2, Bi("Where do you go to ${action.en}?", "¿Adónde vas para ${action.es}?"), place, places.map { it.second })
        }
        val signs = listOf(
            Bi("red", "rojo") to Bi("stop and wait", "pararse y esperar"),
            Bi("green", "verde") to Bi("you may cross carefully", "se puede cruzar con cuidado"),
            Bi("amber", "ámbar") to Bi("get ready to stop", "prepararse para parar"),
        )
        for ((colour, meaning) in signs) {
            bi(SOCIETY, 1..2, 2, Bi("What does a ${colour.en} traffic light mean?", "¿Qué significa el semáforo en ${colour.es}?"), meaning, signs.map { it.second })
        }

        val regions = listOf(
            Bi("Andalusia", "Andalucía"), Bi("Aragon", "Aragón"), Bi("the Canary Islands", "Canarias"), Bi("Castile-La Mancha", "Castilla-La Mancha"),
            Bi("Castile and León", "Castilla y León"), Bi("Catalonia", "Cataluña"), Bi("the Valencian Community", "la Comunidad Valenciana"),
            Bi("Extremadura", "Extremadura"), Bi("Galicia", "Galicia"), Bi("the Basque Country", "el País Vasco"),
        )
        val provinces = listOf(
            "Almería" to 0, "Cádiz" to 0, "Córdoba" to 0, "Granada" to 0, "Huelva" to 0, "Jaén" to 0, "Málaga" to 0, "Sevilla" to 0,
            "Huesca" to 1, "Teruel" to 1, "Zaragoza" to 1,
            "Las Palmas" to 2, "Santa Cruz de Tenerife" to 2,
            "Albacete" to 3, "Ciudad Real" to 3, "Cuenca" to 3, "Guadalajara" to 3, "Toledo" to 3,
            "Ávila" to 4, "Burgos" to 4, "León" to 4, "Palencia" to 4, "Salamanca" to 4, "Segovia" to 4, "Soria" to 4, "Valladolid" to 4, "Zamora" to 4,
            "Barcelona" to 5, "Girona" to 5, "Lleida" to 5, "Tarragona" to 5,
            "Alicante" to 6, "Castellón" to 6, "Valencia" to 6,
            "Badajoz" to 7, "Cáceres" to 7,
            "A Coruña" to 8, "Lugo" to 8, "Ourense" to 8, "Pontevedra" to 8,
            "Álava" to 9, "Gipuzkoa" to 9, "Bizkaia" to 9,
        )
        for ((province, region) in provinces) {
            bi(
                SOCIETY, 3..4, if (region in listOf(0, 5, 8)) 2 else 3,
                Bi("Which autonomous community is the province of $province in?", "¿En qué comunidad autónoma está la provincia de $province?"),
                regions[region], regions,
            )
        }
        val capitals = listOf(
            Bi("Andalusia", "Andalucía") to "Sevilla", Bi("Aragon", "Aragón") to "Zaragoza", Bi("Asturias", "Asturias") to "Oviedo",
            Bi("the Balearic Islands", "las Islas Baleares") to "Palma", Bi("Cantabria", "Cantabria") to "Santander",
            Bi("Castile-La Mancha", "Castilla-La Mancha") to "Toledo", Bi("Castile and León", "Castilla y León") to "Valladolid",
            Bi("Catalonia", "Cataluña") to "Barcelona", Bi("the Valencian Community", "la Comunidad Valenciana") to "Valencia",
            Bi("Extremadura", "Extremadura") to "Mérida", Bi("Galicia", "Galicia") to "Santiago de Compostela", Bi("La Rioja", "La Rioja") to "Logroño",
            Bi("Navarre", "Navarra") to "Pamplona", Bi("the Basque Country", "el País Vasco") to "Vitoria-Gasteiz",
        )
        val cities = capitals.map { Bi(it.second, it.second) } + listOf(Bi("Bilbao", "Bilbao"), Bi("Málaga", "Málaga"), Bi("Gijón", "Gijón"), Bi("Vigo", "Vigo"), Bi("Albacete", "Albacete"))
        for ((region, capital) in capitals) {
            bi(SOCIETY, 4..5, 3, Bi("What is the capital of ${region.en}?", "¿Cuál es la capital de ${region.es}?"), Bi(capital, capital), cities)
        }
        val europe = listOf(
            Bi("France", "Francia") to Bi("Paris", "París"), Bi("Italy", "Italia") to Bi("Rome", "Roma"), Bi("Germany", "Alemania") to Bi("Berlin", "Berlín"),
            Bi("Portugal", "Portugal") to Bi("Lisbon", "Lisboa"), Bi("the United Kingdom", "el Reino Unido") to Bi("London", "Londres"), Bi("Ireland", "Irlanda") to Bi("Dublin", "Dublín"),
            Bi("the Netherlands", "los Países Bajos") to Bi("Amsterdam", "Ámsterdam"), Bi("Belgium", "Bélgica") to Bi("Brussels", "Bruselas"), Bi("Greece", "Grecia") to Bi("Athens", "Atenas"),
            Bi("Austria", "Austria") to Bi("Vienna", "Viena"), Bi("Switzerland", "Suiza") to Bi("Bern", "Berna"), Bi("Poland", "Polonia") to Bi("Warsaw", "Varsovia"),
            Bi("Sweden", "Suecia") to Bi("Stockholm", "Estocolmo"), Bi("Norway", "Noruega") to Bi("Oslo", "Oslo"), Bi("Denmark", "Dinamarca") to Bi("Copenhagen", "Copenhague"),
            Bi("Finland", "Finlandia") to Bi("Helsinki", "Helsinki"), Bi("Hungary", "Hungría") to Bi("Budapest", "Budapest"), Bi("the Czech Republic", "la República Checa") to Bi("Prague", "Praga"),
            Bi("Spain", "España") to Bi("Madrid", "Madrid"),
        )
        for ((country, capital) in europe) {
            bi(SOCIETY, 5..6, 3, Bi("What is the capital of ${country.en}?", "¿Cuál es la capital de ${country.es}?"), capital, europe.map { it.second })
            bi(SOCIETY, 5..6, 4, Bi("${capital.en} is the capital of...", "${capital.es} es la capital de..."), country, europe.map { it.first })
        }
        val rivers = listOf(
            Bi("the Ebro", "el Ebro") to Bi("the Mediterranean Sea", "el mar Mediterráneo"),
            Bi("the Guadalquivir", "el Guadalquivir") to Bi("the Atlantic Ocean", "el océano Atlántico"),
            Bi("the Tagus", "el Tajo") to Bi("the Atlantic Ocean", "el océano Atlántico"),
            Bi("the Júcar", "el Júcar") to Bi("the Mediterranean Sea", "el mar Mediterráneo"),
            Bi("the Nalón", "el Nalón") to Bi("the Cantabrian Sea", "el mar Cantábrico"),
            Bi("the Douro", "el Duero") to Bi("the Atlantic Ocean", "el océano Atlántico"),
        )
        val seas = listOf(Bi("the Mediterranean Sea", "el mar Mediterráneo"), Bi("the Atlantic Ocean", "el océano Atlántico"), Bi("the Cantabrian Sea", "el mar Cantábrico"))
        for ((river, sea) in rivers) {
            bi(SOCIETY, 4..5, 4, Bi("Where does ${river.en} flow into?", "¿Dónde desemboca ${river.es}?"), sea, seas)
        }

        val ages = listOf(Bi("Prehistory", "la Prehistoria"), Bi("the Ancient Age", "la Edad Antigua"), Bi("the Middle Ages", "la Edad Media"), Bi("the Modern Age", "la Edad Moderna"), Bi("the Contemporary Age", "la Edad Contemporánea"))
        ages.forEachIndexed { i, age ->
            if (i < ages.lastIndex) bi(SOCIETY, 3..6, 2, Bi("Which period of history comes after ${age.en}?", "¿Qué etapa de la historia va después de ${age.es}?"), ages[i + 1], ages)
            if (i > 0) bi(SOCIETY, 3..6, 3, Bi("Which period of history comes before ${age.en}?", "¿Qué etapa de la historia va antes de ${age.es}?"), ages[i - 1], ages)
        }
        val events = listOf(
            Bi("the cave paintings of Altamira", "las pinturas de la cueva de Altamira") to 0,
            Bi("the first farmers and shepherds", "los primeros agricultores y ganaderos") to 0,
            Bi("the dolmens built with huge stones", "los dólmenes construidos con piedras enormes") to 0,
            Bi("the pyramids of Egypt", "las pirámides de Egipto") to 1,
            Bi("the aqueduct of Segovia", "el acueducto de Segovia") to 1,
            Bi("the Roman theatre of Mérida", "el teatro romano de Mérida") to 1,
            Bi("castles and knights", "los castillos y los caballeros") to 2,
            Bi("the Alhambra of Granada", "la Alhambra de Granada") to 2,
            Bi("the Camino de Santiago becoming popular", "el auge del Camino de Santiago") to 2,
            Bi("Columbus reaching America in 1492", "la llegada de Colón a América en 1492") to 3,
            Bi("Don Quixote being written", "la escritura del Quijote") to 3,
            Bi("Velázquez painting Las Meninas", "Velázquez pintando Las Meninas") to 3,
            Bi("the French Revolution in 1789", "la Revolución francesa de 1789") to 4,
            Bi("the first person on the Moon", "la llegada del ser humano a la Luna") to 4,
            Bi("the invention of the internet", "la invención de internet") to 4,
            Bi("the Spanish Constitution of 1978", "la Constitución española de 1978") to 4,
        )
        for ((event, age) in events) {
            bi(SOCIETY, 3..6, if (age == 0 || age == 4) 2 else 4, Bi("Which period of history does ${event.en} belong to?", "¿A qué etapa de la historia pertenece ${event.es}?"), ages[age], ages)
        }
        val starts = listOf(
            Bi("the invention of writing", "la invención de la escritura") to 1,
            Bi("the fall of the Western Roman Empire in 476", "la caída del Imperio romano de Occidente en el año 476") to 2,
            Bi("the arrival of Columbus in America in 1492", "la llegada de Colón a América en 1492") to 3,
            Bi("the French Revolution in 1789", "la Revolución francesa en 1789") to 4,
        )
        for ((event, age) in starts) {
            bi(SOCIETY, 4..6, 4, Bi("Which period begins with ${event.en}?", "¿Qué etapa empieza con ${event.es}?"), ages[age], ages)
        }
        val prehistory = listOf(Bi("the Palaeolithic", "el Paleolítico"), Bi("the Neolithic", "el Neolítico"), Bi("the Metal Ages", "la Edad de los Metales"))
        val prehistoryFacts = listOf(
            Bi("people were nomads who hunted and gathered fruit", "las personas eran nómadas que cazaban y recolectaban") to 0,
            Bi("people discovered fire and painted caves", "se descubrió el fuego y se pintaron las cuevas") to 0,
            Bi("people began farming and lived in villages", "se empezó a cultivar y a vivir en poblados") to 1,
            Bi("people learned to make pottery and weave cloth", "se aprendió a hacer cerámica y a tejer") to 1,
            Bi("people made tools of copper, bronze and iron", "se fabricaron herramientas de cobre, bronce y hierro") to 2,
        )
        for ((fact, stage) in prehistoryFacts) {
            bi(SOCIETY, 3..4, 3, Bi("In which stage of Prehistory ${fact.en}?", "¿En qué etapa de la Prehistoria ${fact.es}?"), prehistory[stage], prehistory)
        }
        val institutions = listOf(
            Bi("makes the laws", "hace las leyes") to Bi("the Cortes Generales (Parliament)", "las Cortes Generales"),
            Bi("governs the country", "gobierna el país") to Bi("the Government", "el Gobierno"),
            Bi("judges whether laws are broken", "juzga si se cumplen las leyes") to Bi("the judges and courts", "los jueces y tribunales"),
            Bi("governs a town or city", "gobierna un pueblo o ciudad") to Bi("the town council", "el ayuntamiento"),
        )
        for ((task, who) in institutions) {
            bi(SOCIETY, 5..6, 3, Bi("Who ${task.en} in Spain?", "¿Quién ${task.es} en España?"), who, institutions.map { it.second } + Bi("the King", "el rey"))
        }
    }

    // ------------------------------------------------------------------ geometry

    private fun GeneratedBuilder.geometry() {
        val shapes = listOf(Bi("a circle", "un círculo"), Bi("a square", "un cuadrado"), Bi("a triangle", "un triángulo"), Bi("a rectangle", "un rectángulo"))
        val objects = listOf(
            Bi("a pizza", "una pizza") to 0, Bi("a coin", "una moneda") to 0, Bi("a wall clock", "un reloj de pared") to 0, Bi("a wheel", "una rueda") to 0,
            Bi("a chessboard", "un tablero de ajedrez") to 1, Bi("a paper napkin unfolded", "una servilleta de papel abierta") to 1, Bi("a sticky note", "un pósit") to 1,
            Bi("a give-way road sign", "una señal de ceda el paso") to 2, Bi("a slice of pizza", "una porción de pizza") to 2, Bi("a sandwich cut corner to corner", "un sándwich cortado en diagonal") to 2,
            Bi("a door", "una puerta") to 3, Bi("a book", "un libro") to 3, Bi("an envelope", "un sobre") to 3, Bi("a mobile phone", "un móvil") to 3,
        )
        for ((thing, shape) in objects) {
            bi(GEOMETRY, 0..1, 1 + shape / 2, Bi("What shape is ${thing.en}?", "¿Qué forma tiene ${thing.es}?"), shapes[shape], shapes)
        }
        val bySize = listOf(
            Bi("an ant", "una hormiga"), Bi("a mouse", "un ratón"), Bi("a cat", "un gato"), Bi("a dog", "un perro"),
            Bi("a horse", "un caballo"), Bi("an elephant", "un elefante"), Bi("a whale", "una ballena"),
        )
        for (i in bySize.indices) for (j in i + 1 until bySize.size) {
            val small = bySize[i]
            val big = bySize[j]
            val difficulty = if (j - i >= 3) 1 else 2
            bi(GEOMETRY, 0..0, difficulty, Bi("Which is bigger: ${small.en} or ${big.en}?", "¿Qué es más grande: ${small.es} o ${big.es}?"), big, listOf(small))
            bi(GEOMETRY, 0..0, difficulty + 1, Bi("Which is smaller: ${big.en} or ${small.en}?", "¿Qué es más pequeño: ${big.es} o ${small.es}?"), small, listOf(big))
        }
        val corners = listOf(Bi("a triangle", "un triángulo") to 3, Bi("a square", "un cuadrado") to 4, Bi("a rectangle", "un rectángulo") to 4, Bi("a circle", "un círculo") to 0)
        for ((shape, count) in corners) {
            val numbers = listOf("0", "2", "3", "4", "5").map { Bi(it, it) }
            bi(GEOMETRY, 0..1, 2, Bi("How many corners does ${shape.en} have?", "¿Cuántas esquinas tiene ${shape.es}?"), Bi("$count", "$count"), numbers)
        }
        val solids = listOf(Bi("a sphere", "una esfera"), Bi("a cube", "un cubo"), Bi("a cylinder", "un cilindro"), Bi("a cone", "un cono"), Bi("a prism", "un prisma"), Bi("a pyramid", "una pirámide"))
        val solidThings = listOf(
            Bi("a football", "un balón") to 0, Bi("a marble", "una canica") to 0, Bi("an orange", "una naranja") to 0,
            Bi("a dice", "un dado") to 1, Bi("a sugar cube", "un terrón de azúcar") to 1,
            Bi("a tin of tomatoes", "una lata de tomate") to 2, Bi("a candle", "una vela") to 2, Bi("a glass", "un vaso") to 2,
            Bi("an ice-cream cone", "un cucurucho de helado") to 3, Bi("a party hat", "un gorro de cumpleaños") to 3, Bi("a traffic cone", "un cono de tráfico") to 3,
            Bi("a shoebox", "una caja de zapatos") to 4, Bi("a brick", "un ladrillo") to 4,
            Bi("the Great Pyramid of Giza", "la Gran Pirámide de Guiza") to 5,
        )
        for ((thing, solid) in solidThings) {
            bi(GEOMETRY, 1..2, 2, Bi("What solid shape is ${thing.en}?", "¿Qué cuerpo geométrico parece ${thing.es}?"), solids[solid], solids)
        }

        val polygons = listOf(
            3 to Bi("a triangle", "un triángulo"), 4 to Bi("a quadrilateral", "un cuadrilátero"), 5 to Bi("a pentagon", "un pentágono"),
            6 to Bi("a hexagon", "un hexágono"), 7 to Bi("a heptagon", "un heptágono"), 8 to Bi("an octagon", "un octógono"),
            9 to Bi("a nonagon", "un eneágono"), 10 to Bi("a decagon", "un decágono"), 12 to Bi("a dodecagon", "un dodecágono"),
        )
        val sideCounts = polygons.map { Bi("${it.first}", "${it.first}") }
        for ((sides, name) in polygons) {
            val difficulty = when { sides <= 4 -> 1; sides <= 6 -> 2; sides <= 8 -> 3; else -> 4 }
            bi(GEOMETRY, 2..4, difficulty, Bi("How many sides does ${name.en} have?", "¿Cuántos lados tiene ${name.es}?"), Bi("$sides", "$sides"), sideCounts)
            bi(GEOMETRY, 2..4, difficulty + 1, Bi("What is a polygon with $sides sides called?", "¿Cómo se llama un polígono de $sides lados?"), name, polygons.map { it.second })
        }

        val angleKinds = listOf(Bi("acute", "agudo"), Bi("right", "recto"), Bi("obtuse", "obtuso"), Bi("straight", "llano"))
        for (degrees in (10..170 step 10) + listOf(15, 45, 75, 105, 135, 165, 180)) {
            val kind = when { degrees < 90 -> 0; degrees == 90 -> 1; degrees < 180 -> 2; else -> 3 }
            bi(
                GEOMETRY, 3..4, if (degrees in 80..100) 3 else 2,
                Bi("An angle of $degrees° is...", "Un ángulo de $degrees° es..."), angleKinds[kind], angleKinds,
                Bi("Acute is less than 90°, right is exactly 90°, obtuse is between 90° and 180°.", "Agudo: menos de 90°. Recto: 90°. Obtuso: entre 90° y 180°. Llano: 180°."),
            )
        }
        val triangles = listOf(Bi("equilateral", "equilátero"), Bi("isosceles", "isósceles"), Bi("scalene", "escaleno"))
        val sideSets = buildList {
            for (n in 2..9) add(Triple(n, n, n))
            for (n in 3..9) for (m in listOf(n - 2, n + 2, n + 3)) if (m in 2 until 2 * n) add(Triple(n, n, m))
            for ((a, b, c) in listOf(Triple(4, 6, 7), Triple(5, 7, 9), Triple(6, 8, 11), Triple(3, 5, 6), Triple(7, 9, 12), Triple(4, 7, 9), Triple(5, 8, 10), Triple(6, 7, 10))) add(Triple(a, b, c))
        }
        for ((a, b, c) in sideSets) {
            val kind = when { a == b && b == c -> 0; a == b || b == c || a == c -> 1; else -> 2 }
            bi(
                GEOMETRY, 4..5, 3,
                Bi("A triangle has sides of $a cm, $b cm and $c cm. What kind of triangle is it?", "Un triángulo tiene lados de $a cm, $b cm y $c cm. ¿Qué tipo de triángulo es?"),
                triangles[kind], triangles,
                Bi("Equilateral: 3 equal sides. Isosceles: 2 equal sides. Scalene: all different.", "Equilátero: 3 lados iguales. Isósceles: 2 iguales. Escaleno: todos distintos."),
            )
        }
        for (first in 30..100 step 10) for (second in 20..80 step 15) {
            val third = 180 - first - second
            if (third < 10) continue
            val wrong = listOf(third + 10, third - 10, 360 - first - second, first + second).filter { it > 0 && it != third }
            val options = wrong.map { Bi("$it°", "$it°") }
            bi(
                GEOMETRY, 5..6, 4,
                Bi("Two angles of a triangle measure $first° and $second°. How much does the third one measure?", "Dos ángulos de un triángulo miden $first° y $second°. ¿Cuánto mide el tercero?"),
                Bi("$third°", "$third°"), options,
                Bi("The three angles of a triangle add up to 180°.", "Los tres ángulos de un triángulo suman 180°."),
            )
        }
        for (radius in 1..20) {
            val wrong = listOf(radius, radius + 2, radius * 3, radius * 4).filter { it != radius * 2 }.map { Bi("$it cm", "$it cm") }
            bi(
                GEOMETRY, 4..5, 2,
                Bi("The radius of a circle is $radius cm. How long is the diameter?", "El radio de una circunferencia mide $radius cm. ¿Cuánto mide el diámetro?"),
                Bi("${radius * 2} cm", "${radius * 2} cm"), wrong,
                Bi("The diameter is twice the radius.", "El diámetro es el doble del radio."),
            )
            val diameter = radius * 2
            val wrongRadius = listOf(diameter, diameter * 2, radius + 1, radius + 3).filter { it != radius }.map { Bi("$it cm", "$it cm") }
            bi(
                GEOMETRY, 4..5, 3,
                Bi("The diameter of a circle is $diameter cm. How long is the radius?", "El diámetro de una circunferencia mide $diameter cm. ¿Cuánto mide el radio?"),
                Bi("$radius cm", "$radius cm"), wrongRadius,
                Bi("The radius is half the diameter.", "El radio es la mitad del diámetro."),
            )
        }
        val bodies = listOf(
            Bi("a cube", "un cubo") to Triple(6, 12, 8),
            Bi("a triangular prism", "un prisma triangular") to Triple(5, 9, 6),
            Bi("a square-based pyramid", "una pirámide de base cuadrada") to Triple(5, 8, 5),
            Bi("a triangular pyramid", "una pirámide triangular") to Triple(4, 6, 4),
            Bi("a pentagonal prism", "un prisma pentagonal") to Triple(7, 15, 10),
            Bi("a hexagonal prism", "un prisma hexagonal") to Triple(8, 18, 12),
        )
        for ((body, counts) in bodies) {
            val (faces, edges, vertices) = counts
            val numbers = listOf(faces, edges, vertices, faces + 2, edges - 2, vertices + 2).distinct()
            fun options(correct: Int) = numbers.filter { it != correct }.map { Bi("$it", "$it") }
            bi(GEOMETRY, 5..6, 3, Bi("How many faces does ${body.en} have?", "¿Cuántas caras tiene ${body.es}?"), Bi("$faces", "$faces"), options(faces))
            bi(GEOMETRY, 5..6, 4, Bi("How many edges does ${body.en} have?", "¿Cuántas aristas tiene ${body.es}?"), Bi("$edges", "$edges"), options(edges))
            bi(GEOMETRY, 5..6, 4, Bi("How many vertices does ${body.en} have?", "¿Cuántos vértices tiene ${body.es}?"), Bi("$vertices", "$vertices"), options(vertices))
        }
        val quadrilaterals = listOf(
            Bi("a square", "un cuadrado") to Bi("4 equal sides and 4 right angles", "4 lados iguales y 4 ángulos rectos"),
            Bi("a rectangle", "un rectángulo") to Bi("4 right angles and opposite sides equal", "4 ángulos rectos y los lados opuestos iguales"),
            Bi("a rhombus", "un rombo") to Bi("4 equal sides but no right angles", "4 lados iguales pero ningún ángulo recto"),
            Bi("a trapezium", "un trapecio") to Bi("only one pair of parallel sides", "solo dos lados paralelos"),
        )
        for ((name, description) in quadrilaterals) {
            bi(GEOMETRY, 4..6, 3, Bi("Which quadrilateral has ${description.en}?", "¿Qué cuadrilátero tiene ${description.es}?"), name, quadrilaterals.map { it.first })
        }
        val lines = listOf(
            Bi("parallel", "paralelas") to Bi("never meet, however long they are", "nunca se cortan aunque se alarguen"),
            Bi("perpendicular", "perpendiculares") to Bi("cross making four right angles", "se cortan formando cuatro ángulos rectos"),
            Bi("intersecting", "secantes") to Bi("cross at one point without right angles", "se cortan en un punto sin formar ángulos rectos"),
        )
        for ((name, description) in lines) {
            bi(GEOMETRY, 3..4, 2, Bi("What do we call two lines that ${description.en}?", "¿Cómo se llaman dos rectas que ${description.es}?"), name, lines.map { it.first })
        }
    }

    val built: GeneratedBuilder = generated {
        society()
        geometry()
    }
}
