package dev.playkey.content

import dev.playkey.model.Skill.EARTH_AND_SPACE
import dev.playkey.model.Skill.HUMAN_BODY
import dev.playkey.model.Skill.NATURE

/**
 * Nature, human body and Earth and space questions built from fact tables,
 * following the topics of each school year in [Curriculum].
 */
internal object ScienceFacts {

    /** "de" + a Spanish noun with its article, joining "de el" into "del". */
    private fun de(noun: String) = "de $noun".replace("de el ", "del ")

    // ------------------------------------------------------------------ animals

    private enum class Kind(val label: Bi, val vertebrate: Boolean) {
        MAMMAL(Bi("a mammal", "un mamífero"), true),
        BIRD(Bi("a bird", "un ave"), true),
        FISH(Bi("a fish", "un pez"), true),
        REPTILE(Bi("a reptile", "un reptil"), true),
        AMPHIBIAN(Bi("an amphibian", "un anfibio"), true),
        INSECT(Bi("an insect", "un insecto"), false),
        ARACHNID(Bi("an arachnid", "un arácnido"), false),
        MOLLUSC(Bi("a mollusc", "un molusco"), false),
        CRUSTACEAN(Bi("a crustacean", "un crustáceo"), false),
        WORM(Bi("an annelid (a worm)", "un anélido (un gusano)"), false),
    }

    private enum class Diet(val label: Bi, val short: Bi) {
        HERBIVORE(Bi("a herbivore: it eats plants", "un animal herbívoro: come plantas"), Bi("a herbivore", "herbívoro")),
        CARNIVORE(Bi("a carnivore: it eats other animals", "un animal carnívoro: come otros animales"), Bi("a carnivore", "carnívoro")),
        OMNIVORE(Bi("an omnivore: it eats plants and animals", "un animal omnívoro: come plantas y animales"), Bi("an omnivore", "omnívoro")),
    }

    private enum class Home(val label: Bi) {
        FARM(Bi("on a farm", "en la granja")),
        HOUSE(Bi("at home with a family", "en casa con una familia")),
        SEA(Bi("in the sea", "en el mar")),
        POND(Bi("in rivers and ponds", "en ríos y charcas")),
        JUNGLE(Bi("in the jungle", "en la selva")),
        FOREST(Bi("in the forest", "en el bosque")),
        SAVANNA(Bi("in the savanna", "en la sabana")),
        POLAR(Bi("in the polar ice", "en el hielo de los polos")),
        DESERT(Bi("in the desert", "en el desierto")),
    }

    private class Animal(val name: Bi, val kind: Kind, val diet: Diet?, val egg: Boolean?, val home: Home?)

    private val M = Kind.MAMMAL
    private val B = Kind.BIRD
    private val F = Kind.FISH
    private val R = Kind.REPTILE
    private val A = Kind.AMPHIBIAN
    private val H = Diet.HERBIVORE
    private val C = Diet.CARNIVORE
    private val O = Diet.OMNIVORE

    private fun a(en: String, es: String, kind: Kind, diet: Diet?, egg: Boolean?, home: Home?) = Animal(Bi(en, es), kind, diet, egg, home)

    private val animals = listOf(
        a("cow", "la vaca", M, H, false, Home.FARM),
        a("horse", "el caballo", M, H, false, Home.FARM),
        a("sheep", "la oveja", M, H, false, Home.FARM),
        a("goat", "la cabra", M, H, false, Home.FARM),
        a("pig", "el cerdo", M, O, false, Home.FARM),
        a("hen", "la gallina", B, O, true, Home.FARM),
        a("donkey", "el burro", M, H, false, Home.FARM),
        a("duck", "el pato", B, O, true, Home.POND),
        a("rabbit", "el conejo", M, H, false, null),
        a("cat", "el gato", M, C, false, Home.HOUSE),
        a("hamster", "el hámster", M, O, false, Home.HOUSE),
        a("canary", "el canario", B, H, true, Home.HOUSE),
        a("lion", "el león", M, C, false, Home.SAVANNA),
        a("zebra", "la cebra", M, H, false, Home.SAVANNA),
        a("giraffe", "la jirafa", M, H, false, Home.SAVANNA),
        a("elephant", "el elefante", M, H, false, Home.SAVANNA),
        a("cheetah", "el guepardo", M, C, false, Home.SAVANNA),
        a("ostrich", "el avestruz", B, O, true, Home.SAVANNA),
        a("hippopotamus", "el hipopótamo", M, H, false, null),
        a("monkey", "el mono", M, O, false, Home.JUNGLE),
        a("parrot", "el loro", B, H, true, Home.JUNGLE),
        a("tiger", "el tigre", M, C, false, Home.JUNGLE),
        a("chameleon", "el camaleón", R, C, true, Home.JUNGLE),
        a("crocodile", "el cocodrilo", R, C, true, Home.POND),
        a("snake", "la serpiente", R, C, null, null),
        a("lizard", "el lagarto", R, C, true, null),
        a("tortoise", "la tortuga de tierra", R, H, true, null),
        a("frog", "la rana", A, C, true, Home.POND),
        a("toad", "el sapo", A, C, true, null),
        a("salamander", "la salamandra", A, C, null, Home.FOREST),
        a("trout", "la trucha", F, C, true, Home.POND),
        a("tuna", "el atún", F, C, true, Home.SEA),
        a("sardine", "la sardina", F, null, true, Home.SEA),
        a("shark", "el tiburón", F, C, null, Home.SEA),
        a("dolphin", "el delfín", M, C, false, Home.SEA),
        a("whale", "la ballena", M, C, false, Home.SEA),
        a("seal", "la foca", M, C, false, Home.POLAR),
        a("polar bear", "el oso polar", M, C, false, Home.POLAR),
        a("penguin", "el pingüino", B, C, true, Home.POLAR),
        a("eagle", "el águila", B, C, true, null),
        a("owl", "el búho", B, C, true, Home.FOREST),
        a("pigeon", "la paloma", B, H, true, null),
        a("brown bear", "el oso pardo", M, O, false, Home.FOREST),
        a("wolf", "el lobo", M, C, false, Home.FOREST),
        a("fox", "el zorro", M, O, false, Home.FOREST),
        a("deer", "el ciervo", M, H, false, Home.FOREST),
        a("squirrel", "la ardilla", M, null, false, Home.FOREST),
        a("camel", "el camello", M, H, false, Home.DESERT),
        a("bat", "el murciélago", M, null, false, null),
        a("kangaroo", "el canguro", M, H, false, null),
        a("scorpion", "el escorpión", Kind.ARACHNID, C, null, Home.DESERT),
        a("spider", "la araña", Kind.ARACHNID, C, true, null),
        a("bee", "la abeja", Kind.INSECT, H, true, null),
        a("butterfly", "la mariposa", Kind.INSECT, H, true, null),
        a("ant", "la hormiga", Kind.INSECT, O, true, null),
        a("ladybird", "la mariquita", Kind.INSECT, C, true, null),
        a("grasshopper", "el saltamontes", Kind.INSECT, H, true, null),
        a("fly", "la mosca", Kind.INSECT, null, true, null),
        a("snail", "el caracol", Kind.MOLLUSC, H, true, null),
        a("octopus", "el pulpo", Kind.MOLLUSC, C, true, Home.SEA),
        a("squid", "el calamar", Kind.MOLLUSC, C, true, Home.SEA),
        a("mussel", "el mejillón", Kind.MOLLUSC, null, true, Home.SEA),
        a("crab", "el cangrejo", Kind.CRUSTACEAN, O, true, Home.SEA),
        a("prawn", "la gamba", Kind.CRUSTACEAN, O, true, Home.SEA),
        a("lobster", "la langosta", Kind.CRUSTACEAN, O, true, Home.SEA),
        a("earthworm", "la lombriz de tierra", Kind.WORM, null, true, null),
    )

