package ir.cctvacademy.nativeapp.content

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Process-wide cache. Partial bundles remain usable; failed assets can be retried. */
object NativeContentRepository {
    private val loadMutex = Mutex()
    @Volatile private var cachedBundle: ContentBundle? = null
    @Volatile var failedAssets: List<String> = emptyList()
        private set
    // Access only while holding loadMutex. Successful parses survive a failed attempt.
    private val parsed = mutableMapOf<String, ContentBundle>()
    fun cachedOrNull(): ContentBundle? = cachedBundle

    suspend fun load(context: Context): ContentBundle? {
        cachedBundle?.let { return it }
        return loadMutex.withLock {
            cachedBundle?.let { return@withLock it }

            // Keep unmigrated lessons visible while native packs take precedence for
            // migrated IDs. ContentBundleMerger keeps records from its first argument.
            val nativeBundle = NativeContentRegistry.load()

            withContext(Dispatchers.IO) {
                val assets = context.applicationContext.assets
                val names = assets.list("").orEmpty().toSet()
                val files = listOf("content-samples-v1.json") + listOf("chapter1-t2-native.json", "chapter-01-native.json", "chapter-02-native.json", "chapter-03-native.json", "chapter-04-native.json", "chapter-05-native.json", "chapter-06-native.json", "chapter-07-native.json", "chapter-08-native.json", "chapter-09-native.json", "chapter-10-native.json", "chapter-11-native.json", "chapter-12-native.json", "chapter-13-native.json", "chapter-14-native.json", "chapter-15-native.json", "chapter-16-native.json", "chapter-17-native.json", "chapter-18-native.json", "chapter-19-native.json", "chapter-20-native.json", "chapter-21-native.json", "chapter-22-native.json", "chapter-23-native.json", "chapter-24-native.json", "chapter-25-native.json", "chapter-26-native.json", "chapter-27-native.json", "chapter-28-native.json").filter { it in names }
                val failures = mutableListOf<String>()
                var result: ContentBundle? = null
                for (name in files) {
                    try {
                        val part = parsed[name] ?: assets.open(name).bufferedReader(Charsets.UTF_8)
                            .use { ContentFixtureReader.readBundle(it.readText()) }.also { parsed[name] = it }
                        result = result?.let { ContentFixtureReader.mergeBundles(it, part) } ?: part
                    } catch (cancel: CancellationException) {
                        throw cancel
                    } catch (error: Exception) {
                        failures.add(name)
                    }
                }
                failedAssets = failures.toList()
                val combined = when {
                    nativeBundle != null && result != null -> ContentBundleMerger.merge(nativeBundle, result)
                    nativeBundle != null -> nativeBundle
                    else -> result
                }
                if (failures.isEmpty()) cachedBundle = combined
                combined
            }
        }
    }
}
