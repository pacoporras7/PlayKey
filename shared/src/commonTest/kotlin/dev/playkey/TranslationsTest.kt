package dev.playkey

import dev.playkey.i18n.EnglishStrings
import dev.playkey.i18n.SpanishStrings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Both languages must offer the same pages, ideas and choices, so neither feels unfinished. */
class TranslationsTest {
    private val languages = listOf(EnglishStrings, SpanishStrings)

    @Test
    fun tourPagesHaveATitleAndABodyInBothLanguages() {
        for (strings in languages) {
            assertEquals(strings.tourTitles.size, strings.tourBodies.size)
            assertEquals(strings.parentTourTitles.size, strings.parentTourBodies.size)
        }
        assertEquals(EnglishStrings.tourTitles.size, SpanishStrings.tourTitles.size)
        assertEquals(EnglishStrings.parentTourTitles.size, SpanishStrings.parentTourTitles.size)
    }

    @Test
    fun rewardIdeasMatchAcrossLanguages() {
        assertEquals(EnglishStrings.goalIdeas.map { it.second }, SpanishStrings.goalIdeas.map { it.second })
        for (strings in languages) {
            assertTrue(strings.goalIdeas.all { (title, stars) -> title.isNotBlank() && stars > 0 })
        }
    }

    @Test
    fun noPageTextIsEmpty() {
        for (strings in languages) {
            val texts = strings.tourTitles + strings.tourBodies + strings.parentTourTitles + strings.parentTourBodies
            assertTrue(texts.all { it.isNotBlank() })
        }
    }
}
