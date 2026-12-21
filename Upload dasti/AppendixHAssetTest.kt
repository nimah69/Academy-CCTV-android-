package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class AppendixHAssetTest {
    private val questions by lazy {
        PackagedInterviewQuestions.load { name -> File("src/main/assets/$name").inputStream() }
            ?: error("Packaged Appendix H interview asset must load")
    }

    @Test fun preservesSourceCountsOrderAndEndpoints() {
        assertEquals(408, questions.size)
        assertEquals(26, questions.map { it.chapter }.distinct().size)
        assertEquals(375, questions.map { it.topicId }.distinct().size)
        assertEquals((1..408).toList(), questions.map { it.order })
        assertEquals("interview-001", questions.first().id)
        assertEquals("interview-408", questions.last().id)
        assertTrue(questions.first().question.isNotBlank())
        assertTrue(questions.last().answer.isNotBlank())
    }

    @Test fun searchesQuestionAnswerChapterAndTopicAndHandlesEmptyResults() {
        assertEquals(408, filterInterviewQuestions(questions, "").size)
        assertTrue(filterInterviewQuestions(questions, questions.first().question.take(12)).isNotEmpty())
        assertTrue(filterInterviewQuestions(questions, questions.first().answer.take(12)).isNotEmpty())
        assertTrue(filterInterviewQuestions(questions, questions.first().chapter).isNotEmpty())
        assertTrue(filterInterviewQuestions(questions, questions.first().topicLabel).isNotEmpty())
        assertTrue(filterInterviewQuestions(questions, "__no_such_interview_match__").isEmpty())
    }
}
