package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AftaChapterAssetTest {
    @Test
    fun keepsChapterTitleAndExposesAllThirtySevenImportedTopics() {
        val bundle = NativeContentRegistry.chapterBundle(28)
        val group = bundle.chapterGroups.single()
        assertEquals("فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", group.title)
        assertEquals(28, group.displayOrder)
        assertEquals((384..420).map { "t$it" }, group.topicIds)
        assertEquals(37, bundle.topics.size)
        assertEquals((1..37).toList(), bundle.topics.map { it.displayOrder })
        assertTrue(bundle.topics.all { it.blocks.isNotEmpty() })
        assertEquals("جایگاه حرفه‌ای کارشناس CCTV و حدود مأموریت", bundle.topics.first().title)
        assertEquals("VMS، افزونگی ذخیره‌سازی، اتاق پایش و تحلیل ویدئویی", bundle.topics.last().title)
        assertTrue(bundle.quizzes.isEmpty())
        assertTrue(bundle.practices.isEmpty())
        assertTrue(bundle.labs.isEmpty())
        assertTrue(bundle.scenarios.isEmpty())
        assertTrue(bundle.internalReferences.isEmpty())
    }
}
