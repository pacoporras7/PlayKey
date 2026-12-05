package dev.playkey

import dev.playkey.engine.Adventure
import dev.playkey.engine.InsightsAnalyzer
import dev.playkey.engine.PracticeCoordinator
import dev.playkey.engine.QuestionSource
import dev.playkey.engine.SpacedReview
import dev.playkey.engine.WeeklyBoss
import dev.playkey.engine.Zone
import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppData
import dev.playkey.model.ChildProfile
import dev.playkey.model.Exercise
import dev.playkey.model.Skill
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The adventure map and the weekly boss. */
class AdventureAndBossTest {
    private val start = 1_700_000_000_000L
    private val day = InsightsAnalyzer.DAY_MILLIS
    private val child = AppData(child = ChildProfile("Ana", 8, 3))

    @Test
    fun passedChallengesWalkTheMapAndOpenZones() {
        var data = child
        var opened: Zone? = null
        repeat(Adventure.STEPS_PER_ZONE) {
            val (next, zone) = Adventure.advance(data, passed = true)
            data = next
            if (zone != null) opened = zone
        }
        assertEquals(Adventure.STEPS_PER_ZONE, Adventure.steps(data))
        assertEquals(Zone.BEACH, opened)
        // A failed challenge does not move Bip.
        assertEquals(data, Adventure.advance(data, passed = false).first)
        // The end of the map stays the end.
        val end = data.copy(adventureSteps = Adventure.TOTAL_STEPS)
        assertNull(Adventure.advance(end, true).second)
        assertTrue(Adventure.isFinished(end))
    }

    @Test
    fun weekKeyIsTheMonday() {
        assertEquals("2026-11-30", WeeklyBoss.weekOf(LocalDate(2026, 12, 4)))
        assertEquals("2026-11-30", WeeklyBoss.weekOf(LocalDate(2026, 11, 30)))
        assertEquals("2026-11-30", WeeklyBoss.weekOf(LocalDate(2026, 12, 6)))
    }

    @Test
    fun theBossAsksOnlyLastWeeksMistakesAndPaysOncePerWeek() {
        val coordinator = PracticeCoordinator()
        val insights = InsightsAnalyzer()
        var data = child
        // Three wrong answers this week, one a month ago.
        listOf(start - 30 * day, start - 2 * day, start - day, start - 1000).forEachIndexed { i, time ->
            val exercise = Exercise(Skill.ADDITION, 1, "$i + 1 = ?", AnswerFormat.NumberInput, "${i + 1}")
            data = SpacedReview.schedule(data, exercise, 3, time)
        }
        assertEquals(3, WeeklyBoss.questions(data, start).size)
        assertTrue(WeeklyBoss.isReady(data, start, insights))
        var state = assertNotNull(coordinator.startBoss(data, start))
        assertTrue(state.boss)
        assertEquals(3, state.total)
        while (true) {
            assertEquals(QuestionSource.REVIEW, state.source)
            val (answered, newData) = coordinator.submit(state, data, state.exercise.answer, start)
            data = newData
            state = answered
            if (state.isLast) break
            state = coordinator.next(state, data, start)
        }
        val (outcome, finished) = coordinator.finish(state, data, start)
        assertTrue(outcome.bossBeaten)
        // Daily missions may add their own stars on top.
        assertTrue(finished.stats.bonusStars - data.stats.bonusStars >= WeeklyBoss.STARS)
        assertEquals(listOf(WeeklyBoss.weekOf(insights.dayOf(start))), finished.bossWeeks)
        assertFalse(WeeklyBoss.isReady(finished, start, insights))
    }
}