    private val vertebrate = Bi("yes: it is a vertebrate", "sí: es un animal vertebrado")
    private val invertebrate = Bi("no: it is an invertebrate", "no: es un animal invertebrado")
    private val egg = Bi("from an egg (oviparous)", "de un huevo (animal ovíparo)")
    private val womb = Bi("from inside its mother (viviparous)", "del vientre de su madre (animal vivíparo)")

    private fun GeneratedBuilder.animals() {
        val kinds = Kind.entries.map { it.label }
        val vertebrateKinds = Kind.entries.filter { it.vertebrate }.map { it.label }
        for (animal in animals) {
            val n = animal.name
            // What kind of animal is it (3º-4º).
            bi(
                NATURE, 3..4, if (animal.kind.vertebrate) 2 else 4,
                Bi("What kind of animal is the ${n.en}?", "¿Qué tipo de animal es ${n.es}?"),
                animal.kind.label,
                if (animal.kind.vertebrate) vertebrateKinds + Kind.INSECT.label else kinds,
                Bi("Think: does it have fur, feathers, scales or a shell?", "Piensa: ¿tiene pelo, plumas, escamas o concha?"),
            )
            // Vertebrate or invertebrate (3º).
            bi(
                NATURE, 3..3, 1,
                Bi("Does the ${n.en} have a backbone?", "¿${n.es.replaceFirstChar { it.uppercase() }} tiene columna vertebral?"),
                if (animal.kind.vertebrate) vertebrate else invertebrate,
                listOf(vertebrate, invertebrate),
                Bi("Vertebrates have bones inside and a backbone.", "Los vertebrados tienen huesos y columna vertebral."),
            )
            // Which one is a ... (3º-4º).
            val others = animals.filter { it.kind != animal.kind && !(animal.kind.vertebrate && !it.kind.vertebrate && it.kind == Kind.WORM) }
            bi(
                NATURE, 3..4, 3,
                Bi("Which of these animals is ${animal.kind.label.en}?", "¿Cuál de estos animales es ${animal.kind.label.es}?"),
                n,
                others.map { it.name },
            )
            animal.diet?.let { diet ->
                bi(
                    NATURE, 2..3, 2,
                    Bi("What does the ${n.en} eat? It is...", "¿Qué come ${n.es}? Es..."),
                    diet.label,
                    Diet.entries.map { it.label },
                    Bi("Herbivores eat plants, carnivores eat animals and omnivores eat both.", "Los herbívoros comen plantas, los carnívoros, animales, y los omnívoros, de todo."),
                )
                val notThisDiet = animals.filter { it.diet != null && it.diet != diet }
                bi(
                    NATURE, 2..3, 3,
                    Bi("Which of these animals is ${diet.short.en}?", "¿Cuál de estos animales es ${diet.short.es}?"),
                    n,
                    notThisDiet.map { it.name },
                )
            }
            animal.egg?.let { fromEgg ->
                bi(
                    NATURE, 2..2, 1,
                    Bi("How is the ${n.en} born?", "¿Cómo nace ${n.es}?"),
                    if (fromEgg) egg else womb,
                    listOf(egg, womb),
                )
                val opposite = animals.filter { it.egg != null && it.egg != fromEgg }
                bi(
                    NATURE, 2..2, 3,
                    Bi(
                        if (fromEgg) "Which of these animals hatches from an egg?" else "Which of these animals grows inside its mother?",
                        if (fromEgg) "¿Cuál de estos animales nace de un huevo?" else "¿Cuál de estos animales nace del vientre de su madre?",
                    ),
                    n,
                    opposite.map { it.name },
                )
            }
            animal.home?.let { home ->
                bi(
                    NATURE, 0..1, if (home == Home.FARM || home == Home.HOUSE || home == Home.SEA) 1 else 3,
                    Bi("Where does the ${n.en} live?", "¿Dónde vive ${n.es}?"),
                    home.label,
                    Home.entries.map { it.label },
                )
                bi(
                    NATURE, 0..1, 2,
                    Bi("Which of these animals lives ${home.label.en}?", "¿Cuál de estos animales vive ${home.label.es}?"),
                    n,
                    animals.filter { it.home != null && it.home != home }.map { it.name },
                )
            }
        }

        // Animal sounds and babies (Infantil and 1º).
        val sounds = listOf(
            Bi("cow", "la vaca") to Bi("moo", "muu"),
            Bi("dog", "el perro") to Bi("woof", "guau"),
            Bi("cat", "el gato") to Bi("meow", "miau"),
            Bi("sheep", "la oveja") to Bi("baa", "bee"),
            Bi("duck", "el pato") to Bi("quack", "cuac"),
            Bi("rooster", "el gallo") to Bi("cock-a-doodle-doo", "quiquiriquí"),
            Bi("pig", "el cerdo") to Bi("oink", "oinc"),
            Bi("donkey", "el burro") to Bi("hee-haw", "iii-aaa"),
            Bi("frog", "la rana") to Bi("ribbit", "croac"),
            Bi("owl", "el búho") to Bi("hoot", "uuu-uuu"),
        )
        for ((animal, sound) in sounds) {
            bi(NATURE, 0..0, 1, Bi("Which sound does the ${animal.en} make?", "¿Qué sonido hace ${animal.es}?"), sound, sounds.map { it.second })
            bi(NATURE, 0..0, 2, Bi("Which animal says '${sound.en}'?", "¿Qué animal hace «${sound.es}»?"), animal, sounds.map { it.first })
        }
        val babies = listOf(
            Bi("cow", "la vaca") to Bi("calf", "el ternero"),
            Bi("dog", "el perro") to Bi("puppy", "el cachorro"),
            Bi("cat", "el gato") to Bi("kitten", "el gatito"),
            Bi("sheep", "la oveja") to Bi("lamb", "el cordero"),
            Bi("hen", "la gallina") to Bi("chick", "el pollito"),
            Bi("horse", "el caballo") to Bi("foal", "el potro"),
            Bi("frog", "la rana") to Bi("tadpole", "el renacuajo"),
            Bi("butterfly", "la mariposa") to Bi("caterpillar", "la oruga"),
            Bi("bear", "el oso") to Bi("cub", "el osezno"),
            Bi("duck", "el pato") to Bi("duckling", "el patito"),
            Bi("goat", "la cabra") to Bi("kid", "el cabrito"),
        )
        for ((animal, baby) in babies) {
            bi(NATURE, 0..1, 3, Bi("What is the baby of the ${animal.en} called?", "¿Cómo se llama la cría ${de(animal.es)}?"), baby, babies.map { it.second })
        }
    }

