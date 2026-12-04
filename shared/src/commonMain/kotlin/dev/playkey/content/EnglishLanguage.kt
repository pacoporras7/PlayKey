package dev.playkey.content

import dev.playkey.model.Skill.GRAMMAR
import dev.playkey.model.Skill.LETTERS_AND_SOUNDS
import dev.playkey.model.Skill.SPELLING
import dev.playkey.model.Skill.VOCABULARY

/**
 * English language questions built from word lists and rules: letters, syllables, rhymes,
 * spelling with realistic misspellings, homophones, vocabulary and verb tenses.
 */
internal object EnglishLanguage {

    // ------------------------------------------------------------------ letters and sounds

    private val syllables = listOf(
        "cat", "dog", "sun", "fish", "frog", "tree", "ap-ple", "ba-na-na", "but-ter-fly", "el-e-phant", "pen-cil", "ta-ble", "ro-bot",
        "to-ma-to", "drag-on", "rab-bit", "ham-bur-ger", "um-brel-la", "com-pu-ter", "mon-key", "pi-a-no", "kan-ga-roo", "di-no-saur",
        "ted-dy", "win-dow", "gar-den", "hel-i-cop-ter", "croc-o-dile", "straw-ber-ry", "bal-loon", "ba-by", "pump-kin", "ze-bra",
        "lem-on", "can-dle", "pic-nic", "pa-per", "rain-bow", "car-rot", "o-cean", "lad-der", "chick-en", "pen-guin", "ti-ger",
    )

    private val rhymes = listOf(
        listOf("cat", "hat", "bat", "mat", "rat"), listOf("dog", "frog", "log", "fog"), listOf("cake", "lake", "snake", "rake"),
        listOf("bee", "tree", "sea", "key"), listOf("moon", "spoon", "balloon", "June"), listOf("star", "car", "jar", "far"),
        listOf("ring", "king", "sing", "swing"), listOf("bed", "red", "bread", "head"), listOf("boat", "coat", "goat", "float"),
        listOf("night", "kite", "light", "white"),
    )

    private fun GeneratedBuilder.lettersAndSounds() {
        val letters = "ABCDEFGHIJKLMNOPRSTUWZ".map { it.toString() }
        val words = syllables.map { it.replace("-", "") }
        for (split in syllables) {
            val word = split.replace("-", "")
            val parts = split.split("-")
            val first = word.first().uppercase()
            en(LETTERS_AND_SOUNDS, 0..0, if (parts.size <= 2) 1 else 2, "Which letter does '$word' start with?", first, pick(letters - first, word),
                hint = "Say the word slowly and listen to the first sound.")
            val last = word.last().uppercase()
            en(LETTERS_AND_SOUNDS, 0..0, 3, "Which letter does '$word' end with?", last, pick(letters - last, word + "end"))
            val count = parts.size
            en(LETTERS_AND_SOUNDS, if (count <= 2) 0..1 else 1..1, minOf(count + 1, 5), "How many syllables are in '$word'?", "$count",
                pick(listOf("1", "2", "3", "4", "5") - "$count", word), hint = "Clap once for each beat: ${parts.joinToString("-")}.")
            if (count >= 2) {
                val others = syllables.filter { it.split("-").size != count }.map { it.replace("-", "") }
                en(LETTERS_AND_SOUNDS, 1..1, 4, "Which word has $count syllables?", word, pick(others, word + count))
            }
            val otherStarts = words.filter { it.first() != word.first() }
            en(LETTERS_AND_SOUNDS, 0..0, 2, "Which word starts with $first?", word, pick(otherStarts, word + "?"))
        }
        for (group in rhymes) {
            val others = rhymes.filter { it !== group }.flatten()
            for (word in group) for (partner in group) {
                if (word != partner) {
                    en(LETTERS_AND_SOUNDS, 0..1, 3, "Which word rhymes with '$word'?", partner, pick(others, word + partner), hint = "Rhyming words end with the same sound.")
                }
            }
        }
    }

    // ------------------------------------------------------------------ spelling

