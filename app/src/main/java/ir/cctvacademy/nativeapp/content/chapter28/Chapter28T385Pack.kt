// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T385Pack : NativeContentPack {
    override val id: String = "chapter-28-t385"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t385"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t385", sourceHtmlId = "lesson-2", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-2", "lesson-2", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 2", learningNumber = 2, title = "مبانی امنیت، دارایی و مدیریت ریسک", displayOrder = 2,
                blocks = listOf(
                ParagraphBlock("block:t385:1", 1, "1", SourceTrace("#lesson-2/body/1", null, null), "امنیت سامانه نظارت تصویری فقط جلوگیری از دسترسی غیرمجاز نیست. محرمانگی (Confidentiality)، تمامیت (Integrity) و دسترس‌پذیری (Availability) تصاویر، تنظیمات و خدمات باید متناسب با هدف سازمان بررسی شوند. ریسک از ارتباط دارایی، تهدید، ضعف، احتمال و پیامد شکل می‌گیرد؛ بنابراین تعداد دوربین یا کاربران به‌تنهایی معیار تعیین ریسک نیست."),
                HeadingBlock("block:t385:2", 2, "2", SourceTrace("#lesson-2/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t385:3", 3, "3", SourceTrace("#lesson-2/body/3", null, null), ordered = false, items = listOf("شناسایی دارایی‌ها: تصویر زنده، آرشیو، تنظیمات، حساب‌ها، تجهیزات و مسیرهای ارتباطی", "تعیین پیامد افشا، تغییر، حذف یا قطع دسترسی", "ثبت تهدیدها و ضعف‌های قابل مشاهده یا مستند", "تعیین روش و معیار رتبه‌بندی ریسک با تأیید سازمان", "ثبت ریسک باقیمانده و مالک پذیرش آن")),
                HeadingBlock("block:t385:8", 8, "8", SourceTrace("#lesson-2/body/8", null, null), 3, "تمرین کارشناسی", "section_heading"),
                ParagraphBlock("block:t385:9", 9, "9", SourceTrace("#lesson-2/body/9", null, null), "در یک مرکز حساس، قطع ضبط چند دوربین ورودی ممکن است پیامد جدی‌تری از قطع یک دوربین کم‌اهمیت در فضای عمومی داشته باشد. ارزیابی باید هدف نظارت و پیامد اختلال را لحاظ کند."),
                ParagraphBlock("block:t385:10", 10, "10", SourceTrace("#lesson-2/body/10", null, null), "خروجی مورد انتظار: فهرست دارایی‌ها، ماتریس ریسک و اولویت‌های رسیدگی."),
                HeadingBlock("block:t385:11", 11, "11", SourceTrace("#lesson-2/body/11", null, null), 3, "توسعه تخصصی درس و روش کارشناسی", "section_heading"),
                ParagraphBlock("block:t385:12", 12, "12", SourceTrace("#lesson-2/body/12", null, null), "دارایی فقط دوربین نیست؛ تصویر زنده، آرشیو، فراداده، حساب، تنظیمات، زمان، مسیر انتقال، رک و فرایند پاسخ‌گویی نیز دارایی‌اند. تهدید عامل یا رویداد بالقوه است و ضعف، شرایط آسیب‌پذیرکننده. کنترل موجود تا زمانی که اثربخشی آن آزموده نشود، صرفاً کنترل طراحی‌شده است."),
                HeadingBlock("block:t385:13", 13, "13", SourceTrace("#lesson-2/body/13", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t385:14", 14, "14", SourceTrace("#lesson-2/body/14", null, null), ordered = true, items = listOf("دارایی و مالک را تعیین کن", "سناریوی تهدید و ضعف را بنویس", "پیامد محرمانگی، تمامیت و دسترس‌پذیری را بسنج", "احتمال و اثر را با مقیاس مصوب امتیاز بده", "کنترل، ریسک باقیمانده و مالک پذیرش را ثبت کن.")),
                HeadingBlock("block:t385:19", 19, "19", SourceTrace("#lesson-2/body/19", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t385:20", 20, "20", SourceTrace("#lesson-2/body/20", null, null), ordered = false, items = listOf("امتیازدهی بدون تعریف مقیاس", "رتبه‌بندی صرفاً بر اساس تعداد دوربین یا کاربران.")),
                HeadingBlock("block:t385:22", 22, "22", SourceTrace("#lesson-2/body/22", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t385:23", 23, "23", SourceTrace("#lesson-2/body/23", null, null), "quiz:t385:1"),
                HeadingBlock("block:t385:30", 30, "30", SourceTrace("#lesson-2/body/30", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t385:31", 31, "31", SourceTrace("#lesson-2/body/31", null, null), "احتمال کم و پیامد بسیار شدید را چگونه ارزیابی می‌کنید؟"),
                ParagraphBlock("block:t385:32", 32, "32", SourceTrace("#lesson-2/body/32", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t385:33", 33, "33", SourceTrace("#lesson-2/body/33", null, null), "طبق ماتریس مصوب، پیامد را جداگانه تحلیل و کنترل‌های کاهنده و مالک پذیرش ریسک را ثبت می‌کنم."),
                HeadingBlock("block:t385:34", 34, "34", SourceTrace("#lesson-2/body/34", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t385:35", 35, "35", SourceTrace("#lesson-2/body/35", null, null), "دارایی و مالک مشخص است"),
                ChecklistBlock("block:t385:36", 36, "36", SourceTrace("#lesson-2/body/36", null, null), "مقیاس احتمال و اثر تعریف شده"),
                ChecklistBlock("block:t385:37", 37, "37", SourceTrace("#lesson-2/body/37", null, null), "پذیرنده‌ی ریسک باقیمانده معلوم است"),

                HeadingBlock("block:t385:100", 100, "100", SourceTrace("#lesson-2/native-practice"), 3, "تمرین مهارتی", "section_heading"),
                PracticeBlock("block:t385:101", 101, "101", SourceTrace("#lesson-2/native-practice"), Chapter28PracticalTraining.practiceId("t385")),
                HeadingBlock("block:t385:102", 102, "102", SourceTrace("#lesson-2/native-lab"), 3, "کارگاه اجرایی", "section_heading"),
                LabBlock("block:t385:103", 103, "103", SourceTrace("#lesson-2/native-lab"), Chapter28PracticalTraining.labId("t385"))
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t385:1", source = SourceTrace("#lesson-2/body/23", null, null), topicId = "t385", ordinalInTopic = 1, question = "کدام مورد نمونه ضعف کنترلی است؟", options = listOf("تلاش فرد بیرونی برای دسترسی غیرمجاز به تصاویر.", "سرقت رسانه‌ی ذخیره‌سازی از اتاق تجهیزات.", "قطع برق منطقه‌ای و توقف خدمت ضبط.", "نبود ثبت و بازبینی دسترسی پیمانکار."), correctOptionIndexes = listOf(3), explanation = "پاسخ صحیح: گزینه د. نبود ثبت و بازبینی یک ضعف است؛ موارد دیگر سناریو یا عامل تهدید هستند.")), practices = listOf(Chapter28PracticalTraining.practice("t385")), labs = listOf(Chapter28PracticalTraining.lab("t385")), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
