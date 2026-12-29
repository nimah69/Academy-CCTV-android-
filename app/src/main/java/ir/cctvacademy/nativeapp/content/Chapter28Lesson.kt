package ir.cctvacademy.nativeapp.content

internal class Q28(val question: String, val options: List<String>, val answer: Int, val why: String)

internal class P28(
    val title: String, val prompt: String, val answer: PracticeAnswer, val why: String, val error: String,
    val options: List<String> = emptyList(), val safety: String? = null,
)

internal class Lesson28(val bundle: ContentBundle)

/** Fault-driven chapter 28 lesson: read the system, work the practices, confirm the fix. */
internal fun chapter28Lesson(
    n: Int, title: String, fault: String, concept: String, readoutTitle: String, readout: String,
    tools: List<String>, steps: List<String>, practices: List<P28>, pass: String, trap: String,
    quiz: Q28, checks: List<String>,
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

    callout(CalloutStyle.EXAMPLE, "خرابی یا درخواست واقعی", fault)
    callout(CalloutStyle.TIP, "آموزش برای مبتدی", concept)
    heading(readoutTitle)
    add { i, o, p, s -> CodeBlock(i, o, p, s, readout) }
    heading("ابزار")
    list(false, tools)
    heading("کار روی سامانه")
    list(true, steps)
    heading("تمرین عملی")
    practices.indices.forEach { index -> add { i, o, p, s -> PracticeBlock(i, o, p, s, "practice:p28-$n-${index + 1}") } }
    callout(CalloutStyle.NOTE, "تأیید رفع", pass)
    callout(CalloutStyle.TRAP, "دام رایج", trap)
    heading("آزمون")
    add { i, o, p, s -> QuizBlock(i, o, p, s, "quiz:$id:1") }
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
        quizzes = listOf(AcademyQuiz("quiz:$id:1", SourceTrace("#lesson-$n/quiz/1", null, null), id, 1,
            quiz.question, quiz.options, listOf(quiz.answer), "پاسخ صحیح: گزینه ${letters[quiz.answer]}. ${quiz.why}")),
        practices = practices.mapIndexed { index, p ->
            val key = "p28-$n-${index + 1}"
            val type = when (p.answer) {
                is PracticeAnswer.Single -> PracticeType.SINGLE
                is PracticeAnswer.Multiple -> PracticeType.MULTI
                is PracticeAnswer.Numeric -> PracticeType.NUMERIC
                is PracticeAnswer.Ordered -> PracticeType.ORDER
                is PracticeAnswer.Spot -> PracticeType.SPOT
            }
            AcademyPractice("practice:$key", SourceTrace("practice-bank:5/items/$key", null, null), key, n, id, 5, 2,
                type, p.title, p.prompt, p.options, p.answer, p.why, p.error, p.safety)
        },
        labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
    )
}
