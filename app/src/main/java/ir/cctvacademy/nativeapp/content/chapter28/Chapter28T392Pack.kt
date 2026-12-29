// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T392Pack : NativeContentPack {
    override val id: String = "chapter-28-t392"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t392"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t392", sourceHtmlId = "lesson-9", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-9", "lesson-9", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 9", learningNumber = 9, title = "طراحی پوشش تصویری و ارزیابی کیفیت تصویر", displayOrder = 9,
                blocks = listOf(
                ParagraphBlock("block:t392:1", 1, "1", SourceTrace("#lesson-9/body/1", null, null), "پوشش تصویری باید از هدف عملیاتی هر نقطه استخراج شود. میدان دید، زاویه نصب، فاصله سوژه، وضوح مؤثر، نور روز و شب، نور پس‌زمینه، بازتاب، حرکت و موانع بر نتیجه اثر دارند. تعداد دوربین به‌تنهایی نشان‌دهنده کفایت پوشش نیست. کارشناس باید امکان استفاده از تصویر را در سناریوی واقعی بررسی کند."),
                HeadingBlock("block:t392:2", 2, "2", SourceTrace("#lesson-9/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t392:3", 3, "3", SourceTrace("#lesson-9/body/3", null, null), ordered = false, items = listOf("تعریف هدف تصویربرداری برای هر ناحیه", "بررسی میدان دید، نقاط کور و موانع", "ارزیابی شرایط نور و تغییرات محیطی", "آزمون تصویر در زمان‌ها و شرایط مرتبط", "ثبت محدودیت‌ها و ریسک اتکا به تصویر")),
                HeadingBlock("block:t392:8", 8, "8", SourceTrace("#lesson-9/body/8", null, null), 3, "تمرین کارشناسی", "section_heading"),
                ParagraphBlock("block:t392:9", 9, "9", SourceTrace("#lesson-9/body/9", null, null), "دوربینی ورودی را نشان می‌دهد اما به دلیل نور پس‌زمینه، جزئیات چهره قابل تشخیص نیست. گزارش باید هدف مورد انتظار، شرایط آزمون، نتیجه و گزینه اصلاحی را بیان کند."),
                ParagraphBlock("block:t392:10", 10, "10", SourceTrace("#lesson-9/body/10", null, null), "خروجی مورد انتظار: نقشه پوشش، گزارش نقاط کور و نتایج آزمون کیفیت."),
                ParagraphBlock("block:t392:11", 11, "11", SourceTrace("#lesson-9/body/11", null, null), "معیارهای DORI و OODPCVS، اپتیک و نور: درس ۳۲."),
                HeadingBlock("block:t392:12", 12, "12", SourceTrace("#lesson-9/body/12", null, null), 3, "توسعه تخصصی درس و روش کارشناسی", "section_heading"),
                ParagraphBlock("block:t392:13", 13, "13", SourceTrace("#lesson-9/body/13", null, null), "زاویه افقی لنز و فاصله تا صفحه هدف، عرض تقریبی صحنه را تعیین می‌کنند؛ اما اعوجاج، زاویه نصب، پرسپکتیو، نور و حرکت بر جزئیات اثر دارند. هدف باید برای هر ناحیه مشخص باشد: مشاهده، تشخیص، تمایز یا شناسایی. تراکم پیکسلی جهان‌شمول بدون سناریو معیار کافی نیست."),
                HeadingBlock("block:t392:14", 14, "14", SourceTrace("#lesson-9/body/14", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t392:15", 15, "15", SourceTrace("#lesson-9/body/15", null, null), ordered = true, items = listOf("هدف تصویر را تعریف کن", "فاصله و زاویه و موانع را برداشت کن", "میدان دید را برآورد کن", "تراکم نظری را محاسبه و با تصویر واقعی اعتبارسنجی کن", "روز، شب و حرکت را آزمون کن.", "مثال محاسباتی میدان دید", "اگر فاصله تا صفحه هدف ۲۰ متر و زاویه افقی ۹۰ درجه باشد: W=2×d×tan(θ/2)=2×20×tan(45°)=۴۰ متر. با عرض تصویر ۳۸۴۰ پیکسل، تراکم متوسط نظری ۹۶ پیکسل بر متر است. این میانگین هندسی اثبات‌کننده شناسایی نیست؛ نور، حرکت، پرسپکتیو، فوکوس و فشرده‌سازی باید آزموده شوند.")),
                HeadingBlock("block:t392:22", 22, "22", SourceTrace("#lesson-9/body/22", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t392:23", 23, "23", SourceTrace("#lesson-9/body/23", null, null), ordered = false, items = listOf("برابر دانستن پوشش هندسی با شناسایی", "نادیده‌گرفتن نور پس‌زمینه.")),
                HeadingBlock("block:t392:25", 25, "25", SourceTrace("#lesson-9/body/25", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t392:26", 26, "26", SourceTrace("#lesson-9/body/26", null, null), "quiz:t392:1"),
                HeadingBlock("block:t392:33", 33, "33", SourceTrace("#lesson-9/body/33", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t392:34", 34, "34", SourceTrace("#lesson-9/body/34", null, null), "چرا تراکم پیکسلی متوسط کافی نیست؟"),
                ParagraphBlock("block:t392:35", 35, "35", SourceTrace("#lesson-9/body/35", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t392:36", 36, "36", SourceTrace("#lesson-9/body/36", null, null), "توزیع پیکسل در عمق، زاویه سوژه، نور، حرکت، فوکوس و فشرده‌سازی بر جزئیات مؤثرند."),
                HeadingBlock("block:t392:37", 37, "37", SourceTrace("#lesson-9/body/37", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t392:38", 38, "38", SourceTrace("#lesson-9/body/38", null, null), "هدف هر دوربین نوشته شده"),
                ChecklistBlock("block:t392:39", 39, "39", SourceTrace("#lesson-9/body/39", null, null), "نقاط کور روی نقشه است"),
                ChecklistBlock("block:t392:40", 40, "40", SourceTrace("#lesson-9/body/40", null, null), "نمونه‌ی ضبط روز و شب موجود است")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t392:1", source = SourceTrace("#lesson-9/body/26", null, null), topicId = "t392", ordinalInTopic = 1, question = "فاصله ۲۰ متر و زاویه افقی ۹۰ درجه؛ عرض تقریبی صحنه چقدر است؟", options = listOf("۲۰ متر.", "۹۰ متر.", "۸۰ متر.", "۴۰ متر."), correctOptionIndexes = listOf(3), explanation = "پاسخ صحیح: گزینه د. W=2×d×tan(θ/2)=40m. این فقط تخمین هندسی است، نه اثبات قابلیت شناسایی.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
