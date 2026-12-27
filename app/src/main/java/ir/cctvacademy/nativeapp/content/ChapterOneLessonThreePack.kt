package ir.cctvacademy.nativeapp.content

/**
 * Kotlin-owned native content for Chapter 1 topic t3 (IP Address و IPv4).
 * Converted from audited source; no runtime JSON/HTML dependency.
 */
object ChapterOneLessonThreePack : NativeContentPack {
    override val id: String = "chapter-01-topic-03"

    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t3"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(
                id = "t3",
                sourceHtmlId = "t3",
                source = SourceTrace(sourceRef = "#t3", sourceHtmlId = "t3", rawHtmlSha256 = "5f79e8cbf76aa76e4f02b60c7515c675b457441e41918f2d28dfa9e3e6a9aae2", safeRawHtml = null),
                chapterGroupId = "group:nav-01",
                displayLabel = "فصل ۱ · موضوع ۳",
                learningNumber = 3,
                title = "IP Address و IPv4",
                displayOrder = 3,
                blocks = listOf(
                    TextFragmentBlock("block:t3:e6ec9c7c1a3da0b2", 1, "1", SourceTrace(sourceRef = "#t3 1", sourceHtmlId = null, rawHtmlSha256 = "9936703fda300e7cdb3a94b483bfcfd0238c064bf21b28a6828312b45152e31b", safeRawHtml = null), "فصل ۱ · موضوع ۳"),
                    HeadingBlock("block:t3:5522de49efb3277d", 2, "4", SourceTrace(sourceRef = "#t3 4", sourceHtmlId = null, rawHtmlSha256 = "5b96bf6d0c8fe394516596dfdd61142dbf358ec0e85596a7c19e7eb18554baf8", safeRawHtml = null), 2, "IP Address و IPv4", "section_heading"),
                    CalloutBlock("block:t3:4e51debde0ac9694", 3, "6", SourceTrace(sourceRef = "#t3 6", sourceHtmlId = null, rawHtmlSha256 = "317f7d64f3f9c82e6daf6ca6936d277a5aeb60d82a3aaa3d2e2ffc863006fe7a", safeRawHtml = null), CalloutStyle.GENERIC, "متن کامل PDF — بخش اول، سؤال ۵ و ۶", "IP Address یک آدرس منطقی برای شناسایی یک تجهیز در شبکه است.\nمثال:\n192.168.1.100\nدر یک سیستم نظارت تصویری، معمولاً برای هر دوربین یک IP اختصاص داده می‌شود.\nIPv4 یک نسخه از پروتکل IP است که از آدرس 32 بیتی استفاده می‌کند.\nنمونه: 192.168.1.10", emptyList()),
                    CalloutBlock("block:t3:why", 4, "8", SourceTrace(sourceRef = "#t3 8", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "چرا مهم است", "هر دوربین، NVR و ایستگاه اپراتوری باید آدرس IP یکتا داشته باشد؛ بدون IP صحیح ارتباط شبکه برقرار نمی‌شود.", emptyList()),
                    OmittedBlock("block:t3:6319a5037e8c3d92", 5, "9", SourceTrace(sourceRef = "#t3 9", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "visual_asset_requires_native_asset_pipeline:figure"),
                    CalloutBlock("block:t3:uniq", 6, "11", SourceTrace(sourceRef = "#t3 11", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "تکمیلی — یکتایی آدرس", "در یک LAN، دو دستگاه نباید IP یکسان داشته باشند؛ تداخل IP باعث قطع یا ناپایداری ارتباط دوربین می‌شود.", emptyList()),
                    CalloutBlock("block:t3:sec", 7, "13", SourceTrace(sourceRef = "#t3 13", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.SECTION, "تحلیل امنیتی اختصاصی این موضوع", "دارایی: جدول آدرس‌دهی و هویت شبکه‌ای دوربین‌ها.\nتهدید: جعل IP، تداخل عمدی، اسکن شبکه.\nکنترل: فهرست دارایی IP، VLAN اختصاصی، غیرفعال‌سازی پورت آزاد.", emptyList()),
                    QuizBlock("block:t3:f3ee72978519a092", 8, "14", SourceTrace(sourceRef = "#t3 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "quiz:b7dbf1153d3a1440"),
                    QuizBlock("block:t3:341c89bd30ce4987", 9, "16", SourceTrace(sourceRef = "#t3 .exercise[2]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "quiz:107e9b44ea40c0d3"),
                    CalloutBlock("block:t3:trap", 10, "18", SourceTrace(sourceRef = "#t3 18", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.TRAP, "دام رایج", "استفاده از 192.168.1.0 یا 192.168.1.255 به‌عنوان IP میزبان اشتباه است؛ این‌ها آدرس شبکه و Broadcast هستند.", emptyList()),
                    CalloutBlock("block:t3:activity", 11, "20", SourceTrace(sourceRef = "#t3 20", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), CalloutStyle.GENERIC, "فعالیت عملی — خواندن ipconfig و تعیین هم‌شبکه‌بودن", "با ipconfig آدرس IPv4 و Subnet Mask لپ‌تاپ را بنویس؛ IP دوربین را بگیر؛ با ماسک ۲۵۵٫۲۵۵٫۲۵۵٫۰ سه بخش اول را مقایسه کن.", emptyList()),
                    PracticeBlock("block:t3:bc1c96cbb89618f9", 12, "22", SourceTrace(sourceRef = "practice-bank:1/items/p3-1", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null), "practice:p3-1")
                )
            )
        ),
        appendices = emptyList(),
        quizzes = listOf(
            AcademyQuiz(
                id = "quiz:b7dbf1153d3a1440",
                source = SourceTrace(sourceRef = "#t3 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t3",
                ordinalInTopic = 1,
                question = "IPv4 چند بیت است؟",
                options = listOf("۶۴", "۱۲۸", "۳۲", "۱۶"),
                correctOptionIndexes = listOf(2),
                explanation = "IPv4 آدرس ۳۲ بیتی دارد و از چهار اکتت ۸ بیتی تشکیل می‌شود؛ ۶۴ و ۱۲۸ بیت اندازه آدرس IPv4 نیستند."
            ),
            AcademyQuiz(
                id = "quiz:107e9b44ea40c0d3",
                source = SourceTrace(sourceRef = "#t3 .exercise[2]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t3",
                ordinalInTopic = 2,
                question = "هر اکتت IPv4 چند بیت است و چه محدوده‌ای دارد؟",
                options = listOf("۸ بیت، ۰ تا ۲۵۵", "۸ بیت، ۱ تا ۲۵۶", "۱۶ بیت، ۰ تا ۶۵۵۳۵", "۴ بیت، ۰ تا ۱۵"),
                correctOptionIndexes = listOf(0),
                explanation = "هر اکتت ۸ بیت دارد؛ ۲ به توان ۸ برابر ۲۵۶ مقدار است، بنابراین بازه دهدهی آن از صفر تا ۲۵۵ است."
            )
        ),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}
