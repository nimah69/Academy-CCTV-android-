package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AftaChapterAssetTest {
    private val bundle = ContentFixtureReader.readBundle(
        File("src/main/assets/chapter-28-native.json").readText(Charsets.UTF_8)
    )

    @Test
    fun hasEightLessonsAndResolvableQuizzes() {
        assertEquals((401..408).map { "t$it" }, bundle.chapterGroups.single().topicIds)
        assertEquals(28, bundle.chapterGroups.single().displayOrder)
        assertEquals(30, bundle.quizzes.size)
        val refs = bundle.topics.flatMap { it.blocks }.filterIsInstance<QuizBlock>().map { it.quizId }
        assertEquals(bundle.quizzes.map { it.id }.toSet(), refs.toSet())
        assertTrue(bundle.quizzes.all { it.options.toSet().size == 4 && it.correctOptionIndexes.single() in 0..3 })
    }

    @Test
    fun everyLessonSaysItIsSupplementaryAndUsesNoUnknownBlocks() {
        bundle.topics.forEach { topic ->
            assertTrue(topic.blocks.any { it is CalloutBlock && it.label == "متن تکمیلی" })
            assertTrue(topic.blocks.none { it is UnknownHtmlBlock })
            assertTrue(topic.blocks.filterIsInstance<TableBlock>().all { it.rows.isNotEmpty() })
        }
    }
}
