package ir.cctvacademy.nativeapp.content

import org.json.JSONObject

/** One entry of the offline navigation index generated from the audited source (ids and titles only). */
data class SourceTopicInfo(val id: String, val chapter: Int?, val learningNumber: Int?, val displayLabel: String, val title: String)
data class SourceAppendixInfo(val id: String, val displayLabel: String, val title: String)

/** All valid internal link targets of the audited source, independent of how much is migrated. */
class SourceNavigationIndex(topics: List<SourceTopicInfo>, appendices: List<SourceAppendixInfo>) {
    val topics: Map<String, SourceTopicInfo> = topics.associateBy { it.id }
    val appendices: Map<String, SourceAppendixInfo> = appendices.associateBy { it.id }

    companion object {
        val EMPTY = SourceNavigationIndex(emptyList(), emptyList())

        fun parse(json: String): SourceNavigationIndex {
            val root = JSONObject(json)
            val t = root.optJSONArray("topics")
            val a = root.optJSONArray("appendices")
            val topics = buildList {
                for (i in 0 until (t?.length() ?: 0)) {
                    val o = t!!.getJSONObject(i)
                    add(SourceTopicInfo(
                        id = o.getString("id"),
                        chapter = if (o.isNull("chapter")) null else o.optInt("chapter"),
                        learningNumber = if (o.isNull("learning_number")) null else o.optInt("learning_number"),
                        displayLabel = o.optString("display_label"),
                        title = o.optString("title"),
                    ))
                }
            }
            val appendices = buildList {
                for (i in 0 until (a?.length() ?: 0)) {
                    val o = a!!.getJSONObject(i)
                    add(SourceAppendixInfo(o.getString("id"), o.optString("display_label"), o.optString("title")))
                }
            }
            return SourceNavigationIndex(topics, appendices)
        }
    }
}

/** Result of resolving a source `href="#id"` against the source navigation index. */
sealed interface LinkTarget {
    data class Topic(val id: String) : LinkTarget
    data class Appendix(val id: String) : LinkTarget
    /** Not a topic/appendix of the audited source (broken, external or non-content anchor). Never navigable. */
    data class Invalid(val raw: String) : LinkTarget

    /** Navigation route used by the app's NavHost, or null when the link must not be clickable. */
    val route: String?
        get() = when (this) {
            is Topic -> "topic/$id"
            is Appendix -> "appendix/$id"
            is Invalid -> null
        }
}

object InternalLinks {
    private val idPattern = Regex("^[A-Za-z][A-Za-z0-9_-]{0,63}$")

    /** `#t18` -> `t18`; anything else (external URL, empty, `#a b`, `#t1 .lab[1]`) -> null. */
    fun targetId(href: String): String? {
        val trimmed = href.trim()
        if (!trimmed.startsWith("#")) return null
        return trimmed.removePrefix("#").takeIf { idPattern.matches(it) }
    }

    fun resolve(href: String, index: SourceNavigationIndex): LinkTarget {
        val id = targetId(href) ?: return LinkTarget.Invalid(href)
        return when {
            id in index.topics -> LinkTarget.Topic(id)
            id in index.appendices -> LinkTarget.Appendix(id)
            else -> LinkTarget.Invalid(href)
        }
    }
}
