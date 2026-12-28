package ir.cctvacademy.nativeapp.content

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Process-wide cache of the lesson content.
 *
 * Lessons, quizzes, practices and labs come only from the compile-time Kotlin packs in
 * [NativeContentRegistry]. Appendices are loaded by their own screens from packaged assets.
 */
object NativeContentRepository {
    private val loadMutex = Mutex()
    @Volatile private var cachedBundle: ContentBundle? = null
    fun cachedOrNull(): ContentBundle? = cachedBundle

    suspend fun load(@Suppress("UNUSED_PARAMETER") context: Context): ContentBundle? {
        cachedBundle?.let { return it }
        return loadMutex.withLock {
            cachedBundle ?: withContext(Dispatchers.Default) {
                // Merging all packs is too heavy for the main thread.
                NativeContentRegistry.load()
            }.also { cachedBundle = it }
        }
    }
}
