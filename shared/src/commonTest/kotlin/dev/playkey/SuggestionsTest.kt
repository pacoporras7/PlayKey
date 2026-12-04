package dev.playkey

import dev.playkey.ui.mailto
import dev.playkey.ui.percentEncode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SuggestionsTest {
    @Test
    fun suggestionsAreSafeInsideAnEmailLink() {
        assertEquals("M%C3%A1s%20asignaturas%3A%20m%C3%BAsica%20%26%20arte%3F", percentEncode("Más asignaturas: música & arte?"))
        val link = mailto("Idea nueva", "línea 1\nlínea 2")
        assertTrue(link.startsWith("mailto:?subject=Idea%20nueva&body="))
        assertTrue("%0A" in link && ' ' !in link)
    }
}
