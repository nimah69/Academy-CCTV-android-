package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class AppendixEAssetTest {
    private val content by lazy {
        AppendixEReader.read(File("src/main/assets/appendix-e-native.json.gz").inputStream())
    }

    @Test fun preservesSourceIdentityAndAllChallengeDetails() {
        assertEquals(AppendixEReader.SOURCE_SHA256, content.sourceHtmlSha256)
        assertEquals(141, content.challenges.size)
        assertEquals("ch1", content.challenges.first().id)
        assertEquals("ch141", content.challenges.last().id)
        assertEquals(439, content.challenges.sumOf { it.steps.size })
        assertEquals(3, content.references.size)
        assertEquals(6, content.commonMistakes.size)
    }

    @Test fun filtersPreserveSourceTechnologySemanticsAndOrder() {
        assertEquals(60, content.challenges.count { it.technology == "all" })
        assertEquals(100, filterAppendixEChallenges(content.challenges, "an").size)
        assertEquals(101, filterAppendixEChallenges(content.challenges, "ip").size)
        assertEquals(101, filterAppendixEChallenges(content.challenges, "an").size)
        assertEquals(101, filterAppendixEChallenges(content.challenges, "ip").size)
        assertEquals(listOf("ch2", "ch3"), filterAppendixEChallenges(content.challenges, query = "DVR").take(2).map { it.id })
        assertEquals(10, filterAppendixEChallenges(content.challenges, category = "s").size)
        assertEquals(9, filterAppendixEChallenges(content.challenges, "an", "s").size)
    }

    @Test fun calculatorMatchesSourceFormulaAndRejectsInvalidInputs() {
        val result = calculateDcVoltageDrop(0.5, 50.0, 0.5, 12.0)!!
        assertEquals(3.5, result.dropV, 0.000001)
        assertEquals(29.1666667, result.percent, 0.0001)
        assertEquals(8.5, result.cameraVoltageV, 0.000001)
        assertNull(calculateDcVoltageDrop(0.5, 50.0, 0.0, 12.0))
        assertNull(calculateDcVoltageDrop(-1.0, 50.0, 0.5, 12.0))
    }
}
