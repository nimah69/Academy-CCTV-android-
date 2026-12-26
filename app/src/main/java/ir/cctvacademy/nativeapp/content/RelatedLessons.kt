package ir.cctvacademy.nativeapp.content

/** Source paragraphs that carry their own lesson links, e.g. under each appendix scenario. */
private const val RELATED_LESSONS_PREFIX = "درس‌های مرتبط"
private val lessonLabel = Regex("موضوع [۰-۹]+")

/** Positions of the linkable lesson labels inside one related-lessons paragraph. */
fun relatedLessonLinks(text: String, labels: Set<String>): List<IntRange> =
    if (!text.startsWith(RELATED_LESSONS_PREFIX)) emptyList()
    else lessonLabel.findAll(text).filter { it.value in labels }.map { it.range }.toList()

/** Every label that is shown as a link somewhere inside [blocks]. */
fun inlineLessonLabels(blocks: List<ContentBlock>, labels: Set<String>): Set<String> = buildSet {
    blocks.forEach { block ->
        when (block) {
            is ParagraphBlock -> relatedLessonLinks(block.text, labels).forEach { add(block.text.substring(it)) }
            is ContainerBlock -> addAll(inlineLessonLabels(block.children, labels))
            is CalloutBlock -> addAll(inlineLessonLabels(block.children, labels))
            else -> Unit
        }
    }
}
