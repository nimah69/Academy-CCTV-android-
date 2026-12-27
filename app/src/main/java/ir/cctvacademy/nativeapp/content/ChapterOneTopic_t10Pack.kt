package ir.cctvacademy.nativeapp.content

/**
 * FULL native content for t10: MAC Address و تفاوت با IP.
 * Generated from audited source-index. No runtime JSON/HTML dependency.
 */
object ChapterOneTopic_t10Pack : NativeContentPack {
    override val id: String = "chapter-01-t10"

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
                source = SourceTrace(sourceRef = "#t10", sourceHtmlId = "t10", rawHtmlSha256 = "8a8290eb8b57bb141d55d025000c64f7d2834119667b6c4a4c8059de452e2dd2", safeRawHtml = null),
                chapterGroupId = "group:nav-01",
                displayLabel = "فصل ۱ · موضوع ۴",
                learningNumber = 4,
                title = "MAC Address و تفاوت با IP",
                displayOrder = 4,
                blocks = listOf(
                    TextFragmentBlock("block:t10:ad076a48216c11da", 1, "1", SourceTrace(sourceRef = "#t10 1", sourceHtmlId = null, rawHtmlSha256 = "3c5f87d34aa21f8e4165ab5e1fd9566c6b8eef6773b62c17f6dfb5a2779007d2", safeRawHtml = null), "فصل ۱ · موضوع ۴"),
                    HeadingBlock("block:t10:793a16bf535cab67", 2, "4", SourceTrace(sourceRef = "#t10 4", sourceHtmlId = null, rawHtmlSha256 = "67a843b85c81c644de14368a107e3269804f0a3a9161bd5838f329d0dd17474b", safeRawHtml = null), 2, "MAC Address و تفاوت با IP", "section_heading"),
                    CalloutBlock("block:t10:9a0f402c3b732d15", 3, "6", SourceTrace(sourceRef = "#t10 6", sourceHtmlId = null, rawHtmlSha256 = "61f3052182e3e8f1e40903b01284dfc25b2938ebb183e04d5e9293c586e9416f", safeRawHtml = null), CalloutStyle.GENERIC, "متن کامل PDF — بخش اول، سؤال ۱۱ و ۱۲", "MAC Address یک شناسه مربوط به رابط شبکه است و در لایه Data Link استفاده می‌شود.\nمثال:\n00:1A:2B:3C:4D:5E\nتفاوت IP و MAC:\nIP یک آدرس منطقی برای ارتباط و مسیریابی شبکه است.\nMAC یک شناسه مربوط به رابط شبکه در لایه Data Link است.", emptyList()),
                    CalloutBlock("block:t10:592a02b8454261c3", 6, "8", SourceTrace(sourceRef = "#t10 8", sourceHtmlId = null, rawHtmlSha256 = "1b9e8b867fe5d1c6d4a1a3072b8bbebb357917244cde7035b17eb31fadcb656d", safeRawHtml = null), CalloutStyle.GENERIC, "چرا مهم است", "MAC شناسهٔ رابط شبکه در لایهٔ Data Link است و IP آدرس منطقی؛ به زبان ساده MAC به کارت شبکه مربوط است و IP نشانی آن در شبکه. در عیب‌یابی IP Conflict و در پیدا کردن یک دستگاه مزاحم از MAC استفاده می‌کنی. اما چون MAC قابل تغییر است، فقط یک سرنخ است، نه گواه هویت.", emptyList()),
                    OmittedBlock("block:t10:4ecd6e155430ab03", 9, "10", SourceTrace(sourceRef = "#t10 10", sourceHtmlId = null, rawHtmlSha256 = "f70e08fea73965623ed6fdb578407683b0adecf5f359cef2e3678c5e8d33fc45", safeRawHtml = null), "visual_asset_requires_native_asset_pipeline"),
                    CalloutBlock("block:t10:8871b671d0749c50", 10, "12", SourceTrace(sourceRef = "#t10 12", sourceHtmlId = null, rawHtmlSha256 = "b7dde65b9acd0dbe98b520fdac31dae4997e95672a310afbe7a830ddf720d091", safeRawHtml = null), CalloutStyle.GENERIC, "تکمیلی — MAC همیشه ثابت نیست", "MAC معمولاً شناسه لایه پیوند رابط شبکه است، اما در همه شرایط یک مقدار تغییرناپذیر نیست؛ برخی سیستم‌ها امکان تغییر نرم‌افزاری یا استفاده از آدرس محلی را دارند. برای شناسایی قطعی دستگاه، MAC را همراه با پورت سوئیچ، برچسب فیزیکی و اطلاعات DHCP بررسی کن.", emptyList()),
                    CalloutBlock("block:t10:9d5be6c89106ad35", 13, "14", SourceTrace(sourceRef = "#t10 14", sourceHtmlId = null, rawHtmlSha256 = "1b9e66a0539c743386448b092f3f2db25f4f6a2229a669e2979b01ae5e4a2dbb", safeRawHtml = null), CalloutStyle.GENERIC, "تحلیل امنیتی اختصاصی این موضوع", "دارایی: هویت لایهٔ ۲ دستگاه‌ها و جدول MAC سوئیچ.\nتهدید و عامل: جعل MAC برای عبور از فیلتر؛ سیل‌شدن جدول MAC (MAC Flooding)؛ جایگزینی دوربین با دستگاه مهاجم.\nآسیب‌پذیری: اتکا به «فیلتر MAC» به‌تنهایی؛ MAC در شبکهٔ محلی قابل مشاهده و تغییر است.\nپیامد: ورود دستگاه غیرمجاز با ظاهر یک دوربین مجاز؛ شنود یا اختلال لایهٔ ۲.\nکنترل و روش پیاده‌سازی: Port Security (سقف تعداد MAC و واکنش به تخلف)؛ در صورت پشتیبانی دوربین، 802.1X؛ MAC را فقط یک لایهٔ کنترل ببین، نه احراز هویت.\nآزمون اثربخشی: در آزمایشگاه یا بازهٔ مجاز، MAC لپ‌تاپ را تغییر بده و واکنش پورت را ثبت کن.\nمدارک و شواهد: پیکربندی Port Security، لاگ تخلف، فهرست MAC مجاز.", emptyList()),
                    QuizBlock("block:t10:3c39e3130ba388bc", 16, "15", SourceTrace(sourceRef = "#t10 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = "3473eb241f97498a59873cd83bd9a3c6ed629985db6e1cda24c4dc5daed3f162", safeRawHtml = null), "quiz:3473eb241f97498a"),
                    CalloutBlock("block:t10:0bf528b91fb352f5", 17, "17", SourceTrace(sourceRef = "#t10 17", sourceHtmlId = null, rawHtmlSha256 = "e95ea307a0266262e665fe582ce5c29f7010b6bba39b012940a9acdd7505c154", safeRawHtml = null), CalloutStyle.EXAMPLE, "سناریوی آموزشی", "دو دستگاه یک IP گرفته‌اند. در ویندوز دستور arp -a جدول IP به MAC را نشان می‌دهد. MAC را با برچسب دوربین‌ها یا جدول MAC سوئیچ (پورت مربوطه) تطبیق بده تا دستگاه مزاحم پیدا شود. توجه کن MAC دستگاه فقط در همان بخش شبکه (پشت یک روتر) دیده می‌شود؛ از آن‌طرف روتر معمولاً MAC روتر را می‌بینی.", emptyList())
                )
            )
        ),
        appendices = emptyList(),
        quizzes = listOf(
            AcademyQuiz(
                id = "quiz:3473eb241f97498a",
                source = SourceTrace(sourceRef = "#t10 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t10",
                ordinalInTopic = 1,
                question = "کدام شناسه برای تحویل فریم در شبکه محلی و لایه پیوند داده به‌کار می‌رود؟",
                options = listOf("DNS", "IP", "MAC", "Gateway"),
                correctOptionIndexes = listOf(2),
                explanation = "MAC شناسه رابط شبکه در لایه پیوند داده است؛ IP آدرس منطقی و Gateway مسیر خروجی است و DNS سرویس نام‌گذاری است."
            )
        ),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}
