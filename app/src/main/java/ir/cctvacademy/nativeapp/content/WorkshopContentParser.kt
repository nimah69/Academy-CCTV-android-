package ir.cctvacademy.nativeapp.content

data class WorkshopContent(
    val title: String,
    val description: String,
    val steps: List<String>,
    val acceptanceCriteria: List<String>,
)

/** Converts the audited instruction-only workshop HTML into ordered native steps. */
object WorkshopContentParser {
    fun parse(lab: AcademyLab): WorkshopContent {
        require(lab.category == LabCategory.WORKSHOP) { "Only source workshop labs are accepted." }
        val html = lab.safeRawHtml
        val title = tagText(html, "div", "title").ifBlank { lab.title }
        val description = tagText(html, "div", "desc")
        val steps = Regex("<li\\b[^>]*>([\\s\\S]*?)</li>", RegexOption.IGNORE_CASE)
            .findAll(html).map { plainText(it.groupValues[1]) }.filter { it.isNotBlank() }.toList()
        val criteria = Regex("<p\\b[^>]*>([\\s\\S]*?)</p>", RegexOption.IGNORE_CASE)
            .findAll(html).map { plainText(it.groupValues[1]) }.filter { it.isNotBlank() }.toList()
        return WorkshopContent(title, description, steps, criteria)
    }

    private fun tagText(html: String, tag: String, className: String): String {
        val pattern = Regex("<$tag\\b[^>]*class=[\"']$className[\"'][^>]*>([\\s\\S]*?)</$tag>", RegexOption.IGNORE_CASE)
        return pattern.find(html)?.groupValues?.get(1)?.let(::plainText).orEmpty()
    }

    private fun plainText(html: String): String = html
        .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\\n")
        .replace(Regex("<[^>]+>"), "")
        .replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<")
        .replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
        .trim()
}
