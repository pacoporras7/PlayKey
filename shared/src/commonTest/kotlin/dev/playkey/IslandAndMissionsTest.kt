package dev.playkey

import dev.playkey.engine.AdaptiveEngine
import dev.playkey.engine.AvatarShop
import dev.playkey.engine.BedtimeRules
import dev.playkey.engine.DailyMissions
import dev.playkey.engine.ExerciseGenerator
import dev.playkey.engine.FamilyGoals
import dev.playkey.engine.InsightsAnalyzer
import dev.playkey.engine.Island
import dev.playkey.engine.IslandItem
import dev.playkey.engine.MissionKind
import dev.playkey.engine.PracticeCoordinator
import dev.playkey.engine.StreakShields
import dev.playkey.model.AnswerFormat
import dev.playkey.model.AppData
import dev.playkey.model.Attempt
import dev.playkey.model.Bedtime
import dev.playkey.model.ChildProfile
import dev.playkey.model.ChildStats
import dev.playkey.model.Exercise
import dev.playkey.model.SessionRecord
import dev.playkey.model.Skill
import dev.playkey.model.SkillState
import dev.playkey.model.StreakShield
import dev.playkey.model.Subject
import kotlinx.datetime.TimeZone
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Daily missions, streak shields, Bip's island, family rewards, bedtime and the help button. */
class IslandAndMissionsTest {
    private val insights = InsightsAnalyzer(TimeZone.UTC)
    private val day = InsightsAnalyzer.DAY_MILLIS

    /** 2026-12-03 at 10:00 UTC. */
    private val noon = 1_796_292_000_000L
    private val child = ChildProfile("Ana", 8, 3)

    private fun session(at: Long, subject: Subject = Subject.MATH, answered: Int = 6, correct: Int = 6) =
        SessionRecord(subject, at, answered, correct, 2.0, 2.0, 0, correct * 2 >= answered)

    @Test
    fun missionsAreTheSameAllDayAndPaidOnce() {
        val data = AppData(child = child)
        val today = insights.dayOf(noon)
        assertEquals(DailyMissions.forDay(today, data), DailyMissions.forDay(today, data))
        assertEquals(DailyMissions.COUNT, DailyMissions.forDay(today, data).size)
        assertEquals(MissionKind.CHALLENGES, DailyMissions.forDay(today, data).first().kind)

        val played = data.copy(
            sessions = listOf(session(noon), session(noon + 1000), session(noon + 2000, Subject.LOGIC), session(noon + 3000, Subject.LANGUAGE), session(noon + 4000, Subject.SCIENCE)),
            attempts = List(12) { Attempt(Skill.ADDITION, 1, true, noon + it, 1000) },
        )
        assertTrue(DailyMissions.progress(played, noon + 5000, insights).all { it.done })
        val (paid, reward) = DailyMissions.claim(played, noon + 5000, insights)
        assertEquals(3, reward.completed.size)
        assertTrue(reward.allDone)
        assertEquals(3 * DailyMissions.STARS_PER_MISSION + DailyMissions.ALL_DONE_STARS, paid.stats.bonusStars)
        assertEquals(1, paid.island.tickets)
        assertEquals(paid.stats.bonusStars, AvatarShop.stars(paid), "mission stars count for the avatar shop")

        val (again, second) = DailyMissions.claim(paid, noon + 6000, insights)
        assertTrue(second.completed.isEmpty(), "a mission is never paid twice")
        assertEquals(paid.stats.bonusStars, again.stats.bonusStars)
    }

    @Test
    fun aShieldCoversAMissedDay() {
        // Played three days ago and two days ago, missed yesterday, plays today.
        val base = AppData(child = child, sessions = listOf(session(noon - 3 * day), session(noon - 2 * day), session(noon)))
        assertEquals(1, insights.streakDays(base, noon), "without a shield the streak starts again")

        val shielded = base.copy(shield = StreakShield(count = 1))
        assertEquals(3, insights.streakDays(shielded, noon), "the missed day is covered but not counted")
        val (settled, used, _) = StreakShields.settle(shielded, noon, insights)
        assertEquals(1, used)
        assertEquals(0, settled.shield.count)
        assertEquals(3, insights.streakDays(settled, noon), "the covered day stays covered")
    }

    @Test
    fun aShieldIsEarnedEveryFiveDays() {
        val data = AppData(child = child, sessions = (0 until 5).map { session(noon - it * day) })
        val (earned, _, won) = StreakShields.settle(data, noon, insights)
        assertTrue(won)
        assertEquals(1, earned.shield.count)
        val (_, _, twice) = StreakShields.settle(earned, noon + 1000, insights)
        assertFalse(twice, "only one shield per day")
    }

