package ir.cctvacademy.nativeapp.content

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InternalLinkParsingTest {
    private fun firstBlock(type: String, raw: String): ContentBlock {
        val block = JSONObject()
            .put("type", type).put("id", "block:t1:test").put("order", 1)
            .put("source_path", "1").put("source_ref", "#t1::node[1]")
            .put("text", "plain").put("safe_raw_html", raw)
        val topic = JSONObject().put("native_id", "t1").put("source_html_id", "t1").put("title", "T")
            .put("blocks", JSONArray().put(block))
        val json = JSONObject().put("topics", JSONArray().put(topic)).toString()
        return ContentFixtureReader.readTopics(json).getValue("t1").blocks.single()
    }

    @Test
    fun internalAnchorBecomesLinkSegmentAndKeepsSurroundingText() {
        val block = firstBlock("paragraph", "<p>see <a href=\"#t17\">ping</a> now</p>") as RichTextBlock
        assertEquals(
            listOf(
                RichTextSegment("see ", false),
                RichTextSegment("ping", false, "#t17"),
                RichTextSegment(" now", false),
            ),
            block.segments,
        )
    }

    @Test
    fun linkAndCodeCanShareOneParagraph() {
        val block = firstBlock("paragraph", "<p><code>ping</code> and <a href='#t18'>ICMP</a></p>") as RichTextBlock
        assertEquals(2, block.segments.count { it.isCode || it.linkHref != null })
        assertTrue(block.segments.first().isCode)
        assertEquals("#t18", block.segments.last().linkHref)
    }

    @Test
    fun inlineFragmentWithOnlyALinkIsTappable() {
        val block = firstBlock("html_fragment", "<a href=\"#t20\">OSI</a>") as RichTextBlock
        assertEquals(listOf(RichTextSegment("OSI", false, "#t20")), block.segments)
    }

    @Test
    fun anchorWithoutInternalHrefStaysPlainParagraph() {
        // External hrefs are stripped by the fixture sanitizer, leaving a bare <a>; behaviour must not change.
        val block = firstBlock("paragraph", "<p>see <a>ping</a></p>")
        assertTrue(block is ParagraphBlock)
    }

    @Test
    fun emptyHashTargetIsNotALink() {
        val block = firstBlock("paragraph", "<p><a href=\"#\">top</a></p>")
        assertTrue(block is ParagraphBlock)
    }
}
