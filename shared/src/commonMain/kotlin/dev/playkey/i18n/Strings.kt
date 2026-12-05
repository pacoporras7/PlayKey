package dev.playkey.i18n

import dev.playkey.engine.IslandItem
import dev.playkey.engine.MedalKind
import dev.playkey.engine.Mission
import dev.playkey.engine.Season
import dev.playkey.engine.Sticker
import dev.playkey.engine.WeeklySummary
import dev.playkey.engine.Zone
import dev.playkey.gate.GateMode
import dev.playkey.model.Accessory
import dev.playkey.model.ActivityKind
import dev.playkey.model.AppGroup
import dev.playkey.model.AppLanguage
import dev.playkey.model.Hat
import dev.playkey.model.MistakeKind
import dev.playkey.model.Skill
import dev.playkey.model.Skin
import dev.playkey.model.Subject
import dev.playkey.model.SuggestionKind
import dev.playkey.model.TextSize
import dev.playkey.model.ThemeMode
import kotlinx.datetime.LocalDate
import kotlin.math.abs
import kotlin.math.round

/** All user-facing text. One implementation per [AppLanguage]. */
interface Strings {
    val appName: String get() = "PlayKey"
    val tagline: String

    // Onboarding
    val welcomeTitle: String
    val welcomeBody: String
    val languageLabel: String
    val childTitle: String
    val childBody: String
    val childSettingsBody: String
    val childSectionTitle: String
    fun years(age: Int): String
    fun curriculumTitle(grade: String): String
    val readAloudTip: String
    val childNameLabel: String
    val childAgeLabel: String
    val gradeLabel: String
    fun gradeName(grade: Int): String
    val next: String
    val back: String
    val start: String

    // Child home
    fun hello(name: String): String
    val lockedTitle: String
    val lockedBody: String
    val unlockedTitle: String
    val unlockedBody: String
    fun earnedToday(minutes: Int, cap: Int): String
    val chooseSubject: String
    fun subjectName(subject: Subject): String
    fun subjectDescription(subject: Subject): String
    val parentArea: String

    // Practice
    fun questionOf(index: Int, total: Int): String
    val check: String
    val nextQuestion: String
    val seeResults: String
    val hint: String
    val correctTitles: List<String>
    val wrongTitle: String
    fun correctAnswerWas(answer: String): String
    val typeAnswer: String
    val quit: String

    // Result
    val resultPassedTitle: String
    val resultFailedTitle: String
    fun resultFailedBody(percent: Int): String
    fun correctCount(correct: Int, total: Int): String
    val baseMinutes: String
    val growthBonus: String
    val growthExplained: String
    val totalUnlocked: String
    val dailyCapReached: String
    fun levelChange(before: Double, after: Double): String
    val tryAgain: String
    val backHome: String
    fun minutes(value: Int): String

    // Parent area
    val progressTab: String
    val settingsTab: String
    val exitParent: String
    val minutesToday: String
    val streak: String
    val sessionsThisWeek: String
    val lastSevenDays: String
    val skillsTitle: String
    val needsHelpTitle: String
    val strengthsTitle: String
    val mistakesTitle: String
    val mistakesBody: String
    val noMistakes: String
    val notPractised: String
    fun skillName(skill: Skill): String
    fun mistakeName(kind: MistakeKind): String
    fun mistakeTip(kind: MistakeKind): String
    fun times(count: Int): String
    fun level(rating: Double): String

    // Settings
    val exercisesPerSession: String
    val minutesPerCorrect: String
    val maxGrowthBonus: String
    val dailyCap: String
    val passPercent: String
    val subjectsTitle: String
    val deviceLockTitle: String
    fun deviceLockBody(mode: GateMode): String
    val deviceLockSwitch: String
    val chooseApps: String
    val chooseAppsTitle: String
    val chooseAppsBody: String
    val suggestedApp: String
    fun appsBlocked(count: Int): String
    val nothingBlocked: String
    val save: String
    val grantPermission: String
    val permissionReady: String
    val permissionMissing: String
    val unlockFifteen: String
    val lockNow: String
    fun runningOn(platform: String): String

    // Lessons, reviews and read-aloud
    val reviewBadge: String
    val targetedBadge: String
    val lessonHeader: String
    fun lessonPractice(count: Int): String
    val lessonStart: String
    val recoveredFeedback: String
    fun fixedFeedback(mistake: String): String
    val reviewBonus: String
    val fixBonus: String
    fun fixInProgress(streak: Int, needed: Int): String
    fun fixedOn(day: Int, month: Int): String
    val fixedTitle: String
    val fixedBody: String
    fun reviewsPending(count: Int): String

