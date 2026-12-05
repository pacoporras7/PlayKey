package dev.playkey

import dev.playkey.model.Avatar
import dev.playkey.model.Buddy
import dev.playkey.model.Hat
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class BuddyTest {
    @Test
    fun savesFromBeforeTheChoiceLoadAsBip() {
        val old = Json.decodeFromString(Avatar.serializer(), """{"color":2,"hat":"CAP"}""")
        assertEquals(Buddy.BIP, old.buddy)
        assertEquals(Hat.CAP, old.hat)
    }

    @Test
    fun theChosenBuddyIsSaved() {
        val avatar = Avatar(color = 3, buddy = Buddy.BUP)
        val text = Json.encodeToString(Avatar.serializer(), avatar)
        assertEquals(avatar, Json.decodeFromString(Avatar.serializer(), text))
    }

    @Test
    fun everyBuddyHasItsOwnName() {
        assertEquals(listOf("Bip", "Bop", "Bup"), Buddy.entries.map { it.displayName })
    }
}
