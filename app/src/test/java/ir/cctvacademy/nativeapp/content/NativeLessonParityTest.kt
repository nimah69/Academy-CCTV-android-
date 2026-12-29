package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NativeLessonParityTest {
    @Test
    fun nativeLessonContainsNoRawHtmlSnapshots() {
        val native = NativeContentRegistry.load()!!
        val topics = native.topics
        assertEquals(425, topics.size)
        fun assertClean(block: ContentBlock) {
            assertNull(block.source.safeRawHtml)
            when (block) {
                is CalloutBlock -> block.children.forEach(::assertClean)
                is ContainerBlock -> block.children.forEach(::assertClean)
                else -> Unit
            }
        }
        topics.forEach { topic ->
            assertNull(topic.source.safeRawHtml)
            topic.blocks.forEach(::assertClean)
        }
    }

    @Test
    fun nativeBundleOverlaysMigratedLessonWithoutHidingLegacyLessons() {
        val legacy = ContentFixtureReader.readBundle(
            File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        )
        val merged = ContentBundleMerger.merge(NativeContentRegistry.load()!!, legacy)
        assertTrue(merged.topics.any { it.id == "t1" })
        assertTrue(merged.topics.any { it.id == "t2" })
        assertTrue(merged.topics.any { it.id == "t14" })
        assertTrue(merged.topics.any { it.id == "t109" })
        assertTrue(merged.topics.any { it.id == "t382" })
        assertEquals(
            "شبکه چیست + چرا کارشناس CCTV باید شبکه بداند",
            merged.topics.single { it.id == "t1" }.title,
        )
        assertEquals("group:nav-01", merged.topics.single { it.id == "t1" }.chapterGroupId)
    }
}
