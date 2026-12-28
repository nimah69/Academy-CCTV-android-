package ir.cctvacademy.nativeapp.content

import java.io.File

/**
 * Turns audited fixtures into Kotlin-owned packs. It parses with the app's own
 * [ContentFixtureReader], so the generated objects match what the app loads today.
 * Anything that cannot be represented as typed Kotlin stops the run; nothing is skipped.
 *
 * Args: <chapter number> <output dir> <fixture.json>...  (fixtures in repository load order)
 */

private fun q(value: String): String = buildString {
    append('"')
    for (c in value) when (c) {
        '\\' -> append("\\\\")
        '"' -> append("\\\"")
        '$' -> append("\\$")
        '\n' -> append("\\n")
        '\r' -> append("\\r")
        '\t' -> append("\\t")
        else -> if (c < ' ') append("\\u%04x".format(c.code)) else append(c)
    }
    append('"')
}

private fun qn(value: String?): String = value?.let(::q) ?: "null"
private fun <T> list(items: List<T>, indent: String, emit: (T) -> String): String =
    if (items.isEmpty()) "emptyList()"
    else items.joinToString(",\n", "listOf(\n", ",\n$indent)") { "$indent    ${emit(it)}" }

private fun strings(items: List<String>) = if (items.isEmpty()) "emptyList()" else items.joinToString(", ", "listOf(", ")") { q(it) }
private fun ints(items: List<Int>) = if (items.isEmpty()) "emptyList()" else items.joinToString(", ", "listOf(", ")")

// safeRawHtml is deliberately not carried into native content.
private fun trace(s: SourceTrace) = "SourceTrace(${q(s.sourceRef)}, ${qn(s.sourceHtmlId)}, ${qn(s.rawHtmlSha256)})"

private fun block(b: ContentBlock, indent: String): String {
    val head = "${q(b.id)}, ${b.order}, ${q(b.sourcePath)}, ${trace(b.source)}"
    val inner = "$indent    "
    fun children(c: List<ContentBlock>) = list(c, inner) { block(it, "$inner    ") }
    return when (b) {
        is HeadingBlock -> "HeadingBlock($head, ${b.level}, ${q(b.text)}, ${q(b.role)})"
        is ParagraphBlock -> "ParagraphBlock($head, ${q(b.text)})"
        is TextFragmentBlock -> "TextFragmentBlock($head, ${q(b.text)})"
        is RichTextBlock -> "RichTextBlock($head, ${list(b.segments, inner) { "RichTextSegment(${q(it.text)}, ${it.isCode})" }})"
        is SourceMetadataBlock -> "SourceMetadataBlock($head, ${q(b.text)})"
        is InlineCodeBlock -> "InlineCodeBlock($head, ${q(b.code)})"
        is ChecklistBlock -> "ChecklistBlock($head, ${q(b.text)}, ${b.initiallyChecked})"
        is TableBlock -> {
            require(b.rows.isNotEmpty()) { "Table ${b.id} has no rows" }
            "TableBlock($head, ${list(b.rows, inner) { row ->
                list(row, "$inner    ") { "TableCell(${q(it.text)}, ${it.header}, ${it.columnSpan}, ${it.rowSpan})" }
            }})"
        }
        is CodeBlock -> "CodeBlock($head, ${q(b.code)}, ${qn(b.language)})"
        is FormulaBlock -> "FormulaBlock($head, ${q(b.expression)}, ${qn(b.notation)})"
        is CalloutBlock -> "CalloutBlock($head, CalloutStyle.${b.style}, ${qn(b.label)}, ${q(b.text)}, ${children(b.children)})"
        is ListBlock -> "ListBlock($head, ${b.ordered}, ${strings(b.items)})"
        is QuizBlock -> "QuizBlock($head, ${q(b.quizId)})"
        is PracticeBlock -> "PracticeBlock($head, ${q(b.practiceId)})"
        is LabBlock -> "LabBlock($head, ${q(b.labId)})"
        is ContainerBlock -> "ContainerBlock($head, ${q(b.kind)}, ${q(b.text)}, ${children(b.children)})"
        is OmittedBlock -> "OmittedBlock($head, ${q(b.reason)})"
        is UnknownHtmlBlock -> error("Unsupported block ${b.id} (${b.tag}); add a typed model before migrating")
    }
}

