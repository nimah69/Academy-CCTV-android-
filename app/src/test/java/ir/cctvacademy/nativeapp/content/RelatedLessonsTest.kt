package ir.cctvacademy.nativeapp.content

import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RelatedLessonsTest {
    @Test fun onlyKnownNumbersGetLinks() {
        val labels = setOf("موضوع ۳۶۲")
        assertEquals(1, relatedLessonLinks("درس‌های مرتبط: موضوع ۳۶۲ · موضوع ۳۶", labels).size)
    }

    /** Every topic link recorded in source-index.json must resolve to the same native lesson. */
    @Test fun everyIndexedLessonLinkResolves() {
        val topics = File("src/main/assets").listFiles { file -> file.name.startsWith("chapter") && file.name.endsWith(".json") }!!
            .flatMap { ContentFixtureReader.readTopics(it.readText()).values }
        val lessonIndex = lessonNumberIndex(topics)
        val links = JSONObject(File("../source/source-index.json").readText())
            .getJSONArray("internal_links")
        val topicLinks = (0 until links.length()).mapNotNull { i ->
            val link = links.getJSONObject(i)
            val href = link.optString("href")
            val target = link.optString("target_id")
            val label = link.optString("label")
            if (Regex("#t\\d+").matches(href) && Regex("موضوع [۰-۹]+").matches(label)) {
                Triple(href.removePrefix("#"), target, label)
            } else null
        }
        assertTrue(topicLinks.isNotEmpty())
        topicLinks.forEach { (hrefTarget, target, label) ->
            assertEquals(hrefTarget, target)
            assertEquals(label, target, lessonIndex[label])
        }
    }

    /** Removing the bottom list of appendix G is safe only if every reference has an inline link. */
    @Test fun everyAppendixGReferenceIsLinkedUnderItsScenario() {
        val appendix = PackagedAppendixLoader.load("appendix-g-native") { File("src/main/assets/$it").inputStream() }!!
        val labels = appendix.references.map { it.label }.toSet()
        assertEquals(17, labels.size)
        assertEquals(labels, inlineLessonLabels(appendix.blocks, labels))
    }
}
