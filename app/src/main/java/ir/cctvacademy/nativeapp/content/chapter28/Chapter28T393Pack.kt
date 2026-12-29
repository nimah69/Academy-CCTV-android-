// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T393Pack : NativeContentPack {
    override val id: String = "chapter-28-t393"

    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(
                ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t393"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null)),
            ),
            topics = listOf(
                AcademyTopic(
                    id = "t393",
                    sourceHtmlId = "lesson-10",
                    source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-10", "lesson-10", null),
                    chapterGroupId = "group:nav-28",
                    displayLabel = "فصل ۲۸ · موضوع 10",
                    learningNumber = 10,
                    title = "طراحی ذخیره‌سازی، نگهداری و ظرفیت",
                    displayOrder = 10,
                    blocks = listOf(
                ParagraphBlock("block:t393:1", 1, "1", SourceTrace("#lesson-10/body/1", null, null), "ظرفیت ذخیره‌سازی تابع تعداد جریان‌ها، نرخ داده، شیوه ضبط، مدت نگهداری، ساعات فعالیت، تغییرات صحنه و سربار سامانه است. مدت نگهداری باید از نیاز عملیاتی، قرارداد و الزامات معتبر سازمانی استخراج شود؛ نباید عددی ثابت و بدون مبنا تجویز شود. طراحی باید ظرفیت واقعی، رشد آتی و رفتار هنگام کمبود فضا را بررسی کند."),
                HeadingBlock("block:t393:2", 2, "2", SourceTrace("#lesson-10/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ParagraphBlock("block:t393:3", 3, "3", SourceTrace("#lesson-10/body/3", null, null), "ثبت تعداد جریان‌ها و الگوی ضبط موردنیاز"),
                ParagraphBlock("block:t393:4", 4, "4", SourceTrace("#lesson-10/body/4", null, null), "تعیین مدت نگهداری بر اساس مبنای مصوب"),
                ParagraphBlock("block:t393:5", 5, "5", SourceTrace("#lesson-10/body/5", null, null), "برآورد ظرفیت با فرضیات شفاف و حاشیه رشد"),
                ParagraphBlock("block:t393:6", 6, "6", SourceTrace("#lesson-10/body/6", null, null), "بررسی رفتار سامانه هنگام پرشدن فضای ذخیره‌سازی"),
                ParagraphBlock("block:t393:7", 7, "7", SourceTrace("#lesson-10/body/7", null, null), "آزمون بازیابی و دسترسی به بازه‌های موردنیاز"),
                HeadingBlock("block:t393:8", 8, "8", SourceTrace("#lesson-10/body/8", null, null), 3, "تمرین کارشناسی", "section_heading"),
                ParagraphBlock("block:t393:9", 9, "9", SourceTrace("#lesson-10/body/9", null, null), "ذخیره‌سازی برای مدت اعلام‌شده کافی نیست. کارشناس باید اختلاف ظرفیت طراحی و عملکرد واقعی را اندازه‌گیری و فرضیات محاسبه را بازبینی کند."),
                ParagraphBlock("block:t393:10", 10, "10", SourceTrace("#lesson-10/body/10", null, null), "خروجی مورد انتظار: محاسبات ظرفیت، مبانی نگهداری و نتایج آزمون بازیابی."),
                ParagraphBlock("block:t393:11", 11, "11", SourceTrace("#lesson-10/body/11", null, null), "RAID و تفاوت TB با TiB: درس ۳۷."),
                HeadingBlock("block:t393:12", 12, "12", SourceTrace("#lesson-10/body/12", null, null), 3, "توسعه تخصصی درس و روش کارشناسی", "section_heading"),
                ParagraphBlock("block:t393:13", 13, "13", SourceTrace("#lesson-10/body/13", null, null), "حجم ذخیره‌سازی تابع نرخ بیت واقعی، مدت و الگوی ضبط است. فرمول پایه: بایت = مجموع نرخ بیت × مدت ثانیه ÷ ۸. ظرفیت خام با ظرفیت قابل استفاده برابر نیست؛ سربار، رزرو، افزونگی، RAID و رشد باید جداگانه لحاظ شوند."),
                HeadingBlock("block:t393:14", 14, "14", SourceTrace("#lesson-10/body/14", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ParagraphBlock("block:t393:15", 15, "15", SourceTrace("#lesson-10/body/15", null, null), "تعداد جریان و نرخ بیت را ثبت کن"),
                ParagraphBlock("block:t393:16", 16, "16", SourceTrace("#lesson-10/body/16", null, null), "الگوی ضبط را مشخص کن"),
                ParagraphBlock("block:t393:17", 17, "17", SourceTrace("#lesson-10/body/17", null, null), "مدت مصوب و رشد را اعمال کن"),
                ParagraphBlock("block:t393:18", 18, "18", SourceTrace("#lesson-10/body/18", null, null), "خام و قابل استفاده را جدا کن"),
                ParagraphBlock("block:t393:19", 19, "19", SourceTrace("#lesson-10/body/19", null, null), "مدت نگهداری واقعی را با آزمون کنترل کن."),
                ParagraphBlock("block:t393:20", 20, "20", SourceTrace("#lesson-10/body/20", null, null), "مثال محاسباتی ظرفیت"),
                ParagraphBlock("block:t393:21", 21, "21", SourceTrace("#lesson-10/body/21", null, null), "۱۶ دوربین × ۴Mbps = ۶۴Mbps. برای ۳۰ روز ضبط پیوسته: ۶۴×۱٬۰۰۰٬۰۰۰÷۸×۲٬۵۹۲٬۰۰۰ ثانیه ≈ ۲۰٫۷۴ ترابایت ده‌دهی. با حاشیه ۲۰٪ حدود ۲۴٫۹TB ظرفیت قابل استفاده نیاز است. این برآورد هنوز افزونگی، سربار، صوت، فراداده، نرخ متغیر و فضای رزرو را جداگانه لحاظ نکرده است."),
                HeadingBlock("block:t393:22", 22, "22", SourceTrace("#lesson-10/body/22", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ParagraphBlock("block:t393:23", 23, "23", SourceTrace("#lesson-10/body/23", null, null), "محاسبه از روی وضوح بدون نرخ بیت"),
                ParagraphBlock("block:t393:24", 24, "24", SourceTrace("#lesson-10/body/24", null, null), "نادیده‌گرفتن RAID و فضای رزرو."),
                HeadingBlock("block:t393:25", 25, "25", SourceTrace("#lesson-10/body/25", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t393:26", 26, "26", SourceTrace("#lesson-10/body/26", null, null), "۱۶ دوربین با نرخ ۴Mbps هرکدام برای ۳۰ روز ضبط پیوسته، تقریباً چه حجم خامی تولید می‌کنند؟"),
                ParagraphBlock("block:t393:27", 27, "27", SourceTrace("#lesson-10/body/27", null, null), "۲٫۰۷TB."),
                ParagraphBlock("block:t393:28", 28, "28", SourceTrace("#lesson-10/body/28", null, null), "۲۰۷TB."),
                ParagraphBlock("block:t393:29", 29, "29", SourceTrace("#lesson-10/body/29", null, null), "۲۰٫۷۴TB ده‌دهی."),
                ParagraphBlock("block:t393:30", 30, "30", SourceTrace("#lesson-10/body/30", null, null), "۲۴۹TB."),
                HeadingBlock("block:t393:31", 31, "31", SourceTrace("#lesson-10/body/31", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t393:32", 32, "32", SourceTrace("#lesson-10/body/32", null, null), "پاسخ صحیح: گزینه ج. ۶۴Mbps×۲٬۵۹۲٬۰۰۰s÷۸ ≈۲۰٫۷۴TB. با حاشیه ۲۰٪ حدود ۲۴٫۹TB قابل استفاده لازم می‌شود؛ افزونگی و سربار جداست."),
                HeadingBlock("block:t393:33", 33, "33", SourceTrace("#lesson-10/body/33", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t393:34", 34, "34", SourceTrace("#lesson-10/body/34", null, null), "چرا آزمون نگهداری واقعی لازم است؟"),
                ParagraphBlock("block:t393:35", 35, "35", SourceTrace("#lesson-10/body/35", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t393:36", 36, "36", SourceTrace("#lesson-10/body/36", null, null), "نرخ بیت متغیر، سربار، الگوی ضبط و ظرفیت قابل استفاده باعث اختلاف محاسبه نظری و عملکرد واقعی می‌شوند."),
                HeadingBlock("block:t393:37", 37, "37", SourceTrace("#lesson-10/body/37", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t393:38", 38, "38", SourceTrace("#lesson-10/body/38", null, null), "☐ نرخ بیت واقعی اندازه‌گیری شده"),
                ChecklistBlock("block:t393:39", 39, "39", SourceTrace("#lesson-10/body/39", null, null), "☐ افزونگی و رشد جدا حساب شده"),
                ChecklistBlock("block:t393:40", 40, "40", SourceTrace("#lesson-10/body/40", null, null), "☐ مدت واقعی نگهداری کنترل شده")
                    ),
                ),
            ),
            appendices = emptyList(),
            quizzes = emptyList(),
            practices = emptyList(),
            labs = emptyList(),
            scenarios = emptyList(),
            internalReferences = emptyList(),
        )
    }
}
