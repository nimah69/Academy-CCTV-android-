package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RelatedLessonsTest {
    @Test fun onlyKnownNumbersGetLinks() {
        val labels = setOf("موضوع ۳۶۲")
        assertEquals(1, relatedLessonLinks("درس‌های مرتبط: موضوع ۳۶۲ · موضوع ۳۶", labels).size)
    }

    /** Every "موضوع N" link of the source HTML must resolve to the same lesson in the app. */
    @Test fun everySourceLessonLinkResolves() {
        val topics = File("src/main/assets").listFiles { file -> file.name.startsWith("chapter") && file.name.endsWith(".json") }!!
            .flatMap { ContentFixtureReader.readTopics(it.readText()).values }
        val index = lessonNumberIndex(topics)
        val anchors = Regex("""<a [^>]*href="#(t\d+)"[^>]*>\s*(موضوع [۰-۹]+)\s*</a>""")
            .findAll(File("../source/index.html").readText()).toList()
        assertTrue(anchors.isNotEmpty())
        anchors.forEach { assertEquals(it.groupValues[2], it.groupValues[1], index[it.groupValues[2]]) }
    }

    /** Removing the bottom list of appendix G is safe only if every reference has an inline link. */
    @Test fun everyAppendixGReferenceIsLinkedUnderItsScenario() {
        val appendix = PackagedAppendixLoader.load("appendix-g-native") { File("src/main/assets/$it").inputStream() }!!
        val labels = appendix.references.map { it.label }.toSet()
        assertEquals(17, labels.size)
        assertEquals(labels, inlineLessonLabels(appendix.blocks, labels))
    }
}