    private val spellingWords: Map<Int, List<String>> = mapOf(
        1 to listOf(
            "black", "duck", "clock", "green", "tree", "sheep", "rain", "boat", "book", "back", "neck", "sick", "rock", "train", "snail", "road",
            "coat", "seed", "queen", "cheese", "sleep", "bell", "doll", "hill", "kiss", "egg", "puppy", "bunny", "rabbit", "kitten", "chicken", "jacket",
        ),
        2 to listOf("cake", "bike", "home", "stone", "kitten", "rabbit", "happy", "little", "sock", "truck", "brick", "knife", "phone", "elephant", "night", "light", "pretty", "write", "carrot", "dinner"),
        3 to listOf("because", "friend", "people", "would", "could", "should", "beautiful", "thought", "through", "caught", "station", "nation", "question", "holiday", "February", "believe", "receive", "ceiling", "surprise", "different"),
        4 to listOf("necessary", "separate", "island", "knowledge", "rhythm", "science", "musician", "special", "famous", "dangerous", "enormous", "beginning", "forgotten", "swimming", "library", "address", "calendar", "occasion", "certain", "guard"),
        5 to listOf("accommodate", "embarrass", "environment", "government", "immediately", "marvellous", "parliament", "conscience", "rhyme", "foreign", "neighbour", "vehicle", "yacht", "guarantee", "sufficient", "privilege", "temperature", "recommend", "achieve", "bruise"),
        6 to listOf("conscientious", "mischievous", "occurrence", "pronunciation", "questionnaire", "restaurant", "signature", "sincerely", "definitely", "especially", "exaggerate", "harass", "interrupt", "existence", "controversy", "persuade", "physical", "symbol", "desperate", "curiosity"),
    )

    private fun misspellings(word: String): List<String> {
        val out = LinkedHashSet<String>()
        fun each(target: String, replacement: String, guard: (Int) -> Boolean = { true }) {
            var index = word.indexOf(target)
            while (index >= 0) {
                if (guard(index)) out += word.substring(0, index) + replacement + word.substring(index + target.length)
                index = word.indexOf(target, index + 1)
            }
        }
        // Doubled letters lose one, single consonants get doubled.
        for (i in 1 until word.length) if (word[i] == word[i - 1]) out += word.removeRange(i, i + 1)
        for (i in 1 until word.length - 1) {
            val c = word[i]
            if (c !in "aeiouyhwx" && word[i - 1] != c && word[i + 1] != c && word[i - 1] in "aeiou") out += word.substring(0, i + 1) + c + word.substring(i + 1)
        }
        each("ie", "ei"); each("ei", "ie")
        each("ck", "k"); each("ck", "c")
        each("ph", "f"); each("tion", "shun"); each("tion", "sion"); each("sion", "tion")
        each("ou", "ow"); each("ea", "ee"); each("ee", "ea"); each("ai", "ay")
        each("gh", "")
        each("c", "s") { word.getOrNull(it + 1) in listOf('e', 'i', 'y') }
        each("s", "c") { word.getOrNull(it + 1) in listOf('e', 'i') }
        if (word.startsWith("kn")) out += word.drop(1)
        if (word.startsWith("wr")) out += word.drop(1)
        if (word.endsWith("e") && word.length > 3 && word[word.length - 2] !in "aeiou") out += word.dropLast(1)
        if (word.endsWith("y")) { out += word.dropLast(1) + "ey"; out += word.dropLast(1) + "ie" }
        if (word.endsWith("ful")) out += word + "l"
        for (i in 1 until word.length - 1) {
            if (word[i] in "aeiou" && word[i + 1] in "aeiou" && word[i] != word[i + 1]) out += word.substring(0, i) + word[i + 1] + word[i] + word.substring(i + 2)
        }
        out -= word
        return out.filter { it !in realWords && it.length >= 3 }
    }

    /** Real words a spelling rule could produce by accident: they would be right answers too. */
    private val realWords = setOf(
        "lit", "nit", "rite", "dock", "deck", "sack", "sock", "feat", "meet", "meat", "sea", "see", "red", "read", "rode", "road",
        "cot", "coat", "bot", "boot", "seed", "cede", "her", "here", "night", "nite", "write", "right", "wright", "throw", "thru", "tho",
        "though", "would", "wood", "could", "cud", "stationery", "rime", "rhyme", "physic", "symbol", "cymbal", "guard", "bel", "hil",
    ) + spellingWords.values.flatten()

