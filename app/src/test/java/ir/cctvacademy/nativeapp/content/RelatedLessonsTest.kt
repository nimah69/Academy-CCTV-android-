package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

class RelatedLessonsTest {
    @Test fun onlyRelatedParagraphsGetLinks() {
        val labels = setOf("موضوع ۳۶۲")
        assertEquals(1, relatedLessonLinks("درس‌های مرتبط: موضوع ۳۶۲ · موضوع ۳۶", labels).size)
        assertEquals(0, relatedLessonLinks("متن درباره موضوع ۳۶۲", labels).size)
    }

    /** Removing the bottom list of appendix G is safe only if every reference has an inline link. */
    @Test fun everyAppendixGReferenceIsLinkedUnderItsScenario() {
        val appendix = PackagedAppendixLoader.load("appendix-g-native") { File("src/main/assets/$it").inputStream() }!!
        val labels = appendix.references.map { it.label }.toSet()
        assertEquals(17, labels.size)
        assertEquals(labels, inlineLessonLabels(appendix.blocks, labels))
    }
}
