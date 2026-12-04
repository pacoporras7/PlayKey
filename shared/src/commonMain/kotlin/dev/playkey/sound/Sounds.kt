package dev.playkey.sound

import kotlin.io.encoding.Base64
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/** The few short sounds PlayKey makes. */
enum class Sound(val notes: List<Note>) {
    /** Two rising notes. */
    CORRECT(listOf(Note(659.25, 0.09), Note(987.77, 0.16))),

    /** A soft, low "hmm", never harsh. */
    WRONG(listOf(Note(392.0, 0.11, volume = 0.45), Note(329.63, 0.18, volume = 0.45))),

    /** A little fanfare. */
    LEVEL_UP(listOf(Note(523.25, 0.08), Note(659.25, 0.08), Note(783.99, 0.08), Note(1046.5, 0.24))),

    /** Sparkle for a new sticker. */
    STICKER(listOf(Note(1174.66, 0.06), Note(1567.98, 0.06), Note(2093.0, 0.16, volume = 0.5))),

    TAP(listOf(Note(880.0, 0.03, volume = 0.3))),
}

/** One note: a frequency in hertz and a length in seconds. */
data class Note(val frequency: Double, val seconds: Double, val volume: Double = 0.6)

/** Plays a [Sound]. Each platform plays the same samples, made by [ToneSynth]. */
interface SoundPlayer {
    fun play(sound: Sound)
}

object SilentSoundPlayer : SoundPlayer {
    override fun play(sound: Sound) = Unit
}

expect fun platformSoundPlayer(): SoundPlayer

/**
 * Builds the sounds as raw audio in shared code, so all four platforms sound identical
 * and no audio files have to be bundled.
 * Each note is a sine wave with a soft overtone and a quick fade, which sounds like a small bell.
 */
object ToneSynth {
    const val SAMPLE_RATE = 22_050

    private val cache = mutableMapOf<Sound, ShortArray>()

    /** 16-bit mono samples at [SAMPLE_RATE]. */
    fun pcm(sound: Sound): ShortArray = cache.getOrPut(sound) { render(sound.notes) }

    fun render(notes: List<Note>): ShortArray {
        val samples = ArrayList<Short>()
        for (note in notes) {
            val count = (note.seconds * SAMPLE_RATE).roundToInt()
            val attack = (0.005 * SAMPLE_RATE).toInt().coerceAtLeast(1)
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val envelope = minOf(1.0, i.toDouble() / attack) * exp(-4.0 * t / note.seconds)
                val wave = sin(2 * PI * note.frequency * t) + 0.25 * sin(4 * PI * note.frequency * t)
                samples += (wave / 1.25 * envelope * note.volume * Short.MAX_VALUE).roundToInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return samples.toShortArray()
    }

    /** The same samples as a complete WAV file, for platforms that play files (iOS, the web). */
    fun wav(sound: Sound): ByteArray {
        val samples = pcm(sound)
        val dataSize = samples.size * 2
        val bytes = ByteArray(44 + dataSize)
        var pos = 0
        fun text(value: String) = value.forEach { bytes[pos++] = it.code.toByte() }
        fun int32(value: Int) = repeat(4) { bytes[pos++] = (value shr (8 * it)).toByte() }
        fun int16(value: Int) = repeat(2) { bytes[pos++] = (value shr (8 * it)).toByte() }
        text("RIFF"); int32(36 + dataSize); text("WAVE")
        text("fmt "); int32(16); int16(1); int16(1); int32(SAMPLE_RATE); int32(SAMPLE_RATE * 2); int16(2); int16(16)
        text("data"); int32(dataSize)
        samples.forEach { int16(it.toInt()) }
        return bytes
    }

    fun wavDataUrl(sound: Sound): String = "data:audio/wav;base64," + Base64.encode(wav(sound))
}
