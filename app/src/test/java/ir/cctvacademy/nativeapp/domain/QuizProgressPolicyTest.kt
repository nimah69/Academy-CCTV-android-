package ir.cctvacademy.nativeapp.domain

import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class QuizProgressPolicyTest {
    @After fun reset() = QuizSession.clearForTests()

    private fun apply(old: QuizCounts?, correct: Boolean, count: Int?) = QuizProgressPolicy.afterAnswer(old, correct, count) ?: old

    @Test fun firstAnswersAreCountedUpToTheNumberOfQuestions() {
        var p: QuizCounts? = null
        p = apply(p, true, 2); assertEquals(QuizCounts(1, 1), p)
        p = apply(p, false, 2); assertEquals(QuizCounts(1, 2), p)
    }

    @Test fun reEnteringAndAnsweringAgainNeverInflatesTotal() {
        var p: QuizCounts? = QuizCounts(1, 2)             // topic with 2 questions already fully counted
        repeat(5) { p = apply(p, true, 2) }
        assertEquals(QuizCounts(1, 2), p)
        assertNull("nothing to write", QuizProgressPolicy.afterAnswer(QuizCounts(1, 2), true, 2))
    }

    @Test fun singleQuestionTopicCountsOnlyTheFirstAttempt() {
        var p = apply(null, false, 1)
        assertEquals(QuizCounts(0, 1), p)
        p = apply(p, true, 1)                              // second attempt after restart: practice only
        assertEquals(QuizCounts(0, 1), p)
    }

    @Test fun previouslyInflatedValuesAreRepairedToValidRanges() {
        val repaired = QuizProgressPolicy.afterAnswer(QuizCounts(correct = 4, total = 5), true, 2)
        assertEquals(QuizCounts(2, 2), repaired)
        assertEquals(QuizCounts(0, 0), QuizProgressPolicy.sanitize(QuizCounts(-3, -1), 2))
        assertEquals(QuizCounts(1, 1), QuizProgressPolicy.sanitize(QuizCounts(7, 1), null))
    }

    @Test fun correctNeverExceedsTotalAndTotalNeverExceedsQuestionCount() {
        for (count in 1..4) for (startTotal in 0..count + 3) for (startCorrect in 0..startTotal + 2) {
            val result = QuizProgressPolicy.afterAnswer(QuizCounts(startCorrect, startTotal), true, count) ?: QuizProgressPolicy.sanitize(QuizCounts(startCorrect, startTotal), count)!!
            assertTrue("count=$count start=($startCorrect,$startTotal) -> $result", result.total in 0..count && result.correct in 0..result.total)
        }
    }

    @Test fun unknownQuestionCountKeepsLegacyCounting() {
        assertEquals(QuizCounts(1, 1), apply(null, true, null))
        assertEquals(QuizCounts(1, 2), apply(QuizCounts(1, 1), false, null))
        assertEquals(QuizCounts(1, 1), apply(null, true, 0))
    }

    @Test fun sessionAcceptsOnlyTheFirstAnswerPerQuiz() {
        assertTrue(QuizSession.tryAnswer("quiz:a", 2))
        assertFalse("double tap / re-entry is ignored", QuizSession.tryAnswer("quiz:a", 1))
        assertEquals(2, QuizSession.answerOf("quiz:a"))
        assertNull(QuizSession.answerOf("quiz:b"))
        assertTrue(QuizSession.tryAnswer("quiz:b", 0))
    }

    @Test fun abruptExitSimulation_everyAnswerCountedOnceEvenIfReportedTwice() {
        // Two quizzes in a topic; each answer is reported through the session gate before it reaches the policy.
        var stored: QuizCounts? = null
        fun answer(quizId: String, idx: Int, correct: Boolean) {
            if (QuizSession.tryAnswer(quizId, idx)) stored = apply(stored, correct, 2)
        }
        answer("q1", 0, true); answer("q1", 0, true)       // duplicate delivery (re-composition / double tap)
        answer("q2", 1, false)
        answer("q1", 2, false)                              // re-entry after leaving
        assertEquals(QuizCounts(1, 2), stored)
    }
}
