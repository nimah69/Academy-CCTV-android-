package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class AppendixIAssetTest {
    private val appendix by lazy {
        PackagedAppendixLoader.load("appendix-i-native") { name -> File("src/main/assets/$name").inputStream() }
            ?: error("Packaged Appendix I asset must load")
    }
    private fun flatten(blocks: List<ContentBlock>): List<ContentBlock> = blocks.flatMap { b ->
        listOf(b) + when (b) {
            is ContainerBlock -> flatten(b.children)
            is CalloutBlock -> flatten(b.children)
            else -> emptyList()
        }
    }
    @Test fun preservesSourceIdentityAndSections() {
        assertEquals("appendix:apI", appendix.id)
        assertEquals("apI", appendix.sourceHtmlId)
        assertEquals("قالب پاسخ مصاحبه: جمله‌های آماده و الگوی ۹مرحله‌ای عیب‌یابی", appendix.title)
        assertEquals("9be6b7c49688c7710c652af792b41c25c0af51e4f45227d63a547aa648e3d83f", appendix.source.rawHtmlSha256)
        val headings = flatten(appendix.blocks).filterIsInstance<HeadingBlock>().filter { it.level == 3 }
        assertEquals(listOf("الف) ساختار هر پاسخ: سه قدم","ب) ۱۲ جملهٔ آمادهٔ مصاحبه","ج) الگوی ۹مرحله‌ای عیب‌یابی"), headings.map { it.text })
    }
    @Test fun preservesTwelveAnswersAndNineStepThreeColumnTable() {
        val all = flatten(appendix.blocks)
        val cards = all.filterIsInstance<CalloutBlock>().filter { it.style == CalloutStyle.EXAMPLE && it.label?.firstOrNull()?.let { c -> c in '۱'..'۹' || c in '0'..'9' } == true }
        assertEquals(12, cards.size)
        val tables = all.filterIsInstance<TableBlock>()
        assertEquals(1, tables.size)
        assertEquals(10, tables.single().rows.size)
        assertTrue(tables.single().rows.all { it.size == 3 })
        assertTrue(tables.single().rows.first().all { it.header })
        assertTrue(all.filterIsInstance<CalloutBlock>().any { "${it.label.orEmpty()} ${it.text}".contains("۲۰ دوربین هم‌زمان قطع شدند") })
    }
    @Test fun retainsInternalTargetsWithoutRemoteOrExecutableMarkup() {
        assertEquals(listOf("t294","apH"), appendix.references.map { it.targetId })
        assertTrue(appendix.references.all { it.kind == "internal" })
        assertTrue(flatten(appendix.blocks).none { it.source.safeRawHtml?.contains("https://") == true })
    }
}
