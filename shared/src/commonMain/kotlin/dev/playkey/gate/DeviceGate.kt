package dev.playkey.gate

/** How strongly a platform can keep other apps closed while play time is locked. */
enum class GateMode {
    /** Android: an accessibility service brings PlayKey back over any other app. */
    SYSTEM_WIDE,

    /** Desktop: the PlayKey window goes full screen and stays on top. */
    KIOSK_WINDOW,

    /** iOS: Apple's Screen Time shields the apps and categories the parent chose. */
    SCREEN_TIME,

    /** Web: PlayKey is the gate; pair it with browser limits. */
    IN_APP,
}

/** An installed app a parent can choose to block. */
data class GateApp(
    val id: String,
    val name: String,
    /** Games, social networks and video apps: blocked unless the parent says otherwise. */
    val suggested: Boolean,
)

/**
 * Platform hook that enforces the lock outside the app.
 *
 * Shared code decides *when* the device is locked; each platform decides *how*.
 */
interface DeviceGate {
    val mode: GateMode

    /** True when the platform permission needed for [mode] has been granted. */
    fun isReady(): Boolean = true

    /** Opens the system screen where the parent grants the permission. */
    fun openSetup() {}

    /** Called whenever the lock rules or the unlocked-until time change. */
    fun onLockChanged(enabled: Boolean, unlockedUntilMillis: Long) {}

    /** Apps installed on the device that the parent can pick from (Android). Empty if the platform has its own picker. */
    fun installedApps(): List<GateApp> = emptyList()

    /** Ids of the apps blocked while play time is locked. */
    fun blockedApps(): Set<String> = emptySet()

    fun setBlockedApps(ids: Set<String>) {}

    /** True when the platform shows its own picker for apps and categories (iOS Screen Time). */
    val hasSystemPicker: Boolean get() = false

    /** Opens the platform's own picker. */
    fun openSystemPicker() {}

    /** How many apps (and, on iOS, categories) are blocked while play time is locked. */
    fun blockedCount(): Int = blockedApps().size

    /**
     * When the platform only spends play time while the child is inside a blocked app (Android),
     * the moment play time really ends, counting the pauses. Null when play time runs on the clock.
     */
    fun effectiveUnlockedUntil(nowMillis: Long): Long? = null

    /** The name of the blocked app the child just tried to open, returned once. */
    fun takeBlockedAttempt(): String? = null

    /** True when the platform can limit games, videos and social apps separately each day (Android). */
    val supportsGroupLimits: Boolean get() = false

    /** Daily minutes per [dev.playkey.model.AppGroup] name. Missing or 0 means no limit. */
    fun setGroupLimits(limits: Map<String, Int>) {}

    /** Minutes already used today in apps of [group] (an [dev.playkey.model.AppGroup] name). */
    fun usedTodayMinutes(group: String): Int = 0

    /** The [dev.playkey.model.AppGroup] name whose daily limit the child just hit, returned once. */
    fun takeLimitReached(): String? = null
}

/** Gate for platforms without system-wide enforcement. */
object InAppGate : DeviceGate {
    override val mode: GateMode = GateMode.IN_APP
}
