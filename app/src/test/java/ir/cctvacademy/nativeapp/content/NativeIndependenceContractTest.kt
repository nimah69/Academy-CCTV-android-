package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Independence contracts for bulk Native packs (no Assets/JSON/Context). */
class NativeIndependenceContractTest {

    @Test
    fun registryLoadsAllChapterOneTopicIds() {
        val bundle = NativeContentRegistry.load()
        assertNotNull(bundle)
        val topics = bundle!!.topics.map { it.id }.toSet()
        val expected = listOf(
            "t1", "t2", "t3", "t10", "t5", "t6", "t7", "t381", "t8", "t382",
            "t9", "t11", "t12", "t137", "t138", "t13", "t14", "t15", "t4"
        )
        assertEquals(19, topics.size)
        expected.forEach { id -> assertTrue("missing $id", id in topics) }
    }

    @Test
    fun noEmbeddedRawHtmlInMigratedTopics() {
        val bundle = NativeContentRegistry.load()!!
        for (topic in bundle.topics) {
            assertTrue(topic.source.safeRawHtml.isNullOrEmpty())
            for (block in topic.blocks) {
                assertTrue(block.source.safeRawHtml.isNullOrEmpty())
            }
        }
    }

    @Test
    fun bulkPackIdsAreUnique() {
        val packs = listOf(
            ChapterOneNativePackA,
            ChapterOneNativePackB,
            ChapterOneNativePackC,
            ChapterOneNativePackD,
        )
        assertEquals(4, packs.map { it.id }.distinct().size)
    }
}