    private fun plural(kind: Kind): Bi = when (kind) {
        Kind.MAMMAL -> Bi("mammals", "los mamíferos")
        Kind.BIRD -> Bi("birds", "las aves")
        Kind.FISH -> Bi("fish", "los peces")
        Kind.REPTILE -> Bi("reptiles", "los reptiles")
        Kind.AMPHIBIAN -> Bi("amphibians", "los anfibios")
        Kind.INSECT -> Bi("insects", "los insectos")
        Kind.ARACHNID -> Bi("arachnids", "los arácnidos")
        Kind.MOLLUSC -> Bi("molluscs", "los moluscos")
        Kind.CRUSTACEAN -> Bi("crustaceans", "los crustáceos")
        Kind.WORM -> Bi("annelids (worms)", "los anélidos (gusanos)")
    }

    // ------------------------------------------------------------------ plants and ecosystems

    private fun GeneratedBuilder.plants() {
        val parts = listOf(
            Bi("the root", "la raíz") to Bi("taking in water and holding the plant in the ground", "absorber el agua y sujetar la planta al suelo"),
            Bi("the stem", "el tallo") to Bi("holding up the plant and carrying water to the leaves", "sostener la planta y llevar el agua a las hojas"),
            Bi("the leaves", "las hojas") to Bi("making the plant's food using sunlight", "fabricar el alimento de la planta con la luz del sol"),
            Bi("the flower", "la flor") to Bi("making the seeds", "producir las semillas"),
            Bi("the fruit", "el fruto") to Bi("protecting the seeds", "proteger las semillas"),
        )
        for ((part, job) in parts) {
            bi(NATURE, 1..2, 2, Bi("Which part of the plant has this job: ${job.en}?", "¿Qué parte de la planta tiene esta función: ${job.es}?"), part, parts.map { it.first })
            bi(NATURE, 1..2, 3, Bi("What is the job of ${part.en} of a plant?", "¿Qué función tiene ${part.es} de una planta?"), job, parts.map { it.second })
        }
        val kinds = listOf(Bi("a tree", "un árbol"), Bi("a bush", "un arbusto"), Bi("a herb (grass-like plant)", "una hierba"))
        val plants = listOf(
            Bi("the oak", "el roble") to 0, Bi("the pine", "el pino") to 0, Bi("the olive tree", "el olivo") to 0,
            Bi("the orange tree", "el naranjo") to 0, Bi("the holm oak", "la encina") to 0,
            Bi("the rosebush", "el rosal") to 1, Bi("rosemary", "el romero") to 1, Bi("lavender", "la lavanda") to 1, Bi("thyme", "el tomillo") to 1,
            Bi("wheat", "el trigo") to 2, Bi("grass", "el césped") to 2, Bi("the daisy", "la margarita") to 2, Bi("parsley", "el perejil") to 2,
        )
        for ((plant, kind) in plants) {
            bi(
                NATURE, 1..2, 3,
                Bi("What kind of plant is ${plant.en}?", "¿Qué tipo de planta es ${plant.es}?"),
                kinds[kind], kinds,
                Bi("Trees have one thick woody trunk; bushes have many woody stems; herbs have soft green stems.", "El árbol tiene un tronco grueso, el arbusto varios tallos leñosos y la hierba tallos blandos y verdes."),
            )
        }
        val fruits = listOf(
            Bi("the olive", "la aceituna") to Bi("the olive tree", "el olivo"),
            Bi("the grape", "la uva") to Bi("the grapevine", "la vid"),
            Bi("the orange", "la naranja") to Bi("the orange tree", "el naranjo"),
            Bi("the apple", "la manzana") to Bi("the apple tree", "el manzano"),
            Bi("the acorn", "la bellota") to Bi("the holm oak", "la encina"),
            Bi("the pear", "la pera") to Bi("the pear tree", "el peral"),
            Bi("the almond", "la almendra") to Bi("the almond tree", "el almendro"),
            Bi("the lemon", "el limón") to Bi("the lemon tree", "el limonero"),
            Bi("the cherry", "la cereza") to Bi("the cherry tree", "el cerezo"),
        )
        for ((fruit, tree) in fruits) {
            bi(NATURE, 1..2, 2, Bi("Which plant does ${fruit.en} come from?", "¿De qué planta sale ${fruit.es}?"), tree, fruits.map { it.second })
        }
        val roles = listOf(Bi("a producer", "un productor"), Bi("a consumer", "un consumidor"), Bi("a decomposer", "un descomponedor"))
        val living = listOf(
            Bi("grass", "la hierba") to 0, Bi("an oak tree", "un roble") to 0, Bi("seaweed", "un alga") to 0, Bi("a sunflower", "un girasol") to 0,
            Bi("a rabbit", "un conejo") to 1, Bi("a fox", "un zorro") to 1, Bi("an eagle", "un águila") to 1, Bi("a grasshopper", "un saltamontes") to 1, Bi("a sheep", "una oveja") to 1,
            Bi("a mushroom", "un champiñón") to 2, Bi("mould", "el moho") to 2, Bi("a soil bacterium", "una bacteria del suelo") to 2,
        )
        for ((thing, role) in living) {
            bi(
                NATURE, 4..5, 3,
                Bi("In a food chain, ${thing.en} is...", "En una cadena alimentaria, ${thing.es} es..."),
                roles[role], roles,
                Bi("Producers make their own food, consumers eat other living things, decomposers break down remains.", "Los productores fabrican su alimento, los consumidores se comen a otros seres y los descomponedores deshacen los restos."),
            )
        }
        val chains = listOf(
            listOf(Bi("grass", "la hierba"), Bi("the rabbit", "el conejo"), Bi("the fox", "el zorro")),
            listOf(Bi("seaweed", "las algas"), Bi("the small fish", "el pez pequeño"), Bi("the shark", "el tiburón")),
            listOf(Bi("the leaves", "las hojas"), Bi("the caterpillar", "la oruga"), Bi("the bird", "el pájaro")),
            listOf(Bi("the wheat", "el trigo"), Bi("the mouse", "el ratón"), Bi("the owl", "el búho")),
            listOf(Bi("the plants", "las plantas"), Bi("the grasshopper", "el saltamontes"), Bi("the frog", "la rana")),
        )
        val chainWords = chains.flatten()
        for (chain in chains) {
            bi(
                NATURE, 4..5, 4,
                Bi("Complete the food chain: ${chain[0].en} → ___ → ${chain[2].en}", "Completa la cadena alimentaria: ${chain[0].es} → ___ → ${chain[2].es}"),
                chain[1], chainWords,
            )
        }
        val kingdoms = listOf(Bi("animals", "animales"), Bi("plants", "plantas"), Bi("fungi", "hongos"), Bi("bacteria (monera)", "bacterias (moneras)"))
        val beings = listOf(
            Bi("a mushroom", "una seta") to 2, Bi("yeast", "la levadura") to 2, Bi("mould on bread", "el moho del pan") to 2,
            Bi("a fern", "un helecho") to 1, Bi("moss", "el musgo") to 1, Bi("a cactus", "un cactus") to 1,
            Bi("a sponge", "una esponja de mar") to 0, Bi("a jellyfish", "una medusa") to 0, Bi("a coral", "un coral") to 0,
            Bi("the bacteria in yoghurt", "las bacterias del yogur") to 3,
        )
        for ((being, kingdom) in beings) {
            bi(NATURE, 5..6, 3, Bi("Which kingdom do we classify ${being.en} in?", "¿En qué reino clasificamos ${being.es}?"), kingdoms[kingdom], kingdoms)
        }
        val traits = listOf(
            Bi("feed their babies with milk", "alimentan a sus crías con leche") to Kind.MAMMAL,
            Bi("have feathers, a beak and two legs", "tienen plumas, pico y dos patas") to Kind.BIRD,
            Bi("breathe through gills and swim with fins", "respiran por branquias y nadan con aletas") to Kind.FISH,
            Bi("have dry scales and their body temperature depends on the sun", "tienen escamas secas y su temperatura depende del sol") to Kind.REPTILE,
            Bi("live in water when young and on land as adults", "viven en el agua de pequeños y en tierra de adultos") to Kind.AMPHIBIAN,
            Bi("have six legs and three body parts", "tienen seis patas y el cuerpo en tres partes") to Kind.INSECT,
            Bi("have eight legs", "tienen ocho patas") to Kind.ARACHNID,
            Bi("have a soft body, often protected by a shell", "tienen el cuerpo blando, a veces protegido por una concha") to Kind.MOLLUSC,
            Bi("have a hard outer shell and two pairs of antennae", "tienen un caparazón duro y dos pares de antenas") to Kind.CRUSTACEAN,
            Bi("have a long soft body divided into rings", "tienen el cuerpo largo y blando dividido en anillos") to Kind.WORM,
        )
        for ((trait, kind) in traits) {
            bi(NATURE, 5..6, 3, Bi("Which animals ${trait.en}?", "¿Qué animales ${trait.es}?"), plural(kind), Kind.entries.map { plural(it) })
        }
        val photosynthesis = listOf(
            Bi("What gas do plants take from the air to make food?", "¿Qué gas toman las plantas del aire para fabricar su alimento?") to Bi("carbon dioxide", "dióxido de carbono"),
            Bi("What gas do plants give off during photosynthesis?", "¿Qué gas desprenden las plantas al hacer la fotosíntesis?") to Bi("oxygen", "oxígeno"),
            Bi("What energy do plants use for photosynthesis?", "¿Qué energía usan las plantas para la fotosíntesis?") to Bi("sunlight", "la luz del sol"),
            Bi("Which green substance in leaves captures light?", "¿Qué sustancia verde de las hojas capta la luz?") to Bi("chlorophyll", "la clorofila"),
            Bi("What do roots take from the soil?", "¿Qué toman las raíces del suelo?") to Bi("water and mineral salts", "agua y sales minerales"),
            Bi("What do we call carrying pollen from one flower to another?", "¿Cómo se llama llevar el polen de una flor a otra?") to Bi("pollination", "la polinización"),
            Bi("What do we call a seed starting to grow into a new plant?", "¿Cómo se llama cuando una semilla empieza a crecer?") to Bi("germination", "la germinación"),
            Bi("Which insects help flowers the most with pollination?", "¿Qué insectos ayudan más a polinizar las flores?") to Bi("bees", "las abejas"),
        )
        val photoAnswers = photosynthesis.map { it.second } + listOf(Bi("nitrogen", "nitrógeno"), Bi("moonlight", "la luz de la luna"), Bi("evaporation", "la evaporación"))
        for ((question, answer) in photosynthesis) {
            bi(NATURE, 5..6, 3, question, answer, photoAnswers)
        }
        val vital = listOf(
            Bi("nutrition", "nutrición") to Bi("taking in food and using it to live and grow", "tomar alimentos y usarlos para vivir y crecer"),
            Bi("interaction", "relación") to Bi("noticing what happens around and reacting to it", "darse cuenta de lo que pasa alrededor y reaccionar"),
            Bi("reproduction", "reproducción") to Bi("having offspring", "tener descendientes"),
        )
        for ((function, meaning) in vital) {
            bi(NATURE, 4..6, 2, Bi("Which life process is ${meaning.en}?", "¿Qué función vital consiste en ${meaning.es}?"), function, vital.map { it.first })
        }
        val cell = listOf(
            Bi("the nucleus", "el núcleo") to Bi("keeping the genetic information and controlling the cell", "guardar la información genética y controlar la célula"),
            Bi("the membrane", "la membrana") to Bi("surrounding the cell and letting substances in and out", "rodear la célula y dejar entrar y salir sustancias"),
            Bi("the cytoplasm", "el citoplasma") to Bi("filling the inside of the cell like a jelly", "llenar el interior de la célula como una gelatina"),
            Bi("the chloroplasts", "los cloroplastos") to Bi("carrying out photosynthesis in plant cells", "hacer la fotosíntesis en las células vegetales"),
            Bi("the cell wall", "la pared celular") to Bi("giving plant cells a hard outer layer", "dar a las células vegetales una capa dura por fuera"),
        )
        for ((part, job) in cell) {
            bi(NATURE, 6..6, 3, Bi("Which part of the cell has this job: ${job.en}?", "¿Qué parte de la célula tiene esta función: ${job.es}?"), part, cell.map { it.first })
        }
    }