    private fun GeneratedBuilder.spelling() {
        for ((grade, words) in spellingWords) {
            val range = (if (grade == 2) 1 else grade)..minOf(grade + 1, 6)
            words.forEachIndexed { i, word ->
                val wrong = pick(misspellings(word), word)
                if (wrong.size >= 2) {
                    en(SPELLING, range, 1 + i * 5 / words.size, "Which word is spelt correctly?", word, wrong, hint = "Picture the word in a book you know.")
                }
            }
        }
        val homophones = listOf(
            Triple("The children took ___ coats.", "their", listOf("there", "they're")),
            Triple("Put the box over ___.", "there", listOf("their", "they're")),
            Triple("___ going to the beach today.", "They're", listOf("Their", "There")),
            Triple("The dog wagged ___ tail.", "its", listOf("it's", "its'")),
            Triple("___ raining again!", "It's", listOf("Its", "Its'")),
            Triple("I have ___ brothers.", "two", listOf("to", "too")),
            Triple("We walked ___ the park.", "to", listOf("too", "two")),
            Triple("This soup is ___ hot.", "too", listOf("to", "two")),
            Triple("Is this ___ bag?", "your", listOf("you're", "yore")),
            Triple("___ my best friend.", "You're", listOf("Your", "Yore")),
            Triple("___ are my shoes?", "Where", listOf("Wear", "Were")),
            Triple("I ___ a coat when it is cold.", "wear", listOf("where", "were")),
            Triple("We ___ late yesterday.", "were", listOf("where", "wear")),
            Triple("Come ___ and sit down.", "here", listOf("hear", "heer")),
            Triple("Can you ___ the music?", "hear", listOf("here", "heer")),
            Triple("I ___ the answer all along.", "knew", listOf("new", "gnu")),
            Triple("I got a ___ bike for my birthday.", "new", listOf("knew", "gnu")),
            Triple("Please ___ your name here.", "write", listOf("right", "rite")),
            Triple("Turn ___ at the corner.", "right", listOf("write", "rite")),
            Triple("We swam in the ___.", "sea", listOf("see", "si")),
            Triple("The wind ___ the leaves away.", "blew", listOf("blue", "bloo")),
            Triple("We need ___ to bake bread.", "flour", listOf("flower", "flor")),
            Triple("I ___ all my vegetables.", "ate", listOf("eight", "ait")),
            Triple("Our team ___ the match!", "won", listOf("one", "wun")),
            Triple("___ coat is this?", "Whose", listOf("Who's", "Whos")),
            Triple("___ coming to the party?", "Who's", listOf("Whose", "Whos")),
            Triple("I want to ___ a new book.", "buy", listOf("by", "bye")),
            Triple("The cat sat ___ the fire.", "by", listOf("buy", "bye")),
            Triple("The ___ is the opposite of the night.", "day", listOf("dey", "dae")),
            Triple("I ___ that you are right.", "know", listOf("no", "now")),
        )
        homophones.forEachIndexed { i, (sentence, word, wrong) ->
            en(SPELLING, if (i < 15) 3..5 else 4..6, 2 + i % 3, sentence, word, wrong, hint = "These words sound the same but mean different things.")
        }
        val plurals = listOf(
            "baby" to "babies", "party" to "parties", "city" to "cities", "box" to "boxes", "fox" to "foxes", "bus" to "buses", "dish" to "dishes",
            "church" to "churches", "leaf" to "leaves", "knife" to "knives", "wolf" to "wolves", "potato" to "potatoes", "tomato" to "tomatoes",
            "boy" to "boys", "day" to "days", "key" to "keys", "half" to "halves", "story" to "stories",
        )
        for ((single, plural) in plurals) {
            val wrong = listOf(single + "s", single + "es", single.dropLast(1) + "ies", single.dropLast(1) + "ves").filter { it != plural }
            en(SPELLING, 2..4, 3, "What is the plural of '$single'?", plural, pick(wrong, single))
        }
    }

    // ------------------------------------------------------------------ vocabulary

    private class Pair2(val a: String, val b: String, val grade: Int, val group: Int)

