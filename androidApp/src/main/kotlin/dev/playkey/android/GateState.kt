package dev.playkey.android

import android.content.Context
import android.content.SharedPreferences
import dev.playkey.model.AppGroup

/**
 * Lock state shared between the app and [GateAccessibilityService].
 * The service runs in the same process but may start before the UI, so the values live in SharedPreferences.
 *
 * Play time only runs while the child is inside a blocked app (a game, TikTok...).
 * Whenever they are elsewhere (PlayKey, the home screen, messages), the clock is paused:
 * [PAUSED_AT] remembers when, and the end of play time moves forward by the paused time.
 */
object GateState {
    private const val FILE = "playkey_gate"
    private const val ENABLED = "enabled"
    private const val UNLOCKED_UNTIL = "unlocked_until"
    private const val PAUSED_AT = "paused_at"
    private const val PLAYING = "playing"
    private const val GRACE_UNTIL = "grace_until"
    private const val BLOCKED = "blocked_apps"
    private const val CHOSEN = "blocked_chosen"
    private const val ATTEMPT_APP = "attempt_app"
    private const val ATTEMPT_AT = "attempt_at"

    private const val USAGE_DAY = "usage_day"
    private const val LIMIT_HIT = "limit_hit"
    private const val LIMIT_HIT_AT = "limit_hit_at"

    /** A blocked-app attempt older than this is not shown any more. */
    private const val ATTEMPT_FRESH_MILLIS = 20_000L