    // ------------------------------------------------------------------ human body

    private fun GeneratedBuilder.body() {
        val senses = listOf(Bi("sight", "la vista"), Bi("hearing", "el oído"), Bi("smell", "el olfato"), Bi("taste", "el gusto"), Bi("touch", "el tacto"))
        val organs = listOf(Bi("the eyes", "los ojos"), Bi("the ears", "los oídos"), Bi("the nose", "la nariz"), Bi("the tongue", "la lengua"), Bi("the skin", "la piel"))
        senses.forEachIndexed { i, sense ->
            bi(HUMAN_BODY, 0..1, 2, Bi("Which sense do we use ${organs[i].en} for?", "¿Qué sentido usamos con ${organs[i].es}?"), sense, senses)
            bi(HUMAN_BODY, 0..1, 2, Bi("Which part of the body is used for ${sense.en}?", "¿Qué parte del cuerpo usamos para ${sense.es}?"), organs[i], organs)
        }
        val situations = listOf(
            Bi("see a rainbow", "ver el arcoíris") to 0, Bi("read a story", "leer un cuento") to 0, Bi("see the traffic light change", "ver el semáforo cambiar") to 0,
            Bi("hear music", "oír la música") to 1, Bi("hear a bird singing", "escuchar a un pájaro") to 1, Bi("hear the doorbell", "oír el timbre") to 1,
            Bi("smell bread just out of the oven", "oler el pan recién hecho") to 2, Bi("notice smoke", "notar el olor a humo") to 2, Bi("smell a flower", "oler una flor") to 2,
            Bi("notice that a lemon is sour", "notar que un limón está ácido") to 3, Bi("know the soup is salty", "saber que la sopa está salada") to 3, Bi("taste an ice cream", "saborear un helado") to 3,
            Bi("feel that the water is cold", "notar que el agua está fría") to 4, Bi("stroke a soft cat", "acariciar a un gato suave") to 4, Bi("notice that something is prickly", "notar que algo pincha") to 4,
        )
        for ((situation, sense) in situations) {
            bi(HUMAN_BODY, 0..1, 1, Bi("Which sense do you use to ${situation.en}?", "¿Qué sentido usas para ${situation.es}?"), senses[sense], senses)
        }
        val uses = listOf(
            Bi("chew food", "masticar") to Bi("the teeth", "los dientes"),
            Bi("walk", "caminar") to Bi("the legs and feet", "las piernas y los pies"),
            Bi("pick things up", "coger cosas") to Bi("the hands", "las manos"),
            Bi("think", "pensar") to Bi("the brain", "el cerebro"),
            Bi("bend the arm", "doblar el brazo") to Bi("the elbow", "el codo"),
            Bi("bend the leg", "doblar la pierna") to Bi("the knee", "la rodilla"),
            Bi("turn the head", "girar la cabeza") to Bi("the neck", "el cuello"),
        )
        for ((use, part) in uses) {
            bi(HUMAN_BODY, 0..1, 3, Bi("Which part of the body do we use to ${use.en}?", "¿Qué parte del cuerpo usamos para ${use.es}?"), part, uses.map { it.second } + organs)
        }

        val places = listOf(
            Bi("the head", "la cabeza"), Bi("the chest", "el pecho"), Bi("the back", "la espalda"), Bi("the thigh", "el muslo"),
            Bi("the upper arm", "el brazo"), Bi("the lower leg", "la pierna, debajo de la rodilla"), Bi("the shoulder", "el hombro"),
            Bi("the knee", "la rodilla"), Bi("the face (lower jaw)", "la cara (la barbilla)"), Bi("the hip", "la cadera"),
        )
        val bones = listOf(
            Bi("the skull", "el cráneo") to 0, Bi("the ribs", "las costillas") to 1, Bi("the spine", "la columna vertebral") to 2,
            Bi("the femur", "el fémur") to 3, Bi("the humerus", "el húmero") to 4, Bi("the tibia", "la tibia") to 5,
            Bi("the collarbone", "la clavícula") to 6, Bi("the kneecap", "la rótula") to 7, Bi("the jawbone", "la mandíbula") to 8, Bi("the pelvis", "la pelvis") to 9,
        )
        for ((bone, place) in bones) {
            bi(HUMAN_BODY, 3..4, 3, Bi("Where in the body do we have ${bone.en}?", "¿En qué parte del cuerpo tenemos ${bone.es}?"), places[place], places)
            bi(HUMAN_BODY, 3..4, 4, Bi("Which bone is in ${places[place].en}?", "¿Qué hueso está en ${places[place].es}?"), bone, bones.map { it.first })
        }
        val muscles = listOf(
            Bi("the biceps", "el bíceps") to Bi("the upper arm", "el brazo"),
            Bi("the calf muscles", "los gemelos") to Bi("the back of the lower leg", "la parte de atrás de la pierna"),
            Bi("the abdominals", "los abdominales") to Bi("the tummy", "la tripa"),
            Bi("the pectorals", "los pectorales") to Bi("the chest", "el pecho"),
            Bi("the gluteal muscles", "los glúteos") to Bi("the bottom", "el trasero"),
            Bi("the heart", "el corazón") to Bi("inside the chest: it is a muscle that never rests", "dentro del pecho: es un músculo que nunca descansa"),
        )
        for ((muscle, place) in muscles) {
            bi(HUMAN_BODY, 3..4, 2, Bi("Where in the body do we have ${muscle.en}?", "¿En qué parte del cuerpo tenemos ${muscle.es}?"), place, muscles.map { it.second })
        }

        val systems = listOf(
            Bi("the digestive system", "el aparato digestivo"), Bi("the respiratory system", "el aparato respiratorio"),
            Bi("the circulatory system", "el aparato circulatorio"), Bi("the excretory system", "el aparato excretor"),
            Bi("the nervous system", "el sistema nervioso"), Bi("the locomotor system", "el aparato locomotor"),
        )
        val parts = listOf(
            Bi("the stomach", "el estómago") to 0, Bi("the small intestine", "el intestino delgado") to 0, Bi("the liver", "el hígado") to 0,
            Bi("the oesophagus", "el esófago") to 0, Bi("the large intestine", "el intestino grueso") to 0,
            Bi("the lungs", "los pulmones") to 1, Bi("the trachea", "la tráquea") to 1, Bi("the bronchi", "los bronquios") to 1,
            Bi("the heart", "el corazón") to 2, Bi("the veins", "las venas") to 2, Bi("the arteries", "las arterias") to 2,
            Bi("the kidneys", "los riñones") to 3, Bi("the bladder", "la vejiga") to 3,
            Bi("the brain", "el cerebro") to 4, Bi("the spinal cord", "la médula espinal") to 4, Bi("the nerves", "los nervios") to 4,
            Bi("the bones", "los huesos") to 5, Bi("the muscles", "los músculos") to 5,
        )
        for ((part, system) in parts) {
            bi(HUMAN_BODY, 4..6, 2, Bi("Which body system includes ${part.en}?", "¿Qué aparato o sistema del cuerpo incluye ${part.es}?"), systems[system], systems)
        }
        val jobs = listOf(
            Bi("the heart", "el corazón") to Bi("pumping blood all around the body", "bombear la sangre por todo el cuerpo"),
            Bi("the lungs", "los pulmones") to Bi("passing oxygen from the air into the blood", "pasar el oxígeno del aire a la sangre"),
            Bi("the stomach", "el estómago") to Bi("mixing and breaking down the food we swallow", "mezclar y deshacer la comida que tragamos"),
            Bi("the kidneys", "los riñones") to Bi("filtering the blood and making urine", "filtrar la sangre y fabricar la orina"),
            Bi("the brain", "el cerebro") to Bi("controlling the whole body and letting us think", "controlar todo el cuerpo y dejarnos pensar"),
            Bi("the small intestine", "el intestino delgado") to Bi("passing the nutrients from food into the blood", "pasar los nutrientes de la comida a la sangre"),
            Bi("the trachea", "la tráquea") to Bi("carrying air to the lungs", "llevar el aire hacia los pulmones"),
            Bi("the oesophagus", "el esófago") to Bi("carrying food from the mouth to the stomach", "llevar la comida de la boca al estómago"),
            Bi("the arteries", "las arterias") to Bi("carrying blood from the heart to the body", "llevar la sangre del corazón al resto del cuerpo"),
            Bi("the veins", "las venas") to Bi("carrying blood back to the heart", "devolver la sangre al corazón"),
            Bi("the nerves", "los nervios") to Bi("carrying messages between the brain and the body", "llevar mensajes entre el cerebro y el cuerpo"),
        )
        for ((organ, job) in jobs) {
            bi(HUMAN_BODY, 4..6, 3, Bi("Which part of the body has this job: ${job.en}?", "¿Qué parte del cuerpo tiene esta función: ${job.es}?"), organ, jobs.map { it.first })
            bi(HUMAN_BODY, 5..6, 4, Bi("What is the job of ${organ.en}?", "¿Qué función tiene ${organ.es}?"), job, jobs.map { it.second })
        }

        val groups = listOf(
            Bi("fruit", "frutas"), Bi("vegetables", "verduras y hortalizas"), Bi("dairy", "lácteos"), Bi("cereals", "cereales"),
            Bi("meat, fish and eggs", "carne, pescado y huevos"), Bi("pulses", "legumbres"), Bi("fats and oils", "grasas y aceites"), Bi("sweets", "dulces"),
        )
        val foods = listOf(
            Bi("an apple", "la manzana") to 0, Bi("a banana", "el plátano") to 0, Bi("strawberries", "las fresas") to 0, Bi("an orange", "la naranja") to 0,
            Bi("a carrot", "la zanahoria") to 1, Bi("lettuce", "la lechuga") to 1, Bi("broccoli", "el brócoli") to 1, Bi("spinach", "las espinacas") to 1,
            Bi("milk", "la leche") to 2, Bi("yoghurt", "el yogur") to 2, Bi("cheese", "el queso") to 2,
            Bi("bread", "el pan") to 3, Bi("rice", "el arroz") to 3, Bi("pasta", "la pasta") to 3,
            Bi("chicken", "el pollo") to 4, Bi("hake", "la merluza") to 4, Bi("an egg", "el huevo") to 4,
            Bi("lentils", "las lentejas") to 5, Bi("chickpeas", "los garbanzos") to 5, Bi("beans", "las alubias") to 5,
            Bi("olive oil", "el aceite de oliva") to 6, Bi("butter", "la mantequilla") to 6,
            Bi("sweets", "las chucherías") to 7, Bi("cake", "los pasteles") to 7,
        )
        for ((food, group) in foods) {
            bi(HUMAN_BODY, 2..3, 2, Bi("Which food group do we put ${food.en} in?", "¿En qué grupo de alimentos colocamos ${food.es}?"), groups[group], groups)
        }
        val treats = foods.filter { it.second == 7 }.map { it.first } + listOf(Bi("crisps", "las patatas fritas de bolsa"), Bi("fizzy drinks", "los refrescos"))
        val everyday = foods.filter { it.second in 0..5 }.map { it.first }
        for (food in everyday) {
            bi(HUMAN_BODY, 1..2, 1, Bi("Which of these should we eat more often?", "¿Cuál de estos debemos comer más a menudo?"), food, treats)
        }
        val habits = listOf(
            Bi("brush your teeth", "lavarte los dientes") to Bi("after every meal", "después de cada comida"),
            Bi("wash your hands", "lavarte las manos") to Bi("before eating", "antes de comer"),
            Bi("sleep about ten hours", "dormir unas diez horas") to Bi("every night", "cada noche"),
            Bi("drink water", "beber agua") to Bi("when you are thirsty and after exercise", "cuando tienes sed y después de hacer deporte"),
            Bi("wear a helmet", "ponerte el casco") to Bi("when you ride a bike", "cuando montas en bici"),
            Bi("put on sun cream", "ponerte crema solar") to Bi("when you go to the beach", "cuando vas a la playa"),
        )
        for ((habit, moment) in habits) {
            bi(HUMAN_BODY, 1..2, 2, Bi("When should you ${habit.en}?", "¿Cuándo debes ${habit.es}?"), moment, habits.map { it.second })
        }
    }

