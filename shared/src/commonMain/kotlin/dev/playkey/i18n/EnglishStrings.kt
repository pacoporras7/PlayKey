package dev.playkey.i18n

import dev.playkey.engine.IslandItem
import dev.playkey.engine.Mission
import dev.playkey.engine.MissionKind
import dev.playkey.engine.Sticker
import dev.playkey.engine.Season
import kotlinx.datetime.LocalDate
import dev.playkey.engine.WeeklySummary
import dev.playkey.gate.GateMode
import dev.playkey.model.Hat
import dev.playkey.model.Skin
import dev.playkey.model.SuggestionKind
import dev.playkey.model.TextSize
import dev.playkey.model.ThemeMode
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import dev.playkey.model.Subject

object EnglishStrings : Strings {
    override val tagline = "Learn a little, play a lot"

    override val welcomeTitle = "Welcome to PlayKey"
    override val welcomeBody = "Before playing, your child completes a short, adaptive challenge. " +
        "They earn play time for getting better, not just for being right."
    override val languageLabel = "Language"
    override val childTitle = "Who is going to play?"
    override val childBody = "Questions change with the child's age and school year. You can change them later in the parent area."
    override val childSettingsBody = "Questions change straight away when you change the age or school year. Changing the year restarts the skill levels."
    override val childSectionTitle = "Child"
    override fun years(age: Int) = "$age years"
    override fun curriculumTitle(grade: String) = "What they will practise in $grade"
    override val readAloudTip = "Children in kindergarten are still learning to read: read the questions aloud with them."
    override val childNameLabel = "Child's name"
    override val childAgeLabel = "Age"
    override val gradeLabel = "School year"
    override fun gradeName(grade: Int) = if (grade == 0) "Kindergarten (age 5)" else "Grade $grade"
    override val next = "Next"
    override val back = "Back"
    override val start = "Start"

    override fun hello(name: String) = "Hi, $name!"
    override val lockedTitle = "Play time is locked"
    override val lockedBody = "Complete a challenge to unlock your games."
    override val unlockedTitle = "Play time unlocked!"
    override val unlockedBody = "Time left to play"
    override fun earnedToday(minutes: Int, cap: Int) = "Earned today: $minutes of $cap min"
    override val chooseSubject = "Choose a challenge"
    override fun subjectName(subject: Subject) = when (subject) {
        Subject.MATH -> "Maths"
        Subject.LOGIC -> "Logic"
        Subject.LANGUAGE -> "English"
        Subject.SCIENCE -> "Science"
    }
    override fun subjectDescription(subject: Subject) = when (subject) {
        Subject.MATH -> "Numbers and operations"
        Subject.LOGIC -> "Patterns and puzzles"
        Subject.LANGUAGE -> "Spelling, words and grammar"
        Subject.SCIENCE -> "Nature, body and space"
    }
    override val parentArea = "Parents"

    override fun questionOf(index: Int, total: Int) = "Question $index of $total"
    override val check = "Check"
    override val nextQuestion = "Next"
    override val seeResults = "See results"
    override val hint = "Hint"
    override val correctTitles = listOf("Great job!", "Correct!", "Awesome!", "You got it!", "Brilliant!")
    override val wrongTitle = "Not quite"
    override fun correctAnswerWas(answer: String) = "The answer was $answer"
    override val typeAnswer = "Type your answer"
    override val quit = "Quit"

    override val resultPassedTitle = "Challenge complete!"
    override val resultFailedTitle = "Almost there!"
    override fun resultFailedBody(percent: Int) =
        "You need $percent% correct to unlock play time. The next questions will adapt to help you."
    override fun correctCount(correct: Int, total: Int) = "$correct of $total correct"
    override val baseMinutes = "Correct answers"
    override val growthBonus = "Growth bonus"
    override val growthExplained = "Extra minutes because you are improving!"
    override val totalUnlocked = "Play time unlocked"
    override val dailyCapReached = "Today's limit has been reached."
    override fun levelChange(before: Double, after: Double) =
        "Level ${oneDecimal(before)} » ${oneDecimal(after)}"
    override val tryAgain = "Try again"
    override val backHome = "Back home"
    override fun minutes(value: Int) = "$value min"

