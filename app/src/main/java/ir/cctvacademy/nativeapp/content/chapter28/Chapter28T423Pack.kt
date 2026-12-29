// AI-authored technical lesson, added on the owner's request. Not part of the original source.
package ir.cctvacademy.nativeapp.content

object Chapter28T423Pack : NativeContentPack {
    override val id: String = "chapter-28-t423"

    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(
                ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t423"), SourceTrace("project:ch28-technical", null, null)),
            ),
            topics = listOf(
                AcademyTopic(
                    id = "t423",
                    sourceHtmlId = "t423",
                    source = SourceTrace("project:ch28-technical#t423", "t423", null),
                    chapterGroupId = "group:nav-28",
                    displayLabel = "فصل ۲۸ · موضوع 40",
                    learningNumber = 40,
                    title = "اپتیک، حسگر، نور و کیفیت تصویر",
                    displayOrder = 40,
                    blocks = listOf(block1(), block2(), block3(), block4(), block5(), block6(), block7(), block8(), block9(), block10(), block11(), block12(), block13(), block14(), block15(), block16(), block17(), block18(), block19(), block20(), block21(), block22(), block23(), block24(), block25(), block26(), block27(), block28(), block29(), block30(), block31(), block32(), block33()),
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
        HeadingBlock("block:t423:1", 1, "1", SourceTrace("project:ch28-technical#t423.1", null, null), 2, "اپتیک، حسگر، نور و کیفیت تصویر", "topic_title")

    private fun block2(): ContentBlock =
        CalloutBlock("block:t423:2", 2, "2", SourceTrace("project:ch28-technical#t423.2", null, null), CalloutStyle.NOTE, "متن تکمیلی", "درس فنی تألیف هوش مصنوعی است و جزو منبع اصلی دوره نیست. فرمان‌ها روی تجهیز واقعی آزمایش نشده‌اند و آزمون‌ها سؤال رسمی افتا نیستند.", emptyList())

    private fun block3(): ContentBlock =
        HeadingBlock("block:t423:3", 3, "3", SourceTrace("project:ch28-technical#t423.3", null, null), 2, "زنجیره تشکیل تصویر", "section_heading")

    private fun block4(): ContentBlock =
        ParagraphBlock("block:t423:4", 4, "4", SourceTrace("project:ch28-technical#t423.4", null, null), "نور از صحنه به لنز می‌رسد، روی حسگر CMOS به بار الکتریکی تبدیل می‌شود، تقویت و دیجیتال می‌شود و پردازنده تصویر (ISP) رنگ، نویز و روشنایی را تنظیم می‌کند. هر ضعف در ابتدای زنجیره در انتها قابل جبران نیست: تصویری که نور یا Pixel کافی نداشته، با Zoom دیجیتال جزئیات تازه پیدا نمی‌کند.")

    private fun block5(): ContentBlock =
        ParagraphBlock("block:t423:5", 5, "5", SourceTrace("project:ch28-technical#t423.5", null, null), "اندازه حسگر با نام‌هایی مانند 1/2.8 اینچ بیان می‌شود که قطر واقعی نیست. در تعداد Pixel برابر، حسگر بزرگ‌تر Pixel بزرگ‌تری دارد، نور بیشتری جمع می‌کند و در شب معمولاً نویز کمتری می‌دهد. به همین دلیل دوربین 8MP لزوماً در شب بهتر از 2MP نیست.")

    private fun block6(): ContentBlock =
        HeadingBlock("block:t423:6", 6, "6", SourceTrace("project:ch28-technical#t423.6", null, null), 2, "فاصله کانونی و میدان دید", "section_heading")

    private fun block7(): ContentBlock =
        CodeBlock("block:t423:7", 7, "7", SourceTrace("project:ch28-technical#t423.7", null, null), "HFOV = 2 x atan( sensor_width / (2 x f) )\nScene width  W = distance x sensor_width / f")

    private fun block8(): ContentBlock =
        ParagraphBlock("block:t423:8", 8, "8", SourceTrace("project:ch28-technical#t423.8", null, null), "فاصله کانونی بلندتر یعنی زاویه بسته‌تر و جزئیات بیشتر در فاصله دور. لنز Varifocal فاصله کانونی قابل تنظیم دارد و پس از تغییر باید دوباره Focus شود. لنز خیلی باز اعوجاج بشکه‌ای دارد و فرمول ساده را در لبه‌ها دقیق نمی‌گذارد.")

    private fun block9(): ContentBlock =
        CalloutBlock("block:t423:9", 9, "9", SourceTrace("project:ch28-technical#t423.9", null, null), CalloutStyle.EXAMPLE, "مثال: حسگر با عرض حدود ۵٫۶ میلی‌متر و لنز ۴ میلی‌متر", "HFOV = 2 × atan(5.6/8) ≈ ۷۰ درجه. در فاصله ۱۰ متر عرض صحنه حدود ۱۴ متر است.", emptyList())

    private fun block10(): ContentBlock =
        HeadingBlock("block:t423:10", 10, "10", SourceTrace("project:ch28-technical#t423.10", null, null), 2, "Pixel Density و DORI", "section_heading")

    private fun block11(): ContentBlock =
        ParagraphBlock("block:t423:11", 11, "11", SourceTrace("project:ch28-technical#t423.11", null, null), "معیار طراحی «چند Pixel روی هر متر از صحنه می‌افتد» است: PPM = تعداد Pixel افقی ÷ عرض صحنه (متر). مدل DORI در EN/IEC 62676-4 ویرایش ۲۰۱۴ چهار سطح دارد. ویرایش ۲۰۲۵، طبق منابع ثانویه، آن را با سطح‌بندی ریزتر (OODPCVS) جایگزین کرده است؛ برای آزمون هر دو نام را بشناسید.")

    private fun block12(): ContentBlock =
        TableBlock("block:t423:12", 12, "12", SourceTrace("project:ch28-technical#t423.12", null, null), listOf(
            listOf(TableCell("سطح DORI", true, 1, 1), TableCell("PPM", true, 1, 1), TableCell("بیشینه عرض صحنه با ۲۵۶۰ Pixel", true, 1, 1), TableCell("فاصله در مثال لنز ۴ میلی‌متر", true, 1, 1)),
            listOf(TableCell("Detect (تشخیص حضور)", false, 1, 1), TableCell("25", false, 1, 1), TableCell("۱۰۲ متر", false, 1, 1), TableCell("۷۳ متر", false, 1, 1)),
            listOf(TableCell("Observe (مشاهده)", false, 1, 1), TableCell("63", false, 1, 1), TableCell("۴۱ متر", false, 1, 1), TableCell("۲۹ متر", false, 1, 1)),
            listOf(TableCell("Recognize (بازشناسی آشنا)", false, 1, 1), TableCell("125", false, 1, 1), TableCell("۲۰ متر", false, 1, 1), TableCell("۱۵ متر", false, 1, 1)),
            listOf(TableCell("Identify (احراز هویت)", false, 1, 1), TableCell("250", false, 1, 1), TableCell("۱۰ متر", false, 1, 1), TableCell("۷ متر", false, 1, 1)),
        ))

    private fun block13(): ContentBlock =
        ParagraphBlock("block:t423:13", 13, "13", SourceTrace("project:ch28-technical#t423.13", null, null), "این فاصله‌ها نظری‌اند. تاری حرکت، فشرده‌سازی، زاویه زیاد از بالا، ضدنور و تاریکی آن‌ها را کم می‌کنند. PPM را باید در محل سوژه حساب کرد، نه در وسط تصویر دلخواه، و پذیرش را با تصویر ضبط‌شده سنجید.")

    private fun block14(): ContentBlock =
        HeadingBlock("block:t423:14", 14, "14", SourceTrace("project:ch28-technical#t423.14", null, null), 2, "سه اهرم نوردهی", "section_heading")

    private fun block15(): ContentBlock =
        TableBlock("block:t423:15", 15, "15", SourceTrace("project:ch28-technical#t423.15", null, null), listOf(
            listOf(TableCell("اهرم", true, 1, 1), TableCell("افزایش نور", true, 1, 1), TableCell("هزینه", true, 1, 1)),
            listOf(TableCell("Aperture (عدد F کوچک‌تر)", false, 1, 1), TableCell("F1.0 حدود ۴ برابر F2.0 نور می‌دهد", false, 1, 1), TableCell("عمق میدان کم‌تر", false, 1, 1)),
            listOf(TableCell("Shutter کندتر", false, 1, 1), TableCell("نور متناسب با زمان", false, 1, 1), TableCell("Motion Blur", false, 1, 1)),
            listOf(TableCell("Gain / AGC", false, 1, 1), TableCell("سیگنال را تقویت می‌کند، نور تازه نمی‌آورد", false, 1, 1), TableCell("نویز و Bitrate بیشتر", false, 1, 1)),
        ))

    private fun block16(): ContentBlock =
        CodeBlock("block:t423:16", 16, "16", SourceTrace("project:ch28-technical#t423.16", null, null), "Motion blur = object speed x exposure time\n60 km/h = 16.7 m/s\n1/25 s  -> 67 cm      1/500 s -> 3.3 cm      1/1000 s -> 1.7 cm")

    private fun block17(): ContentBlock =
        ParagraphBlock("block:t423:17", 17, "17", SourceTrace("project:ch28-technical#t423.17", null, null), "خودرویی که در 1/25 ثانیه ۶۷ سانتی‌متر جابه‌جا می‌شود پلاک ناخوانا دارد، حتی با دوربین 8MP. ولی رفتن از 1/25 به 1/500 نور ورودی را ۲۰ برابر کم می‌کند؛ پس دوربین پلاک‌خوان IR قوی و تنظیم اختصاصی می‌خواهد و معمولاً نمی‌تواند هم‌زمان نمای عمومی خوبی بدهد. با برق ۵۰ هرتز، Shutter برابر 1/100 یا مضرب مناسب، Flicker لامپ‌ها را کم می‌کند.")

    private fun block18(): ContentBlock =
        HeadingBlock("block:t423:18", 18, "18", SourceTrace("project:ch28-technical#t423.18", null, null), 2, "Day/Night و IR", "section_heading")

    private fun block19(): ContentBlock =
        ParagraphBlock("block:t423:19", 19, "19", SourceTrace("project:ch28-technical#t423.19", null, null), "حسگر به فروسرخ نزدیک حساس است. در روز فیلتر IR-Cut جلوی آن است تا رنگ درست بماند و در شب کنار می‌رود. چون IR در نقطه دیگری کانونی می‌شود، لنز معمولی ممکن است شب تار شود (Focus Shift)؛ لنز IR-Corrected این را کم می‌کند. شدت نور از منبع نقطه‌ای تقریباً با مربع فاصله افت می‌کند: دو برابر فاصله، حدود یک‌چهارم نور.")

    private fun block20(): ContentBlock =
        ParagraphBlock("block:t423:20", 20, "20", SourceTrace("project:ch28-technical#t423.20", null, null), "سفید شدن تصویر شب معمولاً از بازتاب IR است: دیوار نزدیک، تار عنکبوت، باران یا حباب Dome که به لاستیک دور لنز نچسبیده. Thermal (حدود ۸ تا ۱۴ میکرومتر) تابش حرارتی را می‌بیند؛ برای کشف نفوذ عالی است ولی هویت چهره و پلاک را نمی‌دهد.")

    private fun block21(): ContentBlock =
        HeadingBlock("block:t423:21", 21, "21", SourceTrace("project:ch28-technical#t423.21", null, null), 2, "WDR، BLC و HLC", "section_heading")

    private fun block22(): ContentBlock =
        ParagraphBlock("block:t423:22", 22, "22", SourceTrace("project:ch28-technical#t423.22", null, null), "درِ ورودی رو به خیابان اختلاف روشنایی بسیار زیادی دارد. WDR چند نوردهی را ترکیب می‌کند؛ روی سوژه متحرک گاهی سایه دوتایی می‌سازد. BLC کل تصویر را برای روشن شدن سوژه ضدنور تنظیم می‌کند و پس‌زمینه می‌سوزد. HLC نقاط بسیار روشن مانند چراغ خودرو را مهار می‌کند. مقدار dB تبلیغی سازنده‌ها با هم الزاماً قابل مقایسه نیست.")

    private fun block23(): ContentBlock =
        HeadingBlock("block:t423:23", 23, "23", SourceTrace("project:ch28-technical#t423.23", null, null), 2, "تحلیل خرابی", "section_heading")

    private fun block24(): ContentBlock =
        TableBlock("block:t423:24", 24, "24", SourceTrace("project:ch28-technical#t423.24", null, null), listOf(
            listOf(TableCell("نشانه", true, 1, 1), TableCell("علت محتمل", true, 1, 1), TableCell("آزمون", true, 1, 1)),
            listOf(TableCell("روز واضح، شب تار", false, 1, 1), TableCell("Focus Shift یا Shutter کند", false, 1, 1), TableCell("سوژه ساکن و متحرک را جدا بسنجید", false, 1, 1)),
            listOf(TableCell("رنگ صورتی در روز", false, 1, 1), TableCell("گیر کردن IR-Cut", false, 1, 1), TableCell("صدای رله و تغییر دستی حالت", false, 1, 1)),
            listOf(TableCell("چهره سیاه جلوی در", false, 1, 1), TableCell("Dynamic Range", false, 1, 1), TableCell("WDR و جابه‌جایی زاویه", false, 1, 1)),
            listOf(TableCell("رد پشت فرد متحرک", false, 1, 1), TableCell("DNR زیاد یا Shutter کند", false, 1, 1), TableCell("کاهش DNR و مقایسه", false, 1, 1)),
        ))

    private fun block25(): ContentBlock =
        HeadingBlock("block:t423:25", 25, "25", SourceTrace("project:ch28-technical#t423.25", null, null), 2, "آزمون", "section_heading")

    private fun block26(): ContentBlock =
        QuizBlock("block:t423:26", 26, "26", SourceTrace("project:ch28-technical#t423.26", null, null), "quiz:t423:1")

    private fun block27(): ContentBlock =
        QuizBlock("block:t423:27", 27, "27", SourceTrace("project:ch28-technical#t423.27", null, null), "quiz:t423:2")

    private fun block28(): ContentBlock =
        QuizBlock("block:t423:28", 28, "28", SourceTrace("project:ch28-technical#t423.28", null, null), "quiz:t423:3")

    private fun block29(): ContentBlock =
        QuizBlock("block:t423:29", 29, "29", SourceTrace("project:ch28-technical#t423.29", null, null), "quiz:t423:4")

    private fun block30(): ContentBlock =
        QuizBlock("block:t423:30", 30, "30", SourceTrace("project:ch28-technical#t423.30", null, null), "quiz:t423:5")

    private fun block31(): ContentBlock =
        QuizBlock("block:t423:31", 31, "31", SourceTrace("project:ch28-technical#t423.31", null, null), "quiz:t423:6")

    private fun block32(): ContentBlock =
        ParagraphBlock("block:t423:32", 32, "32", SourceTrace("project:ch28-technical#t423.32", null, null), "پرسش تشریحی: برای ورودی ۴ متری که باید چهره افراد قابل شناسایی باشد، طراحی و آزمون پذیرش را بنویسید.")

    private fun block33(): ContentBlock =
        CalloutBlock("block:t423:33", 33, "33", SourceTrace("project:ch28-technical#t423.33", null, null), CalloutStyle.DISCLOSURE, "پاسخ نمونه", "سطح هدف Identify یعنی حدود 250 PPM؛ برای عرض ۴ متر دست‌کم ۱۰۰۰ Pixel افقی لازم است، پس 2MP کافی است. لنز را طوری انتخاب می‌کنم که عرض صحنه در محل عبور حدود ۴ متر باشد، ارتفاع را کم می‌گیرم تا زاویه چهره مناسب بماند، برای ضدنور WDR و برای حرکت Shutter مناسب تنظیم می‌کنم. پذیرش: عبور آزمایشی روز، شب و ظهر ضدنور و بررسی تصویر ضبط‌شده.", emptyList())

    private fun quiz1(): AcademyQuiz =
        AcademyQuiz("quiz:t423:1", SourceTrace("project:ch28-technical#t423.quiz1", null, null), "t423", 1, "دوربینی با ۱۹۲۰ Pixel افقی باید سطح Identify (برابر 250 PPM) بدهد. بیشینه عرض صحنه؟", listOf("حدود ۷٫۷ متر", "حدود ۱۵ متر", "حدود ۲۵ متر", "حدود ۳٫۸ متر"), listOf(0), "۱۹۲۰÷۲۵۰=۷٫۶۸.")

    private fun quiz2(): AcademyQuiz =
        AcademyQuiz("quiz:t423:2", SourceTrace("project:ch28-technical#t423.quiz2", null, null), "t423", 2, "پلاک خودروی متحرک در شب محو است ولی پلاک خودروی ایستاده خواناست. نخستین تنظیم؟", listOf("افزایش مدت نگهداری آرشیو", "افزایش Gain با همان Shutter کند", "کاهش فاصله کانونی لنز", "Shutter سریع‌تر همراه با IR کافی"), listOf(3), "مشکل تاری حرکت است.")

    private fun quiz3(): AcademyQuiz =
        AcademyQuiz("quiz:t423:3", SourceTrace("project:ch28-technical#t423.quiz3", null, null), "t423", 3, "با حفظ حسگر، تغییر لنز از ۴ به ۸ میلی‌متر در فاصله ثابت چه می‌کند؟", listOf("عرض صحنه دو برابر می‌شود", "عرض صحنه تقریباً نصف می‌شود", "PPM تقریباً نصف می‌شود", "نور شب چهار برابر می‌شود"), listOf(1), "W = D × w / f.")

    private fun quiz4(): AcademyQuiz =
        AcademyQuiz("quiz:t423:4", SourceTrace("project:ch28-technical#t423.quiz4", null, null), "t423", 4, "کدام مورد نور واقعی بیشتری به حسگر نمی‌رساند؟", listOf("عدد F کوچک‌تر", "Shutter کندتر", "افزودن IR مناسب", "افزایش Gain"), listOf(3), "Gain نویز و سیگنال را با هم تقویت می‌کند.")

    private fun quiz5(): AcademyQuiz =
        AcademyQuiz("quiz:t423:5", SourceTrace("project:ch28-technical#t423.quiz5", null, null), "t423", 5, "تصویر روز درست است ولی شب دوربین Dome هاله سفید دارد. محتمل‌ترین علت؟", listOf("پر شدن دیسک دستگاه ضبط", "بازتاب IR درون یا نزدیک حباب", "کوتاه بودن GOP دوربین", "اشتباه بودن VLAN پورت"), listOf(1), "IR به مانع نزدیک می‌خورد و برمی‌گردد.")

    private fun quiz6(): AcademyQuiz =
        AcademyQuiz("quiz:t423:6", SourceTrace("project:ch28-technical#t423.quiz6", null, null), "t423", 6, "برای کشف نفوذ در تاریکی مطلق و مسافت زیاد کدام فناوری مناسب‌تر است؟", listOf("Thermal", "HLC", "Digital Zoom", "WDR"), listOf(0), "به نور مرئی نیاز ندارد ولی هویت نمی‌دهد.")
}
