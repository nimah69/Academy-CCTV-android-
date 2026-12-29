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
        assertEquals((384..425).map { "t$it" }, group.topicIds)
        assertEquals(42, bundle.topics.size)
        assertEquals((1..42).toList(), bundle.topics.map { it.displayOrder })
        assertTrue(bundle.topics.all { it.blocks.isNotEmpty() })
        assertEquals("جایگاه حرفه‌ای کارشناس CCTV و حدود مأموریت", bundle.topics.first().title)
        assertEquals("VMS، افزونگی ذخیره‌سازی، اتاق پایش و تحلیل ویدئویی", bundle.topics[36].title)
        val expectedQuizIds = (384..414).map { "quiz:t$it:1" } +
            (415..420).flatMap { topicId -> (1..3).map { ordinal -> "quiz:t$topicId:$ordinal" } }
        val technicalIds = listOf("t421", "t422", "t423", "t424", "t425")
        val (technicalQuizzes, importedQuizzes) = bundle.quizzes.partition { it.topicId in technicalIds }
        val (technicalTopics, importedTopics) = bundle.topics.partition { it.id in technicalIds }
        assertEquals(49, importedQuizzes.size)
        assertEquals(expectedQuizIds, importedQuizzes.map { it.id })
        assertEquals(30, technicalQuizzes.size)
        assertTrue(technicalQuizzes.all { it.options.toSet().size == 4 && it.correctOptionIndexes.single() in 0..3 })
        assertTrue(technicalTopics.all { topic ->
            topic.blocks.filterIsInstance<QuizBlock>().map { it.quizId } == (1..6).map { "quiz:${topic.id}:$it" }
        })
        assertTrue(importedQuizzes.all {
            it.options.size == 4 && it.correctOptionIndexes.size == 1 &&
                it.correctOptionIndexes.single() in 0..3 && it.explanation.startsWith("پاسخ صحیح: گزینه")
        })
        assertTrue(importedTopics.all { topic ->
            val expected = if (topic.id.removePrefix("t").toInt() >= 415) 3 else 1
            topic.blocks.count { it is QuizBlock } == expected
        })
        assertTrue(importedTopics.all { topic ->
            topic.blocks.count { it is ListBlock } >= 2 &&
                topic.blocks.count { it is ListBlock && it.ordered } == 1
        })
        assertTrue(bundle.practices.isEmpty())
        assertTrue(bundle.labs.isEmpty())
        assertTrue(bundle.scenarios.isEmpty())
        assertTrue(bundle.internalReferences.isEmpty())
    }
}
