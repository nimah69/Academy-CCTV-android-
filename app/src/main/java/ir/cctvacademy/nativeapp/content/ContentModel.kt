package ir.cctvacademy.nativeapp.content

import java.security.MessageDigest

/** Stable, UI-independent content contract for the audited HTML source. */
data class SourceTrace(
    val sourceRef: String,
    val sourceHtmlId: String? = null,
    /** Hash of the exact source fragment before policy sanitization. */
    val rawHtmlSha256: String? = null,
    /** Sanitized snapshot: external src/href and inline event handlers are never retained. */
    val safeRawHtml: String? = null,
)

data class ChapterGroup(
    val id: String,
    val title: String,
    val displayOrder: Int,
    val kind: GroupKind,
    val topicIds: List<String>,
    val source: SourceTrace,
)

enum class GroupKind { CHAPTER, APPENDIX_NAVIGATION }

data class AcademyTopic(
    /** Native primary key; HTML topics currently retain their HTML id (for example t14). */
    val id: String,
    val sourceHtmlId: String,
    val source: SourceTrace,
    val chapterGroupId: String,
    val displayLabel: String,
    /** Independent educational number; never use this as a topic primary key. */
    val learningNumber: Int?,
    val title: String,
    val displayOrder: Int,
    val blocks: List<ContentBlock>,
)

data class AcademyAppendix(
    val id: String,
    val sourceHtmlId: String,
    val source: SourceTrace,
    val displayLabel: String,
    val title: String,
    val displayOrder: Int,
    val blocks: List<ContentBlock>,
    val ports: List<AcademyPort> = emptyList(),
    val references: List<AppendixReference> = emptyList(),
    val portCategories: Map<String, String> = emptyMap(),
    /** Appendix A: source `GLOSSARY` entries, in source order. Empty for other appendices. */
    val glossary: List<AcademyGlossaryTerm> = emptyList(),
    /** Source filter-button keys (excluding "all") mapped to their Persian labels, in source order. */
    val glossaryCategories: Map<String, String> = emptyMap(),
    /** Number of leading [blocks] shown before the interactive glossary; the rest follow it (source order). */
    val glossaryInsertIndex: Int = 0,
    val glossarySha256: String? = null,
)

data class AcademyGlossaryTerm(
    val en: String,
    val fa: String,
    val definition: String,
    val category: String,
)

data class AcademyPort(
    val port: String,
    val service: String,
    val description: String,
    val category: String,
    val protocol: String,
    val risk: String,
)

data class AppendixReference(
    val kind: String,
    val href: String,
    val label: String,
    val targetId: String? = null,
    val targetExists: Boolean = false,
)

fun filterAcademyPorts(
    ports: List<AcademyPort>,
    query: String,
    category: String?,
): List<AcademyPort> {
    val term = query.trim().lowercase()
    return ports.filter { port ->
        (category == null || port.category == category) &&
            (term.isBlank() || listOf(port.port, port.service, port.description, port.protocol, port.risk)
                .any { term in it.lowercase() })
    }
}

sealed interface ContentBlock {
    val id: String
    val order: Int
    /** Dot path preserves nested source order, e.g. 4.2.1. */
    val sourcePath: String
    val source: SourceTrace
}

data class HeadingBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val level: Int, val text: String,
    /** topic_title is rendered by the page title slot, preventing a duplicate heading. */
    val role: String,
) : ContentBlock

data class ParagraphBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val text: String,
) : ContentBlock

data class TextFragmentBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val text: String,
) : ContentBlock

data class RichTextSegment(val text: String, val isCode: Boolean)
data class RichTextBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val segments: List<RichTextSegment>,
) : ContentBlock


data class SourceMetadataBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val text: String,
) : ContentBlock

data class InlineCodeBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val code: String,
) : ContentBlock

data class ChecklistBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val text: String, val initiallyChecked: Boolean = false,
) : ContentBlock

data class TableBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val rows: List<List<TableCell>>,
) : ContentBlock

data class TableCell(val text: String, val header: Boolean, val columnSpan: Int = 1, val rowSpan: Int = 1)

data class CodeBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val code: String, val language: String? = null,
) : ContentBlock

data class FormulaBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val expression: String, val notation: String? = null,
) : ContentBlock

data class CalloutBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val style: CalloutStyle, val label: String?,
    val text: String, val children: List<ContentBlock> = emptyList(),
) : ContentBlock

enum class CalloutStyle { ALERT, TIP, TRAP, EXAMPLE, NOTE, SOURCE_TEXT, SECTION, DISCLOSURE, GENERIC }

data class ListBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val ordered: Boolean, val items: List<String>,
) : ContentBlock

data class QuizBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val quizId: String,
) : ContentBlock

data class PracticeBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val practiceId: String,
) : ContentBlock

data class LabBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val labId: String,
) : ContentBlock

data class ContainerBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val kind: String, val text: String,
    val children: List<ContentBlock>,
) : ContentBlock

data class OmittedBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val reason: String,
) : ContentBlock

