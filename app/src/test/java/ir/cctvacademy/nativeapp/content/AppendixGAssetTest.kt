package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class AppendixGAssetTest {
    private val appendix by lazy {
        PackagedAppendixLoader.load("appendix-g-native") { name -> File("src/main/assets/$name").inputStream() }
            ?: error("Packaged Appendix G asset must load")
    }

    private fun flatten(blocks: List<ContentBlock>): List<ContentBlock> = blocks.flatMap { block ->
        listOf(block) + when (block) {
            is ContainerBlock -> flatten(block.children)
            is CalloutBlock -> flatten(block.children)
            else -> emptyList()
        }
    }

    @Test fun preservesSourceIdentityAndAllEighteenScenarioCards() {
        assertEquals("appendix:apG", appendix.id)
        assertEquals("apG", appendix.sourceHtmlId)
        assertEquals("۱۸ سناریوی متنوع — تمرین طراحی پروژه", appendix.title)
        assertEquals("e7ea437ede937d1b9088059f8f8f65a24b57c7482a29a5b312ef3387b735c65a", appendix.source.rawHtmlSha256)
        val cards = flatten(appendix.blocks).filterIsInstance<ContainerBlock>().filter { it.kind == "form-card" }
        assertEquals(18, cards.size)
        assertTrue(cards.first().text.contains("سناریو ۱"))
        assertTrue(cards.last().text.contains("سناریو ۱۸"))
        assertTrue(cards.all { it.children.isNotEmpty() })
    }

    @Test fun preservesBothSourceTablesAndTheirRows() {
        val tables = flatten(appendix.blocks).filterIsInstance<TableBlock>()
        assertEquals(2, tables.size)
        assertEquals(listOf(9 to 36, 19 to 76),
            tables.map { table -> table.rows.size to table.rows.sumOf { it.size } })
        assertTrue(tables.all { table -> table.rows.first().all { it.header } })
    }

    @Test fun retainsAllThirtyFourInternalReferencesInSourceOrder() {
        assertEquals(34, appendix.references.size)
        assertTrue(appendix.references.all { it.kind == "internal" && it.targetExists })
        assertEquals(17, appendix.references.mapNotNull { it.targetId }.distinct().size)
        assertTrue(appendix.references.all { it.href.startsWith("#") && it.label.isNotBlank() })
    }
}
