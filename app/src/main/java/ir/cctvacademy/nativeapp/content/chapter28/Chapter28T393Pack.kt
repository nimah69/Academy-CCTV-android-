// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T393Pack : NativeContentPack {
    override val id: String = "chapter-28-t393"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t393"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t393", sourceHtmlId = "lesson-10", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-10", "lesson-10", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 10", learningNumber = 10, title = "طراحی ذخیره‌سازی، نگهداری و ظرفیت", displayOrder = 10,
                blocks = listOf(
                ParagraphBlock("block:t393:1", 1, "1", SourceTrace("#lesson-10/body/1", null, null), "ظرفیت ذخیره‌سازی تابع تعداد جریان‌ها، نرخ داده، شیوه ضبط، مدت نگهداری، ساعات فعالیت، تغییرات صحنه و سربار سامانه است. مدت نگهداری باید از نیاز عملیاتی، قرارداد و الزامات معتبر سازمانی استخراج شود؛ نباید عددی ثابت و بدون مبنا تجویز شود. طراحی باید ظرفیت واقعی، رشد آتی و رفتار هنگام کمبود فضا را بررسی کند."),
                HeadingBlock("block:t393:2", 2, "2", SourceTrace("#lesson-10/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t393:3", 3, "3", SourceTrace("#lesson-10/body/3", null, null), ordered = false, items = listOf("ثبت تعداد جریان‌ها و الگوی ضبط موردنیاز", "تعیین مدت نگهداری بر اساس مبنای مصوب", "برآورد ظرفیت با فرضیات شفاف و حاشیه رشد", "بررسی رفتار سامانه هنگام پرشدن فضای ذخیره‌سازی", "آزمون بازیابی و دسترسی به بازه‌های موردنیاز")),
                HeadingBlock("block:t393:8", 8, "8", SourceTrace("#lesson-10/body/8", null, null), 3, "تمرین کارشناسی", "section_heading"),
                ParagraphBlock("block:t393:9", 9, "9", SourceTrace("#lesson-10/body/9", null, null), "ذخیره‌سازی برای مدت اعلام‌شده کافی نیست. کارشناس باید اختلاف ظرفیت طراحی و عملکرد واقعی را اندازه‌گیری و فرضیات محاسبه را بازبینی کند."),
                ParagraphBlock("block:t393:10", 10, "10", SourceTrace("#lesson-10/body/10", null, null), "خروجی مورد انتظار: محاسبات ظرفیت، مبانی نگهداری و نتایج آزمون بازیابی."),
                ParagraphBlock("block:t393:11", 11, "11", SourceTrace("#lesson-10/body/11", null, null), "RAID و تفاوت TB با TiB: درس ۳۷."),
                HeadingBlock("block:t393:12", 12, "12", SourceTrace("#lesson-10/body/12", null, null), 3, "توسعه تخصصی درس و روش کارشناسی", "section_heading"),
                ParagraphBlock("block:t393:13", 13, "13", SourceTrace("#lesson-10/body/13", null, null), "حجم ذخیره‌سازی تابع نرخ بیت واقعی، مدت و الگوی ضبط است. فرمول پایه: بایت = مجموع نرخ بیت × مدت ثانیه ÷ ۸. ظرفیت خام با ظرفیت قابل استفاده برابر نیست؛ سربار، رزرو، افزونگی، RAID و رشد باید جداگانه لحاظ شوند."),
                HeadingBlock("block:t393:14", 14, "14", SourceTrace("#lesson-10/body/14", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t393:15", 15, "15", SourceTrace("#lesson-10/body/15", null, null), ordered = true, items = listOf("تعداد جریان و نرخ بیت را ثبت کن", "الگوی ضبط را مشخص کن", "مدت مصوب و رشد را اعمال کن", "خام و قابل استفاده را جدا کن", "مدت نگهداری واقعی را با آزمون کنترل کن.", "مثال محاسباتی ظرفیت", "۱۶ دوربین × ۴Mbps = ۶۴Mbps. برای ۳۰ روز ضبط پیوسته: ۶۴×۱٬۰۰۰٬۰۰۰÷۸×۲٬۵۹۲٬۰۰۰ ثانیه ≈ ۲۰٫۷۴ ترابایت ده‌دهی. با حاشیه ۲۰٪ حدود ۲۴٫۹TB ظرفیت قابل استفاده نیاز است. این برآورد هنوز افزونگی، سربار، صوت، فراداده، نرخ متغیر و فضای رزرو را جداگانه لحاظ نکرده است.")),
                HeadingBlock("block:t393:22", 22, "22", SourceTrace("#lesson-10/body/22", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t393:23", 23, "23", SourceTrace("#lesson-10/body/23", null, null), ordered = false, items = listOf("محاسبه از روی وضوح بدون نرخ بیت", "نادیده‌گرفتن RAID و فضای رزرو.")),
                HeadingBlock("block:t393:25", 25, "25", SourceTrace("#lesson-10/body/25", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t393:26", 26, "26", SourceTrace("#lesson-10/body/26", null, null), "quiz:t393:1"),
                HeadingBlock("block:t393:33", 33, "33", SourceTrace("#lesson-10/body/33", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t393:34", 34, "34", SourceTrace("#lesson-10/body/34", null, null), "چرا آزمون نگهداری واقعی لازم است؟"),
                ParagraphBlock("block:t393:35", 35, "35", SourceTrace("#lesson-10/body/35", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t393:36", 36, "36", SourceTrace("#lesson-10/body/36", null, null), "نرخ بیت متغیر، سربار، الگوی ضبط و ظرفیت قابل استفاده باعث اختلاف محاسبه نظری و عملکرد واقعی می‌شوند."),
                HeadingBlock("block:t393:37", 37, "37", SourceTrace("#lesson-10/body/37", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t393:38", 38, "38", SourceTrace("#lesson-10/body/38", null, null), "نرخ بیت واقعی اندازه‌گیری شده"),
                ChecklistBlock("block:t393:39", 39, "39", SourceTrace("#lesson-10/body/39", null, null), "افزونگی و رشد جدا حساب شده"),
                ChecklistBlock("block:t393:40", 40, "40", SourceTrace("#lesson-10/body/40", null, null), "مدت واقعی نگهداری کنترل شده")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t393:1", source = SourceTrace("#lesson-10/body/26", null, null), topicId = "t393", ordinalInTopic = 1, question = "۱۶ دوربین با نرخ ۴Mbps هرکدام برای ۳۰ روز ضبط پیوسته، تقریباً چه حجم خامی تولید می‌کنند؟", options = listOf("۲٫۰۷TB.", "۲۰۷TB.", "۲۰٫۷۴TB ده‌دهی.", "۲۴۹TB."), correctOptionIndexes = listOf(2), explanation = "پاسخ صحیح: گزینه ج. ۶۴Mbps×۲٬۵۹۲٬۰۰۰s÷۸ ≈۲۰٫۷۴TB. با حاشیه ۲۰٪ حدود ۲۴٫۹TB قابل استفاده لازم می‌شود؛ افزونگی و سربار جداست.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
