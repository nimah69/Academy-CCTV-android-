// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T420Pack : NativeContentPack {
    override val id: String = "chapter-28-t420"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t420"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t420", sourceHtmlId = "lesson-37", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-37", "lesson-37", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 37", learningNumber = 37, title = "VMS، افزونگی ذخیره‌سازی، اتاق پایش و تحلیل ویدئویی", displayOrder = 37,
                blocks = listOf(
                ParagraphBlock("block:t420:1", 1, "1", SourceTrace("#lesson-37/body/1", null, null), "در سامانه‌های بزرگ‌تر، ارزش تصویر به مدیریت متمرکز، افزونگی، عملکرد اپراتور و اعتبار هشدارهای تحلیلی وابسته است. هیچ‌یک از این‌ها با فهرست قابلیت محصول اثبات نمی‌شود."),
                HeadingBlock("block:t420:2", 2, "2", SourceTrace("#lesson-37/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t420:3", 3, "3", SourceTrace("#lesson-37/body/3", null, null), ordered = false, items = listOf("معماری VMS: سرور مدیریت، ضبط، پایگاه داده، کلاینت و مجوز (License)", "RAID، دیسک یدک داغ (Hot Spare)، ضبط پشتیبان (Failover) و ضبط لبه‌ای", "اتاق پایش: تعداد تصویر در حد توان اپراتور، اولویت هشدار، ارگونومی و تحویل شیفت", "تحلیل ویدئویی: هشدار نادرست و رخداد ازدست‌رفته باید هر دو سنجیده شوند", "تحلیل زیست‌سنجی یا چهره مبنای قانونی و ارزیابی حریم خصوصی جداگانه می‌خواهد", "چیدمان (۸ دیسک ۸TB)", "ظرفیت تقریبی پیش از قالب‌بندی", "تحمل خرابی", "RAID 5", "۵۶ TB", "یک دیسک", "RAID 6", "۴۸ TB", "دو دیسک", "RAID 10", "۳۲ TB", "یک دیسک در هر جفت؛ دو خرابی در یک جفت داده را از بین می‌برد", "بازسازی (Rebuild) دیسک‌های بزرگ طولانی است و کارایی را کم می‌کند. RAID پشتیبان نیست. ظرفیت دهدهی سازنده (TB) از مقدار دودویی نمایش‌داده‌شده (TiB) بزرگ‌تر به نظر می‌رسد: ۲۰٫۷۴ TB ≈ ۱۸٫۹ TiB.", "مثال محاسباتی: سنجش هشدار تحلیلی", "در آزمون مصوب ۴۰ عبور واقعی انجام شده و ۳۶ مورد هشدار داده و ۱۲ هشدار نادرست هم ثبت شده است: نرخ کشف ۳۶÷۴۰ = ۹۰٪ و سهم هشدار درست ۳۶÷۴۸ = ۷۵٪. این دو عدد فقط برای همان صحنه و شرایط معتبرند.")),
                HeadingBlock("block:t420:23", 23, "23", SourceTrace("#lesson-37/body/23", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t420:24", 24, "24", SourceTrace("#lesson-37/body/24", null, null), ordered = true, items = listOf("اجزا و نقاط تکی شکست VMS را رسم کن", "وضعیت مجوز و ظرفیت توسعه را بررسی کن", "سناریوی خرابی سرور یا دیسک را در پنجره‌ی مجاز تمرین کن", "هشدارها را با آزمون مستند و شرایط مختلف بسنج", "بار کاری و مسیر ارجاع اپراتور را مشاهده کن")),
                HeadingBlock("block:t420:29", 29, "29", SourceTrace("#lesson-37/body/29", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t420:30", 30, "30", SourceTrace("#lesson-37/body/30", null, null), ordered = false, items = listOf("پذیرش تحلیل ویدئویی با نمایش تبلیغاتی", "آزمون نکردن Failback پس از Failover", "نمایش تعداد زیاد تصویر به‌جای پایش مبتنی بر رویداد")),
                HeadingBlock("block:t420:33", 33, "33", SourceTrace("#lesson-37/body/33", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t420:34", 34, "34", SourceTrace("#lesson-37/body/34", null, null), "quiz:t420:1"),
                HeadingBlock("block:t420:41", 41, "41", SourceTrace("#lesson-37/body/41", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t420:42", 42, "42", SourceTrace("#lesson-37/body/42", null, null), "quiz:t420:2"),
                HeadingBlock("block:t420:49", 49, "49", SourceTrace("#lesson-37/body/49", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t420:50", 50, "50", SourceTrace("#lesson-37/body/50", null, null), "quiz:t420:3"),
                HeadingBlock("block:t420:57", 57, "57", SourceTrace("#lesson-37/body/57", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t420:58", 58, "58", SourceTrace("#lesson-37/body/58", null, null), "معیار پذیرش تحلیل ویدئویی را چگونه می‌نویسید؟"),
                ParagraphBlock("block:t420:59", 59, "59", SourceTrace("#lesson-37/body/59", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t420:60", 60, "60", SourceTrace("#lesson-37/body/60", null, null), "رخداد، ناحیه، شرایط نور و آب‌وهوا، تعداد آزمون، حداقل نرخ کشف، حداکثر هشدار نادرست در بازه‌ی زمانی، زمان اعلان و روش ثبت نتیجه را از پیش تعیین می‌کنم."),
                HeadingBlock("block:t420:61", 61, "61", SourceTrace("#lesson-37/body/61", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t420:62", 62, "62", SourceTrace("#lesson-37/body/62", null, null), "پایگاه داده و تنظیمات VMS پشتیبان آزموده دارند"),
                ChecklistBlock("block:t420:63", 63, "63", SourceTrace("#lesson-37/body/63", null, null), "خرابی دیسک هشدار می‌دهد"),
                ChecklistBlock("block:t420:64", 64, "64", SourceTrace("#lesson-37/body/64", null, null), "معیار کشف و هشدار نادرست تعریف شده"),
                ChecklistBlock("block:t420:65", 65, "65", SourceTrace("#lesson-37/body/65", null, null), "دستور کار هر هشدار حیاتی موجود است"),
                ParagraphBlock("block:t420:66", 66, "66", SourceTrace("#lesson-37/body/66", null, null), "مراجع مرتبط (شماره‌ی بند ذکر نشده است): IEC 62676-4:2025؛ IEC 62676-1-1 (الزامات سامانه).")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t420:1", source = SourceTrace("#lesson-37/body/34", null, null), topicId = "t420", ordinalInTopic = 1, question = "آرایه‌ی RAID 6 با ۸ دیسک ۸TB تقریباً چه ظرفیتی پیش از قالب‌بندی دارد؟", options = listOf("۵۶ TB", "۶۴ TB", "۳۲ TB", "۴۸ TB"), correctOptionIndexes = listOf(3), explanation = "پاسخ صحیح: گزینه د. (۸−۲)×۸ = ۴۸ TB."), AcademyQuiz(id = "quiz:t420:2", source = SourceTrace("#lesson-37/body/42", null, null), topicId = "t420", ordinalInTopic = 2, question = "سرور ضبط از کار افتاد و سرور پشتیبان ضبط را گرفت. چه چیزی برای پذیرش لازم است؟", options = listOf("مشاهده‌ی تصویر زنده‌ی دوربین‌ها روی سرور پشتیبان", "اندازه‌گیری شکاف ضبط و آزمون بازگشت به حالت عادی و دسترسی به هر دو بازه", "تعویض دوربین‌های متأثر و ثبت دوباره‌ی آن‌ها در VMS و حذف مجوز سرور اصلی", "پاک‌کردن لاگ رخداد پس از برگشت سرور اصلی به مدار"), correctOptionIndexes = listOf(1), explanation = "پاسخ صحیح: گزینه ب. Failover باید با شکاف ضبط و Failback اثبات شود."), AcademyQuiz(id = "quiz:t420:3", source = SourceTrace("#lesson-37/body/50", null, null), topicId = "t420", ordinalInTopic = 3, question = "سامانه‌ی تشخیص عبور روزانه صدها هشدار نادرست دارد. پیامد اصلی؟", options = listOf("امنیت بیشتر می‌شود، چون اپراتور همیشه در حالت آماده است و لازم است اعلان‌ها بیشتر شود", "ظرفیت RAID به‌سبب بازسازی مداوم آرایه کاهش می‌یابد", "همگام‌سازی NTP سرور تحلیل به‌تدریج دچار خطا می‌شود", "اعتماد و توجه اپراتور کم می‌شود و رخداد واقعی ممکن است از دست برود"), correctOptionIndexes = listOf(3), explanation = "پاسخ صحیح: گزینه د. خستگی هشدار اثربخشی کنترل را از بین می‌برد.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
