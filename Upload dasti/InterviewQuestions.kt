package ir.cctvacademy.nativeapp.content

import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

data class InterviewQuestion(
    val id: String,
    val order: Int,
    val category: String,
    val chapter: String,
    val topicId: String,
    val topicLabel: String,
    val question: String,
    val answer: String,
)

object PackagedInterviewQuestions {
    fun load(open: (String) -> InputStream): List<InterviewQuestion>? {
        val bytes = runCatching { open("appendix-h-interview-native.json.gz").use { it.readBytes() } }.getOrNull() ?: return null
        val source = if (bytes.size > 2 && bytes[0] == 0x1f.toByte() && bytes[1] == 0x8b.toByte()) {
            GZIPInputStream(ByteArrayInputStream(bytes)).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } else ByteArrayInputStream(bytes).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val array = JSONObject(source).optJSONArray("questions") ?: return null
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                add(InterviewQuestion(
                    id = item.optString("id"), order = item.optInt("order"),
                    category = item.optString("category"), chapter = item.optString("chapter"),
                    topicId = item.optString("topic_id"), topicLabel = item.optString("topic_label"),
                    question = item.optString("question"), answer = item.optString("answer"),
                ))
            }
        }
    }
}

fun filterInterviewQuestions(items: List<InterviewQuestion>, query: String): List<InterviewQuestion> {
    val term = query.trim().lowercase()
    if (term.isEmpty()) return items
    return items.filter { item ->
        term in "${item.question} ${item.answer} ${item.category} ${item.chapter} ${item.topicLabel}".lowercase()
    }
}
