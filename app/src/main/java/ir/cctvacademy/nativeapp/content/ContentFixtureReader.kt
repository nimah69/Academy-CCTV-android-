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
            chapterGroups = readChapterGroups(root),
            topics = readTopics(root).values.toList(),
            appendices = readAppendices(root).values.toList(),
            quizzes = readQuizzes(root).values.toList(),
            practices = readPractices(root).values.toList(),
            labs = readLabs(root).values.toList(),
            scenarios = readScenarios(root).values.toList(),
            internalReferences = readInternalReferences(root),
        )
    }

    /**
     * Combines independently generated lesson fixtures without losing source order within a chapter.
     * All parts must describe the same audited HTML source revision.
     */
    fun mergeBundles(primary: ContentBundle, additional: ContentBundle): ContentBundle {
        require(primary.schemaVersion == additional.schemaVersion) { "Content schema versions differ" }
        require(primary.sourceHtmlSha256 == additional.sourceHtmlSha256) { "Content source revisions differ" }

        val topics = (primary.topics + additional.topics).distinctBy { it.id }
        val topicsById = topics.associateBy { it.id }
        val groupsById = linkedMapOf<String, ChapterGroup>()
        (primary.chapterGroups + additional.chapterGroups).forEach { group ->
            val previous = groupsById[group.id]
            val ids = (previous?.topicIds.orEmpty() + group.topicIds).distinct()
                .sortedWith(compareBy<String> { topicsById[it]?.displayOrder ?: Int.MAX_VALUE })
            groupsById[group.id] = (previous ?: group).copy(topicIds = ids)
        }

        return primary.copy(
            chapterGroups = groupsById.values.sortedBy { it.displayOrder },
            topics = topics,
            appendices = (primary.appendices + additional.appendices).distinctBy { it.id },
            quizzes = (primary.quizzes + additional.quizzes).distinctBy { it.id },
            practices = (primary.practices + additional.practices).distinctBy { it.id },
            labs = (primary.labs + additional.labs).distinctBy { it.id },
            scenarios = (primary.scenarios + additional.scenarios).distinctBy { it.id },
            internalReferences = (primary.internalReferences + additional.internalReferences).distinctBy { it.id },
        )
    }

    fun readTopics(json: String): Map<String, AcademyTopic> = readTopics(JSONObject(json))

    private fun readTopics(root: JSONObject): Map<String, AcademyTopic> {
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

    fun readChapterGroups(json: String): List<ChapterGroup> = readChapterGroups(JSONObject(json))

    private fun readChapterGroups(root: JSONObject): List<ChapterGroup> {
        val array = root.optJSONArray("chapter_groups") ?: JSONArray()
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

    fun readQuizzes(json: String): Map<String, AcademyQuiz> = readQuizzes(JSONObject(json))

    private fun readQuizzes(root: JSONObject): Map<String, AcademyQuiz> {
        val array = root.optJSONArray("quizzes") ?: JSONArray()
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

    fun readPractices(json: String): Map<String, AcademyPractice> = readPractices(JSONObject(json))

    private fun readPractices(root: JSONObject): Map<String, AcademyPractice> {
        val array = root.optJSONArray("practices") ?: JSONArray()
        return buildMap {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optString("native_id")
                val sourceRef = item.optString("source_ref")
                if (id.isBlank() || sourceRef.isBlank()) continue

                val type = when (item.optString("type")) {
                    "single" -> PracticeType.SINGLE
                    "multi" -> PracticeType.MULTI
                    "numeric" -> PracticeType.NUMERIC
                    "order" -> PracticeType.ORDER
                    "spot" -> PracticeType.SPOT
                    else -> continue
                }
                val optionsArray = item.optJSONArray("options")
                val options = if (optionsArray == null) emptyList() else
                    (0 until optionsArray.length()).map { optionsArray.optString(it) }
                val answerJson = item.opt("answer") ?: continue
                val answer = when (type) {
                    PracticeType.SINGLE -> PracticeAnswer.Single((answerJson as? Number)?.toInt() ?: continue)
                    PracticeType.MULTI -> {
                        val values = answerJson as? JSONArray ?: continue
                        PracticeAnswer.Multiple((0 until values.length()).map { values.optInt(it) })
                    }
                    PracticeType.NUMERIC -> {
                        val value = (answerJson as? Number)?.toDouble() ?: continue
                        val rule = item.optJSONArray("numeric_rule")
                        val tolerance = rule?.optDouble(0, 0.0) ?: 0.0
                        val unit = rule?.optString(1)?.takeIf { it.isNotBlank() && it != "null" }
                        PracticeAnswer.Numeric(value, tolerance, unit)
                    }
                    PracticeType.ORDER -> {
                        val values = answerJson as? JSONArray ?: continue
                        PracticeAnswer.Ordered((0 until values.length()).map { values.optInt(it) })
                    }
                    PracticeType.SPOT -> PracticeAnswer.Spot(answerJson as? String ?: continue)
                }
                val extra = item.optJSONObject("uninterpreted_source_fields")
                val uninterpreted = buildMap {
                    if (extra != null) {
                        val keys = extra.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            put(key, extra.opt(key)?.toString().orEmpty())
                        }
                    }
                }
                put(id, AcademyPractice(
                    id = id,
                    source = SourceTrace(
                        sourceRef = sourceRef,
                        sourceHtmlId = item.optString("source_html_id").takeIf { it.isNotBlank() && it != "null" },
                    ),
                    sourcePracticeId = item.optString("source_practice_id"),
                    sourceTopicLearningNumber = item.optInt("source_topic_learning_number"),
                    topicId = item.optString("source_topic_html_id").takeIf { it.isNotBlank() && it != "null" },
                    bankNumber = item.optInt("bank_number"),
                    level = item.optInt("level"),
                    type = type,
                    title = item.optString("title"),
                    prompt = item.optString("prompt"),
                    options = options,
                    answer = answer,
                    explanation = item.optString("explanation"),
                    commonError = item.optString("common_error"),
                    safetyNote = item.optString("safety_note").takeIf { it.isNotBlank() },
                    uninterpretedSourceFields = uninterpreted,
                ))
            }
        }
    }

    /** Reads one independently packaged appendix object (for large, separately audited assets). */
    fun readAppendix(json: String): AcademyAppendix? =
        readAppendices("""{"appendices":[$json]}""").values.firstOrNull()

    fun readAppendices(json: String): Map<String, AcademyAppendix> = readAppendices(JSONObject(json))

    private fun readAppendices(root: JSONObject): Map<String, AcademyAppendix> {
        val array = root.optJSONArray("appendices") ?: JSONArray()
        return buildMap {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optString("native_id")
                val htmlId = item.optString("source_html_id").ifBlank {
                    id.takeIf { it.startsWith("appendix:") }?.substringAfter("appendix:").orEmpty()
                }
                if (id.isBlank() || htmlId.isBlank()) continue
                val sourceRef = item.optString("source_ref").ifBlank { "#$htmlId" }
                put(id, AcademyAppendix(
                    id = id,
                    sourceHtmlId = htmlId,
                    source = SourceTrace(sourceRef, htmlId,
                        (if (htmlId == "apG") item.optString("source_html_sha256")
                        else item.optString("source_content_html_sha256")).takeIf { it.isNotBlank() }),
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
                    glossary = (item.optJSONArray("glossary") ?: JSONArray()).let { values ->
                        (0 until values.length()).mapNotNull { index ->
                            val term = values.optJSONObject(index) ?: return@mapNotNull null
                            AcademyGlossaryTerm(
                                en = term.optString("en"),
                                fa = term.optString("fa"),
                                definition = term.optString("def"),
                                category = term.optString("cat"),
                            )
                        }
                    },
                    glossaryCategories = item.optJSONObject("glossary_categories")?.let { categories ->
                        buildMap {
                            val keys = categories.keys()
                            while (keys.hasNext()) { val key = keys.next(); put(key, categories.optString(key)) }
                        }
                    } ?: emptyMap(),
                    glossaryInsertIndex = item.optInt("glossary_insert_index", 0),
                    glossarySha256 = item.optString("glossary_sha256").takeIf { it.isNotBlank() },
                ))
            }
        }
    }

    fun readScenarios(json: String): Map<String, CaseScenario> = readScenarios(JSONObject(json))

    private fun readScenarios(root: JSONObject): Map<String, CaseScenario> {
        val array = root.optJSONArray("scenarios") ?: JSONArray()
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

    fun readInternalReferences(json: String): List<InternalReference> = readInternalReferences(JSONObject(json))

    private fun readInternalReferences(root: JSONObject): List<InternalReference> {
        val array = root.optJSONArray("internal_references") ?: JSONArray()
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

    fun readLabs(json: String): Map<String, AcademyLab> = readLabs(JSONObject(json))

    private fun readLabs(root: JSONObject): Map<String, AcademyLab> {
        val array = root.optJSONArray("labs") ?: JSONArray()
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
        val label = if (o.isNull("label")) null else o.optString("label").takeIf { it.isNotBlank() }
        val children = parseBlocks(o.optJSONArray("children") ?: JSONArray())

        return when (type) {
            "heading" -> HeadingBlock(id, order, path, source, o.optInt("level", 2), text, o.optString("role", ""))
            "paragraph" -> parseRichText(id, order, path, source, raw) ?: ParagraphBlock(id, order, path, source, text)
            "source_text" -> {
                // PDF/source labels are editorial metadata, not lesson prose. Keep them in the
                // source snapshot and trace, but do not expose them as the first line of content.
                val contentRaw = stripLeadingSourceLabel(raw)
                val contentText = stripLeadingSourceLabel(text, label)
                parseRichText(id, order, path, source, contentRaw)
                    ?: ParagraphBlock(id, order, path, source, contentText)
            }
            "source_metadata" -> SourceMetadataBlock(id, order, path, source, text)
            "text_fragment" -> parseRichText(id, order, path, source, raw) ?: TextFragmentBlock(id, order, path, source, text)
            "table" -> TableBlock(id, order, path, source, parseTableJson(o.optJSONArray("rows")) ?: parseTable(raw))
            "checklist" -> ChecklistBlock(id, order, path, source, text, o.optBoolean("checked", false))
            "code" -> CodeBlock(id, order, path, source, o.optString("code", text), o.optString("language").takeIf { it.isNotBlank() })
            "formula" -> FormulaBlock(id, order, path, source, o.optString("expression", text), o.optString("notation").takeIf { it.isNotBlank() })
            "quiz_ref" -> QuizBlock(id, order, path, source, o.optString("native_ref_id"))
            "practice_ref" -> PracticeBlock(id, order, path, source, o.optString("native_ref_id"))
            "lab_ref" -> LabBlock(id, order, path, source, o.optString("native_ref_id"))
            "diagram", "figure", "image_placeholder" -> OmittedBlock(
                id, order, path, source,
                o.optString("omitted_reason").ifBlank { "Visual media is excluded from Native content" },
            )
            "motion_omitted" -> OmittedBlock(id, order, path, source, o.optString("omitted_reason", "Motion is disabled by native policy"))
            "list" -> ListBlock(id, order, path, source, o.optBoolean("ordered"), parseListItems(o.optJSONArray("items"), raw, text))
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
                CalloutBlock(id, order, path, source, style, label, body,
                    withoutSourceLabel(children, o.optJSONArray("children"), label))
            }
            "container" -> ContainerBlock(id, order, path, source, o.optString("kind", "container"), text, children)
            "html_fragment" -> {
                if (Regex("<script\b", RegexOption.IGNORE_CASE).containsMatchIn(raw)) {
                    OmittedBlock(id, order, path, source, "Source JavaScript is recorded but never evaluated in the renderer")
                } else if (children.isNotEmpty()) {
                    // Generic source wrappers can contain real nested blocks (for example,
                    // Appendix B's overflow-x divs around tables). Keep the child tree instead
                    // of flattening the wrapper to rich text and silently losing those blocks.
                    ContainerBlock(id, order, path, source, "html_fragment", "", children)
                } else {
                    val pre = Regex("""<pre\b[^>]*>([\s\S]*?)</pre>""", RegexOption.IGNORE_CASE).find(raw)
                    val formula = Regex("""<math\b[^>]*>([\s\S]*?)</math>""", RegexOption.IGNORE_CASE).find(raw)
                    when {
                        pre != null -> CodeBlock(id, order, path, source, stripTags(pre.groupValues[1]), o.optString("language").takeIf { it.isNotBlank() })
                        formula != null -> FormulaBlock(id, order, path, source, stripTags(formula.groupValues[1]), o.optString("notation").takeIf { it.isNotBlank() })
                        else -> parseRichText(id, order, path, source, raw)
                            ?: TextFragmentBlock(id, order, path, source, text.ifBlank { stripTags(raw) })
                    }
                }
            }
            else -> {
                // Preserve supported descendants inside unrecognized source wrappers.
                if (children.isNotEmpty()) {
                    ContainerBlock(id, order, path, source, type, text, children)
                } else {
                    UnknownHtmlBlock(id, order, path, source, type, classes(o.optJSONArray("classes")), text.ifBlank { stripTags(raw) })
                }
            }
        }
    }

    private fun parseRichText(id: String, order: Int, path: String, source: SourceTrace, raw: String): ContentBlock? {
        val codePattern = Regex("""<code\b[^>]*>([\s\S]*?)</code>""", RegexOption.IGNORE_CASE)
        val matches = codePattern.findAll(raw).toList()
        if (matches.isEmpty()) return null
        val segments = mutableListOf<RichTextSegment>()
        var cursor = 0
        matches.forEach { match ->
            if (match.range.first > cursor) {
                val before = stripTagsPreservingSpaces(raw.substring(cursor, match.range.first))
                if (before.isNotBlank()) segments += RichTextSegment(before, false)
            }
            val code = stripTagsPreservingSpaces(match.groupValues[1])
            if (code.isNotBlank()) segments += RichTextSegment(code, true)
            cursor = match.range.last + 1
        }
        if (cursor < raw.length) {
            val after = stripTagsPreservingSpaces(raw.substring(cursor))
            if (after.isNotBlank()) segments += RichTextSegment(after, false)
        }
        return RichTextBlock(id, order, path, source, segments)
    }

    private fun stripLeadingSourceLabel(value: String, label: String? = null): String =
        if (label.isNullOrBlank()) value else value.removePrefix(label).trimStart()

    private fun stripLeadingSourceLabel(raw: String): String =
        raw.replaceFirst(
            Regex("""(?is)<span\b[^>]*\bclass\s*=\s*["'][^"']*\blbl\b[^"']*["'][^>]*>.*?</span>"""),
            "",
        )

    private fun withoutSourceLabel(children: List<ContentBlock>, rawChildren: JSONArray?, label: String?): List<ContentBlock> {
        if (label == null || rawChildren == null) return children
        val labelId = (0 until rawChildren.length()).mapNotNull { rawChildren.optJSONObject(it) }
            .firstOrNull { child ->
                "lbl" in classes(child.optJSONArray("classes")) && child.optString("text").trim() == label.trim()
            }?.optString("id") ?: return children
        return children.filterNot { it.id == labelId }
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

    /** Reads the compact, source-derived table representation used by packaged appendices. */
    private fun parseTableJson(array: JSONArray?): List<List<TableCell>>? {
        if (array == null) return null
        val rows = (0 until array.length()).mapNotNull { rowIndex ->
            val row = array.optJSONArray(rowIndex) ?: return@mapNotNull null
            val cells = (0 until row.length()).mapNotNull { cellIndex ->
                val cell = row.optJSONObject(cellIndex) ?: return@mapNotNull null
                val kind = cell.optString("kind")
                TableCell(
                    text = cell.optString("text"),
                    // Existing topic fixtures use kind/colspan/rowspan; packaged appendices
                    // use header/column_span/row_span. Accept both source-derived shapes.
                    header = cell.optBoolean("header", kind.equals("header", ignoreCase = true)),
                    columnSpan = cell.optInt("column_span", cell.optInt("colspan", 1)).coerceAtLeast(1),
                    rowSpan = cell.optInt("row_span", cell.optInt("rowspan", 1)).coerceAtLeast(1),
                )
            }
            cells.takeIf { it.isNotEmpty() }
        }
        return rows.takeIf { it.isNotEmpty() }
    }

    private fun parseTable(raw: String): List<List<TableCell>> {
        val rows = Regex("""<tr\b[^>]*>([\s\S]*?)</tr>""", RegexOption.IGNORE_CASE)
            .findAll(raw).map { row ->
                Regex("""<(th|td)\b([^>]*)>([\s\S]*?)</\1>""", RegexOption.IGNORE_CASE)
                    .findAll(row.groupValues[1]).map { cell ->
                        val attrs = cell.groupValues[2]
                        TableCell(
                            text = stripTags(cell.groupValues[3]).trim(),
                            header = cell.groupValues[1].equals("th", true),
                            columnSpan = Regex("""colspan\s*=\s*["']?(\d+)""", RegexOption.IGNORE_CASE).find(attrs)?.groupValues?.get(1)?.toIntOrNull() ?: 1,
                            rowSpan = Regex("""rowspan\s*=\s*["']?(\d+)""", RegexOption.IGNORE_CASE).find(attrs)?.groupValues?.get(1)?.toIntOrNull() ?: 1,
                        )
                    }.toList()
            }.filter { it.isNotEmpty() }.toList()
        return rows
    }

    private fun parseListItems(itemsJson: JSONArray?, raw: String, fallback: String): List<String> {
        if (itemsJson != null) return (0 until itemsJson.length()).map { itemsJson.optString(it) }
        val items = Regex("""<li\b[^>]*>([\s\S]*?)</li>""", RegexOption.IGNORE_CASE)
            .findAll(raw).map { stripTags(it.groupValues[1]).trim() }.filter { it.isNotBlank() }.toList()
        return items.ifEmpty { fallback.lines().map(String::trim).filter(String::isNotBlank) }
    }

    private fun stripTagsPreservingSpaces(value: String): String = decodeEntities(
        value.replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
    ).replace(Regex("[\\t ]+"), " ")

    private fun stripTags(value: String): String = decodeEntities(
        value.replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
    ).replace(Regex("[\\t ]+"), " ").trim()

    private fun decodeEntities(value: String): String = value
        .replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<")
        .replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
        .replace("&#x27;", "'")
}
