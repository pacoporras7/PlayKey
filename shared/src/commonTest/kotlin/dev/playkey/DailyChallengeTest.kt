package dev.playkey

import dev.playkey.engine.DailyChallenge
import dev.playkey.engine.InsightsAnalyzer
import dev.playkey.engine.Sticker
import dev.playkey.engine.Stickers
import dev.playkey.model.AppData
import dev.playkey.model.Subject
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DailyChallengeTest {
    private val insights = InsightsAnalyzer(TimeZone.UTC)
    private val day = 86_400_000L
    private val now = 20_000L * day + 3_600_000L

    @Test
    fun theSubjectChangesEveryDayAndSkipsTurnedOffSubjects() {
        val today = LocalDate(2026, 12, 4)
        val tomorrow = LocalDate(2026, 12, 5)
        val all = Subject.entries.toSet()
        assertTrue(DailyChallenge.subjectFor(today, all) != DailyChallenge.subjectFor(tomorrow, all))
        assertEquals(Subject.MATH, DailyChallenge.subjectFor(today, setOf(Subject.MATH)))
    }

    @Test
    fun itPaysOncePerDayAndUnlocksExclusiveStickers() {
        val data = AppData()
        val (failed, countedFail) = DailyChallenge.complete(data, passed = false, nowMillis = now, insights = insights)
        assertFalse(countedFail)
        val (done, counted) = DailyChallenge.complete(failed, passed = true, nowMillis = now, insights = insights)
        assertTrue(counted)
        assertEquals(DailyChallenge.STARS, done.stats.bonusStars)
        assertTrue(DailyChallenge.isDone(done, now, insights))
        assertFalse(DailyChallenge.complete(done, passed = true, nowMillis = now + 1000, insights = insights).second, "only once a day")
        assertTrue(Sticker.DAILY_1 in Stickers.newlyWon(done))
        assertFalse(Sticker.DAILY_3 in Stickers.newlyWon(done))
    }
}
