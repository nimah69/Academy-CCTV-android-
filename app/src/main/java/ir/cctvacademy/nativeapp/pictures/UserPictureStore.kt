package ir.cctvacademy.nativeapp.pictures

import java.io.File
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

/** A picture added on this phone. [number] stays null until it is stored on GitHub. */
data class UserPicture(val id: String, val topicId: String, val title: String, val number: Int? = null)

/** Keeps the added pictures and their catalog in the app's private storage. */
class UserPictureStore(private val dir: File) {
    private val catalog = File(dir, "catalog.json")

    fun file(picture: UserPicture) = File(dir, "${picture.id}.webp")

    @Synchronized
    fun list(): List<UserPicture> {
        if (!catalog.isFile) return emptyList()
        val array = JSONArray(catalog.readText())
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            UserPicture(o.getString("id"), o.getString("topic"), o.getString("title"), if (o.has("num")) o.getInt("num") else null)
        }
    }

    @Synchronized
    fun add(topicId: String, title: String, webp: ByteArray): UserPicture {
        dir.mkdirs()
        val picture = UserPicture(UUID.randomUUID().toString(), topicId, title)
        file(picture).writeBytes(webp)
        write(list() + picture)
        return picture
    }

    @Synchronized
    fun markUploaded(id: String, number: Int) = write(list().map { if (it.id == id) it.copy(number = number) else it })

    @Synchronized
    fun delete(id: String) {
        val all = list()
        all.filter { it.id == id }.forEach { file(it).delete() }
        write(all.filterNot { it.id == id })
    }

    private fun write(pictures: List<UserPicture>) {
        dir.mkdirs()
        val array = JSONArray()
        pictures.forEach { p ->
            array.put(JSONObject().put("id", p.id).put("topic", p.topicId).put("title", p.title).apply { p.number?.let { put("num", it) } })
        }
        val temp = File(dir, "catalog.json.tmp")
        temp.writeText(array.toString())
        check(temp.renameTo(catalog)) { "ذخیرهٔ فهرست تصاویر ناموفق بود" }
    }
}
