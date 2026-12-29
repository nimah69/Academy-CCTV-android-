// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T388Pack : NativeContentPack {
    override val id: String = "chapter-28-t388"

    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(
                ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t388"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null)),
            ),
            topics = listOf(
                AcademyTopic(
                    id = "t388",
                    sourceHtmlId = "lesson-5",
                    source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-5", "lesson-5", null),
                    chapterGroupId = "group:nav-28",
                    displayLabel = "فصل ۲۸ · موضوع 5",
                    learningNumber = 5,
                    title = "شناخت معماری IP و اجزای شبکه مرتبط",
                    displayOrder = 5,
                    blocks = listOf(
                ParagraphBlock("block:t388:1", 1, "1", SourceTrace("#lesson-5/body/1", null, null), "در سامانه IP، دوربین‌ها و تجهیزات ضبط از طریق شبکه ارتباط برقرار می‌کنند و ممکن است به سرویس‌ها، زیرساخت ذخیره‌سازی، مدیریت هویت و شبکه سازمان وابسته باشند. کارشناس باید توپولوژی، مرزهای ارتباطی، نقاط تمرکز، مسیرهای دسترسی مدیریتی و وابستگی‌های خدماتی را بشناسد. هدف، ارزیابی کنترل‌ها و طراحی امن است؛ نه اجرای فعالیت تهاجمی یا آزمون بدون مجوز."),
                HeadingBlock("block:t388:2", 2, "2", SourceTrace("#lesson-5/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ParagraphBlock("block:t388:3", 3, "3", SourceTrace("#lesson-5/body/3", null, null), "ترسیم توپولوژی و محدوده شبکه مرتبط با CCTV"),
                ParagraphBlock("block:t388:4", 4, "4", SourceTrace("#lesson-5/body/4", null, null), "شناسایی مسیرهای مدیریتی و مسیرهای انتقال تصویر"),
                ParagraphBlock("block:t388:5", 5, "5", SourceTrace("#lesson-5/body/5", null, null), "بررسی تفکیک منطقی شبکه متناسب با معماری سازمان"),
                ParagraphBlock("block:t388:6", 6, "6", SourceTrace("#lesson-5/body/6", null, null), "ثبت وابستگی به سرویس‌های زیرساختی و نقاط شکست"),
                ParagraphBlock("block:t388:7", 7, "7", SourceTrace("#lesson-5/body/7", null, null), "بررسی مستندات پیکربندی و تغییرات مجاز"),
                HeadingBlock("block:t388:8", 8, "8", SourceTrace("#lesson-5/body/8", null, null), 3, "تمرین کارشناسی", "section_heading"),
                ParagraphBlock("block:t388:9", 9, "9", SourceTrace("#lesson-5/body/9", null, null), "دوربین‌ها، ایستگاه‌های اپراتوری و سامانه ضبط در یک شبکه مشترک قرار دارند. کارشناس باید پیامد این هم‌جواری را تحلیل و گزینه‌های تفکیک و کنترل دسترسی را با توجه به معماری سازمان پیشنهاد کند."),
                ParagraphBlock("block:t388:10", 10, "10", SourceTrace("#lesson-5/body/10", null, null), "خروجی مورد انتظار: دیاگرام شبکه، فهرست جریان‌های ارتباطی و نقاط کنترل."),
                HeadingBlock("block:t388:11", 11, "11", SourceTrace("#lesson-5/body/11", null, null), 3, "توسعه تخصصی درس و روش کارشناسی", "section_heading"),
                ParagraphBlock("block:t388:12", 12, "12", SourceTrace("#lesson-5/body/12", null, null), "نقشه شبکه باید دوربین، سوئیچ، ضبط‌کننده، VMS، کلاینت، سرویس زمان، هویت، ذخیره‌سازی و پشتیبانی را نشان دهد. هر جریان باید مبدأ، مقصد، هدف، مالک و نیاز امنیتی داشته باشد. تفکیک شبکه باید با نیاز دسترس‌پذیری و تأخیر متوازن شود."),
                HeadingBlock("block:t388:13", 13, "13", SourceTrace("#lesson-5/body/13", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ParagraphBlock("block:t388:14", 14, "14", SourceTrace("#lesson-5/body/14", null, null), "دارایی‌های IP را فهرست کن"),
                ParagraphBlock("block:t388:15", 15, "15", SourceTrace("#lesson-5/body/15", null, null), "جریان مشاهده، ضبط، مدیریت، زمان و پشتیبانی را مستند کن"),
                ParagraphBlock("block:t388:16", 16, "16", SourceTrace("#lesson-5/body/16", null, null), "مرز اعتماد را مشخص کن"),
                ParagraphBlock("block:t388:17", 17, "17", SourceTrace("#lesson-5/body/17", null, null), "دسترسی مدیریتی را جدا کن"),
                ParagraphBlock("block:t388:18", 18, "18", SourceTrace("#lesson-5/body/18", null, null), "تغییرات را با مالک شبکه و برنامه بازگشت هماهنگ کن."),
                HeadingBlock("block:t388:19", 19, "19", SourceTrace("#lesson-5/body/19", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ParagraphBlock("block:t388:20", 20, "20", SourceTrace("#lesson-5/body/20", null, null), "شبکه تخت بدون تحلیل"),
                ParagraphBlock("block:t388:21", 21, "21", SourceTrace("#lesson-5/body/21", null, null), "فیلتر ارتباطی بدون شناخت وابستگی ضبط و زمان."),
                HeadingBlock("block:t388:22", 22, "22", SourceTrace("#lesson-5/body/22", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t388:23", 23, "23", SourceTrace("#lesson-5/body/23", null, null), "برای تدوین قواعد ارتباطی چه داده‌ای ضروری است؟"),
                ParagraphBlock("block:t388:24", 24, "24", SourceTrace("#lesson-5/body/24", null, null), "نشانی IP و MAC همه‌ی دوربین‌ها و ضبط‌کننده‌ها."),
                ParagraphBlock("block:t388:25", 25, "25", SourceTrace("#lesson-5/body/25", null, null), "نام واحد خرید و مشخصات قرارداد هر تجهیز."),
                ParagraphBlock("block:t388:26", 26, "26", SourceTrace("#lesson-5/body/26", null, null), "مبدأ، مقصد، سرویس، هدف و مالک هر جریان."),
                ParagraphBlock("block:t388:27", 27, "27", SourceTrace("#lesson-5/body/27", null, null), "تعداد ایستگاه‌ها و مانیتورهای نمایش هر جریان."),
                HeadingBlock("block:t388:28", 28, "28", SourceTrace("#lesson-5/body/28", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t388:29", 29, "29", SourceTrace("#lesson-5/body/29", null, null), "پاسخ صحیح: گزینه ج. آدرس بدون شناخت سرویس و هدف، سیاست ارتباطی کامل نمی‌سازد."),
                HeadingBlock("block:t388:30", 30, "30", SourceTrace("#lesson-5/body/30", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t388:31", 31, "31", SourceTrace("#lesson-5/body/31", null, null), "چرا تفکیک شبکه را بدون آزمون وابستگی اجرا نمی‌کنید؟"),
                ParagraphBlock("block:t388:32", 32, "32", SourceTrace("#lesson-5/body/32", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t388:33", 33, "33", SourceTrace("#lesson-5/body/33", null, null), "ممکن است جریان ضبط، مدیریت یا زمان قطع شود؛ ابتدا جریان‌ها را مستند و سپس تغییر را مرحله‌ای و قابل بازگشت اجرا می‌کنم."),
                HeadingBlock("block:t388:34", 34, "34", SourceTrace("#lesson-5/body/34", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t388:35", 35, "35", SourceTrace("#lesson-5/body/35", null, null), "☐ توپولوژی به‌روز است"),
                ChecklistBlock("block:t388:36", 36, "36", SourceTrace("#lesson-5/body/36", null, null), "☐ مسیر مدیریت مشخص است"),
                ChecklistBlock("block:t388:37", 37, "37", SourceTrace("#lesson-5/body/37", null, null), "☐ وابستگی زمان و ذخیره‌سازی ثبت شده")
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