    // ------------------------------------------------------------------ Earth and space

    private val daysEn = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    private val daysEs = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")
    private val monthsEn = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    private val monthsEs = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")

    private fun GeneratedBuilder.earth() {
        val days = daysEn.indices.map { Bi(daysEn[it], daysEs[it]) }
        for (i in days.indices) {
            val next = days[(i + 1) % 7]
            val previous = days[(i + 6) % 7]
            bi(EARTH_AND_SPACE, 0..1, 1, Bi("Which day comes after ${days[i].en}?", "¿Qué día va después del ${days[i].es}?"), next, days)
            bi(EARTH_AND_SPACE, 0..1, 2, Bi("Which day comes before ${days[i].en}?", "¿Qué día va antes del ${days[i].es}?"), previous, days)
        }
        val dayOrNight = listOf(Bi("during the day", "de día"), Bi("at night", "de noche"))
        val moments = listOf(
            Bi("the Sun shines in the sky", "brilla el Sol en el cielo") to 0, Bi("we go to school", "vamos al colegio") to 0, Bi("we have breakfast", "desayunamos") to 0,
            Bi("we play in the park", "jugamos en el parque") to 0, Bi("the sky is light blue", "el cielo es azul claro") to 0,
            Bi("we can see the stars", "vemos las estrellas") to 1, Bi("we sleep in bed", "dormimos en la cama") to 1, Bi("owls hunt", "cazan los búhos") to 1,
            Bi("we put on pyjamas", "nos ponemos el pijama") to 1, Bi("it gets dark", "se hace oscuro") to 1,
        )
        for ((moment, time) in moments) {
            bi(EARTH_AND_SPACE, 0..0, 1, Bi("When ${moment.en}?", "¿Cuándo ${moment.es}?"), dayOrNight[time], dayOrNight)
        }
        val weatherThings = listOf(
            Bi("it rains", "llueve") to Bi("an umbrella and wellies", "un paraguas y unas botas de agua"),
            Bi("it is very sunny", "hace mucho sol") to Bi("a cap and sun cream", "una gorra y crema solar"),
            Bi("it snows", "nieva") to Bi("a warm coat, a scarf and gloves", "un abrigo, una bufanda y guantes"),
            Bi("it is windy", "hace viento") to Bi("a kite to fly", "una cometa para volar"),
            Bi("it is hot at the beach", "hace calor en la playa") to Bi("a swimsuit", "un bañador"),
        )
        for ((weather, thing) in weatherThings) {
            bi(EARTH_AND_SPACE, 0..1, 2, Bi("What do we use when ${weather.en}?", "¿Qué usamos cuando ${weather.es}?"), thing, weatherThings.map { it.second })
        }
        val skyThings = listOf(
            Bi("is hot, bright and gives us light in the day", "es caliente, brilla y nos da luz de día") to Bi("the Sun", "el Sol"),
            Bi("shines at night and changes shape", "brilla de noche y cambia de forma") to Bi("the Moon", "la Luna"),
            Bi("are white or grey and bring rain", "son blancas o grises y traen la lluvia") to Bi("the clouds", "las nubes"),
            Bi("has seven colours and appears after rain with sun", "tiene siete colores y sale tras la lluvia con sol") to Bi("the rainbow", "el arcoíris"),
            Bi("twinkle at night in the dark sky", "titilan de noche en el cielo oscuro") to Bi("the stars", "las estrellas"),
        )
        for ((clue, thing) in skyThings) {
            bi(EARTH_AND_SPACE, 0..1, 3, Bi("What in the sky ${clue.en}?", "¿Qué cosa del cielo ${clue.es}?"), thing, skyThings.map { it.second })
        }
        val months = monthsEn.indices.map { Bi(monthsEn[it], monthsEs[it]) }
        for (i in months.indices) {
            bi(EARTH_AND_SPACE, 1..2, 2, Bi("Which month comes after ${months[i].en}?", "¿Qué mes va después de ${months[i].es}?"), months[(i + 1) % 12], months)
            bi(EARTH_AND_SPACE, 1..2, 3, Bi("Which month comes before ${months[i].en}?", "¿Qué mes va antes de ${months[i].es}?"), months[(i + 11) % 12], months)
        }
        val seasons = listOf(Bi("winter", "el invierno"), Bi("spring", "la primavera"), Bi("summer", "el verano"), Bi("autumn", "el otoño"))
        val seasonOfMonth = mapOf(0 to 0, 1 to 0, 3 to 1, 4 to 1, 6 to 2, 7 to 2, 9 to 3, 10 to 3)
        for ((month, season) in seasonOfMonth) {
            bi(EARTH_AND_SPACE, 1..2, 3, Bi("In Spain, which season is ${months[month].en} in?", "En España, ¿en qué estación está ${months[month].es}?"), seasons[season], seasons)
        }
        val seasonSigns = listOf(
            Bi("many trees lose their leaves", "muchos árboles pierden las hojas") to 3,
            Bi("it is hottest and days are longest", "hace más calor y los días son más largos") to 2,
            Bi("it is coldest and it may snow", "hace más frío y puede nevar") to 0,
            Bi("most plants flower", "florecen la mayoría de las plantas") to 1,
            Bi("we pick grapes for wine", "se recogen las uvas de la vendimia") to 3,
            Bi("we celebrate Christmas", "celebramos la Navidad") to 0,
        )
        for ((sign, season) in seasonSigns) {
            bi(EARTH_AND_SPACE, 1..2, 2, Bi("In which season ${sign.en}?", "¿En qué estación ${sign.es}?"), seasons[season], seasons)
        }

        val states = listOf(Bi("solid", "sólido"), Bi("liquid", "líquido"), Bi("gas", "gaseoso"))
        val water = listOf(
            Bi("ice", "el hielo") to 0, Bi("snow", "la nieve") to 0, Bi("hail", "el granizo") to 0,
            Bi("rain", "la lluvia") to 1, Bi("the water in a river", "el agua de un río") to 1, Bi("sea water", "el agua del mar") to 1,
            Bi("steam from a hot pan", "el vapor de una olla") to 2, Bi("the water vapour in the air", "el vapor de agua del aire") to 2,
        )
        for ((thing, state) in water) {
            bi(EARTH_AND_SPACE, 2..3, 2, Bi("What state of water is ${thing.en}?", "¿En qué estado está ${thing.es}?"), states[state], states)
        }
        val changes = listOf(
            Bi("melting", "fusión") to Bi("ice turns into liquid water", "el hielo se convierte en agua líquida"),
            Bi("freezing", "solidificación") to Bi("liquid water turns into ice", "el agua líquida se convierte en hielo"),
            Bi("evaporation", "evaporación") to Bi("liquid water turns into vapour", "el agua líquida se convierte en vapor"),
            Bi("condensation", "condensación") to Bi("water vapour turns into tiny drops", "el vapor de agua se convierte en gotitas"),
        )
        for ((change, meaning) in changes) {
            bi(EARTH_AND_SPACE, 3..5, 3, Bi("What do we call it when ${meaning.en}?", "¿Cómo se llama el cambio cuando ${meaning.es}?"), change, changes.map { it.first })
        }

        val planets = listOf(
            Bi("Mercury", "Mercurio"), Bi("Venus", "Venus"), Bi("Earth", "la Tierra"), Bi("Mars", "Marte"),
            Bi("Jupiter", "Júpiter"), Bi("Saturn", "Saturno"), Bi("Uranus", "Urano"), Bi("Neptune", "Neptuno"),
        )
        val ordinal = listOf(
            Bi("first", "primer"), Bi("second", "segundo"), Bi("third", "tercer"), Bi("fourth", "cuarto"),
            Bi("fifth", "quinto"), Bi("sixth", "sexto"), Bi("seventh", "séptimo"), Bi("eighth", "octavo"),
        )
        planets.forEachIndexed { i, planet ->
            bi(EARTH_AND_SPACE, 3..5, 3, Bi("Which planet is ${ordinal[i].en} from the Sun?", "¿Qué planeta ocupa el ${ordinal[i].es} lugar desde el Sol?"), planet, planets)
            if (i in 1..6) {
                bi(
                    EARTH_AND_SPACE, 4..6, 4,
                    Bi("Which planet is between ${planets[i - 1].en} and ${planets[i + 1].en}?", "¿Qué planeta está entre ${planets[i - 1].es} y ${planets[i + 1].es}?"),
                    planet, planets,
                )
            }
        }
        val planetFacts = listOf(
            Bi("is the biggest", "es el más grande") to 4,
            Bi("has the most famous rings", "tiene los anillos más famosos") to 5,
            Bi("is called the red planet", "se llama el planeta rojo") to 3,
            Bi("is the only one known to have life", "es el único donde sabemos que hay vida") to 2,
            Bi("is the closest to the Sun", "está más cerca del Sol") to 0,
            Bi("is the farthest from the Sun", "está más lejos del Sol") to 7,
            Bi("is the hottest, because of its thick clouds", "es el más caliente por sus nubes espesas") to 1,
            Bi("spins lying on its side", "gira tumbado de lado") to 6,
        )
        for ((fact, planet) in planetFacts) {
            bi(EARTH_AND_SPACE, 3..6, 2, Bi("Which planet ${fact.en}?", "¿Qué planeta ${fact.es}?"), planets[planet], planets)
        }
        val sky = listOf(
            Bi("the Sun", "el Sol") to Bi("a star", "una estrella"),
            Bi("the Moon", "la Luna") to Bi("a satellite", "un satélite"),
            Bi("Mars", "Marte") to Bi("a planet", "un planeta"),
            Bi("the Milky Way", "la Vía Láctea") to Bi("a galaxy", "una galaxia"),
            Bi("Halley's Comet", "el cometa Halley") to Bi("a comet", "un cometa"),
        )
        for ((body, kind) in sky) {
            bi(EARTH_AND_SPACE, 3..5, 2, Bi("What is ${body.en}?", "¿Qué es ${body.es}?"), kind, sky.map { it.second })
        }
        val movements = listOf(
            Bi("rotation", "rotación") to Bi("Earth spinning on itself, which gives day and night", "la Tierra gira sobre sí misma y da lugar al día y la noche"),
            Bi("revolution (orbit)", "traslación") to Bi("Earth going around the Sun, which takes a year", "la Tierra da la vuelta al Sol y tarda un año"),
        )
        for ((movement, meaning) in movements) {
            bi(EARTH_AND_SPACE, 3..4, 2, Bi("Which movement is this: ${meaning.en}?", "¿Qué movimiento es este: ${meaning.es}?"), movement, movements.map { it.first } + Bi("tides", "las mareas"))
        }
        val phases = listOf(Bi("new moon", "luna nueva"), Bi("first quarter", "cuarto creciente"), Bi("full moon", "luna llena"), Bi("last quarter", "cuarto menguante"))
        phases.forEachIndexed { i, phase ->
            bi(EARTH_AND_SPACE, 3..4, 4, Bi("Which phase of the Moon comes after the ${phase.en}?", "¿Qué fase de la Luna va después de la ${phase.es}?"), phases[(i + 1) % 4], phases)
        }

        val continents = listOf(Bi("Europe", "Europa"), Bi("Africa", "África"), Bi("Asia", "Asia"), Bi("America", "América"), Bi("Oceania", "Oceanía"), Bi("Antarctica", "la Antártida"))
        val countries = listOf(
            Bi("Spain", "España") to 0, Bi("France", "Francia") to 0, Bi("Italy", "Italia") to 0, Bi("Germany", "Alemania") to 0, Bi("Portugal", "Portugal") to 0,
            Bi("Egypt", "Egipto") to 1, Bi("Morocco", "Marruecos") to 1, Bi("Kenya", "Kenia") to 1, Bi("Nigeria", "Nigeria") to 1, Bi("South Africa", "Sudáfrica") to 1,
            Bi("China", "China") to 2, Bi("Japan", "Japón") to 2, Bi("India", "la India") to 2, Bi("Thailand", "Tailandia") to 2,
            Bi("Brazil", "Brasil") to 3, Bi("Mexico", "México") to 3, Bi("Argentina", "Argentina") to 3, Bi("Canada", "Canadá") to 3, Bi("Peru", "Perú") to 3,
            Bi("Australia", "Australia") to 4, Bi("New Zealand", "Nueva Zelanda") to 4,
        )
        for ((country, continent) in countries) {
            bi(EARTH_AND_SPACE, 4..6, 2, Bi("Which continent is ${country.en} in?", "¿En qué continente está ${country.es}?"), continents[continent], continents)
        }
        val oceans = listOf(Bi("the Pacific", "el Pacífico"), Bi("the Atlantic", "el Atlántico"), Bi("the Indian Ocean", "el Índico"), Bi("the Arctic Ocean", "el Glacial Ártico"), Bi("the Southern Ocean", "el Glacial Antártico"))
        val oceanFacts = listOf(
            Bi("is the biggest ocean", "es el océano más grande") to 0,
            Bi("lies between America and Europe", "está entre América y Europa") to 1,
            Bi("lies between Africa, Asia and Australia", "está entre África, Asia y Australia") to 2,
            Bi("is around the North Pole", "rodea el Polo Norte") to 3,
            Bi("surrounds Antarctica", "rodea la Antártida") to 4,
        )
        for ((fact, ocean) in oceanFacts) {
            bi(EARTH_AND_SPACE, 4..6, 3, Bi("Which ocean ${fact.en}?", "¿Qué océano ${fact.es}?"), oceans[ocean], oceans)
        }
        val landforms = listOf(
            Bi("an island", "una isla") to Bi("land surrounded by water on all sides", "una porción de tierra rodeada de agua por todas partes"),
            Bi("a peninsula", "una península") to Bi("land surrounded by water on all sides but one", "una tierra rodeada de agua por todas partes menos por una"),
            Bi("a cape", "un cabo") to Bi("a point of land that sticks out into the sea", "una punta de tierra que entra en el mar"),
            Bi("a gulf", "un golfo") to Bi("a large part of the sea that goes into the land", "una gran entrada del mar en la tierra"),
            Bi("a valley", "un valle") to Bi("low land between mountains", "una zona baja entre montañas"),
            Bi("a plain", "una llanura") to Bi("a large flat area at low height", "una gran extensión llana y baja"),
            Bi("a plateau", "una meseta") to Bi("a large flat area high above the sea", "una gran llanura elevada sobre el nivel del mar"),
            Bi("a mountain range", "una cordillera") to Bi("a long line of mountains", "una fila larga de montañas"),
            Bi("a beach", "una playa") to Bi("a strip of sand or pebbles by the sea", "una franja de arena o piedras junto al mar"),
            Bi("a cliff", "un acantilado") to Bi("a very steep rock wall by the sea", "una pared de roca muy empinada junto al mar"),
        )
        for ((form, meaning) in landforms) {
            bi(EARTH_AND_SPACE, 3..5, 3, Bi("What is ${meaning.en} called?", "¿Cómo se llama ${meaning.es}?"), form, landforms.map { it.first })
        }
        val rockOrMineral = listOf(Bi("a rock", "una roca"), Bi("a mineral", "un mineral"))
        val stones = listOf(
            Bi("granite", "el granito") to 0, Bi("marble", "el mármol") to 0, Bi("limestone", "la caliza") to 0, Bi("slate", "la pizarra") to 0, Bi("sandstone", "la arenisca") to 0,
            Bi("quartz", "el cuarzo") to 1, Bi("salt (halite)", "la sal (halita)") to 1, Bi("gold", "el oro") to 1, Bi("diamond", "el diamante") to 1, Bi("talc", "el talco") to 1,
        )
        for ((stone, kind) in stones) {
            bi(
                EARTH_AND_SPACE, 4..5, 3, Bi("Is ${stone.en} a rock or a mineral?", "¿${stone.es.replaceFirstChar { it.uppercase() }} es una roca o un mineral?"), rockOrMineral[kind], rockOrMineral,
                Bi("Rocks are made of several minerals mixed together.", "Las rocas están formadas por varios minerales mezclados."),
            )
        }
        val energy = listOf(Bi("renewable", "renovable"), Bi("non-renewable", "no renovable"))
        val sources = listOf(
            Bi("wind", "el viento") to 0, Bi("sunlight", "la luz del sol") to 0, Bi("the water of a dam", "el agua de un embalse") to 0, Bi("the waves", "las olas") to 0,
            Bi("coal", "el carbón") to 1, Bi("oil", "el petróleo") to 1, Bi("natural gas", "el gas natural") to 1, Bi("uranium", "el uranio") to 1,
        )
        for ((source, kind) in sources) {
            bi(EARTH_AND_SPACE, 5..6, 2, Bi("What kind of energy do we get from ${source.en}?", "¿Qué tipo de energía obtenemos ${de(source.es)}?"), energy[kind], energy)
        }
        val materials = listOf(Bi("it conducts electricity", "conduce la electricidad"), Bi("it does not conduct electricity (insulator)", "no conduce la electricidad (es aislante)"))
        val stuff = listOf(
            Bi("copper", "el cobre") to 0, Bi("iron", "el hierro") to 0, Bi("aluminium", "el aluminio") to 0, Bi("silver", "la plata") to 0,
            Bi("plastic", "el plástico") to 1, Bi("wood", "la madera") to 1, Bi("rubber", "la goma") to 1, Bi("glass", "el vidrio") to 1,
        )
        for ((material, kind) in stuff) {
            bi(EARTH_AND_SPACE, 5..6, 3, Bi("How does ${material.en} behave with electricity?", "¿Cómo se comporta ${material.es} con la electricidad?"), materials[kind], materials)
        }
        val forces = listOf(
            Bi("gravity", "la gravedad") to Bi("makes an apple fall from the tree", "hace que una manzana caiga del árbol"),
            Bi("friction", "el rozamiento") to Bi("slows down a ball rolling on the grass", "frena una pelota que rueda por el césped"),
            Bi("magnetism", "el magnetismo") to Bi("makes a fridge magnet stick", "hace que un imán se pegue a la nevera"),
            Bi("buoyancy", "el empuje del agua") to Bi("keeps a boat floating", "mantiene un barco a flote"),
        )
        for ((force, example) in forces) {
            bi(EARTH_AND_SPACE, 5..6, 3, Bi("Which force ${example.en}?", "¿Qué fuerza ${example.es}?"), force, forces.map { it.first })
        }
    }

    val built: GeneratedBuilder = generated {
        animals()
        plants()
        body()
        earth()
    }
}
