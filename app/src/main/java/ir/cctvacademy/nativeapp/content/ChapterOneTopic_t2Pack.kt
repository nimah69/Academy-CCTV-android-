package ir.cctvacademy.nativeapp.content

/**
 * FULL native content for t2: LAN و WAN.
 * Generated from audited source-index. No runtime JSON/HTML dependency.
 */
object ChapterOneTopic_t2Pack : NativeContentPack {
    override val id: String = "chapter-01-t2"

    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t2"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(
                id = "t2",
                sourceHtmlId = "t2",
                source = SourceTrace(sourceRef = "#t2", sourceHtmlId = "t2", rawHtmlSha256 = "ba3f559d5117cbb9fe1582f0d7855275a0831e71b044338f7780e23a4742032d", safeRawHtml = null),
                chapterGroupId = "group:nav-01",
                displayLabel = "فصل ۱ · موضوع ۲",
                learningNumber = 2,
                title = "LAN و WAN",
                displayOrder = 2,
                blocks = listOf(
                    TextFragmentBlock("block:t2:f387cc0afcf525ed", 1, "1", SourceTrace(sourceRef = "#t2 1", sourceHtmlId = null, rawHtmlSha256 = "86c0a84215e7a494eae2d0559979ba5185976f09581e4e7b9357a16e37361b04", safeRawHtml = null), "فصل ۱ · موضوع ۲"),
                    HeadingBlock("block:t2:17508895153d46eb", 2, "4", SourceTrace(sourceRef = "#t2 4", sourceHtmlId = null, rawHtmlSha256 = "2dd8de72f41c1910931eecfa662e1f199dd33fb5841a05fa5963807d233b1cb7", safeRawHtml = null), 2, "LAN و WAN", "section_heading"),
                    OmittedBlock("block:t2:14094f129b81b754", 3, "5", SourceTrace(sourceRef = "#t2 5", sourceHtmlId = null, rawHtmlSha256 = "9e5440d38c6f8628101f63ee57637adf7bdeee5311dcc85a756413f1091daba8", safeRawHtml = null), "visual_asset_requires_native_asset_pipeline"),
                    CalloutBlock("block:t2:80c4fada8747ecae", 4, "7", SourceTrace(sourceRef = "#t2 7", sourceHtmlId = null, rawHtmlSha256 = "c2b7d3f0ff5bed460985258a3b08c553a89488e0be0f63d288f4fab428f91cc2", safeRawHtml = null), CalloutStyle.GENERIC, "متن کامل PDF — بخش اول، سؤال ۳ و ۴", "LAN مخفف Local Area Network است و به شبکه محلی گفته می‌شود. این شبکه معمولاً در یک ساختمان، مجموعه یا محدوده جغرافیایی کوچک استفاده می‌شود.\nWAN مخفف Wide Area Network است و برای ارتباط بین شبکه‌هایی در فاصله‌های جغرافیایی مختلف استفاده می‌شود.", emptyList()),
                    CalloutBlock("block:t2:ffcf671346a4daab", 7, "9", SourceTrace(sourceRef = "#t2 9", sourceHtmlId = null, rawHtmlSha256 = "c2dea29d2d0f649bceb8623f0b5ff786223302b24c4f3f225cd30da09633d9e5", safeRawHtml = null), CalloutStyle.GENERIC, "چرا مهم است", "همهٔ دوربین‌ها، سوئیچ و NVR یک پروژه، یک LAN می‌سازند. وقتی پروژه چندشعبه‌ای می‌شود، LAN هر شعبه باید به LAN مرکزی وصل شود و این اتصال یک WAN است. مرز LAN و WAN مهم‌ترین مرز اعتماد شبکه است: آنچه از آن عبور می‌کند باید رمزنگاری (مثلاً با VPN) و کنترل شود، و دوربین یا NVR هرگز نباید مستقیم روی اینترنت باز بماند.", emptyList()),
                    CalloutBlock("block:t2:e0ad8ef74a5df6e2", 10, "11", SourceTrace(sourceRef = "#t2 11", sourceHtmlId = null, rawHtmlSha256 = "cb15f4d668700ad3330a69f3c1c2ac83e7554156ee78202c819bf2dde7995db3", safeRawHtml = null), CalloutStyle.GENERIC, "تکمیلی — مرز LAN و WAN", "LAN و WAN را با نوع مالکیت یا وجود اینترنت تعریف نکن. یک شبکه خصوصی بین دو ساختمان هم می‌تواند WAN باشد و یک LAN ممکن است به اینترنت دسترسی نداشته باشد. معیار اصلی، گستره و نحوه اتصال شبکه‌هاست.", emptyList()),
                    CalloutBlock("block:t2:16b7fedfbc409a21", 13, "13", SourceTrace(sourceRef = "#t2 13", sourceHtmlId = null, rawHtmlSha256 = "7dd55d3cad592b1c7aed6f88779ab459c0dd1041590374107e6c6ec1f48f5983", safeRawHtml = null), CalloutStyle.GENERIC, "تحلیل امنیتی اختصاصی این موضوع", "دارایی: تصاویر در حال عبور بین شعب و اعتبارنامه‌های ارتباط بین‌شعبه‌ای.\nتهدید و عامل: شنود یا دست‌کاری لینک اینترنتی؛ اسکن و حمله به سرویس‌های باز روی IP عمومی؛ قطع لینک.\nآسیب‌پذیری: انتقال بدون رمزنگاری؛ Port Forward مستقیم از اینترنت به دوربین یا NVR؛ نبود لینک پشتیبان.\nپیامد: افشای تصاویر، قطع مانیتورینگ مرکزی، نفوذ از یک شعبه به شعب دیگر.\nکنترل و روش پیاده‌سازی: VPN بین شعب؛ فایروال با سیاست پیش‌فرض «رد»؛ تعریف مرز LAN/WAN به‌عنوان مرز اعتماد؛ ضبط محلی در هر شعبه برای زمان قطع لینک.\nآزمون اثربخشی: با مجوز کتبی، اسکن پورت از بیرون انجام بده و بسته‌بودن سرویس‌های مدیریتی را تأیید کن؛ قطع لینک را کنترل‌شده شبیه‌سازی کن و ادامهٔ ضبط محلی را ببین.\nمدارک و شواهد: قواعد فایروال، پیکربندی VPN، گزارش اسکن همراه مجوز، صورت‌جلسهٔ آزمون قطع لینک.", emptyList()),
                    QuizBlock("block:t2:29a5d798242cb9d8", 16, "14", SourceTrace(sourceRef = "#t2 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = "65b7b38dfa3ebd6105d3f26d716dc3297c5123aa74364224871c2f7436c1ec41", safeRawHtml = null), "quiz:65b7b38dfa3ebd61"),
                    QuizBlock("block:t2:d6e526c4cd0070b8", 17, "16", SourceTrace(sourceRef = "#t2 .exercise[2]", sourceHtmlId = null, rawHtmlSha256 = "309b1e684160865e81691f5764ee612322c6f5b76860ffcddd6bed4e07eb5634", safeRawHtml = null), "quiz:309b1e684160865e"),
                    CalloutBlock("block:t2:521720c65e91dd50", 18, "18", SourceTrace(sourceRef = "#t2 18", sourceHtmlId = null, rawHtmlSha256 = "b68855c986965ef6b7d7001471da48b985dc1f6a690f916bb1aa0a7304c8a68b", safeRawHtml = null), CalloutStyle.TRAP, "دام رایج", "«دو شعبه را با اینترنت وصل کردم، پس یک LAN بزرگ شد.» نه؛ این اتصال یک WAN است و معمولاً به VPN یا مسیر اختصاصی نیاز دارد. اگر هر دو شعبه از 192.168.1.0/24 استفاده کنند، آدرس‌ها هم‌پوشانی دارند و مسیریابی بین آن‌ها مختل می‌شود؛ طرح آدرس‌دهی هر شعبه را متفاوت انتخاب کن.", emptyList())
                )
            )
        ),
        appendices = emptyList(),
        quizzes = listOf(
            AcademyQuiz(
                id = "quiz:65b7b38dfa3ebd61",
                source = SourceTrace(sourceRef = "#t2 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t2",
                ordinalInTopic = 1,
                question = "۱. فروشگاه زنجیره‌ای با ۵ شعبه در ۵ شهر، دوربین همه شعب را در مرکز مانیتور می‌کند. این ارتباط چه نوعی است؟",
                options = listOf("WAN", "DHCP", "LAN", "ARP"),
                correctOptionIndexes = listOf(0),
                explanation = "اتصال شعب واقع در شهرهای مختلف، ارتباط بین چند LAN در محدوده جغرافیایی گسترده است؛ پس WAN است. ARP و DHCP نام پروتکل‌اند، نه نوع گستره شبکه."
            ),
            AcademyQuiz(
                id = "quiz:309b1e684160865e",
                source = SourceTrace(sourceRef = "#t2 .exercise[2]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null),
                topicId = "t2",
                ordinalInTopic = 2,
                question = "۲. CCTV در یک فروشگاه تک‌شعبه، به کدام شبکه وابسته است؟",
                options = listOf("WAN (برای ضبط نیاز به اینترنت)", "فقط VPN", "LAN (بدون نیاز به اینترنت)", "فقط اینترنت"),
                correctOptionIndexes = listOf(2),
                explanation = "در یک فروشگاه، ارتباط دوربین و NVR در شبکه محلی انجام می‌شود و برای ضبط محلی به اینترنت نیاز نیست؛ WAN و VPN برای ارتباط بین شبکه‌ها یا دسترسی راه دور مطرح می‌شوند."
            )
        ),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}
