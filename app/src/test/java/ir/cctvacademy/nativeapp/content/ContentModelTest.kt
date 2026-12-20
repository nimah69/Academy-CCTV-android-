package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentModelTest {
    @Test fun generatedIdsAreStableAndSourceRefBased() {
        val ref = "#t14 .lab[1]"
        assertEquals(stableNativeId("lab", ref), stableNativeId("lab", ref))
        assertNotEquals(stableNativeId("lab", ref), stableNativeId("quiz", ref))
        assertNotEquals(stableNativeId("lab", ref), stableNativeId("lab", "#t14 .lab[2]"))
    }

    @Test fun blockIdentityIncludesSourcePositionAndExactRawHash() {
        val hash = "a".repeat(64)
        assertEquals(stableBlockId("t1", "3.2", hash), stableBlockId("t1", "3.2", hash))
        assertNotEquals(stableBlockId("t1", "3.2", hash), stableBlockId("t1", "3.3", hash))
        assertNotEquals(stableBlockId("t1", "3.2", hash), stableBlockId("t1", "3.2", "b".repeat(64)))
    }

    @Test fun htmlIdentityAndLearningNumberAreIndependent() {
        val topic = AcademyTopic(
            id = "t14", sourceHtmlId = "t14",
            source = SourceTrace("#t14", "t14"), chapterGroupId = "chapter-1",
            displayLabel = "فصل ۱ · موضوع ۱۷", learningNumber = 17,
            title = "Ping", displayOrder = 14, blocks = emptyList(),
        )
        assertEquals("t14", topic.id)
        assertEquals("t14", topic.sourceHtmlId)
        assertEquals(17, topic.learningNumber)
        assertNotEquals(topic.id, topic.learningNumber.toString())
    }

    @Test fun spotAnswerIsKeyedBySourceZoneNotByVisualGuess() {
        val zones = listOf(SpotZone("A", "بخش A", 1), SpotZone("B", "بخش B", 2),
            SpotZone("C", "بخش C", 3), SpotZone("D", "بخش D", 4))
        val answer = ir.cctvacademy.nativeapp.domain.PracticeItem(
            id = "spot-test", topicNumber = 1, type = "spot", title = "t", question = "q",
            spotAnswer = "D", explanation = "", commonError = "",
        )
        assertTrue(zones.any { it.key == answer.spotAnswer })
    }
}
