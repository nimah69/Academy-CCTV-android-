package ir.cctvacademy.nativeapp.content

import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileNotFoundException
import java.util.zip.GZIPInputStream
import org.junit.Assert.*
import org.junit.Test

class PackagedAppendixLoadingTest {
    private fun asset(name: String) = File("src/main/assets/$name")

    @Test fun allNinePackagedAppendicesRemainReadable() {
        val standardAppendices = listOf(
            "appendix-a-native", "appendix-b-native", "appendix-c-native",
            "appendix-d-native", "appendix-f-native", "appendix-g-native",
            "appendix-i-native"
        )
        standardAppendices.forEach { base ->
            val loaded = PackagedAppendixLoader.load(base) { asset(it).inputStream() }
            assertNotNull("Could not load $base", loaded)
        }

        val appendixE = PackagedAppendixLoader.loadFirstValid(
            "appendix-e-native", { asset(it).inputStream() }, AppendixEReader::read
        )
        assertNotNull(appendixE)
        assertEquals(141, appendixE!!.challenges.size)

        val appendixH = PackagedInterviewQuestions.load { asset(it).inputStream() }
        assertNotNull(appendixH)
        assertEquals(408, appendixH!!.size)
    }

    @Test fun appendixEReaderAcceptsBothGzipAndPlainJsonPayloads() {
        val compressed = asset("appendix-e-native.json.gz").readBytes()
        val plain = GZIPInputStream(ByteArrayInputStream(compressed)).use { it.readBytes() }

        val fromGzip = AppendixEReader.read(ByteArrayInputStream(compressed))
        val fromPlain = AppendixEReader.read(ByteArrayInputStream(plain))

        assertEquals(141, fromGzip.challenges.size)
        assertEquals(fromGzip.sourceHtmlSha256, fromPlain.sourceHtmlSha256)
        assertEquals(fromGzip.challenges, fromPlain.challenges)
    }

    @Test fun genericLoaderUsesJsonNameWhenAndroidStripsGzipSuffix() {
        val compressed = asset("appendix-e-native.json.gz").readBytes()
        val plain = GZIPInputStream(ByteArrayInputStream(compressed)).use { it.readBytes() }
        val opened = mutableListOf<String>()

        val loaded = PackagedAppendixLoader.loadFirstValid(
            "appendix-e-native",
            { name ->
                opened += name
                if (name.endsWith(".json")) ByteArrayInputStream(plain)
                else throw FileNotFoundException(name)
            },
            AppendixEReader::read
        )

        assertNotNull(loaded)
        assertEquals(listOf("appendix-e-native.json"), opened)
        assertEquals(141, loaded!!.challenges.size)
    }

    @Test fun interviewLoaderFallsBackToGzipNameWhenJsonNameIsUnavailable() {
        val compressed = asset("appendix-h-interview-native.json.gz").readBytes()
        val opened = mutableListOf<String>()

        val loaded = PackagedInterviewQuestions.load { name ->
            opened += name
            if (name.endsWith(".json")) throw FileNotFoundException(name)
            ByteArrayInputStream(compressed)
        }

        assertNotNull(loaded)
        assertEquals(listOf("appendix-h-interview-native.json", "appendix-h-interview-native.json.gz"), opened)
        assertEquals(408, loaded!!.size)
    }
}
