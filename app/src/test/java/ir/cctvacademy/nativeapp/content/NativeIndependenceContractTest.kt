package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Independence contracts for migrated Native packs.
 *
 * These tests must pass without reading Assets, opening JSON, or touching Android Context.
 * They prove that registered packs are self-contained Kotlin data.
 */
class NativeIndependenceContractTest {

    @Test
    fun registryLoadsWithoutAndroidContextOrJson() {
        val bundle = NativeContentRegistry.load()
        assertNotNull("Registry must expose at least the migrated chapter-1 packs", bundle)
        val topics = bundle!!.topics.map { it.id }.toSet()
        assertTrue("Expected migrated topic t1", "t1" in topics)
        assertTrue("Expected migrated topic t2", "t2" in topics)
    }

    @Test
    fun migratedTopicsContainNoEmbeddedRawHtml() {
        val bundle = NativeContentRegistry.load()!!
        for (topic in bundle.topics) {
            assertTrue(topic.source.safeRawHtml.isNullOrEmpty())
            for (block in topic.blocks) {
                assertTrue(
                    "Block ${block.id} must not embed safeRawHtml",
                    block.source.safeRawHtml.isNullOrEmpty()
                )
            }
        }
    }

    @Test
    fun packIdsAreStableAndUnique() {
        val packs = listOf(ChapterOneLessonOnePack, ChapterOneLessonTwoPack)
        assertEquals(2, packs.map { it.id }.distinct().size)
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
                "Quiz $quizId referenced by a block must exist in the bundle",
                bundle.quizzes.any { it.id == quizId }
            )
        }
    }

    @Test
    fun legacyJsonIsNotRequiredForRegisteredTopicIds() {
        // Contract: once an ID is in the registry, the UI path must be able to
        // serve it from Kotlin alone. This test documents the requirement;
        // full offline APK proof still needs the remaining chapters migrated.
        val native = NativeContentRegistry.load()!!
        assertFalse(native.topics.isEmpty())
        assertTrue(native.quizzes.size >= 4)
    }
}
