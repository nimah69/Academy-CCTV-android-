package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DoriLabEngineTest {
    @Test fun densityDecidesTheLevel() {
        val result = DoriLabEngine.calculate("1920", "10", "4", "5.6")
        assertEquals(SourceLabTone.SUCCESS, result.tone)
        assertTrue(result.text.contains("سطح: Recognition"))
        assertTrue(result.text.contains("14.00 متر"))
        assertTrue(result.text.contains("137.1 px/m"))
        assertEquals(SourceLabTone.WARNING, DoriLabEngine.calculate("1920", "40", "4", "5.6").tone)
        assertEquals(SourceLabTone.ERROR, DoriLabEngine.calculate("640", "100", "2.8", "5.6").tone)
    }

    @Test fun invalidInputsAreRejected() {
        assertEquals(SourceLabTone.ERROR, DoriLabEngine.calculate("1920.5", "10", "4", "5.6").tone)
        assertEquals(SourceLabTone.ERROR, DoriLabEngine.calculate("1920", "", "4", "5.6").tone)
    }
}
