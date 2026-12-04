package dev.playkey.data

/**
 * What the Android home-screen widget shows, already in the app's language.
 * The widget works out the minutes left from [usableUntilMillis] each time it refreshes.
 */
data class WidgetSnapshot(
    val title: String,
    val usableUntilMillis: Long,
    /** "min of play" style label after the number of minutes. */
    val minutesLabel: String,
    val lockedLabel: String,
    val dailyLine: String,
    val starsLine: String,
)

/** Saves the snapshot and refreshes the widget. Only Android has a widget: elsewhere it does nothing. */
expect fun updateHomeWidget(snapshot: WidgetSnapshot)
