package ir.cctvacademy.nativeapp.domain

import org.json.JSONArray
import org.json.JSONObject

/** One searchable lesson or appendix. [text] is normalized once, when the index is built. */
class SearchEntry(val route: String, val label: String, title: String, body: String) {
    val title: String = normalizeSearch("$label $title")
    val text: String = this.title + " " + normalizeSearch(body)
}

/** Folds Arabic/Persian letter variants, digits, half-spaces and repeated whitespace. */
fun normalizeSearch(value: String): String {
    val folded = StringBuilder(value.length)
    for (char in value.lowercase()) {
        folded.append(
            when (char) {
                'ي', 'ى' -> 'ی'
                'ك' -> 'ک'
                '\u200c' -> ' '
                in '۰'..'۹' -> '0' + (char - '۰')
                in '٠'..'٩' -> '0' + (char - '٠')
                else -> char
            }
        )
    }
    return folded.toString().split(Regex("\\s+")).filter { it.isNotEmpty() }.joinToString(" ")
}

/** Every word of the query must occur; title hits come first. Needs at least two characters. */
fun searchEntries(entries: List<SearchEntry>, query: String): List<SearchEntry> {
    val term = normalizeSearch(query)
    if (term.length < 2) return emptyList()
    val words = term.split(' ')
    return entries.filter { entry -> words.all { it in entry.text } }
        .sortedByDescending { entry -> words.count { it in entry.title } }
}

private val technicalKeys = setOf("id", "kind", "type", "tag", "classes", "schema_version", "href", "key", "order", "reason")

/** Readable strings of a packaged appendix asset, whatever its structure; identifiers and hashes are skipped. */
fun jsonSearchText(json: String): String {
    val out = StringBuilder()
    fun walk(node: Any?) {
        when (node) {
            is JSONObject -> node.keys().forEach { key ->
                val technical = key in technicalKeys || key.startsWith("source") || key.endsWith("_id") || key.endsWith("sha256")
                if (!technical) walk(node.opt(key))
            }
            is JSONArray -> for (index in 0 until node.length()) walk(node.opt(index))
            is String -> out.append(node).append(' ')
        }
    }
    walk(JSONObject(json))
    return out.toString()
}
