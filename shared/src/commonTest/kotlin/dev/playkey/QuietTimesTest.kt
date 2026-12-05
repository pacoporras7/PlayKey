package dev.playkey

import dev.playkey.engine.BedtimeRules
import dev.playkey.engine.QuietTimes
import dev.playkey.engine.SchoolRules
import dev.playkey.model.Bedtime
import dev.playkey.model.ParentSettings
import dev.playkey.model.SchoolTime
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QuietTimesTest {
    private val utc = TimeZone.UTC
    private val bedtime = Bedtime(enabled = true, startHour = 21, endHour = 7)
    private val school = SchoolTime(enabled = true, startHour = 9, endHour = 14)
    private val settings = ParentSettings(bedtime = bedtime, schoolTime = school)

    /** 7 December 2026 is a Monday. */
    private fun at(day: Int, hour: Int, minute: Int = 0): Long =
        LocalDateTime(2026, 12, day, hour, minute).toInstant(utc).toEpochMilliseconds()

    @Test
    fun bedtimeCrossesMidnight() {
        assertTrue(BedtimeRules.isBedtime(bedtime, at(7, 23), utc))
        assertTrue(BedtimeRules.isBedtime(bedtime, at(8, 6, 59), utc))
        assertFalse(BedtimeRules.isBedtime(bedtime, at(8, 7), utc))
        assertFalse(BedtimeRules.isBedtime(bedtime, at(7, 20, 59), utc))
    }

    @Test
    fun schoolOnlyOnSchoolDays() {
        assertTrue(SchoolRules.isSchoolTime(school, at(7, 10), utc))
        assertFalse(SchoolRules.isSchoolTime(school, at(7, 14), utc))
        // 12 December 2026 is a Saturday.
        assertFalse(SchoolRules.isSchoolTime(school, at(12, 10), utc))
    }

    @Test
    fun playTimeStopsWhenSchoolStarts() {
        assertEquals(at(7, 9), QuietTimes.usableUntil(settings, at(7, 10), at(7, 8), utc))
    }

    @Test
    fun playTimeStopsAtBedtime() {
        assertEquals(at(12, 21), QuietTimes.usableUntil(settings, at(12, 22), at(12, 20), utc))
    }

    @Test
    fun nothingIsUsableDuringQuietTimes() {
        assertEquals(at(7, 10), QuietTimes.usableUntil(settings, at(7, 11), at(7, 10), utc))
        assertEquals(at(7, 23), QuietTimes.usableUntil(settings, at(8, 1), at(7, 23), utc))
    }

    @Test
    fun timeOutsideQuietHoursIsUntouched() {
        assertEquals(at(7, 16), QuietTimes.usableUntil(settings, at(7, 16), at(7, 15), utc))
        assertEquals(at(7, 16), QuietTimes.usableUntil(ParentSettings(), at(7, 16), at(7, 15), utc))
    }
}
