package ir.cctvacademy.nativeapp.domain

import ir.cctvacademy.nativeapp.content.*

/** A jump target inside a lesson; [blockIndex] points into the lesson's top-level blocks. */
data class LessonSection(val label: String, val blockIndex: Int)

/** A short note taken verbatim from the lesson, shown before the full text. */
data class KeyNote(val label: String, val text: String, val blockIndex: Int)

private const val SHORT_NOTE = 220
private val sentenceEnd = Regex("[.!؟](?=\\s|$)|\\n")

/** Sections named after the lesson's own headings and labelled boxes, in source order. */
fun lessonSections(blocks: List<ContentBlock>, title: String): List<LessonSection> {
    val sections = mutableListOf<LessonSection>()
    blocks.forEachIndexed { index, block ->
        val label = when (block) {
            is HeadingBlock -> block.text.takeUnless { block.role == "topic_title" || it.trim() == title.trim() }
            is CalloutBlock -> block.label
            is LabBlock -> "آزمایشگاه"
            is QuizBlock -> "آزمون"
            is PracticeBlock -> "تمرین"
            else -> null
        }?.trim()
        if (!label.isNullOrEmpty() && sections.none { it.label == label }) sections += LessonSection(label, index)
    }
    return sections
}

/**
 * A "تعریف:" paragraph if the lesson has one, otherwise its "چرا مهم است" box. Nothing is rewritten:
 * long text is cut only at the end of its first sentence.
 */
fun lessonKeyNote(blocks: List<ContentBlock>): KeyNote? {
    blocks.forEachIndexed { index, block ->
        val definition = definitionIn(block)
        if (definition != null) return KeyNote("تعریف", firstSentence(definition), index)
    }
    blocks.forEachIndexed { index, block ->
        if (block is CalloutBlock && block.label?.trim() == "چرا مهم است" && block.text.isNotBlank()) {
            return KeyNote("چرا مهم است", firstSentence(block.text), index)
        }
    }
    return null
}

private fun definitionIn(block: ContentBlock): String? = when (block) {
    is ParagraphBlock -> block.text.trim().takeIf { it.startsWith("تعریف:") }?.removePrefix("تعریف:")?.trim()?.takeIf { it.isNotEmpty() }
    is CalloutBlock -> block.children.firstNotNullOfOrNull(::definitionIn)
    is ContainerBlock -> block.children.firstNotNullOfOrNull(::definitionIn)
    else -> null
}

internal fun firstSentence(text: String): String {
    val clean = text.trim()
    if (clean.length <= SHORT_NOTE) return clean
    val end = sentenceEnd.find(clean) ?: return clean
    return clean.substring(0, end.range.last + 1).trim()
}
