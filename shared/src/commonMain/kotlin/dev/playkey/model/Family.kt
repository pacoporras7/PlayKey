package dev.playkey.model

import dev.playkey.data.Migrations
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * Everything PlayKey stores on a device: one [AppData] per child, plus what the whole
 * family shares (the parent PIN and how the app looks).
 *
 * [version] is always written, so a newer app can recognise and upgrade an older file
 * instead of losing the children's progress. See `Migrations`.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class Family(
    @EncodeDefault val version: Int = CURRENT_VERSION,
    val children: List<AppData> = emptyList(),
    val activeChild: Int = 0,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val parentLock: ParentLock = ParentLock(),
    val appearance: Appearance = Appearance(),
    /** Ideas and problems the parents wrote in "Ideas", newest last. */
    val suggestions: List<Suggestion> = emptyList(),
    /** True once the "how it works" tour has been shown, so it only appears on first install. */
    val tourSeen: Boolean = false,
    /** True once the parent area guide was finished or skipped. */
    val parentTourSeen: Boolean = false,
    /** Other adults who can open the parent area, each with their own PIN. */
    val guardians: List<Guardian> = emptyList(),
    /** Children whose progress was shared from another phone, to follow it here (read-only). */
    val followed: List<FollowedChild> = emptyList(),
) {
    val active: AppData? get() = children.getOrNull(activeChild)

    companion object {
        /** 1 = a single child (`playkey.data.v1`), 2 = families, difficulty ladder and stats. */
        const val CURRENT_VERSION = 2
        const val MAX_CHILDREN = 6
        const val MAX_GUARDIANS = 4
    }
}

/**
 * The parent PIN, stored only as a salted hash.
 * After [ParentLock.MAX_TRIES] wrong tries the PIN pad waits before accepting more.
 */
@Serializable
data class ParentLock(
    val pinHash: String? = null,
    val salt: String = "",
    val failedTries: Int = 0,
    val blockedUntilMillis: Long = 0,
) {
    val hasPin: Boolean get() = pinHash != null

    companion object {
        const val PIN_LENGTH = 4
        const val MAX_TRIES = 5
        const val BLOCK_MILLIS = 60_000L
    }
}

/** A child's progress received from another phone, as it was when shared. */
@Serializable
data class FollowedChild(val data: AppData, val sharedAtMillis: Long)

/** Another adult (a parent, a grandparent, a carer) with their own PIN. */
@Serializable
data class Guardian(val id: Long, val name: String, val lock: ParentLock)

/** Device-wide look and accessibility options. */
@Serializable
data class Appearance(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val textSize: TextSize = TextSize.NORMAL,
    /** Blue and orange instead of green and red, plus icons, for colour-blind children. */
    val colorBlind: Boolean = false,
    val sounds: Boolean = true,
    val vibration: Boolean = true,
    /** Read every question aloud as soon as it appears. */
    val readAloud: Boolean = false,
    /** Black on white (or white on black) with stronger borders, for low vision. */
    val highContrast: Boolean = false,
    /** No confetti, bouncing or sliding: calmer for children sensitive to motion. */
    val reduceMotion: Boolean = false,
)

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
enum class TextSize(val scale: Float) { NORMAL(1f), LARGE(1.15f), EXTRA_LARGE(1.3f) }

/** A parent's suggestion to improve PlayKey. */
@Serializable
data class Suggestion(val kind: SuggestionKind, val text: String, val createdAtMillis: Long)

@Serializable
enum class SuggestionKind { IDEA, PROBLEM, QUESTIONS, OTHER }