    override val progressTab = "Progress"
    override val settingsTab = "Settings"
    override val exitParent = "Exit"
    override val minutesToday = "Minutes today"
    override val streak = "Day streak"
    override val sessionsThisWeek = "Sessions (7 days)"
    override val lastSevenDays = "Accuracy, last 7 days"
    override val skillsTitle = "Skills"
    override val needsHelpTitle = "Needs some help"
    override val strengthsTitle = "Strengths"
    override val mistakesTitle = "Mistake detective"
    override val mistakesBody = "Why answers were wrong this week, and how you can help."
    override val noMistakes = "No repeated mistakes this week."
    override val notPractised = "Not practised yet"
    override fun skillName(skill: Skill) = when (skill) {
        Skill.NUMBERS -> "Numbers"
        Skill.ADDITION -> "Addition"
        Skill.SUBTRACTION -> "Subtraction"
        Skill.MULTIPLICATION -> "Multiplication"
        Skill.DIVISION -> "Division"
        Skill.FRACTIONS -> "Fractions"
        Skill.DECIMALS -> "Decimals"
        Skill.PERCENTAGES -> "Percentages"
        Skill.POWERS -> "Powers and roots"
        Skill.MEASUREMENT -> "Measures, money and time"
        Skill.GEOMETRY -> "Geometry"
        Skill.NUMBER_SEQUENCES -> "Number sequences"
        Skill.LETTER_PATTERNS -> "Letter patterns"
        Skill.COMPARISONS -> "Comparisons"
        Skill.LETTERS_AND_SOUNDS -> "Letters and sounds"
        Skill.SPELLING -> "Spelling"
        Skill.VOCABULARY -> "Vocabulary"
        Skill.GRAMMAR -> "Grammar"
        Skill.READING -> "Reading comprehension"
        Skill.NATURE -> "Nature"
        Skill.HUMAN_BODY -> "Human body"
        Skill.EARTH_AND_SPACE -> "Earth, space and energy"
        Skill.SOCIETY -> "Society and history"
    }
    override fun mistakeName(kind: MistakeKind) = when (kind) {
        MistakeKind.FORGOT_CARRY -> "Forgets to carry"
        MistakeKind.BORROWING_ERROR -> "Borrowing in subtraction"
        MistakeKind.WRONG_OPERATION -> "Uses the wrong operation"
        MistakeKind.OFF_BY_ONE -> "Off by one"
        MistakeKind.MULTIPLICATION_TABLE -> "Times tables not secure"
        MistakeKind.REMAINDER_IGNORED -> "Confuses divisor and result"
        MistakeKind.FRACTION_PARTS_CONFUSED -> "Fraction parts mixed up"
        MistakeKind.SIGN_CONFUSED -> "Mixes up < and >"
        MistakeKind.DECIMAL_PLACE -> "Decimal point in the wrong place"
        MistakeKind.PERCENT_CONFUSED -> "Percentages not understood"
        MistakeKind.POWER_CONFUSED -> "Multiplies instead of raising to a power"
        MistakeKind.UNIT_CONVERSION -> "Unit conversions"
        MistakeKind.AREA_PERIMETER_CONFUSED -> "Mixes up area and perimeter"
        MistakeKind.PLACE_VALUE -> "Place value (units, tens, hundreds)"
        MistakeKind.PATTERN_STEP -> "Misses the pattern rule"
        MistakeKind.SPELLING_RULE -> "Spelling rules"
        MistakeKind.WORD_MEANING -> "Word meanings"
        MistakeKind.GRAMMAR_RULE -> "Grammar rules"
        MistakeKind.READING_DETAIL -> "Reads quickly and does not go back to the text"
        MistakeKind.FACT_RECALL -> "Facts to review"
        MistakeKind.GUESSING -> "Probably guessing"
    }
    override fun mistakeTip(kind: MistakeKind) = when (kind) {
        MistakeKind.FORGOT_CARRY -> "Use coins: swap ten 1-cent coins for one 10-cent coin."
        MistakeKind.BORROWING_ERROR -> "Show that the top number is not just bigger digit minus smaller digit."
        MistakeKind.WRONG_OPERATION -> "Ask them to read the sign out loud before solving."
        MistakeKind.OFF_BY_ONE -> "Counting on fingers? Try a number line from 0 to 20."
        MistakeKind.MULTIPLICATION_TABLE -> "Sing one table a day in the car, or play times-table snap."
        MistakeKind.REMAINDER_IGNORED -> "Use real sharing: 12 sweets for 3 friends."
        MistakeKind.FRACTION_PARTS_CONFUSED -> "Cut a pizza or chocolate bar into equal parts together."
        MistakeKind.SIGN_CONFUSED -> "The crocodile's mouth always eats the bigger number."
        MistakeKind.DECIMAL_PLACE -> "Use money: 2.5 € is 2 euros and 50 cents. Line up the decimal points."
        MistakeKind.PERCENT_CONFUSED -> "25% means 25 out of every 100: practise with prices and discounts in shops."
        MistakeKind.POWER_CONFUSED -> "5² is 5 × 5, not 5 × 2: draw it as a square of dots."
        MistakeKind.UNIT_CONVERSION -> "Measure things at home with a tape measure, scales and a jug."
        MistakeKind.AREA_PERIMETER_CONFUSED -> "Perimeter is the fence around a field; area is the grass inside."
        MistakeKind.PLACE_VALUE -> "Build numbers with coins or blocks: tens, hundreds, thousands."
        MistakeKind.PATTERN_STEP -> "Ask: what changes each time? Say the pattern out loud."
        MistakeKind.SPELLING_RULE -> "Read together for 10 minutes; spot tricky words."
        MistakeKind.WORD_MEANING -> "Play \"say it another way\" with everyday words."
        MistakeKind.GRAMMAR_RULE -> "Read sentences aloud: does it sound right?"
        MistakeKind.READING_DETAIL -> "Read a story together and ask: who? where? why?"
        MistakeKind.FACT_RECALL -> "Watch a short documentary together on the topic."
        MistakeKind.GUESSING -> "Answers came very fast or at random: sit with them for one session."
    }
    override fun times(count: Int) = if (count == 1) "once" else "$count times"
    override fun level(rating: Double) = "Level ${formatLevel(rating)}"

    override val exercisesPerSession = "Questions per challenge"
    override val minutesPerCorrect = "Minutes per correct answer"
    override val maxGrowthBonus = "Maximum growth bonus (min)"
    override val dailyCap = "Daily limit (min)"
    override val passPercent = "Minimum score to unlock (%)"
    override val subjectsTitle = "Subjects"
    override val deviceLockTitle = "Lock this device"
    override fun deviceLockBody(mode: GateMode) = when (mode) {
        GateMode.SYSTEM_WIDE ->
            "While play time is locked, the apps you choose (games, TikTok, Instagram...) close and PlayKey comes back. " +
                "Calls, messages and the camera keep working. It needs the PlayKey accessibility service."
        GateMode.SCREEN_TIME ->
            "While play time is locked, iOS covers the apps and categories you choose (Games, Social, TikTok...) " +
                "with a PlayKey screen. It uses Apple Screen Time: first allow it, then choose what to block."
        GateMode.KIOSK_WINDOW ->
            "While play time is locked, PlayKey fills the screen and stays on top of other windows."
        GateMode.IN_APP ->
            "A web page cannot block other apps. To block games and social networks, " +
                "install PlayKey on the phone (Android or iPhone)."
    }
    override val deviceLockSwitch = "Enable device lock"
    override val chooseApps = "Choose what to block"
    override val chooseAppsTitle = "Apps to block"
    override val chooseAppsBody = "Ticked apps close while play time is locked. Games, social networks and video apps come ticked."
    override val suggestedApp = "Suggested"
    override fun appsBlocked(count: Int) = if (count == 1) "1 app is blocked" else "$count apps or categories are blocked"
    override val nothingBlocked = "You have not chosen what to block yet"
    override val save = "Save"
    override val grantPermission = "Open settings"
    override val permissionReady = "Permission granted"
    override val permissionMissing = "Permission needed"
    override val unlockFifteen = "Give 15 min"
    override val lockNow = "Lock now"
    override fun runningOn(platform: String) = "Running on $platform"

