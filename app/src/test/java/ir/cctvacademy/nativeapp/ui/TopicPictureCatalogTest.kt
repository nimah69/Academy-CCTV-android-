package ir.cctvacademy.nativeapp.ui

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicPictureCatalogTest {
    // Unit tests run with the app module as the working directory.
    private val pics = File("../Pics")
    private val catalog = parseTopicPictures(File(pics, "images.json").readText())

    @Test
    fun everyCatalogEntryHasItsImageFile() {
        val pictures = catalog.values.flatten()
        assertTrue(pictures.isNotEmpty())
        pictures.forEach { assertTrue("missing ${it.fileName}", File(pics, it.fileName).isFile) }
    }

    @Test
    fun picturesAreGroupedByTopicInFileOrder() {
        val parsed = parseTopicPictures(
            """[{"num":1,"title":"a","topics":["t1","t2"]},{"num":28,"title":"b","topics":["t1"]}]"""
        )
        assertEquals(listOf(1, 28), parsed.getValue("t1").map { it.number })
        assertEquals(listOf(1), parsed.getValue("t2").map { it.number })
        assertEquals("028.webp", parsed.getValue("t1")[1].fileName)
    }
}
