package ir.cctvacademy.nativeapp.domain

import ir.cctvacademy.nativeapp.content.CalloutStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class SectionKindTest {
    @Test
    fun labelsSeparateBoxesThatShareTheGenericStyle() {
        fun kind(label: String?) = sectionKind(CalloutStyle.GENERIC, label)
        assertEquals(SectionKind.WHY, kind("چرا مهم است"))
        assertEquals(SectionKind.BEGINNER, kind("آموزش برای مبتدی"))
        assertEquals(SectionKind.EXTRA, kind("تکمیلی — جزئیات"))
        assertEquals(SectionKind.SECURITY, kind("تحلیل امنیتی اختصاصی این موضوع"))
        assertEquals(SectionKind.SOURCE, kind("آموزش اصلی"))
        assertEquals(SectionKind.SOURCE, kind(null))
    }

    @Test
    fun styleOfWarningsAndExamplesWins() {
        assertEquals(SectionKind.WARNING, sectionKind(CalloutStyle.TRAP, "تکمیلی"))
        assertEquals(SectionKind.EXAMPLE, sectionKind(CalloutStyle.EXAMPLE, "تکمیلی"))
    }
}
