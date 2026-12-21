package ir.cctvacademy.nativeapp.content

import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

/**
 * Loads one independently packaged appendix asset.
 *
 * Assets are stored as `<base>.json.gz` in the repository. Depending on how the Android asset pipeline
 * packages them, the file may reach the app as `<base>.json` (already decompressed) or as `<base>.json.gz`.
 * Both names are tried, and content is gunzipped whenever it starts with the gzip magic bytes, so the
 * result does not depend on that packaging detail. Returns null when no usable asset exists.
 */
object PackagedAppendixLoader {
    private val candidateSuffixes = listOf(".json", ".json.gz")

    fun load(baseName: String, open: (String) -> InputStream): AcademyAppendix? {
        for (suffix in candidateSuffixes) {
            val json = runCatching { readText(open(baseName + suffix)) }.getOrNull() ?: continue
            val appendix = runCatching { ContentFixtureReader.readAppendix(json) }.getOrNull()
            if (appendix != null) return appendix
        }
        return null
    }

    internal fun readText(stream: InputStream): String = stream.use { input ->
        val bytes = input.readBytes()
        val isGzip = bytes.size > 2 && bytes[0] == 0x1f.toByte() && bytes[1] == 0x8b.toByte()
        val source: InputStream = if (isGzip) GZIPInputStream(ByteArrayInputStream(bytes)) else ByteArrayInputStream(bytes)
        source.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
}
