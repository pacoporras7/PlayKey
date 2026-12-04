package dev.playkey.data

import dev.playkey.model.Family
import kotlin.io.encoding.Base64

/**
 * A backup of the whole family as one line of text, so it can be kept anywhere
 * (a note, an email to yourself) and pasted on a new device. Base64 keeps email
 * and notes apps from changing quotes or line breaks.
 */
object Backup {
    const val PREFIX = "PLAYKEY-BACKUP-1:"

    fun export(family: Family): String =
        PREFIX + Base64.encode(storageJson.encodeToString(Family.serializer(), family).encodeToByteArray())

    /** The family in [text], or null when it is not a complete PlayKey backup. */
    fun import(text: String): Family? {
        val clean = text.filterNot { it.isWhitespace() }
        if (!clean.startsWith(PREFIX)) return null
        val json = runCatching { Base64.decode(clean.removePrefix(PREFIX)).decodeToString() }.getOrNull() ?: return null
        return decodeFamily(json)
    }
}

/** Opens the system share sheet with [text], where there is one. Returns false where sharing is not available. */
expect fun shareText(subject: String, text: String): Boolean

/** Whether [shareText] can open a share sheet on this platform. */
expect val canShareText: Boolean
