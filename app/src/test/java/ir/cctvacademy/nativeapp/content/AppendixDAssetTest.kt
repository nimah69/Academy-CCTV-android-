package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class AppendixDAssetTest {
    private val appendix by lazy {
        PackagedAppendixLoader.load("appendix-d-native") { name -> File("src/main/assets/$name").inputStream() }
            ?: error("Packaged Appendix D asset must load")
    }
    private fun flatten(blocks: List<ContentBlock>): List<ContentBlock> = blocks.flatMap { block ->
        listOf(block) + when (block) {
            is ContainerBlock -> flatten(block.children)
            is CalloutBlock -> flatten(block.children)
            else -> emptyList()
        }
    }
    @Test fun loadsAppendixDWithSourceIdentity() {
        assertEquals("appendix:apD", appendix.id)
        assertEquals("apD", appendix.sourceHtmlId)
        assertEquals("کیف پول جیبی تکنسین — مرجع سریع میدانی", appendix.title)
        assertEquals("870cba365bb1205d47160454f78e7065c39a42980ed5d19910d53371693e0880", appendix.source.rawHtmlSha256)
    }
    @Test fun keepsEightIndependentCardsAndAllSixTables() {
        val all = flatten(appendix.blocks)
        val cards = all.filterIsInstance<ContainerBlock>().filter { it.kind == "form-card" }
        val tables = all.filterIsInstance<TableBlock>()
        assertEquals(8, cards.size)
        assertEquals(listOf(13 to 26, 6 to 12, 9 to 27, 7 to 21, 10 to 30, 9 to 27),
            tables.map { table -> table.rows.size to table.rows.sumOf { it.size } })
        assertTrue(tables.all { table -> table.rows.first().all { it.header } })
        assertTrue(cards.all { it.source.sourceRef.startsWith("#apD::node[") })
    }
    @Test fun keepsTwoExternalReferencesWithoutEmbeddingRemoteHtml() {
        assertEquals(2, appendix.references.size)
        assertTrue(appendix.references.all { it.kind == "external" })
        assertTrue(appendix.references.any { it.href.contains("iec/IEC%2061938") })
        assertTrue(appendix.references.any { it.href.contains("canare.co.jp") })
        assertTrue(flatten(appendix.blocks).none { it.source.safeRawHtml?.contains("https://") == true })
    }
}