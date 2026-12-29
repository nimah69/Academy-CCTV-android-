// AI-authored technical lesson, added on the owner's request. Not part of the original source.
package ir.cctvacademy.nativeapp.content

object Chapter28T425Pack : NativeContentPack {
    override val id: String = "chapter-28-t425"

    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(
                ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t425"), SourceTrace("project:ch28-technical", null, null)),
            ),
            topics = listOf(
                AcademyTopic(
                    id = "t425",
                    sourceHtmlId = "t425",
                    source = SourceTrace("project:ch28-technical#t425", "t425", null),
                    chapterGroupId = "group:nav-28",
                    displayLabel = "فصل ۲۸ · موضوع 42",
                    learningNumber = 42,
                    title = "تغذیه، PoE، UPS، فیبر و حفاظت",
                    displayOrder = 42,
                    blocks = listOf(block1(), block2(), block3(), block4(), block5(), block6(), block7(), block8(), block9(), block10(), block11(), block12(), block13(), block14(), block15(), block16(), block17(), block18(), block19(), block20(), block21(), block22(), block23(), block24(), block25(), block26(), block27(), block28(), block29(), block30()),
                ),
            ),
            appendices = emptyList(),
            quizzes = listOf(quiz1(), quiz2(), quiz3(), quiz4(), quiz5(), quiz6()),
            practices = emptyList(),
            labs = emptyList(),
            scenarios = emptyList(),
            internalReferences = emptyList(),
        )
    }

    private fun block1(): ContentBlock =
        HeadingBlock("block:t425:1", 1, "1", SourceTrace("project:ch28-technical#t425.1", null, null), 2, "تغذیه، PoE، UPS، فیبر و حفاظت", "topic_title")

    private fun block2(): ContentBlock =
        CalloutBlock("block:t425:2", 2, "2", SourceTrace("project:ch28-technical#t425.2", null, null), CalloutStyle.NOTE, "متن تکمیلی", "درس فنی تألیف هوش مصنوعی است و جزو منبع اصلی دوره نیست. فرمان‌ها روی تجهیز واقعی آزمایش نشده‌اند و آزمون‌ها سؤال رسمی افتا نیستند.", emptyList())

    private fun block3(): ContentBlock =
        HeadingBlock("block:t425:3", 3, "3", SourceTrace("project:ch28-technical#t425.3", null, null), 2, "استانداردهای PoE", "section_heading")

    private fun block4(): ContentBlock =
        TableBlock("block:t425:4", 4, "4", SourceTrace("project:ch28-technical#t425.4", null, null), listOf(
            listOf(TableCell("استاندارد", true, 1, 1), TableCell("توان خروجی PSE", true, 1, 1), TableCell("توان تضمینی PD", true, 1, 1)),
            listOf(TableCell("802.3af (Type 1)", false, 1, 1), TableCell("15.4 W", false, 1, 1), TableCell("12.95 W", false, 1, 1)),
            listOf(TableCell("802.3at (Type 2)", false, 1, 1), TableCell("30 W", false, 1, 1), TableCell("25.5 W", false, 1, 1)),
            listOf(TableCell("802.3bt (Type 3)", false, 1, 1), TableCell("60 W", false, 1, 1), TableCell("51 W", false, 1, 1)),
            listOf(TableCell("802.3bt (Type 4)", false, 1, 1), TableCell("90 W", false, 1, 1), TableCell("71.3 W", false, 1, 1)),
        ))

    private fun block5(): ContentBlock =
        ParagraphBlock("block:t425:5", 5, "5", SourceTrace("project:ch28-technical#t425.5", null, null), "PSE منبع (سوئیچ یا Injector) و PD مصرف‌کننده است. PSE ابتدا امضای PD را تشخیص می‌دهد و سپس بر اساس Class توان می‌دهد. PoE غیراستاندارد (Passive) این مذاکره را ندارد و می‌تواند به تجهیز آسیب بزند. طول کانال مسی Ethernet صد متر است.")

    private fun block6(): ContentBlock =
        HeadingBlock("block:t425:6", 6, "6", SourceTrace("project:ch28-technical#t425.6", null, null), 2, "بودجه توان", "section_heading")

    private fun block7(): ContentBlock =
        CalloutBlock("block:t425:7", 7, "7", SourceTrace("project:ch28-technical#t425.7", null, null), CalloutStyle.EXAMPLE, "۱۶ دوربین ثابت Class 3 و ۴ PTZ از نوع 802.3at", "رزرو بر اساس Class: ۱۶ × ۱۵٫۴ + ۴ × ۳۰ = ۳۶۶٫۴ وات. سوئیچ با بودجه ۳۷۰ وات عملاً حاشیه‌ای ندارد.\nبرخی سوئیچ‌ها بر اساس مصرف واقعی تخصیص می‌دهند؛ روشن شدن هم‌زمان IR، Heater و حرکت PTZ در شب مصرف را بالا می‌برد. بیشینه دیتاشیت را مبنا بگیرید.", emptyList())

    private fun block8(): ContentBlock =
        ParagraphBlock("block:t425:8", 8, "8", SourceTrace("project:ch28-technical#t425.8", null, null), "نشانه کمبود بودجه: با اضافه شدن دوربین، پورتی دیگر خاموش می‌شود یا دوربین‌ها فقط شب Reboot می‌شوند. فرمان‌هایی مانند show power inline مصرف و خطای هر پورت را نشان می‌دهند.")

    private fun block9(): ContentBlock =
        HeadingBlock("block:t425:9", 9, "9", SourceTrace("project:ch28-technical#t425.9", null, null), 2, "افت ولتاژ در 12V", "section_heading")

    private fun block10(): ContentBlock =
        CodeBlock("block:t425:10", 10, "10", SourceTrace("project:ch28-technical#t425.10", null, null), "R_loop = 2 x L x 0.0175 / A      (copper, ohm; L in m, A in mm2)\nL=40 m, A=0.75 mm2 -> R = 1.87 ohm\nI=1 A -> drop = 1.87 V -> camera receives 10.1 V")

    private fun block11(): ContentBlock =
        ParagraphBlock("block:t425:11", 11, "11", SourceTrace("project:ch28-technical#t425.11", null, null), "اگر دوربین حداقل ۱۰٫۸ ولت بخواهد، با این کابل در شب که IR روشن است ناپایدار می‌شود. راه‌حل: سطح مقطع بیشتر، منبع نزدیک‌تر، یا انتقال با ولتاژ بالاتر. ولتاژ را زیر بار و سر دوربین اندازه بگیرید.")

    private fun block12(): ContentBlock =
        HeadingBlock("block:t425:12", 12, "12", SourceTrace("project:ch28-technical#t425.12", null, null), 2, "UPS", "section_heading")

    private fun block13(): ContentBlock =
        CodeBlock("block:t425:13", 13, "13", SourceTrace("project:ch28-technical#t425.13", null, null), "Battery Wh >= Load(W) x hours / (efficiency x usable fraction)\n500 W x 0.5 h / (0.85 x 0.6) = 490 Wh")

    private fun block14(): ContentBlock =
        ParagraphBlock("block:t425:14", 14, "14", SourceTrace("project:ch28-technical#t425.14", null, null), "ضریب ۰٫۸۵ و ۰٫۶ در اینجا فرض طراحی‌اند: باتری در تخلیه سریع همه ظرفیت اسمی را نمی‌دهد و با عمر و گرما ضعیف می‌شود. جدول Runtime سازنده و آزمون قطع برق ملاک است. VA توان ظاهری و W توان واقعی است؛ هیچ‌کدام از حد مجاز UPS نباید بگذرد. بار شامل دوربین‌های PoE، سوئیچ، NVR، دیسک‌ها و مبدل‌هاست.")

    private fun block15(): ContentBlock =
        HeadingBlock("block:t425:15", 15, "15", SourceTrace("project:ch28-technical#t425.15", null, null), 2, "فیبر نوری", "section_heading")

    private fun block16(): ContentBlock =
        ParagraphBlock("block:t425:16", 16, "16", SourceTrace("project:ch28-technical#t425.16", null, null), "Single-mode (مانند OS2، طول موج 1310 و 1550) برای مسافت بلند و Multimode (OM3 و OM4، معمولاً 850) برای داخل ساختمان است. SFP دو طرف باید با نوع فیبر و طول موج سازگار باشد. سر APC (معمولاً سبز) را به UPC (معمولاً آبی) وصل نکنید.")

    private fun block17(): ContentBlock =
        CodeBlock("block:t425:17", 17, "17", SourceTrace("project:ch28-technical#t425.17", null, null), "Loss = km x dB/km + connectors x loss + splices x loss\n8 km x 0.35 + 2 x 0.5 + 4 x 0.1 = 4.2 dB\n+ 3 dB margin = 7.2 dB")

    private fun block18(): ContentBlock =
        ParagraphBlock("block:t425:18", 18, "18", SourceTrace("project:ch28-technical#t425.18", null, null), "اگر دیتاشیت SFP کمینه توان ارسال ۹٫۵- dBm و حساسیت گیرنده ۲۰- dBm بدهد، بودجه ۱۰٫۵ dB است و طرح جا دارد. اعداد تلفات مقدار طراحی نمونه‌اند. برای پیوند کوتاه با SFP پربرد، حد بیشینه دریافت را هم بررسی کنید و در صورت نیاز Attenuator بگذارید. Power Meter تلفات کل و OTDR محل رخداد را نشان می‌دهد.")

    private fun block19(): ContentBlock =
        HeadingBlock("block:t425:19", 19, "19", SourceTrace("project:ch28-technical#t425.19", null, null), 2, "صاعقه، ارت و محفظه", "section_heading")

    private fun block20(): ContentBlock =
        ParagraphBlock("block:t425:20", 20, "20", SourceTrace("project:ch28-technical#t425.20", null, null), "بین دو ساختمان، اختلاف پتانسیل زمین و القای صاعقه می‌تواند از کابل مسی عبور کند. فیبر بدون اجزای فلزی مسیر رسانایی را حذف می‌کند. برای مس، SPD مناسب برق و داده در ورود کابل و اتصال کوتاه به سیستم زمین هم‌پتانسیل لازم است؛ SPD بدون ارت درست کار مؤثری نمی‌کند. چارچوب‌ها: IEC 62305 برای حفاظت صاعقه و IEC 61643 برای SPD.")

    private fun block21(): ContentBlock =
        ParagraphBlock("block:t425:21", 21, "21", SourceTrace("project:ch28-technical#t425.21", null, null), "IP66 گردوغبار و فوران قوی آب، IP67 غوطه‌وری موقت (تا ۱ متر، ۳۰ دقیقه) را می‌سنجد. IP67 لزوماً آزمون فوران قوی را پوشش نمی‌دهد. IK10 مقاومت ضربه ۲۰ ژول است. خرابی آب‌بندی اغلب از Gland و اتصال کابل است، نه بدنه.")

    private fun block22(): ContentBlock =
        HeadingBlock("block:t425:22", 22, "22", SourceTrace("project:ch28-technical#t425.22", null, null), 2, "آزمون", "section_heading")

    private fun block23(): ContentBlock =
        QuizBlock("block:t425:23", 23, "23", SourceTrace("project:ch28-technical#t425.23", null, null), "quiz:t425:1")

    private fun block24(): ContentBlock =
        QuizBlock("block:t425:24", 24, "24", SourceTrace("project:ch28-technical#t425.24", null, null), "quiz:t425:2")

    private fun block25(): ContentBlock =
        QuizBlock("block:t425:25", 25, "25", SourceTrace("project:ch28-technical#t425.25", null, null), "quiz:t425:3")

    private fun block26(): ContentBlock =
        QuizBlock("block:t425:26", 26, "26", SourceTrace("project:ch28-technical#t425.26", null, null), "quiz:t425:4")

    private fun block27(): ContentBlock =
        QuizBlock("block:t425:27", 27, "27", SourceTrace("project:ch28-technical#t425.27", null, null), "quiz:t425:5")

    private fun block28(): ContentBlock =
        QuizBlock("block:t425:28", 28, "28", SourceTrace("project:ch28-technical#t425.28", null, null), "quiz:t425:6")

    private fun block29(): ContentBlock =
        ParagraphBlock("block:t425:29", 29, "29", SourceTrace("project:ch28-technical#t425.29", null, null), "پرسش تشریحی: دوربینی روی دکل در ۳۰۰ متری ساختمان است. تغذیه، انتقال و حفاظت را طراحی کنید.")

    private fun block30(): ContentBlock =
        CalloutBlock("block:t425:30", 30, "30", SourceTrace("project:ch28-technical#t425.30", null, null), CalloutStyle.DISCLOSURE, "پاسخ نمونه", "فاصله از حد ۱۰۰ متر Ethernet بیشتر است، پس فیبر با Media Converter یا سوئیچ صنعتی در تابلو پای دکل. تغذیه محلی با منبع و PoE، SPD ورودی برق، ارت هم‌پتانسیل، تابلو با IP مناسب و UPS. بودجه توان و تلفات نوری را حساب و پس از اجرا با Power Meter و آزمون قطع برق تأیید می‌کنم.", emptyList())

    private fun quiz1(): AcademyQuiz =
        AcademyQuiz("quiz:t425:1", SourceTrace("project:ch28-technical#t425.quiz1", null, null), "t425", 1, "دوربینی 20 W نیاز دارد. حداقل استاندارد مناسب؟", listOf("802.3af", "802.3at", "Passive 12V روی هر پورت", "802.3x"), listOf(1), "af فقط 12.95 W در PD تضمین می‌کند.")

    private fun quiz2(): AcademyQuiz =
        AcademyQuiz("quiz:t425:2", SourceTrace("project:ch28-technical#t425.quiz2", null, null), "t425", 2, "دوربین‌های PoE فقط شب Reboot می‌شوند. محتمل‌ترین علت؟", listOf("کوتاه بودن مدت نگهداری آرشیو", "اشتباه بودن پروفایل ONVIF", "نبود رمز روی RTSP", "عبور مصرف شبانه از بودجه یا توان پورت"), listOf(3), "IR و Heater مصرف را بالا می‌برند.")

    private fun quiz3(): AcademyQuiz =
        AcademyQuiz("quiz:t425:3", SourceTrace("project:ch28-technical#t425.quiz3", null, null), "t425", 3, "کابل 12V دو برابر طولانی شود و جریان ثابت بماند، افت ولتاژ؟", listOf("تقریباً نصف", "تقریباً دو برابر", "بدون تغییر", "تقریباً چهار برابر"), listOf(1), "مقاومت متناسب با طول است.")

    private fun quiz4(): AcademyQuiz =
        AcademyQuiz("quiz:t425:4", SourceTrace("project:ch28-technical#t425.quiz4", null, null), "t425", 4, "برای یافتن فاصله محل شکست فیبر از کدام ابزار استفاده می‌شود؟", listOf("OTDR", "Cable Tracer صوتی", "PoE Tester", "Multimeter"), listOf(0), "OTDR بازتاب را برحسب فاصله نشان می‌دهد.")

    private fun quiz5(): AcademyQuiz =
        AcademyQuiz("quiz:t425:5", SourceTrace("project:ch28-technical#t425.quiz5", null, null), "t425", 5, "بار 300 W، یک ساعت، بازده 0.85 و سهم قابل استفاده 0.6. ظرفیت اسمی لازم؟", listOf("حدود 300 Wh", "حدود 153 Wh", "حدود 588 Wh", "حدود 1960 Wh"), listOf(2), "۳۰۰÷(۰٫۸۵×۰٫۶).")

    private fun quiz6(): AcademyQuiz =
        AcademyQuiz("quiz:t425:6", SourceTrace("project:ch28-technical#t425.quiz6", null, null), "t425", 6, "مزیت اصلی فیبر بدون فلز بین دو ساختمان؟", listOf("بی‌نیازی دوربین از تغذیه", "رمز شدن خودکار تصویر", "جلوگیری از انتقال اختلاف پتانسیل و Surge از مسیر داده", "حذف نیاز به SFP"), listOf(2), "فیبر رسانا نیست.")
}
