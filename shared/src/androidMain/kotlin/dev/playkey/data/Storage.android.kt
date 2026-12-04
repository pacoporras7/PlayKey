package dev.playkey.data

import android.content.Context

/** Holds the application context; call [init] from the Android `Application` or first `Activity`. */
object AndroidPlatform {
    internal lateinit var context: Context
        private set

    fun init(context: Context) {
        this.context = context.applicationContext
    }
}

private class SharedPreferencesStore(context: Context) : KeyValueStore {
    private val preferences = context.getSharedPreferences("playkey", Context.MODE_PRIVATE)

    override fun read(key: String): String? = preferences.getString(key, null)

    override fun write(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }
}

actual fun platformKeyValueStore(): KeyValueStore = SharedPreferencesStore(AndroidPlatform.context)

actual val platformName: String = "Android"
