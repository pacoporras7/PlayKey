package dev.playkey.engine

import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppData
import dev.playkey.model.Attempt
import dev.playkey.model.Difficulty
import dev.playkey.model.Exercise
import dev.playkey.model.FamilyGoal
import dev.playkey.model.LevelUp
import dev.playkey.model.MistakeFix
import dev.playkey.model.MistakeKind
import dev.playkey.model.SessionRecord
import dev.playkey.model.Skill
import dev.playkey.model.Subject
import kotlin.random.Random

/** Where the current question comes from. */
enum class QuestionSource {
    /** A new adaptive question. */
    NEW,

    /** A question the child got wrong on an earlier day ([SpacedReview]). */
    REVIEW,

    /** A question built to practise the mistake being fixed ([MistakeCoach]). */
    TARGETED,

    /** Like a question failed earlier in this session, with different numbers, to check it is understood. */
    SECOND_CHANCE,
}

/** A failed question to try again at the end of the session: same skill and difficulty, new numbers. */
data class Retry(val skill: Skill, val difficulty: Int, val failedKey: String)

/** Snapshot of a practice session in progress. Immutable, so the UI can simply render it. */
data class PracticeState(
    val subject: Subject,
    val index: Int,
    val total: Int,
    val exercise: Exercise,
    val correctCount: Int,
    val ratingBefore: Double,
    val questionShownAt: Long,
    val shownPrompts: Set<String>,
    val feedback: Feedback? = null,
    val source: QuestionSource = QuestionSource.NEW,
    val reviewId: Long? = null,
    /** Review ids still to ask in this session. */
    val reviewQueue: List<Long> = emptyList(),
    /** The mistake this session is working on, if any. */
    val fix: MistakeFix? = null,
    /** Targeted questions still to come after the current one. */
    val targetedLeft: Int = 0,
    /** True while the lesson for [fix] is shown, before the first targeted question. */
    val showLesson: Boolean = false,
    val recoveredReviews: Int = 0,
    val fixedMistake: MistakeKind? = null,
    /** Second chances still to ask at the end of the session. */
    val retryQueue: List<Retry> = emptyList(),
    val retriesAdded: Int = 0,
    val secondChancesWon: Int = 0,
    /** Steps climbed on the difficulty ladder during this session. */
    val levelUps: List<LevelUp> = emptyList(),
    /**
     * The two skills this session concentrates on. New questions alternate between them,
     * so a child who keeps getting them right climbs a step within the same session.
     */
    val focus: List<Skill> = emptyList(),
    /** This session is the challenge of the day. */
    val daily: Boolean = false,
    /** Wrong options taken away by the help button for the current question. */
    val hidden: Set<String> = emptySet(),
    /** The help button was used for the current question. */
    val helped: Boolean = false,
    /** Wrong answers in a row in this session: after two, Bip offers a breathing break. */
    val missStreak: Int = 0,
    /** This session is the weekly boss: only last week's wrong answers. */
    val boss: Boolean = false,
) {
    /** Help can take two wrong options away from a multiple-choice question with at least three options. */
    val canUseHelp: Boolean
        get() = !helped && feedback == null && !showLesson &&
            (exercise.format as? AnswerFormat.MultipleChoice)?.options?.size?.let { it >= 3 } == true

    val isLast: Boolean get() = index + 1 >= total
}

data class Feedback(
    val correct: Boolean,
    val given: String,
    val mistake: MistakeKind?,
    /** The question was an old mistake and is now recovered for good. */
    val recovered: Boolean = false,
    /** This answer completed the fix of a repeated mistake. */
    val fixedMistake: MistakeKind? = null,
    /** The new ladder step, when this answer climbed one. */
    val levelUp: Int? = null,
    /** A second chance answered correctly: the child understood the earlier mistake. */
    val secondChanceWon: Boolean = false,
    /** A similar question will come back at the end of the session. */
    val willRetry: Boolean = false,
    /** The answer was found with help, so it does not count for climbing the ladder. */
    val helped: Boolean = false,
)

