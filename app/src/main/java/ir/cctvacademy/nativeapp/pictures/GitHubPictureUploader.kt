package ir.cctvacademy.nativeapp.pictures

import java.util.Base64
import org.json.JSONArray
import org.json.JSONObject

class GitHubResponse(val status: Int, val body: String)

fun interface GitHubTransport {
    fun call(method: String, path: String, body: JSONObject?): GitHubResponse
}

class GitHubException(val status: Int, message: String) : Exception(message)

/**
 * Stores one picture as Pics/NNN.webp and lists it in Pics/images.json, both in a single commit.
 * Numbers up to 197 belong to the slots of the phone upload tool, so app pictures start at 198.
 */
class GitHubPictureUploader(private val transport: GitHubTransport, private val branch: String = "main") {

    fun upload(webp: ByteArray, title: String, topicId: String): Int {
        val blob = json(
            "POST", "git/blobs",
            JSONObject().put("content", Base64.getEncoder().encodeToString(webp)).put("encoding", "base64")
        ).getString("sha")
        var attempt = 0
        while (true) {
            attempt++
            val head = json("GET", "git/ref/heads/$branch").getJSONObject("object").getString("sha")
            val baseTree = json("GET", "git/commits/$head").getJSONObject("tree").getString("sha")
            val files = JSONArray(request("GET", "contents/Pics?ref=$head").body)
            var highest = FIRST_APP_NUMBER - 1
            var existing: Int? = null
            for (i in 0 until files.length()) {
                val file = files.getJSONObject(i)
                val number = file.getString("name").removeSuffix(".webp").toIntOrNull() ?: continue
                highest = maxOf(highest, number)
                // The same picture already arrived (a retry after a lost reply): keep its number.
                if (number >= FIRST_APP_NUMBER && file.getString("sha") == blob) existing = number
            }
            val number = existing ?: (highest + 1)
            val catalog = withEntry(readCatalog(head), number, title, topicId)

            val tree = JSONArray().put(treeEntry("Pics/images.json").put("content", catalog))
            if (existing == null) tree.put(treeEntry("Pics/" + number.toString().padStart(3, '0') + ".webp").put("sha", blob))
            val newTree = json("POST", "git/trees", JSONObject().put("base_tree", baseTree).put("tree", tree)).getString("sha")
            if (newTree == baseTree) return number
            val commit = json(
                "POST", "git/commits",
                JSONObject().put("message", "edu image from app: #$number ($topicId)")
                    .put("tree", newTree).put("parents", JSONArray().put(head))
            ).getString("sha")
            try {
                json("PATCH", "git/refs/heads/$branch", JSONObject().put("sha", commit).put("force", false))
                return number
            } catch (e: GitHubException) {
                // 422: the branch moved meanwhile; rebuild on the new head.
                if (e.status != 422 || attempt >= 3) throw e
            }
        }
    }

    private fun treeEntry(path: String) = JSONObject().put("path", path).put("mode", "100644").put("type", "blob")

    private fun readCatalog(ref: String): JSONArray {
        val response = transport.call("GET", "contents/Pics/images.json?ref=$ref", null)
        if (response.status == 404) return JSONArray()
        ensureOk(response)
        val content = JSONObject(response.body).getString("content")
        return JSONArray(String(Base64.getMimeDecoder().decode(content), Charsets.UTF_8))
    }

    /** One entry per line, sorted by number, so the file stays easy to read and diff. */
    private fun withEntry(catalog: JSONArray, number: Int, title: String, topicId: String): String {
        val entries = sortedMapOf<Int, Pair<String, List<String>>>()
        for (i in 0 until catalog.length()) {
            val entry = catalog.getJSONObject(i)
            val topics = entry.getJSONArray("topics")
            entries[entry.getInt("num")] = entry.getString("title") to List(topics.length()) { topics.getString(it) }
        }
        val topics = (entries[number]?.second.orEmpty() + topicId).distinct()
        entries[number] = title to topics
        return entries.entries.joinToString(",\n", "[\n", "\n]\n") { (num, value) ->
            val list = value.second.joinToString(", ") { JSONObject.quote(it) }
            "  {\"num\": $num, \"title\": ${JSONObject.quote(value.first)}, \"topics\": [$list]}"
        }
    }

    private fun json(method: String, path: String, body: JSONObject? = null) = JSONObject(request(method, path, body).body)

    private fun request(method: String, path: String, body: JSONObject? = null) =
        transport.call(method, path, body).also(::ensureOk)

    private fun ensureOk(response: GitHubResponse) {
        if (response.status in 200..299) return
        val reason = when (response.status) {
            401 -> "توکن نامعتبر یا حذف شده است"
            403 -> "توکن اجازهٔ نوشتن ندارد یا محدودیت GitHub پر شده است"
            404 -> "مخزن پیدا نشد؛ دسترسی توکن را بررسی کنید"
            else -> "خطای GitHub"
        }
        throw GitHubException(response.status, "$reason (${response.status})")
    }

    companion object { const val FIRST_APP_NUMBER = 198 }
}
