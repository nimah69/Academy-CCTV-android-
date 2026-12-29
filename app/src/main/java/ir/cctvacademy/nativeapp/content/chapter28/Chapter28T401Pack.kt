// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T401Pack : NativeContentPack {
    override val id: String = "chapter-28-t401"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t401"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t401", sourceHtmlId = "lesson-18", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-18", "lesson-18", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 18", learningNumber = 18, title = "روش نظام‌مند عیب‌یابی و تحلیل علت ریشه‌ای", displayOrder = 18,
                blocks = listOf(
                ParagraphBlock("block:t401:1", 1, "1", SourceTrace("#lesson-18/body/1", null, null), "عیب‌یابی باید از تعریف دقیق نشانه آغاز شود، نه تعویض حدسی قطعات. کارشناس مسئله را بازتولید یا مستند می‌کند، دامنه اثر را می‌سنجد، فرضیه‌ها را اولویت‌بندی می‌کند، آزمون کم‌خطر انجام می‌دهد و علت ریشه‌ای را از نشانه جدا می‌سازد. نتیجه هر آزمون باید قابل تکرار و ثبت باشد."),
                HeadingBlock("block:t401:2", 2, "2", SourceTrace("#lesson-18/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t401:3", 3, "3", SourceTrace("#lesson-18/body/3", null, null), ordered = false, items = listOf("ثبت زمان، محل، دامنه و شرایط بروز اختلال", "تفکیک لایه‌های برق، انتقال، ضبط، نمایش، ذخیره‌سازی و مدیریت", "ساخت فرضیه و تعیین آزمون تأیید یا رد", "ثبت تغییرات حین عیب‌یابی و اثر هر تغییر", "تأیید رفع مشکل و پایش پس از اصلاح")),
                HeadingBlock("block:t401:8", 8, "8", SourceTrace("#lesson-18/body/8", null, null), 3, "تمرین کارشناسی", "section_heading"),
                ParagraphBlock("block:t401:9", 9, "9", SourceTrace("#lesson-18/body/9", null, null), "تصویر یک دوربین گاهی قطع می‌شود. کارشناس باید زمان‌بندی رخداد، سایر دوربین‌های متاثر، تغذیه، مسیر انتقال و سوابق تغییر را بررسی کند و از اعلام علت بدون شواهد بپرهیزد."),
                ParagraphBlock("block:t401:10", 10, "10", SourceTrace("#lesson-18/body/10", null, null), "خروجی مورد انتظار: برگه عیب‌یابی، تحلیل علت ریشه‌ای و تأیید رفع اختلال."),
                HeadingBlock("block:t401:11", 11, "11", SourceTrace("#lesson-18/body/11", null, null), 3, "توسعه تخصصی درس و روش کارشناسی", "section_heading"),
                ParagraphBlock("block:t401:12", 12, "12", SourceTrace("#lesson-18/body/12", null, null), "عیب‌یابی باید فرضیه‌محور باشد: یک کانال یا همه؟ زنده یا بازپخش؟ متناوب یا پیوسته؟ پس از تغییر یا بدون آن؟ سپس لایه تغذیه، انتقال، ضبط، ذخیره، نمایش و مدیریت بررسی می‌شود. آزمون باید کم‌خطر، قابل تکرار و ثبت‌شده باشد."),
                HeadingBlock("block:t401:13", 13, "13", SourceTrace("#lesson-18/body/13", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t401:14", 14, "14", SourceTrace("#lesson-18/body/14", null, null), ordered = true, items = listOf("نشانه و دامنه را ثبت کن", "تغییرات اخیر را بررسی کن", "فرضیه‌ها را مرتب کن", "هر بار یک متغیر را با آزمون مجاز بسنج", "علت ریشه‌ای و آزمون پس از رفع را ثبت کن.")),
                HeadingBlock("block:t401:19", 19, "19", SourceTrace("#lesson-18/body/19", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t401:20", 20, "20", SourceTrace("#lesson-18/body/20", null, null), ordered = false, items = listOf("تعویض هم‌زمان چند قطعه", "بستن مشکل پس از بازگشت موقت تصویر بدون پایش.")),
                HeadingBlock("block:t401:22", 22, "22", SourceTrace("#lesson-18/body/22", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t401:23", 23, "23", SourceTrace("#lesson-18/body/23", null, null), "quiz:t401:1"),
                HeadingBlock("block:t401:30", 30, "30", SourceTrace("#lesson-18/body/30", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t401:31", 31, "31", SourceTrace("#lesson-18/body/31", null, null), "چگونه رفع واقعی مشکل را اثبات می‌کنید؟"),
                ParagraphBlock("block:t401:32", 32, "32", SourceTrace("#lesson-18/body/32", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t401:33", 33, "33", SourceTrace("#lesson-18/body/33", null, null), "معیار قبولی را تعیین، شرایط مشابه را آزمون و تصویر، ضبط، بازپخش و رخدادها را در دوره پایش کنترل می‌کنم."),
                HeadingBlock("block:t401:34", 34, "34", SourceTrace("#lesson-18/body/34", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t401:35", 35, "35", SourceTrace("#lesson-18/body/35", null, null), "نشانه و زمان دقیق ثبت است"),
                ChecklistBlock("block:t401:36", 36, "36", SourceTrace("#lesson-18/body/36", null, null), "هر بار یک متغیر تغییر کرده"),
                ChecklistBlock("block:t401:37", 37, "37", SourceTrace("#lesson-18/body/37", null, null), "پایش پس از رفع انجام شده")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t401:1", source = SourceTrace("#lesson-18/body/23", null, null), topicId = "t401", ordinalInTopic = 1, question = "برای اختلال متناوب کدام روش بهتر است؟", options = listOf("تعویض هم‌زمان همه‌ی اجزای مسیر تا قطعی برطرف شود.", "اعلام خرابی دوربین، چون اختلال فقط آنجا دیده شده.", "تمرکز بر وضعیت لحظه‌ای بدون توجه به تغییرات اخیر.", "ثبت زمان و الگوی رخداد و آزمون مرحله‌ای فرضیه‌ها."), correctOptionIndexes = listOf(3), explanation = "پاسخ صحیح: گزینه د. روش مرحله‌ای علت را از نشانه جدا می‌کند و شواهد قابل تکرار می‌سازد.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