    override val reviewBadge = "Review"
    override val targetedBadge = "Fixing a mistake"
    override val lessonHeader = "Let's fix a mistake"
    override fun lessonPractice(count: Int) = "Now $count questions to practise it."
    override val lessonStart = "Got it! Let's practise"
    override val recoveredFeedback = "You've recovered a question you used to get wrong!"
    override fun fixedFeedback(mistake: String) = "Mistake fixed: $mistake!"
    override val reviewBonus = "Old mistakes recovered"
    override val fixBonus = "Mistake fixed"
    override fun fixInProgress(streak: Int, needed: Int) = "Practising: $streak of $needed right in a row"
    override fun fixedOn(day: Int, month: Int) = "Fixed on $day/$month"
    override val fixedTitle = "Mistakes fixed"
    override val fixedBody = "PlayKey explained these mistakes with a short lesson and checked they are gone."
    override fun reviewsPending(count: Int) =
        if (count == 1) "1 wrong answer waiting for review (after 1, 3 and 7 days)" else "$count wrong answers waiting for review (after 1, 3 and 7 days)"

    override fun levelOf(level: Int, max: Int) = "Level $level of $max"
    override val secondChanceBadge = "Second chance"
    override fun levelUpFeedback(level: Int) = "You reached level $level!"
    override val secondChanceWonFeedback = "Now you've got it!"
    override val willRetryFeedback = "At the end I'll give you a similar one to try again."
    override val mascotCheers = listOf("Great!", "You knew it!", "Superstar!", "Keep going!", "Well done!")
    override val mascotEncourage = listOf("So close! Look carefully.", "That's okay, that's how we learn.", "You'll get the next one!", "Mistakes help us learn.")
    override val mascotThinking = listOf("You can do it!", "Take your time.", "Let's go!", "Focus!")
    override fun homeBubble(locked: Boolean, streak: Int) = when {
        streak >= 2 -> "$streak days in a row! Shall we keep going?"
        locked -> "Shall we do a challenge to unlock your games?"
        else -> "Play time! Then another challenge, okay?"
    }

    override fun starsCount(stars: Int) = if (stars == 1) "1 star" else "$stars stars"
    override fun streakDays(days: Int) = if (days == 1) "1 day" else "$days days"
    override val mapTitle = "Your path"
    override val startHere = "Start here!"
    override val albumButton = "Stickers"
    override val avatarButton = "My buddy"
    override val switchChild = "Switch"
    override val levelUpsTitle = "You levelled up!"
    override fun levelUpLine(skill: Skill, level: Int) = "${skillName(skill)}: level $level of 5"
    override fun secondChancesLine(count: Int) =
        if (count == 1) "You got 1 second chance right: now you understand it!" else "You got $count second chances right: now you understand them!"
    override val perfectSession = "Perfect challenge, no mistakes!"
    override val newStickersTitle = "New stickers!"
    override val stickersTitle = "My sticker album"
    override fun stickersCount(owned: Int, total: Int) = "You have $owned of $total"
    override fun stickerName(sticker: Sticker) = when (sticker) {
        Sticker.FIRST_STEP -> "First step"
        Sticker.FIVE_CHALLENGES -> "5 challenges"
        Sticker.TWENTY_CHALLENGES -> "20 challenges"
        Sticker.PERFECT -> "Perfect"
        Sticker.FIVE_PERFECT -> "Five perfects"
        Sticker.STREAK_3 -> "3-day streak"
        Sticker.STREAK_7 -> "7-day streak"
        Sticker.STARS_25 -> "25 stars"
        Sticker.STARS_100 -> "100 stars"
        Sticker.STARS_250 -> "250 stars"
        Sticker.CLIMBER -> "Climber"
        Sticker.SUMMIT -> "Summit"
        Sticker.SECOND_CHANCE -> "Second chance"
        Sticker.COMEBACK -> "Comeback"
        Sticker.FIXER -> "Fixer"
        Sticker.EXPLORER -> "Explorer"
        Sticker.DAILY_1 -> "Daily challenge"
        Sticker.DAILY_3 -> "Three suns"
        Sticker.DAILY_7 -> "Golden week"
        Sticker.DAILY_15 -> "Fifteen days"
        Sticker.DAILY_30 -> "Daily legend"
    }
    override fun stickerHow(sticker: Sticker) = when (sticker) {
        Sticker.FIRST_STEP -> "Finish your first challenge"
        Sticker.FIVE_CHALLENGES -> "Finish 5 challenges"
        Sticker.TWENTY_CHALLENGES -> "Finish 20 challenges"
        Sticker.PERFECT -> "Finish a challenge with no mistakes"
        Sticker.FIVE_PERFECT -> "Finish 5 challenges with no mistakes"
        Sticker.STREAK_3 -> "Practise 3 days in a row"
        Sticker.STREAK_7 -> "Practise 7 days in a row"
        Sticker.STARS_25 -> "Collect 25 stars"
        Sticker.STARS_100 -> "Collect 100 stars"
        Sticker.STARS_250 -> "Collect 250 stars"
        Sticker.CLIMBER -> "Reach level 3 in a skill"
        Sticker.SUMMIT -> "Reach level 5 in a skill"
        Sticker.SECOND_CHANCE -> "Get a second chance right"
        Sticker.COMEBACK -> "Get an old mistake right in a review"
        Sticker.FIXER -> "Fix a repeated mistake"
        Sticker.EXPLORER -> "Do a challenge in every subject"
        Sticker.DAILY_1 -> "Exclusive: do your first daily challenge"
        Sticker.DAILY_3 -> "Exclusive: do 3 daily challenges"
        Sticker.DAILY_7 -> "Exclusive: do 7 daily challenges"
        Sticker.DAILY_15 -> "Exclusive: do 15 daily challenges"
        Sticker.DAILY_30 -> "Exclusive: do 30 daily challenges"
    }
    override val avatarTitle = "My buddy Bip"
    override val avatarBody = "Every correct answer is a star. More stars unlock colours and hats."
    override val colorsTitle = "Colours"
    override val skinsTitle = "Costumes"
    override fun skinName(skin: Skin) = when (skin) {
        Skin.CLASSIC -> "Classic"
        Skin.CAT -> "Kitten"
        Skin.PANDA -> "Panda"
        Skin.TIGER -> "Tiger"
        Skin.DINO -> "Dinosaur"
        Skin.UNICORN -> "Unicorn"
        Skin.ROBOT -> "Robot"
        Skin.SUPERHERO -> "Superhero"
        Skin.PIRATE -> "Pirate"
        Skin.NINJA -> "Ninja"
        Skin.ASTRONAUT -> "Astronaut"
    }
    override val hatsTitle = "Hats"
    override fun hatName(hat: Hat) = when (hat) {
        Hat.NONE -> "No hat"
        Hat.CAP -> "Cap"
        Hat.BOW -> "Bow"
        Hat.PARTY -> "Party hat"
        Hat.CROWN -> "Crown"
        Hat.WIZARD -> "Wizard hat"
    }
    override fun starsNeeded(stars: Int) = "Needs $stars"
    override val mascotName = "Bip, your buddy"

