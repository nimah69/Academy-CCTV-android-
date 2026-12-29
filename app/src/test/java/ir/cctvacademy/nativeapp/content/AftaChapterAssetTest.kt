package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AftaChapterAssetTest {
    @Test
    fun keepsChapterTitleAndNavigationButStartsWithNoOldContent() {
        val bundle = NativeContentRegistry.chapterBundle(28)
        val group = bundle.chapterGroups.single()
        assertEquals("فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", group.title)
        assertEquals(28, group.displayOrder)
        assertTrue(group.topicIds.isEmpty())
        assertTrue(bundle.topics.isEmpty())
        assertTrue(bundle.quizzes.isEmpty())
        assertTrue(bundle.practices.isEmpty())
        assertTrue(bundle.labs.isEmpty())
        assertTrue(bundle.scenarios.isEmpty())
        assertTrue(bundle.internalReferences.isEmpty())
    }
}
