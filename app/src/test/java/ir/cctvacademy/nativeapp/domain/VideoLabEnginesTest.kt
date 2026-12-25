package ir.cctvacademy.nativeapp.domain

import ir.cctvacademy.nativeapp.domain.VideoLabEngines as Engines
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoLabEnginesTest {
    @Test fun bitrateStorageMatchesSourceFormula() {
        val result = Engines.bitrateStorage("8", "4", "30")
        assertEquals(SourceLabTone.SUCCESS, result.tone)
        assertTrue(result.text.contains("GB/day هر دوربین: 43.2"))
        assertTrue(result.text.contains("30 روز: 10368 GB ≈ 10.37 TB"))
        assertTrue(result.text.contains("با رزرو ۱۰٪: 11.40 TB"))
        assertTrue(result.text.endsWith("RAID 5 با ۴×۴TB یا ۳×۶TB"))
        assertTrue(Engines.bitrateStorage("1", "1", "1").text.endsWith("RAID 1 با ۲×۴TB"))
        assertTrue(Engines.bitrateStorage("64", "8", "30").text.endsWith("RAID 6 با ۴×۸TB+"))
    }

    @Test fun codecStorageHalvesH264() {
        val result = Engines.codecStorage("16", "4", "30")
        assertTrue(result.text.contains("H.264: 20.74 TB"))
        assertTrue(result.text.contains("H.265: 10.37 TB"))
        assertTrue(result.text.contains("صرفه‌جویی: 10.37 TB ≈ 50٪"))
    }

    @Test fun invalidInputsAreRejected() {
        assertEquals(SourceLabTone.ERROR, Engines.bitrateStorage("1.5", "4", "30").tone)
        assertEquals(SourceLabTone.ERROR, Engines.bitrateStorage("8", "0", "30").tone)
        assertEquals(SourceLabTone.ERROR, Engines.codecStorage("16", "4", "").tone)
    }
}
