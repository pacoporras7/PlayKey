package dev.playkey.sound

import dev.playkey.model.AppLanguage

/** Reads text aloud with the platform's built-in voice, for children who are still learning to read. */
interface Speaker {
    /** False where the platform has no voice, so the speaker button is hidden. */
    val isAvailable: Boolean
    fun speak(text: String, language: AppLanguage)
    fun stop()
}

object SilentSpeaker : Speaker {
    override val isAvailable = false
    override fun speak(text: String, language: AppLanguage) = Unit
    override fun stop() = Unit
}

expect fun platformSpeaker(): Speaker

/** BCP 47 tag for the voice. */
fun AppLanguage.voiceTag(): String = when (this) {
    AppLanguage.SPANISH -> "es-ES"
    AppLanguage.ENGLISH -> "en-GB"
}

/**
 * Turns a question into words a voice reads well: maths symbols become words and blanks become a pause.
 * "7 × 8 = ?" is read "7 por 8, ¿cuánto es?" rather than "7 x 8 igual interrogación".
 */
object Speakable {
    fun of(prompt: String, options: List<String>, language: AppLanguage): String {
        val spanish = language == AppLanguage.SPANISH
        var text = prompt
            .replace("×", if (spanish) " por " else " times ")
            .replace("÷", if (spanish) " entre " else " divided by ")
            .replace(" - ", if (spanish) " menos " else " minus ")
            .replace("−", if (spanish) " menos " else " minus ")
            .replace("+", if (spanish) " más " else " plus ")
            .replace(Regex("_+"), "...")
            .replace(Regex("""=\s*\?"""), if (spanish) ", ¿cuánto es?" else ", what is it?")
            .replace("=", if (spanish) " es igual a " else " equals ")
            .replace(Regex("""\s+"""), " ")
            .replace(" ,", ",")
            .trim()
        if (options.isNotEmpty()) {
            val joined = if (options.size == 1) options.single() else options.dropLast(1).joinToString(", ") + (if (spanish) " o " else " or ") + options.last()
            text += (if (text.last() in ".?!") " " else ". ") + joined + "."
        }
        return text
    }
}