/** Result of a finished session. */
data class SessionOutcome(
    val subject: Subject,
    val answered: Int,
    val correct: Int,
    val ratingBefore: Double,
    val ratingAfter: Double,
    val reward: Reward,
    val unlockedUntilMillis: Long,
    val recoveredReviews: Int = 0,
    val fixedMistake: MistakeKind? = null,
    val levelUps: List<LevelUp> = emptyList(),
    val secondChancesWon: Int = 0,
    /** Stickers won by this session. */
    val newStickers: List<Sticker> = emptyList(),
    val perfect: Boolean = false,
    val missions: MissionReward? = null,
    /** New things that appeared on Bip's island. */
    val islandItems: List<IslandItem> = emptyList(),
    /** A memory-game ticket was won (passed challenge or all missions done). */
    val tickets: Int = 0,
    val shieldsUsed: Int = 0,
    val shieldEarned: Boolean = false,
    val goalsReached: List<FamilyGoal> = emptyList(),
    /** This session finished today's challenge of the day. */
    val dailyChallenge: Boolean = false,
    /** Medals that went up a tier, with the new tier. */
    val newMedals: List<Pair<MedalKind, Int>> = emptyList(),
    /** The zone of the adventure map this session opened. */
    val newZone: Zone? = null,
    /** This session beat the weekly boss. */
    val bossBeaten: Boolean = false,
)

/**
 * Runs a practice session: picks adaptive exercises, records answers and pays out play time.
 * Pure logic: every function takes the current [AppData] and returns the new one.
 *
 * A session is built in this order:
 * 1. if the child has a repeated mistake in this subject, a short lesson and targeted questions;
 * 2. old wrong answers that are due for review;
 * 3. new questions on the child's step of the difficulty ladder, alternating between two focus skills;
 * 4. a second chance for each question failed in this session, at the end.
 */
