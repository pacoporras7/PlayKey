package dev.playkey

import dev.playkey.data.AppDataRepository
import dev.playkey.data.FamilyRepository
import dev.playkey.data.MemoryKeyValueStore
import dev.playkey.engine.AvatarShop
import dev.playkey.engine.InsightsAnalyzer
import dev.playkey.engine.ParentPin
import dev.playkey.engine.PracticeCoordinator
import dev.playkey.engine.QuestionSource
import dev.playkey.engine.Sticker
import dev.playkey.engine.Stickers
import dev.playkey.engine.WeeklySummaries
import dev.playkey.model.AppData
import dev.playkey.model.AppLanguage
import dev.playkey.model.Attempt
import dev.playkey.model.ChildProfile
import dev.playkey.model.Family
import dev.playkey.model.LevelUp
import dev.playkey.model.Skill
import dev.playkey.model.SkillState
import dev.playkey.model.Subject
import dev.playkey.sound.Sound
import dev.playkey.sound.ToneSynth
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Second chances, stickers, the family file, the parent PIN, the weekly summary and sounds. */
class FamilyAndRewardsTest {
    private val start = 1_700_000_000_000L
    private val day = InsightsAnalyzer.DAY_MILLIS
    private val child = ChildProfile("Ana", 8, 3)

    @Test
    fun aWrongAnswerGetsASecondChanceAtTheEndOfTheSession() {
        val coordinator = PracticeCoordinator(random = Random(7))
        var data = AppData(child = child)
        var state = coordinator.start(data, Subject.MATH, start)
        val failed = state.exercise
        val (answered, afterWrong) = coordinator.submit(state, data, "-1", start)
        data = afterWrong
        assertTrue(answered.feedback!!.willRetry)
        assertEquals(data.settings.exercisesPerSession + 1, answered.total, "the session grows by one question")

        state = answered
        while (!state.isLast) {
            state = coordinator.next(state, data, start)
            if (state.source == QuestionSource.SECOND_CHANCE) break
            val (next, newData) = coordinator.submit(state, data, state.exercise.answer, start)
            state = next
            data = newData
        }
        assertEquals(QuestionSource.SECOND_CHANCE, state.source)
        assertTrue(state.isLast, "second chances come last")
        assertEquals(failed.skill, state.exercise.skill)
        // Generated questions keep the exact difficulty; bank questions take the closest one left unused.
        assertTrue(kotlin.math.abs(failed.difficulty - state.exercise.difficulty) <= 1, "same difficulty as the failed question")
        assertNotEquals(failed.prompt, state.exercise.prompt, "different numbers")

        val (won, finalData) = coordinator.submit(state, data, state.exercise.answer, start)
        assertTrue(won.feedback!!.secondChanceWon)
        assertFalse(won.feedback!!.willRetry)
        assertEquals(1, finalData.stats.secondChancesWon)
        val (outcome, saved) = coordinator.finish(won, finalData, start)
        assertEquals(1, outcome.secondChancesWon)
        assertTrue(Sticker.SECOND_CHANCE in outcome.newStickers)
        assertTrue(Sticker.SECOND_CHANCE.name in saved.stickers)
    }

    @Test
    fun aFailedSecondChanceDoesNotRepeatForever() {
        val coordinator = PracticeCoordinator(random = Random(8))
        var data = AppData(child = child)
        var state = coordinator.start(data, Subject.MATH, start)
        while (true) {
            val (answered, newData) = coordinator.submit(state, data, "-1", start)
            state = answered
            data = newData
            if (state.isLast) break
            state = coordinator.next(state, data, start)
        }
        assertEquals(data.settings.exercisesPerSession + PracticeCoordinator.MAX_RETRIES, state.total)
    }

    @Test
    fun aSessionFocusesOnTwoSkillsSoTheChildCanClimbInOneGo() {
        val coordinator = PracticeCoordinator(random = Random(9))
        var data = AppData(child = child)
        var state = coordinator.start(data, Subject.MATH, start)
        assertEquals(2, state.focus.size)
        val skills = mutableListOf<Skill>()
        while (true) {
            skills += state.exercise.skill
            val (answered, newData) = coordinator.submit(state, data, state.exercise.answer, start)
            state = answered
            data = newData
            if (state.isLast) break
            state = coordinator.next(state, data, start)
        }
        assertEquals(state.focus.toSet(), skills.toSet())
        assertTrue(skills.zipWithNext().all { (a, b) -> a != b }, "the two skills alternate: $skills")
        assertEquals(2, state.levelUps.size, "six right answers climb both skills one step: ${state.levelUps}")
        assertTrue(state.focus.all { data.skillState(it).level == 2 })
    }

