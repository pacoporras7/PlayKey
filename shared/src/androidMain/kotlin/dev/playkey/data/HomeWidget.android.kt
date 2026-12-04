package dev.playkey.data

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent

/** Shared preferences the widget (in the Android app module) reads. */
object WidgetStore {
    const val PREFS = "playkey_widget"
    const val TITLE = "title"
    const val UNTIL = "until"
    const val MINUTES = "minutes_label"
    const val LOCKED = "locked_label"
    const val DAILY = "daily"
    const val STARS = "stars"
    const val PROVIDER = "dev.playkey.android.PlayKeyWidget"
}

private var last: WidgetSnapshot? = null

actual fun updateHomeWidget(snapshot: WidgetSnapshot) {
    if (snapshot == last) return
    last = snapshot
    val context = runCatching { AndroidPlatform.context }.getOrNull() ?: return
    context.getSharedPreferences(WidgetStore.PREFS, 0).edit()
        .putString(WidgetStore.TITLE, snapshot.title)
        .putLong(WidgetStore.UNTIL, snapshot.usableUntilMillis)
        .putString(WidgetStore.MINUTES, snapshot.minutesLabel)
        .putString(WidgetStore.LOCKED, snapshot.lockedLabel)
        .putString(WidgetStore.DAILY, snapshot.dailyLine)
        .putString(WidgetStore.STARS, snapshot.starsLine)
        .apply()
    val provider = ComponentName(context.packageName, WidgetStore.PROVIDER)
    val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(provider)
    if (ids.isEmpty()) return
    context.sendBroadcast(
        Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).setComponent(provider).putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
    )
}
