package dev.playkey.engine

import dev.playkey.model.AppData
import dev.playkey.model.MistakeFix
import dev.playkey.model.MistakeKind
import dev.playkey.model.Subject

/**
 * Turns the mistake detective into a mistake fixer.
 *
 * 1. **Detect**: the same misconception in the same skill at least [MIN_REPEATS] times in two weeks.
 * 2. **Explain**: the next session in that subject opens with a short lesson for that mistake.
 * 3. **Practise**: then [TARGETED_QUESTIONS] questions built to trigger exactly that mistake.
 * 4. **Check**: after [STREAK_TO_FIX] targeted answers right in a row (across sessions if needed),
 *    the mistake is marked as fixed, parents see it, and the child earns [FIX_BONUS_MINUTES].
 *
 * If the mistake comes back later, it is detected again and the cycle repeats.
 */
object MistakeCoach {
    const val MIN_REPEATS = 2
    const val TARGETED_QUESTIONS = 3
    const val STREAK_TO_FIX = 3
    const val FIX_BONUS_MINUTES = 3
    private const val WINDOW_MILLIS = 14 * InsightsAnalyzer.DAY_MILLIS

    /** Guessing is not a misconception, so there is nothing to explain. */
    fun isCoachable(kind: MistakeKind): Boolean = kind != MistakeKind.GUESSING

    /**
     * The mistake to work on in [subject], if any: one already in progress, or a newly
     * repeated one. Returns null when the child has no repeated mistake in this subject.
     */
    fun mistakeToFix(data: AppData, subject: Subject, grade: Int, nowMillis: Long): MistakeFix? {
        data.fixes.firstOrNull { !it.isFixed && it.skill.subject == subject && it.skill.isTaughtIn(grade) }?.let { return it }

        return data.attempts
            .asSequence()
            .filter { !it.correct && it.timestampMillis >= nowMillis - WINDOW_MILLIS }
            .filter { it.skill.subject == subject && it.skill.isTaughtIn(grade) }
            .mapNotNull { attempt -> attempt.mistake?.let { it to attempt } }
            .filter { (kind, attempt) ->
                val fixedAt = data.fixes.firstOrNull { it.kind == kind && it.skill == attempt.skill }?.fixedAtMillis
                isCoachable(kind) && (fixedAt == null || attempt.timestampMillis > fixedAt)
            }
            .groupBy({ (kind, attempt) -> kind to attempt.skill }, { it.second })
            .filterValues { it.size >= MIN_REPEATS }
            .maxByOrNull { it.value.size }
            ?.let { (key, _) -> MistakeFix(kind = key.first, skill = key.second, startedAtMillis = nowMillis) }
    }

    /** Updates the fix after a targeted question. Returns the new fix and whether it just became fixed. */
    fun record(fix: MistakeFix, correct: Boolean, nowMillis: Long): Pair<MistakeFix, Boolean> {
        if (fix.isFixed) return fix to false
        if (!correct) return fix.copy(streak = 0) to false
        val streak = fix.streak + 1
        return if (streak >= STREAK_TO_FIX) {
            fix.copy(streak = streak, fixedAtMillis = nowMillis) to true
        } else {
            fix.copy(streak = streak) to false
        }
    }

    /** Stores [fix], replacing any earlier record of the same mistake in the same skill. */
    fun save(data: AppData, fix: MistakeFix): AppData {
        val others = data.fixes.filterNot { it.kind == fix.kind && it.skill == fix.skill }
        return data.copy(fixes = (others + fix).takeLast(AppData.MAX_FIXES))
    }
}
