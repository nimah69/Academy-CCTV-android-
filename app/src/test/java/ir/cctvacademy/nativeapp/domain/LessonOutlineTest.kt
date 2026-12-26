package ir.cctvacademy.nativeapp.domain

import ir.cctvacademy.nativeapp.content.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LessonOutlineTest {
    private val trace = SourceTrace("#test")
    private fun callout(label: String?, text: String, children: List<ContentBlock> = emptyList()) =
        CalloutBlock("c$label$text", 0, "1", trace, CalloutStyle.GENERIC, label, text, children)
    private fun heading(text: String, role: String = "") = HeadingBlock("h$text", 0, "1", trace, 2, text, role)

    @Test
    fun sectionsFollowSourceOrderAndSkipTitleBlankAndRepeatedLabels() {
        val blocks = listOf(
            heading("Ping"), callout("چرا مهم است", "a"), callout("", "b"), heading("سازوکار"),
            QuizBlock("q1", 0, "1", trace, "1"), QuizBlock("q2", 0, "1", trace, "2"),
        )
        assertEquals(
            listOf(LessonSection("چرا مهم است", 1), LessonSection("سازوکار", 3), LessonSection("آزمون", 4)),
            lessonSections(blocks, "Ping"),
        )
    }

    @Test
    fun keyNotePrefersANestedDefinitionSentence() {
        val definition = ParagraphBlock("p", 0, "1", trace, "تعریف: Ping یک ابزار است.")
        val blocks = listOf(callout("چرا مهم است", "مهم."), callout("تکمیلی", "x", listOf(definition)))
        assertEquals(KeyNote("تعریف", "Ping یک ابزار است.", 1), lessonKeyNote(blocks))
    }

    @Test
    fun longWhyNoteIsCutAtTheFirstSentenceAndAddressesStayWhole() {
        val first = "دوربین با نشانی 192.168.1.50 باید در دسترس باشد."
        val text = first + " " + "توضیح بعدی ".repeat(30)
        assertEquals(KeyNote("چرا مهم است", first, 0), lessonKeyNote(listOf(callout("چرا مهم است", text))))
        assertNull(lessonKeyNote(listOf(callout("مثال روزمره", "x"))))
    }
}
