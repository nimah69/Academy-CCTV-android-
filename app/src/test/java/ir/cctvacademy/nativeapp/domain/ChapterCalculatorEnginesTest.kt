package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.*
import org.junit.Test

class ChapterCalculatorEnginesTest {
    private fun calc(id:String,vararg v:String)=ChapterCalculatorEngines.calculate(id,v.toList())
    @Test fun uplink() {
        assertTrue(calc("t127","16","4","1000").text.contains("92.0"))
        assertEquals(SourceLabTone.WARNING,calc("t127","16","4","100").tone)
        assertEquals(SourceLabTone.ERROR,calc("t127","16","4","10").tone)
        assertEquals(SourceLabTone.ERROR,calc("t127","0","4","100").tone)
    }
    @Test fun bandwidth() {
        assertTrue(calc("t130","16","4","15","25").text.contains("100 Mbps"))
        assertEquals(SourceLabTone.SUCCESS,calc("t130","1","1","101","0").tone)
    }
    @Test fun wireless() {
        assertTrue(calc("t380","8","4","90").text.contains("۳۶٪"))
        assertEquals(SourceLabTone.WARNING,calc("t380","6","1","10").tone)
        assertEquals(SourceLabTone.ERROR,calc("t380","8","1","10").tone)
        assertEquals(SourceLabTone.ERROR,calc("t380","","1","10").tone)
    }
    @Test fun storage() {
        assertTrue(calc("t161","10","4","30","10").text.contains("۴×۸TB"))
        assertTrue(calc("t161","10","4","30","10").text.contains("14.26"))
        assertEquals(SourceLabTone.SUCCESS,calc("t161","10","4","30","101").tone)
        assertEquals(SourceLabTone.SUCCESS,calc("t161","10","4","1.5","0").tone)
    }
    @Test fun raid() {
        assertTrue(calc("t175","4","4","5").text.contains("12 TB"))
        assertEquals(SourceLabTone.ERROR,calc("t175","3","4","10").tone)
        assertEquals(SourceLabTone.ERROR,calc("t175","2.5","4","0").tone)
    }
    @Test fun retention() {
        assertTrue(calc("t194","10","4","8").text.contains("کافی برای ۳۰ روز نیست"))
        assertTrue(calc("t194","1","1","8").text.contains("✓ کافی"))
        assertEquals(SourceLabTone.ERROR,calc("t194","0","4","8").tone)
    }
    @Test fun ups() {
        assertTrue(calc("t183","50","150","30","30").text.contains("400 VA"))
        assertEquals(SourceLabTone.ERROR,calc("t183","0","150","30","30").tone)
        assertEquals(SourceLabTone.SUCCESS,calc("t183","50","150","0","30").tone)
    }
}
