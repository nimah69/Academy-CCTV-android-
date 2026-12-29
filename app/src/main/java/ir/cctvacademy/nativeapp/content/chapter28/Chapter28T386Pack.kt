// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T386Pack : NativeContentPack {
    override val id: String = "chapter-28-t386"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t386"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t386", sourceHtmlId = "lesson-3", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-3", "lesson-3", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 3", learningNumber = 3, title = "شناخت معماری سامانه‌های آنالوگ", displayOrder = 3,
                blocks = listOf(
                ParagraphBlock("block:t386:1", 1, "1", SourceTrace("#lesson-3/body/1", null, null), "در معماری آنالوگ، تصویر از دوربین از طریق مسیر انتقال به تجهیزات ضبط یا نمایش می‌رسد. کارشناس باید مسیر واقعی سیگنال، نقاط اتصال، منبع تغذیه، محل ضبط و نقاط تمرکز را شناسایی کند. بررسی امنیتی این معماری بیشتر بر حفاظت فیزیکی، دسترسی به مسیرها و تجهیزات، قابلیت ضبط، نگهداری و کنترل بهره‌برداری تکیه دارد."),
                HeadingBlock("block:t386:2", 2, "2", SourceTrace("#lesson-3/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t386:3", 3, "3", SourceTrace("#lesson-3/body/3", null, null), ordered = false, items = listOf("ترسیم مسیر دوربین تا تجهیز ضبط و نمایش", "ثبت نوع مسیر انتقال و نقاط اتصال در حد قابل مشاهده", "بررسی محل نصب، حفاظت کابل و دسترسی فیزیکی", "بررسی وابستگی برق و شرایط محیطی", "مقایسه نقشه موجود با وضعیت مشاهده‌شده")),
                HeadingBlock("block:t386:8", 8, "8", SourceTrace("#lesson-3/body/8", null, null), 3, "تمرین کارشناسی", "section_heading"),
                ParagraphBlock("block:t386:9", 9, "9", SourceTrace("#lesson-3/body/9", null, null), "در بازدید، یک مسیر کابل از فضای عمومی عبور می‌کند و بخشی از آن بدون حفاظت است. کارشناس باید محل، امکان دستکاری، اثر احتمالی بر تصویر و اقدام اصلاحی را مستند کند؛ نه اینکه صرفاً عبارت «کابل ناایمن است» بنویسد."),
                ParagraphBlock("block:t386:10", 10, "10", SourceTrace("#lesson-3/body/10", null, null), "خروجی مورد انتظار: دیاگرام معماری وضع موجود و فهرست نقاط آسیب‌پذیر فیزیکی."),
                HeadingBlock("block:t386:11", 11, "11", SourceTrace("#lesson-3/body/11", null, null), 3, "توسعه تخصصی درس و روش کارشناسی", "section_heading"),
                ParagraphBlock("block:t386:12", 12, "12", SourceTrace("#lesson-3/body/12", null, null), "در معماری آنالوگ، مسیر سیگنال از دوربین تا نمایش و ضبط باید دنبال شود. کابل، اتصال، تقسیم‌کننده، منبع تغذیه و زمین می‌توانند بر پایداری اثر بگذارند. غیرشبکه‌ای بودن به معنی بی‌نیازی از کنترل امنیتی نیست؛ دسترسی به کابل، خروجی تصویر و دستگاه ضبط اهمیت دارد."),
                HeadingBlock("block:t386:13", 13, "13", SourceTrace("#lesson-3/body/13", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t386:14", 14, "14", SourceTrace("#lesson-3/body/14", null, null), ordered = true, items = listOf("مسیر هر کانال را ترسیم کن", "نقاط اتصال و تغذیه را ثبت کن", "کیفیت تصویر را در انتهای مسیر بسنج", "محل ضبط و دسترسی فیزیکی را ارزیابی کن", "اختلاف نقشه و واقعیت را با شناسه کانال ثبت کن.")),
                HeadingBlock("block:t386:19", 19, "19", SourceTrace("#lesson-3/body/19", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t386:20", 20, "20", SourceTrace("#lesson-3/body/20", null, null), ordered = false, items = listOf("فرض اینکه سامانه غیرشبکه‌ای هیچ ریسک امنیت اطلاعات ندارد", "تحمیل چک‌لیست IP به مسیر آنالوگ.")),
                HeadingBlock("block:t386:22", 22, "22", SourceTrace("#lesson-3/body/22", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t386:23", 23, "23", SourceTrace("#lesson-3/body/23", null, null), "quiz:t386:1"),
                HeadingBlock("block:t386:30", 30, "30", SourceTrace("#lesson-3/body/30", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t386:31", 31, "31", SourceTrace("#lesson-3/body/31", null, null), "چرا چک‌لیست آنالوگ و IP یکسان نیست؟"),
                ParagraphBlock("block:t386:32", 32, "32", SourceTrace("#lesson-3/body/32", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t386:33", 33, "33", SourceTrace("#lesson-3/body/33", null, null), "دارایی، مسیر انتقال، نقاط شکست و کنترل‌های قابل اعمال متفاوت‌اند؛ معیار باید از معماری واقعی استخراج شود."),
                HeadingBlock("block:t386:34", 34, "34", SourceTrace("#lesson-3/body/34", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t386:35", 35, "35", SourceTrace("#lesson-3/body/35", null, null), "هر کانال در نقشه است"),
                ChecklistBlock("block:t386:36", 36, "36", SourceTrace("#lesson-3/body/36", null, null), "اتصالات و تغذیه بازدید شده"),
                ChecklistBlock("block:t386:37", 37, "37", SourceTrace("#lesson-3/body/37", null, null), "ضبط و بازپخش کنترل شده"),

                HeadingBlock("block:t386:100", 100, "100", SourceTrace("#lesson-3/native-practice"), 3, "تمرین مهارتی", "section_heading"),
                PracticeBlock("block:t386:101", 101, "101", SourceTrace("#lesson-3/native-practice"), Chapter28PracticalTraining.practiceId("t386")),
                HeadingBlock("block:t386:102", 102, "102", SourceTrace("#lesson-3/native-lab"), 3, "کارگاه اجرایی", "section_heading"),
                LabBlock("block:t386:103", 103, "103", SourceTrace("#lesson-3/native-lab"), Chapter28PracticalTraining.labId("t386"))
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t386:1", source = SourceTrace("#lesson-3/body/23", null, null), topicId = "t386", ordinalInTopic = 1, question = "مهم‌ترین بررسی متناسب با معماری آنالوگ چیست؟", options = listOf("ردیابی مسیر سیگنال، اتصالات، تغذیه و محل ضبط.", "بررسی نقش‌بندی VLAN و فهرست کنترل دسترسی دوربین‌ها.", "بررسی اعتبار گواهی TLS و تاریخ انقضای آن.", "بررسی اتصال حساب اپراتورها به سرویس دایرکتوری."), correctOptionIndexes = listOf(0), explanation = "پاسخ صحیح: گزینه الف. پاسخ درست با مسیر واقعی آنالوگ ارتباط مستقیم دارد؛ کنترل‌های شبکه‌ای فقط در صورت وجود زیرساخت مرتبط بررسی می‌شوند.")), practices = listOf(Chapter28PracticalTraining.practice("t386")), labs = listOf(Chapter28PracticalTraining.lab("t386")), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