    override val whoPlays = "Who's playing?"
    override val addChild = "Add a child"
    override val childrenTitle = "Children"
    override val childrenBody = "Each child has their own school year, levels, stickers and play time."
    override val playingNow = "Playing now"
    override val removeChild = "Remove"
    override fun removeChildConfirm(name: String) = "Are you sure? All of $name's progress will be deleted."
    override val cancel = "Cancel"
    override val confirm = "Yes, remove"

    override val pinEnterTitle = "Parent area"
    override val pinEnterBody = "Enter your 4-digit PIN"
    override val pinCreateTitle = "Create a parent PIN"
    override val pinCreateBody = "Then only you can change the rules and give play time. Choose 4 digits."
    override val pinRepeat = "Repeat the PIN"
    override val pinMismatch = "The two PINs don't match. Start again."
    override fun pinWrong(triesLeft: Int) = if (triesLeft == 1) "Wrong PIN. 1 try left." else "Wrong PIN. $triesLeft tries left."
    override fun pinBlocked(seconds: Int) = "Too many tries. Wait $seconds s."
    override val pinSkip = "Not now"
    override val pinForgot = "Forgot the PIN?"
    override fun pinForgotQuestion(a: Int, b: Int) = "What is $a × $b?"
    override val pinForgotWrong = "That's not right."
    override val pinSectionTitle = "Parent PIN"
    override val pinOn = "The PIN is on: it is needed to come in here."
    override val pinOff = "No PIN: anyone can open this area."
    override val pinCreate = "Create PIN"
    override val pinChange = "Change PIN"
    override val pinRemove = "Remove PIN"

    override val weeklyTitle = "This week"
    override fun weeklyLines(summary: WeeklySummary): List<String> {
        if (summary.isEmpty) return listOf("No practice yet this week. One short challenge a day is enough!")
        val lines = mutableListOf<String>()
        val accuracy = summary.accuracy?.let { " with ${percent(it)}% right" }.orEmpty()
        lines += "${summary.sessions} ${if (summary.sessions == 1) "challenge" else "challenges"} and ${summary.answered} questions answered$accuracy."
        summary.accuracyChange?.let { change ->
            val points = percent(kotlin.math.abs(change))
            if (points >= 3) lines += if (change > 0) "$points points more accurate than last week." else "$points points less accurate than last week."
        }
        if (summary.climbed.isNotEmpty()) {
            lines += "Levelled up in " + summary.climbed.entries.joinToString(", ") { "${skillName(it.key)} (level ${it.value})" } + "."
        }
        summary.mostImproved?.let { lines += "Most improved: ${skillName(it)}." }
        summary.needsHelp?.let { lines += "Finds ${skillName(it).lowercase()} hard: practising together for a while would help." }
        if (summary.fixedThisWeek.isNotEmpty()) {
            lines += "Mistakes fixed: " + summary.fixedThisWeek.joinToString(", ") { mistakeName(it) } + "."
        }
        if (summary.stickersThisWeek > 0) lines += "Won ${summary.stickersThisWeek} ${if (summary.stickersThisWeek == 1) "sticker" else "stickers"}."
        if (summary.streakDays >= 2) lines += "${summary.streakDays} days in a row of practice."
        return lines
    }
    override fun trendWord(trend: Double?) = when {
        trend == null -> ""
        trend > 0.05 -> "going up"
        trend < -0.05 -> "going down"
        else -> "steady"
    }
    override val familyTab = "Family"

    override val appearanceTitle = "Look and accessibility"
    override val themeLabel = "Theme"
    override fun themeName(mode: ThemeMode) = when (mode) {
        ThemeMode.SYSTEM -> "Automatic"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
    }
    override val textSizeLabel = "Text size"
    override fun textSizeName(size: TextSize) = when (size) {
        TextSize.NORMAL -> "Normal"
        TextSize.LARGE -> "Large"
        TextSize.EXTRA_LARGE -> "Extra large"
    }
    override val colorBlindSwitch = "Colour-blind friendly colours"
    override val colorBlindBody = "Blue for right and orange for wrong, always with an icon, instead of green and red."
    override val soundsSwitch = "Sounds"
    override val vibrationSwitch = "Vibrate on tap"
    override val correctLabel = "Correct"
    override val wrongLabel = "Wrong"
    override fun subjectNodeDescription(subject: String, level: Int) = "$subject, level $level of 5. Tap to start the challenge."

