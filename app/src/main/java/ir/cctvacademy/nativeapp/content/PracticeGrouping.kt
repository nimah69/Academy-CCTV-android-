package ir.cctvacademy.nativeapp.content

/** Groups practices by the chapter of their source topic, keeping source order inside and between chapters. */
fun groupPracticesByChapter(
    practices: List<AcademyPractice>,
    index: SourceNavigationIndex?,
): List<Pair<Int?, List<AcademyPractice>>> {
    val chapterOf = { p: AcademyPractice -> p.sourceTopicHtmlId?.let { index?.topics?.get(it)?.chapter } }
    val order = practices.map(chapterOf).distinct().sortedWith(nullsLast<Int>())
    return order.map { ch -> ch to practices.filter { chapterOf(it) == ch } }
}
