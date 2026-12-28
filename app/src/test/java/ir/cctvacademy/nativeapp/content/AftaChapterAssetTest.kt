package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AftaChapterAssetTest {
    private val bundle = NativeContentRegistry.chapterBundle(28)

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
    fun everyChapter28CrossLinkTargetsAnExistingLesson() {
        val allTopics = NativeContentRegistry.load()!!.topics
        val labels = lessonNumberIndex(allTopics).keys
        val linked = inlineLessonLabels(bundle.topics.flatMap { it.blocks }, labels)
        assertEquals(
            setOf(
                "موضوع ۱۷", "موضوع ۱۸", "موضوع ۳۱", "موضوع ۳۴", "موضوع ۳۶",
                "موضوع ۳۷", "موضوع ۳۸", "موضوع ۳۹", "موضوع ۴۰", "موضوع ۴۲",
                "موضوع ۱۲۴", "موضوع ۱۶۰", "موضوع ۱۹۰", "موضوع ۲۰۴", "موضوع ۲۱۵",
                "موضوع ۲۴۰", "موضوع ۲۶۱", "موضوع ۲۸۶", "موضوع ۳۰۱", "موضوع ۳۰۴",
                "موضوع ۳۱۸", "موضوع ۳۲۶", "موضوع ۳۶۸"
            ),
            linked
        )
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
