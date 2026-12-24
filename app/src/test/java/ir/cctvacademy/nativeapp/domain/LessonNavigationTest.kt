package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LessonNavigationTest {
    @Test fun sourceOrderHasEveryLessonAndAppendixOnce() {
        assertEquals(392, sourceLessonOrder.size)
        assertEquals(392, sourceLessonOrder.toSet().size)
        assertEquals("t1", sourceLessonOrder.first())
        assertEquals("apI", sourceLessonOrder.last())
    }

    @Test fun neighborsFollowSourceOrderAndSkipUnavailableLessons() {
        val available = setOf("t1", "t10", "apA")
        assertEquals(LessonNeighbors(null, "t10"), lessonNeighbors("t1", available))
        assertEquals(LessonNeighbors("t1", "apA"), lessonNeighbors("t10", available))
        assertEquals(LessonNeighbors("t10", null), lessonNeighbors("apA", available))
        assertEquals(LessonNeighbors(null, null), lessonNeighbors("unknown", available))
    }

    @Test fun vlanTopic46HasPreviousAndNextAvailableLessons() {
        val available = setOf("t16", "t383", "t30")
        assertEquals(LessonNeighbors("t383", "t30"), lessonNeighbors("t29", available))
    }
}
