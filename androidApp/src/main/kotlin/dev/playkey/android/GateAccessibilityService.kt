package dev.playkey.android

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.LinearLayout
import android.widget.TextView
import dev.playkey.data.AndroidPlatform
import dev.playkey.data.FamilyRepository
import dev.playkey.data.ParentNotifier
import dev.playkey.data.platformKeyValueStore
import dev.playkey.i18n.Strings
import dev.playkey.i18n.stringsFor
import dev.playkey.model.AppLanguage

/**
 * Brings PlayKey back to the front when a blocked app (a game, TikTok, Instagram...) is opened
 * while play time is locked. Other apps (messages, camera, maps...) keep working.
 *
 * It also keeps the play-time clock: time only runs while a blocked app is in front,
 * and a banner warns the child when little time is left.
 *
 * It only reads the package name of the window that comes to the front; it never reads
 * screen content. The system settings are blocked too while locked, so the service cannot be switched off.
 */
class GateAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var foregroundPackage: String? = null

    /** Warnings already shown for the current play time, so each one appears once. */
    private val warned = mutableSetOf<Long>()
    private var banner: View? = null

    private var lastUsageTick = 0L

    /** Whether play time was locked at the last check (null before the first one). */
    private var wasLocked: Boolean? = null

    /** Also re-checks periodically, so time running out inside a game sends the child back. */
    private val periodicCheck = object : Runnable {
        override fun run() {
            notifyWhenTimeRunsOut()
            countGroupUsage()
            enforce()
            handler.postDelayed(this, CHECK_INTERVAL_MILLIS)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.post(periodicCheck)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        // The notification shade or the keyboard over a game does not mean the child left it.
        if (packageName in OVERLAYS) return
        // Our own warning banner appearing over the game is not the child leaving it.
        if (packageName == this.packageName && banner != null) return
        foregroundPackage = packageName
        GateState.setPlaying(this, isBlocked(packageName))
        enforce()
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(periodicCheck)
        hideBanner()
        super.onDestroy()
    }

    private fun isBlocked(packageName: String): Boolean =
        !isAllowed(packageName) && packageName in GateState.blockedApps(this)

    private fun enforce() {
        val current = foregroundPackage ?: return
        if (isAllowed(current)) return
        // The parent is setting things up: only the system settings open, never the games.
        if (current in ALWAYS_BLOCKED && GateState.inGrace(this)) return
        val blocked = current in ALWAYS_BLOCKED || current in GateState.blockedApps(this)
        if (!blocked) return
        if (!GateState.isLocked(this)) {
            val group = AppCatalog.groupOf(this, current)
            if (group == null || !GateState.isOverLimit(this, group)) {
                warnIfLow()
                return
            }
            // Play time is left, but today's minutes for this kind of app are used up.
            GateState.recordLimitHit(this, group)
            GateState.setPlaying(this, false)
            hideBanner()
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
            )
            return
        }
        if (current !in ALWAYS_BLOCKED) GateState.recordAttempt(this, appName(current))
        GateState.setPlaying(this, false)
        hideBanner()
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
        )
    }

    /** Adds the time since the last check to today's minutes of the kind of app being played. */
    private fun countGroupUsage() {
        val now = System.currentTimeMillis()
        val elapsed = now - lastUsageTick
        lastUsageTick = now
        val current = foregroundPackage ?: return
        if (elapsed !in 1..MAX_USAGE_TICK_MILLIS || !GateState.isEnabled(this) || GateState.isLocked(this, now)) return
        if (!isBlocked(current)) return
        val group = AppCatalog.groupOf(this, current) ?: return
        GateState.addUsage(this, group, elapsed, now)
    }

    /**
     * Tells the parent when play time runs out, if they turned notifications on.
     * Done here because PlayKey itself may be closed while the child plays.
     */
    private fun notifyWhenTimeRunsOut() {
        if (!GateState.isEnabled(this)) return
        val locked = GateState.isLocked(this)
        val ranOut = wasLocked == false && locked
        wasLocked = locked
        if (!ranOut) return
        runCatching {
            AndroidPlatform.init(this)
            val family = FamilyRepository(platformKeyValueStore()).load()
            val child = family.active ?: return
            if (!child.settings.parentNotifications) return
            val strings = stringsFor(family.language)
            ParentNotifier.notify(strings.notifyTimeUpTitle(child.child?.name.orEmpty()), strings.notifyTimeUpBody)
        }
    }

    /** Shows a banner when two minutes and thirty seconds of play time are left. */
    private fun warnIfLow() {
        if (!GateState.isEnabled(this)) return
        val left = GateState.unlockedUntil(this) - System.currentTimeMillis()
        // New time was earned: the warnings can come again.
        warned.removeAll { left > it + REARM_MARGIN_MILLIS }
        val threshold = WARNINGS.firstOrNull { left in 1..it && it !in warned } ?: return
        warned += WARNINGS.filter { it >= threshold }
        val strings = appStrings()
        showBanner(strings, if (threshold == TWO_MINUTES) strings.twoMinutesLeft else strings.thirtySecondsLeft)
    }

    /** The texts in the language the family chose in PlayKey, not the phone's language. */
    private fun appStrings(): Strings = runCatching {
        AndroidPlatform.init(this)
        stringsFor(FamilyRepository(platformKeyValueStore()).load().language)
    }.getOrDefault(stringsFor(AppLanguage.SPANISH))

    private fun showBanner(strings: Strings, left: String) {
        hideBanner()
        val dp = { value: Float -> TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics).toInt() }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), dp(14f), dp(20f), dp(14f))
            background = GradientDrawable().apply {
                cornerRadius = dp(22f).toFloat()
                colors = intArrayOf(0xFF5B5BD6.toInt(), 0xFF9B51E0.toInt())
                orientation = GradientDrawable.Orientation.LEFT_RIGHT
            }
            elevation = dp(8f).toFloat()
            addView(TextView(context).apply {
                text = strings.lowTimeTitle(left)
                setTextColor(0xFFFFFFFF.toInt())
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                typeface = Typeface.DEFAULT_BOLD
            })
            addView(TextView(context).apply {
                text = strings.lowTimeBody
                setTextColor(0xE6FFFFFF.toInt())
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            })
        }
        val params = WindowManager.LayoutParams(
            resources.displayMetrics.widthPixels - dp(32f),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(48f)
        }
        runCatching {
            (getSystemService(WINDOW_SERVICE) as WindowManager).addView(card, params)
            banner = card
            handler.postDelayed({ hideBanner() }, BANNER_MILLIS)
        }
    }

    private fun hideBanner() {
        val view = banner ?: return
        banner = null
        runCatching { (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(view) }
    }

    private fun appName(packageName: String): String = runCatching {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
    }.getOrDefault(packageName)

    private fun isAllowed(packageName: String): Boolean =
        packageName == this.packageName ||
            packageName in ALWAYS_ALLOWED ||
            packageName == homePackage()

    private fun homePackage(): String? = packageManager
        .resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)
        ?.activityInfo?.packageName

    companion object {
        private const val CHECK_INTERVAL_MILLIS = 2_000L

        /** A longer gap means the phone slept: that time is not counted as play. */
        private const val MAX_USAGE_TICK_MILLIS = 10_000L
        private const val BANNER_MILLIS = 5_000L
        private const val TWO_MINUTES = 2 * 60_000L
        private const val THIRTY_SECONDS = 30_000L
        private const val REARM_MARGIN_MILLIS = 10_000L
        private val WARNINGS = listOf(THIRTY_SECONDS, TWO_MINUTES)

        /** Settings stay closed while locked, so the child cannot switch the service off. */
        private val ALWAYS_BLOCKED = setOf("com.android.settings")

        /** Windows that cover an app for a moment without leaving it. */
        private val OVERLAYS = setOf("com.android.systemui")

        val ALWAYS_ALLOWED = setOf(
            "com.android.systemui",
            "com.android.dialer",
            "com.google.android.dialer",
            "com.android.phone",
            "com.android.emergency",
        )
    }
}
