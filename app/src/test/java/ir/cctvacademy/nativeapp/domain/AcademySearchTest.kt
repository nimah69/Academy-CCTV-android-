package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademySearchTest {
    private val entries = listOf(
        SearchEntry("topic/t1", "موضوع ۱", "مبانی شبکه", "دوربین شب و PoE"),
        SearchEntry("appendix/apE", "پیوست ه", "چالش‌های دوربین", "افت ولتاژ"),
    )
    private fun routes(query: String) = searchEntries(entries, query).map { it.route }

    @Test fun normalizesLettersDigitsAndHalfSpaces() {
        assertEquals("کیفیت 12 ها", normalizeSearch(" كيفيت  ۱۲\u200cها "))
    }

    @Test fun requiresEveryWordInAnyOrder() {
        assertEquals(listOf("topic/t1"), routes("poe دوربین"))
        assertTrue(routes("poe ولتاژ").isEmpty())
    }

    @Test fun titleHitsComeFirstAndShortQueriesAreIgnored() {
        assertEquals(listOf("appendix/apE", "topic/t1"), routes("دوربین"))
        assertTrue(routes("د").isEmpty())
    }

    @Test fun assetTextSkipsIdentifiers() {
        val text = jsonSearchText("""{"native_id":"x-secret","source_ref":"#apE","challenges":[{"id":"ch1","title":"کابل","steps":["ثبت طول"]}]}""")
        assertTrue("کابل" in text && "ثبت طول" in text)
        assertFalse("secret" in text || "apE" in text || "ch1" in text)
    }
}
