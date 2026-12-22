package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.*
import org.junit.Test

class ChapterOneNetworkLabEnginesTest {
    @Test fun privatePublicClassificationMatchesSourceRanges() {
        assertEquals(SourceLabTone.SUCCESS, SourceHtmlLabEngines.classifyPrivatePublicIp("10.2.3.4").tone)
        assertEquals(SourceLabTone.SUCCESS, SourceHtmlLabEngines.classifyPrivatePublicIp("172.16.0.1").tone)
        assertEquals(SourceLabTone.SUCCESS, SourceHtmlLabEngines.classifyPrivatePublicIp("172.31.255.254").tone)
        assertEquals(SourceLabTone.SUCCESS, SourceHtmlLabEngines.classifyPrivatePublicIp("192.168.1.50").tone)
        listOf("0.1.2.3", "127.0.0.1", "169.254.1.2", "100.64.0.1", "192.0.2.1", "198.51.100.2", "203.0.113.8", "224.0.0.1").forEach {
            assertEquals(it, SourceLabTone.WARNING, SourceHtmlLabEngines.classifyPrivatePublicIp(it).tone)
        }
        assertTrue(SourceHtmlLabEngines.classifyPrivatePublicIp("8.8.8.8").text.contains("خارج از محدوده Private"))
        assertEquals(SourceLabTone.ERROR, SourceHtmlLabEngines.classifyPrivatePublicIp("192.168.1.256").tone)
    }

    @Test fun sameSubnetRejectsInvalidAndDuplicateAddressesAndHandlesBoundaries() {
        assertEquals(SourceLabTone.SUCCESS, SourceHtmlLabEngines.sameSubnet("192.168.1.50", "192.168.1.200", 24).tone)
        assertTrue(SourceHtmlLabEngines.sameSubnet("192.168.1.50", "192.168.1.200", 24).text.contains("192.168.1.0/24"))
        assertEquals(SourceLabTone.ERROR, SourceHtmlLabEngines.sameSubnet("192.168.1.50", "192.168.2.10", 24).tone)
        assertTrue(SourceHtmlLabEngines.sameSubnet("192.168.1.50", "192.168.2.10", 24).text.contains("دو شبکه جدا"))
        assertTrue(SourceHtmlLabEngines.sameSubnet("192.168.1.50", "192.168.1.50", 24).text.contains("IP تکراری"))
        assertTrue(SourceHtmlLabEngines.sameSubnet("10.0.0.1", "10.0.0.2", 31).text.contains("/31"))
        assertTrue(SourceHtmlLabEngines.sameSubnet("10.0.0.1", "10.0.0.2", 32).text.contains("دو شبکه جدا"))
        assertTrue(SourceHtmlLabEngines.sameSubnet("10.0.0.1", "10.0.0.2", 33).text.contains("پیشوند CIDR"))
        assertTrue(SourceHtmlLabEngines.sameSubnet("10.0.0.256", "10.0.0.2", 24).text.contains("IP نامعتبر"))
    }

    @Test fun gatewayAnalysisMatchesSameNetworkAndRoutedCases() {
        val local = SourceHtmlLabEngines.gatewayRequired("192.168.1.50", "192.168.1.200", 24)
        assertEquals(SourceLabTone.SUCCESS, local.tone)
        assertTrue(local.text.contains("Gateway برای ارتباط مستقیم لازم نیست"))
        val routed = SourceHtmlLabEngines.gatewayRequired("192.168.1.50", "192.168.2.10", 24)
        assertEquals(SourceLabTone.ERROR, routed.tone)
        assertTrue(routed.text.contains("Router/Gateway لازم است"))
        assertTrue(SourceHtmlLabEngines.gatewayRequired("10.0.0.1", "10.0.0.1", 24).text.contains("IP تکراری"))
        assertTrue(SourceHtmlLabEngines.gatewayRequired("10.0.0.1", "10.0.0.2", 32).text.contains("/32"))
        assertTrue(SourceHtmlLabEngines.gatewayRequired("10.0.0.1", "10.0.0.2", -1).text.contains("پیشوند CIDR"))
    }

    @Test fun subnetCalculatorMatchesHtmlOutputIncludingSpecialPrefixes() {
        assertEquals(
            "Mask: 255.255.255.192\\nNetwork: 192.168.10.64\\nBroadcast: 192.168.10.127\\nRange: 192.168.10.65 - 192.168.10.126\\nUsable hosts: 62",
            SourceHtmlLabEngines.subnetCalculator("192.168.10.77", "26")
        )
        assertTrue(SourceHtmlLabEngines.subnetCalculator("10.0.0.1", "31").contains("2 (point-to-point, RFC 3021)"))
        assertTrue(SourceHtmlLabEngines.subnetCalculator("10.0.0.1", "32").contains("1 (host route)"))
        assertEquals("Invalid IP or prefix", SourceHtmlLabEngines.subnetCalculator("10.0.0.256", "24"))
        assertEquals("Invalid IP or prefix", SourceHtmlLabEngines.subnetCalculator("10.0.0.1", "33"))
    }
}
