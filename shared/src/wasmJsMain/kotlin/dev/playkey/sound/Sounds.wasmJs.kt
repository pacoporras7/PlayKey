package dev.playkey.sound

private fun jsPlay(url: String): Unit = js(
    "(() => { try { const a = new Audio(url); a.volume = 0.8; const p = a.play(); if (p) p.catch(() => {}); } catch (e) {} })()",
)

/** Plays the shared samples as a WAV data URL through an HTML audio element. */
private class BrowserSoundPlayer : SoundPlayer {
    private val urls = mutableMapOf<Sound, String>()

    override fun play(sound: Sound) = jsPlay(urls.getOrPut(sound) { ToneSynth.wavDataUrl(sound) })
}

actual fun platformSoundPlayer(): SoundPlayer = BrowserSoundPlayer()
