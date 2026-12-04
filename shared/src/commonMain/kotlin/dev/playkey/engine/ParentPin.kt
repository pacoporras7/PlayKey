package dev.playkey.engine

import dev.playkey.model.ParentLock
import kotlin.random.Random

/**
 * The parent PIN. Only a salted, stretched hash is stored, never the digits.
 * After [ParentLock.MAX_TRIES] wrong tries, the pad waits [ParentLock.BLOCK_MILLIS] before trying again.
 */
object ParentPin {
    private const val ROUNDS = 2_000

    sealed interface Check {
        data object Correct : Check
        data class Wrong(val triesLeft: Int) : Check
        data class Blocked(val untilMillis: Long) : Check
    }

    fun isValid(pin: String): Boolean = pin.length == ParentLock.PIN_LENGTH && pin.all { it.isDigit() }

    fun set(pin: String, random: Random = Random.Default): ParentLock {
        require(isValid(pin)) { "A PIN has ${ParentLock.PIN_LENGTH} digits" }
        val salt = (1..16).map { "0123456789abcdef"[random.nextInt(16)] }.joinToString("")
        return ParentLock(pinHash = hash(pin, salt), salt = salt)
    }

    fun check(lock: ParentLock, pin: String, nowMillis: Long): Pair<Check, ParentLock> {
        if (lock.pinHash == null) return Check.Correct to lock
        if (nowMillis < lock.blockedUntilMillis) return Check.Blocked(lock.blockedUntilMillis) to lock
        if (hash(pin, lock.salt) == lock.pinHash) return Check.Correct to lock.copy(failedTries = 0, blockedUntilMillis = 0)
        val tries = lock.failedTries + 1
        return if (tries >= ParentLock.MAX_TRIES) {
            val until = nowMillis + ParentLock.BLOCK_MILLIS
            Check.Blocked(until) to lock.copy(failedTries = 0, blockedUntilMillis = until)
        } else {
            Check.Wrong(ParentLock.MAX_TRIES - tries) to lock.copy(failedTries = tries)
        }
    }

    /** True when [pin] is this lock's PIN. Does not count tries: used to recognise other adults. */
    fun matches(lock: ParentLock, pin: String): Boolean = lock.pinHash != null && hash(pin, lock.salt) == lock.pinHash

    /** 64-bit FNV-1a, repeated [ROUNDS] times so the hash is not instant to brute-force. */
    internal fun hash(pin: String, salt: String): String {
        var value = 0xcbf29ce484222325uL
        repeat(ROUNDS) { round ->
            for (char in "$salt:$pin:$round:${value.toString(16)}") {
                value = (value xor char.code.toULong()) * 0x100000001b3uL
            }
        }
        return value.toString(16).padStart(16, '0')
    }

    /**
     * "Forgot the PIN?" Multiplications an adult can work out but a child usually cannot,
     * asked [ADULT_QUESTIONS] times in a row, so the PIN can be reset without losing the children's progress.
     */
    data class AdultQuestion(val a: Int, val b: Int) {
        val answer: Int get() = a * b
    }

    const val ADULT_QUESTIONS = 2

    fun adultQuestion(random: Random = Random.Default) = AdultQuestion(random.nextInt(23, 49), random.nextInt(12, 20))
}
