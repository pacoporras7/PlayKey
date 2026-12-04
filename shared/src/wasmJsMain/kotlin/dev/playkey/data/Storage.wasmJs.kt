package dev.playkey.data

import kotlinx.browser.localStorage

private class LocalStorageStore : KeyValueStore {
    override fun read(key: String): String? = localStorage.getItem(key)

    override fun write(key: String, value: String) {
        localStorage.setItem(key, value)
    }
}

actual fun platformKeyValueStore(): KeyValueStore = LocalStorageStore()

actual val platformName: String = "Web (Kotlin/Wasm)"

/** No share sheet here: the backup is copied to the clipboard instead. */
actual val canShareText: Boolean = false

actual fun shareText(subject: String, text: String): Boolean = false
