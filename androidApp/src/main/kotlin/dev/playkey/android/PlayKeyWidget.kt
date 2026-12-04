package dev.playkey.android

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import dev.playkey.data.WidgetStore

/**
 * Home-screen widget: the child's play time left and the challenge of the day.
 * PlayKey saves what to show (in the app's language) every time something changes;
 * the widget works out the minutes left when it refreshes, and asks to refresh again
 * when play time runs out. Tapping it opens PlayKey.
 */
class PlayKeyWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val prefs = context.getSharedPreferences(WidgetStore.PREFS, Context.MODE_PRIVATE)
        val until = livePlayTime(context, prefs.getLong(WidgetStore.UNTIL, 0L))
        val left = ((until - System.currentTimeMillis()) / 60_000L).toInt()
        val time = if (left > 0) "$left ${prefs.getString(WidgetStore.MINUTES, "min")}" else prefs.getString(WidgetStore.LOCKED, "PlayKey").orEmpty()
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_playkey).apply {
                setTextViewText(R.id.widget_title, prefs.getString(WidgetStore.TITLE, "PlayKey"))
                setTextViewText(R.id.widget_time, time)
                setTextViewText(R.id.widget_daily, prefs.getString(WidgetStore.DAILY, ""))
                setTextViewText(R.id.widget_stars, prefs.getString(WidgetStore.STARS, ""))
                if (open != null) setOnClickPendingIntent(R.id.widget_root, open)
            }
            manager.updateAppWidget(id, views)
        }
        if (left > 0) scheduleRefresh(context, until)
    }

    /** With device lock on, play time only runs inside blocked apps, so the gate knows the real end. */
    private fun livePlayTime(context: Context, saved: Long): Long =
        if (GateState.isEnabled(context)) GateState.unlockedUntil(context) else saved

    private fun scheduleRefresh(context: Context, at: Long) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        alarms.set(AlarmManager.RTC, at + 1_000L, refreshIntent(context))
    }

    companion object {
        fun refreshIntent(context: Context): PendingIntent {
            val provider = ComponentName(context, PlayKeyWidget::class.java)
            val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(provider)
            val intent = Intent(context, PlayKeyWidget::class.java)
                .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            return PendingIntent.getBroadcast(context, 7, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
    }
}