    @Test
    fun theIslandGrowsWithChallengesAndGivesTickets() {
        val none = AppData(child = child)
        assertTrue(Island.built(none).isEmpty())
        val ten = none.copy(sessions = List(10) { session(noon + it) })
        assertEquals(IslandItem.entries.filter { it.challenges <= 10 }, Island.built(ten))
        assertEquals(IslandItem.WINDMILL, Island.next(ten))

        var tickets = none
        repeat(5) { tickets = Island.addTicket(tickets) }
        assertEquals(Island.MAX_TICKETS, tickets.island.tickets)
        assertNull(Island.useTicket(none), "no ticket, no game")
        val played = Island.recordGame(Island.useTicket(tickets)!!, moves = 9)
        assertEquals(Island.MAX_TICKETS - 1, played.island.tickets)
        assertEquals(9, Island.recordGame(played, 12).island.bestMoves)
    }

    @Test
    fun passingAChallengeGrowsTheIslandAndGivesATicket() {
        val coordinator = PracticeCoordinator(random = Random(3), insights = insights)
        var data = AppData(child = child)
        var state = coordinator.start(data, Subject.MATH, noon)
        while (true) {
            val (answered, newData) = coordinator.submit(state, data, state.exercise.answer, noon)
            data = newData
            state = answered
            if (state.isLast) break
            state = coordinator.next(state, data, noon)
        }
        val (outcome, finished) = coordinator.finish(state, data, noon)
        assertEquals(listOf(IslandItem.FLOWERS), outcome.islandItems)
        assertTrue(outcome.tickets >= 1)
        assertTrue(finished.island.tickets >= 1)
    }

    @Test
    fun familyGoalsCountStarsWonFromTheDayTheyAreCreated() {
        val data = AppData(child = child, stats = ChildStats(totalCorrect = 30))
        val withGoal = FamilyGoals.add(data, "  Ir al parque  ", 20, noon)
        val goal = withGoal.goals.single()
        assertEquals("Ir al parque", goal.title)
        assertEquals(0, FamilyGoals.progress(goal, withGoal), "earlier stars do not count")

        val later = withGoal.copy(stats = withGoal.stats.copy(totalCorrect = 52))
        val (reached, list) = FamilyGoals.markReached(later, noon + day)
        assertEquals(listOf(goal.id), list.map { it.id })
        assertTrue(reached.goals.single().isReached)
        assertTrue(FamilyGoals.remove(reached, goal.id).goals.isEmpty())
        assertEquals(withGoal, FamilyGoals.add(withGoal, "   ", 20, noon), "an empty title is ignored")
    }

    @Test
    fun bedtimeLocksOvernightAndCutsPlayTime() {
        val bedtime = Bedtime(enabled = true, startHour = 21, endHour = 7)
        val utc = TimeZone.UTC
        val midnight = noon - 10 * 60 * 60 * 1000L
        val at = { hour: Int -> midnight + hour * 60 * 60 * 1000L }
        assertFalse(BedtimeRules.isBedtime(bedtime, at(12), utc))
        assertTrue(BedtimeRules.isBedtime(bedtime, at(22), utc))
        assertTrue(BedtimeRules.isBedtime(bedtime, at(6), utc))
        assertFalse(BedtimeRules.isBedtime(bedtime.copy(enabled = false), at(22), utc))
        assertEquals(at(21), BedtimeRules.usableUntil(bedtime, at(23), at(20), utc), "play time ends at bedtime")
        assertEquals(at(15), BedtimeRules.usableUntil(bedtime, at(15), at(14), utc))
        assertEquals(at(22), BedtimeRules.usableUntil(bedtime, at(23), at(22), utc), "nothing is usable during bedtime")
    }

    @Test
    fun helpRemovesTwoWrongOptionsAndDoesNotCountForClimbing() {
        var n = 0
        val generator = ExerciseGenerator { request ->
            n++
            Exercise(request.skill, request.difficulty, "q$n", AnswerFormat.MultipleChoice(listOf("1", "2", "3", "4")), "2")
        }
        val coordinator = PracticeCoordinator(factory = generator, random = Random(1), insights = insights)
        val data = AppData(child = child)
        val state = coordinator.start(data, Subject.MATH, noon)
        val helped = coordinator.useHelp(state)
        assertEquals(2, helped.hidden.size)
        assertFalse("2" in helped.hidden, "the right answer is never taken away")
        assertFalse(helped.canUseHelp, "help once per question")

        val (answered, after) = coordinator.submit(helped, data, "2", noon)
        assertTrue(answered.feedback!!.correct && answered.feedback!!.helped)
        assertEquals(0, after.skillState(helped.exercise.skill).upStreak)
        assertEquals(1, after.stats.totalCorrect, "a right answer with help still earns its star")

        val next = coordinator.next(answered, after, noon)
        assertTrue(next.hidden.isEmpty() && next.canUseHelp, "the next question starts without help")
    }

    @Test
    fun helpedAnswersKeepTheLevelButStopAFall() {
        val engine = AdaptiveEngine()
        val shaky = SkillState(level = 3, upStreak = 2, downStreak = 1)
        val after = engine.update(shaky, 3, correct = true, helped = true)
        assertEquals(3, after.level)
        assertEquals(2, after.upStreak)
        assertEquals(0, after.downStreak)
    }
}
