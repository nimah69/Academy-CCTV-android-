package ir.cctvacademy.nativeapp.ui

import android.content.Context
import org.json.JSONArray

internal data class TopicPicture(val number: Int, val title: String) {
    val fileName: String get() = number.toString().padStart(3, '0') + ".webp"
}

/** Reads Pics/images.json: [{"num": 1, "title": "...", "topics": ["t109"]}]. */
internal fun parseTopicPictures(json: String): Map<String, List<TopicPicture>> {
    val entries = JSONArray(json)
    val result = linkedMapOf<String, MutableList<TopicPicture>>()
    for (i in 0 until entries.length()) {
        val entry = entries.getJSONObject(i)
        val picture = TopicPicture(entry.getInt("num"), entry.getString("title"))
        val topics = entry.getJSONArray("topics")
        for (t in 0 until topics.length()) {
            result.getOrPut(topics.getString(t)) { mutableListOf() }.add(picture)
        }
    }
    return result
}

internal fun loadTopicPictures(context: Context): Map<String, List<TopicPicture>> = runCatching {
    parseTopicPictures(context.assets.open("images.json").bufferedReader().use { it.readText() })
}.getOrDefault(emptyMap())
