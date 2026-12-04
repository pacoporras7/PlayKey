package dev.playkey.data

/** No notifications here yet: the parent sees the activity list in the parent area. */
actual object ParentNotifier {
    actual val isSupported: Boolean = false
    actual fun hasPermission(): Boolean = false
    actual fun openSettings() = Unit
    actual fun notify(title: String, body: String) = Unit
}
