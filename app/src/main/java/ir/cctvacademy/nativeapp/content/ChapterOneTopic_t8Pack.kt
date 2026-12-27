package ir.cctvacademy.nativeapp.content

/**
 * FULL native content for t8: Default Gateway.
 * Generated from audited source-index. No runtime JSON/HTML dependency.
 */
object ChapterOneTopic_t8Pack : NativeContentPack {
    override val id: String = "chapter-01-t8"

    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t8"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(
                id = "t8",
                sourceHtmlId = "t8",
                source = SourceTrace(sourceRef = "#t8", sourceHtmlId = "t8", rawHtmlSha256 = null, safeRawHtml = null),
                chapterGroupId = "group:nav-01",
                displayLabel = "فصل ۱ · موضوع ۹",
                learningNumber = 9,
                title = "Default Gateway",
                displayOrder = 9,
                blocks = listOf(
                    TextFragmentBlock("block:t8:meta", 1, "1", SourceTrace(sourceRef = "#t8 1", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "فصل ۱ · موضوع ۹"),
                    HeadingBlock("block:t8:title", 2, "4", SourceTrace(sourceRef = "#t8 4", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "Default Gateway", "section_heading"),
                    CalloutBlock("block:t8:pdf", 3, "6", SourceTrace(sourceRef = "#t8 6", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "متن کامل PDF", "Default Gateway آدرس مسیریاب محلی است که بسته را برای مقصد خارج از شبکه محلی ارسال می‌کند. بدون Gateway درست، دوربین به شبکه‌های دیگر یا اینترنت دسترسی ندارد.", emptyList()),
                    CalloutBlock("block:t8:why", 4, "8", SourceTrace(sourceRef = "#t8 8", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "چرا مهم است", "دروازه پیش‌فرض مسیر خروج از شبکه محلی است. تنظیم اشتباه Gateway یکی از دلایل رایج قطع ارتباط دوربین با NVR در VLAN دیگر است.", emptyList()),
                    CalloutBlock("block:t8:sec", 5, "10", SourceTrace(sourceRef = "#t8 10", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.SECTION, "تحلیل امنیتی", "دارایی: مسیر خروج شبکه CCTV.\nتهدید: Gateway جعلی یا اشتباه.\nکنترل: مستندسازی Gateway، جداسازی VLAN، ACL.", emptyList()),
                    QuizBlock("block:t8:q1", 6, "12", SourceTrace(sourceRef = "#t8 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "quiz:t8-1")
                )
            )
        ),
        appendices = emptyList(),
        quizzes = listOf(
            AcademyQuiz(
                id = "quiz:t8-1",
                source = SourceTrace(sourceRef = "#t8 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t8",
                ordinalInTopic = 1,
                question = "Default Gateway چه نقشی دارد؟",
                options = listOf("تبدیل نام به IP", "مسیر پیش‌فرض خروج از شبکه محلی", "آدرس MAC سوئیچ", "ماسک زیرشبکه"),
                correctOptionIndexes = listOf(1),
                explanation = "Gateway مسیر پیش‌فرض برای ترافیک خارج از شبکه محلی است."
            )
        ),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}
