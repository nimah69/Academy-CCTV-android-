package ir.cctvacademy.nativeapp.content

internal class Q28(val question: String, val options: List<String>, val answer: Int, val why: String)

/** Shared layout of the rewritten chapter 28 lessons. */
internal fun chapter28Lesson(
    n: Int, title: String, beginner: String, why: String, tools: List<String>, steps: List<String>,
    pass: String, scenario: String, trouble: List<String>, trap: String, exam: String,
    quizzes: List<Q28>, checks: List<String>,
): ContentBundle {
    val id = "t${383 + n}"
    val project = "project:CCTV_Chapter_37_Lessons.html"
    val blocks = mutableListOf<ContentBlock>()
    var order = 0
    fun add(make: (String, Int, String, SourceTrace) -> ContentBlock) {
        order++
        blocks += make("block:$id:$order", order, "$order", SourceTrace("#lesson-$n/body/$order", null, null))
    }
    fun heading(text: String) = add { i, o, p, s -> HeadingBlock(i, o, p, s, 3, text, "section_heading") }
    fun callout(style: CalloutStyle, label: String, text: String) = add { i, o, p, s -> CalloutBlock(i, o, p, s, style, label, text) }
    fun list(ordered: Boolean, items: List<String>) = add { i, o, p, s -> ListBlock(i, o, p, s, ordered, items) }

    callout(CalloutStyle.TIP, "آموزش برای مبتدی", beginner)
    callout(CalloutStyle.NOTE, "چرا مهم است", why)
    heading("ابزار و پیش‌نیاز")
    list(false, tools)
    heading("اجرا در سایت، گام‌به‌گام")
    list(true, steps)
    callout(CalloutStyle.NOTE, "معیار قبولی", pass)
    callout(CalloutStyle.EXAMPLE, "سناریوی واقعی", scenario)
    heading("عیب‌یابی: علامت ← علت ← اقدام")
    list(false, trouble)
    callout(CalloutStyle.TRAP, "دام رایج", trap)
    callout(CalloutStyle.NOTE, "نکته‌ی آزمون", exam)
    heading("آزمون سناریومحور")
    quizzes.indices.forEach { index -> add { i, o, p, s -> QuizBlock(i, o, p, s, "quiz:$id:${index + 1}") } }
    heading("چک‌لیست میدانی")
    checks.forEach { check -> add { i, o, p, s -> ChecklistBlock(i, o, p, s, check) } }

    val letters = listOf("الف", "ب", "ج", "د")
    return ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf(id), SourceTrace(project, null, null))),
        topics = listOf(AcademyTopic(
            id = id, sourceHtmlId = "lesson-$n", source = SourceTrace("$project#lesson-$n", "lesson-$n", null),
            chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع $n", learningNumber = n,
            title = title, displayOrder = n, blocks = blocks,
        )),
        appendices = emptyList(),
        quizzes = quizzes.mapIndexed { index, q ->
            AcademyQuiz("quiz:$id:${index + 1}", SourceTrace("#lesson-$n/quiz/${index + 1}", null, null), id, index + 1,
                q.question, q.options, listOf(q.answer), "پاسخ صحیح: گزینه ${letters[q.answer]}. ${q.why}")
        },
        practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
    )
}
