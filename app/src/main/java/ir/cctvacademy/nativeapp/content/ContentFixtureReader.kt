package ir.cctvacademy.nativeapp.content

import org.json.JSONArray
import org.json.JSONObject

/** Reads the audited, sanitized sample fixture. It never evaluates source JavaScript or loads URLs. */
object ContentFixtureReader {
    fun readTopics(json: String): Map<String, AcademyTopic> {
        val root = JSONObject(json)
        val topics = root.optJSONArray("topics") ?: JSONArray()
        return buildMap {
            for (i in 0 until topics.length()) {
                val item = topics.optJSONObject(i) ?: continue
                val id = item.optString("native_id").takeIf { it.isNotBlank() } ?: continue
                val sourceHtmlId = item.optString("source_html_id").takeIf { it.isNotBlank() } ?: id
                val blocks = parseBlocks(item.optJSONArray("blocks") ?: JSONArray())
                put(id, AcademyTopic(
                    id = id,
                    sourceHtmlId = sourceHtmlId,
                    source = SourceTrace(
                        sourceRef = item.optString("source_ref", "#$sourceHtmlId"),
                        sourceHtmlId = sourceHtmlId,
                        rawHtmlSha256 = item.optString("source_content_html_sha256").takeIf { it.isNotBlank() },
                    ),
                    chapterGroupId = item.optString("chapter_group_title", ""),
                    displayLabel = item.optString("display_label", ""),
                    learningNumber = item.optInt("learning_number").takeIf { item.has("learning_number") && !item.isNull("learning_number") },
                    title = item.optString("title", id),
                    displayOrder = item.optInt("display_order_in_chapter", item.optInt("source_order_in_index")),
                    blocks = blocks,
                ))
            }
        }
    }

    private fun parseBlocks(array: JSONArray): List<ContentBlock> =
        (0 until array.length()).mapNotNull { array.optJSONObject(it)?.let(::parseBlock) }

    private fun parseBlock(o: JSONObject): ContentBlock {
        val type = o.optString("type", "unknown")
        val id = o.optString("id", "block:unknown")
        val order = o.optInt("order")
        val path = o.optString("source_path", "")
        val source = SourceTrace(
            sourceRef = o.optString("source_ref", ""),
            sourceHtmlId = o.optString("source_html_id").takeIf { it.isNotBlank() },
            rawHtmlSha256 = o.optString("raw_sha256").takeIf { it.isNotBlank() },
            safeRawHtml = o.optString("safe_raw_html").takeIf { it.isNotBlank() },
        )
        val raw = o.optString("safe_raw_html", "")
        val text = o.optString("text", "")
        val label = o.optString("label").takeIf { it.isNotBlank() }
        val children = parseBlocks(o.optJSONArray("children") ?: JSONArray())

        return when (type) {
            "heading" -> HeadingBlock(id, order, path, source, o.optInt("level", 2), text, o.optString("role", ""))
            "paragraph", "source_text" -> ParagraphBlock(id, order, path, source, text)
            "source_metadata" -> SourceMetadataBlock(id, order, path, source, text)
            "text_fragment" -> TextFragmentBlock(id, order, path, source, text)
            "table" -> TableBlock(id, order, path, source, parseTable(raw))
            "code" -> CodeBlock(id, order, path, source, o.optString("code", text), o.optString("language").takeIf { it.isNotBlank() })
            "formula" -> FormulaBlock(id, order, path, source, o.optString("expression", text), o.optString("notation").takeIf { it.isNotBlank() })
            "diagram" -> {
                val svg = Regex("<svg\\b[\\s\\S]*?</svg>", RegexOption.IGNORE_CASE).find(raw)?.value.orEmpty()
                val safeStatic = svg.isNotBlank() &&
                    !Regex("<(script|animate|animateTransform|set|foreignObject|image)\\b|\\bhref\\s*=|url\\s*\\(", RegexOption.IGNORE_CASE).containsMatchIn(svg)
                if (safeStatic) DiagramBlock(id, order, path, source, svg, o.optString("accessibility_label").takeIf { it.isNotBlank() }, o.optString("caption").takeIf { it.isNotBlank() }, false)
                else OmittedBlock(id, order, path, source, "SVG is not a self-contained static diagram")
            }
            "image_placeholder" -> ImagePlaceholderBlock(id, order, path, source, o.optString("alt_text").takeIf { it.isNotBlank() }, o.optString("caption").takeIf { it.isNotBlank() }, o.optString("placeholder_state", "external_source_removed"))
            "quiz_ref" -> QuizBlock(id, order, path, source, o.optString("native_ref_id", ""))
            "lab_ref" -> LabBlock(id, order, path, source, o.optString("native_ref_id", ""))
            "motion_omitted" -> OmittedBlock(id, order, path, source, o.optString("omitted_reason", "Motion is disabled by native policy"))
            "list" -> ListBlock(id, order, path, source, o.optBoolean("ordered"), parseListItems(raw, text))
            "callout", "trap", "example", "section", "note", "disclosure" -> {
                val style = when (type) {
                    "trap" -> CalloutStyle.TRAP
                    "example" -> CalloutStyle.EXAMPLE
                    "section" -> CalloutStyle.SECTION
                    "note" -> CalloutStyle.NOTE
                    "disclosure" -> CalloutStyle.DISCLOSURE
                    else -> calloutStyle(o.optJSONArray("classes"))
                }
                val body = if (label != null && text.startsWith(label)) text.removePrefix(label).trim() else text
                CalloutBlock(id, order, path, source, style, label, body, children.filterNot { it is TextFragmentBlock && it.source.sourceRef.endsWith(".1") && it.source.safeRawHtml?.contains("class=\\"lbl\\"") == true })
            }
            "container" -> ContainerBlock(id, order, path, source, o.optString("kind", "container"), text, children)
            "html_fragment" -> {
                if (Regex("<script\\b", RegexOption.IGNORE_CASE).containsMatchIn(raw)) {
                    OmittedBlock(id, order, path, source, "Source JavaScript is recorded but never evaluated in the renderer")
                } else {
                    val code = Regex("<code\\b[^>]*>([\\s\\S]*?)</code>", RegexOption.IGNORE_CASE).find(raw)?.groupValues?.get(1)
                    if (code != null && raw.trim().matches(Regex("(?is)(<[^>]+>\\s*)*<code\\b[^>]*>[\\s\\S]*?</code>(\\s*</[^>]+>)*"))) {
                        InlineCodeBlock(id, order, path, source, stripTags(code))
                    } else TextFragmentBlock(id, order, path, source, text.ifBlank { stripTags(raw) })
                }
            }
            else -> UnknownHtmlBlock(id, order, path, source, type, classes(o.optJSONArray("classes")), text.ifBlank { stripTags(raw) })
        }
    }