class PracticeCoordinator(
    private val engine: AdaptiveEngine = AdaptiveEngine(),
    private val factory: ExerciseGenerator = ExerciseFactory(),
    private val rewards: RewardCalculator = RewardCalculator(),
    private val insights: InsightsAnalyzer = InsightsAnalyzer(),
    private val random: Random = Random.Default,
) {

    fun start(data: AppData, subject: Subject, nowMillis: Long): PracticeState {
        val grade = data.gradeOrDefault()
        val total = data.settings.exercisesPerSession
        val fix = MistakeCoach.mistakeToFix(data, subject, grade, nowMillis)
        val targeted = if (fix != null) minOf(MistakeCoach.TARGETED_QUESTIONS, total - 1) else 0
        val reviewSlots = minOf(SpacedReview.MAX_PER_SESSION, total - targeted - 1).coerceAtLeast(0)
        val reviews = SpacedReview.due(data, subject, grade, nowMillis).take(reviewSlots).map { it.id }

        val initial = PracticeState(
            subject = subject,
            index = -1,
            total = total,
            exercise = PLACEHOLDER,
            correctCount = 0,
            ratingBefore = engine.subjectRating(subject, grade, data),
            questionShownAt = nowMillis,
            shownPrompts = emptySet(),
            reviewQueue = reviews,
            fix = fix,
            targetedLeft = targeted,
            showLesson = fix != null,
            focus = focusSkills(data, subject),
        )
        return advance(initial, data, nowMillis).copy(index = 0)
    }

    /** The weekly boss: the wrong answers of the last week, one after another, with no new questions. */
    fun startBoss(data: AppData, nowMillis: Long): PracticeState? {
        val items = WeeklyBoss.questions(data, nowMillis)
        if (items.size < WeeklyBoss.MIN_QUESTIONS) return null
        val subject = WeeklyBoss.subject(items)
        val initial = PracticeState(
            subject = subject,
            index = -1,
            total = items.size,
            exercise = PLACEHOLDER,
            correctCount = 0,
            ratingBefore = engine.subjectRating(subject, data.gradeOrDefault(), data),
            questionShownAt = nowMillis,
            shownPrompts = emptySet(),
            reviewQueue = items.map { it.id },
            focus = focusSkills(data, subject),
            boss = true,
        )
        return advance(initial, data, nowMillis).copy(index = 0)
    }

    /** Takes wrong options away so only one wrong option and the right one are left. */
    fun useHelp(state: PracticeState): PracticeState {
        if (!state.canUseHelp) return state
        val options = (state.exercise.format as AnswerFormat.MultipleChoice).options
        val wrong = options.filterNot { state.exercise.isCorrect(it) }
        return state.copy(hidden = wrong.shuffled(random).take(wrong.size - 1).toSet(), helped = true)
    }

    /** Closes the lesson and shows the first targeted question. */
    fun dismissLesson(state: PracticeState, nowMillis: Long): PracticeState =
        state.copy(showLesson = false, questionShownAt = nowMillis)

    fun submit(state: PracticeState, data: AppData, given: String, nowMillis: Long): Pair<PracticeState, AppData> {
        if (state.feedback != null || state.showLesson) return state to data
        val exercise = state.exercise
        val grade = data.gradeOrDefault()
        val correct = exercise.isCorrect(given)
        val mistake = if (correct) null else exercise.mistakeHints[given.trim()] ?: MistakeKind.GUESSING
        val attempt = Attempt(
            skill = exercise.skill,
            difficulty = exercise.difficulty,
            correct = correct,
            timestampMillis = nowMillis,
            responseMillis = nowMillis - state.questionShownAt,
            mistake = mistake,
        )
        val previousSkill = data.skillState(exercise.skill)
        val updatedSkill = engine.update(previousSkill, exercise.difficulty, correct, state.helped)
        val levelUp = if (updatedSkill.level > previousSkill.level) LevelUp(exercise.skill, updatedSkill.level, nowMillis) else null
        val secondChanceWon = correct && state.source == QuestionSource.SECOND_CHANCE
        var newData = data.copy(
            skills = data.skills + (exercise.skill to updatedSkill),
            attempts = (data.attempts + attempt).takeLast(AppData.MAX_ATTEMPTS),
            levelUps = (data.levelUps + listOfNotNull(levelUp)).takeLast(AppData.MAX_LEVEL_UPS),
            recentQuestions = (data.recentQuestions - exercise.key + exercise.key).takeLast(AppData.MAX_RECENT_QUESTIONS),
            stats = data.stats.copy(
                totalCorrect = data.stats.totalCorrect + if (correct) 1 else 0,
                secondChancesWon = data.stats.secondChancesWon + if (secondChanceWon) 1 else 0,
            ),
        )

        var recovered = false
        if (state.source == QuestionSource.REVIEW && state.reviewId != null) {
            val (afterReview, isRecovered) = SpacedReview.answer(newData, state.reviewId, correct, nowMillis)
            newData = afterReview
            recovered = isRecovered
            if (recovered) newData = newData.copy(stats = newData.stats.copy(recoveredReviews = newData.stats.recoveredReviews + 1))
        } else if (!correct) {
            newData = SpacedReview.schedule(newData, exercise, grade, nowMillis)
        }

        var fix = state.fix
        var justFixed: MistakeKind? = null
        if (state.source == QuestionSource.TARGETED && fix != null) {
            val (updatedFix, fixedNow) = MistakeCoach.record(fix, correct, nowMillis)
            fix = updatedFix
            newData = MistakeCoach.save(newData, updatedFix)
            if (fixedNow) justFixed = updatedFix.kind
        }

        val retry = !correct && !state.boss && state.source != QuestionSource.SECOND_CHANCE && state.retriesAdded < MAX_RETRIES
        val newState = state.copy(
            correctCount = state.correctCount + if (correct) 1 else 0,
            feedback = Feedback(correct, given, mistake, recovered, justFixed, levelUp?.level, secondChanceWon, retry, state.helped),
            fix = fix,
            recoveredReviews = state.recoveredReviews + if (recovered) 1 else 0,
            fixedMistake = justFixed ?: state.fixedMistake,
            total = state.total + if (retry) 1 else 0,
            retryQueue = if (retry) state.retryQueue + Retry(exercise.skill, exercise.difficulty, exercise.key) else state.retryQueue,
            retriesAdded = state.retriesAdded + if (retry) 1 else 0,
            secondChancesWon = state.secondChancesWon + if (secondChanceWon) 1 else 0,
            levelUps = state.levelUps + listOfNotNull(levelUp),
            missStreak = if (correct) 0 else state.missStreak + 1,
        )
        if (levelUp != null && levelUp.level >= Difficulty.MAX) {
            newData = Diplomas.award(newData, exercise.skill, nowMillis)
        }
        return newState to newData
    }

    fun next(state: PracticeState, data: AppData, nowMillis: Long): PracticeState = advance(state, data, nowMillis)

    fun finish(state: PracticeState, data: AppData, nowMillis: Long): Pair<SessionOutcome, AppData> {
        val grade = data.gradeOrDefault()
        val answered = state.index + if (state.feedback != null) 1 else 0
        val ratingAfter = engine.subjectRating(state.subject, grade, data)
        val sessionStart = nowMillis - 1
        val baselineData = data.copy(attempts = data.attempts.dropLast(answered))
        val bonus = state.recoveredReviews * SpacedReview.RECOVERY_BONUS_MINUTES +
            if (state.fixedMistake != null) MistakeCoach.FIX_BONUS_MINUTES else 0
        val reward = rewards.calculate(
            RewardInput(
                settings = data.settings,
                answered = answered,
                correct = state.correctCount,
                ratingBefore = state.ratingBefore,
                ratingAfter = ratingAfter,
                baselineAccuracy = insights.baselineAccuracy(baselineData, state.subject, sessionStart),
                minutesAlreadyToday = insights.minutesEarnedOn(data, insights.dayOf(nowMillis)),
                bonusMinutes = bonus,
            ),
        )
        val unlockedUntil = if (reward.grantedMinutes > 0) {
            maxOf(nowMillis, data.unlockedUntilMillis) + reward.grantedMinutes * MINUTE_MILLIS
        } else {
            data.unlockedUntilMillis
        }
        val record = SessionRecord(
            subject = state.subject,
            timestampMillis = nowMillis,
            answered = answered,
            correct = state.correctCount,
            ratingBefore = state.ratingBefore,
            ratingAfter = ratingAfter,
            minutesEarned = reward.grantedMinutes,
            passed = reward.passed,
        )
        val outcome = SessionOutcome(
            subject = state.subject,
            answered = answered,
            correct = state.correctCount,
            ratingBefore = state.ratingBefore,
            ratingAfter = ratingAfter,
            reward = reward,
            unlockedUntilMillis = unlockedUntil,
            recoveredReviews = state.recoveredReviews,
            fixedMistake = state.fixedMistake,
        )
        val perfect = answered >= MIN_PERFECT && state.correctCount == answered
        val recorded = data.copy(
            sessions = (data.sessions + record).takeLast(AppData.MAX_SESSIONS),
            unlockedUntilMillis = unlockedUntil,
        )
        val (shielded, shieldsUsed, shieldEarned) = StreakShields.settle(recorded, nowMillis, insights)
        val withSession = shielded.copy(
            stats = shielded.stats.copy(
                perfectSessions = shielded.stats.perfectSessions + if (perfect) 1 else 0,
                bestStreakDays = maxOf(shielded.stats.bestStreakDays, insights.streakDays(shielded, nowMillis)),
            ),
        )
        val (withMissions, missions) = DailyMissions.claim(withSession, nowMillis, insights)
        val withTicket = if (reward.passed) Island.addTicket(withMissions) else withMissions
        val (withGoals, goalsReached) = FamilyGoals.markReached(withTicket, nowMillis)
        val (withDaily, dailyDone) = if (state.daily) DailyChallenge.complete(withGoals, reward.passed, nowMillis, insights) else withGoals to false
        val (withBoss, bossBeaten) = if (state.boss) WeeklyBoss.complete(withDaily, reward.passed, nowMillis, insights) else withDaily to false
        val (withAdventure, newZone) = Adventure.advance(withBoss, reward.passed)
        val newStickers = Stickers.newlyWon(withAdventure)
        val newData = withAdventure.copy(stickers = withAdventure.stickers + newStickers.associate { it.name to nowMillis })
        return outcome.copy(
            levelUps = state.levelUps,
            secondChancesWon = state.secondChancesWon,
            newStickers = newStickers,
            perfect = perfect,
            missions = missions.takeIf { it.completed.isNotEmpty() },
            islandItems = Island.newItems(data, newData),
            tickets = newData.island.tickets - data.island.tickets,
            shieldsUsed = shieldsUsed,
            shieldEarned = shieldEarned,
            goalsReached = goalsReached,
            dailyChallenge = dailyDone,
            newMedals = Medals.newlyWon(data, newData),
            newZone = newZone,
            bossBeaten = bossBeaten,
        ) to newData
    }

    /** Moves to the next question: targeted first, then due reviews, then new questions. */
    private fun advance(state: PracticeState, data: AppData, nowMillis: Long): PracticeState {
        val fix = state.fix
        val base = state.copy(index = state.index + 1, feedback = null, questionShownAt = nowMillis, hidden = emptySet(), helped = false)

        // The last questions of the session are the second chances.
        val remaining = state.total - (state.index + 1)
        if (state.retryQueue.isNotEmpty() && remaining <= state.retryQueue.size) {
            val retry = state.retryQueue.first()
            val exercise = retryExercise(data, retry, state.shownPrompts)
            return base.copy(
                exercise = exercise,
                source = QuestionSource.SECOND_CHANCE,
                reviewId = null,
                retryQueue = state.retryQueue.drop(1),
                targetedLeft = 0,
                shownPrompts = state.shownPrompts + exercise.key,
            )
        }

        if (fix != null && !fix.isFixed && state.targetedLeft > 0) {
            val exercise = targetedExercise(data, fix, state.shownPrompts)
            return base.copy(
                exercise = exercise,
                source = QuestionSource.TARGETED,
                reviewId = null,
                targetedLeft = state.targetedLeft - 1,
                shownPrompts = state.shownPrompts + exercise.key,
            )
        }

        val queue = state.reviewQueue.toMutableList()
        while (queue.isNotEmpty()) {
            val id = queue.removeAt(0)
            val item = data.reviews.firstOrNull { it.id == id } ?: continue
            if (item.exercise.key in state.shownPrompts) continue
            return base.copy(
                exercise = item.exercise,
                source = QuestionSource.REVIEW,
                reviewId = id,
                reviewQueue = queue,
                targetedLeft = 0,
                shownPrompts = state.shownPrompts + item.exercise.key,
            )
        }

        val previous = if (state.exercise === PLACEHOLDER) null else state.exercise.skill
        val exercise = newExercise(data, state.subject, state.focus, previous, state.shownPrompts)
        return base.copy(
            exercise = exercise,
            source = QuestionSource.NEW,
            reviewId = null,
            reviewQueue = emptyList(),
            targetedLeft = 0,
            shownPrompts = state.shownPrompts + exercise.key,
        )
    }

    /** Same skill and difficulty as the failed question, but a different question. */
    private fun retryExercise(data: AppData, retry: Retry, shown: Set<String>): Exercise {
        val request = request(data, retry.skill, shown).copy(difficulty = retry.difficulty)
        repeat(RETRY_ATTEMPTS) {
            val candidate = factory.generate(request)
            if (candidate.key !in shown && candidate.key != retry.failedKey) return candidate
        }
        return factory.generate(request)
    }

    /** A question of the fix's skill whose wrong answers include the mistake being fixed. */
    private fun targetedExercise(data: AppData, fix: MistakeFix, shown: Set<String>): Exercise {
        val request = request(data, fix.skill, shown)
        var fallback: Exercise? = null
        repeat(TARGETED_ATTEMPTS) {
            val candidate = factory.generate(request)
            if (candidate.key !in shown) {
                if (fix.kind in candidate.mistakeHints.values) return candidate.offeringTrapFor(fix.kind)
                if (fallback == null) fallback = candidate
            }
        }
        return fallback ?: factory.generate(request)
    }

    /**
     * Makes sure the wrong answer this mistake produces is one of the options,
     * otherwise a multiple-choice question cannot show whether the mistake is gone.
     */
    private fun Exercise.offeringTrapFor(kind: MistakeKind): Exercise {
        val choice = format as? AnswerFormat.MultipleChoice ?: return this
        val trap = mistakeHints.entries.firstOrNull { it.value == kind }?.key ?: return this
        if (trap in choice.options) return this
        val replaced = choice.options.indexOfFirst { !isCorrect(it) }
        if (replaced < 0) return this
        val options = choice.options.toMutableList().also { it[replaced] = trap }
        return copy(format = AnswerFormat.MultipleChoice(options))
    }

    /** Two different skills to practise this session, weak and new skills first. */
    private fun focusSkills(data: AppData, subject: Subject): List<Skill> {
        val first = engine.pickSkill(subject, data.gradeOrDefault(), data, random)
        val second = engine.pickSkill(subject, data.gradeOrDefault(), data, random, avoid = first)
        return listOf(first, second).distinct()
    }

    private fun newExercise(data: AppData, subject: Subject, focus: List<Skill>, previous: Skill?, shown: Set<String>): Exercise {
        val skill = focus.firstOrNull { it != previous }
            ?: focus.firstOrNull()
            ?: engine.pickSkill(subject, data.gradeOrDefault(), data, random, avoid = previous)
        val request = request(data, skill, shown)
        // Procedural generators can repeat by chance: try a few times for a question
        // not asked on the last days, then for one at least not asked in this session.
        val earlier = data.recentQuestions.toSet()
        var fallback: Exercise? = null
        repeat(FRESH_ATTEMPTS) {
            val candidate = factory.generate(request)
            if (candidate.key !in shown) {
                if (candidate.key !in earlier) return candidate
                if (fallback == null) fallback = candidate
            }
        }
        return fallback ?: factory.generate(request)
    }

    private fun request(data: AppData, skill: Skill, shown: Set<String>) = ExerciseRequest(
        skill = skill,
        grade = data.gradeOrDefault(),
        difficulty = engine.nextDifficulty(data.skillState(skill)),
        language = data.language,
        random = random,
        recentPrompts = shown,
        history = data.recentQuestions,
    )

    private fun AppData.gradeOrDefault(): Int = child?.grade ?: 1

    companion object {
        const val MINUTE_MILLIS = 60_000L
        private const val TARGETED_ATTEMPTS = 40
        private const val RETRY_ATTEMPTS = 20
        private const val FRESH_ATTEMPTS = 8

        /** At most this many second chances are added to one session. */
        const val MAX_RETRIES = 3

        /** A session needs at least this many answers to count as perfect. */
        const val MIN_PERFECT = 3
        private val PLACEHOLDER = Exercise(Skill.ADDITION, 1, "", AnswerFormat.NumberInput, "")
    }
}
