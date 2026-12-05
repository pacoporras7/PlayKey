package dev.playkey.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.playkey.data.Backup
import dev.playkey.data.FamilyRepository
import dev.playkey.data.ParentNotifier
import dev.playkey.data.ProgressShare
import dev.playkey.data.WidgetSnapshot
import dev.playkey.engine.AdaptiveEngine
import dev.playkey.engine.AvatarShop
import dev.playkey.engine.BedtimeRules
import dev.playkey.engine.DailyChallenge
import dev.playkey.engine.DailyMissions
import dev.playkey.engine.Diplomas
import dev.playkey.engine.ExerciseFactory
import dev.playkey.engine.FamilyGoals
import dev.playkey.engine.InsightsAnalyzer
import dev.playkey.engine.Island
import dev.playkey.engine.LightningRound
import dev.playkey.engine.MissionProgress
import dev.playkey.engine.ParentPin
import dev.playkey.engine.ParentReport
import dev.playkey.engine.PracticeCoordinator
import dev.playkey.engine.PracticeState
import dev.playkey.engine.QuietTimes
import dev.playkey.engine.SchoolRules
import dev.playkey.engine.Season
import dev.playkey.engine.Seasons
import dev.playkey.engine.SessionOutcome
import dev.playkey.engine.TypedAnswers
import dev.playkey.engine.WeeklyBoss
import dev.playkey.engine.WeeklySummaries
import dev.playkey.engine.WeeklySummary
import dev.playkey.gate.DeviceGate
import dev.playkey.i18n.Strings
import dev.playkey.i18n.stringsFor
import dev.playkey.model.ActivityEvent
import dev.playkey.model.ActivityKind
import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppData
import dev.playkey.model.AppGroup
import dev.playkey.model.AppLanguage
import dev.playkey.model.Appearance
import dev.playkey.model.Avatar
import dev.playkey.model.Bedtime
import dev.playkey.model.ChildProfile
import dev.playkey.model.Exercise
import dev.playkey.model.Family
import dev.playkey.model.FollowedChild
import dev.playkey.model.Grades
import dev.playkey.model.Guardian
import dev.playkey.model.ParentSettings
import dev.playkey.model.SchoolTime
import dev.playkey.model.Skill
import dev.playkey.model.Subject
import dev.playkey.model.Suggestion
import dev.playkey.model.SuggestionKind
import dev.playkey.sound.Sound
import dev.playkey.sound.SoundPlayer
import dev.playkey.sound.Speakable
import dev.playkey.sound.Speaker
import dev.playkey.sound.platformSoundPlayer
import kotlin.random.Random
import kotlin.time.Clock

/** The screens of the app. */
sealed interface Screen {
    /** First run, or [adding] another child from the parent area. */
    data class Onboarding(val adding: Boolean = false) : Screen
    data object ChildPicker : Screen
    data object Home : Screen
    data class Practice(val state: PracticeState) : Screen
    data class Result(val outcome: SessionOutcome) : Screen
    data object Stickers : Screen
    data object Avatar : Screen
    data object Island : Screen
    data object Adventure : Screen
    data object Lightning : Screen
    data class Diploma(val skill: Skill) : Screen
    data object Memory : Screen
    data class Pin(val purpose: PinPurpose) : Screen
    data object Parent : Screen
}

enum class PinPurpose {
    /** Asked before opening the parent area. */
    ENTER,

    /** Offered the first time the parent area is opened, or from its settings. */
    CREATE,

    /** After "forgot the PIN?": the old PIN is gone and a new one is asked for. */
    RECREATE,
}

/**
 * Single source of truth for the UI. Holds the [Family], persists every change and
 * tells the platform [DeviceGate] when the lock changes. [data] is always the child playing now.
 */
