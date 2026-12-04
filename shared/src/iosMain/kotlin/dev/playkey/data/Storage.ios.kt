package dev.playkey.data

import platform.Foundation.NSUserDefaults

private class UserDefaultsStore : KeyValueStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun read(key: String): String? = defaults.stringForKey(key)

    override fun write(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }
}

actual fun platformKeyValueStore(): KeyValueStore = UserDefaultsStore()

actual val platformName: String = "iOS"