    private val antonyms = listOf(
        Pair2("big", "small", 0, 1), Pair2("tall", "short", 1, 1), Pair2("hot", "cold", 0, 2), Pair2("day", "night", 0, 3), Pair2("open", "close", 1, 4),
        Pair2("up", "down", 0, 5), Pair2("fast", "slow", 1, 6), Pair2("clean", "dirty", 1, 7), Pair2("full", "empty", 1, 8), Pair2("happy", "sad", 0, 9),
        Pair2("wet", "dry", 1, 10), Pair2("strong", "weak", 2, 11), Pair2("win", "lose", 2, 12), Pair2("in", "out", 0, 13), Pair2("near", "far", 1, 14),
        Pair2("new", "old", 0, 15), Pair2("wide", "narrow", 2, 16), Pair2("heavy", "light", 2, 17), Pair2("sweet", "sour", 2, 18), Pair2("begin", "end", 2, 19),
        Pair2("remember", "forget", 3, 20), Pair2("truth", "lie", 2, 21), Pair2("buy", "sell", 2, 22), Pair2("brave", "cowardly", 3, 23), Pair2("generous", "mean", 4, 24),
        Pair2("appear", "disappear", 3, 25), Pair2("ancient", "modern", 3, 15), Pair2("accept", "refuse", 4, 26), Pair2("build", "destroy", 4, 27),
        Pair2("optimistic", "pessimistic", 5, 28), Pair2("maximum", "minimum", 5, 29), Pair2("public", "private", 5, 30), Pair2("temporary", "permanent", 6, 31),
        Pair2("simple", "complicated", 4, 32), Pair2("exterior", "interior", 5, 33), Pair2("scarce", "plentiful", 6, 34), Pair2("friend", "enemy", 2, 35),
        Pair2("noisy", "quiet", 2, 36), Pair2("front", "back", 1, 37), Pair2("expensive", "cheap", 3, 38), Pair2("hard", "soft", 1, 39), Pair2("push", "pull", 1, 40),
        Pair2("arrive", "leave", 3, 41), Pair2("always", "never", 2, 42), Pair2("victory", "defeat", 5, 43), Pair2("shallow", "deep", 4, 44),
    )

    private val synonyms = listOf(
        Pair2("happy", "glad", 1, 1), Pair2("big", "large", 1, 2), Pair2("quick", "fast", 1, 3), Pair2("start", "begin", 2, 4), Pair2("small", "little", 1, 5),
        Pair2("shout", "yell", 2, 6), Pair2("angry", "cross", 2, 7), Pair2("tired", "sleepy", 2, 8), Pair2("look", "see", 1, 9), Pair2("finish", "end", 2, 10),
        Pair2("enormous", "huge", 3, 2), Pair2("frightened", "scared", 3, 11), Pair2("clever", "smart", 2, 12), Pair2("gift", "present", 3, 13), Pair2("quiet", "silent", 3, 14),
        Pair2("brave", "courageous", 5, 15), Pair2("help", "assist", 4, 16), Pair2("ancient", "old", 3, 17), Pair2("difficult", "hard", 3, 18), Pair2("famous", "well-known", 4, 19),
        Pair2("observe", "watch", 4, 20), Pair2("reply", "answer", 3, 21), Pair2("rapid", "swift", 5, 3), Pair2("wealthy", "rich", 4, 22), Pair2("weary", "exhausted", 6, 8),
        Pair2("perceptive", "observant", 6, 23), Pair2("fragile", "delicate", 5, 24), Pair2("delighted", "thrilled", 5, 25), Pair2("gather", "collect", 4, 26),
        Pair2("vanish", "disappear", 5, 27), Pair2("timid", "shy", 4, 28), Pair2("chilly", "cool", 3, 29),
    )

    private val categories = mapOf(
        "a fruit" to listOf("apple", "pear", "banana", "orange", "strawberry", "grape", "melon", "pineapple", "cherry", "plum"),
        "an animal" to listOf("dog", "cat", "lion", "elephant", "duck", "horse", "rabbit", "mouse", "giraffe", "tortoise"),
        "a colour" to listOf("red", "blue", "green", "yellow", "white", "black", "purple", "grey"),
        "a piece of clothing" to listOf("T-shirt", "trousers", "sock", "skirt", "coat", "hat", "scarf", "jumper"),
        "a means of transport" to listOf("car", "train", "plane", "boat", "motorbike", "bicycle", "bus", "lorry"),
        "a piece of furniture" to listOf("table", "chair", "bed", "sofa", "wardrobe", "bookcase"),
        "a musical instrument" to listOf("guitar", "piano", "drum", "flute", "violin", "trumpet"),
    )

