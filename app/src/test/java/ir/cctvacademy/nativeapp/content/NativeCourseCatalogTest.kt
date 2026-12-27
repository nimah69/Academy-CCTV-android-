package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NativeCourseCatalogTest {
    @Test
    fun containsEveryUniqueTopicExactlyOnceInSourceChapterOrder() {
        assertEquals(27, NativeCourseCatalog.chapters.size)
        assertEquals(383, NativeCourseCatalog.topics.size)
        assertEquals(383, NativeCourseCatalog.topics.map { it.id }.toSet().size)

        val chapterTopicIds = NativeCourseCatalog.chapters.flatMap { it.topicIds }
        assertEquals(383, chapterTopicIds.size)
        assertEquals(383, chapterTopicIds.toSet().size)
        assertEquals(NativeCourseCatalog.topics.map { it.id }.toSet(), chapterTopicIds.toSet())
        assertEquals(chapterTopicIds, NativeCourseCatalog.topics.map { it.id })
    }

    @Test
    fun everyTopicHasAValidChapterAndStableMetadata() {
        NativeCourseCatalog.topics.forEach { topic ->
            assertTrue(topic.chapterNumber in 1..27)
            assertNotNull(NativeCourseCatalog.topic(topic.id))
            assertTrue(topic.title.isNotBlank())
            assertTrue(topic.displayLabel.isNotBlank())
        }
        NativeCourseCatalog.chapters.forEach { chapter ->
            assertTrue(chapter.title.isNotBlank())
            assertEquals(chapter.topicIds.size, NativeCourseCatalog.topicsInChapter(chapter.number).size)
        }
    }

    @Test
    fun learningNumbersRemainIndependentAndComplete() {
        assertEquals(375, NativeCourseCatalog.topics.count { it.learningNumber != null })
        assertEquals(8, NativeCourseCatalog.topics.count { it.learningNumber == null })
        assertEquals(
            NativeCourseCatalog.topics.filter { it.learningNumber != null }.map { it.learningNumber }.distinct().size,
            NativeCourseCatalog.topics.filter { it.learningNumber != null }.map { it.learningNumber }.size
        )
    }

    @Test
    fun chapterNumbersAreContiguousAndAppendixNavigationIsNotAnEmptyChapter() {
        assertEquals((1..27).toList(), NativeCourseCatalog.chapters.map { it.number })
        assertEquals("پیوست‌های تکمیلی", NativeCourseCatalog.appendixNavigationTitle)
    }
}
