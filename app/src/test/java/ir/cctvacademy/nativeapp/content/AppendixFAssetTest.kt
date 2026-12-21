package ir.cctvacademy.nativeapp.content

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test

class AppendixFAssetTest {
    private val appendix by lazy {
        PackagedAppendixLoader.load("appendix-f-native") { name -> File("src/main/assets/$name").inputStream() }
            ?: error("Packaged Appendix F asset must load")
    }

    private fun flatten(blocks: List<ContentBlock>): List<ContentBlock> = blocks.flatMap { block ->
        listOf(block) + when (block) {
            is ContainerBlock -> flatten(block.children)
            is CalloutBlock -> flatten(block.children)
            else -> emptyList()
        }
    }

    private fun norm(text: String) = text.replace(Regex("\\s+"), " ").trim()

    @Test fun loadsPackagedAppendixFWithSourceIdentity() {
        assertEquals("appendix:apF", appendix.id)
        assertEquals("apF", appendix.sourceHtmlId)
        assertEquals("مقایسه برندهای رایج CCTV و شبکه", appendix.title)
        assertEquals("d2f4d4d32ff385fcdfbac276595659048fbaf19745f2cc5022e0c6e23ad1f516", appendix.source.rawHtmlSha256)
    }

    @Test fun keepsAllSixSourceTablesWithExactCellText() {
        val tables = flatten(appendix.blocks).filterIsInstance<TableBlock>()
        assertEquals(listOf(8 to 40, 6 to 30, 7 to 14, 6 to 24, 9 to 45, 4 to 12), tables.map { t -> t.rows.size to t.rows.sumOf { it.size } })
        val text = tables.joinToString("\u001e") { t -> t.rows.joinToString("\n") { row -> row.joinToString("\u001f") { norm(it.text) } } }
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
        assertEquals("83a0d16384efccdfd86e7104bbcf947a723a08c74e06f9788c48c7013d2c981b", digest)
        assertTrue("Header cells are kept as headers", tables.all { t -> t.rows.first().all { it.header } })
    }

    @Test fun keepsListsHeadingsAndCalloutsInSourceOrder() {
        val all = flatten(appendix.blocks)
        assertEquals(12, all.filterIsInstance<ListBlock>().sumOf { it.items.size })
        assertTrue(all.filterIsInstance<ListBlock>().any { it.ordered && it.items.size == 6 })
        val headings = all.filterIsInstance<HeadingBlock>().map { norm(it.text) }
        assertEquals(8, headings.size)
        assertEquals(
            listOf("دوربین و NVR", "شبکه و سوئیچ", "توصیه انتخاب برند", "نکات مهم انتخاب برند"),
            headings.filter { it in setOf("دوربین و NVR", "شبکه و سوئیچ", "توصیه انتخاب برند", "نکات مهم انتخاب برند") },
        )
        assertEquals(3, all.filterIsInstance<CalloutBlock>().size)
        assertTrue("No visual/omitted placeholder blocks", all.none { it is OmittedBlock })
    }
}
