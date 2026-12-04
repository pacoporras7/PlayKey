package dev.playkey.android

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import dev.playkey.gate.DeviceGate
import dev.playkey.gate.GateApp
import dev.playkey.gate.GateMode
import dev.playkey.model.AppGroup

/** Android implementation of the shared [DeviceGate], backed by [GateAccessibilityService]. */
class AndroidAccessibilityGate(context: Context) : DeviceGate {
    private val context = context.applicationContext

    override val mode = GateMode.SYSTEM_WIDE

    override fun isReady(): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ).orEmpty()
        val service = ComponentName(context, GateAccessibilityService::class.java).flattenToString()
        return enabled.split(':').any { it.equals(service, ignoreCase = true) }
    }

    override fun openSetup() {
        GateState.grantGrace(context, SETUP_GRACE_MILLIS)
        context.startActivity(
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    override fun onLockChanged(enabled: Boolean, unlockedUntilMillis: Long) {
        GateState.write(context, enabled, unlockedUntilMillis)
    }

    /** Play time pauses outside the blocked apps, but only while the service is on to notice it. */
    override fun effectiveUnlockedUntil(nowMillis: Long): Long? =
        if (GateState.isEnabled(context) && isReady()) GateState.unlockedUntil(context, nowMillis) else null

    override fun takeBlockedAttempt(): String? = GateState.takeAttempt(context)

    override val supportsGroupLimits: Boolean = true

    override fun setGroupLimits(limits: Map<String, Int>) = GateState.setLimits(context, limits)

    override fun usedTodayMinutes(group: String): Int =
        AppGroup.entries.firstOrNull { it.name == group }?.let { (GateState.usedMillis(context, it) / 60_000L).toInt() } ?: 0

    override fun takeLimitReached(): String? = GateState.takeLimitHit(context)

    override fun installedApps(): List<GateApp> = AppCatalog.installed(context)

    override fun blockedApps(): Set<String> = GateState.blockedApps(context)

    override fun setBlockedApps(ids: Set<String>) = GateState.chooseApps(context, ids)

    private companion object {
        const val SETUP_GRACE_MILLIS = 3 * 60_000L
    }
}
