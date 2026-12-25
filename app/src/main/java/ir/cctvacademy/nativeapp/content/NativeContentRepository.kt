package ir.cctvacademy.nativeapp.content

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Process-wide cache for the audited native content fixture.
 *
 * Asset I/O and JSON parsing run on Dispatchers.IO. A single mutex prevents
 * concurrent first navigation from parsing the same fixture more than once.
 */
object NativeContentRepository {
    private val loadMutex = Mutex()

    @Volatile
    private var loadAttempted = false

    @Volatile
    private var cachedBundle: ContentBundle? = null

    /** The bundle if it is already loaded, so a first composition can use it without a frame of no content. */
    fun cachedOrNull(): ContentBundle? = cachedBundle

    suspend fun load(context: Context): ContentBundle? {
        if (loadAttempted) return cachedBundle

        return loadMutex.withLock {
            if (loadAttempted) return@withLock cachedBundle

            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val assets = context.applicationContext.assets
                    val base = assets.open("content-samples-v1.json")
                        .bufferedReader(Charsets.UTF_8)
                        .use { ContentFixtureReader.readBundle(it.readText()) }
                    // Existing audited samples take precedence over generated chapter bundles.
                    val names = assets.list("").orEmpty().toSet()
                    listOf("chapter1-t2-native.json", "chapter-01-native.json", "chapter-02-native.json", "chapter-03-native.json", "chapter-04-native.json", "chapter-05-native.json", "chapter-06-native.json", "chapter-07-native.json", "chapter-08-native.json", "chapter-09-native.json", "chapter-10-native.json", "chapter-11-native.json", "chapter-12-native.json", "chapter-13-native.json", "chapter-14-native.json", "chapter-15-native.json", "chapter-16-native.json", "chapter-17-native.json", "chapter-18-native.json", "chapter-19-native.json", "chapter-20-native.json", "chapter-21-native.json", "chapter-22-native.json", "chapter-23-native.json", "chapter-24-native.json", "chapter-25-native.json", "chapter-26-native.json", "chapter-27-native.json")
                        .filter { it in names }
                        .fold(base) { current, name ->
                            val additional = assets.open(name).bufferedReader(Charsets.UTF_8)
                                .use { ContentFixtureReader.readBundle(it.readText()) }
                            ContentFixtureReader.mergeBundles(current, additional)
                        }
                }.getOrElse { error ->
                    if (error is CancellationException) throw error
                    null
                }
            }

            cachedBundle = result
            // A failed load must not poison the cache for the process lifetime.
            loadAttempted = result != null
            result
        }
    }
}