private fun quiz(x: AcademyQuiz) = "AcademyQuiz(${q(x.id)}, ${trace(x.source)}, ${q(x.topicId)}, ${x.ordinalInTopic}, " +
    "${q(x.question)}, ${strings(x.options)}, ${ints(x.correctOptionIndexes)}, ${q(x.explanation)})"

private fun answer(a: PracticeAnswer) = when (a) {
    is PracticeAnswer.Single -> "PracticeAnswer.Single(${a.optionIndex})"
    is PracticeAnswer.Multiple -> "PracticeAnswer.Multiple(${ints(a.optionIndexes)})"
    is PracticeAnswer.Numeric -> "PracticeAnswer.Numeric(${a.value}, ${a.tolerance}, ${qn(a.unit)})"
    is PracticeAnswer.Ordered -> "PracticeAnswer.Ordered(${ints(a.optionIndexes)})"
    is PracticeAnswer.Spot -> "PracticeAnswer.Spot(${q(a.zoneKey)})"
}

private fun practice(x: AcademyPractice): String {
    val extra = if (x.uninterpretedSourceFields.isEmpty()) "emptyMap()" else
        x.uninterpretedSourceFields.entries.joinToString(", ", "mapOf(", ")") { "${q(it.key)} to ${q(it.value)}" }
    return "AcademyPractice(${q(x.id)}, ${trace(x.source)}, ${q(x.sourcePracticeId)}, ${x.sourceTopicLearningNumber}, " +
        "${qn(x.topicId)}, ${x.bankNumber}, ${x.level}, PracticeType.${x.type}, ${q(x.title)}, ${q(x.prompt)}, " +
        "${strings(x.options)}, ${answer(x.answer)}, ${q(x.explanation)}, ${q(x.commonError)}, ${qn(x.safetyNote)}, $extra)"
}

private fun workshop(x: AcademyLab): String {
    val w = WorkshopContentParser.parse(x)
    // Every visible character of the source workshop must end up in a typed field.
    fun squash(s: String) = s.replace(Regex("\\s+"), "")
    val source = x.safeRawHtml.replace(Regex("<[^>]+>"), "")
        .replace("&nbsp;", " ").replace("&amp;", "&").replace("&lt;", "<")
        .replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
    val typed = (listOf(w.title, w.description) + w.steps + w.acceptanceCriteria).joinToString("")
    require(squash(source) == squash(typed)) { "Workshop ${x.id} has text outside title/desc/steps/criteria" }
    return "WorkshopContent(${q(w.title)}, ${q(w.description)}, ${strings(w.steps)}, ${strings(w.acceptanceCriteria)})"
}

private fun lab(x: AcademyLab): String {
    val workshop = if (x.category == LabCategory.WORKSHOP) ", workshop = ${workshop(x)}" else ""
    val controls = list(x.controls, "            ") { c ->
        val options = list(c.options, "                ") { "LabOption(${qn(it.value)}, ${q(it.label)}, ${it.selected})" }
        "LabControl(${c.order}, ${q(c.tag)}, ${qn(c.htmlId)}, ${qn(c.label)}, ${qn(c.inputType)}, ${qn(c.defaultValue)}, $options)"
    }
    val scripts = list(x.scriptRefs, "            ") {
        "LabScriptRef(${it.scriptOrdinal}, ${qn(it.scriptHtmlId)}, ${q(it.sourceSha256)}, ${it.sourceBytes})"
    }
    return "AcademyLab(${q(x.id)}, ${trace(x.source)}, ${q(x.topicId)}, ${x.ordinalInTopic}, LabCategory.${x.category}, " +
        "${q(x.title)}, $controls, ${strings(x.dynamicMountIds)}, $scripts, safeRawHtml = \"\"$workshop)"
}

fun packName(chapter: Int, topicId: String) = "Chapter%02d%sPack".format(chapter, topicId.replaceFirstChar(Char::uppercase))

