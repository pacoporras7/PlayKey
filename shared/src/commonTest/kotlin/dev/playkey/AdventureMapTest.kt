package dev.playkey

import dev.playkey.engine.Adventure
import dev.playkey.engine.WeeklyBoss
import dev.playkey.engine.Zone
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class AdventureMapTest {
    @Test
    fun everyZoneHasTheSameNumberOfSquares() {
        assertEquals(Zone.FOREST, Adventure.zoneOf(0))
        assertEquals(Zone.FOREST, Adventure.zoneOf(Adventure.STEPS_PER_ZONE - 1))
        assertEquals(Zone.BEACH, Adventure.zoneOf(Adventure.STEPS_PER_ZONE))
        assertEquals(Zone.SPACE, Adventure.zoneOf(Adventure.TOTAL_STEPS - 1))
    }

    @Test
    fun walkingPastTheEndStaysInTheLastZone() {
        assertEquals(Zone.SPACE, Adventure.zoneOf(Adventure.TOTAL_STEPS + 20))
        assertEquals(Adventure.STEPS_PER_ZONE, Adventure.stepInZone(Adventure.TOTAL_STEPS))
    }

    @Test
    fun stepInZoneRestartsInEveryZone() {
        assertEquals(0, Adventure.stepInZone(Adventure.STEPS_PER_ZONE))
        assertEquals(3, Adventure.stepInZone(Adventure.STEPS_PER_ZONE * 2 + 3))
    }

    @Test
    fun theBossWeekStartsOnMonday() {
        // 4 December 2026 is a Friday; its week starts on Monday 30 November.
        assertEquals("2026-11-30", WeeklyBoss.weekOf(LocalDate(2026, 12, 4)))
        assertEquals("2026-11-30", WeeklyBoss.weekOf(LocalDate(2026, 11, 30)))
        assertEquals("2026-11-30", WeeklyBoss.weekOf(LocalDate(2026, 12, 6)))
        assertEquals("2026-12-07", WeeklyBoss.weekOf(LocalDate(2026, 12, 7)))
    }
}
