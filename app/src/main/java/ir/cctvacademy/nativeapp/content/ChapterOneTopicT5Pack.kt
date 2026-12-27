package ir.cctvacademy.nativeapp.content

/**
 * Kotlin-owned native content for Chapter 1 topic t5 (Private IP).
 * Converted from audited source; no runtime JSON/HTML dependency.
 */
object ChapterOneTopicT5Pack : NativeContentPack {
    override val id: String = "chapter-01-topic-t5"

    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t5"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(
                id = "t5",
                sourceHtmlId = "t5",
                source = SourceTrace(sourceRef = "#t5", sourceHtmlId = "t5", rawHtmlSha256 = null, safeRawHtml = null),
                chapterGroupId = "group:nav-01",
                displayLabel = "فصل ۱ · موضوع ۵",
                learningNumber = 5,
                title = "Private IP — آدرس‌های خصوصی",
                displayOrder = 5,
                blocks = listOf(
                    TextFragmentBlock("block:t5:meta", 1, "1", SourceTrace(sourceRef = "#t5 1", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "فصل ۱ · موضوع ۵"),
                    HeadingBlock("block:t5:title", 2, "4", SourceTrace(sourceRef = "#t5 4", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "Private IP — آدرس‌های خصوصی", "section_heading"),
                    OmittedBlock("block:t5:fig", 3, "5", SourceTrace(sourceRef = "#t5 5", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "visual_asset_requires_native_asset_pipeline:figure"),
                    CalloutBlock("block:t5:pdf", 4, "6", SourceTrace(sourceRef = "#t5 6", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "متن کامل PDF تکمیلی — سؤال ۲", "آدرس‌های خصوصی رایج:\n10.0.0.0 تا 10.255.255.255\n172.16.0.0 تا 172.31.255.255\n192.168.0.0 تا 192.168.255.255\nاین آدرس‌ها روی اینترنت عمومی مسیریابی نمی‌شوند و برای شبکه‌های داخلی به کار می‌روند.", emptyList()),
                    CalloutBlock("block:t5:why", 5, "8", SourceTrace(sourceRef = "#t5 8", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "چرا مهم است", "در بیشتر شبکه‌های CCTV سازمانی، دوربین‌ها آدرس خصوصی می‌گیرند و از طریق NAT یا مسیر کنترل‌شده به بیرون می‌رسند؛ باز کردن مستقیم دوربین روی Public IP ریسک امنیتی بالایی دارد.", emptyList()),
                    CalloutBlock("block:t5:table", 6, "10", SourceTrace(sourceRef = "#t5 10", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "جدول سه محدوده", "10.0.0.0/8 — بلوک بزرگ\n172.16.0.0/12 — محدوده میانی\n192.168.0.0/16 — رایج‌ترین در پروژه‌های کوچک و متوسط", emptyList()),
                    CalloutBlock("block:t5:sec", 7, "12", SourceTrace(sourceRef = "#t5 12", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.SECTION, "تحلیل امنیتی اختصاصی این موضوع", "دارایی: تفکیک شبکهٔ داخلی از اینترنت.\nتهدید: Port Forward مستقیم به دوربین.\nکنترل: استفاده از Private IP + VPN یا Jump Host برای دسترسی راه دور.", emptyList()),
                    QuizBlock("block:t5:q1", 8, "14", SourceTrace(sourceRef = "#t5 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "quiz:t5-1"),
                    CalloutBlock("block:t5:extra", 9, "16", SourceTrace(sourceRef = "#t5 16", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "تکمیلی — محدوده‌های Private و طراحی آدرس‌دهی", "برای شعبه‌های مختلف از بازه‌های غیرهم‌پوشان استفاده کن تا مسیریابی و VPN دچار تداخل نشود.", emptyList()),
                    PracticeBlock("block:t5:p1", 10, "18", SourceTrace(sourceRef = "practice-bank:1/items/p5-2", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "practice:p5-2")
                )
            )
        ),
        appendices = emptyList(),
        quizzes = listOf(
            AcademyQuiz(
                id = "quiz:t5-1",
                source = SourceTrace(sourceRef = "#t5 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t5",
                ordinalInTopic = 1,
                question = "کدام آدرس Private است؟",
                options = listOf("8.8.8.8", "192.168.10.20", "1.1.1.1", "208.67.222.222"),
                correctOptionIndexes = listOf(1),
                explanation = "192.168.10.20 در بازه 192.168.0.0/16 قرار دارد و Private است؛ بقیه آدرس‌های عمومی شناخته‌شده‌اند."
            )
        ),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}
