package dev.playkey.model

import kotlinx.serialization.Serializable

/** Everything PlayKey persists. Stored as JSON through a platform key-value store. */
@Serializable
data class AppData(
    val child: ChildProfile? = null,
    val settings: ParentSettings = ParentSettings(),
    val skills: Map<Skill, SkillState> = emptyMap(),
    val attempts: List<Attempt> = emptyList(),
    val sessions: List<SessionRecord> = emptyList(),
    val unlockedUntilMillis: Long = 0,
    val language: AppLanguage = AppLanguage.ENGLISH,
    /** Questions the child got wrong, waiting to come back after 1, 3 and 7 days. */
    val reviews: List<ReviewItem> = emptyList(),
    /** Repeated mistakes the app is helping to fix, and the ones already fixed. */
    val fixes: List<MistakeFix> = emptyList(),
    /** Running totals that older attempts being dropped must not lose (stars, stickers). */
    val stats: ChildStats = ChildStats(),
    /** Stickers already won, with the time each was won. */
    val stickers: Map<String, Long> = emptyMap(),
    /** Every time a skill climbed a step on the difficulty ladder (for the weekly summary). */
    val levelUps: List<LevelUp> = emptyList(),
    val missions: MissionLog = MissionLog(),
    val shield: StreakShield = StreakShield(),
    val island: IslandState = IslandState(),
    /** Rewards agreed with the family, paid in stars. */
    val goals: List<FamilyGoal> = emptyList(),
    val lightning: LightningStats = LightningStats(),
    /** Skills that reached level 5, with the time the diploma was won. */
    val diplomas: Map<String, Long> = emptyMap(),
    /** The last questions asked (see [dev.playkey.model.questionKey]), oldest first, so the next days bring different ones. */
    val recentQuestions: List<String> = emptyList(),
    /** Days (ISO dates) the challenge of the day was finished. */
    val dailyChallenges: List<String> = emptyList(),
    /** Play time earned, given, locked and used up, newest last, for the parent's activity list. */
    val activity: List<ActivityEvent> = emptyList(),
    /** Family rewards already given, newest last. */
    val rewardsGiven: List<GivenReward> = emptyList(),
    /** Squares Bip has walked on the adventure map. */
    val adventureSteps: Int = 0,
    /** Weeks (the Monday's ISO date) the weekly boss was beaten. */
    val bossWeeks: List<String> = emptyList(),
) {
    val isOnboarded: Boolean get() = child != null

    fun skillState(skill: Skill): SkillState = skills[skill] ?: SkillState()

    companion object {
        /** Older attempts are dropped so storage stays small on every platform. */
        const val MAX_ATTEMPTS = 600
        const val MAX_SESSIONS = 200
        const val MAX_REVIEWS = 60
        const val MAX_FIXES = 40
        const val MAX_LEVEL_UPS = 80
        const val MAX_RECENT_QUESTIONS = 400
        const val MAX_ACTIVITY = 40
    }
}

@Serializable
enum class AppLanguage { ENGLISH, SPANISH }

@Serializable
data class ChildProfile(
    val name: String,
    val age: Int,
    val grade: Int,
    /** How the child's companion looks. Colours and hats unlock with stars. */
    val avatar: Avatar = Avatar(),
)

/**
 * The child's companion: which buddy it is, plus a colour, a hat, a costume and an accessory.
 * The buddy is a free choice; the rest is unlocked with stars.
 */
@Serializable
data class Avatar(
    val color: Int = 0,
    val hat: Hat = Hat.NONE,
    val skin: Skin = Skin.CLASSIC,
    val accessory: Accessory = Accessory.NONE,
    val buddy: Buddy = Buddy.BIP,
)

/** The three buddies a child can choose. Each has its own shape; saves from before the choice existed load as Bip. */
@Serializable
enum class Buddy(val displayName: String) {
    /** An egg-shaped buddy with an antenna. */
    BIP("Bip"),

    /** A square buddy with round ears. */
    BOP("Bop"),

    /** A little ghost with a wavy hem and a sprout on its head. */
    BUP("Bup"),
}

/** Small things Bip can wear on top of any costume. */
@Serializable
enum class Accessory { NONE, GLASSES, BOWTIE, SCARF, SUNGLASSES, HEADPHONES }

@Serializable
enum class Hat { NONE, CAP, BOW, PARTY, CROWN, WIZARD }

