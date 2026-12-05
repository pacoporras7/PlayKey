package dev.playkey

import dev.playkey.engine.BedtimeRules
import dev.playkey.engine.InsightsAnalyzer
import dev.playkey.model.AppData
import dev.playkey.model.Bedtime
import dev.playkey.model.SessionRecord
import dev.playkey.model.Subject
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals

/** Spain moves the clocks forward on 29 March 2026 (that day has 23 hours) and back on 25 October (25 hours). */
class DaylightSavingTest {
    private val madrid = TimeZone.of("Europe/Madrid")
    private val insights = InsightsAnalyzer(madrid)

    private fun at(month: Int, day: Int, hour: Int, minute: Int = 0): Long =
        LocalDateTime(2026, month, day, hour, minute).toInstant(madrid).toEpochMilliseconds()

    private fun session(millis: Long) = SessionRecord(Subject.MATH, millis, 6, 5, 1.0, 1.2, 10, true)

    @Test
    fun theStreakDoesNotSkipTheShortDay() {
        val data = AppData(sessions = listOf(session(at(3, 29, 18)), session(at(3, 30, 0, 20))))
        assertEquals(2, insights.streakDays(data, at(3, 30, 0, 30)))
    }

    @Test
    fun theWeekChartShowsSevenConsecutiveDays() {
        val days = insights.report(AppData(), at(3, 30, 0, 30)).dailyAccuracy.map { it.date }
        val expected = (24..30).map { LocalDate(2026, 3, it) }
        assertEquals(expected, days)
    }

    @Test
    fun bedtimeAfterTheLongDayStartsAtNineInTheEvening() {
        val bedtime = Bedtime(enabled = true, startHour = 21, endHour = 7)
        // 22:30 on 24 October: the next bedtime is 21:00 on the 25th, the day with 25 hours.
        assertEquals(at(10, 25, 21), BedtimeRules.nextStart(bedtime, at(10, 24, 22, 30), madrid))
    }
}