    @Test
    fun stickersAreWonOnceAndStarsUnlockLooks() {
        val data = AppData(child = child, skills = mapOf(Skill.ADDITION to SkillState(level = 5)))
        assertTrue(Sticker.SUMMIT in Stickers.newlyWon(data))
        assertTrue(Sticker.CLIMBER in Stickers.newlyWon(data))
        val owned = data.copy(stickers = mapOf(Sticker.SUMMIT.name to start))
        assertFalse(Sticker.SUMMIT in Stickers.newlyWon(owned))

        assertTrue(AvatarShop.isColorUnlocked(data, 0))
        assertFalse(AvatarShop.isHatUnlocked(data, 1))
        val starry = data.copy(stats = data.stats.copy(totalCorrect = AvatarShop.HAT_STARS[1]))
        assertTrue(AvatarShop.isHatUnlocked(starry, 1))
    }

    @Test
    fun anOldSingleChildFileIsUpgradedWithoutLosingProgress() {
        val store = MemoryKeyValueStore()
        val old = AppData(
            child = child,
            language = AppLanguage.SPANISH,
            skills = mapOf(Skill.ADDITION to SkillState(rating = 3.6, answered = 20, correct = 15)),
            attempts = List(4) { Attempt(Skill.ADDITION, 3, correct = it != 0, timestampMillis = start, responseMillis = 1_000) },
        )
        AppDataRepository(store).save(old)

        val family = FamilyRepository(store).load()
        assertEquals(Family.CURRENT_VERSION, family.version)
        assertEquals(AppLanguage.SPANISH, family.language)
        val upgraded = family.children.single()
        assertEquals("Ana", upgraded.child?.name)
        assertEquals(3, upgraded.skillState(Skill.ADDITION).level, "the ladder starts from the level already earned")
        assertEquals(3, upgraded.stats.totalCorrect, "stars come from the saved answers")
    }

    @Test
    fun aDamagedFileFallsBackToTheLastGoodCopy() {
        val store = MemoryKeyValueStore()
        val repository = FamilyRepository(store)
        val first = Family(children = listOf(AppData(child = child)))
        val second = first.copy(children = listOf(AppData(child = child.copy(name = "Ana María"))))
        repository.save(first)
        repository.save(second)
        assertEquals(second, repository.load())

        store.write(FamilyRepository.KEY, "{\"version\":2,\"children\":[{\"chi") // a write cut in half
        assertEquals(first, repository.load())
    }

    @Test
    fun theVersionIsAlwaysWritten() {
        val store = MemoryKeyValueStore()
        FamilyRepository(store).save(Family())
        assertTrue("\"version\":${Family.CURRENT_VERSION}" in store.read(FamilyRepository.KEY)!!)
    }

    @Test
    fun parentPinIsHashedAndBlocksAfterTooManyTries() {
        val lock = ParentPin.set("4821", Random(1))
        assertFalse("4821" in lock.pinHash!!)
        assertIs<ParentPin.Check.Correct>(ParentPin.check(lock, "4821", start).first)

        var current = lock
        repeat(4) {
            val (result, updated) = ParentPin.check(current, "0000", start)
            assertIs<ParentPin.Check.Wrong>(result)
            current = updated
        }
        val (blocked, blockedLock) = ParentPin.check(current, "0000", start)
        assertIs<ParentPin.Check.Blocked>(blocked)
        assertIs<ParentPin.Check.Blocked>(ParentPin.check(blockedLock, "4821", start + 1_000).first, "even the right PIN waits")
        assertIs<ParentPin.Check.Correct>(ParentPin.check(blockedLock, "4821", start + 61_000).first)
        assertFalse(ParentPin.isValid("12a4"))
    }

    @Test
    fun weeklySummaryComparesWithThePreviousWeek() {
        val now = start + 20 * day
        fun attempts(at: Long, correct: Int, total: Int) =
            List(total) { Attempt(Skill.SUBTRACTION, 2, correct = it < correct, timestampMillis = at, responseMillis = 1_000) }
        val data = AppData(
            child = child,
            attempts = attempts(now - 10 * day, correct = 2, total = 5) + attempts(now - day, correct = 5, total = 5),
            levelUps = listOf(LevelUp(Skill.SUBTRACTION, 3, now - day)),
        )
        val summary = WeeklySummaries.build(data, now)
        assertEquals(5, summary.answered)
        assertEquals(1.0, summary.accuracy)
        assertEquals(0.6, summary.accuracyChange!!, 1e-9)
        assertEquals(Skill.SUBTRACTION, summary.mostImproved)
        assertEquals(mapOf(Skill.SUBTRACTION to 3), summary.climbed)
        assertTrue(dev.playkey.i18n.SpanishStrings.weeklyLines(summary).any { "Restas" in it })
    }

    @Test
    fun soundsAreRealWavFiles() {
        val wav = ToneSynth.wav(Sound.CORRECT)
        assertEquals("RIFF", wav.copyOfRange(0, 4).decodeToString())
        assertEquals("WAVE", wav.copyOfRange(8, 12).decodeToString())
        assertEquals(44 + ToneSynth.pcm(Sound.CORRECT).size * 2, wav.size)
        assertTrue(ToneSynth.pcm(Sound.CORRECT).any { it > 1_000 }, "not silent")
        assertTrue(ToneSynth.wavDataUrl(Sound.TAP).startsWith("data:audio/wav;base64,UklGR"))
    }
}