/** Costumes that change Bip's whole look. */
@Serializable
enum class Skin { CLASSIC, CAT, PANDA, TIGER, DINO, UNICORN, ROBOT, SUPERHERO, PIRATE, NINJA, ASTRONAUT }

/** Totals kept apart from the attempt history, which is trimmed to [AppData.MAX_ATTEMPTS]. */
@Serializable
data class ChildStats(
    /** Correct answers ever. Each one is a star. */
    val totalCorrect: Int = 0,
    val recoveredReviews: Int = 0,
    val secondChancesWon: Int = 0,
    val perfectSessions: Int = 0,
    val bestStreakDays: Int = 0,
    /** Stars won outside answers: daily missions. */
    val bonusStars: Int = 0,
)

/** Kinds of blocked apps that can have their own daily limit. */
@Serializable
enum class AppGroup { GAMES, VIDEO, SOCIAL }

/** Something that happened to play time, shown to the parent. */
@Serializable
data class ActivityEvent(val kind: ActivityKind, val timestampMillis: Long, val minutes: Int = 0, val by: String? = null)

@Serializable
enum class ActivityKind { EARNED, GIVEN, LOCKED, TIME_UP }

/** A skill reached a new step of the difficulty ladder. */
@Serializable
data class LevelUp(val skill: Skill, val level: Int, val timestampMillis: Long)

/** Rules chosen by the parent. */
@Serializable
data class ParentSettings(
    val exercisesPerSession: Int = 6,
    val minutesPerCorrect: Int = 2,
    val maxGrowthBonus: Int = 10,
    val dailyCapMinutes: Int = 60,
    val passPercent: Int = 50,
    val enabledSubjects: Set<Subject> = Subject.entries.toSet(),
    val deviceLockEnabled: Boolean = false,
    val bedtime: Bedtime = Bedtime(),
    val schoolTime: SchoolTime = SchoolTime(),
    /** Notify on this device when play time is earned or used up. */
    val parentNotifications: Boolean = false,
    /** Most minutes a day for each kind of app, on top of earned play time (Android). Missing or 0 means no limit. */
    val groupLimits: Map<AppGroup, Int> = emptyMap(),
    /** Ask questions without options where they make sense: typed numbers and dictation. */
    val typeAnswers: Boolean = false,
)

/**
 * Adaptive state of one skill.
 *
 * @property rating estimated ability on the [Difficulty] scale (1.0 = beginner, 5.0 = mastered).
 * @property level current step of the difficulty ladder: questions are asked at this difficulty.
 * @property upStreak correct answers in a row on this step (3 climb one step).
 * @property downStreak wrong answers in a row on this step (2 go one step back).
 */
@Serializable
data class SkillState(
    val rating: Double = 1.5,
    val answered: Int = 0,
    val correct: Int = 0,
    val recent: List<Boolean> = emptyList(),
    val level: Int = Difficulty.MIN,
    val upStreak: Int = 0,
    val downStreak: Int = 0,
) {
    val recentAccuracy: Double?
        get() = if (recent.isEmpty()) null else recent.count { it }.toDouble() / recent.size

    companion object {
        const val RECENT_WINDOW = 10
    }
}

@Serializable
data class Attempt(
    val skill: Skill,
    val difficulty: Int,
    val correct: Boolean,
    val timestampMillis: Long,
    val responseMillis: Long,
    val mistake: MistakeKind? = null,
)

@Serializable
data class SessionRecord(
    val subject: Subject,
    val timestampMillis: Long,
    val answered: Int,
    val correct: Int,
    val ratingBefore: Double,
    val ratingAfter: Double,
    val minutesEarned: Int,
    val passed: Boolean,
)

/**
 * A question the child got wrong, saved exactly as it was shown so it can come back later
 * (spaced repetition). [stage] counts the correct reviews in a row.
 */
@Serializable
data class ReviewItem(
    val id: Long,
    val exercise: Exercise,
    val language: AppLanguage,
    val grade: Int,
    val stage: Int,
    val dueAtMillis: Long,
)

/**
 * A repeated mistake that PlayKey is working on with the child:
 * it shows a short lesson, asks targeted questions and checks the mistake is gone.
 */
@Serializable
data class MistakeFix(
    val kind: MistakeKind,
    val skill: Skill,
    val startedAtMillis: Long,
    /** Targeted questions answered correctly in a row. */
    val streak: Int = 0,
    val fixedAtMillis: Long? = null,
) {
    val isFixed: Boolean get() = fixedAtMillis != null
}