data class UnknownHtmlBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val tag: String, val classes: List<String>,
    val text: String,
) : ContentBlock

data class AcademyQuiz(
    val id: String, val source: SourceTrace, val topicId: String,
    val ordinalInTopic: Int, val question: String, val options: List<String>,
    val correctOptionIndexes: List<Int>, val explanation: String,
)

/** Resolve a lesson reference against stable native, source, or source-fragment identity. */
fun resolvePracticeReference(practiceId: String, practices: List<AcademyPractice>): AcademyPractice? =
    practices.firstOrNull { it.id == practiceId || it.sourcePracticeId == practiceId || it.source.sourceRef == practiceId }

enum class PracticeType { SINGLE, MULTI, NUMERIC, ORDER, SPOT }
sealed interface PracticeAnswer {
    data class Single(val optionIndex: Int) : PracticeAnswer
    data class Multiple(val optionIndexes: List<Int>) : PracticeAnswer
    data class Numeric(val value: Double, val tolerance: Double, val unit: String?) : PracticeAnswer
    data class Ordered(val optionIndexes: List<Int>) : PracticeAnswer
    data class Spot(val zoneKey: String) : PracticeAnswer
}
data class AcademyPractice(
    val id: String, val source: SourceTrace, val sourcePracticeId: String,
    val sourceTopicLearningNumber: Int, val topicId: String?, val bankNumber: Int,
    val level: Int, val type: PracticeType, val title: String, val prompt: String,
    val options: List<String>, val answer: PracticeAnswer, val explanation: String,
    val commonError: String, val safetyNote: String?,
    /** Source-only fields not yet interpreted by a renderer stay losslessly traceable. */
    val uninterpretedSourceFields: Map<String, String> = emptyMap(),
)

enum class LabCategory { HTML_CONTROLS, JAVASCRIPT_GENERATED, WORKSHOP }
data class LabOption(val value: String?, val label: String, val selected: Boolean)
data class LabControl(
    val order: Int, val tag: String, val htmlId: String?, val label: String?,
    val inputType: String?, val defaultValue: String?, val options: List<LabOption> = emptyList(),
)
data class LabScriptRef(
    val scriptOrdinal: Int, val scriptHtmlId: String?, val sourceSha256: String, val sourceBytes: Int,
)
data class AcademyLab(
    val id: String, val source: SourceTrace, val topicId: String,
    val ordinalInTopic: Int, val category: LabCategory, val title: String,
    val controls: List<LabControl>, val dynamicMountIds: List<String> = emptyList(),
    val scriptRefs: List<LabScriptRef> = emptyList(), val safeRawHtml: String,
    /** Typed instructions of a workshop lab. Native packs set this and leave [safeRawHtml] empty. */
    val workshop: WorkshopContent? = null,
)

data class CaseScenario(
    val id: String, val source: SourceTrace, val appendixId: String,
    val displayOrder: Int, val title: String, val blocks: List<ContentBlock>,
)
data class InternalReference(
    val id: String, val sourceRef: String, val sourceTopicId: String?, val sourceSectionId: String?,
    val targetId: String, val label: String, val targetExists: Boolean,
)
data class ContentBundle(
    val schemaVersion: Int, val sourceHtmlSha256: String,
    val chapterGroups: List<ChapterGroup>, val topics: List<AcademyTopic>,
    val appendices: List<AcademyAppendix>, val quizzes: List<AcademyQuiz>,
    val practices: List<AcademyPractice>, val labs: List<AcademyLab>,
    val scenarios: List<CaseScenario>, val internalReferences: List<InternalReference>,
)

/** Deterministic identity for source elements that do not own an HTML id. */
private fun sha256Prefix16(value: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
    return digest.take(8).joinToString("") { "%02x".format(it.toInt() and 0xff) }
}

fun stableNativeId(kind: String, sourceRef: String): String {
    require(kind.isNotBlank() && sourceRef.isNotBlank())
    return "$kind:${sha256Prefix16(sourceRef)}"
}

/** Deterministic identity for a block without an explicit HTML id. */
fun stableBlockId(topicHtmlId: String, sourcePath: String, rawHtmlSha256: String): String {
    require(topicHtmlId.isNotBlank() && sourcePath.isNotBlank() && rawHtmlSha256.matches(Regex("[a-f0-9]{64}")))
    return "block:$topicHtmlId:${sha256Prefix16("$sourcePath|$rawHtmlSha256")}"
}

/**
 * Mirrors the source glossary filter: category "all" (null) or exact match, and a trimmed, lower-cased
 * substring query over `en + " " + fa + " " + def`. Source order is preserved.
 */
fun filterAcademyGlossary(
    terms: List<AcademyGlossaryTerm>,
    query: String,
    category: String?,
): List<AcademyGlossaryTerm> {
    val term = query.trim().lowercase()
    return terms.filter { entry ->
        (category == null || entry.category == category) &&
            (term.isEmpty() || term in "${entry.en} ${entry.fa} ${entry.definition}".lowercase())
    }
}
