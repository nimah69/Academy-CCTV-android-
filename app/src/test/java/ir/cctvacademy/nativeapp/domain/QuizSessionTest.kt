package ir.cctvacademy.nativeapp.domain

import ir.cctvacademy.nativeapp.content.AcademyQuiz
import ir.cctvacademy.nativeapp.content.SourceTrace
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizSessionTest {
    private fun quiz(id: String, correct: Int) =
        AcademyQuiz(id, SourceTrace("#$id"), "t1", 1, "?", listOf("a", "b"), listOf(correct), "")
    private val quizzes = listOf(quiz("q1", 0), quiz("q2", 1)).associateBy { it.id }

    @Test
    fun practiceAnswerIsLockedAfterChecking() {
        val checked = QuizSession(QuizMode.PRACTICE, listOf("q1", "q2")).choose(0).check()
        assertTrue(checked.checked[0])
        assertEquals(0, checked.choose(1).answers[0])
    }

    @Test
    fun checkingWithoutAnAnswerDoesNothing() {
        val session = QuizSession(QuizMode.PRACTICE, listOf("q1"))
        assertEquals(session, session.check())
    }

    @Test
    fun examAnswersCanChangeUntilFinishedAndAreScored() {
        var session = QuizSession(QuizMode.EXAM, listOf("q1", "q2")).choose(1).choose(0).check().move(1).choose(0)
        assertEquals(listOf(false, false), session.checked)
        session = session.finish()
        assertEquals(1, session.correctCount(quizzes))
        assertEquals(session, session.choose(1))
    }

    @Test
    fun navigationStaysInRangeAndUnansweredAreCounted() {
        val session = QuizSession(QuizMode.EXAM, listOf("q1", "q2")).move(-1)
        assertEquals(0, session.index)
        assertEquals(1, session.move(5).index)
        assertEquals(2, session.unanswered)
    }

    @Test
    fun newSessionRespectsTheLimitWithoutRepeats() {
        val pool = (1..30).map { "q$it" }
        val ids = newQuizSession(QuizMode.EXAM, pool, 10, Random(1)).questionIds
        assertEquals(10, ids.distinct().size)
        assertEquals(30, newQuizSession(QuizMode.EXAM, pool, null, Random(1)).size)
    }
}
