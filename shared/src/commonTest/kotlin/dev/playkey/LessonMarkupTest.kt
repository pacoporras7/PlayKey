package dev.playkey

import dev.playkey.content.Lessons
import kotlin.test.Test
import kotlin.test.assertEquals

class LessonMarkupTest {
    @Test
    fun plainTextIsOneSegment() {
        assertEquals(listOf("no marks" to false), Lessons.segments("no marks"))
    }

    @Test
    fun severalHighlightsAreSplitInOrder() {
        assertEquals(
            listOf("1" to true, " + " to false, "9" to true, " = 10" to false),
            Lessons.segments("[1] + [9] = 10"),
        )
    }

    @Test
    fun anUnclosedMarkIsKeptAsText() {
        assertEquals(listOf("2 [7" to false), Lessons.segments("2 [7"))
    }

    @Test
    fun emptyTextHasNoSegments() {
        assertEquals(emptyList(), Lessons.segments(""))
    }
}
