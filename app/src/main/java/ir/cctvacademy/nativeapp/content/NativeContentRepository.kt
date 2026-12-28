package ir.cctvacademy.nativeapp.content

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Process-wide cache. Partial bundles remain usable; failed assets can be retried.
 *
 * Load order (non-negotiable for migration):
 * 1. [NativeContentRegistry] — compile-time Kotlin packs (Single Source of Truth for migrated IDs)
 * 2. Legacy JSON fixtures from Assets — temporary fallback for unmigrated content only
 *
 * When every educational ID lives in the registry, the Asset JSON path must be deleted.
 * Do not add new runtime features that require the JSON path.
 */
object NativeContentRepository {
    private val loadMutex = Mutex()
    @Volatile private var cachedBundle: ContentBundle? = null
    @Volatile var failedAssets: List<String> = emptyList()
        private set
    /** True when the last successful load mixed native packs with legacy JSON. */
    @Volatile var usedLegacyJsonFallback: Boolean = false
        private set
    /** Topic IDs served from Kotlin packs in the last load. */
    @Volatile var nativeTopicIds: Set<String> = emptySet()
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
            withContext(Dispatchers.IO) {
                // Merging all packs is too heavy for the main thread.
                val nativeBundle = NativeContentRegistry.load()
                nativeTopicIds = nativeBundle?.topics?.map { it.id }?.toSet().orEmpty()

                val assets = context.applicationContext.assets
                val names = assets.list("").orEmpty().toSet()
                val files = listOf("content-samples-v1.json") + listOf(
                    "chapter1-t2-native.json",
                    "chapter-01-native.json", "chapter-02-native.json", "chapter-03-native.json",
                    "chapter-04-native.json", "chapter-05-native.json", "chapter-06-native.json",
                    "chapter-07-native.json", "chapter-08-native.json", "chapter-09-native.json",
                    "chapter-10-native.json", "chapter-11-native.json", "chapter-12-native.json",
                    "chapter-13-native.json", "chapter-14-native.json", "chapter-15-native.json",
                    "chapter-16-native.json", "chapter-17-native.json", "chapter-18-native.json",
                    "chapter-19-native.json", "chapter-20-native.json", "chapter-21-native.json",
                    "chapter-22-native.json", "chapter-23-native.json", "chapter-24-native.json",
                    "chapter-25-native.json", "chapter-26-native.json", "chapter-27-native.json",
                    "chapter-28-native.json"
                ).filter { it in names }
                val failures = mutableListOf<String>()
                var result: ContentBundle? = null
                for (name in files) {
                    try {
                        val part = parsed[name] ?: assets.open(name).bufferedReader(Charsets.UTF_8)
                            .use { ContentFixtureReader.readBundle(it.readText()) }.also { parsed[name] = it }
                        result = result?.let { ContentFixtureReader.mergeBundles(it, part) } ?: part
                    } catch (cancel: CancellationException) {
                        throw cancel
                    } catch (_: Exception) {
                        failures.add(name)
                    }
                }
                failedAssets = failures.toList()
                usedLegacyJsonFallback = result != null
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
