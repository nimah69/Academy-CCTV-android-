package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PracticeFilterTest {
    private fun item(id: String, bank: Int, level: Int, type: String = "single") = PracticeItem(
        id = id, topicNumber = 1, type = type, title = id, question = id,
        explanation = "", commonError = "", level = level, bankNumber = bank,
    )

    private val items = listOf(item("a", 1, 1), item("b", 1, 2, "multi"), item("c", 2, 1))
    private fun ids(filter: PracticeFilter, answered: Set<String> = emptySet(), keep: Set<String> = emptySet()) =
        filterPractices(items, filter, answered, keep).map { it.id }

    @Test fun defaultKeepsEverything() = assertEquals(listOf("a", "b", "c"), ids(PracticeFilter()))

    @Test fun categoryLevelAndTypeCombine() {
        assertEquals(listOf("a", "b"), ids(PracticeFilter(bank = 1)))
        assertEquals(listOf("a", "c"), ids(PracticeFilter(level = 1)))
        assertEquals(listOf("b"), ids(PracticeFilter(bank = 1, level = 2, type = "multi")))
    }

    @Test fun statusUsesAnsweredIds() {
        assertEquals(listOf("a"), ids(PracticeFilter(status = "done"), setOf("a")))
        assertEquals(listOf("b", "c"), ids(PracticeFilter(status = "pending"), setOf("a")))
        assertEquals(listOf("a", "b", "c"), ids(PracticeFilter(status = "pending"), setOf("a"), setOf("a")))
    }
}