    private fun GeneratedBuilder.vocabulary() {
        fun pairs(list: List<Pair2>, prompt: (String) -> String, hint: String) {
            for (pair in list) {
                val others = list.filter { it.group != pair.group }.flatMap { listOf(it.a, it.b) }
                val range = pair.grade..minOf(pair.grade + 1, 6)
                en(VOCABULARY, range, 1 + (pair.a.length + pair.grade) % 4, prompt(pair.a), pair.b, pick(others, pair.a + pair.b), hint)
                en(VOCABULARY, range, 2 + (pair.b.length + pair.grade) % 4, prompt(pair.b), pair.a, pick(others, pair.b + pair.a), hint)
            }
        }
        pairs(antonyms, { "What is the opposite of '$it'?" }, "Look for the word that means the exact opposite.")
        pairs(synonyms, { "Which word means the same as '$it'?" }, "Synonyms are words with the same meaning.")
        for ((category, words) in categories) {
            val others = categories.filterKeys { it != category }.values.flatten()
            for (word in words) en(VOCABULARY, 0..1, 1, "Which of these words is $category?", word, pick(others, word + category))
            for (otherCategory in categories.keys.filter { it != category }) {
                val intruders = categories.getValue(otherCategory)
                for (k in 0 until 3) {
                    val three = pick(words, category + otherCategory + k)
                    val odd = intruders[(k * 3 + category.length) % intruders.size]
                    en(VOCABULARY, 1..2, 3, "Which word is the odd one out? ${pick(three + odd, odd + k, 4).joinToString(", ")}", odd, three,
                        hint = "Three words belong to the same group; find the one that does not.")
                }
            }
        }
        val compounds = listOf(
            Triple("sun", "flower", "sunflower"), Triple("foot", "ball", "football"), Triple("rain", "bow", "rainbow"), Triple("tooth", "brush", "toothbrush"),
            Triple("butter", "fly", "butterfly"), Triple("bed", "room", "bedroom"), Triple("play", "ground", "playground"), Triple("snow", "man", "snowman"),
            Triple("cup", "cake", "cupcake"), Triple("fire", "work", "firework"), Triple("water", "fall", "waterfall"), Triple("star", "fish", "starfish"),
            Triple("pan", "cake", "pancake"), Triple("home", "work", "homework"), Triple("book", "shelf", "bookshelf"), Triple("air", "port", "airport"),
        )
        for ((first, second, whole) in compounds) {
            en(VOCABULARY, 2..3, 2, "Which compound word do '$first' and '$second' make?", whole, pick(compounds.map { it.third } - whole, whole))
            en(VOCABULARY, 2..3, 3, "Which one is a compound word?", whole, pick(listOf("table", "window", "garden", "apple", "pencil", "flower", "teacher", "yellow"), whole),
                hint = "A compound word joins two words together.")
        }
        val prefixed = listOf(
            "happy" to "unhappy", "like" to "dislike", "possible" to "impossible", "visible" to "invisible", "regular" to "irregular", "legal" to "illegal",
            "kind" to "unkind", "agree" to "disagree", "behave" to "misbehave", "polite" to "impolite", "tidy" to "untidy", "appear" to "disappear",
            "correct" to "incorrect", "responsible" to "irresponsible", "lucky" to "unlucky", "honest" to "dishonest",
        )
        for ((base, opposite) in prefixed) {
            val wrong = listOf("un$base", "dis$base", "im$base", "in$base", "ir$base", "il$base", "mis$base").filter { it != opposite }
            en(VOCABULARY, 3..4, 3, "Which prefix makes the opposite of '$base'?", opposite, pick(wrong, base), hint = "un-, dis-, im-, in-, ir- and il- can mean 'not'.")
        }
        val idioms = listOf(
            "a piece of cake" to "very easy", "break a leg" to "good luck", "raining cats and dogs" to "raining very hard",
            "under the weather" to "feeling ill", "cost an arm and a leg" to "be very expensive", "let the cat out of the bag" to "tell a secret",
            "once in a blue moon" to "very rarely", "spill the beans" to "reveal a secret", "on cloud nine" to "extremely happy",
            "hold your horses" to "wait a moment", "hit the sack" to "go to bed", "pull someone's leg" to "joke with someone",
            "keep an eye on" to "watch carefully", "in hot water" to "in trouble",
        )
        for ((phrase, meaning) in idioms) {
            en(VOCABULARY, 5..6, 3, "What does '$phrase' mean?", meaning, pick(idioms.map { it.second } - meaning, phrase), hint = "Idioms do not mean exactly what the words say.")
        }
        val proverbs = listOf(
            "Better late than never" to "doing something late is better than not doing it",
            "The early bird catches the worm" to "people who start early get the best chances",
            "Don't count your chickens before they hatch" to "don't be sure of something before it happens",
            "Actions speak louder than words" to "what you do matters more than what you say",
            "Practice makes perfect" to "doing something often makes you good at it",
            "Look before you leap" to "think before you act",
            "Many hands make light work" to "a job is easier when everyone helps",
            "Every cloud has a silver lining" to "something good can come from something bad",
            "Where there's a will, there's a way" to "if you really want something, you will find a way",
            "Don't judge a book by its cover" to "don't judge by appearances",
        )
        for ((proverb, meaning) in proverbs) {
            en(VOCABULARY, 6..6, 4, "What does the proverb '$proverb' mean?", meaning, pick(proverbs.map { it.second } - meaning, proverb))
        }
        val families = listOf(
            "help" to (listOf("helpful", "helper", "helpless") to listOf("hello", "helmet", "heel")),
            "play" to (listOf("player", "playful", "replay") to listOf("plate", "plan", "place")),
            "friend" to (listOf("friendly", "friendship", "unfriendly") to listOf("fried", "fresh", "frighten")),
            "care" to (listOf("careful", "careless", "carer") to listOf("car", "card", "carpet")),
            "light" to (listOf("lighten", "lighthouse", "sunlight") to listOf("lion", "lift", "lime")),
            "teach" to (listOf("teacher", "teaching", "taught") to listOf("tea", "team", "tear")),
        )
        for ((root, sets) in families) {
            for (member in sets.first) {
                en(VOCABULARY, 3..4, 4, "Which word is in the same family as '$root'?", member, sets.second, hint = "Word families share a root and a meaning.")
            }
        }
    }

