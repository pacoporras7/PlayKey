package dev.playkey.android

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Build
import android.provider.Telephony
import dev.playkey.gate.GateApp
import dev.playkey.model.AppGroup

/** The apps installed on the phone, and which ones distract a child the most. */
object AppCatalog {

    /** Well-known games, social networks and video apps, blocked by default. */
    private val KNOWN_DISTRACTIONS = setOf(
        "com.zhiliaoapp.musically", "com.ss.android.ugc.trill", // TikTok
        "com.instagram.android", "com.instagram.barcelona", // Instagram, Threads
        "com.google.android.youtube", "com.google.android.apps.youtube.kids",
        "com.snapchat.android", "com.facebook.katana", "com.facebook.lite", "com.twitter.android", "com.reddit.frontpage",
        "com.pinterest", "com.bereal.ft", "tv.twitch.android.app", "com.discord", "com.netflix.mediaclient",
        "com.disney.disneyplus", "com.amazon.avod.thirdpartyclient", "com.roblox.client", "com.mojang.minecraftpe",
        "com.supercell.brawlstars", "com.supercell.clashroyale", "com.supercell.clashofclans", "com.supercell.squad",
        "com.epicgames.fortnite", "com.innersloth.spacemafia", "com.king.candycrushsaga", "com.kiloo.subwaysurf",
        "com.miHoYo.GenshinImpact", "com.activision.callofduty.shooter", "com.tencent.ig", "com.dts.freefireth",
        "com.android.vending", // Play Store: no installing new games while locked
    )

    /** Messages and calls: Android files some of them as "social", but a child must always be able to reach family. */
    private val COMMUNICATION = setOf(
        "com.google.android.apps.messaging", "com.android.mms", "com.samsung.android.messaging",
        "com.google.android.apps.tachyon", "com.google.android.contacts", "com.android.contacts",
    )

    private val KNOWN_VIDEO = setOf(
        "com.google.android.youtube", "com.google.android.apps.youtube.kids", "com.netflix.mediaclient",
        "com.disney.disneyplus", "com.amazon.avod.thirdpartyclient", "tv.twitch.android.app",
    )

    private val KNOWN_SOCIAL = setOf(
        "com.zhiliaoapp.musically", "com.ss.android.ugc.trill", "com.instagram.android", "com.instagram.barcelona",
        "com.snapchat.android", "com.facebook.katana", "com.facebook.lite", "com.twitter.android", "com.reddit.frontpage",
        "com.pinterest", "com.bereal.ft", "com.discord",
    )

    private val groups = mutableMapOf<String, AppGroup?>()

    /** Games, videos or social networks, for the daily limit of each kind. Null for anything else. */
    @Suppress("DEPRECATION")
    fun groupOf(context: Context, packageName: String): AppGroup? = groups.getOrPut(packageName) {
        when (packageName) {
            in KNOWN_VIDEO -> return@getOrPut AppGroup.VIDEO
            in KNOWN_SOCIAL -> return@getOrPut AppGroup.SOCIAL
        }
        val info = runCatching { context.packageManager.getApplicationInfo(packageName, 0) }.getOrNull() ?: return@getOrPut null
        when {
            info.flags and ApplicationInfo.FLAG_IS_GAME != 0 -> AppGroup.GAMES
            Build.VERSION.SDK_INT < Build.VERSION_CODES.O -> null
            info.category == ApplicationInfo.CATEGORY_GAME -> AppGroup.GAMES
            info.category == ApplicationInfo.CATEGORY_VIDEO -> AppGroup.VIDEO
            info.category == ApplicationInfo.CATEGORY_SOCIAL -> AppGroup.SOCIAL
            else -> null
        }
    }

    private var cachedSuggestions: Set<String>? = null
    private var cachedAt = 0L

    fun installed(context: Context): List<GateApp> {
        val pm = context.packageManager
        val smsApp = Telephony.Sms.getDefaultSmsPackage(context)
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(launcher, 0)
            .map { it.activityInfo.applicationInfo }
            .distinctBy { it.packageName }
            .filter { it.packageName != context.packageName && it.packageName !in GateAccessibilityService.ALWAYS_ALLOWED }
            .map { info -> GateApp(info.packageName, pm.getApplicationLabel(info).toString(), isDistraction(info, smsApp)) }
            .sortedWith(compareByDescending<GateApp> { it.suggested }.thenBy { it.name.lowercase() })
    }

    /** The apps blocked when the parent has not chosen yet. Cached for a minute: the service asks often. */
    fun suggested(context: Context, now: Long = System.currentTimeMillis()): Set<String> {
        val cached = cachedSuggestions
        if (cached != null && now - cachedAt < CACHE_MILLIS) return cached
        return installed(context).filter { it.suggested }.map { it.id }.toSet().also {
            cachedSuggestions = it
            cachedAt = now
        }
    }

    @Suppress("DEPRECATION")
    private fun isDistraction(info: ApplicationInfo, smsApp: String?): Boolean {
        if (info.packageName in KNOWN_DISTRACTIONS) return true
        if (info.packageName in COMMUNICATION || info.packageName == smsApp) return false
        if (info.flags and ApplicationInfo.FLAG_IS_GAME != 0) return true
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            info.category in setOf(ApplicationInfo.CATEGORY_GAME, ApplicationInfo.CATEGORY_SOCIAL, ApplicationInfo.CATEGORY_VIDEO)
    }

    private const val CACHE_MILLIS = 60_000L
}
