package dev.playkey.sound

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import kotlin.concurrent.thread

/** Plays the shared samples with Java Sound, on a background thread so the UI never waits. */
private class DesktopSoundPlayer : SoundPlayer {
    override fun play(sound: Sound) {
        val samples = ToneSynth.pcm(sound)
        thread(isDaemon = true, name = "playkey-sound") {
            runCatching {
                val format = AudioFormat(ToneSynth.SAMPLE_RATE.toFloat(), 16, 1, true, false)
                val bytes = ByteArray(samples.size * 2)
                samples.forEachIndexed { i, s ->
                    bytes[2 * i] = s.toInt().toByte()
                    bytes[2 * i + 1] = (s.toInt() shr 8).toByte()
                }
                AudioSystem.getSourceDataLine(format).use { line ->
                    line.open(format)
                    line.start()
                    line.write(bytes, 0, bytes.size)
                    line.drain()
                }
            }
        }
    }
}

actual fun platformSoundPlayer(): SoundPlayer = DesktopSoundPlayer()
