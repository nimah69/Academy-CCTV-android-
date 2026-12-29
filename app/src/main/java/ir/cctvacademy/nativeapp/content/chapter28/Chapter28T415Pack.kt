// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T415Pack : NativeContentPack {
    override val id: String = "chapter-28-t415"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t415"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t415", sourceHtmlId = "lesson-32", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-32", "lesson-32", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 32", learningNumber = 32, title = "اپتیک، حسگر، نور و معیارهای تصویر (DORI و OODPCVS)", displayOrder = 32,
                blocks = listOf(
                ParagraphBlock("block:t415:1", 1, "1", SourceTrace("#lesson-32/body/1", null, null), "کیفیت قابل‌استفاده‌ی تصویر حاصل زنجیره‌ی صحنه، نور، لنز، حسگر، پردازش، فشرده‌سازی و نمایش است. «تعداد مگاپیکسل» فقط یکی از حلقه‌هاست. تراکم پیکسلی (Pixel Density، پیکسل بر متر در صفحه‌ی هدف) ابزار تبدیل نیاز عملیاتی به مشخصه‌ی قابل آزمون است، اما جای آزمون میدانی را نمی‌گیرد."),
                HeadingBlock("block:t415:2", 2, "2", SourceTrace("#lesson-32/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t415:3", 3, "3", SourceTrace("#lesson-32/body/3", null, null), ordered = false, items = listOf("فاصله‌ی کانونی (Focal Length)، اندازه‌ی حسگر و میدان دید (FOV)", "دیافراگم (Aperture، عدد f) و عمق میدان؛ عدد f کوچک‌تر نور بیشتر و عمق میدان کمتر", "سرعت شاتر (Shutter Speed): شاتر کند تصویر شب را روشن‌تر و سوژه‌ی متحرک را محو می‌کند", "محدوده‌ی دینامیکی گسترده (WDR)، جبران نور پس‌زمینه (BLC/HLC) و روشنایی فروسرخ (IR)", "بازتاب IR از دیوار، حباب یا تار عنکبوت و افت روشنایی با فاصله", "سطح در IEC 62676-4:2025", "px/m", "نزدیک‌ترین عدد در DORI (ویرایش ۲۰۱۴)", "Overview", "۲۰", "Detect ≈ ۲۵", "Outline", "۴۰", "—", "Discern", "۸۰", "Observe ≈ ۶۲٫۵", "Perceive", "۱۲۵", "Recognize ≈ ۱۲۵", "Characterise", "۲۵۰", "Identify ≈ ۲۵۰", "Validate", "۵۰۰", "—", "Scrutinise", "۱۵۰۰", "—", "ستون سوم فقط نزدیکی عددی است، نه برابری کارکرد: برخی منابع سازندگان شناسایی قطعی فرد را در مدل جدید در سطح Validate (۵۰۰) می‌گذارند، نه ۲۵۰. قرارداد موجود ممکن است هنوز DORI را خواسته باشد؛ ویرایش مرجع قرارداد را احراز کنید و متن خود استاندارد را ملاک بگیرید. اعداد این جدول از منابع ثانویه‌ی سازندگان و طراحان گردآوری شده و پیش از درج در قرارداد باید با متن رسمی تطبیق داده شود.", "مثال محاسباتی: عرض مجاز صحنه و فاصله‌ی کانونی", "برای سطح ۲۵۰ px/m با تصویر ۱۹۲۰ پیکسلی: عرض صحنه حداکثر ۱۹۲۰÷۲۵۰ = ۷٫۶۸ متر. تخمین فاصله‌ی کانونی: f ≈ عرض حسگر × فاصله ÷ عرض صحنه؛ با حسگر به عرض ۵٫۴ میلی‌متر، فاصله‌ی ۱۰ متر و عرض ۴ متر، f حدود ۱۳٫۵ میلی‌متر است. اعوجاج لنز و زاویه‌ی نصب در این تخمین نیست.")),
                HeadingBlock("block:t415:35", 35, "35", SourceTrace("#lesson-32/body/35", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t415:36", 36, "36", SourceTrace("#lesson-32/body/36", null, null), ordered = true, items = listOf("هدف هر صحنه را با سطح جزئیات و محل صفحه‌ی هدف بنویس", "تراکم و عرض صحنه را محاسبه کن", "در روز، شب، ضدنور و با سوژه‌ی متحرک تصویر ضبط‌شده بگیر", "بازپخش ضبط را ارزیابی کن، نه فقط تصویر زنده", "شرایط آزمون و محدودیت‌ها را ثبت کن")),
                HeadingBlock("block:t415:41", 41, "41", SourceTrace("#lesson-32/body/41", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t415:42", 42, "42", SourceTrace("#lesson-32/body/42", null, null), ordered = false, items = listOf("انتخاب دوربین فقط با مگاپیکسل", "آزمون فقط در نور روز و روی تصویر زنده", "یکی دانستن تراکم پیکسلی محاسبه‌شده با شناسایی تضمینی")),
                HeadingBlock("block:t415:45", 45, "45", SourceTrace("#lesson-32/body/45", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t415:46", 46, "46", SourceTrace("#lesson-32/body/46", null, null), "quiz:t415:1"),
                HeadingBlock("block:t415:53", 53, "53", SourceTrace("#lesson-32/body/53", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t415:54", 54, "54", SourceTrace("#lesson-32/body/54", null, null), "تصویر دوربین ۱۹۲۰ پیکسل عرض دارد و عرض صحنه در صفحه‌ی هدف ۱۵٫۳۶ متر است. تراکم متوسط چقدر است؟"),
                ParagraphBlock("block:t415:55", 55, "55", SourceTrace("#lesson-32/body/55", null, null), "۱۲۵ px/m"),
                ParagraphBlock("block:t415:56", 56, "56", SourceTrace("#lesson-32/body/56", null, null), "۲۵۰ px/m"),
                ParagraphBlock("block:t415:57", 57, "57", SourceTrace("#lesson-32/body/57", null, null), "۶۲ px/m"),
                ParagraphBlock("block:t415:58", 58, "58", SourceTrace("#lesson-32/body/58", null, null), "۵۰۰ px/m"),
                HeadingBlock("block:t415:59", 59, "59", SourceTrace("#lesson-32/body/59", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t415:60", 60, "60", SourceTrace("#lesson-32/body/60", null, null), "پاسخ صحیح: گزینه الف. ۱۹۲۰÷۱۵٫۳۶ = ۱۲۵."),
                HeadingBlock("block:t415:61", 61, "61", SourceTrace("#lesson-32/body/61", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t415:62", 62, "62", SourceTrace("#lesson-32/body/62", null, null), "کدام گزاره درباره‌ی WDR درست است؟"),
                ParagraphBlock("block:t415:63", 63, "63", SourceTrace("#lesson-32/body/63", null, null), "باید همیشه و روی همه‌ی دوربین‌ها روشن باشد تا کیفیت یکسان بماند و زمان بازرسی لازم ندارد"),
                ParagraphBlock("block:t415:64", 64, "64", SourceTrace("#lesson-32/body/64", null, null), "برای صحنه با اختلاف شدید روشنایی مفید است و باید با حرکت واقعی آزموده شود"),
                ParagraphBlock("block:t415:65", 65, "65", SourceTrace("#lesson-32/body/65", null, null), "با روشن‌کردن آن دیگر به نورپردازی شبانه و IR نیازی نیست"),
                ParagraphBlock("block:t415:66", 66, "66", SourceTrace("#lesson-32/body/66", null, null), "تراکم پیکسلی روی هدف را در صحنه‌ی ضدنور تقریباً دو برابر می‌کند"),
                HeadingBlock("block:t415:67", 67, "67", SourceTrace("#lesson-32/body/67", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t415:68", 68, "68", SourceTrace("#lesson-32/body/68", null, null), "پاسخ صحیح: گزینه ب. WDR ممکن است در حرکت اثر جانبی ایجاد کند؛ اثرش باید در صحنه سنجیده شود."),
                HeadingBlock("block:t415:69", 69, "69", SourceTrace("#lesson-32/body/69", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t415:70", 70, "70", SourceTrace("#lesson-32/body/70", null, null), "پیمانکار می‌گوید دوربین ۸ مگاپیکسل است پس چهره قابل شناسایی است. پاسخ شما؟"),
                ParagraphBlock("block:t415:71", 71, "71", SourceTrace("#lesson-32/body/71", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t415:72", 72, "72", SourceTrace("#lesson-32/body/72", null, null), "مگاپیکسل به‌تنهایی کافی نیست. عرض صحنه در صفحه‌ی هدف و تراکم حاصل را محاسبه می‌کنم، سپس در شرایط نور و حرکت مصوب از تصویر ضبط‌شده آزمون می‌گیرم و نتیجه را به همان شرایط محدود می‌کنم."),
                HeadingBlock("block:t415:73", 73, "73", SourceTrace("#lesson-32/body/73", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t415:74", 74, "74", SourceTrace("#lesson-32/body/74", null, null), "سطح هدف و صفحه‌ی هدف مشخص است"),
                ChecklistBlock("block:t415:75", 75, "75", SourceTrace("#lesson-32/body/75", null, null), "نمونه‌ی ضبط روز و شب پیوست است"),
                ChecklistBlock("block:t415:76", 76, "76", SourceTrace("#lesson-32/body/76", null, null), "شاتر و نرخ فریم با سرعت سوژه متناسب است"),
                ChecklistBlock("block:t415:77", 77, "77", SourceTrace("#lesson-32/body/77", null, null), "محل تابش IR و منابع نور مزاحم بررسی شده"),
                ParagraphBlock("block:t415:78", 78, "78", SourceTrace("#lesson-32/body/78", null, null), "مراجع مرتبط (شماره‌ی بند ذکر نشده است): IEC 62676-4:2025؛ IEC 62676-5 (کیفیت تصویر دوربین).")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t415:1", source = SourceTrace("#lesson-32/body/46", null, null), topicId = "t415", ordinalInTopic = 1, question = "تصویر شب روشن است ولی پلاک خودروی متحرک محو ثبت می‌شود. محتمل‌ترین موضوع برای بررسی نخست کدام است؟", options = listOf("سرعت شاتر کند", "مدت نگهداری کوتاه آرشیو روی ضبط‌کننده", "تعداد زیاد حساب‌های کاربری هم‌زمان", "ظرفیت ناکافی دیسک برای ضبط شبانه"), correctOptionIndexes = listOf(0), explanation = "پاسخ صحیح: گزینه الف. شاتر کند نور بیشتری جمع می‌کند اما حرکت را محو می‌کند. سایر گزینه‌ها بر وضوح یک فریم اثر مستقیم ندارند.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