class AppController(
    private val repository: FamilyRepository,
    val gate: DeviceGate,
    private val coordinator: PracticeCoordinator = PracticeCoordinator(),
    private val insights: InsightsAnalyzer = InsightsAnalyzer(),
    private val engine: AdaptiveEngine = AdaptiveEngine(),
    private val clock: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val sounds: SoundPlayer = platformSoundPlayer(),
    private val speaker: Speaker = dev.playkey.sound.platformSpeaker(),
    /** The demo mode's controller: a sample family in memory that must not touch the widget. */
    val isDemo: Boolean = false,
) {
    /** True while the one-minute demo is playing over the app. */
    var demoOpen: Boolean by mutableStateOf(false)
        private set

    /** Opens the one-minute demo, which runs on its own family and never touches real data. */
    fun openDemo() {
        if (!isDemo) demoOpen = true
    }

    /** Leaves the demo and returns to the real family. */
    fun closeDemo() {
        demoOpen = false
    }

    var family: Family by mutableStateOf(repository.load())
        private set

    /** The child playing now, or an empty profile before the first child is added. */
    val data: AppData get() = family.active ?: AppData(language = family.language)

    /** How the active child dressed Bip, or the default look before onboarding. */
    val avatar: Avatar get() = data.child?.avatar ?: Avatar()

    /** Name of the buddy the child chose (Bip, Bop or Bup), used in the child's texts. */
    val buddyName: String get() = avatar.buddy.displayName

    var screen: Screen by mutableStateOf(
        when {
            family.children.isEmpty() -> Screen.Onboarding()
            family.children.size > 1 -> Screen.ChildPicker
            else -> Screen.Home
        },
    )
        private set

    val strings: Strings get() = stringsFor(family.language)

    val appearance: Appearance get() = family.appearance

    /** The kind of app whose daily limit the child just used up, shown as a friendly message. */
    var limitNotice: AppGroup? by mutableStateOf(null)
        private set

    /** Hides the message shown when a daily limit for a kind of app was reached. */
    fun dismissLimitNotice() {
        limitNotice = null
    }

    /** Daily minutes allowed for one kind of app (games, videos, social); 0 means no limit. */
    fun setGroupLimit(group: AppGroup, minutes: Int) = updateSettings {
        it.copy(groupLimits = if (minutes <= 0) it.groupLimits - group else it.groupLimits + (group to minutes))
    }

    /** The blocked app the child just tried to open, shown as a friendly message. */
    var blockedNotice: String? by mutableStateOf(null)
        private set

    /** Whether play time was locked at the last check, to notice it running out. */
    private var wasLocked = false

    init {
        // The gate may have paused play time while PlayKey was closed: start from its value.
        val live = gate.effectiveUnlockedUntil(now())
        if (live != null && family.active != null && live != data.unlockedUntilMillis) update(data.copy(unlockedUntilMillis = live)) else syncGate()
        wasLocked = isLocked()
    }

    /** Current time in milliseconds, from the injected clock so tests can move it. */
    fun now(): Long = clock()

    /** True when the child has no usable play time left right now. */
    fun isLocked(nowMillis: Long = now()): Boolean = nowMillis >= usableUntil(nowMillis)

    /** Earned play time, cut short by bedtime. */
    fun usableUntil(nowMillis: Long = now()): Long =
        QuietTimes.usableUntil(data.settings, liveUnlockedUntil(nowMillis), nowMillis)

    /** Play time left, paused while the child is not playing on platforms that can tell. */
    fun playTimeLeft(nowMillis: Long = now()): Long = (usableUntil(nowMillis) - nowMillis).coerceAtLeast(0)

    /** True when play time only counts down inside the blocked apps. */
    fun timeRunsOnlyWhilePlaying(): Boolean = data.settings.deviceLockEnabled && gate.effectiveUnlockedUntil(now()) != null

    private fun liveUnlockedUntil(nowMillis: Long = now()): Long =
        gate.effectiveUnlockedUntil(nowMillis) ?: data.unlockedUntilMillis

    /** Checks whether the child just tried to open a blocked app. Called regularly by the UI. */
    fun pollGate() {
        noticeTimeUp()
        gate.takeLimitReached()?.let { name ->
            AppGroup.entries.firstOrNull { it.name == name }?.let {
                if (screen == Screen.Parent || screen is Screen.Pin) goHome()
                limitNotice = it
                play(Sound.TAP)
            }
        }
        val app = gate.takeBlockedAttempt() ?: return
        if (screen == Screen.Parent || screen is Screen.Pin) goHome()
        blockedNotice = app
        play(Sound.TAP)
    }

    /** Logs play time running out, and notifies the parent where the device gate does not already do it. */
    private fun noticeTimeUp() {
        val locked = isLocked()
        val ranOut = locked && !wasLocked && family.active != null
        wasLocked = locked
        if (!ranOut) return
        update(logged(data, ActivityKind.TIME_UP))
        if (data.settings.parentNotifications && gate.effectiveUnlockedUntil(now()) == null) {
            val name = data.child?.name.orEmpty()
            ParentNotifier.notify(strings.notifyTimeUpTitle(name), strings.notifyTimeUpBody)
        }
    }

    private fun logged(data: AppData, kind: ActivityKind, minutes: Int = 0): AppData {
        // Only what an adult did carries their name.
        val by = if (kind == ActivityKind.GIVEN || kind == ActivityKind.LOCKED) guardianName ?: family.guardians.firstOrNull()?.let { strings.mainAdult } else null
        return data.copy(activity = (data.activity + ActivityEvent(kind, now(), minutes, by)).takeLast(AppData.MAX_ACTIVITY))
    }

    /** Hides the blocked-app message, optionally starting a challenge straight away. */
    fun dismissBlockedNotice(startChallenge: Boolean) {
        blockedNotice = null
        if (startChallenge && screen == Screen.Home) suggestedSubject()?.let(::startPractice)
    }

    /** True during the bedtime hours the parent chose. */
    fun isBedtime(nowMillis: Long = now()): Boolean = BedtimeRules.isBedtime(data.settings.bedtime, nowMillis)

    /** True during school hours on a school day. */
    fun isSchoolTime(nowMillis: Long = now()): Boolean = SchoolRules.isSchoolTime(data.settings.schoolTime, nowMillis)

    /** Bedtime or school time: challenges wait and play time cannot be used. */
    fun isResting(nowMillis: Long = now()): Boolean = isBedtime(nowMillis) || isSchoolTime(nowMillis)

    /** Changes the school hours, keeping the rest of the settings. */
    fun updateSchoolTime(transform: (SchoolTime) -> SchoolTime) =
        updateSettings { it.copy(schoolTime = transform(it.schoolTime)) }

    /** Today's three missions with how far the child got in each. */
    fun missions(): List<MissionProgress> = DailyMissions.progress(data, now(), insights)

    /** Streak shields the child has saved (at most two). */
    fun shields(): Int = data.shield.count

    /** The season of the year, used to decorate the island. */
    fun season(): Season = Seasons.of(insights.dayOf(now()))

    /** Diplomas won by reaching the top level of a skill. */
    fun diplomas(): List<Diplomas.Diploma> = Diplomas.list(data)

    /** Play minutes earned today, counted against the daily limit. */
    fun minutesEarnedToday(): Int = insights.minutesEarnedOn(data, insights.dayOf(now()))

    /** Everything the parent's progress tab shows, for the last 7 days. */
    fun report(): ParentReport = insights.report(data, now())

    /** The weekly report: challenges, accuracy, what improved and what is hard. */
    fun weeklySummary(): WeeklySummary = WeeklySummaries.build(data, now(), insights)

    /** Days in a row with at least one challenge, counting shielded days. */
    fun streakDays(): Int = insights.streakDays(data, now())

    /** Stars available to spend on Bip's colours, hats and accessories. */
    fun stars(): Int = AvatarShop.stars(data)

    /** Average level of the subject's skills for the child's school year. */
    fun subjectLevel(subject: Subject): Double = engine.subjectLevel(subject, data.child?.grade ?: 1, data)

    /** The subject the map suggests: the lowest level, then the least practised. */
    fun suggestedSubject(): Subject? = data.settings.enabledSubjects
        .minWithOrNull(compareBy<Subject>({ subjectLevel(it) }, { subject -> data.sessions.count { it.subject == subject } }))

    // ---------------------------------------------------------------- Children

    /** Changes the app language for the whole family. */
    fun setLanguage(language: AppLanguage) = updateFamily(
        family.copy(language = language, children = family.children.map { it.copy(language = language) }),
    )

    /** Creates the child's profile, with the same rules as the current child, and opens their home screen. */
    fun completeOnboarding(name: String, age: Int, grade: Int) {
        val template = family.active
        val child = AppData(
            child = ChildProfile(name.trim(), age, grade),
            language = family.language,
            settings = template?.settings ?: ParentSettings(),
        )
        val children = (family.children + child).takeLast(Family.MAX_CHILDREN)
        updateFamily(family.copy(children = children, activeChild = children.lastIndex))
        screen = Screen.Home
    }

    /** The first-run tour was finished or skipped: never show it again. */
    fun markTourSeen() {
        if (!family.tourSeen) updateFamily(family.copy(tourSeen = true))
    }

    /** The whole family as one line of text, to keep somewhere safe. */
    fun exportBackup(): String = Backup.export(family)

    /** Replaces everything on this device with a backup. False when the text is not a valid backup. */
    fun restoreBackup(text: String): Boolean {
        val restored = Backup.import(text) ?: return false
        updateFamily(restored)
        syncGate()
        return true
    }

    /** The child playing now, as one line to paste on another adult's phone. */
    fun exportProgress(): String = ProgressShare.export(data, now())

    /** Follows a child shared from another phone (replacing an older copy of the same child). Returns the name, or null. */
    fun followProgress(text: String): String? {
        val (child, sharedAt) = ProgressShare.import(text) ?: return null
        val name = child.child?.name ?: return null
        val others = family.followed.filterNot { it.data.child?.name == name }
        updateFamily(family.copy(followed = (others + FollowedChild(child, sharedAt)).takeLast(Family.MAX_CHILDREN)))
        return name
    }

    /** Stops following a child shared from another phone. */
    fun unfollow(name: String) = updateFamily(family.copy(followed = family.followed.filterNot { it.data.child?.name == name }))

    /** The weekly report of a followed child, worked out from the shared copy. */
    fun weeklySummaryOf(child: FollowedChild): WeeklySummary =
        WeeklySummaries.build(child.data, child.sharedAtMillis, insights)

    /** Remembers that the parent-area guide was shown. */
    fun markParentTourSeen() {
        if (!family.parentTourSeen) updateFamily(family.copy(parentTourSeen = true))
    }

    /** "Show the guide again", from the Family tab. */
    fun replayParentTour() = updateFamily(family.copy(parentTourSeen = false))

    /** Starts the onboarding again to add another child to the family. */
    fun startAddingChild() {
        screen = Screen.Onboarding(adding = true)
    }

    /** Leaves "add a child" and goes back to the parent area (or stays, if there is no child yet). */
    fun cancelOnboarding() {
        screen = if (family.children.isEmpty()) Screen.Onboarding() else Screen.Parent
    }

    /** Makes another child the active one and goes to their home screen. */
    fun selectChild(index: Int) {
        if (index !in family.children.indices) return
        updateFamily(family.copy(activeChild = index))
        screen = Screen.Home
    }

    /** Shows "Who's playing?" to switch child. */
    fun openChildPicker() {
        screen = Screen.ChildPicker
    }

    /** Deletes a child and their progress, keeping the active child pointing at the right one. */
    fun removeChild(index: Int) {
        if (index !in family.children.indices) return
        val children = family.children.toMutableList().also { it.removeAt(index) }
        val active = when {
            children.isEmpty() -> 0
            family.activeChild > index -> family.activeChild - 1
            else -> family.activeChild.coerceAtMost(children.lastIndex)
        }
        updateFamily(family.copy(children = children, activeChild = active))
        if (children.isEmpty()) screen = Screen.Onboarding()
    }

    /** Saves a new look for Bip if the child has the stars for it. */
    fun setAvatar(avatar: Avatar) {
        val child = data.child ?: return
        if (!AvatarShop.isColorUnlocked(data, avatar.color) || !AvatarShop.isHatUnlocked(data, avatar.hat.ordinal) ||
            !AvatarShop.isAccessoryUnlocked(data, avatar.accessory.ordinal)
        ) return
        update(data.copy(child = child.copy(avatar = avatar)))
        play(Sound.TAP)
    }

    // ---------------------------------------------------------------- Practice

    /** Starts a challenge in a subject, unless it is bedtime or school time. */
    fun startPractice(subject: Subject) {
        if (isResting()) return
        screen = Screen.Practice(typed(coordinator.start(data, subject, now())))
    }

    /** With "answer by typing" on, asks the question without options where that makes sense. */
    private fun typed(state: PracticeState): PracticeState {
        if (!data.settings.typeAnswers || state.feedback != null) return state
        val adapted = TypedAnswers.adapt(state.exercise, data.language, speaker.isAvailable)
        return if (adapted == state.exercise) state else state.copy(exercise = adapted, hidden = emptySet())
    }

    /** Starts today's challenge of the day. */
    fun startDailyChallenge() {
        if (isResting()) return
        val subject = dailySubject()
        screen = Screen.Practice(typed(coordinator.start(data, subject, now()).copy(daily = true)))
    }

    /** Subject of today's challenge of the day, the same for the whole family. */
    fun dailySubject(): Subject = DailyChallenge.subjectFor(data, now(), insights)

    /** True when today's challenge of the day was already passed. */
    fun dailyChallengeDone(): Boolean = DailyChallenge.isDone(data, now(), insights)

    /** Checks an answer, saves it and plays the matching sound. */
    fun submitAnswer(given: String) {
        val current = screen as? Screen.Practice ?: return
        val (state, newData) = coordinator.submit(current.state, data, given, now())
        update(newData)
        screen = Screen.Practice(state)
        val feedback = state.feedback ?: return
        play(
            when {
                feedback.levelUp != null -> Sound.LEVEL_UP
                feedback.correct -> Sound.CORRECT
                else -> Sound.WRONG
            },
        )
    }

    /** Moves to the next question, or finishes the challenge and shows the results. */
    fun continuePractice() {
        val current = screen as? Screen.Practice ?: return
        screen = if (current.state.isLast) {
            val (outcome, finished) = coordinator.finish(current.state, data.copy(unlockedUntilMillis = liveUnlockedUntil()), now())
            val minutes = outcome.reward.grantedMinutes
            val newData = if (minutes > 0) logged(finished, ActivityKind.EARNED, minutes) else finished
            update(newData)
            wasLocked = isLocked()
            if (minutes > 0 && data.settings.parentNotifications) {
                val name = data.child?.name.orEmpty()
                ParentNotifier.notify(
                    strings.notifyEarnedTitle(name, minutes),
                    strings.notifyEarnedBody(strings.subjectName(outcome.subject), outcome.correct, outcome.answered),
                )
            }
            if (outcome.newStickers.isNotEmpty()) play(Sound.STICKER) else if (outcome.reward.passed) play(Sound.LEVEL_UP)
            Screen.Result(outcome)
        } else {
            Screen.Practice(typed(coordinator.next(current.state, data, now())))
        }
    }

    /** Takes two wrong options away from the current question. */
    fun useHelp() {
        val current = screen as? Screen.Practice ?: return
        if (!current.state.canUseHelp) return
        screen = Screen.Practice(coordinator.useHelp(current.state))
        play(Sound.TAP)
    }

    /** Closes the short lesson and starts the questions that practise it. */
    fun dismissLesson() {
        val current = screen as? Screen.Practice ?: return
        screen = Screen.Practice(coordinator.dismissLesson(current.state, now()))
    }

    /** Back to the child's home screen. */
    fun goHome() {
        screen = if (family.children.isEmpty()) Screen.Onboarding() else Screen.Home
    }

    /** Opens the sticker album. */
    fun openStickers() {
        screen = Screen.Stickers
    }

    /** Opens Bip's wardrobe. */
    fun openAvatar() {
        screen = Screen.Avatar
    }

    /** Opens the adventure map. */
    fun openAdventure() {
        screen = Screen.Adventure
    }

    /** Wrong answers of the last week waiting for the boss, when it can be played now. */
    fun bossQuestions(): Int = WeeklyBoss.questions(data, now()).size

    /** True when the weekly boss can be fought: enough mistakes this week and not beaten yet. */
    fun bossReady(): Boolean = WeeklyBoss.isReady(data, now(), insights)

    /** Starts the weekly boss: last week's mistakes, one after another. */
    fun startBoss() {
        if (isResting() || !bossReady()) return
        coordinator.startBoss(data, now())?.let { screen = Screen.Practice(typed(it)) }
    }

    /** Opens Bip's island. */
    fun openIsland() {
        screen = Screen.Island
    }

    /** Shows the diploma of a skill. */
    fun openDiploma(skill: Skill) {
        screen = Screen.Diploma(skill)
    }

    // ---------------------------------------------------------------- Lightning round

    private val lightningFactory = ExerciseFactory()
    private val lightningRandom = Random.Default

    /** Opens the 60-second lightning round, unless it is bedtime or school time. */
    fun openLightning() {
        if (!isResting()) screen = Screen.Lightning
    }

    /** A quick question for the lightning round, avoiding the ones just asked. */
    fun lightningQuestion(recent: Set<String>): Exercise =
        LightningRound.question(data, lightningFactory, lightningRandom, recent)

    /** Saves the round and says whether it was a new record. */
    fun finishLightning(score: Int): Boolean {
        val (newData, record) = LightningRound.record(data, score)
        update(newData)
        play(if (record) Sound.STICKER else Sound.LEVEL_UP)
        return record
    }

    /** Spends a ticket and opens the memory game. */
    fun startMemoryGame() {
        val paid = Island.useTicket(data) ?: return
        update(paid)
        screen = Screen.Memory
    }

    /** Saves the result of a Pairs game. */
    fun finishMemoryGame(moves: Int) {
        update(Island.recordGame(data, moves))
        play(Sound.STICKER)
    }

    // ---------------------------------------------------------------- Family rewards and bedtime

    /** Adds a family reward that the child can earn with stars. */
    fun addGoal(title: String, stars: Int) = update(FamilyGoals.add(data, title, stars, now()))

    /** Deletes a family reward. */
    fun removeGoal(id: Long) = update(FamilyGoals.remove(data, id))

    /** The child asks for a reward they reached; the parent is told on this device if they want. */
    fun requestGoal(id: Long) {
        val goal = data.goals.firstOrNull { it.id == id } ?: return
        update(FamilyGoals.request(data, id, now()))
        play(Sound.STICKER)
        if (data.settings.parentNotifications) {
            ParentNotifier.notify(strings.notifyRewardTitle(data.child?.name.orEmpty(), goal.title), strings.notifyRewardBody)
        }
    }

    /** The parent gave a reached reward. */
    fun giveGoal(id: Long) = update(FamilyGoals.give(data, id, now()))

    /** Changes the bedtime hours, keeping the rest of the settings. */
    fun updateBedtime(transform: (Bedtime) -> Bedtime) = updateSettings { it.copy(bedtime = transform(it.bedtime)) }

    // ---------------------------------------------------------------- Sound and vibration

    /** Plays a sound effect, unless sounds are turned off. */
    fun play(sound: Sound) {
        if (appearance.sounds) sounds.play(sound)
    }

    /** True where the device can read questions aloud. */
    val canReadAloud: Boolean get() = speaker.isAvailable

    /** Reads a question and its options aloud, in the app's language. */
    fun readAloud(exercise: Exercise) {
        val spoken = exercise.spoken
        if (spoken != null) return speaker.speak(spoken, data.language)
        val options = (exercise.format as? AnswerFormat.MultipleChoice)?.options.orEmpty()
        speaker.speak(Speakable.of(exercise.prompt, options, data.language), data.language)
    }

    /** Stops the voice reading a question aloud. */
    fun stopReading() = speaker.stop()

    /** Changes theme, text size, sounds and other family-wide display options. */
    fun updateAppearance(transform: (Appearance) -> Appearance) = updateFamily(family.copy(appearance = transform(appearance)))


    // ---------------------------------------------------------------- Parent area and PIN

    /** Opens the parent area, asking for the PIN when there is one. */
    fun openParentArea() {
        screen = Screen.Pin(if (family.parentLock.hasPin) PinPurpose.ENTER else PinPurpose.CREATE)
    }

    /** The adult who opened the parent area with their own PIN, for the activity list. Null for the main PIN. */
    var guardianName: String? by mutableStateOf(null)
        private set

    /** Checks the PIN (the main one or another adult's); on success opens the parent area. */
    fun enterPin(pin: String): ParentPin.Check {
        val blocked = now() < family.parentLock.blockedUntilMillis
        val guardian = if (blocked) null else family.guardians.firstOrNull { ParentPin.matches(it.lock, pin) }
        if (guardian != null) {
            guardianName = guardian.name
            updateFamily(family.copy(parentLock = family.parentLock.copy(failedTries = 0)))
            screen = Screen.Parent
            return ParentPin.Check.Correct
        }
        guardianName = null
        val (result, lock) = ParentPin.check(family.parentLock, pin, now())
        updateFamily(family.copy(parentLock = lock))
        if (result == ParentPin.Check.Correct) screen = Screen.Parent
        return result
    }

    /** Saves a new parent PIN (only its salted hash) and opens the parent area. */
    fun createPin(pin: String) {
        updateFamily(family.copy(parentLock = ParentPin.set(pin)))
        screen = Screen.Parent
    }

    /** "Not now": enters the parent area without creating a PIN. */
    fun skipPin() {
        if (!family.parentLock.hasPin) screen = Screen.Parent
    }

    /** Back from "change PIN", which is only reachable from inside the parent area. */
    fun returnToParentArea() {
        if (screen == Screen.Pin(PinPurpose.CREATE) && family.parentLock.hasPin) screen = Screen.Parent
    }

    /** Asks for a new PIN from inside the parent area. */
    fun changePin() {
        screen = Screen.Pin(PinPurpose.CREATE)
    }

    /** Without the main PIN there is nothing to protect, so the other adults' PINs go too. */
    fun removePin() = updateFamily(family.copy(parentLock = family.parentLock.copy(pinHash = null, salt = "", failedTries = 0), guardians = emptyList()))

    /** Adds another adult with their own PIN. False when the name is empty, the PIN is not valid or already used. */
    fun addGuardian(name: String, pin: String): Boolean {
        val clean = name.trim().take(20)
        if (clean.isEmpty() || !ParentPin.isValid(pin) || !family.parentLock.hasPin || family.guardians.size >= Family.MAX_GUARDIANS) return false
        if (ParentPin.matches(family.parentLock, pin) || family.guardians.any { ParentPin.matches(it.lock, pin) }) return false
        updateFamily(family.copy(guardians = family.guardians + Guardian(now(), clean, ParentPin.set(pin))))
        return true
    }

    /** Removes another adult and their PIN. */
    fun removeGuardian(id: Long) = updateFamily(family.copy(guardians = family.guardians.filterNot { it.id == id }))

    /** "Forgot the PIN?": the adult questions were answered, so the old PIN is removed and a new one is asked for. */
    fun resetPin() {
        removePin()
        screen = Screen.Pin(PinPurpose.RECREATE)
    }

    /** Changes the active child's rules for earning play time. */
    fun updateSettings(transform: (ParentSettings) -> ParentSettings) =
        update(data.copy(settings = transform(data.settings)))

    /** Renames the active child. */
    fun updateChildName(name: String) {
        val child = data.child ?: return
        update(data.copy(child = child.copy(name = name)))
    }

    /** Changing the age also moves the child to the usual school year for that age. */
    fun updateAge(age: Int) {
        val child = data.child ?: return
        updateChild(child.copy(age = age, grade = Grades.forAge(age)))
    }

    /** Changes the school year; the next questions follow it. */
    fun updateGrade(grade: Int) {
        val child = data.child ?: return
        updateChild(child.copy(grade = grade))
    }

    /**
     * Levels are measured inside a school year, so a new school year starts every skill
     * on the first step of that year's ladder. The answer history is kept for the dashboard.
     */
    private fun updateChild(child: ChildProfile) {
        val gradeChanged = child.grade != data.child?.grade
        update(data.copy(child = child, skills = if (gradeChanged) emptyMap() else data.skills))
    }

    /** Keeps a parent's suggestion on the device, so they can see what they already sent. */
    fun addSuggestion(kind: SuggestionKind, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        updateFamily(family.copy(suggestions = family.suggestions + Suggestion(kind, clean, now())))
    }

    /** Gives extra play time on top of what is left, and logs it in the activity list. */
    fun grantMinutes(minutes: Int) {
        val start = maxOf(now(), liveUnlockedUntil())
        update(logged(data.copy(unlockedUntilMillis = start + minutes * PracticeCoordinator.MINUTE_MILLIS), ActivityKind.GIVEN, minutes))
        wasLocked = isLocked()
    }

    /** Ends the play time straight away, and logs it in the activity list. */
    fun lockNow() {
        update(logged(data.copy(unlockedUntilMillis = now()), ActivityKind.LOCKED))
        wasLocked = true
    }

    /** Replaces the active child's data. */
    private fun update(newData: AppData) {
        if (family.active == null) return
        // Changes that do not touch play time keep the gate's live value, which includes the pauses.
        val fresh = if (newData.unlockedUntilMillis != data.unlockedUntilMillis) newData else newData.copy(unlockedUntilMillis = liveUnlockedUntil())
        updateFamily(family.copy(children = family.children.toMutableList().also { it[family.activeChild] = fresh }))
    }

    private fun updateFamily(newFamily: Family) {
        family = newFamily
        repository.save(newFamily)
        syncGate()
    }

    /** Keeps the Android home-screen widget up to date. */
    private fun refreshWidget() {
        val child = data.child ?: return
        val daily = if (dailyChallengeDone()) strings.widgetDailyDone else strings.widgetDaily(strings.subjectName(dailySubject()))
        dev.playkey.data.updateHomeWidget(
            WidgetSnapshot(
                title = "PlayKey · ${child.name}",
                usableUntilMillis = usableUntil(),
                minutesLabel = strings.widgetMinutes,
                lockedLabel = strings.widgetLocked,
                dailyLine = daily,
                starsLine = strings.starsCount(stars()),
            ),
        )
    }

    private fun syncGate() {
        gate.onLockChanged(
            data.settings.deviceLockEnabled && data.isOnboarded,
            QuietTimes.usableUntil(data.settings, data.unlockedUntilMillis, now()),
        )
        if (gate.supportsGroupLimits) gate.setGroupLimits(data.settings.groupLimits.mapKeys { it.key.name })
        if (!isDemo) runCatching { refreshWidget() }
    }
}
