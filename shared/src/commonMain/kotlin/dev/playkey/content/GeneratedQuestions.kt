package dev.playkey.content

import dev.playkey.model.Skill
import kotlin.random.Random

/** A word or phrase in both app languages. */
internal data class Bi(val en: String, val es: String)

/**
 * Builds many bank questions from small fact tables.
 * Each fact gives several questions (both directions, "which of these..."),
 * and distractors are picked from the same table, so the bank grows with every row added.
 */
internal class GeneratedBuilder {
    val english = mutableListOf<BankQuestion>()
    val spanish = mutableListOf<BankQuestion>()

    fun en(skill: Skill, grades: IntRange, difficulty: Int, prompt: String, correct: String, wrong: List<String>, hint: String? = null) {
        add(english, skill, grades, difficulty, prompt, correct, wrong, hint)
    }

    fun es(skill: Skill, grades: IntRange, difficulty: Int, prompt: String, correct: String, wrong: List<String>, hint: String? = null) {
        add(spanish, skill, grades, difficulty, prompt, correct, wrong, hint)
    }

    /**
     * The same question in both languages. Distractors are picked once from [pool],
     * so the English and Spanish versions offer the same options.
     */
    fun bi(
        skill: Skill,
        grades: IntRange,
        difficulty: Int,
        prompt: Bi,
        correct: Bi,
        pool: List<Bi>,
        hint: Bi? = null,
    ) {
        val wrong = pick(pool.filter { it.en != correct.en && it.es != correct.es }.distinct(), prompt.en + correct.en)
        en(skill, grades, difficulty, prompt.en, correct.en, wrong.map { it.en }, hint?.en)
        es(skill, grades, difficulty, prompt.es, correct.es, wrong.map { it.es }, hint?.es)
    }

    private fun add(
        target: MutableList<BankQuestion>,
        skill: Skill,
        grades: IntRange,
        difficulty: Int,
        prompt: String,
        correct: String,
        wrong: List<String>,
        hint: String?,
    ) {
        val options = wrong.map { it.trim() }.filter { it.isNotEmpty() && !it.equals(correct, ignoreCase = true) }.distinct().take(3)
        if (options.isEmpty()) return
        for (grade in grades) target += BankQuestion(skill, grade, difficulty.coerceIn(1, 5), prompt, correct, options, hint)
    }
}

/** Picks [count] items in a fixed order for a given seed, so the bank is the same on every run. */
internal fun <T> pick(pool: List<T>, seed: String, count: Int = 3): List<T> =
    pool.shuffled(Random(seed.hashCode())).take(count)

internal fun generated(block: GeneratedBuilder.() -> Unit): GeneratedBuilder = GeneratedBuilder().apply(block)
