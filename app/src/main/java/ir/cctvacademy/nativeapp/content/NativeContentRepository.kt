package ir.cctvacademy.nativeapp.content

import android.content.Context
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
                    val chapterOneT2 = runCatching {
                        assets.open("chapter1-t2-native.json")
                            .bufferedReader(Charsets.UTF_8)
                            .use { ContentFixtureReader.readBundle(it.readText()) }
                    }.getOrNull()
                    if (chapterOneT2 == null) base
                    else ContentFixtureReader.mergeBundles(base, chapterOneT2)
                }.getOrNull()
            }

            cachedBundle = result
            loadAttempted = true
            result
        }
    }
}
