package ir.cctvacademy.nativeapp.content

import ir.cctvacademy.nativeapp.domain.PracticeItem
import ir.cctvacademy.nativeapp.domain.validatePractice
import java.io.File
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class PracticesFixtureTest {
    private val json by lazy { File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8) }
    private val practices by lazy { ContentFixtureReader.readPractices(json) }
    private val index by lazy { SourceNavigationIndex.parse(File("src/main/assets/source-topic-index-v1.json").readText(Charsets.UTF_8)) }
    private val chapter3Ids = listOf("p31-19", "p34-20", "p35-21", "p37-22", "p40-23", "p40-626", "p40-627", "p32-630", "p32-631", "p33-632", "p34-634")

    private fun byId(id: String): PracticeItem = practices.first { it.item.id == id }.item

    @Test fun showsAll11Chapter3PracticesFromTheFixtureWithoutDuplicates() {
        val ids = practices.map { it.item.id }
        assertEquals("no duplicate practice ids", ids.size, ids.toSet().size)
        assertTrue(ids.containsAll(chapter3Ids))
        val groups = ir.cctvacademy.nativeapp.ui.groupPracticesByChapter(practices, index)
        assertEquals(11, groups.first { it.first == 3 }.second.size)
        assertEquals(chapter3Ids.toSet(), groups.first { it.first == 3 }.second.map { it.item.id }.toSet())
        assertEquals("every practice belongs to exactly one group", practices.size, groups.sumOf { it.second.size })
    }

    @Test fun keepsTheFiveFormerSeedPracticesAsRealSourceItems() {
        listOf("p3-1", "p5-2", "p7-3", "p12-7", "p331-702").forEach { id ->
            assertTrue("$id must still be available", practices.any { it.item.id == id })
        }
    }

    @Test fun supportsEverySourcePracticeType() {
        assertEquals(setOf("single", "multi", "numeric", "order", "spot"), practices.map { it.item.type }.toSet())
    }

    @Test fun singleChoiceValidatesTheSourceAnswerIndex() {
        val p = byId("p3-1")
        assertEquals(listOf(0), p.answerIndices)
        assertTrue(validatePractice(p, selected = setOf(0)))
        assertFalse(validatePractice(p, selected = setOf(1)))
        assertEquals(4, p.options.size)
    }

    @Test fun multiChoiceNeedsTheExactAnswerSet() {
        val p = byId("p5-2")
        assertEquals(listOf(0, 1, 3), p.answerIndices)
        assertTrue(validatePractice(p, selected = setOf(0, 1, 3)))
        assertFalse(validatePractice(p, selected = setOf(0, 1)))
        assertFalse(validatePractice(p, selected = setOf(0, 1, 2, 3)))
    }

    @Test fun numericUsesSourceToleranceAndUnit() {
        val p = byId("p7-3")
        assertEquals(30.0, p.numericAnswer!!, 0.0)
        assertEquals("آدرس", p.unit)
        assertTrue(validatePractice(p, numericInput = "30"))
        assertTrue(validatePractice(p, numericInput = " 30,0 "))
        assertFalse(validatePractice(p, numericInput = "32"))
        assertFalse(validatePractice(p, numericInput = "abc"))
        val ch3 = byId("p34-634")
        assertNotNull(ch3.numericAnswer)
        assertTrue(validatePractice(ch3, numericInput = ch3.numericAnswer.toString()))
    }

    @Test fun orderingNeedsTheSourceSequence() {
        val p = byId("p12-7")
        assertEquals(p.options.indices.toList(), p.answerIndices)
        assertTrue(validatePractice(p, order = p.answerIndices))
        assertFalse(validatePractice(p, order = p.answerIndices.reversed()))
    }

    @Test fun spotCarriesStaticSvgAndAnswerKey() {
        val p = byId("p331-702")
        assertEquals("D", p.spotAnswer)
        assertTrue(p.spotSvg!!.contains("data-k=\"D\""))
        assertFalse(p.spotSvg!!.contains("<animate", ignoreCase = true))
        assertTrue(validatePractice(p, spot = "D"))
        assertFalse(validatePractice(p, spot = "B"))
    }

    @Test fun teachingFieldsAreKeptAndMatchTheFixtureRows() {
        val rows = JSONObject(json).getJSONArray("practices")
        assertEquals(rows.length(), practices.size)
        for (i in 0 until rows.length()) {
            val r = rows.getJSONObject(i)
            val p = practices[i].item
            assertEquals(r.getString("source_practice_id"), p.id)
            assertEquals(r.getString("title"), p.title)
            assertEquals(r.getString("prompt"), p.question)
            assertEquals(r.getString("explanation"), p.explanation)
            assertEquals(r.getString("common_error"), p.commonError)
            assertEquals(r.getString("safety_note"), p.safetyNote)
            assertTrue("${p.id} has explanation", p.explanation.isNotBlank())
            if (p.type in setOf("single", "multi", "order")) assertTrue("${p.id} has options", p.options.size >= 2)
        }
    }

    @Test fun practicesFollowSourceBankOrder() {
        // The fixture lists practices in source-index order; the reader must not reorder them.
        val rows = JSONObject(json).getJSONArray("practices")
        assertEquals(List(rows.length()) { rows.getJSONObject(it).getString("source_practice_id") }, practices.map { it.item.id })
    }
}
