package ir.cctvacademy.nativeapp.content

/** Bulk native pack — Chapter 1 part C (t9, t11, t12, t137, t138). */
object ChapterOneNativePackC : NativeContentPack {
    override val id: String = "chapter-01-c"
    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t9", "t11", "t12", "t137", "t138"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(id = "t9", sourceHtmlId = "t9", source = SourceTrace(sourceRef = "#t9", sourceHtmlId = "t9", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۱", learningNumber = 11, title = "DNS", displayOrder = 11, blocks = listOf(
                HeadingBlock("block:t9:title", 1, "1", SourceTrace(sourceRef = "#t9", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "DNS", "topic_title"),
                ParagraphBlock("block:t9:body", 2, "2", SourceTrace(sourceRef = "#t9", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "DNS نام را به IP تبدیل می‌کند. در CCTV برای دسترسی به VMS ابری یا به‌روزرسانی firmware اهمیت دارد.")
            )),
            AcademyTopic(id = "t11", sourceHtmlId = "t11", source = SourceTrace(sourceRef = "#t11", sourceHtmlId = "t11", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۲", learningNumber = 12, title = "DHCP", displayOrder = 12, blocks = listOf(
                HeadingBlock("block:t11:title", 1, "1", SourceTrace(sourceRef = "#t11", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "DHCP", "topic_title"),
                ParagraphBlock("block:t11:body", 2, "2", SourceTrace(sourceRef = "#t11", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "DHCP آدرس را خودکار می‌دهد. برای دوربین‌های ثابت معمولاً IP ثابت یا رزرو DHCP ترجیح داده می‌شود.")
            )),
            AcademyTopic(id = "t12", sourceHtmlId = "t12", source = SourceTrace(sourceRef = "#t12", sourceHtmlId = "t12", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۳", learningNumber = 13, title = "IP ثابت برای دوربین یا DHCP؟", displayOrder = 13, blocks = listOf(
                HeadingBlock("block:t12:title", 1, "1", SourceTrace(sourceRef = "#t12", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "IP ثابت برای دوربین یا DHCP؟", "topic_title"),
                ParagraphBlock("block:t12:body", 2, "2", SourceTrace(sourceRef = "#t12", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "IP ثابت برای دوربین و NVR پایداری بیشتری دارد؛ DHCP رزروشده جایگزین قابل‌قبول است.")
            )),
            AcademyTopic(id = "t137", sourceHtmlId = "t137", source = SourceTrace(sourceRef = "#t137", sourceHtmlId = "t137", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۴", learningNumber = 14, title = "IP Conflict", displayOrder = 14, blocks = listOf(
                HeadingBlock("block:t137:title", 1, "1", SourceTrace(sourceRef = "#t137", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "IP Conflict", "topic_title"),
                ParagraphBlock("block:t137:body", 2, "2", SourceTrace(sourceRef = "#t137", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "دو دستگاه با یک IP باعث قطع یا ناپایداری می‌شوند. فهرست دارایی و رزرو DHCP از تداخل جلوگیری می‌کند.")
            )),
            AcademyTopic(id = "t138", sourceHtmlId = "t138", source = SourceTrace(sourceRef = "#t138", sourceHtmlId = "t138", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۵", learningNumber = 15, title = "چگونه IP Conflict را تشخیص می‌دهیم؟", displayOrder = 15, blocks = listOf(
                HeadingBlock("block:t138:title", 1, "1", SourceTrace(sourceRef = "#t138", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "چگونه IP Conflict را تشخیص می‌دهیم؟", "topic_title"),
                ParagraphBlock("block:t138:body", 2, "2", SourceTrace(sourceRef = "#t138", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "با arp -a و مقایسه MAC، یا پیام سیستم‌عامل، تداخل IP را تشخیص بده.")
            ))
        ),
        appendices = emptyList(), quizzes = emptyList(), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList()
    )
}
