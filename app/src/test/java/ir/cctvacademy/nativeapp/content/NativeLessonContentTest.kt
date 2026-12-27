package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NativeLessonContentTest {
    @Test fun migratedLessonRetainsStableIdentityAndAllTextBlocks() {
        val bundle = NativeLessonContent.initialBundle
        assertEquals("t2", bundle.topics.single().id)
        assertEquals("LAN و WAN", bundle.topics.single().title)
        assertEquals(2, bundle.topics.single().learningNumber)
        assertEquals(10, bundle.topics.single().blocks.size)
        assertEquals(1, bundle.topics.single().blocks.count { it is OmittedBlock })
        assertEquals(2, bundle.quizzes.size)
        assertEquals(listOf("quiz:65b7b38dfa3ebd61", "quiz:309b1e684160865e"), bundle.quizzes.map { it.id })
        val callouts = bundle.topics.single().blocks.filterIsInstance<CalloutBlock>()
        assertEquals(CalloutStyle.SOURCE_TEXT, callouts[0].style)
        assertEquals(CalloutStyle.GENERIC, callouts[1].style)
        assertEquals(CalloutStyle.GENERIC, callouts[2].style)
        assertEquals(CalloutStyle.SECTION, callouts[3].style)
        assertEquals(CalloutStyle.TRAP, callouts[4].style)
    }

    @Test fun migratedLessonPreservesSourceTraceAndQuizAnswers() {
        val topic = NativeLessonContent.initialBundle.topics.single()
        assertEquals("ba3f559d5117cbb9fe1582f0d7855275a0831e71b044338f7780e23a4742032d", topic.source.rawHtmlSha256)
        assertTrue(topic.blocks.filterIsInstance<CalloutBlock>().any {
            it.label == "تحلیل امنیتی اختصاصی این موضوع" && "VPN" in it.text
        })
        assertEquals(listOf(0), NativeLessonContent.initialBundle.quizzes[0].correctOptionIndexes)
        assertEquals(listOf(2), NativeLessonContent.initialBundle.quizzes[1].correctOptionIndexes)
    }
}
