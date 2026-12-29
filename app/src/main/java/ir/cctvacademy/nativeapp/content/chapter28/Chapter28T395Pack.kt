// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T395Pack : NativeContentPack {
    override val id: String = "chapter-28-t395"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t395"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t395", sourceHtmlId = "lesson-12", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-12", "lesson-12", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 12", learningNumber = 12, title = "امنیت شبکه و مرزهای ارتباطی", displayOrder = 12,
                blocks = listOf(
                ParagraphBlock("block:t395:1", 1, "1", SourceTrace("#lesson-12/body/1", null, null), "ارزیابی شبکه باید بر شناخت جریان‌های ضروری، مرزهای اعتماد و کنترل دسترسی متمرکز باشد. دسترسی مدیریتی، مشاهده تصویر، انتقال به مرکز دیگر و ارتباط با سرویس‌های سازمانی باید از هم تفکیک شوند. هر ارتباط غیرضروری سطح مواجهه را افزایش می‌دهد؛ اما قطع یا محدودسازی بدون شناخت وابستگی ممکن است خدمت را مختل کند."),
                HeadingBlock("block:t395:2", 2, "2", SourceTrace("#lesson-12/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t395:3", 3, "3", SourceTrace("#lesson-12/body/3", null, null), ordered = false, items = listOf("تهیه فهرست مبدأ، مقصد، هدف و مالک هر ارتباط", "بررسی جداسازی شبکه و کنترل مرزها", "بازبینی دسترسی راه دور و مسیرهای پشتیبانی", "بررسی مستندات تغییر و تأیید ارتباطات", "ارزیابی پیامد حذف ارتباطات غیرضروری پیش از اجرا")),
                HeadingBlock("block:t395:8", 8, "8", SourceTrace("#lesson-12/body/8", null, null), 3, "تمرین کارشناسی", "section_heading"),
                ParagraphBlock("block:t395:9", 9, "9", SourceTrace("#lesson-12/body/9", null, null), "برای پشتیبانی از راه دور، دسترسی دائمی و مشترک تعریف شده است. کارشناس باید ضرورت، مالکیت، مدت، ثبت و لغو دسترسی را ارزیابی کند."),
                ParagraphBlock("block:t395:10", 10, "10", SourceTrace("#lesson-12/body/10", null, null), "خروجی مورد انتظار: ماتریس ارتباطات مجاز و یافته‌های امنیت شبکه."),
                ParagraphBlock("block:t395:11", 11, "11", SourceTrace("#lesson-12/body/11", null, null), "کنترل‌های خود دستگاه: درس ۳۴؛ پروتکل و درگاه: درس ۳۳."),
                HeadingBlock("block:t395:12", 12, "12", SourceTrace("#lesson-12/body/12", null, null), 3, "توسعه تخصصی درس و روش کارشناسی", "section_heading"),
                ParagraphBlock("block:t395:13", 13, "13", SourceTrace("#lesson-12/body/13", null, null), "VLAN ابزار تفکیک منطقی است، نه تضمین کامل امنیت. کنترل ارتباط بین بخش‌ها، مدیریت تجهیزات، دسترسی راه دور، ثبت رویداد و تغییرات نیز لازم است. هر جریان باید مالک و هدف مشخص داشته باشد."),
                HeadingBlock("block:t395:14", 14, "14", SourceTrace("#lesson-12/body/14", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t395:15", 15, "15", SourceTrace("#lesson-12/body/15", null, null), ordered = true, items = listOf("ماتریس جریان‌ها را تهیه کن", "مبدأ و مقصد را مشخص کن", "مسیر مدیریت را کنترل کن", "دسترسی راه دور را زمان‌مند و ثبت‌شده کن", "پس از تغییر، ضبط و مدیریت و بازیابی را بیازمای.")),
                HeadingBlock("block:t395:20", 20, "20", SourceTrace("#lesson-12/body/20", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t395:21", 21, "21", SourceTrace("#lesson-12/body/21", null, null), ordered = false, items = listOf("تصور امنیت کامل با VLAN", "بازکردن دامنه ارتباط گسترده برای رفع سریع خطا.")),
                HeadingBlock("block:t395:23", 23, "23", SourceTrace("#lesson-12/body/23", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t395:24", 24, "24", SourceTrace("#lesson-12/body/24", null, null), "quiz:t395:1"),
                HeadingBlock("block:t395:31", 31, "31", SourceTrace("#lesson-12/body/31", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t395:32", 32, "32", SourceTrace("#lesson-12/body/32", null, null), "قبل از مسدودسازی جریان مشکوک چه می‌کنید؟"),
                ParagraphBlock("block:t395:33", 33, "33", SourceTrace("#lesson-12/body/33", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t395:34", 34, "34", SourceTrace("#lesson-12/body/34", null, null), "کارکرد و مالک را مشخص، اثر قطع را می‌سنجم، مجوز و بازگشت می‌گیرم و آزمون پس از تغییر انجام می‌دهم."),
                HeadingBlock("block:t395:35", 35, "35", SourceTrace("#lesson-12/body/35", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t395:36", 36, "36", SourceTrace("#lesson-12/body/36", null, null), "هر جریان مالک و هدف دارد"),
                ChecklistBlock("block:t395:37", 37, "37", SourceTrace("#lesson-12/body/37", null, null), "دسترسی راه دور زمان‌دار است"),
                ChecklistBlock("block:t395:38", 38, "38", SourceTrace("#lesson-12/body/38", null, null), "اثر تغییر آزموده شده")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t395:1", source = SourceTrace("#lesson-12/body/24", null, null), topicId = "t395", ordinalInTopic = 1, question = "کدام گزاره درباره VLAN صحیح است؟", options = listOf("تفکیک منطقی است و باید با کنترل مسیرهای بین شبکه‌ای تکمیل شود.", "به‌تنهایی جلوی هر دسترسی غیرمجاز را می‌گیرد.", "با جداکردن شبکه، نیاز به حساب کاربری را برمی‌دارد.", "فقط برای انتقال سیگنال دوربین‌های آنالوگ کاربرد دارد و پیکربندی دیگری نمی‌خواهد."), correctOptionIndexes = listOf(0), explanation = "پاسخ صحیح: گزینه الف. VLAN به‌تنهایی کنترل بین بخش‌ها یا دسترسی مدیریتی را تضمین نمی‌کند.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
