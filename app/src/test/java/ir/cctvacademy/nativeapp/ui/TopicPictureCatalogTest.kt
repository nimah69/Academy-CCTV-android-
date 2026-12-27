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
        assertEquals(listOf(1, 2, 3, 4), catalog.getValue("t109").map { it.number })
        assertEquals(listOf(28), catalog.getValue("t92").map { it.number })
    }
}
