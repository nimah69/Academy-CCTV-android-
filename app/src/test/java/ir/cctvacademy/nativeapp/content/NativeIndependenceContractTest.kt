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
        assertEquals(80, topics.size)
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
        val ids = NativeContentRegistry.packIds
        assertEquals(80, ids.size)
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test
    fun migratedWorkshopsCarryTypedContentAndNoHtml() {
        val labs = NativeContentRegistry.load()!!.labs
        val workshops = labs.filter { it.category == LabCategory.WORKSHOP }
        assertEquals(5, workshops.size)
        workshops.forEach { lab ->
            assertTrue(lab.id, lab.workshop!!.steps.isNotEmpty())
        }
        assertTrue(labs.all { it.safeRawHtml.isEmpty() })
    }

    @Test
    fun tablesStayTypedAndEveryBlockReferenceResolves() {
        val bundle = NativeContentRegistry.load()!!
        fun flatten(blocks: List<ContentBlock>): List<ContentBlock> = blocks.flatMap { block ->
            listOf(block) + when (block) {
                is CalloutBlock -> flatten(block.children)
                is ContainerBlock -> flatten(block.children)
                else -> emptyList()
            }
        }
        val blocks = bundle.topics.flatMap { flatten(it.blocks) }
        assertEquals(14, blocks.filterIsInstance<TableBlock>().count { it.rows.isNotEmpty() })
        assertEquals(blocks.size, blocks.map { it.id }.distinct().size)
        val quizIds = bundle.quizzes.map { it.id }.toSet()
        val labIds = bundle.labs.flatMap { listOf(it.id, it.source.sourceRef) }.toSet()
        blocks.forEach { block ->
            when (block) {
                is QuizBlock -> assertTrue("quiz ${block.quizId}", block.quizId in quizIds)
                is PracticeBlock -> assertNotNull(
                    "practice ${block.practiceId}",
                    resolvePracticeReference(block.practiceId, bundle.practices),
                )
                is LabBlock -> assertTrue("lab ${block.labId}", block.labId in labIds)
                else -> Unit
            }
        }
    }
}
