package ir.cctvacademy.nativeapp.content

import ir.cctvacademy.nativeapp.data.SeedData
import ir.cctvacademy.nativeapp.data.toPersianDigits
import org.junit.Assert.*
import org.junit.Test

class BidiTextTest {
    private val L = BidiText.LRI
    private val P = BidiText.PDI
    private fun iso(s: String) = "$L$s$P"
    private fun stripControls(s: String) = s.filterNot { it == L || it == P }

    @Test fun latinListItemsAreIsolatedSoPersianCommasKeepRtlOrder() {
        assertEquals("انواع بدنه: ${iso("Dome")}، ${iso("Bullet")}، ${iso("Turret")}، ${iso("Box")}",
            BidiText.display("انواع بدنه: Dome، Bullet، Turret، Box"))
        assertEquals("از ${iso("Port Forwarding")}، ${iso("VPN")} استفاده کن", BidiText.display("از Port Forwarding، VPN استفاده کن"))
    }

    @Test fun ipMacUrlCidrAndCommandsStayIntactInsideOneIsolate() {
        assertEquals("آدرس ${iso("IP 192.168.1.1/24")} است", BidiText.display("آدرس IP 192.168.1.1/24 است"))
        assertEquals("مک ${iso("00:1A:2B:3C:4D:5E")} را ببین", BidiText.display("مک 00:1A:2B:3C:4D:5E را ببین"))
        assertEquals("آدرس ${iso("rtsp://admin:1234@192.168.1.10:554/stream1")} را بزن", BidiText.display("آدرس rtsp://admin:1234@192.168.1.10:554/stream1 را بزن"))
        assertEquals("دستور ${iso("ping -t 192.168.1.1")} را اجرا کن", BidiText.display("دستور ping -t 192.168.1.1 را اجرا کن"))
        assertEquals("ماسک ${iso("Subnet Mask 255.255.255.0")} و ${iso("CIDR")} /24", BidiText.display("ماسک Subnet Mask 255.255.255.0 و CIDR /24"))
        assertEquals("پورت ${iso("RTSP 554")} و ${iso("HTTP 80")}", BidiText.display("پورت RTSP 554 و HTTP 80"))
    }

    @Test fun punctuationAndParenthesesStayOutsideTheIsolate() {
        assertEquals("برای ${iso("RTSP")}.", BidiText.display("برای RTSP."))
        assertEquals("سرویس ویدئو (${iso("RTSP/HTTP")}) را آزمایش کن", BidiText.display("سرویس ویدئو (RTSP/HTTP) را آزمایش کن"))
        assertEquals("${iso("H.264")} و ${iso("Wi-Fi")}؟", BidiText.display("H.264 و Wi-Fi؟"))
    }

    @Test fun digitsOnlyAndPersianDigitsAreNeverConvertedOrWrapped() {
        assertEquals("پورت ۵۵۴ و 80 باز است", BidiText.display("پورت ۵۵۴ و 80 باز است"))
        assertEquals("آدرس 192.168.1.1 را وارد کن", BidiText.display("آدرس 192.168.1.1 را وارد کن"))
        assertEquals("فصل ۳ · موضوع ۴۰", BidiText.display("فصل ۳ · موضوع ۴۰"))
    }

    @Test fun pureLatinPersianOnlyAndAlreadyIsolatedTextAreUnchanged() {
        listOf("192.168.1.20", "Router", "ping -t 1.1.1.1", "", "فقط متن فارسی است").forEach { assertEquals(it, BidiText.display(it)) }
        val once = BidiText.display("از VPN استفاده کن")
        assertEquals(once, BidiText.display(once))
    }

    @Test fun neverChangesVisibleCharacters() {
        listOf(
            "از Port Forwarding، VPN استفاده کن", "rtsp://a:b@10.0.0.1:554/x را بزن", "(RTSP/HTTP) ‌Subnet‌های", "H.264، H.265 و MJPEG؟",
            "ping -t 8.8.8.8 و ipconfig /all", "پورت ۵۵۴ و ۸۰۸۰",
        ).forEach { assertEquals(it, stripControls(BidiText.display(it))) }
    }

    @Test fun zwnjSuffixesAfterLatinWordsKeepTheirJoinerOutsideTheIsolate() {
        assertEquals("${iso("Subnet")}\u200cهای شبکه", BidiText.display("Subnet\u200cهای شبکه"))
    }

    @Test fun segmentsMergePlainFragmentsAndWrapCodeAndLatinLinks() {
        val segments = listOf(
            RichTextSegment("از Port", false), RichTextSegment(" Forwarding و ", false),
            RichTextSegment("ping -t 1.1.1.1", true), RichTextSegment(" ", false),
            RichTextSegment("MTU", false, "#t33"), RichTextSegment(" و ", false), RichTextSegment("ARP لایه ۲", false, "#t13"),
        )
        val out = BidiText.isolateSegments(segments)
        assertEquals("از ${iso("Port Forwarding")} و ", out[0].text)
        assertEquals(iso("ping -t 1.1.1.1"), out[1].text)
        assertTrue(out[1].isCode)
        assertEquals(iso("MTU"), out.first { it.linkHref == "#t33" }.text)
        assertEquals("ARP لایه ۲", out.first { it.linkHref == "#t13" }.text)   // label with Persian: untouched
        assertEquals(segments.joinToString("") { it.text }, stripControls(out.joinToString("") { it.text }))
        // link targets survive isolation
        assertEquals(listOf("#t33", "#t13"), out.mapNotNull { it.linkHref })
    }

    @Test fun latinOnlyParagraphsAreNotTouched() {
        val segments = listOf(RichTextSegment("ping 8.8.8.8", true), RichTextSegment(" and ", false))
        assertEquals(segments, BidiText.isolateSegments(segments))
    }

    @Test fun wideTablesScrollAndNarrowTablesFit() {
        assertTrue(tableLayoutPolicy(2).fitsScreen)
        assertTrue(tableLayoutPolicy(4).fitsScreen)
        assertFalse(tableLayoutPolicy(5).fitsScreen)
        assertFalse(tableLayoutPolicy(9).fitsScreen)
        assertEquals(128, tableLayoutPolicy(6).columnWidthDp)
        val trace = SourceTrace("#t0::node[1]")
        val wide = TableBlock("b", 1, "1", trace, listOf(
            List(6) { TableCell("h$it", true) },
            listOf(TableCell("x", false, columnSpan = 3)) + List(3) { TableCell("y$it", false) },
        ))
        assertEquals(6, tableColumnCount(wide))
        assertFalse(tableLayoutPolicy(tableColumnCount(wide)).fitsScreen)
    }

    @Test fun generatedNumberLabelsUsePersianDigitsWhileSourceTextKeepsItsOwn() {
        assertEquals("۳", 3.toPersianDigits())
        assertEquals("۴۰", 40.toPersianDigits())
        assertEquals("۱۰۲۴", 1024.toPersianDigits())
        assertEquals("فصل ۳ — مدل OSI و پروتکل‌های لایه‌ها", SeedData.chapters[2].title)
        assertEquals("فصل ۲۷", SeedData.chapters[26].title.substringBefore("—").trim())
    }
}
