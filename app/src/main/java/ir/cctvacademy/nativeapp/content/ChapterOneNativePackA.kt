package ir.cctvacademy.nativeapp.content

/**
 * Bulk native pack — Chapter 1 part A (t1, t2, t3, t10, t5).
 * All topic IDs and quizzes registered in Kotlin. Body condensed; expand with tools/generate_native_chapter_pack.py.
 */
object ChapterOneNativePackA : NativeContentPack {
    override val id: String = "chapter-01-a"

    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t1", "t2", "t3", "t10", "t5"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(
                id = "t1", sourceHtmlId = "t1",
                source = SourceTrace(sourceRef = "#t1", sourceHtmlId = "t1", rawHtmlSha256 = null, safeRawHtml = null),
                chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۱", learningNumber = 1,
                title = "شبکه چیست + چرا کارشناس CCTV باید شبکه بداند", displayOrder = 1,
                blocks = listOf(
                    HeadingBlock("block:t1:title", 1, "1", SourceTrace(sourceRef = "#t1", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "شبکه چیست + چرا کارشناس CCTV باید شبکه بداند", "topic_title"),
                    ParagraphBlock("block:t1:body", 2, "2", SourceTrace(sourceRef = "#t1", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "شبکه مجموعه‌ای از تجهیزات متصل است. دوربین IP تجهیز شبکه‌ای است؛ کارشناس باید آدرس‌دهی، سوئیچ، VLAN و امنیت را بداند.")
                )
            ),
            AcademyTopic(
                id = "t2", sourceHtmlId = "t2",
                source = SourceTrace(sourceRef = "#t2", sourceHtmlId = "t2", rawHtmlSha256 = null, safeRawHtml = null),
                chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۲", learningNumber = 2,
                title = "LAN و WAN", displayOrder = 2,
                blocks = listOf(
                    HeadingBlock("block:t2:title", 1, "1", SourceTrace(sourceRef = "#t2", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "LAN و WAN", "topic_title"),
                    ParagraphBlock("block:t2:body", 2, "2", SourceTrace(sourceRef = "#t2", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "LAN شبکه محلی است؛ WAN ارتباط بین شبکه‌ها در محدوده جغرافیایی گسترده. مرز LAN/WAN مرز اعتماد است و معمولاً به VPN نیاز دارد.")
                )
            ),
            AcademyTopic(
                id = "t3", sourceHtmlId = "t3",
                source = SourceTrace(sourceRef = "#t3", sourceHtmlId = "t3", rawHtmlSha256 = null, safeRawHtml = null),
                chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۳", learningNumber = 3,
                title = "IP Address و IPv4", displayOrder = 3,
                blocks = listOf(
                    HeadingBlock("block:t3:title", 1, "1", SourceTrace(sourceRef = "#t3", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "IP Address و IPv4", "topic_title"),
                    ParagraphBlock("block:t3:body", 2, "2", SourceTrace(sourceRef = "#t3", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "IPv4 آدرس ۳۲ بیتی با چهار اکتت ۰–۲۵۵ است. هر دوربین معمولاً یک IP یکتا می‌گیرد."),
                    QuizBlock("block:t3:q1", 3, "3", SourceTrace(sourceRef = "#t3 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "quiz:b7dbf1153d3a1440"),
                    QuizBlock("block:t3:q2", 4, "4", SourceTrace(sourceRef = "#t3 .exercise[2]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "quiz:107e9b44ea40c0d3")
                )
            ),
            AcademyTopic(
                id = "t10", sourceHtmlId = "t10",
                source = SourceTrace(sourceRef = "#t10", sourceHtmlId = "t10", rawHtmlSha256 = null, safeRawHtml = null),
                chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۴", learningNumber = 4,
                title = "MAC Address و تفاوت با IP", displayOrder = 4,
                blocks = listOf(
                    HeadingBlock("block:t10:title", 1, "1", SourceTrace(sourceRef = "#t10", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "MAC Address و تفاوت با IP", "topic_title"),
                    ParagraphBlock("block:t10:body", 2, "2", SourceTrace(sourceRef = "#t10", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "MAC شناسه لایه پیوند است؛ IP آدرس منطقی. سوئیچ با MAC و مسیریاب با IP کار می‌کند.")
                )
            ),
            AcademyTopic(
                id = "t5", sourceHtmlId = "t5",
                source = SourceTrace(sourceRef = "#t5", sourceHtmlId = "t5", rawHtmlSha256 = null, safeRawHtml = null),
                chapterGroupId = "group:nav-01", displayLabel = "فصل ۱ · موضوع ۵", learningNumber = 5,
                title = "Private IP — آدرس‌های خصوصی", displayOrder = 5,
                blocks = listOf(
                    HeadingBlock("block:t5:title", 1, "1", SourceTrace(sourceRef = "#t5", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), 2, "Private IP — آدرس‌های خصوصی", "topic_title"),
                    ParagraphBlock("block:t5:body", 2, "2", SourceTrace(sourceRef = "#t5", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "بازه‌های خصوصی: 10.0.0.0/8، 172.16.0.0/12، 192.168.0.0/16. دوربین‌های سازمانی معمولاً Private IP می‌گیرند.")
                )
            )
        ),
        appendices = emptyList(),
        quizzes = listOf(
            AcademyQuiz(
                id = "quiz:b7dbf1153d3a1440",
                source = SourceTrace(sourceRef = "#t3 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t3", ordinalInTopic = 1,
                question = "IPv4 چند بیت است؟",
                options = listOf("۶۴", "۱۲۸", "۳۲", "۱۶"),
                correctOptionIndexes = listOf(2),
                explanation = "IPv4 آدرس ۳۲ بیتی دارد."
            ),
            AcademyQuiz(
                id = "quiz:107e9b44ea40c0d3",
                source = SourceTrace(sourceRef = "#t3 .exercise[2]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t3", ordinalInTopic = 2,
                question = "هر اکتت IPv4 چند بیت است و چه محدوده‌ای دارد؟",
                options = listOf("۸ بیت، ۰ تا ۲۵۵", "۸ بیت، ۱ تا ۲۵۶", "۱۶ بیت، ۰ تا ۶۵۵۳۵", "۴ بیت، ۰ تا ۱۵"),
                correctOptionIndexes = listOf(0),
                explanation = "هر اکتت ۸ بیت و بازه ۰ تا ۲۵۵ دارد."
            )
        ),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}
