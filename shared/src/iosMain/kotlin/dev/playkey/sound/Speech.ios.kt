package dev.playkey.sound

import dev.playkey.model.AppLanguage
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance

/** iOS's AVSpeechSynthesizer. */
private class IosSpeaker : Speaker {
    private val synthesizer = AVSpeechSynthesizer()

    override val isAvailable = true

    override fun speak(text: String, language: AppLanguage) {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        val utterance = AVSpeechUtterance(string = text)
        utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage(language.voiceTag())
        utterance.rate = 0.45f
        synthesizer.speakUtterance(utterance)
    }

    override fun stop() {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
    }
}

actual fun platformSpeaker(): Speaker = IosSpeaker()