    // ------------------------------------------------------------------ grammar

    /** base, -s form, past, -ing form. */
    private val regular = listOf(
        listOf("walk", "walks", "walked", "walking"), listOf("play", "plays", "played", "playing"), listOf("jump", "jumps", "jumped", "jumping"),
        listOf("cook", "cooks", "cooked", "cooking"), listOf("paint", "paints", "painted", "painting"), listOf("help", "helps", "helped", "helping"),
        listOf("clean", "cleans", "cleaned", "cleaning"), listOf("watch", "watches", "watched", "watching"), listOf("climb", "climbs", "climbed", "climbing"),
        listOf("visit", "visits", "visited", "visiting"), listOf("study", "studies", "studied", "studying"), listOf("stop", "stops", "stopped", "stopping"),
        listOf("dance", "dances", "danced", "dancing"), listOf("carry", "carries", "carried", "carrying"), listOf("clap", "claps", "clapped", "clapping"),
        listOf("wash", "washes", "washed", "washing"),
    )

    private val irregular = listOf(
        Triple("go", "went", "gone"), Triple("see", "saw", "seen"), Triple("eat", "ate", "eaten"), Triple("run", "ran", "run"), Triple("swim", "swam", "swum"),
        Triple("write", "wrote", "written"), Triple("sing", "sang", "sung"), Triple("take", "took", "taken"), Triple("give", "gave", "given"),
        Triple("come", "came", "come"), Triple("find", "found", "found"), Triple("think", "thought", "thought"), Triple("buy", "bought", "bought"),
        Triple("catch", "caught", "caught"), Triple("teach", "taught", "taught"), Triple("bring", "brought", "brought"), Triple("fly", "flew", "flown"),
        Triple("draw", "drew", "drawn"), Triple("drink", "drank", "drunk"), Triple("sleep", "slept", "slept"), Triple("make", "made", "made"),
        Triple("tell", "told", "told"), Triple("know", "knew", "known"), Triple("break", "broke", "broken"), Triple("speak", "spoke", "spoken"),
        Triple("ride", "rode", "ridden"), Triple("begin", "began", "begun"), Triple("choose", "chose", "chosen"), Triple("hide", "hid", "hidden"),
        Triple("feel", "felt", "felt"), Triple("keep", "kept", "kept"), Triple("lose", "lost", "lost"), Triple("sit", "sat", "sat"), Triple("win", "won", "won"),
    )

