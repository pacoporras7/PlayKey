package dev.playkey.data

/**
 * Notifications for the parent on this device: play time earned or used up.
 * Only Android posts them for now; elsewhere [isSupported] is false and the parent
 * sees the same events in the activity list of the parent area.
 */
expect object ParentNotifier {
    val isSupported: Boolean
    fun hasPermission(): Boolean
    /** Opens the system screen where notifications are allowed for PlayKey. */
    fun openSettings()
    fun notify(title: String, body: String)
}
