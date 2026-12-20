package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ir.cctvacademy.nativeapp.domain.validatePractice

class ContentBundleTest {
    private val json by lazy { File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8) }

    @Test
    fun loadsAllFixtureSectionsFromOneBundleWithoutInventingMissingSections() {
        val bundle = ContentFixtureReader.readBundle(json)
        assertEquals(1, bundle.schemaVersion)
        assertEquals("bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039", bundle.sourceHtmlSha256)
        assertEquals(3, bundle.chapterGroups.size)
        assertEquals(14, bundle.topics.size)
        assertEquals(23, bundle.quizzes.size)
        assertEquals(16, bundle.practices.size)
        assertEquals(8, bundle.labs.size)
        assertEquals(listOf("apB"), bundle.appendices.map { it.sourceHtmlId })
        // The sample contains no scenario/reference records; none are invented.
        assertTrue(bundle.scenarios.isEmpty())
        assertTrue(bundle.internalReferences.isEmpty())
    }

    @Test
    fun bundlePreservesCrossReferencesAndStableIds() {
        val bundle = ContentFixtureReader.readBundle(json)
        val topicsById = bundle.topics.associateBy { it.id }
        val quizzesById = bundle.quizzes.associateBy { it.id }
        val labsBySourceRef = bundle.labs.associateBy { it.source.sourceRef }
        assertTrue(topicsById.keys.containsAll(listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33")))
        assertTrue(bundle.practices.all { it.item.id.isNotBlank() && it.source.sourceRef.isNotBlank() })
        assertTrue(bundle.quizzes.all { it.id.isNotBlank() && it.topicId.isNotBlank() })
        assertTrue(bundle.labs.all { it.id.isNotBlank() && it.source.sourceRef.isNotBlank() })
        val blocks = listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33").flatMap { topicsById.getValue(it).blocks }
        val quizRefs = blocks.filterIsInstance<QuizBlock>()
        val labRefs = blocks.filterIsInstance<LabBlock>()
        assertEquals(16, quizRefs.size)
        assertEquals(3, labRefs.size)
        assertTrue(quizRefs.all { quizzesById.containsKey(it.quizId) })
        assertFalse(labRefs.any { ref -> labsBySourceRef.values.none { it.id == ref.labId } })
    }

    @Test
    fun everyAuditedPracticeAcceptsItsOwnSourceAnswerThroughTheDomainEngine() {
        val practices = ContentFixtureReader.readBundle(json).practices
        // The domain model is the only practice model: the content layer wraps it with source identity.
        assertEquals(setOf("single", "multi", "numeric", "order", "spot"), practices.map { it.item.type }.toSet())
        practices.forEach { entry ->
            val p = entry.item
            val accepted = when (p.type) {
                "single", "multi" -> validatePractice(p, selected = p.answerIndices.toSet())
                "numeric" -> validatePractice(p, numericInput = p.numericAnswer.toString())
                "order" -> validatePractice(p, order = p.answerIndices)
                "spot" -> validatePractice(p, spot = p.spotAnswer)
                else -> false
            }
            assertTrue("answer rejected for ${p.id}", accepted)
        }
    }
}