    private fun calloutStyle(classes: JSONArray?): CalloutStyle {
        val names = classes(classes)
        return when {
            "alert" in names || "warning" in names -> CalloutStyle.ALERT
            "tip" in names -> CalloutStyle.TIP
            "trap" in names -> CalloutStyle.TRAP
            "example" in names -> CalloutStyle.EXAMPLE
            "part-note" in names -> CalloutStyle.NOTE
            "sec" in names -> CalloutStyle.SECTION
            "disclosure" in names -> CalloutStyle.DISCLOSURE
            "source" in names -> CalloutStyle.SOURCE_TEXT
            else -> CalloutStyle.GENERIC
        }
    }

    private fun classes(array: JSONArray?): List<String> =
        if (array == null) emptyList() else (0 until array.length()).map { array.optString(it) }

    private fun parseTable(raw: String): List<List<TableCell>> {
        val rows = Regex("<tr\\b[^>]*>([\\s\\S]*?)</tr>", RegexOption.IGNORE_CASE)
            .findAll(raw).map { row ->
                Regex("<(th|td)\\b([^>]*)>([\\s\\S]*?)</\\1>", RegexOption.IGNORE_CASE)
                    .findAll(row.groupValues[1]).map { cell ->
                        val attrs = cell.groupValues[2]
                        TableCell(
                            text = stripTags(cell.groupValues[3]).trim(),
                            header = cell.groupValues[1].equals("th", true),
                            columnSpan = Regex("colspan\\s*=\\s*[\"']?(\\d+)", RegexOption.IGNORE_CASE).find(attrs)?.groupValues?.get(1)?.toIntOrNull() ?: 1,
                            rowSpan = Regex("rowspan\\s*=\\s*[\"']?(\\d+)", RegexOption.IGNORE_CASE).find(attrs)?.groupValues?.get(1)?.toIntOrNull() ?: 1,
                        )
                    }.toList()
            }.filter { it.isNotEmpty() }.toList()
        return rows
    }

    private fun parseListItems(raw: String, fallback: String): List<String> {
        val items = Regex("<li\\b[^>]*>([\\s\\S]*?)</li>", RegexOption.IGNORE_CASE)
            .findAll(raw).map { stripTags(it.groupValues[1]).trim() }.filter { it.isNotBlank() }.toList()
        return items.ifEmpty { fallback.lines().map(String::trim).filter(String::isNotBlank) }
    }

    private fun stripTags(value: String): String = decodeEntities(
        value.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\\n")
            .replace(Regex("<[^>]+>"), "")
    ).replace(Regex("[\\t ]+"), " ").trim()

    private fun decodeEntities(value: String): String = value
        .replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<")
        .replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
        .replace("&#x27;", "'")
}
