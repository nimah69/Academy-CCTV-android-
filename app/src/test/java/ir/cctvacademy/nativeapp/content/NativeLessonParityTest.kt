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

    // Full source comparison. CI builds all 28 fixtures before running this test.
    private fun legacy(): ContentBundle = (
        listOf("content-samples-v1.json", "chapter1-t2-native.json") +
            (1..28).map { "chapter-${it.toString().padStart(2, '0')}-native.json" }
        ).map { ContentFixtureReader.readBundle(File("src/main/assets/$it").readText(Charsets.UTF_8)) }
        .reduce(ContentFixtureReader::mergeBundles)

    @Test
    fun everyMigratedTopicMatchesLegacyBlockForBlock() {
        val legacy = legacy()
        val native = NativeContentRegistry.load()!!
        assertEquals(legacy.topics.map { it.id }.toSet(), native.topics.map { it.id }.toSet())

        legacy.chapterGroups.filter { it.kind == GroupKind.CHAPTER }.forEach { group ->
            val actual = native.chapterGroups.single { it.id == group.id }
            assertEquals("${group.id} topic order", group.topicIds, actual.topicIds)
        }
        legacy.topics.forEach { old ->
            val new = native.topics.single { it.id == old.id }
            assertEquals("${old.id} block count", old.blocks.size, new.blocks.size)
            old.blocks.zip(new.blocks).forEach { (a, b) ->
                assertEquals("${old.id} ${a.id}", normalize(a), b)
            }
            assertEquals(
                old.id,
                old.copy(source = normalize(old.source), blocks = emptyList()),
                new.copy(blocks = emptyList()),
            )
        }
    }

    @Test
    fun everyMigratedQuizPracticeAndLabMatchesLegacy() {
        val legacy = legacy()
        val native = NativeContentRegistry.load()!!
        val topicIds = native.topics.map { it.id }.toSet()

        val quizzes = legacy.quizzes.filter { it.topicId in topicIds }
        assertEquals(quizzes.map { it.id }.toSet(), native.quizzes.map { it.id }.toSet())
        quizzes.forEach { old ->
            assertEquals(old.id, old.copy(source = normalize(old.source)), native.quizzes.single { it.id == old.id })
        }

        native.practices.forEach { new ->
            val old = legacy.practices.single { it.id == new.id }
            assertEquals(new.id, old.copy(source = normalize(old.source)), new)
        }
        val learningNumbers = native.topics.mapNotNull { it.learningNumber }.toSet()
        legacy.practices.filter {
            it.topicId in topicIds || (it.topicId == null && it.sourceTopicLearningNumber in learningNumbers)
        }.forEach { old -> assertTrue("missing ${old.id}", native.practices.any { it.id == old.id }) }

        val labs = legacy.labs.filter { it.topicId in topicIds }
        assertEquals(labs.map { it.id }.toSet(), native.labs.map { it.id }.toSet())
        labs.forEach { old ->
            assertEquals(
                old.id,
                old.copy(
                    source = normalize(old.source),
                    safeRawHtml = "",
                    workshop = if (old.category == LabCategory.WORKSHOP) WorkshopContentParser.parse(old) else null,
                ),
                native.labs.single { it.id == old.id },
            )
        }
    }

    @Test
    fun nativeLessonContainsNoRawHtmlSnapshots() {
        val native = NativeContentRegistry.load()!!
        val topics = native.topics
        assertEquals(legacy().topics.size, topics.size)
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