    // Difficulty ladder and second chances
    fun levelOf(level: Int, max: Int): String
    val secondChanceBadge: String
    fun levelUpFeedback(level: Int): String
    val secondChanceWonFeedback: String
    val willRetryFeedback: String
    val mascotCheers: List<String>
    val mascotEncourage: List<String>
    val mascotThinking: List<String>
    fun homeBubble(locked: Boolean, streak: Int): String

    // Home, map, stickers and avatar
    fun starsCount(stars: Int): String
    fun streakDays(days: Int): String
    val mapTitle: String
    val startHere: String
    val albumButton: String
    val avatarButton: String
    val switchChild: String
    val levelUpsTitle: String
    fun levelUpLine(skill: Skill, level: Int): String
    fun secondChancesLine(count: Int): String
    val perfectSession: String
    val newStickersTitle: String
    val stickersTitle: String
    fun stickersCount(owned: Int, total: Int): String
    fun stickerName(sticker: Sticker): String
    fun stickerHow(sticker: Sticker): String
    fun avatarTitle(name: String): String
    val buddiesTitle: String
    val buddiesBody: String
    val avatarBody: String
    val colorsTitle: String
    val hatsTitle: String
    fun hatName(hat: Hat): String
    val skinsTitle: String
    fun skinName(skin: Skin): String
    fun starsNeeded(stars: Int): String
    fun mascotName(name: String): String

    // Children
    val whoPlays: String
    val addChild: String
    val childrenTitle: String
    val childrenBody: String
    val playingNow: String
    val removeChild: String
    fun removeChildConfirm(name: String): String
    val cancel: String
    val confirm: String

    // Parent PIN
    val pinEnterTitle: String
    val pinEnterBody: String
    val pinCreateTitle: String
    val pinCreateBody: String
    val pinRepeat: String
    val pinMismatch: String
    fun pinWrong(triesLeft: Int): String
    fun pinBlocked(seconds: Int): String
    val pinSkip: String
    val pinForgot: String
    fun pinForgotQuestion(a: Int, b: Int): String
    val pinForgotWrong: String
    val pinSectionTitle: String
    val pinOn: String
    val pinOff: String
    val pinCreate: String
    val pinChange: String
    val pinRemove: String

    // Weekly summary and skill levels
    val weeklyTitle: String
    fun weeklyLines(summary: WeeklySummary): List<String>
    fun trendWord(trend: Double?): String
    val familyTab: String

    // Appearance and accessibility
    val appearanceTitle: String
    val themeLabel: String
    fun themeName(mode: ThemeMode): String
    val textSizeLabel: String
    fun textSizeName(size: TextSize): String
    val colorBlindSwitch: String
    val colorBlindBody: String
    val soundsSwitch: String
    val vibrationSwitch: String
    val correctLabel: String
    val wrongLabel: String
    fun subjectNodeDescription(subject: String, level: Int): String

    // Daily missions
    val missionsTitle: String
    fun missionText(mission: Mission): String
    fun missionsHint(starsEach: Int, allDoneStars: Int): String
    val missionsAllDone: String
    val missionsDoneTitle: String
    fun missionsStarsLine(stars: Int): String

    // Help in a question
    val helpButton: String
    val helpedFeedback: String

    // Bip's island and the memory game
    val islandButton: String
    fun islandTitle(name: String): String
    val islandBody: String
    fun islandNext(item: IslandItem, challengesLeft: Int): String
    val islandComplete: String
    fun islandItemName(item: IslandItem): String
    val islandNewTitle: String
    val memoryTitle: String
    val memoryBody: String
    fun memoryTickets(tickets: Int): String
    val memoryPlay: String
    val memoryNoTickets: String
    fun memoryMoves(moves: Int): String
    fun memoryBest(moves: Int): String
    fun memoryDone(moves: Int, best: Int): String
    val memoryCardDescription: String
    fun ticketLine(tickets: Int): String

    // Streak shields
    fun shieldCount(count: Int): String
    val shieldExplained: String
    fun shieldsUsedLine(count: Int): String
    val shieldEarnedLine: String

