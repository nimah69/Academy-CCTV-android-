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

/** [linkHref] is the raw source anchor (for example "#t18"); resolution to a target happens at render time. */
data class RichTextSegment(val text: String, val isCode: Boolean, val linkHref: String? = null)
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

data class DiagramBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val svgMarkup: String, val accessibilityLabel: String?,
    val caption: String?, val animated: Boolean = false,
) : ContentBlock

data class ImagePlaceholderBlock(
    override val id: String, override val order: Int, override val sourcePath: String,
    override val source: SourceTrace, val altText: String?, val caption: String?,
    val assetState: String = "awaiting_local_asset",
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

data class SpotZone(val key: String, val label: String?, val sourceOrder: Int)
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
    val practices: List<PracticeEntry>, val labs: List<AcademyLab>,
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

/** A source practice-bank item rendered by the generic practice screen; [item] feeds the existing PracticeCard. */
data class PracticeEntry(
    val item: ir.cctvacademy.nativeapp.domain.PracticeItem,
    val source: SourceTrace,
    val sourceTopicHtmlId: String?,
    val bank: Int,
    val level: Int,
    /** Interactive hotspot keys of a spot practice, in source order (from the kept static SVG). */
    val spotZones: List<SpotZone> = emptyList(),
    /** Source-only fields not interpreted by a renderer stay losslessly traceable (for example `ga`). */
    val uninterpretedSourceFields: Map<String, String> = emptyMap(),
)
