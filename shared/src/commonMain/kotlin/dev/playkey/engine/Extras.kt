package dev.playkey.engine

import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppData
import dev.playkey.model.Difficulty
import dev.playkey.model.Exercise
import dev.playkey.model.Skill
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlin.random.Random

/**
 * "Lightning round": 60 seconds of quick mental arithmetic, always as multiple choice so
 * speed comes from thinking, not typing. It never changes the difficulty ladder, which
 * measures calm work; it only keeps a personal best and pays a star every [ANSWERS_PER_STAR].
 */
object LightningRound {
    const val SECONDS = 60
    const val ANSWERS_PER_STAR = 5
    private val SKILLS = listOf(Skill.ADDITION, Skill.SUBTRACTION, Skill.MULTIPLICATION, Skill.DIVISION)

    fun skills(grade: Int): List<Skill> = SKILLS.filter { it.isTaughtIn(grade) }

    /** A quick question: one step easier than the child's ladder step, with four options. */
    fun question(data: AppData, factory: ExerciseGenerator, random: Random, recent: Set<String>): Exercise {
        val grade = data.child?.grade ?: 1
        val skill = skills(grade).random(random)
        val difficulty = (data.skillState(skill).level - 1).coerceIn(Difficulty.MIN, Difficulty.MAX)
        var exercise = factory.generate(ExerciseRequest(skill, grade, difficulty, data.language, random, recent))
        repeat(4) {
            if (exercise.prompt !in recent) return@repeat
            exercise = factory.generate(ExerciseRequest(skill, grade, difficulty, data.language, random, recent))
        }
        return asChoice(exercise, random)
    }

    /** Turns a typed-number question into four options, using the known mistakes as distractors. */
    fun asChoice(exercise: Exercise, random: Random): Exercise {
        if (exercise.format is AnswerFormat.MultipleChoice) return exercise
        val answer = exercise.answer.toIntOrNull() ?: return exercise
        val wrong = linkedSetOf<String>()
        exercise.mistakeHints.keys.filter { it != exercise.answer }.forEach { wrong += it }
        val deltas = listOf(1, -1, 2, -2, 10, -10, 3, -3).shuffled(random)
        for (d in deltas) {
            if (wrong.size >= 3) break
            val candidate = answer + d
            if (candidate >= 0) wrong += candidate.toString()
        }
        val options = (wrong.take(3) + exercise.answer).shuffled(random)
        return exercise.copy(format = AnswerFormat.MultipleChoice(options))
    }

    /** Saves a finished round. Returns the new data and whether it beat the personal best. */
    fun record(data: AppData, score: Int): Pair<AppData, Boolean> {
        val best = data.lightning.best
        val record = score > best
        val stars = score / ANSWERS_PER_STAR
        return data.copy(
            lightning = data.lightning.copy(best = maxOf(best, score), played = data.lightning.played + 1),
            stats = data.stats.copy(bonusStars = data.stats.bonusStars + stars),
        ) to (record && score > 0)
    }
}

/** A diploma for every skill that reaches the top of its ladder (level 5 of the child's school year). */
object Diplomas {
    data class Diploma(val skill: Skill, val grade: Int, val wonAtMillis: Long?)

    fun list(data: AppData): List<Diploma> {
        val grade = data.child?.grade ?: return emptyList()
        val saved = data.diplomas.mapNotNull { (name, time) ->
            Skill.entries.firstOrNull { it.name == name }?.let { Diploma(it, grade, time) }
        }
        val unsaved = data.skills.filter { (skill, state) -> state.level >= Difficulty.MAX && skill.name !in data.diplomas }
            .map { Diploma(it.key, grade, null) }
        return (saved + unsaved).sortedBy { it.skill.ordinal }
    }

    /** Remembers the moment a skill reaches level 5, for the date on the diploma. */
    fun award(data: AppData, skill: Skill, nowMillis: Long): AppData =
        if (skill.name in data.diplomas) data else data.copy(diplomas = data.diplomas + (skill.name to nowMillis))
}

/** Seasons decorate Bip's island: the island celebrates with the child. */
enum class Season { WINTER_HOLIDAYS, AUTUMN, SPRING, SUMMER, NONE }

object Seasons {
    fun of(date: LocalDate): Season {
        val day = date.day
        return when (date.month) {
            Month.DECEMBER -> Season.WINTER_HOLIDAYS
            Month.JANUARY -> if (day <= 6) Season.WINTER_HOLIDAYS else Season.NONE
            Month.OCTOBER -> if (day >= 15) Season.AUTUMN else Season.NONE
            Month.NOVEMBER -> if (day <= 2) Season.AUTUMN else Season.NONE
            Month.MARCH -> if (day >= 20) Season.SPRING else Season.NONE
            Month.APRIL, Month.MAY -> Season.SPRING
            Month.JULY, Month.AUGUST -> Season.SUMMER
            Month.JUNE -> if (day >= 21) Season.SUMMER else Season.SPRING
            else -> Season.NONE
        }
    }
}
