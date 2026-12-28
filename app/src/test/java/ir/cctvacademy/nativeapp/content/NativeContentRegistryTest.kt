package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class NativeContentRegistryTest {
    private fun bundle(path: String) = ContentFixtureReader.readBundle(
        File("src/main/assets/$path").readText(Charsets.UTF_8)
    )

    private data class TestPack(
        override val id: String,
        override val bundle: ContentBundle,
    ) : NativeContentPack

    @Test
    fun registryExposesFirstFullyTypedNativeLesson() {
        val native = NativeContentRegistry.load()
        assertTrue(native != null)
        assertEquals(80, native!!.topics.size)
        assertEquals(109, native.quizzes.size)
        assertEquals(57, native.practices.size)
        assertEquals(25, native.labs.size)
        assertEquals("شبکه چیست + چرا کارشناس CCTV باید شبکه بداند", native.topics.single { it.id == "t1" }.title)
        assertEquals("LAN و WAN", native.topics.single { it.id == "t2" }.title)
    }

    @Test
    fun mergesDistinctNativePacksAndPreservesStableTopicIds() {
        val sample = bundle("content-samples-v1.json")
        val chapterOneLesson = bundle("chapter1-t2-native.json")

        val merged = NativeContentRegistry.merge(
            listOf(
                TestPack("sample-native-pack", sample),
                TestPack("chapter-one-topic-two", chapterOneLesson),
            )
        )

        assertTrue(merged != null)
        assertTrue(merged!!.topics.any { it.id == "t1" })
        assertTrue(merged.topics.any { it.id == "t2" })
        assertEquals("LAN و WAN", merged.topics.single { it.id == "t2" }.title)
        assertTrue(merged.quizzes.any { it.topicId == "t2" })
    }

    @Test
    fun rejectsDuplicatePackIds() {
        val sample = bundle("content-samples-v1.json")
        try {
            NativeContentRegistry.merge(
                listOf(TestPack("same", sample), TestPack("same", sample.copy(topics = emptyList())))
            )
            fail("Duplicate pack IDs must be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("pack ID"))
        }
    }

    @Test
    fun rejectsDuplicateContentIdsInsteadOfSilentlyDroppingRecords() {
        val sample = bundle("content-samples-v1.json")
        try {
            NativeContentRegistry.merge(
                listOf(TestPack("first", sample), TestPack("second", sample))
            )
            fail("Duplicate topic IDs must be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("Duplicate native topic ID"))
        }
    }
}