    // Family rewards
    val goalsTitle: String
    fun goalProgress(progress: Int, total: Int): String
    val goalReached: String
    fun goalReachedLine(title: String): String
    val goalsParentTitle: String
    val goalsParentBody: String
    val goalNameLabel: String
    val goalStarsLabel: String
    val goalAdd: String
    val goalGiven: String
    val goalDelete: String
    fun goalsMax(max: Int): String

    // Bedtime
    val bedtimeTitle: String
    val bedtimeBody: String
    val bedtimeSwitch: String
    val bedtimeFrom: String
    val bedtimeTo: String
    fun sleepingTitle(name: String): String
    val goodNight: String
    fun sleepingBody(endHour: Int): String
    fun hourLabel(hour: Int): String

    // Lightning round
    val lightningTitle: String
    val lightningBody: String
    val lightningStart: String
    fun lightningBest(best: Int): String
    fun lightningScore(score: Int): String
    val lightningTimeUp: String
    fun lightningResult(score: Int, record: Boolean): String
    fun lightningStars(stars: Int): String
    val lightningAgain: String

    // Breathing break
    fun breatheTitle(name: String): String
    val breatheIn: String
    val breatheOut: String
    val breatheOffer: String
    val breatheDone: String
    fun breatheCount(index: Int, total: Int): String
    val breatheButton: String
    val breatheEnd: String

    // Diplomas
    val diplomasTitle: String
    val diplomasEmpty: String
    val diplomaNew: String
    val diplomaHeading: String
    val diplomaAwardedTo: String
    fun diplomaFor(skill: String, grade: String): String
    fun dateLong(date: LocalDate): String
    fun diplomaSigned(name: String): String
    val diplomaOpen: String

    // Seasons
    fun seasonLine(season: Season): String?

    // Suggestions from parents
    val suggestionsTab: String
    val suggestionsTitle: String
    val suggestionsBody: String
    fun suggestionKind(kind: SuggestionKind): String
    val suggestionHint: String
    val suggestionSend: String
    val suggestionThanks: String
    val suggestionsSent: String
    fun suggestionSubject(kind: SuggestionKind): String

