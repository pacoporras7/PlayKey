package dev.playkey.sound

import android.speech.tts.TextToSpeech
import dev.playkey.data.AndroidPlatform
import dev.playkey.model.AppLanguage
import java.util.Locale

/** Android's TextToSpeech, started the first time a question is read. */
private class AndroidSpeaker : Speaker {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: Pair<String, AppLanguage>? = null

    override val isAvailable = true

    override fun speak(text: String, language: AppLanguage) {
        val engine = tts
        if (engine == null) {
            pending = text to language
            tts = TextToSpeech(AndroidPlatform.context) { status ->
                ready = status == TextToSpeech.SUCCESS
                pending?.let { (t, l) -> if (ready) say(t, l) }
                pending = null
            }
            return
        }
        if (ready) say(text, language) else pending = text to language
    }

    private fun say(text: String, language: AppLanguage) {
        val engine = tts ?: return
        runCatching {
            engine.language = Locale.forLanguageTag(language.voiceTag())
            engine.setSpeechRate(0.9f)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "playkey")
        }
    }

    override fun stop() {
        runCatching { tts?.stop() }
    }
}

actual fun platformSpeaker(): Speaker = AndroidSpeaker()
