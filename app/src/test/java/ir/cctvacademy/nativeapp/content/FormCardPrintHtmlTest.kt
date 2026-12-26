package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class FormCardPrintHtmlTest {
    private val appendixC by lazy {
        PackagedAppendixLoader.load("appendix-c-native") { name -> File("src/main/assets/$name").inputStream() }
            ?: error("Packaged Appendix C asset must load")
    }

    private fun flatten(blocks: List<ContentBlock>): List<ContentBlock> = blocks.flatMap { block ->
        listOf(block) + when (block) {
            is ContainerBlock -> flatten(block.children)
            is CalloutBlock -> flatten(block.children)
            else -> emptyList()
        }
    }

    private val cards by lazy { flatten(appendixC.blocks).filterIsInstance<ContainerBlock>().filter { it.kind == "form-card" } }

    private fun count(text: String, token: String): Int = text.windowed(token.length).count { it == token }

    @Test fun everySourceFormCardProducesItsOwnPrintablePageWithMatchingCounts() {
        assertEquals("Source has 21 form cards, each printable", 21, cards.size)
        var boxes = 0
        var tables = 0
        cards.forEach { card ->
            val inner = flatten(card.children)
            val html = FormCardPrintHtml.build(card)
            assertTrue(html.startsWith("<!DOCTYPE html>"))
            assertTrue(html.contains("dir=\"rtl\""))
            assertTrue("A4 page size must be explicit", html.contains("@page{size:A4"))
            assertTrue("Printable form must have a framed sheet", html.contains("class=\"sheet\""))
            assertTrue("Professional academy header must be present", html.contains("آکادمی نظارت تصویری و امنیت"))
            assertEquals("checkbox count for ${card.id}", inner.count { it is ChecklistBlock }, count(html, "<span class=\"box"))
            assertEquals("table count for ${card.id}", inner.count { it is TableBlock }, count(html, "<table>"))
            assertTrue("Title must be present for ${card.id}", FormCardPrintHtml.title(card).isNotBlank())
            assertFalse("No scripts", html.contains("<script", ignoreCase = true))
            assertFalse("No external resources", html.contains("src=", ignoreCase = true) || html.contains("<img", ignoreCase = true) || html.contains("http", ignoreCase = true))
            boxes += inner.count { it is ChecklistBlock }
            tables += inner.count { it is TableBlock }
        }
        assertEquals(70, boxes)
        assertEquals(18, tables)
    }

    @Test fun printsOnlyTheRequestedCardAndKeepsItsText() {
        val first = cards.first()
        val second = cards[1]
        val html = FormCardPrintHtml.build(first)
        val firstTitle = FormCardPrintHtml.title(first)
        assertTrue(html.contains(FormCardPrintHtml.esc(firstTitle)))
        assertFalse("Other cards must not leak into the page", html.contains(FormCardPrintHtml.esc(FormCardPrintHtml.title(second))))
        flatten(first.children).filterIsInstance<ChecklistBlock>().forEach {
            assertTrue("Checklist text kept: ${it.text}", html.contains(FormCardPrintHtml.esc(it.text)))
        }
    }

    @Test fun checkboxesPrintInTheirCurrentState() {
        val card = cards.first { card -> flatten(card.children).any { it is ChecklistBlock } }
        val items = flatten(card.children).filterIsInstance<ChecklistBlock>()
        assertEquals("All unchecked by default", 0, count(FormCardPrintHtml.build(card), "box on"))
        val html = FormCardPrintHtml.build(card, mapOf(items.first().id to true))
        assertEquals(1, count(html, "box on"))
    }

    @Test fun escapesHtmlAndSupportsSpannedCells() {
        val trace = SourceTrace("#test")
        val card = ContainerBlock(
            id = "c", order = 1, sourcePath = "1", source = trace, kind = "form-card", text = "فرم <آزمون> & \"نمونه\"",
            children = listOf(
                TableBlock("t", 1, "1.1", trace, listOf(
                    listOf(TableCell("سربرگ", true, columnSpan = 2)),
                    listOf(TableCell("<b>x</b>", false, rowSpan = 2), TableCell("y", false)),
                )),
            ),
        )
        val html = FormCardPrintHtml.build(card)
        assertTrue(html.contains("فرم &lt;آزمون&gt; &amp; &quot;نمونه&quot;"))
        assertTrue(html.contains("<th colspan=\"2\">سربرگ</th>"))
        assertTrue(html.contains("<td rowspan=\"2\">&lt;b&gt;x&lt;/b&gt;</td>"))
        assertFalse(html.contains("<b>x</b>"))
    }

    @Test fun ipCameraQuantityExpandsRowsAndKeepsFixedNetworkDevices() {
        val trace = SourceTrace("#ip")
        val card = ContainerBlock("ip", 1, "1", trace, "form-card", "۲. جدول آدرس‌دهی IP", listOf(
            TableBlock("ip-table", 1, "1.1", trace, listOf(
                listOf(TableCell("دستگاه", true), TableCell("IP", true)),
                listOf(TableCell("دوربین ۱", false), TableCell("192.168.10.___", false)),
                listOf(TableCell("دوربین ۲", false), TableCell("192.168.10.___", false)),
                listOf(TableCell("دوربین ۳", false), TableCell("192.168.10.___", false)),
                listOf(TableCell("دوربین ۴", false), TableCell("192.168.10.___", false)),
                listOf(TableCell("سوئیچ", false), TableCell("192.168.99.___", false)),
                listOf(TableCell("NVR", false), TableCell("192.168.30.___", false)),
            ))
        ))
        assertEquals("cameraCount", FormCardPrintHtml.controlFor(card)?.key)
        val html = FormCardPrintHtml.build(card, counts = mapOf("cameraCount" to 10))
        for (i in 1..10) assertTrue("camera $i must be printed", html.contains("دوربین ${i.toPersianTestDigits()}"))
        assertFalse(html.contains("دوربین ۱۱"))
        assertTrue(html.contains("سوئیچ"))
        assertTrue(html.contains("NVR"))
    }

    @Test fun analogCameraQuantityUpdatesBothTables() {
        val trace = SourceTrace("#analog")
        fun cameraTable(id: String) = TableBlock(id, 1, "1", trace, listOf(
            listOf(TableCell("شناسه دوربین", true), TableCell("مقدار", true)),
        ) + (1..8).map { listOf(TableCell("CAM-$it", false), TableCell("", false)) })
        val card = ContainerBlock("analog", 1, "1", trace, "form-card",
            "۶. فرم بازدید و شناسنامه هر دوربین آنالوگ", listOf(cameraTable("a"), cameraTable("b")))
        val html = FormCardPrintHtml.build(card, counts = mapOf("cameraCount" to 12))
        assertEquals(2, count(html, "CAM-12"))
        assertEquals(2, count(html, "CAM-1</td>"))
        assertFalse(html.contains("CAM-13"))
    }

    @Test fun faultAndCustodyFormsExposeIndependentRowControls() {
        val trace = SourceTrace("#rows")
        val fault = ContainerBlock("fault", 1, "1", trace, "form-card", "۱۰. فرم ثبت عیب و آزمون", listOf(
            TableBlock("fault-table", 1, "1.1", trace, listOf(
                listOf(TableCell("کانال/دوربین", true), TableCell("نشانه", true)),
                listOf(TableCell("", false), TableCell("", false)),
                listOf(TableCell("", false), TableCell("", false)),
            ))
        ))
        assertEquals("recordRows", FormCardPrintHtml.controlFor(fault)?.key)
        val faultHtml = FormCardPrintHtml.build(fault, counts = mapOf("recordRows" to 9))
        assertEquals(10, count(faultHtml, "<tr>"))
        val custody = ContainerBlock("custody", 1, "1", trace, "form-card", "۵. فرم Chain of Custody", listOf(
            TableBlock("events", 1, "1.1", trace, listOf(
                listOf(TableCell("زمان و منطقه", true), TableCell("از / به", true)),
                listOf(TableCell("", false), TableCell("", false)),
            ))
        ))
        assertEquals("handoffRows", FormCardPrintHtml.controlFor(custody)?.key)
        assertEquals(7, count(FormCardPrintHtml.build(custody, counts = mapOf("handoffRows" to 6)), "<tr>"))
    }

    private fun Int.toPersianTestDigits(): String = toString().map { ch ->
        if (ch in '0'..'9') ('۰'.code + (ch - '0')).toChar() else ch
    }.joinToString("")


    @Test fun migratedAppendixCExposesQuantityControlsForVerifiedVariableForms() {
        val ip = cards.first { FormCardPrintHtml.title(it).contains("جدول آدرس‌دهی IP") }
        val analog = cards.first { FormCardPrintHtml.title(it).contains("شناسنامه هر دوربین آنالوگ") }
        val fault = cards.first { FormCardPrintHtml.title(it).contains("فرم ثبت عیب و آزمون") }
        val custody = cards.first { FormCardPrintHtml.title(it).contains("Chain of Custody") }
        assertEquals(4, FormCardPrintHtml.controlFor(ip)?.defaultValue)
        assertEquals(8, FormCardPrintHtml.controlFor(analog)?.defaultValue)
        assertEquals("recordRows", FormCardPrintHtml.controlFor(fault)?.key)
        assertEquals("handoffRows", FormCardPrintHtml.controlFor(custody)?.key)
        val ipHtml = FormCardPrintHtml.build(ip, counts = mapOf("cameraCount" to 10))
        assertTrue(ipHtml.contains("دوربین ۱۰"))
        assertTrue(ipHtml.contains("سوئیچ"))
        assertTrue(ipHtml.contains("NVR"))
        val analogHtml = FormCardPrintHtml.build(analog, counts = mapOf("cameraCount" to 12))
        assertEquals(2, count(analogHtml, "CAM-12"))
        val faultHtml = FormCardPrintHtml.build(fault, counts = mapOf("recordRows" to 9))
        assertTrue(faultHtml.contains("<tr>"))
    }

}