    override val missionsTitle = "Today's missions"
    override fun missionText(mission: Mission) = when (mission.kind) {
        MissionKind.CHALLENGES -> if (mission.target == 1) "Finish 1 challenge" else "Finish ${mission.target} challenges"
        MissionKind.CORRECT -> "Get ${mission.target} answers right"
        MissionKind.RUN -> "Get ${mission.target} right in a row"
        MissionKind.SUBJECT -> "Do a ${subjectName(mission.subject ?: Subject.MATH)} challenge"
        MissionKind.PERFECT -> "Do a challenge with no mistakes"
    }
    override fun missionsHint(starsEach: Int, allDoneStars: Int) = "+$starsEach stars each. Do all three: +$allDoneStars and a ticket for Pairs."
    override val missionsAllDone = "Today's missions are done! New ones tomorrow."
    override val missionsDoneTitle = "Missions done!"
    override fun missionsStarsLine(stars: Int) = "+$stars extra stars"

    override val helpButton = "Help: remove two"
    override val helpedFeedback = "You got it with help. Next time try without it to level up."

    override val islandButton = "My island"
    override val islandTitle = "Bip's island"
    override val islandBody = "Every challenge you finish makes the island grow. Trying is what counts!"
    override fun islandNext(item: IslandItem, challengesLeft: Int) =
        "Next: ${islandItemName(item).lowercase()}. " + if (challengesLeft == 1) "1 challenge to go." else "$challengesLeft challenges to go."
    override val islandComplete = "You built the whole island!"
    override fun islandItemName(item: IslandItem) = when (item) {
        IslandItem.FLOWERS -> "Flowers"
        IslandItem.BUSH -> "Bush"
        IslandItem.PALM -> "Palm tree"
        IslandItem.TENT -> "Tent"
        IslandItem.FLAG -> "Flag"
        IslandItem.HOUSE -> "Little house"
        IslandItem.WINDMILL -> "Windmill"
        IslandItem.BOAT -> "Boat"
        IslandItem.LIGHTHOUSE -> "Lighthouse"
        IslandItem.RAINBOW -> "Rainbow"
        IslandItem.CASTLE -> "Castle"
        IslandItem.BALLOON -> "Balloon"
    }
    override val islandNewTitle = "Something new on your island!"
    override val memoryTitle = "Pairs"
    override val memoryBody = "Find the pairs in as few moves as you can. It trains your memory."
    override fun memoryTickets(tickets: Int) = if (tickets == 1) "You have 1 ticket" else "You have $tickets tickets"
    override val memoryPlay = "Play Pairs"
    override val memoryNoTickets = "Pass a challenge or do all 3 missions to win a ticket."
    override fun memoryMoves(moves: Int) = "Moves: $moves"
    override fun memoryBest(moves: Int) = "Your best: $moves moves"
    override fun memoryDone(moves: Int, best: Int) =
        if (moves <= best) "Done in $moves moves! That's your best." else "Done in $moves moves! Your best: $best."
    override val memoryCardDescription = "Face-down card"
    override fun ticketLine(tickets: Int) = if (tickets == 1) "+1 ticket for Pairs" else "+$tickets tickets for Pairs"

    override fun shieldCount(count: Int) = if (count == 1) "1 shield" else "$count shields"
    override val shieldExplained = "Every 5 days in a row you win a shield. If you can't play one day, the shield keeps your streak."
    override fun shieldsUsedLine(count: Int) = if (count == 1) "A shield kept your streak." else "$count shields kept your streak."
    override val shieldEarnedLine = "You won a shield for your streak!"

    override val goalsTitle = "My rewards"
    override fun goalProgress(progress: Int, total: Int) = "$progress of $total stars"
    override val goalReached = "Done! Ask your family for it."
    override fun goalReachedLine(title: String) = "You reached your reward: $title!"
    override val goalsParentTitle = "Family rewards"
    override val goalsParentBody = "Agree on a real reward together and how many stars it costs. Stars won from today count."
    override val goalNameLabel = "Reward (for example: a trip to the park)"
    override val goalStarsLabel = "Stars"
    override val goalAdd = "Add reward"
    override val goalGiven = "We gave it"
    override val goalDelete = "Remove"
    override fun goalsMax(max: Int) = "At most $max rewards at a time."

    override val bedtimeTitle = "Bedtime"
    override val bedtimeBody = "At that time play time ends, the device locks and Bip goes to sleep until the morning."
    override val bedtimeSwitch = "Turn on bedtime"
    override val bedtimeFrom = "From"
    override val bedtimeTo = "Until"
    override val sleepingTitle = "Bip is sleeping"
    override val goodNight = "Good night! See you tomorrow."
    override fun sleepingBody(endHour: Int) = "Time to rest. We'll play again tomorrow at ${hourLabel(endHour)}."
    override fun hourLabel(hour: Int) = "${hour.toString().padStart(2, '0')}:00"

    override val lightningTitle = "Lightning round"
    override val lightningBody = "How many sums can you get right in 60 seconds? It doesn't change your level: it trains speed."
    override val lightningStart = "Start!"
    override fun lightningBest(best: Int) = "Your record: $best"
    override fun lightningScore(score: Int) = "Right: $score"
    override val lightningTimeUp = "Time's up!"
    override fun lightningResult(score: Int, record: Boolean) =
        if (record) "New record! You got $score right." else "You got $score right. Keep training!"
    override fun lightningStars(stars: Int) = if (stars == 1) "+1 star" else "+$stars stars"
    override val lightningAgain = "Again"

    override val breatheTitle = "Breathe with Bip"
    override val breatheIn = "Breathe in slowly…"
    override val breatheOut = "And let it out gently…"
    override val breatheOffer = "Shall we take a breath together? Everything is easier when you're calm."
    override val breatheDone = "I'm ready"
    override fun breatheCount(index: Int, total: Int) = "Breath $index of $total"
    override val breatheButton = "Calm"
    override val breatheEnd = "Well done! Now your head is ready to think."

    override val diplomasTitle = "My diplomas"
    override val diplomasEmpty = "Reach level 5 in a skill to win your first diploma."
    override val diplomaNew = "New diploma!"
    override val diplomaHeading = "DIPLOMA"
    override val diplomaAwardedTo = "Awarded to"
    override fun diplomaFor(skill: String, grade: String) = "for mastering ${skill.lowercase()} at the top level of $grade"
    override fun dateLong(date: LocalDate) = listOf(
        "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December",
    )[date.month.ordinal] + " ${date.day}, ${date.year}"
    override val diplomaSigned = "Signed: Bip"
    override val diplomaOpen = "See diploma"

