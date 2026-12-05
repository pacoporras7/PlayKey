package dev.playkey

import dev.playkey.data.FamilyRepository
import dev.playkey.data.MemoryKeyValueStore
import dev.playkey.model.AppLanguage
import dev.playkey.model.Family
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class StorageSafetyTest {
    @Test
    fun aDamagedFileFallsBackToTheLastGoodCopy() {
        val store = MemoryKeyValueStore()
        val repository = FamilyRepository(store)
        repository.save(Family(language = AppLanguage.SPANISH))
        repository.save(Family(language = AppLanguage.ENGLISH))
        store.write(FamilyRepository.KEY, "{ this is not json")

        assertEquals(AppLanguage.SPANISH, repository.load().language)
    }

    @Test
    fun aDamagedFileIsNeverKeptAsTheBackup() {
        val store = MemoryKeyValueStore()
        val repository = FamilyRepository(store)
        repository.save(Family(language = AppLanguage.SPANISH))
        repository.save(Family(language = AppLanguage.ENGLISH))
        store.write(FamilyRepository.KEY, "broken")
        repository.save(Family(language = AppLanguage.ENGLISH))

        val backup = assertNotNull(store.read(FamilyRepository.BACKUP_KEY))
        assertTrue("SPANISH" in backup)
        assertTrue("broken" !in backup)
    }

    @Test
    fun aFileFromANewerAppIsNotGuessed() {
        val store = MemoryKeyValueStore()
        store.write(FamilyRepository.KEY, """{"version":${Family.CURRENT_VERSION + 1},"language":"SPANISH"}""")

        assertEquals(Family(), FamilyRepository(store).load())
    }

    @Test
    fun nothingSavedStartsAnEmptyFamily() {
        assertEquals(Family(), FamilyRepository(MemoryKeyValueStore()).load())
    }
}
