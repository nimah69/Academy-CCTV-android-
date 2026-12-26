package ir.cctvacademy.nativeapp.content

/** The source links a lesson by its printed number, "موضوع N", which differs from its html id. */
private val lessonLabel = Regex("موضوع [۰-۹]+")

/** Positions of the linkable lesson labels inside one piece of text. */
fun relatedLessonLinks(text: String, labels: Set<String>): List<IntRange> =
    lessonLabel.findAll(text).filter { it.value in labels }.map { it.range }.toList()

/** "موضوع N" -> topic id, taken from each topic's source display label. */
fun lessonNumberIndex(topics: List<AcademyTopic>): Map<String, String> = buildMap {
    topics.forEach { topic -> lessonLabel.find(topic.displayLabel)?.let { put(it.value, topic.id) } }
}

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
