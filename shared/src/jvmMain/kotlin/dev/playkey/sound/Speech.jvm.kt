package dev.playkey.sound

/** The desktop app has no built-in voice in the JVM, so the speaker button is hidden. */
actual fun platformSpeaker(): Speaker = SilentSpeaker
