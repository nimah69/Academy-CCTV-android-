// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T419Pack : NativeContentPack {
    override val id: String = "chapter-28-t419"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t419"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t419", sourceHtmlId = "lesson-36", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-36", "lesson-36", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 36", learningNumber = 36, title = "رسانه و مسیرهای انتقال: کواکس، زوج‌تابیده، فیبر و بی‌سیم", displayOrder = 36,
                blocks = listOf(
                ParagraphBlock("block:t419:1", 1, "1", SourceTrace("#lesson-36/body/1", null, null), "انتخاب و ارزیابی مسیر انتقال به فاصله، محیط الکترومغناطیسی، اختلاف پتانسیل زمین، پهنای باند و امکان دسترسی فیزیکی وابسته است. حد فاصله‌ی سامانه‌های HD آنالوگ به نوع سیگنال، وضوح، کابل و تجهیز بستگی دارد و باید از مشخصات همان ترکیب و آزمون استخراج شود."),
                HeadingBlock("block:t419:2", 2, "2", SourceTrace("#lesson-36/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t419:3", 3, "3", SourceTrace("#lesson-36/body/3", null, null), ordered = false, items = listOf("کواکس: امپدانس ۷۵ اهم، کیفیت مغزی و شیلد (مس در برابر آلومینیوم مس‌اندود)، کانکتور BNC", "زوج‌تابیده: کانال مسی Ethernet تا ۱۰۰ متر؛ توسعه‌دهنده‌ها وابستگی و نقطه‌ی شکست تازه‌اند", "بالن (Balun) برای انتقال سیگنال آنالوگ روی زوج‌تابیده", "فیبر نوری: تک‌حالته و چندحالته، مصون از تداخل الکترومغناطیسی و جداکننده‌ی الکتریکی", "بی‌سیم: خط دید، ناحیه‌ی فرنل، تداخل، رمزنگاری و رفتار هنگام قطع", "نشانه", "علت‌های محتمل برای آزمون", "آزمون کم‌خطر", "نوار متحرک روی تصویر آنالوگ", "حلقه‌ی زمین، تداخل، تغذیه", "جداسازی مسیر و تغذیه‌ی آزمایشی", "سایه یا کم‌رنگی", "طول زیاد، کابل نامناسب، اتصال", "آزمون با کابل کوتاه مرجع", "قطع متناوب IP", "اتصال، توان PoE، خطای درگاه", "شمارنده‌ی خطا و لاگ سوئیچ", "افت لینک بی‌سیم", "تغییر خط دید، تداخل، هم‌ترازی", "سطح سیگنال در زمان رخداد", "نشانه، علت را اثبات نمی‌کند؛ جدول فقط ترتیب فرضیه‌سازی است.")),
                HeadingBlock("block:t419:24", 24, "24", SourceTrace("#lesson-36/body/24", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t419:25", 25, "25", SourceTrace("#lesson-36/body/25", null, null), ordered = true, items = listOf("نوع، طول، مسیر و اتصال‌های هر لینک را ثبت کن", "نقاط عبور از فضای عمومی و بین ساختمان‌ها را علامت بزن", "نتیجه‌ی آزمون کابل یا فیبر را تحویل بگیر", "ظرفیت و خطای لینک‌های تجمیعی را بررسی کن", "مسیر جایگزین نقاط حیاتی را ارزیابی کن")),
                HeadingBlock("block:t419:30", 30, "30", SourceTrace("#lesson-36/body/30", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t419:31", 31, "31", SourceTrace("#lesson-36/body/31", null, null), ordered = false, items = listOf("تعویض دوربین پیش از آزمون مسیر", "تعمیم یک عدد حداکثر طول به همه‌ی سیگنال‌ها", "لینک بی‌سیم بدون رمزنگاری و پایش")),
                HeadingBlock("block:t419:34", 34, "34", SourceTrace("#lesson-36/body/34", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t419:35", 35, "35", SourceTrace("#lesson-36/body/35", null, null), "quiz:t419:1"),
                HeadingBlock("block:t419:42", 42, "42", SourceTrace("#lesson-36/body/42", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t419:43", 43, "43", SourceTrace("#lesson-36/body/43", null, null), "فاصله‌ی دوربین IP تا سوئیچ ۱۵۰ متر مس است و گاهی قطع می‌شود. نخستین قضاوت درست؟"),
                ParagraphBlock("block:t419:44", 44, "44", SourceTrace("#lesson-36/body/44", null, null), "دوربین قطعاً خراب است و باید پیش از هر بررسی تعویض شود، بدون نیاز به آزمون کابل یا درگاه سوئیچ"),
                ParagraphBlock("block:t419:45", 45, "45", SourceTrace("#lesson-36/body/45", null, null), "مشکل از نرم‌افزار VMS است، چون قطعی آنجا دیده می‌شود"),
                ParagraphBlock("block:t419:46", 46, "46", SourceTrace("#lesson-36/body/46", null, null), "طول از حد متعارف کانال ۱۰۰ متر بیشتر است و باید طرح انتقال اصلاح یا اثبات شود"),
                ParagraphBlock("block:t419:47", 47, "47", SourceTrace("#lesson-36/body/47", null, null), "حساب دوربین قفل می‌شود و تغییر رمز آن کافی است"),
                HeadingBlock("block:t419:48", 48, "48", SourceTrace("#lesson-36/body/48", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t419:49", 49, "49", SourceTrace("#lesson-36/body/49", null, null), "پاسخ صحیح: گزینه ج. عبور از حد کانال فرضیه‌ی اصلی است؛ توسعه‌دهنده یا فیبر باید ارزیابی شود."),
                HeadingBlock("block:t419:50", 50, "50", SourceTrace("#lesson-36/body/50", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t419:51", 51, "51", SourceTrace("#lesson-36/body/51", null, null), "روی تصویر آنالوگ نوار افقی متحرک دیده می‌شود. اقدام درست؟"),
                ParagraphBlock("block:t419:52", 52, "52", SourceTrace("#lesson-36/body/52", null, null), "آزمون فرضیه‌ی حلقه‌ی زمین و تداخل با تغییر یک متغیر در هر بار"),
                ParagraphBlock("block:t419:53", 53, "53", SourceTrace("#lesson-36/body/53", null, null), "تعویض فوری DVR، چون نوار در خروجی آن دیده می‌شود"),
                ParagraphBlock("block:t419:54", 54, "54", SourceTrace("#lesson-36/body/54", null, null), "قطع سیم ارت حفاظتی تجهیزات تا حلقه‌ی زمین باز شود، چون تنها محل احتمالی نویز است"),
                ParagraphBlock("block:t419:55", 55, "55", SourceTrace("#lesson-36/body/55", null, null), "افزایش مدت و کیفیت ضبط تا نوار کمتر به چشم بیاید"),
                HeadingBlock("block:t419:56", 56, "56", SourceTrace("#lesson-36/body/56", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t419:57", 57, "57", SourceTrace("#lesson-36/body/57", null, null), "پاسخ صحیح: گزینه الف. ارت حفاظتی هرگز برای رفع نویز حذف نمی‌شود؛ فرضیه‌ها با آزمون امن سنجیده می‌شوند."),
                HeadingBlock("block:t419:58", 58, "58", SourceTrace("#lesson-36/body/58", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t419:59", 59, "59", SourceTrace("#lesson-36/body/59", null, null), "چه زمانی لینک بی‌سیم را می‌پذیرید؟"),
                ParagraphBlock("block:t419:60", 60, "60", SourceTrace("#lesson-36/body/60", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t419:61", 61, "61", SourceTrace("#lesson-36/body/61", null, null), "وقتی نیاز و دلیل، خط دید و بودجه‌ی لینک، ظرفیت، رمزنگاری، پایداری در شرایط محیطی، رفتار هنگام قطع و معیار پذیرش مستند و آزموده شده باشد."),
                HeadingBlock("block:t419:62", 62, "62", SourceTrace("#lesson-36/body/62", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t419:63", 63, "63", SourceTrace("#lesson-36/body/63", null, null), "دو سر هر کابل برچسب دارد"),
                ChecklistBlock("block:t419:64", 64, "64", SourceTrace("#lesson-36/body/64", null, null), "گزارش آزمون پیوند موجود است"),
                ChecklistBlock("block:t419:65", 65, "65", SourceTrace("#lesson-36/body/65", null, null), "محل اتصال‌ها در نقشه است"),
                ChecklistBlock("block:t419:66", 66, "66", SourceTrace("#lesson-36/body/66", null, null), "محفظه‌های میانی قفل و مستند هستند"),
                ParagraphBlock("block:t419:67", 67, "67", SourceTrace("#lesson-36/body/67", null, null), "مراجع مرتبط (شماره‌ی بند ذکر نشده است): IEC 62676-3 (رابط‌های ویدئو)؛ IEEE 802.3؛ استانداردهای کابل‌کشی ساختمان مورد پذیرش قرارداد.")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t419:1", source = SourceTrace("#lesson-36/body/35", null, null), topicId = "t419", ordinalInTopic = 1, question = "دو ساختمان با اختلاف پتانسیل زمین و خطر القای ضربه باید متصل شوند. گزینه‌ی مناسب‌تر؟", options = listOf("کابل مسی ضخیم‌تر با طول بیشتر و اتصال مستقیم", "بالن غیرفعال روی زوج‌تابیده بین دو ساختمان", "فیبر نوری", "کاهش نرخ بیت تا لینک مسی پایدارتر کار کند"), correctOptionIndexes = listOf(2), explanation = "پاسخ صحیح: گزینه ج. فیبر پیوند الکتریکی ایجاد نمی‌کند.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
