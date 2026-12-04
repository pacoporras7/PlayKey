package dev.playkey.data

import dev.playkey.model.AppData
import dev.playkey.model.Family
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Minimal persistent key-value storage, implemented natively on every platform. */
interface KeyValueStore {
    fun read(key: String): String?
    fun write(key: String, value: String)
}

/** Platform storage: SharedPreferences, NSUserDefaults, a file in the home folder or localStorage. */
expect fun platformKeyValueStore(): KeyValueStore

/** Human-readable platform name, shown in the parent area. */
expect val platformName: String

/** In-memory store for tests and previews. */
class MemoryKeyValueStore : KeyValueStore {
    private val values = mutableMapOf<String, String>()
    override fun read(key: String): String? = values[key]
    override fun write(key: String, value: String) {
        values[key] = value
    }
}

internal val storageJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = false
    allowStructuredMapKeys = true
}

/** Saves and loads one child's [AppData] as JSON (the version 1 format, still read for upgrades). */
class AppDataRepository(private val store: KeyValueStore) {
    fun load(): AppData = store.read(KEY)
        ?.let { runCatching { storageJson.decodeFromString(AppData.serializer(), it) }.getOrNull() }
        ?: AppData()

    fun save(data: AppData) {
        store.write(KEY, storageJson.encodeToString(AppData.serializer(), data))
    }

    internal companion object {
        const val KEY = "playkey.data.v1"
    }
}

/**
 * Saves and loads the whole [Family].
 *
 * - Every save first keeps the previous file as a backup, so a file damaged while writing
 *   (a crash, a full disk) falls back to the last good copy instead of a fresh start.
 * - Files from older versions are upgraded by [Migrations], including the single-child
 *   version 1 file, so updating the app never wipes the children's progress.
 */
class FamilyRepository(private val store: KeyValueStore) {

    fun load(): Family {
        decode(store.read(KEY))?.let { return it }
        decode(store.read(BACKUP_KEY))?.let { return it }
        val legacy = store.read(AppDataRepository.KEY)
            ?.let { runCatching { storageJson.decodeFromString(AppData.serializer(), it) }.getOrNull() }
        return if (legacy != null) Migrations.fromSingleChild(legacy) else Family()
    }

    fun save(family: Family) {
        store.read(KEY)?.let { previous -> if (decode(previous) != null) store.write(BACKUP_KEY, previous) }
        store.write(KEY, storageJson.encodeToString(Family.serializer(), family))
    }

    private fun decode(text: String?): Family? = decodeFamily(text)

    companion object {
        const val KEY = "playkey.family"
        const val BACKUP_KEY = "playkey.family.backup"
    }
}

/** Reads a saved [Family], upgrading older versions. Null when it is damaged or from a newer app. */
internal fun decodeFamily(text: String?): Family? {
    if (text.isNullOrBlank()) return null
    return runCatching {
        val version = storageJson.parseToJsonElement(text).jsonObject["version"]?.jsonPrimitive?.int ?: 1
        if (version > Family.CURRENT_VERSION) return null // written by a newer app: do not guess.
        Migrations.upgrade(storageJson.decodeFromString(Family.serializer(), text), version)
    }.getOrNull()
}

/** Step-by-step upgrades between saved versions. Each step only knows the one before it. */
object Migrations {
    fun fromSingleChild(data: AppData): Family = upgrade(
        Family(
            version = 1,
            children = if (data.isOnboarded) listOf(data) else emptyList(),
            language = data.language,
        ),
        fromVersion = 1,
    )

    fun upgrade(family: Family, fromVersion: Int): Family {
        var current = family
        if (fromVersion < 2) current = toVersion2(current)
        return current.copy(version = Family.CURRENT_VERSION)
    }

    /**
     * Version 2 added the difficulty ladder and running totals.
     * Ladder steps start from the rating each skill had already earned, and the
     * star count from the answers still in the history.
     */
    private fun toVersion2(family: Family): Family = family.copy(
        children = family.children.map { child ->
            child.copy(
                skills = child.skills.mapValues { (_, state) ->
                    if (state.answered == 0) state else state.copy(level = state.rating.toInt().coerceIn(1, 5))
                },
                stats = child.stats.copy(
                    totalCorrect = maxOf(child.stats.totalCorrect, child.attempts.count { it.correct }),
                ),
            )
        },
    )
}
