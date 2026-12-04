package dev.playkey

import dev.playkey.content.QuestionBank
import dev.playkey.engine.ExerciseRequest
import dev.playkey.engine.InsightsAnalyzer
import dev.playkey.engine.PracticeCoordinator
import dev.playkey.engine.QuestionBankGenerator
import dev.playkey.model.AppData
import dev.playkey.model.AppLanguage
import dev.playkey.model.ChildProfile
import dev.playkey.model.Skill
import dev.playkey.model.Subject
import dev.playkey.model.questionKey
import kotlinx.datetime.TimeZone
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The question bank is big enough to bring different questions every day, for every year. */
class QuestionVarietyTest {
    private val bankSkills = Skill.entries.filter { it.subject == Subject.LANGUAGE || it.subject == Subject.SCIENCE || it == Skill.GEOMETRY }

    @Test
    fun everyYearHasManyQuestionsPerSkill() {
        val report = StringBuilder()
        val short = mutableListOf<String>()
        for (language in AppLanguage.entries) {
            val bank = QuestionBank.questions(language)
            for (grade in 0..6) for (skill in bankSkills.filter { it.isTaughtIn(grade) }) {
                val count = bank.filter { it.skill == skill && it.grade == grade }.distinctBy { questionKey(it.prompt, it.correct) }.size
                report.append("$language $grade $skill $count\n")
                if (count < 25) short += "$language, year $grade, $skill: $count"
            }
            val subjects = bank.groupBy { it.skill.subject }.mapValues { (_, list) -> list.distinctBy { questionKey(it.prompt, it.correct) }.size }
            println("$language: ${bank.distinctBy { questionKey(it.prompt, it.correct) }.size} different questions $subjects")
        }
        println(report)
        assertTrue(short.isEmpty(), "too few questions: $short")
    }

    @Test
    fun everyQuestionIsWellFormed() {
        for (language in AppLanguage.entries) {
            for (q in QuestionBank.questions(language)) {
                val where = "$language ${q.skill} ${q.grade}: ${q.prompt}"
                assertTrue(q.prompt.isNotBlank() && q.correct.isNotBlank(), where)
                assertTrue(q.wrong.isNotEmpty(), "no wrong options in $where")
                assertTrue(q.wrong.none { it.equals(q.correct, ignoreCase = true) }, "the right answer is also a wrong option in $where")
                assertEquals(q.wrong.size, q.wrong.map { it.lowercase() }.distinct().size, "repeated options in $where")
                assertTrue(q.difficulty in 1..5 && q.grade in 0..6, where)
            }
        }
    }

    @Test
    fun sevenDaysOfPracticeBringFreshQuestions() {
        for (language in AppLanguage.entries) for (subject in listOf(Subject.LANGUAGE, Subject.SCIENCE)) for (grade in listOf(0, 3, 6)) {
            val coordinator = PracticeCoordinator(random = Random(grade + subject.ordinal), insights = InsightsAnalyzer(TimeZone.UTC))
            var data = AppData(child = ChildProfile("Ana", 5 + grade, grade), language = language)
            val perDay = mutableListOf<Set<String>>()
            repeat(7) { day ->
                val now = 1_796_292_000_000L + day * InsightsAnalyzer.DAY_MILLIS
                val asked = mutableSetOf<String>()
                repeat(2) {
                    var state = coordinator.start(data, subject, now)
                    while (true) {
                        asked += state.exercise.key
                        val (answered, after) = coordinator.submit(state, data, state.exercise.answer, now)
                        data = after
                        state = answered
                        if (state.isLast) break
                        state = coordinator.next(state, data, now)
                    }
                    data = coordinator.finish(state, data, now).second
                }
                perDay += asked
            }
            val all = perDay.flatten()
            val repeated = all.size - all.toSet().size
            assertTrue(repeated <= all.size / 10, "$language $subject year $grade: $repeated of ${all.size} questions repeated in a week")
        }
    }

    @Test
    fun theBankPrefersQuestionsNotAskedOnEarlierDays() {
        val generator = QuestionBankGenerator()
        val first = (0 until 40).map {
            generator.generate(ExerciseRequest(Skill.NATURE, 3, 3, AppLanguage.SPANISH, Random(it))).key
        }.toSet()
        val later = (0 until 40).map {
            generator.generate(ExerciseRequest(Skill.NATURE, 3, 3, AppLanguage.SPANISH, Random(it), history = first.toList())).key
        }
        assertTrue(later.none { it in first }, "questions from earlier days come back while fresh ones are left")
    }

    @Test
    fun spanishVerbsAreConjugatedCorrectly() {
        val bank = QuestionBank.questions(AppLanguage.SPANISH)
        fun answer(prompt: String) = bank.first { it.prompt == prompt }.correct
        assertEquals("cantamos", answer("Ayer nosotros ___ (cantar)."))
        assertEquals("comerán", answer("Mañana ellos ___ (comer)."))
        assertEquals("vives", answer("Todos los días tú ___ (vivir)."))
        assertEquals("ha escrito", answer("¿Cuál es el pretérito perfecto compuesto de «escribir» con «él»?"))
        assertEquals("bebíais", answer("¿Cuál es el pretérito imperfecto de «beber» con «vosotros»?"))
    }
}
