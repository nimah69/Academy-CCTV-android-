package ir.cctvacademy.nativeapp.content

import org.json.JSONArray
import org.json.JSONObject

/** Reads the audited, sanitized sample fixture. It never evaluates source JavaScript or loads URLs. */
object ContentFixtureReader {
    /** Loads every currently supported fixture section through one shared parsing boundary. */
    fun readBundle(json: String): ContentBundle {
        val root = JSONObject(json)
        val source = root.optJSONObject("source") ?: JSONObject()
        return ContentBundle(
            schemaVersion = root.optInt("schema_version"),
            sourceHtmlSha256 = source.optString("sha256"),
            chapterGroups = readChapterGroups(json),
            topics = readTopics(json).values.toList(),
            appendices = readAppendices(json).values.toList(),
            quizzes = readQuizzes(json).values.toList(),
            practices = readPractices(json),
            labs = readLabs(json).values.toList(),
            scenarios = readScenarios(json).values.toList(),
            internalReferences = readInternalReferences(json),
        )
    }

    fun readTopics(json: String): Map<String, AcademyTopic> {
        val root = JSONObject(json)
        val groups = root.optJSONArray("chapter_groups") ?: JSONArray()
        val groupIdsByTopic = buildMap {
            for (i in 0 until groups.length()) {
                val group = groups.optJSONObject(i) ?: continue
                val groupId = group.optString("native_id").takeIf { it.isNotBlank() } ?: continue
                val topicIds = group.optJSONArray("topic_ids") ?: JSONArray()
                for (j in 0 until topicIds.length()) {
                    val topicId = topicIds.optString(j)
                    if (topicId.isNotBlank() && !containsKey(topicId)) put(topicId, groupId)
                }
            }
        }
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
                    chapterGroupId = groupIdsByTopic[sourceHtmlId].orEmpty(),
                    displayLabel = item.optString("display_label", ""),
                    learningNumber = item.optInt("learning_number").takeIf { item.has("learning_number") && !item.isNull("learning_number") },
                    title = item.optString("title", id),
                    displayOrder = item.optInt("display_order_in_chapter", item.optInt("source_order_in_index")),
                    blocks = blocks,
                ))
            }
        }
    }

    /** Practice-bank items in source order. Unsupported/ill-formed rows are skipped, never invented. */
    fun readPractices(json: String): List<PracticeEntry> {
        val array = JSONObject(json).optJSONArray("practices") ?: JSONArray()
        return buildList {
            for (i in 0 until array.length()) {
                val o = array.optJSONObject(i) ?: continue
                val id = o.optString("source_practice_id").takeIf { it.isNotBlank() } ?: continue
                val type = o.optString("type")
                val options = o.optJSONArray("options")?.let { a -> List(a.length()) { a.optString(it) } }.orEmpty()
                val answer = o.opt("answer")
                val indices = when (answer) {
                    is Int -> listOf(answer)
                    is JSONArray -> List(answer.length()) { answer.optInt(it) }
                    else -> emptyList()
                }
                val rule = o.optJSONArray("numeric_rule")
                val item = ir.cctvacademy.nativeapp.domain.PracticeItem(
                    id = id,
                    topicNumber = o.optInt("source_topic_learning_number"),
                    type = type,
                    title = o.optString("title"),
                    question = o.optString("prompt"),
                    options = options,
                    answerIndices = if (type == "single" || type == "multi" || type == "order") indices else emptyList(),
                    numericAnswer = if (type == "numeric" && answer is Number) answer.toDouble() else null,
                    tolerance = if (type == "numeric") rule?.optDouble(0, 0.0) ?: 0.0 else 0.0,
                    unit = if (type == "numeric") rule?.optString(1).orEmpty() else "",
                    spotAnswer = if (type == "spot") answer as? String else null,
                    explanation = o.optString("explanation"),
                    commonError = o.optString("common_error"),
                    spotSvg = if (type == "spot" && !o.isNull("spot_svg")) o.optString("spot_svg").takeIf { it.isNotBlank() } else null,
                    safetyNote = o.optString("safety_note"),
                )
                add(PracticeEntry(
                    item = item,
                    source = SourceTrace(
                        sourceRef = o.optString("source_ref"),
                        sourceHtmlId = null,
                        rawHtmlSha256 = null,
                    ),
                    sourceTopicHtmlId = o.optString("source_topic_html_id").takeIf { it.isNotBlank() && it != "null" },
                    bank = o.optInt("bank_number"),
                    level = o.optInt("level"),
                    spotZones = (o.optJSONArray("spot_zones") ?: JSONArray()).let { z ->
                        (0 until z.length()).mapNotNull { zi ->
                            val zo = z.optJSONObject(zi) ?: return@mapNotNull null
                            val key = zo.optString("key").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                            SpotZone(key, zo.optString("label").takeIf { it.isNotBlank() }, zo.optInt("source_order"))
                        }
                    },
                    uninterpretedSourceFields = o.optJSONObject("uninterpreted_source_fields")?.let { u ->
                        buildMap { u.keys().forEach { k -> put(k, u.opt(k)?.toString().orEmpty()) } }
                    } ?: emptyMap(),
                ))
            }
        }
    }

    fun readChapterGroups(json: String): List<ChapterGroup> {
        val array = JSONObject(json).optJSONArray("chapter_groups") ?: JSONArray()
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optString("native_id").takeIf { it.isNotBlank() } ?: continue
                val kind = when (item.optString("kind")) {
                    "chapter" -> GroupKind.CHAPTER
                    "appendix_navigation" -> GroupKind.APPENDIX_NAVIGATION
                    else -> continue
                }
                val topicIds = item.optJSONArray("topic_ids") ?: JSONArray()
                add(ChapterGroup(
                    id = id,
                    title = item.optString("title", id),
                    displayOrder = item.optInt("display_order"),
                    kind = kind,
                    topicIds = (0 until topicIds.length()).map { topicIds.optString(it) }.filter { it.isNotBlank() },
                    source = SourceTrace(
                        sourceRef = item.optString("source_ref"),
                        sourceHtmlId = item.optString("source_html_id").takeIf { it.isNotBlank() },
                    ),
                ))
            }
        }
    }

    fun readQuizzes(json: String): Map<String, AcademyQuiz> {
        val array = JSONObject(json).optJSONArray("quizzes") ?: JSONArray()
        return buildMap {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optString("native_id")
                if (id.isBlank()) continue
                val options = item.optJSONArray("options") ?: JSONArray()
                val answers = item.optJSONArray("correct_option_indexes") ?: JSONArray()
                put(id, AcademyQuiz(
                    id = id,
                    source = SourceTrace(
                        sourceRef = item.optString("source_ref"),
                        sourceHtmlId = item.optString("source_html_id").takeIf { it.isNotBlank() },
                        rawHtmlSha256 = item.optString("source_content_html_sha256").takeIf { it.isNotBlank() },
                    ),
                    topicId = item.optString("topic_html_id"),
                    ordinalInTopic = item.optInt("ordinal_in_topic"),
                    question = item.optString("question"),
                    options = (0 until options.length()).map { options.optString(it) },
                    correctOptionIndexes = (0 until answers.length()).map { answers.optInt(it) },
                    explanation = item.optString("explanation"),
                ))
            }
        }
    }

    fun readAppendices(json: String): Map<String, AcademyAppendix> {
        val array = JSONObject(json).optJSONArray("appendices") ?: JSONArray()
        return buildMap {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optString("native_id")
                val htmlId = item.optString("source_html_id")
                if (id.isBlank() || htmlId.isBlank()) continue
                val sourceRef = item.optString("source_ref").ifBlank { "#$htmlId" }
                put(id, AcademyAppendix(
                    id = id,
                    sourceHtmlId = htmlId,
                    source = SourceTrace(sourceRef, htmlId, item.optString("source_content_html_sha256").takeIf { it.isNotBlank() }),
                    displayLabel = item.optString("display_label"),
                    title = item.optString("title", id),
                    displayOrder = item.optInt("display_order", item.optInt("source_order_in_index", i + 1)),
                    blocks = parseBlocks(item.optJSONArray("blocks") ?: JSONArray()),
                    ports = (item.optJSONArray("ports") ?: JSONArray()).let { values ->
                        (0 until values.length()).mapNotNull { index ->
                            val port = values.optJSONObject(index) ?: return@mapNotNull null
                            AcademyPort(
                                port = port.optString("port"),
                                service = port.optString("service"),
                                description = port.optString("desc"),
                                category = port.optString("cat"),
                                protocol = port.optString("proto"),
                                risk = port.optString("risk"),
                            )
                        }
                    },
                    references = (item.optJSONArray("references") ?: JSONArray()).let { values ->
                        (0 until values.length()).mapNotNull { index ->
                            val ref = values.optJSONObject(index) ?: return@mapNotNull null
                            AppendixReference(
                                kind = ref.optString("kind"),
                                href = ref.optString("href"),
                                label = ref.optString("label"),
                                targetId = ref.optString("target_id").takeIf { it.isNotBlank() && it != "null" },
                                targetExists = ref.optBoolean("target_exists"),
                            )
                        }
                    },
                    portCategories = item.optJSONObject("port_categories")?.let { categories ->
                        buildMap {
                            val keys = categories.keys()
                            while (keys.hasNext()) { val key = keys.next(); put(key, categories.optString(key)) }
                        }
                    } ?: emptyMap(),
                ))
            }
        }
    }

    fun readScenarios(json: String): Map<String, CaseScenario> {
        val array = JSONObject(json).optJSONArray("scenarios") ?: JSONArray()
        return buildMap {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val htmlId = item.optString("html_id")
                val appendixHtmlId = item.optString("appendix_html_id")
                if (htmlId.isBlank() || appendixHtmlId.isBlank()) continue
                val title = item.optString("title")
                val fullText = item.optString("full_text")
                val source = SourceTrace(sourceRef = "#$htmlId", sourceHtmlId = htmlId)
                val blocks = if (fullText.isBlank()) emptyList() else listOf(
                    ParagraphBlock(
                        id = stableNativeId("block", "$htmlId|1|$fullText"),
                        order = 1,
                        sourcePath = "1",
                        source = source,
                        text = fullText,
                    )
                )
                put(htmlId, CaseScenario(
                    id = htmlId,
                    source = source,
                    appendixId = appendixHtmlId,
                    displayOrder = item.optInt("display_order", i + 1),
                    title = title,
                    blocks = blocks,
                ))
            }
        }
    }

    fun readInternalReferences(json: String): List<InternalReference> {
        val array = JSONObject(json).optJSONArray("internal_references") ?: JSONArray()
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val targetId = item.optString("target_id")
                val href = item.optString("href")
                if (targetId.isBlank() || href.isBlank()) continue
                add(InternalReference(
                    id = item.optString("native_id").ifBlank { stableNativeId("reference", "$href|$i") },
                    sourceRef = href,
                    sourceTopicId = item.optString("source_topic_id").takeIf { it.isNotBlank() && it != "null" },
                    sourceSectionId = item.optString("source_section_id").takeIf { it.isNotBlank() && it != "null" },
                    targetId = targetId,
                    label = item.optString("label"),
                    targetExists = item.optBoolean("target_exists"),
                ))
            }
        }
    }

    fun readLabs(json: String): Map<String, AcademyLab> {
        val array = JSONObject(json).optJSONArray("labs") ?: JSONArray()
        return buildMap {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val sourceRef = item.optString("source_ref")
                if (sourceRef.isBlank()) continue
                val category = when (item.optString("category")) {
                    "html_controls" -> LabCategory.HTML_CONTROLS
                    "javascript_generated" -> LabCategory.JAVASCRIPT_GENERATED
                    "workshop" -> LabCategory.WORKSHOP
                    else -> continue
                }
                val controls = item.optJSONArray("controls") ?: JSONArray()
                val parsedControls = (0 until controls.length()).mapNotNull { ci ->
                    val control = controls.optJSONObject(ci) ?: return@mapNotNull null
                    val options = control.optJSONArray("options") ?: JSONArray()
                    LabControl(
                        order = control.optInt("order"),
                        tag = control.optString("tag"),
                        htmlId = control.optString("html_id").takeIf { it.isNotBlank() },
                        label = control.optString("label").takeIf { it.isNotBlank() },
                        inputType = control.optString("input_type").takeIf { it.isNotBlank() },
                        defaultValue = control.optString("default_value").takeIf { it.isNotBlank() },
                        options = (0 until options.length()).mapNotNull { oi ->
                            val option = options.optJSONObject(oi) ?: return@mapNotNull null
                            LabOption(option.optString("value").takeIf { it.isNotBlank() }, option.optString("label"), option.optBoolean("selected"))
                        },
                    )
                }
                val refs = item.optJSONArray("script_refs") ?: JSONArray()
                val scriptRefs = (0 until refs.length()).mapNotNull { ri ->
                    val ref = refs.optJSONObject(ri) ?: return@mapNotNull null
                    LabScriptRef(ref.optInt("script_ordinal"), ref.optString("script_html_id").takeIf { it.isNotBlank() }, ref.optString("source_sha256"), ref.optInt("source_bytes"))
                }
                put(sourceRef, AcademyLab(
                    id = item.optString("native_id", sourceRef),
                    source = SourceTrace(sourceRef, item.optString("source_html_id").takeIf { it.isNotBlank() }, item.optString("raw_html_sha256").takeIf { it.isNotBlank() }, item.optString("safe_raw_html")),
                    topicId = item.optString("topic_html_id"),
                    ordinalInTopic = item.optInt("ordinal_in_topic"),
                    category = category,
                    title = item.optString("title"),
                    controls = parsedControls,
                    dynamicMountIds = item.optJSONArray("dynamic_mount_ids")?.let { values -> (0 until values.length()).map { values.optString(it) } } ?: emptyList(),
                    scriptRefs = scriptRefs,
                    safeRawHtml = item.optString("safe_raw_html"),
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
            "paragraph", "source_text" -> parseRichText(id, order, path, source, raw) ?: ParagraphBlock(id, order, path, source, text)
            "source_metadata" -> SourceMetadataBlock(id, order, path, source, text)
            "text_fragment" -> parseRichText(id, order, path, source, raw) ?: TextFragmentBlock(id, order, path, source, text)
            "table" -> TableBlock(id, order, path, source, parseTable(raw))
            "code" -> CodeBlock(id, order, path, source, o.optString("code", text), o.optString("language").takeIf { it.isNotBlank() })
            "formula" -> FormulaBlock(id, order, path, source, o.optString("expression", text), o.optString("notation").takeIf { it.isNotBlank() })
            "diagram" -> {
                val svg = Regex("<svg\\b[\\s\\S]*?</svg>", RegexOption.IGNORE_CASE).find(raw)?.value.orEmpty()
                val safeStatic = svg.isNotBlank() &&
                    !o.optBoolean("is_animated") && !Regex("<(script|animate|animateTransform|set|foreignObject|image)\\b|\\bhref\\s*=|url\\s*\\(\\s*(?!#)", RegexOption.IGNORE_CASE).containsMatchIn(svg)
                if (safeStatic) DiagramBlock(id, order, path, source, svg, o.optString("accessibility_label").takeIf { it.isNotBlank() }, o.optString("caption").takeIf { it.isNotBlank() }, false)
                else OmittedBlock(id, order, path, source, "SVG is not a self-contained static diagram")
            }
            "image_placeholder" -> ImagePlaceholderBlock(id, order, path, source, o.optString("alt_text").takeIf { it.isNotBlank() }, o.optString("caption").takeIf { it.isNotBlank() }, o.optString("placeholder_state", "external_source_removed"))
            "quiz_ref" -> QuizBlock(id, order, path, source, o.optString("native_ref_id", ""))
            "practice_ref" -> PracticeBlock(id, order, path, source, o.optString("native_ref_id", ""))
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
                CalloutBlock(id, order, path, source, style, label, body, children.filterNot { it is TextFragmentBlock && it.source.sourceRef.endsWith(".1]") && it.source.safeRawHtml?.contains("class=\"lbl\"") == true })
            }
            "container" -> ContainerBlock(id, order, path, source, o.optString("kind", "container"), text, children)
            "html_fragment" -> {
                if (Regex("<script\\b", RegexOption.IGNORE_CASE).containsMatchIn(raw)) {
                    OmittedBlock(id, order, path, source, "Source JavaScript is recorded but never evaluated in the renderer")
                } else if (children.any { it !is TextFragmentBlock && it !is RichTextBlock }) {
                    // Preserve typed nested content (for example tables wrapped in overflow divs).
                    ContainerBlock(id, order, path, source, "html_fragment", "", children)
                } else {
                    val pre = Regex("<pre\\b[^>]*>([\\s\\S]*?)</pre>", RegexOption.IGNORE_CASE).find(raw)
                    val formula = Regex("<math\\b[^>]*>([\\s\\S]*?)</math>", RegexOption.IGNORE_CASE).find(raw)
                    when {
                        pre != null -> CodeBlock(id, order, path, source, stripTags(pre.groupValues[1]), o.optString("language").takeIf { it.isNotBlank() })
                        formula != null -> FormulaBlock(id, order, path, source, stripTags(formula.groupValues[1]), o.optString("notation").takeIf { it.isNotBlank() })
                        else -> parseRichText(id, order, path, source, raw)
                            ?: TextFragmentBlock(id, order, path, source, text.ifBlank { stripTags(raw) })
                    }
                }
            }
            else -> UnknownHtmlBlock(id, order, path, source, type, classes(o.optJSONArray("classes")), text.ifBlank { stripTags(raw) })
        }
    }

    private val richTokenPattern = Regex(
        "<code\\b[^>]*>([\\s\\S]*?)</code>|<a\\b[^>]*?\\bhref\\s*=\\s*([\"'])(#[^\"']+)\\2[^>]*>([\\s\\S]*?)</a>",
        RegexOption.IGNORE_CASE,
    )

    private fun parseRichText(id: String, order: Int, path: String, source: SourceTrace, raw: String): ContentBlock? {
        val matches = richTokenPattern.findAll(raw).toList()
        if (matches.isEmpty()) return null
        val segments = mutableListOf<RichTextSegment>()
        var cursor = 0
        matches.forEach { match ->
            if (match.range.first > cursor) {
                val before = stripTagsPreservingSpaces(raw.substring(cursor, match.range.first))
                // A whitespace-only gap between two inline tokens (for example two links) is a real word separator.
                if (before.isNotBlank()) segments += RichTextSegment(before, false)
                else if (segments.isNotEmpty() && before.isNotEmpty()) segments += RichTextSegment(" ", false)
            }
            val href = match.groups[3]?.value
            if (href != null) {
                val label = stripTagsPreservingSpaces(match.groupValues[4])
                if (label.isNotBlank()) segments += RichTextSegment(label, false, href)
            } else {
                val code = stripTagsPreservingSpaces(match.groupValues[1])
                if (code.isNotBlank()) segments += RichTextSegment(code, true)
            }
            cursor = match.range.last + 1
        }
        if (cursor < raw.length) {
            val after = stripTagsPreservingSpaces(raw.substring(cursor))
            if (after.isNotBlank()) segments += RichTextSegment(after, false)
        }
        return RichTextBlock(id, order, path, source, segments)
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

    private fun stripTagsPreservingSpaces(value: String): String = decodeEntities(
        value.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
    ).replace(Regex("[\\t ]+"), " ")

    private fun stripTags(value: String): String = decodeEntities(
        value.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
    ).replace(Regex("[\\t ]+"), " ").trim()

    private fun decodeEntities(value: String): String = value
        .replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<")
        .replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
        .replace("&#x27;", "'")
}
