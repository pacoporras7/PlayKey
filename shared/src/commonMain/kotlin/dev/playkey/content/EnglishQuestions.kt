package dev.playkey.content

import dev.playkey.model.Skill.GRAMMAR
import dev.playkey.model.Skill.LETTERS_AND_SOUNDS
import dev.playkey.model.Skill.SPELLING
import dev.playkey.model.Skill.VOCABULARY

/** English language, from kindergarten (0) to grade 6. */
internal object EnglishQuestions {
    val all = questionList {
        // ---------- Letters and sounds (kindergarten and grade 1) ----------
        q(LETTERS_AND_SOUNDS, 0, 1, "Which letter does 'sun' start with?", "S", "M", "P", "T", hint = "Say it slowly: sss-un.")
        q(LETTERS_AND_SOUNDS, 0, 2, "Which letter does 'moon' start with?", "M", "N", "S", "B")
        q(LETTERS_AND_SOUNDS, 0, 3, "Which letter is missing? D _ G", "O", "A", "E", "U")
        q(LETTERS_AND_SOUNDS, 0, 4, "Which word rhymes with 'cat'?", "hat", "dog", "cup", "sun", hint = "Rhyming words end with the same sound.")
        q(LETTERS_AND_SOUNDS, 1, 1, "How many syllables are in 'banana'?", "3", "2", "4", "1", hint = "Clap each part: ba-na-na.")
        q(LETTERS_AND_SOUNDS, 1, 2, "Which word starts with 'sh'?", "ship", "chip", "fish", "sip")
        q(LETTERS_AND_SOUNDS, 1, 3, "Which word rhymes with 'tree'?", "bee", "tray", "toy", "top")
        q(LETTERS_AND_SOUNDS, 1, 4, "Which sound does 'phone' start with?", "f", "p", "h", "v", hint = "'ph' sounds like f.")

        // ---------- Spelling ----------
        q(SPELLING, 1, 1, "Which word is spelled correctly?", "cat", "kat", "catt", "cet")
        q(SPELLING, 1, 2, "Which word is spelled correctly?", "dog", "dogg", "dgo", "doog")
        q(SPELLING, 1, 3, "Which word is spelled correctly?", "house", "hous", "howse", "huose")
        q(SPELLING, 2, 1, "Which word is spelled correctly?", "cake", "cak", "caek", "kake", hint = "A silent e at the end makes the a say its name.")
        q(SPELLING, 2, 2, "Which word is spelled correctly?", "friend", "freind", "frend", "friand")
        q(SPELLING, 2, 3, "Which word is spelled correctly?", "because", "becuase", "becos", "becouse")
        q(SPELLING, 3, 1, "Which word is spelled correctly?", "jumped", "jumpt", "jumpd", "jumpped", hint = "The past tense usually ends in -ed.")
        q(SPELLING, 3, 2, "What is the plural of 'baby'?", "babies", "babys", "babyes", "babis", hint = "Consonant + y: change y to i and add -es.")
        q(SPELLING, 3, 3, "Which word is spelled correctly?", "beautiful", "beatiful", "beautifull", "butiful")
        q(SPELLING, 4, 2, "Which word is spelled correctly?", "knife", "nife", "knif", "naife", hint = "The k in 'kn' is silent.")
        q(SPELLING, 4, 3, "Which word is spelled correctly?", "believe", "beleive", "belive", "beleave")
        q(SPELLING, 4, 4, "Which word is spelled correctly?", "necessary", "neccessary", "necesary", "nesessary", hint = "One collar, two sleeves: 1 c, 2 s.")
        q(SPELLING, 5, 2, "Which word is spelled correctly?", "February", "Febuary", "Februry", "Febrary")
        q(SPELLING, 5, 3, "Which word is spelled correctly?", "separate", "seperate", "separat", "seperete")
        q(SPELLING, 5, 4, "Which word is spelled correctly?", "rhythm", "rythm", "rhythym", "ritham")
        q(SPELLING, 6, 2, "___ raining outside.", "It's", "Its", "Its'", "It", hint = "It's = it is.")
        q(SPELLING, 6, 3, "Which sentence is correct?", "Their dog is big.", "There dog is big.", "They're dog is big.", "Thier dog is big.")
        q(SPELLING, 6, 4, "Which word is spelled correctly?", "accommodation", "accomodation", "acommodation", "acomodation", hint = "Two c and two m.")

        // ---------- Vocabulary ----------
        q(VOCABULARY, 0, 1, "Which one is a fruit?", "apple", "chair", "shoe", "car")
        q(VOCABULARY, 0, 2, "Which animal can fly?", "bird", "dog", "fish", "horse")
        q(VOCABULARY, 0, 3, "What is the opposite of 'big'?", "small", "tall", "red", "happy")
        q(VOCABULARY, 1, 1, "What is the opposite of 'hot'?", "cold", "warm", "big", "fast")
        q(VOCABULARY, 1, 2, "What is the opposite of 'up'?", "down", "in", "over", "top")
        q(VOCABULARY, 1, 3, "Which word means the same as 'happy'?", "glad", "sad", "angry", "tired")
        q(VOCABULARY, 2, 1, "Which word means the same as 'big'?", "large", "tiny", "thin", "short")
        q(VOCABULARY, 2, 2, "Which word means the same as 'quick'?", "fast", "slow", "late", "quiet")
        q(VOCABULARY, 2, 3, "Which one is a compound word?", "sunflower", "flower", "sunny", "garden", hint = "It is made of two words: sun + flower.")
        q(VOCABULARY, 3, 1, "What does 'enormous' mean?", "very big", "very small", "very old", "very loud")
        q(VOCABULARY, 3, 2, "What is the opposite of 'ancient'?", "modern", "old", "huge", "broken")
        q(VOCABULARY, 3, 3, "Which word means 'not happy'?", "unhappy", "dishappy", "nothappy", "rehappy")
        q(VOCABULARY, 4, 2, "What does 'fragile' mean?", "easy to break", "very heavy", "very bright", "hard to find")
        q(VOCABULARY, 4, 3, "The wind ___ the leaves away.", "blew", "blue", "blow", "bloo", hint = "'blew' and 'blue' sound the same.")
        q(VOCABULARY, 4, 4, "Which word is in the same family as 'help'?", "helpful", "hello", "hold", "heap")
        q(VOCABULARY, 5, 2, "What does 'reluctant' mean?", "not wanting to do something", "very excited", "very tired", "in a hurry")
        q(VOCABULARY, 5, 3, "Which word means the same as 'brave'?", "courageous", "nervous", "lazy", "curious")
        q(VOCABULARY, 5, 4, "'A piece of cake' means...", "very easy", "a dessert", "very expensive", "a small part")
        q(VOCABULARY, 6, 2, "What does 'ephemeral' mean?", "lasting a short time", "very large", "very bright", "very old")
        q(VOCABULARY, 6, 3, "'Better late than never' means...", "doing it late beats not doing it", "always arrive late", "never wait", "night is better than day")
        q(VOCABULARY, 6, 4, "Which word means the same as 'perceptive'?", "observant", "clumsy", "slow", "shy")

        // ---------- Grammar ----------
        q(GRAMMAR, 1, 1, "One cat, two ___.", "cats", "cat", "cates", "caties")
        q(GRAMMAR, 1, 2, "Which word is a noun?", "ball", "run", "happy", "quickly", hint = "A noun names a person, place or thing.")
        q(GRAMMAR, 1, 3, "Which word is a name, so it always starts with a capital letter?", "London", "city", "river", "table", hint = "Names of people and places start with a capital letter.")
        q(GRAMMAR, 2, 1, "She ___ to school every day.", "walks", "walk", "walking", "walked to")
        q(GRAMMAR, 2, 2, "Yesterday we ___ to the park.", "went", "go", "goes", "going")
        q(GRAMMAR, 2, 3, "One mouse, two ___.", "mice", "mouses", "mouse", "meese")
        q(GRAMMAR, 3, 1, "They ___ playing football right now.", "are", "is", "am", "be")
        q(GRAMMAR, 3, 2, "Which word is an adjective?", "green", "jump", "tree", "slowly", hint = "Adjectives describe things.")
        q(GRAMMAR, 3, 3, "Which word is a pronoun?", "they", "tree", "jump", "green")
        q(GRAMMAR, 4, 2, "What is the subject of 'My dog eats bones'?", "My dog", "eats", "bones", "eats bones", hint = "The subject does the action.")
        q(GRAMMAR, 4, 3, "Which word is an adverb?", "slowly", "slow", "slowness", "slower")
        q(GRAMMAR, 4, 4, "This is the ___ day of my life!", "best", "goodest", "better", "most good")
        q(GRAMMAR, 5, 2, "Which word is a preposition?", "under", "table", "blue", "run")
        q(GRAMMAR, 5, 3, "Big, bigger, ___", "biggest", "bigest", "more big", "most big")
        q(GRAMMAR, 5, 4, "I have ___ my homework.", "finished", "finish", "finishing", "finishes", hint = "Present perfect: have + past participle.")
        q(GRAMMAR, 6, 2, "If I ___ a bird, I would fly.", "were", "am", "is", "be")
        q(GRAMMAR, 6, 3, "The cake ___ eaten by the children.", "was", "were", "eat", "has", hint = "Passive voice: was + past participle.")
        q(GRAMMAR, 6, 4, "The boy ___ won the race is my cousin.", "who", "which", "whose", "what")
    }
}
