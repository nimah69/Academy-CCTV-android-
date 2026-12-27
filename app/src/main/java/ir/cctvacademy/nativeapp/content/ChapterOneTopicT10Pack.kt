package ir.cctvacademy.nativeapp.content

/**
 * Kotlin-owned native content for Chapter 1 topic t10 (MAC Address).
 * Converted from audited source; no runtime JSON/HTML dependency.
 */
object ChapterOneTopicT10Pack : NativeContentPack {
    override val id: String = "chapter-01-topic-t10"

    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t10"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(
                id = "t10",
                sourceHtmlId = "t10",
                source = SourceTrace(sourceRef = "#t10", sourceHtmlId = "t10", rawHtmlSha256 = null, safeRawHtml = null),
                chapterGroupId = "group:nav-01",
                displayLabel = "فصل ۱ · موضوع ۴",
                learningNumber = 4,
                title = "MAC Address و تفاوت با IP",
                displayOrder = 4,
                blocks = listOf(
                    TextFragmentBlock("block:t10:meta", 1, "1", SourceTrace(sourceRef = "#t10 1", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "فصل ۱ · موضوع ۴"),
                    HeadingBlock("block:t10:title", 2, "4", SourceTrace(sourceRef = "#t10 4", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "MAC Address و تفاوت با IP", "section_heading"),
                    CalloutBlock("block:t10:pdf", 3, "6", SourceTrace(sourceRef = "#t10 6", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "متن کامل PDF — بخش اول، سؤال ۱۱ و ۱۲", "MAC Address یک شناسه مربوط به رابط شبکه در لایه پیوند داده است. IP آدرس منطقی در لایه شبکه است. سوئیچ با MAC کار می‌کند؛ مسیریابی و دسترسی بین شبکه‌ها با IP.", emptyList()),
                    CalloutBlock("block:t10:why", 4, "8", SourceTrace(sourceRef = "#t10 8", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "چرا مهم است", "MAC شناسهٔ رابط شبکه در لایهٔ Data Link است و IP آدرس منطقی. برای عیب‌یابی دوربین باید هر دو را بشناسی: سوئیچ با MAC، مسیریاب با IP.", emptyList()),
                    OmittedBlock("block:t10:fig", 5, "9", SourceTrace(sourceRef = "#t10 9", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "visual_asset_requires_native_asset_pipeline:figure"),
                    CalloutBlock("block:t10:extra", 6, "11", SourceTrace(sourceRef = "#t10 11", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "تکمیلی — MAC همیشه ثابت نیست", "MAC معمولاً شناسه لایه پیوند است؛ در برخی تجهیزات می‌تواند به‌صورت نرم‌افزاری تغییر کند. برای فهرست دارایی، MAC و IP را با هم ثبت کن.", emptyList()),
                    CalloutBlock("block:t10:sec", 7, "13", SourceTrace(sourceRef = "#t10 13", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.SECTION, "تحلیل امنیتی اختصاصی این موضوع", "دارایی: هویت لایهٔ ۲ دستگاه‌ها و جدول MAC.\nتهدید: جعل MAC، استراق‌سمع در شبکه مشترک.\nکنترل: Port Security در سوئیچ، VLAN اختصاصی CCTV.", emptyList()),
                    QuizBlock("block:t10:q1", 8, "14", SourceTrace(sourceRef = "#t10 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "quiz:t10-1"),
                    CalloutBlock("block:t10:scenario", 9, "16", SourceTrace(sourceRef = "#t10 16", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "سناریوی آموزشی", "دو دستگاه یک IP گرفته‌اند. در ویندوز با arp -a جدول IP-to-MAC را ببین؛ MAC متفاوت یعنی تداخل IP از دو دستگاه واقعی است.", emptyList())
                )
            )
        ),
        appendices = emptyList(),
        quizzes = listOf(
            AcademyQuiz(
                id = "quiz:t10-1",
                source = SourceTrace(sourceRef = "#t10 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t10",
                ordinalInTopic = 1,
                question = "کدام شناسه برای تحویل فریم در شبکه محلی و لایه پیوند داده به کار می‌رود؟",
                options = listOf("Default Gateway", "DNS", "MAC Address", "Subnet Mask"),
                correctOptionIndexes = listOf(2),
                explanation = "در لایه پیوند داده، تحویل فریم روی شبکه محلی با آدرس MAC انجام می‌شود؛ Gateway و DNS و Subnet Mask مفاهیم لایه بالاتر یا پیکربندی منطقی‌اند."
            )
        ),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}
