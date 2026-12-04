package dev.playkey.sound

import dev.playkey.model.AppLanguage

private fun jsHasSpeech(): Boolean = js("typeof window !== 'undefined' && 'speechSynthesis' in window")

private fun jsSpeak(text: String, lang: String): Unit = js(
    "(() => { try { speechSynthesis.cancel(); const u = new SpeechSynthesisUtterance(text); u.lang = lang; u.rate = 0.9; speechSynthesis.speak(u); } catch (e) {} })()",
)

private fun jsStop(): Unit = js("(() => { try { speechSynthesis.cancel(); } catch (e) {} })()")

/** The browser's Web Speech API. */
private class BrowserSpeaker : Speaker {
    override val isAvailable: Boolean = jsHasSpeech()
    override fun speak(text: String, language: AppLanguage) = jsSpeak(text, language.voiceTag())
    override fun stop() = jsStop()
}

actual fun platformSpeaker(): Speaker = BrowserSpeaker()
