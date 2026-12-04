package dev.playkey.engine

import dev.playkey.model.AppData
import dev.playkey.model.Exercise
import dev.playkey.model.ReviewItem
import dev.playkey.model.Subject

/**
 * Spaced repetition for wrong answers.
 *
 * A question the child gets wrong comes back after 1 day. Each correct review pushes it further
 * away (3 days, then 7 days); a wrong review starts again from 1 day. After [INTERVAL_DAYS].size
 * correct reviews in a row the question counts as recovered and earns [RECOVERY_BONUS_MINUTES].
 */
object SpacedReview {
    val INTERVAL_DAYS = listOf(1, 3, 7)
    const val MAX_PER_SESSION = 2
    const val RECOVERY_BONUS_MINUTES = 2

    /** Saves a wrongly answered question for later. Answering the same question wrong again restarts it. */
    fun schedule(data: AppData, exercise: Exercise, grade: Int, nowMillis: Long): AppData {
        val others = data.reviews.filterNot { it.exercise.prompt == exercise.prompt && it.language == data.language }
        val item = ReviewItem(
            id = nowMillis * 1_000 + (exercise.prompt.hashCode() and 0x3FF),
            exercise = exercise,
            language = data.language,
            grade = grade,
            stage = 0,
            dueAtMillis = nowMillis + daysToMillis(INTERVAL_DAYS.first()),
        )
        return data.copy(reviews = (others + item).takeLast(AppData.MAX_REVIEWS))
    }

    /** Reviews ready to be asked in [subject] for the child's current year and language, oldest first. */
    fun due(data: AppData, subject: Subject, grade: Int, nowMillis: Long): List<ReviewItem> =
        data.reviews
            .filter {
                it.exercise.skill.subject == subject &&
                    it.grade == grade &&
                    it.language == data.language &&
                    it.dueAtMillis <= nowMillis
            }
            .sortedBy { it.dueAtMillis }

    /** Pending reviews (due now or later) for the child's current year. */
    fun pending(data: AppData, grade: Int): Int = data.reviews.count { it.grade == grade && it.language == data.language }

    /**
     * Records the answer to a review.
     * @return the new data and whether the question is now recovered.
     */
    fun answer(data: AppData, id: Long, correct: Boolean, nowMillis: Long): Pair<AppData, Boolean> {
        val item = data.reviews.firstOrNull { it.id == id } ?: return data to false
        val others = data.reviews.filterNot { it.id == id }
        if (!correct) {
            val restarted = item.copy(stage = 0, dueAtMillis = nowMillis + daysToMillis(INTERVAL_DAYS.first()))
            return data.copy(reviews = others + restarted) to false
        }
        val stage = item.stage + 1
        if (stage >= INTERVAL_DAYS.size) return data.copy(reviews = others) to true
        val moved = item.copy(stage = stage, dueAtMillis = nowMillis + daysToMillis(INTERVAL_DAYS[stage]))
        return data.copy(reviews = others + moved) to false
    }

    private fun daysToMillis(days: Int): Long = days * InsightsAnalyzer.DAY_MILLIS
}
