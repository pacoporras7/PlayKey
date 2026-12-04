package dev.playkey

import dev.playkey.model.AppLanguage
import dev.playkey.sound.Speakable
import kotlin.test.Test
import kotlin.test.assertEquals

class SpeechTest {
    @Test
    fun mathsSymbolsAreReadAsWords() {
        assertEquals("7 por 8, ¿cuánto es?", Speakable.of("7 × 8 = ?", emptyList(), AppLanguage.SPANISH))
        assertEquals("12 divided by 3, what is it?", Speakable.of("12 ÷ 3 = ?", emptyList(), AppLanguage.ENGLISH))
    }

    @Test
    fun optionsAreReadAfterTheQuestion() {
        assertEquals("¿Cuál es un mamífero? Delfín, Tiburón o Pulpo.", Speakable.of("¿Cuál es un mamífero?", listOf("Delfín", "Tiburón", "Pulpo"), AppLanguage.SPANISH))
    }
}
