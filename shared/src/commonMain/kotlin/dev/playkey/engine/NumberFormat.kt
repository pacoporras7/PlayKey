package dev.playkey.engine

import dev.playkey.model.AppLanguage
import kotlin.math.abs

/** Formats whole numbers the way each language writes them at school: 12.345 in Spanish, 12,345 in English. */
internal fun AppLanguage.num(value: Int): String {
    val digits = abs(value).toString()
    val separator = if (this == AppLanguage.SPANISH) '.' else ','
    val grouped = if (digits.length < 4) {
        digits
    } else {
        digits.reversed().chunked(3).joinToString(separator.toString()).reversed()
    }
    return if (value < 0) "-$grouped" else grouped
}

/** Formats a decimal given in hundredths: 250 → "2,5" in Spanish, "2.5" in English. */
internal fun AppLanguage.dec(hundredths: Int, fixedPlaces: Boolean = false): String {
    val mark = if (this == AppLanguage.SPANISH) "," else "."
    val whole = abs(hundredths) / 100
    val cents = abs(hundredths) % 100
    val sign = if (hundredths < 0) "-" else ""
    return when {
        fixedPlaces -> "$sign${num(whole)}$mark${cents.toString().padStart(2, '0')}"
        cents == 0 -> "$sign${num(whole)}"
        cents % 10 == 0 -> "$sign${num(whole)}$mark${cents / 10}"
        else -> "$sign${num(whole)}$mark${cents.toString().padStart(2, '0')}"
    }
}

/** Roman numerals, taught in 4º and 5º of Primaria. */
internal fun roman(value: Int): String {
    val symbols = listOf(
        1000 to "M", 900 to "CM", 500 to "D", 400 to "CD", 100 to "C", 90 to "XC",
        50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I",
    )
    var rest = value
    return buildString {
        for ((amount, symbol) in symbols) {
            while (rest >= amount) {
                append(symbol)
                rest -= amount
            }
        }
    }
}
