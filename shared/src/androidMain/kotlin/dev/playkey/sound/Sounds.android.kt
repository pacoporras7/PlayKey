package dev.playkey.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack

/** Plays the shared samples through a static [AudioTrack]. */
private class AndroidSoundPlayer : SoundPlayer {
    private var current: AudioTrack? = null

    override fun play(sound: Sound) {
        runCatching {
            val samples = ToneSynth.pcm(sound)
            current?.release()
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(ToneSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            current = track
        }
    }
}

actual fun platformSoundPlayer(): SoundPlayer = AndroidSoundPlayer()
