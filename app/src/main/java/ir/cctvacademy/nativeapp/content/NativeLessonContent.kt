package ir.cctvacademy.nativeapp.content

/**
 * First migrated lesson slice. The t2 lesson and its quizzes are compiled Kotlin values;
 * no JSON asset or HTML source is opened to render this record.
 *
 * Keep source IDs, source order, raw hashes and educational text unchanged during migration.
 */
internal object NativeLessonContent {
    val initialBundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(
                ChapterGroup(
                    id = "group:nav-01",
                    title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                    displayOrder = 1,
                    kind = GroupKind.CHAPTER,
                    topicIds = listOf("t2"),
                    source = SourceTrace(sourceRef = "source-index:chapters[1]")
                )
            ),
            topics = listOf(
                AcademyTopic(
                    id = "t2",
                    sourceHtmlId = "t2",
                    source = SourceTrace(
                        sourceRef = "#t2",
                        sourceHtmlId = "t2",
                        rawHtmlSha256 = "ba3f559d5117cbb9fe1582f0d7855275a0831e71b044338f7780e23a4742032d"
                    ),
                    chapterGroupId = "group:nav-01",
                    displayLabel = "فصل ۱ · موضوع ۲",
                    learningNumber = 2,
                    title = "LAN و WAN",
                    displayOrder = 2,
                    blocks = listOf(
            TextFragmentBlock(id = "block:t2:f387cc0afcf525ed", order = 1, sourcePath = "1", source = SourceTrace(sourceRef = "#t2 1", sourceHtmlId = null, rawHtmlSha256 = "86c0a84215e7a494eae2d0559979ba5185976f09581e4e7b9357a16e37361b04"), text = "فصل ۱ · موضوع ۲"),
            HeadingBlock(id = "block:t2:17508895153d46eb", order = 2, sourcePath = "4", source = SourceTrace(sourceRef = "#t2 4", sourceHtmlId = null, rawHtmlSha256 = "2dd8de72f41c1910931eecfa662e1f199dd33fb5841a05fa5963807d233b1cb7"), level = 2, text = "LAN و WAN", role = "section_heading"),
            OmittedBlock(id = "block:t2:14094f129b81b754", order = 3, sourcePath = "5", source = SourceTrace(sourceRef = "#t2 5", sourceHtmlId = null, rawHtmlSha256 = "9e5440d38c6f8628101f63ee57637adf7bdeee5311dcc85a756413f1091daba8"), reason = "visual_asset_requires_native_asset_pipeline:figure"),
            CalloutBlock(id = "block:t2:80c4fada8747ecae", order = 4, sourcePath = "7", source = SourceTrace(sourceRef = "#t2 7", sourceHtmlId = null, rawHtmlSha256 = "c2b7d3f0ff5bed460985258a3b08c553a89488e0be0f63d288f4fab428f91cc2"), style = CalloutStyle.SOURCE_TEXT, label = "متن کامل PDF — بخش اول، سؤال ۳ و ۴", text = "LAN مخفف Local Area Network است و به شبکه محلی گفته می‌شود. این شبکه معمولاً در یک ساختمان، مجموعه یا محدوده جغرافیایی کوچک استفاده می‌شود.\nWAN مخفف Wide Area Network است و برای ارتباط بین شبکه‌هایی در فاصله‌های جغرافیایی مختلف استفاده می‌شود."),
            CalloutBlock(id = "block:t2:ffcf671346a4daab", order = 5, sourcePath = "9", source = SourceTrace(sourceRef = "#t2 9", sourceHtmlId = null, rawHtmlSha256 = "c2dea29d2d0f649bceb8623f0b5ff786223302b24c4f3f225cd30da09633d9e5"), style = CalloutStyle.GENERIC, label = "چرا مهم است", text = "همهٔ دوربین‌ها، سوئیچ و NVR یک پروژه، یک LAN می‌سازند. وقتی پروژه چندشعبه‌ای می‌شود، LAN هر شعبه باید به LAN مرکزی وصل شود و این اتصال یک WAN است. مرز LAN و WAN مهم‌ترین مرز اعتماد شبکه است: آنچه از آن عبور می‌کند باید رمزنگاری (مثلاً با VPN) و کنترل شود، و دوربین یا NVR هرگز نباید مستقیم روی اینترنت باز بماند."),
            CalloutBlock(id = "block:t2:e0ad8ef74a5df6e2", order = 6, sourcePath = "11", source = SourceTrace(sourceRef = "#t2 11", sourceHtmlId = null, rawHtmlSha256 = "cb15f4d668700ad3330a69f3c1c2ac83e7554156ee78202c819bf2dde7995db3"), style = CalloutStyle.GENERIC, label = "تکمیلی — مرز LAN و WAN", text = "LAN و WAN را با نوع مالکیت یا وجود اینترنت تعریف نکن. یک شبکه خصوصی بین دو ساختمان هم می‌تواند WAN باشد و یک LAN ممکن است به اینترنت دسترسی نداشته باشد. معیار اصلی، گستره و نحوه اتصال شبکه‌هاست."),
            CalloutBlock(id = "block:t2:16b7fedfbc409a21", order = 7, sourcePath = "13", source = SourceTrace(sourceRef = "#t2 13", sourceHtmlId = null, rawHtmlSha256 = "7dd55d3cad592b1c7aed6f88779ab459c0dd1041590374107e6c6ec1f48f5983"), style = CalloutStyle.SECTION, label = "تحلیل امنیتی اختصاصی این موضوع", text = "دارایی: تصاویر در حال عبور بین شعب و اعتبارنامه‌های ارتباط بین‌شعبه‌ای.\nتهدید و عامل: شنود یا دست‌کاری لینک اینترنتی؛ اسکن و حمله به سرویس‌های باز روی IP عمومی؛ قطع لینک.\nآسیب‌پذیری: انتقال بدون رمزنگاری؛ Port Forward مستقیم از اینترنت به دوربین یا NVR؛ نبود لینک پشتیبان.\nپیامد: افشای تصاویر، قطع مانیتورینگ مرکزی، نفوذ از یک شعبه به شعب دیگر.\nکنترل و روش پیاده‌سازی: VPN بین شعب؛ فایروال با سیاست پیش‌فرض «رد»؛ تعریف مرز LAN/WAN به‌عنوان مرز اعتماد؛ ضبط محلی در هر شعبه برای زمان قطع لینک.\nآزمون اثربخشی: با مجوز کتبی، اسکن پورت از بیرون انجام بده و بسته‌بودن سرویس‌های مدیریتی را تأیید کن؛ قطع لینک را کنترل‌شده شبیه‌سازی کن و ادامهٔ ضبط محلی را ببین.\nمدارک و شواهد: قواعد فایروال، پیکربندی VPN، گزارش اسکن همراه مجوز، صورت‌جلسهٔ آزمون قطع لینک."),
            QuizBlock(id = "block:t2:29a5d798242cb9d8", order = 8, sourcePath = "14", source = SourceTrace(sourceRef = "#t2 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = "65b7b38dfa3ebd6105d3f26d716dc3297c5123aa74364224871c2f7436c1ec41"), quizId = "quiz:65b7b38dfa3ebd61"),
            QuizBlock(id = "block:t2:d6e526c4cd0070b8", order = 9, sourcePath = "16", source = SourceTrace(sourceRef = "#t2 .exercise[2]", sourceHtmlId = null, rawHtmlSha256 = "309b1e684160865e81691f5764ee612322c6f5b76860ffcddd6bed4e07eb5634"), quizId = "quiz:309b1e684160865e"),
            CalloutBlock(id = "block:t2:521720c65e91dd50", order = 10, sourcePath = "18", source = SourceTrace(sourceRef = "#t2 18", sourceHtmlId = null, rawHtmlSha256 = "b68855c986965ef6b7d7001471da48b985dc1f6a690f916bb1aa0a7304c8a68b"), style = CalloutStyle.TRAP, label = "دام رایج", text = "«دو شعبه را با اینترنت وصل کردم، پس یک LAN بزرگ شد.» نه؛ این اتصال یک WAN است و معمولاً به VPN یا مسیر اختصاصی نیاز دارد. اگر هر دو شعبه از 192.168.1.0/24 استفاده کنند، آدرس‌ها هم‌پوشانی دارند و مسیریابی بین آن‌ها مختل می‌شود؛ طرح آدرس‌دهی هر شعبه را متفاوت انتخاب کن.")
                    )
                )
            ),
            appendices = emptyList(),
            quizzes = listOf(
            AcademyQuiz(
                id = "quiz:65b7b38dfa3ebd61",
                source = SourceTrace(sourceRef = "#t2 .exercise[1]"),
                topicId = "t2",
                ordinalInTopic = 1,
                question = "۱. فروشگاه زنجیره‌ای با ۵ شعبه در ۵ شهر، دوربین همه شعب را در مرکز مانیتور می‌کند. این ارتباط چه نوعی است؟",
                options = listOf("WAN", "DHCP", "LAN", "ARP"),
                correctOptionIndexes = listOf(0),
                explanation = "اتصال شعب واقع در شهرهای مختلف، ارتباط بین چند LAN در محدوده جغرافیایی گسترده است؛ پس WAN است. ARP و DHCP نام پروتکل‌اند، نه نوع گستره شبکه."
            ),
            AcademyQuiz(
                id = "quiz:309b1e684160865e",
                source = SourceTrace(sourceRef = "#t2 .exercise[2]"),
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
}