    override fun seasonLine(season: Season) = when (season) {
        Season.WINTER_HOLIDAYS -> "The island is dressed up for the holidays!"
        Season.AUTUMN -> "Autumn has come to the island!"
        Season.SPRING -> "Spring on the island: the butterflies are here!"
        Season.SUMMER -> "Summer on the island! Bip got the beach umbrella out."
        Season.NONE -> null
    }

    override val timeOnlyWhilePlaying = "Time only counts down while you play"
    override val timeAlmostOver = "Almost out of play time!"
    override val lockedNowTitle = "Locked!"
    override fun lockedNowBody(name: String) = "Done: play time is locked. $name needs to finish a challenge to play again."
    override val grantedTitle = "Done!"
    override fun grantedBody(name: String, minutes: Int) = "$name has $minutes more minutes of play time. They only count down while playing."
    override val gotIt = "Got it!"
    override val comingSoonTitle = "More subjects coming soon"
    override val comingSoonBody = "We are preparing new subjects so you can learn even more."
    override val comingSoonSubjects = listOf("English", "History", "Music", "Art", "Coding")
    override val comingSoonLanguagesTitle = "More languages coming soon"
    override val comingSoonLanguages = listOf("French", "German", "Italian", "Portuguese", "Catalan")
    override val tourTitles = listOf(
        "Learn and earn play time",
        "Bip is with you",
        "Parents decide",
        "Time looks after itself",
        "All set!",
    )
    override val tourBodies = listOf(
        "Every Maths, Language or Science challenge you finish gives you minutes to play your favourite games.",
        "Earn stars to get stickers, costumes for Bip and new things for your island.",
        "In the parent area, protected by a PIN, parents choose the minutes per challenge, the subjects and bedtime.",
        "When time runs out, the games the parents chose are locked. Time only goes down while you play, and we warn you when it is nearly over.",
        "Now let's create the child's profile and start the adventure.",
    )
    override val tourSkip = "Skip"
    override val tourDone = "Let's go!"
    override val otherPhoneCopy = "Copy progress"
    override val demoButton = "Watch a 1-minute demo"
    override val demoLabel = "DEMO · PlayKey plays by itself"
    override val demoExit = "Exit"
    override val demoCaptions = listOf(
        "Bip says hello. The child sees their play time, the challenge of the day, missions and the boss of the week.",
        "Challenges matched to their school year: three right in a row climb a level. Confetti!",
        "On a mistake, the mistake detective finds out why, gives a tip and a second chance.",
        "Every challenge passed is a step on Bip's adventure: forest, beach, mountains… all the way to space.",
        "Stars unlock colours, hats, costumes and accessories for Bip.",
        "Bronze to diamond medals, stickers, and diplomas for mastering a topic.",
        "Bip's island grows with every challenge and follows the seasons.",
        "Parents see the weekly report, the activity and what is hard, behind a PIN.",
        "And it all works offline on Android, iPhone, desktop and the web. That's PlayKey!",
    )
    override val otherPhoneTitle = "See the progress on another phone"
    override fun otherPhoneBody(name: String) = "Send $name's progress to another adult's phone (WhatsApp, email...). There, in this same card, they paste it and see the weekly report. No accounts or internet: to bring it up to date, send it again."
    override val otherPhoneShare = "Send progress"
    override val followTitle = "Paste progress you received"
    override val followHint = "Paste the line starting with PLAYKEY-PROGRESS"
    override val followButton = "See their progress"
    override fun followDone(name: String) = "Done: $name's progress is in the Progress tab."
    override fun followedFrom(name: String, days: Int) = "$name, from another phone · " + when (days) {
        0 -> "sent today"
        1 -> "sent yesterday"
        else -> "sent $days days ago"
    }
    override val unfollow = "Remove"
    override val widgetMinutes = "min of play"
    override val widgetLocked = "Locked: do a challenge"
    override val widgetDailyDone = "Challenge of the day: done!"
    override fun widgetDaily(subject: String) = "Challenge of the day: $subject"
    override val highContrastSwitch = "High contrast"
    override val reduceMotionSwitch = "Less motion"
    override val reduceMotionBody = "No confetti, bouncing or sliding, for children who find motion distracting or dizzying."
    override val schoolBubble = "Time to learn at school!"
    override val schoolTitle = "School time"
    override fun schoolBody(endHour: Int) = "No playing or earning play time right now. See you at $endHour:00."
    override val schoolTimeTitle = "School hours"
    override val schoolTimeBody = "During these hours play time can be neither used nor earned, and challenges wait."
    override val schoolTimeSwitch = "Turn on school hours"
    override fun weekdayShort(isoDay: Int) = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")[(isoDay - 1).coerceIn(0, 6)]
    override val guardiansTitle = "Other adults"
    override val guardiansBody = "Grandparents, carers or the other parent can have their own PIN. The activity list shows who gave time or locked."
    override val guardianNameLabel = "Name (for example, Grandma)"
    override val guardianPinLabel = "Their 4-digit PIN"
    override val guardianAdd = "Add adult"
    override val guardianError = "Another adult already uses that PIN, or something is missing."
    override fun guardianSignedIn(name: String) = "Signed in as $name"
    override val mainAdult = "Main adult"
    override val typeAnswersSwitch = "Answer by typing"
    override fun typeAnswersBody(dictation: Boolean) = "Sums are typed on the keypad instead of picked from options, so answers cannot be found by ruling options out" +
        if (dictation) ". In spelling, the voice says a word and the child writes it." else "."
    override val listenAgain = "Listen again"
    override val typeWord = "Type here"
    override val adventureButton = "Adventure"
    override val adventureTitle = "Bip's adventure"
    override fun adventureBody(zone: String) = "Every challenge you pass is one more step. You are now in: $zone."
    override fun adventureProgress(steps: Int, total: Int) = "$steps of $total squares"
    override val adventureFinished = "You walked the whole map! What an explorer."
    override fun adventureLocked(missing: Int) = if (missing == 1) "1 challenge to go" else "$missing challenges to go"
    override fun adventureNewZone(zone: String) = "A new zone on your adventure: $zone!"
    override fun zoneName(zone: dev.playkey.engine.Zone) = when (zone) {
        dev.playkey.engine.Zone.FOREST -> "The forest"
        dev.playkey.engine.Zone.BEACH -> "The beach"
        dev.playkey.engine.Zone.MOUNTAIN -> "The mountains"
        dev.playkey.engine.Zone.DESERT -> "The desert"
        dev.playkey.engine.Zone.VOLCANO -> "The volcano"
        dev.playkey.engine.Zone.SPACE -> "Outer space"
    }
    override val bossTitle = "The boss of the week!"
    override fun bossBody(questions: Int) = "It comes back with the $questions questions you missed this week. Can you beat it?"
    override fun bossReward(stars: Int) = "Beat it for $stars extra stars"
    override val bossGo = "Fight the boss!"
    override val bossBeatenTitle = "You beat the boss!"
    override fun bossBeatenLine(stars: Int) = "This week's mistakes are fixed. +$stars stars"
    override val accessoriesTitle = "Accessories"
    override fun accessoryName(accessory: dev.playkey.model.Accessory) = when (accessory) {
        dev.playkey.model.Accessory.NONE -> "None"
        dev.playkey.model.Accessory.GLASSES -> "Glasses"
        dev.playkey.model.Accessory.BOWTIE -> "Bow tie"
        dev.playkey.model.Accessory.SCARF -> "Scarf"
        dev.playkey.model.Accessory.SUNGLASSES -> "Sunglasses"
        dev.playkey.model.Accessory.HEADPHONES -> "Headphones"
    }
    override val goalWantIt = "I want it!"
    override val goalRequested = "Asked! Your family knows."
    override fun goalRequestedParent(name: String) = "$name asked for it"
    override fun notifyRewardTitle(name: String, title: String) = "$name asked for a reward: $title"
    override val notifyRewardBody = "They earned it with their stars. Mark it as given in the parent area."
    override val goalIdeasTitle = "Ideas"
    override val goalIdeas = listOf("A trip to the park" to 20, "Choose dinner" to 40, "Family movie" to 60, "Board game night" to 60, "A special day out" to 150)
    override val rewardsHistoryTitle = "Rewards already given"
    override fun rewardGivenLine(title: String, stars: Int) = "$title ($stars stars)"
    override val groupLimitsTitle = "Daily limit per kind of app"
    override val groupLimitsBody = "Even with play time earned, each kind of app has a daily maximum. 0 = no limit."
    override fun groupName(group: dev.playkey.model.AppGroup) = when (group) {
        dev.playkey.model.AppGroup.GAMES -> "Games"
        dev.playkey.model.AppGroup.VIDEO -> "Videos"
        dev.playkey.model.AppGroup.SOCIAL -> "Social networks"
    }
    override fun groupLimitLabel(group: dev.playkey.model.AppGroup, minutes: Int, usedToday: Int) =
        "${groupName(group)} (today: $usedToday min)"
    override fun limitReachedTitle(group: dev.playkey.model.AppGroup) = when (group) {
        dev.playkey.model.AppGroup.GAMES -> "No more games today"
        dev.playkey.model.AppGroup.VIDEO -> "No more videos today"
        dev.playkey.model.AppGroup.SOCIAL -> "No more social apps today"
    }
    override fun limitReachedBody(group: dev.playkey.model.AppGroup, minutes: Int) =
        "You have used your $minutes min of ${groupName(group).lowercase()} for today. Spend your time on something else or come back tomorrow."
    override val notifyTitle = "Notifications for parents"
    override fun notifyBody(name: String) = "Get a notification on this device when ${name.ifBlank { "your child" }} earns play time or runs out of it."
    override val notifySwitch = "Notify me"
    override val notifyPermission = "Allow notifications"
    override val notifyPermissionMissing = "Notification permission missing"
    override fun notifyEarnedTitle(name: String, minutes: Int) = "$name earned $minutes min of play"
    override fun notifyEarnedBody(subject: String, correct: Int, answered: Int) = "Finished a $subject challenge with $correct of $answered right."
    override fun notifyTimeUpTitle(name: String) = "$name's play time is over"
    override val notifyTimeUpBody = "Games are locked until the next challenge."
    override val activityTitle = "Recent activity"
    override val activityEmpty = "No activity yet."
    override fun activityLine(kind: dev.playkey.model.ActivityKind, minutes: Int) = when (kind) {
        dev.playkey.model.ActivityKind.EARNED -> "Earned $minutes min with a challenge"
        dev.playkey.model.ActivityKind.GIVEN -> "You gave $minutes min"
        dev.playkey.model.ActivityKind.LOCKED -> "You locked play time"
        dev.playkey.model.ActivityKind.TIME_UP -> "Play time ran out"
    }
    override val today = "Today"
    override val backupTitle = "Offline and backup"
    override val offlineNote = "PlayKey works without internet: everything is kept only on this device and never sent to a server."
    override val backupBody = "To change phone or reinstall without losing stars, costumes or progress, make a backup and keep it, for example in a note or an email to yourself."
    override val backupCopy = "Copy the backup"
    override val backupShare = "Share the backup"
    override val backupCopied = "Copied. Paste it into a note or an email to keep it."
    override val restoreTitle = "Restore a backup"
    override val restoreHint = "Paste the backup here (it starts with PLAYKEY-BACKUP)"
    override val restoreButton = "Restore"
    override val restoreConfirm = "Everything on this device (children, progress and settings) will be replaced by the backup. Continue?"
    override val restoreDone = "Backup restored!"
    override val restoreInvalid = "That backup is not valid. Check you pasted all of it."
    override val parentTourTitles = listOf(
        "Progress",
        "How much time is earned",
        "Block games and apps",
        "Bedtime",
        "Family",
        "Ideas",
    )
    override val parentTourBodies = listOf(
        "Here is the weekly report: challenges, correct answers, what improved and what is hard. You can email it.",
        "In Settings you choose the minutes per correct answer, the most minutes a day and the subjects to practise.",
        "In \"Lock this device\" turn blocking on, grant the permission and tap \"Choose what to block\" to tick the games and apps.",
        "Further down you can set night hours: while they last, PlayKey does not allow play.",
        "Add more children, change the PIN and let Bip read the questions aloud.",
        "Tell us what you would improve. We read every suggestion.",
    )
    override fun parentTourLabel(step: Int, total: Int) = "GUIDE · $step OF $total"
    override val parentTourAgain = "Show the parent area guide again"
    override fun pinForgotBody(questions: Int) = "To check you are an adult, solve $questions multiplications in a row. A wrong answer starts again with new ones."
    override fun pinForgotStep(step: Int, total: Int) = "Multiplication $step of $total"
    override val pinResetTitle = "PIN cleared: create a new one"
    override val pinResetBody = "The children's progress is untouched. Choose 4 new digits you will remember."
    override val medalsTitle = "Medals"
    override val medalsBody = "Bronze, silver, gold and diamond: the more you practise, the better the medal."
    override fun medalName(kind: dev.playkey.engine.MedalKind) = when (kind) {
        dev.playkey.engine.MedalKind.STREAK -> "Keep going"
        dev.playkey.engine.MedalKind.CHALLENGES -> "Challenges"
        dev.playkey.engine.MedalKind.STARS -> "Stars"
        dev.playkey.engine.MedalKind.MASTERY -> "Mastery"
        dev.playkey.engine.MedalKind.PERFECT -> "Perfect"
        dev.playkey.engine.MedalKind.DAILY -> "Daily challenge"
    }
    override fun tierName(tier: Int) = when (tier) {
        0 -> "No medal yet"
        1 -> "Bronze"
        2 -> "Silver"
        3 -> "Gold"
        else -> "Diamond"
    }
    override fun medalGoal(kind: dev.playkey.engine.MedalKind, value: Int, goal: Int) = when (kind) {
        dev.playkey.engine.MedalKind.STREAK -> "$value of $goal days in a row"
        dev.playkey.engine.MedalKind.CHALLENGES -> "$value of $goal challenges"
        dev.playkey.engine.MedalKind.STARS -> "$value of $goal stars"
        dev.playkey.engine.MedalKind.MASTERY -> "$value of $goal topics mastered"
        dev.playkey.engine.MedalKind.PERFECT -> "$value of $goal perfect challenges"
        dev.playkey.engine.MedalKind.DAILY -> "$value of $goal daily challenges"
    }
    override fun newMedalLine(kind: dev.playkey.engine.MedalKind, tier: Int) = "New ${tierName(tier).lowercase()} medal: ${medalName(kind)}!"
    override val dailyTitle = "Challenge of the day"
    override fun dailyBody(subject: String) = "Today it's $subject. The same challenge for the whole family."
    override fun dailyReward(stars: Int) = "Prize: +$stars stars and exclusive stickers"
    override val dailyGo = "Let's do it!"
    override val dailyDone = "Done! A new challenge comes tomorrow."
    override val dailyDoneTitle = "Challenge of the day complete!"
    override fun dailyDoneLine(stars: Int) = "+$stars extra stars"
    override val readAloudButton = "Hear the question"
    override val readAloudSwitch = "Read questions aloud"
    override val readAloudBody = "Bip reads each question as soon as it appears. The speaker button always reads it again."
    override val weeklyReportTitle = "Weekly report"
    override fun weeklyHeadline(name: String, sessions: Int) = when (sessions) {
        0 -> "$name has not practised yet this week"
        1 -> "This week $name did 1 challenge"
        else -> "This week $name did $sessions challenges"
    }
    override val weeklyPeriod = "Last 7 days"
    override val statChallenges = "challenges"
    override val statQuestions = "questions"
    override val statAccuracy = "correct"
    override val statStreak = "days in a row"
    override fun weeklyVsLast(points: Int): String {
        val n = kotlin.math.abs(points)
        val unit = if (n == 1) "point" else "points"
        return if (points >= 0) "Accuracy up $n $unit on last week" else "Accuracy down $n $unit on last week"
    }
    override val weeklyImproved = "Improved in"
    override val weeklyStruggles = "Finds it hard"
    override val weeklyStrugglesTip = "Practise it together for a bit: 5 minutes a day makes a difference."
    override val weeklyFixed = "Mistakes no longer made"
    override fun weeklyStickers(count: Int) = if (count == 1) "Won 1 sticker" else "Won $count stickers"
    override val weeklyEmptyTip = "A short challenge a day is enough to keep moving."
    override val weeklyShare = "Email the report"
    override val blockedTitle = "Hold on! ⏰"
    override fun blockedBody(app: String) = "Play time for $app is over. Let's get to work! Do a challenge with Bip and earn more minutes 💪"
    override val blockedGo = "Start a challenge!"
    override val blockedLater = "Later"
    override fun lowTimeTitle(left: String) = "⏰ Only $left of play time left!"
    override val lowTimeBody = "Start wrapping up: PlayKey will come back soon."
    override val twoMinutesLeft = "2 minutes"
    override val thirtySecondsLeft = "30 seconds"

    override val suggestionsTab = "Ideas"
    override val suggestionsTitle = "What can we improve?"
    override val suggestionsBody = "Tell us what you would like PlayKey to have, what does not work well, or which subject you miss. We read every suggestion."
    override fun suggestionKind(kind: SuggestionKind) = when (kind) {
        SuggestionKind.IDEA -> "New idea"
        SuggestionKind.PROBLEM -> "Something is wrong"
        SuggestionKind.QUESTIONS -> "Questions and topics"
        SuggestionKind.OTHER -> "Something else"
    }
    override val suggestionHint = "Write your suggestion here"
    override val suggestionSend = "Send suggestion"
    override val suggestionThanks = "Thank you! Your suggestion is saved and your email app is open so you can send it to us."
    override val suggestionsSent = "Your suggestions"
    override fun suggestionSubject(kind: SuggestionKind) = "PlayKey suggestion: ${suggestionKind(kind)}"
}
