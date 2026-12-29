// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T418Pack : NativeContentPack {
    override val id: String = "chapter-28-t418"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t418"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t418", sourceHtmlId = "lesson-35", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-35", "lesson-35", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 35", learningNumber = 35, title = "تغذیه، PoE، UPS، حفاظت صاعقه و درجه‌های IP/IK", displayOrder = 35,
                blocks = listOf(
                ParagraphBlock("block:t418:1", 1, "1", SourceTrace("#lesson-35/body/1", null, null), "بخش بزرگی از قطعی‌ها و خرابی‌ها ریشه‌ی الکتریکی یا محیطی دارد. ارزیاب باید بودجه‌ی توان، افت ولتاژ، زمان پشتیبانی، ارت و حفاظت ضربه (SPD) و تناسب محفظه با محیط را بررسی کند. طراحی و اندازه‌گیری برق باید به‌دست فرد دارای صلاحیت برق انجام شود."),
                HeadingBlock("block:t418:2", 2, "2", SourceTrace("#lesson-35/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t418:3", 3, "3", SourceTrace("#lesson-35/body/3", null, null), ordered = false, items = listOf("تغذیه از کابل شبکه (PoE): کلاس توان دستگاه و بودجه‌ی کل سوئیچ", "افت ولتاژ تغذیه‌ی DC در کابل بلند", "زمان پشتیبانی UPS برای ضبط‌کننده، سوئیچ، دوربین و لینک؛ نه فقط سرور", "هم‌بندی و ارت، SPD برای برق و داده در مسیرهای بیرونی", "IP (ورود گردوغبار و آب، IEC 60529) و IK (ضربه، IEC 62262) دو معیار مستقل‌اند", "استاندارد PoE", "حداکثر توان درگاه (PSE)", "توان تضمینی در دستگاه (PD)", "802.3af (نوع ۱)", "۱۵٫۴ W", "۱۲٫۹۵ W", "802.3at (نوع ۲)", "۳۰ W", "۲۵٫۵ W", "802.3bt (نوع ۳)", "۶۰ W", "۵۱ W", "802.3bt (نوع ۴)", "۹۰ W", "۷۱٫۳ W", "مثال تفسیر کد: IP66 یعنی ضدگردوغبار و مقاوم در برابر فوران قوی آب؛ IP67 آزمون غوطه‌وری محدود است و لزوماً آزمون فوران را دربر ندارد. IK10 بالاترین سطح متداول مقاومت ضربه (۲۰ ژول) است.", "مثال محاسباتی: بودجه‌ی PoE، افت ولتاژ و UPS", "۱۶ درگاه نوع ۱: ۱۶×۱۵٫۴ = ۲۴۶٫۴ W؛ با حاشیه‌ی ۲۵٪ حدود ۳۰۸ W. افت ولتاژ: بار ۱ آمپر، ۵۰ متر مسیر (۱۰۰ متر رفت‌وبرگشت)، مس ۰٫۵ mm²: مقاومت ≈ ۰٫۰۱۷۲×۱۰۰÷۰٫۵ = ۳٫۴۴ اهم و افت ۳٫۴۴ ولت که برای تغذیه‌ی ۱۲ ولت زیاد است. UPS: بار ۴۰۰ W، ۳۰ دقیقه، بازده ۰٫۸۵ و عمق دشارژ ۰٫۸: ۴۰۰×۰٫۵÷(۰٫۸۵×۰٫۸) ≈ ۲۹۴ Wh ظرفیت نامی؛ دمای محیط و پیری باتری حاشیه‌ی بیشتر می‌خواهد و منحنی سازنده ملاک است.")),
                HeadingBlock("block:t418:26", 26, "26", SourceTrace("#lesson-35/body/26", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t418:27", 27, "27", SourceTrace("#lesson-35/body/27", null, null), ordered = true, items = listOf("توان واقعی و بیشینه‌ی هر دستگاه (IR، گرمکن، PTZ) را ثبت کن", "بودجه‌ی سوئیچ و منبع را مقایسه کن", "ولتاژ را زیر بار در انتهای مسیر توسط فرد صلاحیت‌دار بسنج", "آزمون قطع برق را با مجوز و برنامه‌ی بازگشت انجام بده", "وضعیت ارت، SPD و آب‌بندی گلند و اتصال‌ها را بازدید کن")),
                HeadingBlock("block:t418:32", 32, "32", SourceTrace("#lesson-35/body/32", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t418:33", 33, "33", SourceTrace("#lesson-35/body/33", null, null), ordered = false, items = listOf("شمارش درگاه به‌جای بودجه‌ی توان", "UPS فقط برای ضبط‌کننده", "یکی دانستن IP و IK")),
                HeadingBlock("block:t418:36", 36, "36", SourceTrace("#lesson-35/body/36", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t418:37", 37, "37", SourceTrace("#lesson-35/body/37", null, null), "quiz:t418:1"),
                HeadingBlock("block:t418:44", 44, "44", SourceTrace("#lesson-35/body/44", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t418:45", 45, "45", SourceTrace("#lesson-35/body/45", null, null), "هنگام قطع برق ضبط‌کننده روشن می‌ماند ولی تصویر ندارد. محتمل‌ترین شکاف؟"),
                ParagraphBlock("block:t418:46", 46, "46", SourceTrace("#lesson-35/body/46", null, null), "مدت نگهداری آرشیو کوتاه‌تر از زمان قطعی است"),
                ParagraphBlock("block:t418:47", 47, "47", SourceTrace("#lesson-35/body/47", null, null), "رمز مدیر پس از قطع برق به حالت پیش‌فرض برگشته"),
                ParagraphBlock("block:t418:48", 48, "48", SourceTrace("#lesson-35/body/48", null, null), "درجه‌ی IK دوربین‌ها برای نوسان برق پایین است"),
                ParagraphBlock("block:t418:49", 49, "49", SourceTrace("#lesson-35/body/49", null, null), "سوئیچ یا تغذیه‌ی دوربین‌ها روی UPS نیست"),
                HeadingBlock("block:t418:50", 50, "50", SourceTrace("#lesson-35/body/50", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t418:51", 51, "51", SourceTrace("#lesson-35/body/51", null, null), "پاسخ صحیح: گزینه د. همه‌ی زنجیره‌ی تصویر باید تغذیه‌ی پشتیبان داشته باشد."),
                HeadingBlock("block:t418:52", 52, "52", SourceTrace("#lesson-35/body/52", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t418:53", 53, "53", SourceTrace("#lesson-35/body/53", null, null), "برای دوربین در محل در معرض ضربه‌ی عمدی، کدام معیار مقاومت ضربه را بیان می‌کند؟"),
                ParagraphBlock("block:t418:54", 54, "54", SourceTrace("#lesson-35/body/54", null, null), "IK"),
                ParagraphBlock("block:t418:55", 55, "55", SourceTrace("#lesson-35/body/55", null, null), "IP"),
                ParagraphBlock("block:t418:56", 56, "56", SourceTrace("#lesson-35/body/56", null, null), "DORI"),
                ParagraphBlock("block:t418:57", 57, "57", SourceTrace("#lesson-35/body/57", null, null), "NTP"),
                HeadingBlock("block:t418:58", 58, "58", SourceTrace("#lesson-35/body/58", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t418:59", 59, "59", SourceTrace("#lesson-35/body/59", null, null), "پاسخ صحیح: گزینه الف. IK مقاومت ضربه و IP حفاظت در برابر نفوذ ذرات و آب است."),
                HeadingBlock("block:t418:60", 60, "60", SourceTrace("#lesson-35/body/60", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t418:61", 61, "61", SourceTrace("#lesson-35/body/61", null, null), "چند دوربین محوطه پس از رعدوبرق خراب شده‌اند. چه بررسی می‌کنید؟"),
                ParagraphBlock("block:t418:62", 62, "62", SourceTrace("#lesson-35/body/62", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t418:63", 63, "63", SourceTrace("#lesson-35/body/63", null, null), "ابتدا ایمنی و حفظ شواهد؛ سپس هم‌بندی و ارت، وجود و وضعیت SPD در برق و داده، مسیر کابل بیرونی و امکان استفاده از فیبر بین ساختمان‌ها. اندازه‌گیری را به متخصص برق می‌سپارم."),
                HeadingBlock("block:t418:64", 64, "64", SourceTrace("#lesson-35/body/64", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t418:65", 65, "65", SourceTrace("#lesson-35/body/65", null, null), "بودجه‌ی توان مستند است"),
                ChecklistBlock("block:t418:66", 66, "66", SourceTrace("#lesson-35/body/66", null, null), "زمان پشتیبانی با آزمون تأیید شده"),
                ChecklistBlock("block:t418:67", 67, "67", SourceTrace("#lesson-35/body/67", null, null), "تاریخ باتری ثبت است"),
                ChecklistBlock("block:t418:68", 68, "68", SourceTrace("#lesson-35/body/68", null, null), "ورودی کابل محفظه‌ها آب‌بندی است"),
                ParagraphBlock("block:t418:69", 69, "69", SourceTrace("#lesson-35/body/69", null, null), "مراجع مرتبط (شماره‌ی بند ذکر نشده است): IEEE 802.3؛ IEC 60529؛ IEC 62262؛ IEC 62305 (حفاظت در برابر صاعقه).")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t418:1", source = SourceTrace("#lesson-35/body/37", null, null), topicId = "t418", ordinalInTopic = 1, question = "سوئیچی ۲۴ درگاه PoE و بودجه‌ی ۱۹۰ W دارد. ۱۶ دوربین با تخصیص ۱۵٫۴ W متصل می‌شوند. نتیجه؟", options = listOf("کافی است، چون هنوز ۸ درگاه سوئیچ خالی مانده است", "بودجه کافی نیست؛ نیاز تخصیص حدود ۲۴۶ W است", "کافی است، چون ولتاژ PoE حدود ۴۸ ولت و جریان کم است", "با کابل کوتاه‌تر، همین بودجه برای همه کافی می‌شود"), correctOptionIndexes = listOf(1), explanation = "پاسخ صحیح: گزینه ب. ۱۶×۱۵٫۴ = ۲۴۶٫۴ W بیش از ۱۹۰ W است. اگر سوئیچ تخصیص پویا دارد، باید بیشینه‌ی مصرف واقعی اثبات شود.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
