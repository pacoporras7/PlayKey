package dev.playkey.sound

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSData
import platform.Foundation.dataWithBytes

/** Plays the shared samples as an in-memory WAV file with AVAudioPlayer. */
@OptIn(ExperimentalForeignApi::class)
private class IosSoundPlayer : SoundPlayer {
    private var current: AVAudioPlayer? = null

    override fun play(sound: Sound) {
        val wav = ToneSynth.wav(sound)
        val data = wav.usePinned { NSData.dataWithBytes(it.addressOf(0), wav.size.toULong()) }
        current = AVAudioPlayer(data = data, error = null).also { it.play() }
    }
}

actual fun platformSoundPlayer(): SoundPlayer = IosSoundPlayer()
