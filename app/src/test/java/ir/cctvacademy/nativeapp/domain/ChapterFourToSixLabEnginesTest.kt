package ir.cctvacademy.nativeapp.domain

import ir.cctvacademy.nativeapp.domain.ChapterFourToSixLabEngines as Engines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChapterFourToSixLabEnginesTest {
    @Test fun uplinkMatchesSourceFormula() {
        val result = Engines.uplink("16", "4", "1000")
        assertEquals(SourceLabTone.SUCCESS, result.tone)
        assertTrue(result.text.contains("92.0 Mbps"))
        assertEquals(SourceLabTone.ERROR, Engines.uplink("16", "4", "50").tone)
        assertEquals(SourceLabTone.ERROR, Engines.uplink("1.5", "4", "50").tone)
    }

    @Test fun poeLimitsAndBudget() {
        assertEquals(SourceLabTone.SUCCESS, Engines.poeStandard("20", "at").tone)
        assertEquals(SourceLabTone.ERROR, Engines.poeStandard("20", "af").tone)
        assertEquals(SourceLabTone.WARNING, Engines.poeBudget("8", "7", "60", "20").tone)
        assertEquals(SourceLabTone.ERROR, Engines.poeBudget("8", "7", "50", "20").tone)
        assertEquals(SourceLabTone.ERROR, Engines.poeBudget("8", "7", "60", "101").tone)
    }

    @Test fun gradedChoices() {
        assertEquals(SourceLabTone.SUCCESS, Engines.vlanAssignment(listOf("10", "10", "20", "30")).tone)
        assertEquals(SourceLabTone.ERROR, Engines.vlanAssignment(listOf("10", "", "20", "30")).tone)
        assertEquals(SourceLabTone.SUCCESS, Engines.portModes("access", "trunk", "access").tone)
        assertEquals(SourceLabTone.ERROR, Engines.portModes("trunk", "trunk", "access").tone)
    }

    @Test fun macTableLearnsThenForwards() {
        val (first, firstText) = Engines.macSend(1, 3, emptySet())
        assertEquals(setOf(1), first)
        assertTrue(firstText.contains("Flooding"))
        val (second, secondText) = Engines.macSend(3, 1, first)
        assertEquals(setOf(1, 3), second)
        assertTrue(secondText.contains("ارسال مستقیم فقط به پورت 1"))
    }
}
