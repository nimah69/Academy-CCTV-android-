package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.*
import org.junit.Test

class SourceHtmlLabEnginesTest {
    @Test fun pingSimulatorValidatesIpAndDistinguishesFourRealConditions() {
        assertEquals(SourceLabTone.SUCCESS, SourceHtmlLabEngines.ping("192.168.1.50", PingCondition.OK).tone)
        assertTrue(SourceHtmlLabEngines.ping("192.168.1.50", PingCondition.OK).text.contains("تصویر ممکن است هنوز کار نکند"))
        assertEquals(SourceLabTone.WARNING, SourceHtmlLabEngines.ping("192.168.1.50", PingCondition.ICMP_BLOCKED).tone)
        assertTrue(SourceHtmlLabEngines.ping("192.168.1.50", PingCondition.ICMP_BLOCKED).text.contains("پورت ۵۵۴"))
        assertEquals(SourceLabTone.ERROR, SourceHtmlLabEngines.ping("192.168.1.50", PingCondition.VLAN_WRONG).tone)
        assertEquals(SourceLabTone.ERROR, SourceHtmlLabEngines.ping("192.168.1.50", PingCondition.OFFLINE).tone)
        assertEquals("✗ IP نامعتبر", SourceHtmlLabEngines.ping("192.168.1.256", PingCondition.OK).text)
        assertEquals("✗ IP نامعتبر", SourceHtmlLabEngines.ping("۱۹۲.۱۶۸.۱.۵۰", PingCondition.OK).text)
    }

    @Test fun cameraBodyPickerRequiresTheThreeSourceMappings() {
        assertEquals(SourceLabTone.SUCCESS, SourceHtmlLabEngines.cameraBodyPicker("dome", "bullet", "turret").tone)
        assertTrue(SourceHtmlLabEngines.cameraBodyPicker("dome", "dome", "turret").text.startsWith("2 از ۳ درست"))
        assertTrue(SourceHtmlLabEngines.cameraBodyPicker("", "", "").text.startsWith("0 از ۳ درست"))
    }

    @Test fun routerLabUsesPrefixMaskAndHandlesBoundaryPrefixes() {
        assertTrue(SourceHtmlLabEngines.routerRoute("192.168.1.20", "24", "192.168.1.200").text.contains("همان شبکه"))
        assertTrue(SourceHtmlLabEngines.routerRoute("192.168.1.20", "24", "192.168.2.10").text.contains("شبکهٔ دیگر"))
        assertTrue(SourceHtmlLabEngines.routerRoute("10.0.0.1", "0", "192.168.1.1").text.contains("همان شبکه"))
        assertTrue(SourceHtmlLabEngines.routerRoute("10.0.0.1", "32", "10.0.0.1").text.contains("همان شبکه"))
        assertTrue(SourceHtmlLabEngines.routerRoute("192.168.1.20", "24.5", "192.168.1.200").text.contains("همان شبکه"))
        assertEquals("ورودی نامعتبر است.", SourceHtmlLabEngines.routerRoute("10.0.0.1", "33", "10.0.0.2").text)
        assertEquals("ورودی نامعتبر است.", SourceHtmlLabEngines.routerRoute("10.0.0.256", "24", "10.0.0.2").text)
    }

    @Test fun mtuLabMirrorsSourceScriptForDropOkAndEmptyInput() {
        val drop = SourceHtmlLabEngines.mtuCheck("1600", 1500)
        assertEquals(SourceLabTone.ERROR, drop.tone)
        assertTrue(drop.text.contains("اندازه بسته: 1600 بایت · MTU: 1500 بایت"))
        assertTrue(drop.text.contains("اضافه: 100 بایت"))
        val ok = SourceHtmlLabEngines.mtuCheck("1400", 1500)
        assertEquals(SourceLabTone.SUCCESS, ok.tone)
        assertTrue(ok.text.contains("حاشیه: 100 بایت."))
        // boundary: equal size is compatible with margin 0 (source uses size > mtu)
        assertEquals(SourceLabTone.SUCCESS, SourceHtmlLabEngines.mtuCheck("1492", 1492).tone)
        assertTrue(SourceHtmlLabEngines.mtuCheck("1492", 1492).text.contains("حاشیه: 0 بایت."))
        assertEquals("✗ اندازه بسته را وارد کن", SourceHtmlLabEngines.mtuCheck("", 1500).text)
        assertEquals("✗ اندازه بسته را وارد کن", SourceHtmlLabEngines.mtuCheck("0", 1500).text)
        assertEquals("✗ اندازه بسته را وارد کن", SourceHtmlLabEngines.mtuCheck("abc", 1500).text)
        assertEquals(SourceLabTone.ERROR, SourceHtmlLabEngines.mtuCheck("1501", 1500).tone)
        assertEquals(SourceLabTone.ERROR, SourceHtmlLabEngines.mtuCheck("9001", 9000).tone)
    }

    /** 72 cases produced by executing the source index.html Lab 33 handler in Node (tools/generate_mtu_golden.py). */
    @Test fun mtuEngineEqualsTheSourceJavaScriptOnEveryGoldenCase() {
        val stream = checkNotNull(javaClass.classLoader.getResourceAsStream("mtu-golden.json")) { "mtu-golden.json missing" }
        val cases = org.json.JSONObject(stream.bufferedReader(Charsets.UTF_8).readText()).getJSONArray("cases")
        assertEquals(72, cases.length())
        for (i in 0 until cases.length()) {
            val c = cases.getJSONObject(i)
            val result = SourceHtmlLabEngines.mtuCheck(c.getString("size"), c.getInt("mtu"))
            val label = "size='${c.getString("size")}' mtu=${c.getInt("mtu")}"
            assertEquals(label, c.getString("text"), result.text)
            assertEquals(label, c.getString("tone"), if (result.tone == SourceLabTone.SUCCESS) "SUCCESS" else "ERROR")
        }
    }
}
