package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NativeLessonParityTest {
    private fun normalize(source: SourceTrace) = source.copy(safeRawHtml = null)

    private fun normalize(block: ContentBlock): ContentBlock = when (block) {
        is HeadingBlock -> block.copy(source = normalize(block.source))
        is ParagraphBlock -> block.copy(source = normalize(block.source))
        is TextFragmentBlock -> block.copy(source = normalize(block.source))
        is RichTextBlock -> block.copy(source = normalize(block.source))
        is SourceMetadataBlock -> block.copy(source = normalize(block.source))
        is InlineCodeBlock -> block.copy(source = normalize(block.source))
        is ChecklistBlock -> block.copy(source = normalize(block.source))
        is TableBlock -> block.copy(source = normalize(block.source))
        is CodeBlock -> block.copy(source = normalize(block.source))
        is FormulaBlock -> block.copy(source = normalize(block.source))
        is CalloutBlock -> block.copy(
            source = normalize(block.source),
            children = block.children.map(::normalize),
        )
        is ListBlock -> block.copy(source = normalize(block.source))
        is QuizBlock -> block.copy(source = normalize(block.source))
        is PracticeBlock -> block.copy(source = normalize(block.source))
        is LabBlock -> block.copy(source = normalize(block.source))
        is ContainerBlock -> block.copy(
            source = normalize(block.source),
            children = block.children.map(::normalize),
        )
        is OmittedBlock -> block.copy(source = normalize(block.source))
        is UnknownHtmlBlock -> block.copy(source = normalize(block.source))
    }

    @Test
    fun lessonOneMatchesLegacyParserAfterRemovingRawHtmlSnapshots() {
        val legacyJson = File("src/main/assets/content-samples-v1.json").readText(Charsets.UTF_8)
        val legacy = ContentFixtureReader.readBundle(legacyJson)
        val native = NativeContentRegistry.load()
        assertNotNull(native)

        val nativeTopic = native!!.topics.single { it.id == "t1" }
        val legacyTopic = legacy.topics.single { it.id == "t1" }
        assertEquals(
            legacyTopic.copy(
                source = normalize(legacyTopic.source),
                blocks = legacyTopic.blocks.map(::normalize),
            ),
            nativeTopic,
        )

        val legacyQuizzes = legacy.quizzes.filter { it.topicId == "t1" }.map { it.copy(source = normalize(it.source)) }
        val nativeQuizzes = native.quizzes.filter { it.topicId == "t1" }
        assertEquals(legacyQuizzes, nativeQuizzes)
        assertEquals(2, nativeQuizzes.size)
        assertEquals(listOf(1), nativeQuizzes.first { it.ordinalInTopic == 1 }.correctOptionIndexes)
        assertEquals(listOf(2), nativeQuizzes.first { it.ordinalInTopic == 2 }.correctOptionIndexes)
    }

    @Test
    fun lessonTwoMatchesLegacyParserAndPreservesItsOmittedFigure() {
        val legacyJson = File("src/main/assets/chapter1-t2-native.json").readText(Charsets.UTF_8)
        val legacy = ContentFixtureReader.readBundle(legacyJson)
        val native = NativeContentRegistry.load()!!

        val nativeTopic = native.topics.single { it.id == "t2" }
        val legacyTopic = legacy.topics.single { it.id == "t2" }
        assertEquals(
            legacyTopic.copy(
                source = normalize(legacyTopic.source),
                blocks = legacyTopic.blocks.map(::normalize),
            ),
            nativeTopic,
        )

        val legacyQuizzes = legacy.quizzes.filter { it.topicId == "t2" }.map { it.copy(source = normalize(it.source)) }
        val nativeQuizzes = native.quizzes.filter { it.topicId == "t2" }
        assertEquals(legacyQuizzes, nativeQuizzes)
        assertEquals(2, nativeQuizzes.size)
        assertEquals(1, nativeTopic.blocks.count { it is OmittedBlock })
    }

    @Test
    fun nativeLessonContainsNoRawHtmlSnapshots() {
        val native = NativeContentRegistry.load()!!
        val topics = native.topics.filter { it.id == "t1" || it.id == "t2" }
        assertEquals(2, topics.size)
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
