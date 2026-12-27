package ir.cctvacademy.nativeapp.pictures

import android.content.Context
import ir.cctvacademy.nativeapp.BuildConfig
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Application-wide, so an upload keeps running when the reader leaves the lesson. */
class PictureRepository private constructor(private val context: Context) {
    val store = UserPictureStore(File(context.filesDir, "user-pictures"))
    private val prefs = context.getSharedPreferences("github", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val uploads = Mutex()

    val pictures = MutableStateFlow(load())
    /** Upload state per picture id: a progress text or the last error. */
    val messages = MutableStateFlow<Map<String, String>>(emptyMap())

    private val removedPrefs = context.getSharedPreferences("removed_pictures", Context.MODE_PRIVATE)
    /** "topicId|blobSha" of pictures deleted here that the installed APK may still contain. */
    val removed = MutableStateFlow(removedPrefs.getStringSet("keys", emptySet()).orEmpty().toSet())

    var token: String
        get() = prefs.getString("token", "").orEmpty().ifEmpty { BuildConfig.PICTURES_TOKEN }
        set(value) = prefs.edit().putString("token", value.trim()).apply()

    fun add(topicId: String, title: String, webp: ByteArray) {
        setRemoved(removed.value - removedKey(topicId, webp))
        val picture = store.add(topicId, title, webp)
        pictures.value = load()
        upload(picture.id)
    }

    /**
     * Deletes a picture from one lesson. One already on GitHub is removed there first, so a failure
     * leaves it visible; [key] is where progress and errors are reported.
     */
    fun delete(key: String, topicId: String, webp: ByteArray, localId: String?, shippedNumber: Int?) {
        say(key, "در حال حذف…")
        scope.launch {
            uploads.withLock {
                // Read again: an upload that was running may have given the picture its number.
                val number = shippedNumber ?: load().firstOrNull { it.id == localId }?.number
                try {
                    if (number != null) {
                        val current = token
                        if (current.isEmpty()) {
                            say(key, "برای حذف از GitHub، توکن را وارد کنید.")
                            return@withLock
                        }
                        GitHubPictureUploader(HttpsGitHubTransport(current)).remove(number, topicId, gitBlobSha(webp))
                        setRemoved(removed.value + removedKey(topicId, webp))
                    }
                    if (localId != null) store.delete(localId)
                    pictures.value = load()
                    messages.update { it - key }
                } catch (e: IOException) {
                    say(key, "ارتباط اینترنت برقرار نشد؛ تصویر حذف نشد.")
                } catch (e: Exception) {
                    say(key, e.message ?: "حذف ناموفق بود.")
                }
            }
        }
    }

    fun removedKey(topicId: String, webp: ByteArray) = "$topicId|${gitBlobSha(webp)}"

    private fun setRemoved(keys: Set<String>) {
        removed.value = keys
        removedPrefs.edit().putStringSet("keys", keys).apply()
    }

    fun upload(id: String) {
        val current = token
        if (current.isEmpty()) {
            say(id, "برای ارسال، توکن GitHub را وارد کنید.")
            return
        }
        say(id, "در حال ارسال…")
        scope.launch {
            uploads.withLock {
                val picture = load().firstOrNull { it.id == id && it.number == null } ?: return@withLock
                try {
                    val number = GitHubPictureUploader(HttpsGitHubTransport(current))
                        .upload(store.file(picture).readBytes(), picture.title, picture.topicId)
                    store.markUploaded(id, number)
                    pictures.value = load()
                    messages.update { it - id }
                } catch (e: IOException) {
                    say(id, "ارتباط اینترنت برقرار نشد؛ دوباره «ارسال» را بزنید.")
                } catch (e: Exception) {
                    say(id, e.message ?: "ارسال ناموفق بود.")
                }
            }
        }
    }

    /** Drops local copies that an app update now ships in its own assets. */
    fun removeBundled() {
        store.list().forEach { picture ->
            val number = picture.number ?: return@forEach
            val same = runCatching {
                context.assets.open(number.toString().padStart(3, '0') + ".webp").use { it.readBytes() }
                    .contentEquals(store.file(picture).readBytes())
            }.getOrDefault(false)
            if (same) store.delete(picture.id)
        }
        pictures.value = load()
    }

    private fun load(): List<UserPicture> = runCatching { store.list() }.getOrDefault(emptyList())
    private fun say(id: String, text: String) = messages.update { it + (id to text) }

    companion object {
        @Volatile private var instance: PictureRepository? = null
        fun get(context: Context): PictureRepository = instance ?: synchronized(this) {
            instance ?: PictureRepository(context.applicationContext).also {
                it.removeBundled()
                instance = it
            }
        }
    }
}