    private fun preferences(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Called by the app when the rules or the earned time change. The app itself is never "playing". */
    fun write(context: Context, enabled: Boolean, unlockedUntilMillis: Long, now: Long = System.currentTimeMillis()) {
        val preferences = preferences(context)
        val playing = preferences.getBoolean(PLAYING, false)
        preferences.edit()
            .putBoolean(ENABLED, enabled)
            .putLong(UNLOCKED_UNTIL, unlockedUntilMillis)
            .putLong(PAUSED_AT, if (playing) -1 else now)
            .apply()
    }

    fun isEnabled(context: Context): Boolean = preferences(context).getBoolean(ENABLED, false)

    /** When play time ends, counting the paused time up to [now]. */
    fun unlockedUntil(context: Context, now: Long = System.currentTimeMillis()): Long {
        val preferences = preferences(context)
        val until = preferences.getLong(UNLOCKED_UNTIL, 0)
        val pausedAt = preferences.getLong(PAUSED_AT, -1)
        // Time that had already run out when the clock was paused stays run out.
        return if (pausedAt >= 0 && until > pausedAt) until + (now - pausedAt) else until
    }

    /** The service tells whether a blocked app (one that spends play time) is in front. */
    fun setPlaying(context: Context, playing: Boolean, now: Long = System.currentTimeMillis()) {
        val preferences = preferences(context)
        if (preferences.getBoolean(PLAYING, false) == playing) return
        val editor = preferences.edit().putBoolean(PLAYING, playing)
        if (playing) {
            // Fold the pause into the end time and let the clock run.
            editor.putLong(UNLOCKED_UNTIL, unlockedUntil(context, now)).putLong(PAUSED_AT, -1)
        } else {
            editor.putLong(PAUSED_AT, now)
        }
        editor.apply()
    }

    fun isPlaying(context: Context): Boolean = preferences(context).getBoolean(PLAYING, false)

    /**
     * Lets a parent use system settings for a short while, e.g. to grant the accessibility permission.
     * It only opens the settings: games and other blocked apps stay locked.
     */
    fun grantGrace(context: Context, millis: Long, now: Long = System.currentTimeMillis()) {
        preferences(context).edit()
            .putLong(GRACE_UNTIL, now + millis)
            .apply()
    }

    /** The apps the parent chose to block, or null if they have not chosen yet (then the suggestions apply). */
    fun chosenApps(context: Context): Set<String>? {
        val preferences = preferences(context)
        if (!preferences.getBoolean(CHOSEN, false)) return null
        return preferences.getStringSet(BLOCKED, emptySet()).orEmpty().toSet()
    }

    fun chooseApps(context: Context, ids: Set<String>) {
        preferences(context).edit()
            .putBoolean(CHOSEN, true)
            .putStringSet(BLOCKED, ids)
            .apply()
    }

    /** What is blocked right now: the parent's choice, or games and social apps by default. */
    fun blockedApps(context: Context): Set<String> = chosenApps(context) ?: AppCatalog.suggested(context)

    /** Whether the parent's short window to use system settings is still open. */
    fun inGrace(context: Context, now: Long = System.currentTimeMillis()): Boolean =
        now < preferences(context).getLong(GRACE_UNTIL, 0)

    fun isLocked(context: Context, now: Long = System.currentTimeMillis()): Boolean =
        isEnabled(context) && now >= unlockedUntil(context, now)

    // ------------------------------------------------------------ Daily limits per kind of app

    fun setLimits(context: Context, limits: Map<String, Int>) {
        val editor = preferences(context).edit()
        AppGroup.entries.forEach { editor.putInt("limit_${it.name}", limits[it.name] ?: 0) }
        editor.apply()
    }

    /** Daily minutes for [group], or 0 for no limit. */
    fun limitMinutes(context: Context, group: AppGroup): Int = preferences(context).getInt("limit_${group.name}", 0)

    private fun today(now: Long): String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(java.util.Date(now))

    /** Milliseconds spent today in apps of [group]. Starts again at zero each day. */
    fun usedMillis(context: Context, group: AppGroup, now: Long = System.currentTimeMillis()): Long {
        val preferences = preferences(context)
        if (preferences.getString(USAGE_DAY, null) != today(now)) return 0
        return preferences.getLong("used_${group.name}", 0)
    }

    fun addUsage(context: Context, group: AppGroup, millis: Long, now: Long = System.currentTimeMillis()) {
        val preferences = preferences(context)
        val editor = preferences.edit()
        if (preferences.getString(USAGE_DAY, null) != today(now)) {
            editor.putString(USAGE_DAY, today(now))
            AppGroup.entries.forEach { editor.putLong("used_${it.name}", 0) }
        }
        editor.putLong("used_${group.name}", usedMillis(context, group, now) + millis).apply()
    }

    fun isOverLimit(context: Context, group: AppGroup, now: Long = System.currentTimeMillis()): Boolean {
        val limit = limitMinutes(context, group)
        return limit > 0 && usedMillis(context, group, now) >= limit * 60_000L
    }

    fun recordLimitHit(context: Context, group: AppGroup, now: Long = System.currentTimeMillis()) {
        preferences(context).edit().putString(LIMIT_HIT, group.name).putLong(LIMIT_HIT_AT, now).apply()
    }

    fun takeLimitHit(context: Context, now: Long = System.currentTimeMillis()): String? {
        val preferences = preferences(context)
        val group = preferences.getString(LIMIT_HIT, null) ?: return null
        val at = preferences.getLong(LIMIT_HIT_AT, 0)
        preferences.edit().remove(LIMIT_HIT).remove(LIMIT_HIT_AT).apply()
        return group.takeIf { now - at in 0..ATTEMPT_FRESH_MILLIS }
    }

    /** Remembers the blocked app the child tried to open, so PlayKey can explain why it came back. */
    fun recordAttempt(context: Context, appName: String, now: Long = System.currentTimeMillis()) {
        preferences(context).edit().putString(ATTEMPT_APP, appName).putLong(ATTEMPT_AT, now).apply()
    }

    /** The last attempt, once, if it just happened. */
    fun takeAttempt(context: Context, now: Long = System.currentTimeMillis()): String? {
        val preferences = preferences(context)
        val app = preferences.getString(ATTEMPT_APP, null) ?: return null
        val at = preferences.getLong(ATTEMPT_AT, 0)
        preferences.edit().remove(ATTEMPT_APP).remove(ATTEMPT_AT).apply()
        return app.takeIf { now - at in 0..ATTEMPT_FRESH_MILLIS }
    }
}
