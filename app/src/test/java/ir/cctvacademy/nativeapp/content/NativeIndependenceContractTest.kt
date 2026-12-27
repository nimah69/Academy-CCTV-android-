package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Independence contracts for migrated Native packs.
 * These tests must pass without reading Assets, opening JSON, or touching Android Context.
 */
class NativeIndependenceContractTest {

    @Test
    fun registryLoadsWithoutAndroidContextOrJson() {
        val bundle = NativeContentRegistry.load()
        assertNotNull("Registry must expose migrated chapter-1 packs", bundle)
        val topics = bundle!!.topics.map { it.id }.toSet()
        assertTrue("t1", "t1" in topics)
        assertTrue("t2", "t2" in topics)
        assertTrue("t3", "t3" in topics)
        assertTrue("t10", "t10" in topics)
        assertTrue("t5", "t5" in topics)
    }

    @Test
    fun migratedTopicsContainNoEmbeddedRawHtml() {
        val bundle = NativeContentRegistry.load()!!
        for (topic in bundle.topics) {
            assertTrue(topic.source.safeRawHtml.isNullOrEmpty())
            for (block in topic.blocks) {
                assertTrue(block.source.safeRawHtml.isNullOrEmpty())
            }
        }
    }

    @Test
    fun packIdsAreStableAndUnique() {
        val packs = listOf(
            ChapterOneLessonOnePack,
            ChapterOneLessonTwoPack,
            ChapterOneLessonThreePack,
            ChapterOneTopicT10Pack,
            ChapterOneTopicT5Pack,
        )
        assertEquals(5, packs.map { it.id }.distinct().size)
        packs.forEach { pack ->
            assertTrue(pack.id.isNotBlank())
            assertTrue(pack.bundle.topics.isNotEmpty())
            assertEquals(1, pack.bundle.schemaVersion)
        }
    }

    @Test
    fun nativeQuizzesResolveForMigratedTopics() {
        val bundle = NativeContentRegistry.load()!!
        val quizIds = bundle.topics.flatMap { topic ->
            topic.blocks.filterIsInstance<QuizBlock>().map { it.quizId }
        }
        assertTrue(quizIds.isNotEmpty())
        for (quizId in quizIds) {
            assertTrue(
                "Quiz $quizId must exist in bundle",
                bundle.quizzes.any { it.id == quizId }
            )
        }
    }

    @Test
    fun legacyJsonIsNotRequiredForRegisteredTopicIds() {
        val native = NativeContentRegistry.load()!!
        assertTrue(native.topics.size >= 5)
        assertTrue(native.quizzes.size >= 6)
    }
}
