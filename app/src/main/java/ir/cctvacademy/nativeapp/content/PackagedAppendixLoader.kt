package ir.cctvacademy.nativeapp.content

import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

/**
 * Loads independently packaged appendix assets.
 *
 * Android may expose an asset stored as <base>.json.gz under the name
 * <base>.json after its gzip layer is transparently removed. Try both names
 * and detect compression from the payload rather than the filename.
 */
object PackagedAppendixLoader {
    private val candidateSuffixes = listOf(".json", ".json.gz")

    fun load(baseName: String, open: (String) -> InputStream): AcademyAppendix? =
        loadFirstValid(baseName, open, ContentFixtureReader::readAppendix)

    /**
     * Tries both packaged names and returns the first payload accepted by [parse].
     * Parse and I/O failures for one candidate do not prevent trying the other.
     */
    fun <T : Any> loadFirstValid(
        baseName: String,
        open: (String) -> InputStream,
        parse: (String) -> T?
    ): T? {
        for (suffix in candidateSuffixes) {
            val parsed = runCatching {
                val json = readText(open(baseName + suffix))
                parse(json)
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    internal fun readText(stream: InputStream): String = stream.use { input ->
        val bytes = input.readBytes()
        val isGzip = bytes.size > 2 && bytes[0] == 0x1f.toByte() && bytes[1] == 0x8b.toByte()
        val source: InputStream = if (isGzip) {
            GZIPInputStream(ByteArrayInputStream(bytes))
        } else {
            ByteArrayInputStream(bytes)
        }
        source.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
}