    private fun GeneratedBuilder.grammar() {
        val subjects = listOf("I", "You", "He", "She", "We", "They")
        for ((n, forms) in regular.withIndex()) {
            val (base, third, past, ing) = forms
            val who = subjects[n % subjects.size]
            val thirdPerson = who == "He" || who == "She"
            val present = if (thirdPerson) third else base
            val be = when (who) { "I" -> "am"; "He", "She" -> "is"; else -> "are" }
            val wasWere = if (who == "I" || thirdPerson) "was" else "were"
            val have = if (thirdPerson) "has" else "have"
            val options = listOf(present, past, "will $base", "$be $ing", if (thirdPerson) base else third)
            en(GRAMMAR, 2..3, 1, "Every day $who ___ ($base).", present, options - present, hint = "'Every day' tells us it happens regularly: present simple.")
            en(GRAMMAR, 2..3, 2, "Yesterday $who ___ ($base).", past, options - past, hint = "'Yesterday' tells us it already happened.")
            en(GRAMMAR, 3..4, 2, "Tomorrow $who ___ ($base).", "will $base", options - "will $base", hint = "'Tomorrow' tells us it has not happened yet.")
            en(GRAMMAR, 3..4, 3, "Look! $who ___ ($base) right now.", "$be $ing", options - "$be $ing", hint = "'Right now' needs the present continuous: am/is/are + -ing.")
            val tenses = listOf(
                "$who ${present}" to "present simple", "$who $past" to "past simple", "$who will $base" to "future (will)",
                "$who $be $ing" to "present continuous", "$who $wasWere $ing" to "past continuous", "$who $have $past" to "present perfect",
                "$who had $past" to "past perfect",
            )
            val names = tenses.map { it.second }
            for ((sentence, name) in tenses) {
                val grades = if (name in listOf("present simple", "past simple", "future (will)")) 3..4 else 5..6
                en(GRAMMAR, grades, if (grades.first == 3) 2 else 4, "Which tense is '$sentence'?", name, pick(names - name, sentence))
            }
        }
        for ((base, past, participle) in irregular) {
            val wrong = listOf(base + "ed", base + "s", "${base}ing", participle).filter { it != past }
            en(GRAMMAR, 2..4, 3, "What is the past simple of '$base'?", past, pick(wrong, base), hint = "This verb is irregular: it does not end in -ed.")
            en(GRAMMAR, 2..4, 3, "Yesterday we ___ ($base).", past, pick(wrong, base + "y"))
            if (participle != past) {
                val wrongParticiple = listOf(past, base + "ed", "${base}ing").filter { it != participle }
                en(GRAMMAR, 5..6, 4, "I have ___ ($base).", participle, wrongParticiple, hint = "Present perfect: have + past participle.")
            }
        }
        val types = listOf("a noun", "an adjective", "a verb", "an adverb")
        val words = listOf(
            listOf("table", "dog", "girl", "city", "tree", "book", "mountain", "friend", "window", "river", "ball", "teacher", "happiness", "London"),
            listOf("tall", "pretty", "red", "happy", "fast", "soft", "enormous", "funny", "calm", "kind", "cold", "brave"),
            listOf("run", "jump", "eat", "write", "sing", "sleep", "read", "play", "paint", "swim", "think", "laugh"),
            listOf("quickly", "yesterday", "here", "very", "never", "always", "slowly", "loudly", "well", "soon", "there", "carefully"),
        )
        words.forEachIndexed { type, list ->
            val grades = if (type == 3) 4..5 else 1..3
            for (word in list) {
                en(GRAMMAR, grades, if (type == 3) 4 else 2, "What kind of word is '$word'?", types[type], types - types[type],
                    hint = "Nouns name things, adjectives describe them, verbs are actions, adverbs say how or when.")
                val others = words.filterIndexed { i, _ -> i != type && (i != 3 || type == 3) }.flatten()
                en(GRAMMAR, grades, 3, "Which word is ${types[type]}?", word, pick(others, word))
            }
        }
        val articles = listOf(
            "apple" to "an", "egg" to "an", "orange" to "an", "elephant" to "an", "owl" to "an", "umbrella" to "an", "hour" to "an", "ice cream" to "an",
            "banana" to "a", "cat" to "a", "house" to "a", "dog" to "a", "unicorn" to "a", "pencil" to "a", "university" to "a", "tree" to "a",
        )
        for ((noun, article) in articles) {
            en(GRAMMAR, 1..2, if (noun in listOf("hour", "unicorn", "university")) 4 else 1, "Which word goes before '$noun'? ___ $noun", article,
                listOf("a", "an") - article, hint = "Use 'an' before a vowel sound and 'a' before a consonant sound.")
        }
        val irregularPlurals = listOf(
            "mouse" to "mice", "child" to "children", "foot" to "feet", "tooth" to "teeth", "man" to "men", "woman" to "women", "person" to "people",
            "goose" to "geese", "sheep" to "sheep", "fish" to "fish", "ox" to "oxen", "cactus" to "cacti",
        )
        for ((single, plural) in irregularPlurals) {
            en(GRAMMAR, 2..3, 3, "One $single, two ___.", plural, listOf(single + "s", single + "es", plural + "s").filter { it != plural })
        }
        val comparatives = listOf(
            Triple("big", "bigger", "biggest"), Triple("small", "smaller", "smallest"), Triple("tall", "taller", "tallest"), Triple("fast", "faster", "fastest"),
            Triple("happy", "happier", "happiest"), Triple("funny", "funnier", "funniest"), Triple("hot", "hotter", "hottest"), Triple("good", "better", "best"),
            Triple("bad", "worse", "worst"), Triple("far", "farther", "farthest"), Triple("beautiful", "more beautiful", "most beautiful"),
            Triple("interesting", "more interesting", "most interesting"), Triple("heavy", "heavier", "heaviest"), Triple("large", "larger", "largest"),
            Triple("sad", "sadder", "saddest"), Triple("careful", "more careful", "most careful"),
        )
        for ((base, comparative, superlative) in comparatives) {
            en(GRAMMAR, 3..4, 2, "$base, ___, $superlative", comparative, listOf(base + "er", "more $base", base + "est").filter { it != comparative && it != superlative })
            en(GRAMMAR, 4..5, 3, "$base, $comparative, ___", superlative, listOf(base + "est", "most $base", "more $comparative").filter { it != superlative && it != comparative })
        }
        val pronouns = listOf(
            "Tom and I" to "we", "Sarah" to "she", "The girls" to "they", "My dad" to "he", "You and Emma" to "you", "The cat" to "it",
            "Mum and Dad" to "they", "Ben" to "he", "My sister and I" to "we", "The book" to "it",
        )
        for ((phrase, pronoun) in pronouns) {
            en(GRAMMAR, 2..3, 2, "Which pronoun can replace '$phrase'?", pronoun, pick(listOf("I", "you", "he", "she", "it", "we", "they") - pronoun, phrase))
        }
        val sentences = listOf(
            listOf("My sister eats apples in the park.", "My sister", "eats", "apples", "the park"),
            listOf("The old dog sleeps under the table.", "The old dog", "sleeps", "under", "the table"),
            listOf("The children play football at break.", "The children", "play", "football", "at break"),
            listOf("Our teacher explains the lesson clearly.", "Our teacher", "explains", "the lesson", "clearly"),
            listOf("Anna and Peter paint a beautiful mural.", "Anna and Peter", "paint", "a beautiful mural", "beautiful"),
            listOf("Birds build nests in spring.", "Birds", "build", "nests", "in spring"),
            listOf("The postman brings letters every morning.", "The postman", "brings", "letters", "every morning"),
            listOf("My cousins visit the museum today.", "My cousins", "visit", "the museum", "today"),
            listOf("A huge parcel arrived in the afternoon.", "A huge parcel", "arrived", "huge", "the afternoon"),
            listOf("The little cat climbed the tall tree.", "The little cat", "climbed", "the tall tree", "tall"),
        )
        for ((sentence, subject, verb, a, b) in sentences) {
            en(GRAMMAR, 4..5, 2, "What is the subject of '$sentence'?", subject, listOf(verb, a, b), hint = "The subject is who or what does the action.")
            en(GRAMMAR, 3..4, 2, "What is the verb in '$sentence'?", verb, listOf(subject, a, b), hint = "The verb is the action word.")
        }
        val prepositions = listOf("under", "over", "between", "behind", "beside", "through", "across", "into", "onto", "above", "below", "during", "without", "towards")
        for (preposition in prepositions) {
            en(GRAMMAR, 4..6, 3, "Which word is a preposition?", preposition, pick(listOf("table", "blue", "run", "quickly", "they", "happy", "and", "sing"), preposition),
                hint = "Prepositions show where or when: under, over, between...")
        }
        val sentenceTypes = listOf("a statement", "a question", "an exclamation", "a command")
        val typed = listOf(
            "It is sunny today." to 0, "My house has a garden." to 0, "Cats sleep a lot." to 0,
            "Are you coming to the park?" to 1, "What is your name?" to 1, "Where is my bag?" to 1,
            "What a beautiful sea!" to 2, "We won!" to 2, "How tall you have grown!" to 2,
            "Close the door, please." to 3, "Tidy up your toys." to 3, "Wash your hands before lunch." to 3,
        )
        for ((sentence, type) in typed) {
            en(GRAMMAR, 1..3, if (type >= 2) 4 else 2, "What type of sentence is '$sentence'?", sentenceTypes[type], sentenceTypes - sentenceTypes[type])
        }
    }

    val built: GeneratedBuilder = generated {
        lettersAndSounds()
        spelling()
        vocabulary()
        grammar()
    }
}
