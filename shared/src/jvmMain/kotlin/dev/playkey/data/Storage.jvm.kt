package dev.playkey.data

import java.io.File

private class FileStore(private val directory: File) : KeyValueStore {
    override fun read(key: String): String? = file(key).takeIf { it.exists() }?.readText()

    override fun write(key: String, value: String) {
        directory.mkdirs()
        val target = file(key)
        val temporary = File(directory, "${target.name}.tmp")
        temporary.writeText(value)
        if (!temporary.renameTo(target)) {
            target.delete()
            temporary.renameTo(target)
        }
    }

    private fun file(key: String) = File(directory, key.replace(Regex("[^A-Za-z0-9._-]"), "_") + ".json")
}

actual fun platformKeyValueStore(): KeyValueStore =
    FileStore(File(System.getProperty("user.home"), ".playkey"))

actual val platformName: String = "Desktop (${System.getProperty("os.name")})"

/** No share sheet here: the backup is copied to the clipboard instead. */
actual val canShareText: Boolean = false

actual fun shareText(subject: String, text: String): Boolean = false
