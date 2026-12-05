package dev.playkey

import dev.playkey.ui.formatCountdown
import kotlin.test.Test
import kotlin.test.assertEquals

class CountdownFormatTest {
    @Test
    fun minutesAndSecondsArePadded() {
        assertEquals("00:00", formatCountdown(0))
        assertEquals("00:09", formatCountdown(9_000))
        assertEquals("05:00", formatCountdown(300_000))
        assertEquals("59:59", formatCountdown(3_599_000))
    }

    @Test
    fun hoursAppearOnlyWhenNeeded() {
        assertEquals("1:00:00", formatCountdown(3_600_000))
        assertEquals("2:05:07", formatCountdown((2 * 3600 + 5 * 60 + 7) * 1000L))
    }

    @Test
    fun negativeTimeShowsZero() {
        assertEquals("00:00", formatCountdown(-5_000))
    }
}
