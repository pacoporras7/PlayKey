package dev.playkey

import dev.playkey.data.Backup
import dev.playkey.model.AppData
import dev.playkey.model.AppLanguage
import dev.playkey.model.ChildProfile
import dev.playkey.model.ChildStats
import dev.playkey.model.Family
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BackupTest {
    @Test
    fun aBackupBringsBackEveryChildAndTheirStars() {
        val family = Family(
            children = listOf(AppData(child = ChildProfile("Ana", 8, 3), stats = ChildStats(totalCorrect = 42), stickers = mapOf("FIRST_STEP" to 5L))),
            language = AppLanguage.SPANISH,
        )
        val text = Backup.export(family)
        // Notes and email apps may wrap long lines: that must not break it.
        val restored = Backup.import(text.chunked(70).joinToString("\n"))
        assertEquals(family.copy(version = Family.CURRENT_VERSION), restored)
        assertEquals(42, restored?.children?.single()?.stats?.totalCorrect)
    }

    @Test
    fun anythingElseIsRejected() {
        assertNull(Backup.import("hola"))
        assertNull(Backup.import(Backup.PREFIX + "no-es-base64!!"))
        assertNull(Backup.import(Backup.export(Family()).dropLast(10)))
    }
}
