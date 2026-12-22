package ir.cctvacademy.nativeapp.content

import org.json.JSONObject
import java.io.InputStream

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
    fun load(open: (String) -> InputStream): List<InterviewQuestion>? =
        PackagedAppendixLoader.loadFirstValid("appendix-h-interview-native", open, ::parse)

    internal fun parse(source: String): List<InterviewQuestion>? {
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
