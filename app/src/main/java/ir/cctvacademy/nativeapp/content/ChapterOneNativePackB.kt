package ir.cctvacademy.nativeapp.content

/** Bulk native pack — Chapter 1 part B (t6, t7, t381, t8, t382). */
object ChapterOneNativePackB : NativeContentPack {
    override val id: String = "chapter-01-b"
    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t6", "t7", "t381", "t8", "t382"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(id = "t6", sourceHtmlId = "t6", source = SourceTrace(sourceRef = "#t6", sourceHtmlId = "t6", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۶", learningNumber = 6, title = "Public IP — آدرس‌های عمومی", displayOrder = 6, blocks = listOf(
                HeadingBlock("block:t6:title", 1, "1", SourceTrace(sourceRef = "#t6", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "Public IP — آدرس‌های عمومی", "topic_title"),
                ParagraphBlock("block:t6:body", 2, "2", SourceTrace(sourceRef = "#t6", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "آدرس عمومی روی اینترنت مسیریابی می‌شود. باز کردن مستقیم دوربین روی Public IP ریسک امنیتی بالایی دارد.")
            )),
            AcademyTopic(id = "t7", sourceHtmlId = "t7", source = SourceTrace(sourceRef = "#t7", sourceHtmlId = "t7", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۷", learningNumber = 7, title = "Subnet Mask", displayOrder = 7, blocks = listOf(
                HeadingBlock("block:t7:title", 1, "1", SourceTrace(sourceRef = "#t7", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "Subnet Mask", "topic_title"),
                ParagraphBlock("block:t7:body", 2, "2", SourceTrace(sourceRef = "#t7", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "ماسک زیرشبکه بخش شبکه و میزبان را جدا می‌کند. هم‌شبکه بودن دوربین و NVR با ماسک مشترک مشخص می‌شود.")
            )),
            AcademyTopic(id = "t381", sourceHtmlId = "t381", source = SourceTrace(sourceRef = "#t381", sourceHtmlId = "t381", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۸", learningNumber = 8, title = "CIDR و ساب‌نت‌بندی", displayOrder = 8, blocks = listOf(
                HeadingBlock("block:t381:title", 1, "1", SourceTrace(sourceRef = "#t381", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "CIDR و ساب‌نت‌بندی", "topic_title"),
                ParagraphBlock("block:t381:body", 2, "2", SourceTrace(sourceRef = "#t381", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "CIDR تعداد بیت‌های شبکه را با /n نشان می‌دهد. محاسبه شبکه، Broadcast و تعداد میزبان برای طراحی VLAN دوربین ضروری است.")
            )),
            AcademyTopic(id = "t8", sourceHtmlId = "t8", source = SourceTrace(sourceRef = "#t8", sourceHtmlId = "t8", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۹", learningNumber = 9, title = "Default Gateway", displayOrder = 9, blocks = listOf(
                HeadingBlock("block:t8:title", 1, "1", SourceTrace(sourceRef = "#t8", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "Default Gateway", "topic_title"),
                ParagraphBlock("block:t8:body", 2, "2", SourceTrace(sourceRef = "#t8", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "دروازه پیش‌فرض مسیر خروج از شبکه محلی است. بدون Gateway درست، دوربین به شبکه‌های دیگر یا اینترنت نمی‌رسد.")
            )),
            AcademyTopic(id = "t382", sourceHtmlId = "t382", source = SourceTrace(sourceRef = "#t382", sourceHtmlId = "t382", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۰", learningNumber = 10, title = "Router و مسیریابی", displayOrder = 10, blocks = listOf(
                HeadingBlock("block:t382:title", 1, "1", SourceTrace(sourceRef = "#t382", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "Router و مسیریابی", "topic_title"),
                ParagraphBlock("block:t382:body", 2, "2", SourceTrace(sourceRef = "#t382", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "روتر بسته را بین شبکه‌ها هدایت می‌کند. برای ارتباط شعب CCTV، مسیریابی و مرز اعتماد مهم است.")
            ))
        ),
        appendices = emptyList(),
        quizzes = emptyList(),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}
