package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.*
import org.junit.Test

class CameraTypeLabEngineTest {
    @Test fun correct() = assertEquals(SourceLabTone.SUCCESS, CameraTypeLabEngine.evaluate(listOf("face","wide","ptz")).tone)
    @Test fun partial() {
        val result = CameraTypeLabEngine.evaluate(listOf("face","",""))
        assertEquals(SourceLabTone.ERROR, result.tone)
        assertTrue(result.text.startsWith("1 از ۳ درست"))
    }
    @Test fun empty() = assertTrue(CameraTypeLabEngine.evaluate(listOf("","","")).text.startsWith("0 از ۳ درست"))
}
