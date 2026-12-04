package dev.playkey

import dev.playkey.data.FamilyRepository
import dev.playkey.data.MemoryKeyValueStore
import dev.playkey.engine.ParentPin
import dev.playkey.engine.SchoolRules
import dev.playkey.gate.InAppGate
import dev.playkey.model.SchoolTime
import dev.playkey.sound.SilentSoundPlayer
import dev.playkey.sound.SilentSpeaker
import dev.playkey.ui.AppController
import dev.playkey.ui.PinPurpose
import dev.playkey.ui.Screen
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** School hours and other adults with their own PIN. */
class SchoolAndGuardiansTest {
    private val zone = TimeZone.UTC
    private fun at(day: Int, hour: Int) = LocalDateTime(2026, 11, day, hour, 0).toInstant(zone).toEpochMilliseconds()
    private val school = SchoolTime(enabled = true, startHour = 9, endHour = 14)

    @Test
    fun schoolTimeIsOnlyOnSchoolDaysAndHours() {
        // 2026-11-30 is a Monday, 2026-11-28 a Saturday.
        assertTrue(SchoolRules.isSchoolTime(school, at(30, 10), zone))
        assertFalse(SchoolRules.isSchoolTime(school, at(30, 15), zone))
        assertFalse(SchoolRules.isSchoolTime(school, at(28, 10), zone))
        assertFalse(SchoolRules.isSchoolTime(school.copy(enabled = false), at(30, 10), zone))
    }

    @Test
    fun playTimeStopsWhenSchoolStarts() {
        // Saturday evening with an hour earned: usable all of it.
        assertEquals(at(28, 19), SchoolRules.usableUntil(school, at(28, 19), at(28, 18), zone))
        // Monday 8:00 with two hours earned: it stops at 9:00.
        assertEquals(at(30, 9), SchoolRules.usableUntil(school, at(30, 10), at(30, 8), zone))
        // During school nothing can be used.
        assertEquals(at(30, 11), SchoolRules.usableUntil(school, at(30, 12), at(30, 11), zone))
        // Sunday: the next start is Monday.
        assertEquals(at(30, 9), SchoolRules.nextStart(school, at(29, 12), zone))
    }

    @Test
    fun anotherAdultOpensTheParentAreaWithTheirOwnPin() {
        val controller = AppController(FamilyRepository(MemoryKeyValueStore()), InAppGate, sounds = SilentSoundPlayer, speaker = SilentSpeaker)
        controller.completeOnboarding("Ana", 8, 3)
        assertFalse(controller.addGuardian("Abuela", "2222"), "needs the main PIN first")
        controller.createPin("1111")
        assertFalse(controller.addGuardian("Abuela", "1111"), "the same PIN as the main adult")
        assertTrue(controller.addGuardian("Abuela", "2222"))
        controller.goHome()
        controller.openParentArea()
        assertEquals(ParentPin.Check.Correct, controller.enterPin("2222"))
        assertEquals("Abuela", controller.guardianName)
        controller.grantMinutes(10)
        assertEquals("Abuela", controller.data.activity.last().by)
        controller.goHome()
        controller.openParentArea()
        assertEquals(ParentPin.Check.Correct, controller.enterPin("1111"))
        assertNull(controller.guardianName)
        controller.goHome()
        controller.openParentArea()
        assertIs<ParentPin.Check.Wrong>(controller.enterPin("3333"))
        assertEquals(Screen.Pin(PinPurpose.ENTER), controller.screen)
    }
}
