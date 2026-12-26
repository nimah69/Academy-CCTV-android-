package ir.cctvacademy.nativeapp.domain

import ir.cctvacademy.nativeapp.domain.LensLabEngines as Engines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LensLabEnginesTest {
    @Test fun focalLengthMatchesSourceFormula() {
        val result = Engines.focalLength("4", "10")
        assertEquals(SourceLabTone.SUCCESS, result.tone)
        assertTrue(result.text.contains("~70°"))
        assertTrue(result.text.contains("در 10 متر: 14.0 متر"))
        assertTrue(result.text.contains("سطح تخمینی: Detection"))
        assertTrue(Engines.focalLength("12", "10").text.contains("سطح تخمینی: Recognition"))
        assertEquals(SourceLabTone.ERROR, Engines.focalLength("4", "0").tone)
    }

    @Test fun fixedOrVarifocalGrading() {
        assertEquals(SourceLabTone.SUCCESS, Engines.fixedOrVarifocal(listOf("vari", "fixed", "vari")).tone)
        val partial = Engines.fixedOrVarifocal(listOf("vari", "", "vari"))
        assertEquals(SourceLabTone.ERROR, partial.tone)
        assertTrue(partial.text.startsWith("2 از ۳ درست"))
    }
}
