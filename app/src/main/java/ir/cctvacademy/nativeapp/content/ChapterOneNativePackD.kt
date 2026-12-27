package ir.cctvacademy.nativeapp.content

/** Bulk native pack — Chapter 1 part D (t13, t14, t15, t4). */
object ChapterOneNativePackD : NativeContentPack {
    override val id: String = "chapter-01-d"
    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t13", "t14", "t15", "t4"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(id = "t13", sourceHtmlId = "t13", source = SourceTrace(sourceRef = "#t13", sourceHtmlId = "t13", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۶", learningNumber = 16, title = "ARP", displayOrder = 16, blocks = listOf(
                HeadingBlock("block:t13:title", 1, "1", SourceTrace(sourceRef = "#t13", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "ARP", "topic_title"),
                ParagraphBlock("block:t13:body", 2, "2", SourceTrace(sourceRef = "#t13", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "ARP آدرس IP را به MAC در شبکه محلی نگاشت می‌کند و برای عیب‌یابی لایه ۲ ضروری است.")
            )),
            AcademyTopic(id = "t14", sourceHtmlId = "t14", source = SourceTrace(sourceRef = "#t14", sourceHtmlId = "t14", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۷", learningNumber = 17, title = "Ping", displayOrder = 17, blocks = listOf(
                HeadingBlock("block:t14:title", 1, "1", SourceTrace(sourceRef = "#t14", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "Ping", "topic_title"),
                ParagraphBlock("block:t14:body", 2, "2", SourceTrace(sourceRef = "#t14", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "Ping دسترس‌پذیری لایه ۳ را با ICMP می‌سنجد؛ موفقیت آن لزوماً به معنی تصویر سالم در NVR نیست.")
            )),
            AcademyTopic(id = "t15", sourceHtmlId = "t15", source = SourceTrace(sourceRef = "#t15", sourceHtmlId = "t15", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۸", learningNumber = 18, title = "عیب‌یابی: Ping موفق، ولی تصویر در NVR نیست", displayOrder = 18, blocks = listOf(
                HeadingBlock("block:t15:title", 1, "1", SourceTrace(sourceRef = "#t15", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "عیب‌یابی: Ping موفق، ولی تصویر در NVR نیست", "topic_title"),
                ParagraphBlock("block:t15:body", 2, "2", SourceTrace(sourceRef = "#t15", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "علل رایج: پورت/پروتکل اشتباه، فایروال، رمز، codec، مسیر RTSP، یا مشکل لایه کاربرد با وجود پاسخ ICMP.")
            )),
            AcademyTopic(id = "t4", sourceHtmlId = "t4", source = SourceTrace(sourceRef = "#t4", sourceHtmlId = "t4", rawHtmlSha256 = null, safeRawHtml = null), chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱۹", learningNumber = 19, title = "IPv6", displayOrder = 19, blocks = listOf(
                HeadingBlock("block:t4:title", 1, "1", SourceTrace(sourceRef = "#t4", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "IPv6", "topic_title"),
                ParagraphBlock("block:t4:body", 2, "2", SourceTrace(sourceRef = "#t4", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "IPv6 آدرس ۱۲۸ بیتی است. در پروژه‌های CCTV هنوز IPv4 غالب است؛ آگاهی از IPv6 برای آینده و هم‌زیستی لازم است.")
            ))
        ),
        appendices = emptyList(), quizzes = emptyList(), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList()
    )
}
