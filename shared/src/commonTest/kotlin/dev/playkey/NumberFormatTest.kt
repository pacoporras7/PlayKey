package dev.playkey

import dev.playkey.i18n.formatLevel
import dev.playkey.i18n.oneDecimal
import dev.playkey.i18n.percent
import kotlin.test.Test
import kotlin.test.assertEquals

class NumberFormatTest {
    @Test
    fun percentRoundsToTheNearestWholeNumber() {
        assertEquals(83, percent(0.834))
        assertEquals(84, percent(0.836))
        assertEquals(0, percent(0.0))
        assertEquals(100, percent(1.0))
    }

    @Test
    fun oneDecimalKeepsTheSignOfSmallNegativeNumbers() {
        assertEquals("2.5", oneDecimal(2.46))
        assertEquals("0.0", oneDecimal(0.0))
        assertEquals("-0.5", oneDecimal(-0.5))
        assertEquals("-1.2", oneDecimal(-1.2))
    }

    @Test
    fun levelIsAlwaysBetweenOneAndFive() {
        assertEquals(1, formatLevel(0.2))
        assertEquals(3, formatLevel(3.9))
        assertEquals(5, formatLevel(7.0))
    }
}
