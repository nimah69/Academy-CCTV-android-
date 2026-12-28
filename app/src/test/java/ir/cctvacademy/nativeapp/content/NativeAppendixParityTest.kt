package ir.cctvacademy.nativeapp.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/** The compiled appendices must equal what the parsers read from the source assets. */
class NativeAppendixParityTest {
    private fun asset(name: String) =
        PackagedAppendixLoader.readText(File("src/main/assets/$name.json.gz").inputStream())

    @Test
    fun standardAppendicesMatchTheirAssets() {
        listOf("a", "b", "c", "d", "f", "g", "i").forEach { letter ->
            val expected = ContentFixtureReader.readAppendix(asset("appendix-$letter-native"))
            assertEquals(letter, expected, NativeAppendixRegistry.appendix("ap${letter.uppercase()}"))
        }
    }

    @Test
    fun appendixEAndInterviewQuestionsMatchTheirAssets() {
        assertEquals(AppendixEReader.read(asset("appendix-e-native")), NativeAppendixRegistry.appendixE)
        assertEquals(
            PackagedInterviewQuestions.parse(asset("appendix-h-interview-native")),
            NativeAppendixRegistry.interviewQuestions,
        )
    }
}
