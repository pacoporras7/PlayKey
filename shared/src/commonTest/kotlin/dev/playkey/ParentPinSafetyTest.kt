package dev.playkey

import dev.playkey.engine.ParentPin
import dev.playkey.model.ParentLock
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ParentPinSafetyTest {
    @Test
    fun onlyFourDigitsAreAValidPin() {
        assertTrue(ParentPin.isValid("0420"))
        assertFalse(ParentPin.isValid("123"))
        assertFalse(ParentPin.isValid("12345"))
        assertFalse(ParentPin.isValid("12a4"))
        assertFalse(ParentPin.isValid(""))
    }

    @Test
    fun thePinIsNeverSavedAsTyped() {
        val lock = ParentPin.set("4821", Random(7))
        assertFalse("4821" in lock.pinHash.orEmpty())
        assertTrue(ParentPin.matches(lock, "4821"))
        assertFalse(ParentPin.matches(lock, "4822"))
    }

    @Test
    fun theSamePinGetsADifferentSaltEachTime() {
        val first = ParentPin.set("1111", Random(1))
        val second = ParentPin.set("1111", Random(2))
        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.pinHash, second.pinHash)
    }

    @Test
    fun aRightPinClearsTheWrongTries() {
        var lock = ParentPin.set("2580", Random(3))
        lock = ParentPin.check(lock, "0000", 0L).second
        assertEquals(1, lock.failedTries)
        val (result, cleared) = ParentPin.check(lock, "2580", 0L)
        assertIs<ParentPin.Check.Correct>(result)
        assertEquals(0, cleared.failedTries)
    }

    @Test
    fun withoutAPinEverythingIsAllowed() {
        assertIs<ParentPin.Check.Correct>(ParentPin.check(ParentLock(), "9999", 0L).first)
        assertFalse(ParentPin.matches(ParentLock(), "9999"))
    }

    @Test
    fun adultQuestionsAreTwoDigitTimesTwoDigit() {
        val random = Random(5)
        repeat(50) {
            val question = ParentPin.adultQuestion(random)
            assertTrue(question.a in 23..48 && question.b in 12..19)
            assertEquals(question.a * question.b, question.answer)
        }
    }
}