    // Play time that only runs inside the apps, and the messages around it.
    val timeOnlyWhilePlaying: String
    val timeAlmostOver: String
    val lockedNowTitle: String
    fun lockedNowBody(name: String): String
    val grantedTitle: String
    fun grantedBody(name: String, minutes: Int): String
    val gotIt: String
    val comingSoonTitle: String
    val comingSoonBody: String
    val comingSoonSubjects: List<String>
    val comingSoonLanguagesTitle: String
    val comingSoonLanguages: List<String>
    /** First-run tour: one title and one text per page. */
    val tourTitles: List<String>
    val tourBodies: List<String>
    val tourSkip: String
    val tourDone: String
    val otherPhoneCopy: String
    val demoButton: String
    val demoLabel: String
    val demoExit: String
    val demoCaptions: List<String>
    val otherPhoneTitle: String
    fun otherPhoneBody(name: String): String
    val otherPhoneShare: String
    val followTitle: String
    val followHint: String
    val followButton: String
    fun followDone(name: String): String
    fun followedFrom(name: String, days: Int): String
    val unfollow: String
    val widgetMinutes: String
    val widgetLocked: String
    val widgetDailyDone: String
    fun widgetDaily(subject: String): String
    val highContrastSwitch: String
    val reduceMotionSwitch: String
    val reduceMotionBody: String
    val schoolBubble: String
    val schoolTitle: String
    fun schoolBody(endHour: Int): String
    val schoolTimeTitle: String
    val schoolTimeBody: String
    val schoolTimeSwitch: String
    fun weekdayShort(isoDay: Int): String
    val guardiansTitle: String
    val guardiansBody: String
    val guardianNameLabel: String
    val guardianPinLabel: String
    val guardianAdd: String
    val guardianError: String
    fun guardianSignedIn(name: String): String
    val mainAdult: String
    val typeAnswersSwitch: String
    fun typeAnswersBody(dictation: Boolean): String
    val listenAgain: String
    val typeWord: String
    val adventureButton: String
    fun adventureTitle(name: String): String
    fun adventureBody(zone: String): String
    fun adventureProgress(steps: Int, total: Int): String
    val adventureFinished: String
    fun adventureLocked(missing: Int): String
    fun adventureNewZone(zone: String): String
    fun zoneName(zone: Zone): String
    val bossTitle: String
    fun bossBody(questions: Int): String
    fun bossReward(stars: Int): String
    val bossGo: String
    val bossBeatenTitle: String
    fun bossBeatenLine(stars: Int): String
    val accessoriesTitle: String
    fun accessoryName(accessory: Accessory): String
    val goalWantIt: String
    val goalRequested: String
    fun goalRequestedParent(name: String): String
    fun notifyRewardTitle(name: String, title: String): String
    val notifyRewardBody: String
    val goalIdeasTitle: String
    val goalIdeas: List<Pair<String, Int>>
    val rewardsHistoryTitle: String
    fun rewardGivenLine(title: String, stars: Int): String
    // Daily limits per kind of app
    val groupLimitsTitle: String
    val groupLimitsBody: String
    fun groupName(group: AppGroup): String
    fun groupLimitLabel(group: AppGroup, minutes: Int, usedToday: Int): String
    fun limitReachedTitle(group: AppGroup): String
    fun limitReachedBody(group: AppGroup, minutes: Int): String
    // Parent notifications and activity
    val notifyTitle: String
    fun notifyBody(name: String): String
    val notifySwitch: String
    val notifyPermission: String
    val notifyPermissionMissing: String
    fun notifyEarnedTitle(name: String, minutes: Int): String
    fun notifyEarnedBody(subject: String, correct: Int, answered: Int): String
    fun notifyTimeUpTitle(name: String): String
    val notifyTimeUpBody: String
    val activityTitle: String
    val activityEmpty: String
    fun activityLine(kind: ActivityKind, minutes: Int): String
    val today: String
    // Backup and offline
    val backupTitle: String
    val offlineNote: String
    val backupBody: String
    val backupCopy: String
    val backupShare: String
    val backupCopied: String
    val restoreTitle: String
    val restoreHint: String
    val restoreButton: String
    val restoreConfirm: String
    val restoreDone: String
    val restoreInvalid: String
    // Parent area guide
    val parentTourTitles: List<String>
    val parentTourBodies: List<String>
    fun parentTourLabel(step: Int, total: Int): String
    val parentTourAgain: String
    // PIN recovery
    fun pinForgotBody(questions: Int): String
    fun pinForgotStep(step: Int, total: Int): String
    val pinResetTitle: String
    val pinResetBody: String
    // Medals
    val medalsTitle: String
    val medalsBody: String
    fun medalName(kind: MedalKind): String
    fun tierName(tier: Int): String
    fun medalGoal(kind: MedalKind, value: Int, goal: Int): String
    fun newMedalLine(kind: MedalKind, tier: Int): String
    // Challenge of the day
    val dailyTitle: String
    fun dailyBody(subject: String): String
    fun dailyReward(stars: Int): String
    val dailyGo: String
    val dailyDone: String
    val dailyDoneTitle: String
    fun dailyDoneLine(stars: Int): String
    // Read aloud
    val readAloudButton: String
    val readAloudSwitch: String
    val readAloudBody: String
    // Weekly report
    val weeklyReportTitle: String
    fun weeklyHeadline(name: String, sessions: Int): String
    val weeklyPeriod: String
    val statChallenges: String
    val statQuestions: String
    val statAccuracy: String
    val statStreak: String
    fun weeklyVsLast(points: Int): String
    val weeklyImproved: String
    val weeklyStruggles: String
    val weeklyStrugglesTip: String
    val weeklyFixed: String
    fun weeklyStickers(count: Int): String
    val weeklyEmptyTip: String
    val weeklyShare: String
    val blockedTitle: String
    fun blockedBody(app: String): String
    val blockedGo: String
    val blockedLater: String
    fun lowTimeTitle(left: String): String
    val lowTimeBody: String
    val twoMinutesLeft: String
    val thirtySecondsLeft: String
}


fun stringsFor(language: AppLanguage): Strings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.SPANISH -> SpanishStrings
}

/** Whole percentage, e.g. 0.834 → 83. */
fun percent(value: Double): Int = round(value * 100).toInt()

/** Level 1 to 5 shown to parents for a skill rating. */
fun formatLevel(rating: Double): Int = rating.toInt().coerceIn(1, 5)

/** Rounds to one decimal place. Common code has no `String.format`. */
fun oneDecimal(value: Double): String {
    val tenths = round(value * 10).toLong()
    val sign = if (tenths < 0) "-" else ""
    return "$sign${abs(tenths) / 10}.${abs(tenths) % 10}"
}
