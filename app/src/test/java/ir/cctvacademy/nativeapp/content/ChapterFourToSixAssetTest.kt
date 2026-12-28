package ir.cctvacademy.nativeapp.content

import org.junit.Assert.assertEquals
import org.junit.Test

class ChapterFourToSixAssetTest {
    private fun bundle(chapter: Int) = NativeContentRegistry.chapterBundle(chapter)

    @Test fun chaptersKeepSourceOrderAndCounts() {
        val expected = mapOf(
            4 to listOf("t25", "t383", "t26", "t27", "t28", "t29", "t30", "t31", "t139", "t140", "t141", "t142", "t143"),
            5 to listOf("t32", "t34", "t35", "t36", "t37", "t38", "t39", "t40"),
            6 to listOf("t41", "t42", "t43", "t44", "t45", "t46", "t47", "t48", "t289", "t287", "t288", "t286", "t290", "t49", "t50", "t51", "t52", "t53", "t54"),
        )
        val bundles = expected.keys.map { bundle(it) }
        expected.values.zip(bundles).forEach { (ids, chapter) -> assertEquals(ids, chapter.chapterGroups.single().topicIds) }
        assertEquals(40, bundles.sumOf { it.topics.size })
        assertEquals(51, bundles.sumOf { it.quizzes.size })
        assertEquals(22, bundles.sumOf { it.practices.size })
        assertEquals(13, bundles.sumOf { it.labs.size })
    }
}