fun main(args: Array<String>) {
    val chapter = args[0].toInt()
    val outDir = File(args[1]).apply { mkdirs() }
    val bundle = args.drop(2).map { ContentFixtureReader.readBundle(File(it).readText()) }
        .reduce(ContentFixtureReader::mergeBundles)
    val group = bundle.chapterGroups.single { it.kind == GroupKind.CHAPTER && it.displayOrder == chapter }
    val topics = group.topicIds.map { id -> bundle.topics.single { it.id == id } }

    fun refs(blocks: List<ContentBlock>): List<String> = blocks.flatMap {
        when (it) {
            is PracticeBlock -> listOf(it.practiceId)
            is CalloutBlock -> refs(it.children)
            is ContainerBlock -> refs(it.children)
            else -> emptyList()
        }
    }
    // Every practice of the chapter gets exactly one owning pack.
    val owned = mutableMapOf<String, String>()
    topics.forEach { t ->
        refs(t.blocks).forEach { ref ->
            resolvePracticeReference(ref, bundle.practices)?.let { owned.putIfAbsent(it.id, t.id) }
        }
    }
    bundle.practices.forEach { p ->
        val owner = p.topicId?.takeIf { it in group.topicIds }
            ?: topics.firstOrNull { it.learningNumber == p.sourceTopicLearningNumber }?.id
        if (owner != null) owned.putIfAbsent(p.id, owner)
    }

    topics.forEach { t ->
        val quizzes = bundle.quizzes.filter { it.topicId == t.id }
        // Chapter 27 is a practice-bank index, not the owner of the 400 practice records.
        // Each record is owned by its source lesson pack; the bank topics keep only references.
        val practices = if (chapter == 27) emptyList() else bundle.practices.filter { owned[it.id] == t.id }
        val labs = bundle.labs.filter { it.topicId == t.id }
        val functions = StringBuilder()
        fun <T> functions(prefix: String, items: List<T>, type: String, emit: (T) -> String): String {
            items.forEachIndexed { i, item ->
                functions.append("\n    private fun $prefix$i(): $type =\n        ${emit(item)}\n")
            }
            return if (items.isEmpty()) "emptyList()" else items.indices.joinToString(", ", "listOf(", ")") { "$prefix$it()" }
        }
        val blocks = functions("block", t.blocks, "ContentBlock") { block(it, "        ") }
        val quizList = functions("quiz", quizzes, "AcademyQuiz", ::quiz)
        val practiceList = functions("practice", practices, "AcademyPractice", ::practice)
        val labList = functions("lab", labs, "AcademyLab", ::lab)
        val name = packName(chapter, t.id)
        File(outDir, "$name.kt").writeText(
            """
            |// Generated by tools/native-gen. Kotlin-owned lesson content: no runtime JSON or HTML.
            |package ir.cctvacademy.nativeapp.content
            |
            |object $name : NativeContentPack {
            |    override val id: String = ${q("chapter-%02d-%s".format(chapter, t.id))}
            |
            |    override val bundle: ContentBundle by lazy {
            |        ContentBundle(
            |            schemaVersion = ${bundle.schemaVersion},
            |            sourceHtmlSha256 = ${q(bundle.sourceHtmlSha256)},
            |            chapterGroups = listOf(
            |                ChapterGroup(${q(group.id)}, ${q(group.title)}, ${group.displayOrder}, GroupKind.${group.kind}, listOf(${q(t.id)}), ${trace(group.source)}),
            |            ),
            |            topics = listOf(
            |                AcademyTopic(
            |                    id = ${q(t.id)},
            |                    sourceHtmlId = ${q(t.sourceHtmlId)},
            |                    source = ${trace(t.source)},
            |                    chapterGroupId = ${q(t.chapterGroupId)},
            |                    displayLabel = ${q(t.displayLabel)},
            |                    learningNumber = ${t.learningNumber},
            |                    title = ${q(t.title)},
            |                    displayOrder = ${t.displayOrder},
            |                    blocks = $blocks,
            |                ),
            |            ),
            |            appendices = emptyList(),
            |            quizzes = $quizList,
            |            practices = $practiceList,
            |            labs = $labList,
            |            scenarios = emptyList(),
            |            internalReferences = emptyList(),
            |        )
            |    }
            |""".trimMargin() + functions + "}\n"
        )
        println("$name blocks=${t.blocks.size} quizzes=${quizzes.size} practices=${practices.size} labs=${labs.size}")
    }
    println("TOTAL topics=${topics.size} quizzes=${topics.sumOf { t -> bundle.quizzes.count { it.topicId == t.id } }} practices=${owned.size} of ${bundle.practices.size} in fixtures")
    println("ORDER " + topics.joinToString(",") { packName(chapter, it.id) })
}
