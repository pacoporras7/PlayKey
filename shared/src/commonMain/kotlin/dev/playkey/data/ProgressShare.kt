package dev.playkey.data

import dev.playkey.model.AppData
import kotlinx.serialization.Serializable
import kotlin.io.encoding.Base64

/**
 * A child's progress as one line of text, to see it on another adult's phone without
 * any account or server: the child's device shares it (WhatsApp, email...), and the
 * other phone pastes it to see the weekly report and the activity, read-only.
 * Only what the report needs is sent, so the line stays short.
 */
object ProgressShare {
    const val PREFIX = "PLAYKEY-PROGRESS-1:"
    private const val ATTEMPTS = 250

    @Serializable
    private data class Payload(val data: AppData, val sharedAtMillis: Long)

    fun export(data: AppData, nowMillis: Long): String {
        val slim = data.copy(
            attempts = data.attempts.takeLast(ATTEMPTS),
            reviews = emptyList(),
            recentQuestions = emptyList(),
            fixes = data.fixes.filter { it.isFixed },
        )
        val json = storageJson.encodeToString(Payload.serializer(), Payload(slim, nowMillis))
        return PREFIX + Base64.encode(json.encodeToByteArray())
    }

    /** The child's data and when it was shared, or null when [text] is not a PlayKey progress line. */
    fun import(text: String): Pair<AppData, Long>? {
        val clean = text.filterNot { it.isWhitespace() }
        if (!clean.startsWith(PREFIX)) return null
        val json = runCatching { Base64.decode(clean.removePrefix(PREFIX)).decodeToString() }.getOrNull() ?: return null
        val payload = runCatching { storageJson.decodeFromString(Payload.serializer(), json) }.getOrNull() ?: return null
        if (payload.data.child == null) return null
        return payload.data to payload.sharedAtMillis
    }
}
