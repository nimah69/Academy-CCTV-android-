package ir.cctvacademy.nativeapp.content

import java.io.File
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class InternalLinksTest {
    private val fixtureJson by lazy { File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8) }
    private val topics by lazy { ContentFixtureReader.readTopics(fixtureJson) }
    private val index by lazy {
        SourceNavigationIndex.parse(File("src/main/assets/source-topic-index-v1.json").readText(Charsets.UTF_8))
    }
    private val chapter3 = listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33")

    private fun flatten(blocks: List<ContentBlock>): List<ContentBlock> = blocks.flatMap { b ->
        listOf(b) + when (b) {
            is CalloutBlock -> flatten(b.children)
            is ContainerBlock -> flatten(b.children)
            else -> emptyList()
        }
    }

    private fun links(topicId: String): List<RichTextSegment> =
        flatten(topics.getValue(topicId).blocks).filterIsInstance<RichTextBlock>().flatMap { it.segments }.filter { it.linkHref != null }

    @Test fun navigationIndexCoversAllSourceTopicsAndAppendices() {
        assertEquals(383, index.topics.size)
        assertEquals(9, index.appendices.size)
        assertTrue("t18" in index.topics && "apA" in index.appendices)
        assertEquals("MTU", index.topics.getValue("t33").title)
    }

    @Test fun parsesOnlyPlainIdAnchors() {
        assertEquals("t18", InternalLinks.targetId("#t18"))
        assertEquals("apB", InternalLinks.targetId(" #apB "))
        assertNull(InternalLinks.targetId("https://example.com/#t18"))
        assertNull(InternalLinks.targetId("#"))
        assertNull(InternalLinks.targetId(""))
        assertNull(InternalLinks.targetId("#t1 .lab[1]"))
        assertNull(InternalLinks.targetId("#<script>"))
    }

    @Test fun resolvesTopicsAppendicesAndControlsInvalidTargets() {
        assertEquals(LinkTarget.Topic("t26"), InternalLinks.resolve("#t26", index))
        assertEquals("topic/t26", InternalLinks.resolve("#t26", index).route)
        assertEquals("appendix/apD", InternalLinks.resolve("#apD", index).route)
        listOf("#t99999", "#nope", "https://x.test", "", "#academy-content-missing").forEach {
            val r = InternalLinks.resolve(it, index)
            assertTrue("$it must be invalid", r is LinkTarget.Invalid)
            assertNull("$it must not be navigable", r.route)
        }
    }

    @Test fun chapter3HasExactlyTheFifteenSourceInternalLinksInSourceOrder() {
        val expected = mapOf(
            "t17" to listOf("#t18", "#t26", "#t33", "#t34"),
            "t18" to listOf("#t19", "#t29", "#t31", "#t24"),
            "t19" to listOf("#t20", "#t5", "#t6", "#t13", "#t29", "#t14"),
            "t20" to listOf("#t19"),
        )
        chapter3.forEach { id -> assertEquals("links of $id", expected[id].orEmpty(), links(id).map { it.linkHref }) }
        assertEquals(15, chapter3.sumOf { links(it).size })
    }

    @Test fun everyChapter3LinkResolvesToARealSourceTopicAndSplitsMigratedFromPending() {
        val all = chapter3.flatMap { links(it) }.map { InternalLinks.resolve(it.linkHref!!, index) }
        assertTrue(all.all { it is LinkTarget.Topic })
        val migrated = all.count { (it as LinkTarget.Topic).id in topics }
        assertEquals(7, migrated)               // t18 t33 t19 t24 t20 t14 t19 are in the fixture
        assertEquals(8, all.size - migrated)    // t26 t34 t29 t31 t5 t6 t13 t29 -> controlled "not migrated" page
    }

    @Test fun linkLabelsKeepSourceTextAndNeverDuplicate() {
        // The visible text of every link paragraph equals the source paragraph text (whitespace-normalised).
        val root = JSONObject(fixtureJson)
        val sourceText = mutableMapOf<String, String>()
        fun collect(arr: org.json.JSONArray) {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val kids = o.optJSONArray("children") ?: org.json.JSONArray()
                val childHasAnchor = (0 until kids.length()).any { kids.getJSONObject(it).optString("safe_raw_html").contains("href=\"#") }
                // the owner of an anchor is the innermost block whose own HTML holds it (containers repeat their children's HTML)
                if (o.optString("safe_raw_html").contains("href=\"#") && !childHasAnchor) sourceText[o.getString("id")] = o.optString("text")
                if (kids.length() > 0) collect(kids)
            }
        }
        val ts = root.getJSONArray("topics")
        for (i in 0 until ts.length()) if (ts.getJSONObject(i).getString("native_id") in chapter3) collect(ts.getJSONObject(i).getJSONArray("blocks"))
        val norm = { s: String -> s.replace(Regex("\\s+"), " ").trim() }
        val blocks = chapter3.flatMap { flatten(topics.getValue(it).blocks) }.filterIsInstance<RichTextBlock>().filter { b -> b.segments.any { it.linkHref != null } }
        assertEquals(sourceText.keys, blocks.map { it.id }.toSet())
        blocks.forEach { b ->
            assertEquals(norm(sourceText.getValue(b.id)), norm(b.segments.joinToString("") { it.text }))
            val labels = b.segments.filter { it.linkHref != null }
            assertTrue(labels.all { it.text.isNotBlank() })
        }
        // each source anchor produces exactly one segment (no duplicates)
        assertEquals(15, blocks.sumOf { b -> b.segments.count { it.linkHref != null } })
    }

    @Test fun navigatorOpensValidLinksOnceAndIgnoresInvalidOnes() {
        val routes = mutableListOf<String>()
        val nav = InternalLinkNavigator(index) { routes += it }
        assertTrue(nav.open("#t18"))
        assertTrue(nav.open("#t26"))          // valid but not migrated -> still navigates to the controlled page
        assertFalse(nav.open("#does-not-exist"))
        assertFalse(nav.open("https://example.com"))
        assertEquals(listOf("topic/t18", "topic/t26"), routes)
    }

    @Test fun otherChaptersUseTheSameMechanism() {
        // t14 (chapter 1) and t382 contain source links that are now clickable segments too.
        assertTrue(links("t14").isNotEmpty())
        assertTrue(links("t14").all { InternalLinks.resolve(it.linkHref!!, index) is LinkTarget.Topic })
        assertTrue(links("t382").isNotEmpty())
    }
}
