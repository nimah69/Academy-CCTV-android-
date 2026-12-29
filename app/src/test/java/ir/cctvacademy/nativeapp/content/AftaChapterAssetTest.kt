package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AftaChapterAssetTest {
    private fun quizCount(topicId: Int) = when {
        topicId == 394 -> 5
        topicId >= 415 -> 3
        else -> 1
    }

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
        val expectedQuizIds = (384..420).flatMap { topicId -> (1..quizCount(topicId)).map { "quiz:t$topicId:$it" } }
        assertEquals(53, bundle.quizzes.size)
        assertEquals(expectedQuizIds, bundle.quizzes.map { it.id })
        assertTrue(bundle.quizzes.all {
            it.options.size == 4 && it.correctOptionIndexes.size == 1 &&
                it.correctOptionIndexes.single() in 0..3 && it.explanation.startsWith("پاسخ صحیح: گزینه")
        })
        assertTrue(bundle.topics.all { topic ->
            topic.blocks.count { it is QuizBlock } == quizCount(topic.id.removePrefix("t").toInt())
        })
        assertTrue(bundle.topics.all { topic ->
            topic.blocks.count { it is ListBlock } >= 2 &&
                topic.blocks.count { it is ListBlock && it.ordered } == 1
        })
        assertTrue(bundle.practices.isEmpty())
        assertTrue(bundle.labs.isEmpty())
        assertTrue(bundle.scenarios.isEmpty())
        assertTrue(bundle.internalReferences.isEmpty())
    }
}
