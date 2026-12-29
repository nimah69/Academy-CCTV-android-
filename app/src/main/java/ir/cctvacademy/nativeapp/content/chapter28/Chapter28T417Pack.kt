// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T417Pack : NativeContentPack {
    override val id: String = "chapter-28-t417"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t417"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t417", sourceHtmlId = "lesson-34", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-34", "lesson-34", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 34", learningNumber = 34, title = "سخت‌سازی و امنیت سایبری دوربین، ضبط‌کننده و VMS", displayOrder = 34,
                blocks = listOf(
                ParagraphBlock("block:t417:1", 1, "1", SourceTrace("#lesson-34/body/1", null, null), "دوربین و ضبط‌کننده‌ی IP رایانه‌هایی متصل به شبکه‌اند. سخت‌سازی (Hardening) یعنی کاهش سطح حمله و اثبات آن با شواهد. این درس ارزیابی دفاعی و مجاز را آموزش می‌دهد و دستور نفوذ یا بهره‌برداری ندارد."),
                HeadingBlock("block:t417:2", 2, "2", SourceTrace("#lesson-34/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t417:3", 3, "3", SourceTrace("#lesson-34/body/3", null, null), ordered = false, items = listOf("تهدیدهای شناخته‌شده در سطح مفهوم: بدافزارهای رباتی IoT (مانند Mirai) با سوءاستفاده از اعتبارنامه‌ی پیش‌فرض، جعل ARP و شنود، منع خدمت (DoS)", "حذف اعتبارنامه‌ی پیش‌فرض، رمز یکتا، نقش‌بندی (RBAC) و احراز چندعاملی (MFA) هرجا پشتیبانی شود", "غیرفعال‌سازی سرویس‌های غیرضروری مانند Telnet، UPnP و اتصال ابری بلااستفاده", "TLS، ‏SRTP، احراز درگاه شبکه (IEEE 802.1X)، ‏VLAN و فهرست کنترل دسترسی (ACL)؛ دسترسی راه دور از مسیر VPN", "امضای ثابت‌افزار (Firmware Signing)، بوت امن (Secure Boot) و رهگیری CVE و شدت آن (CVSS)", "کنترل", "شاهد قابل قبول", "شاهد ناکافی", "رمز پیش‌فرض حذف شده", "گزارش پیکربندی یا مشاهده‌ی مجاز فرایند راه‌اندازی", "اظهار «عوض کرده‌ایم»", "سرویس غیرضروری غیرفعال است", "خروجی تنظیمات هر گروه دستگاه", "تنظیمات یک دستگاه نمونه بدون روش نمونه‌گیری", "وصله‌ی مدیریت‌شده", "نسخه، اطلاعیه‌ی سازنده، تاریخ اعمال و آزمون", "«آخرین نسخه است»", "ثبت رویداد مرکزی", "رکورد ورود ناموفق در سامانه‌ی مقصد", "روشن‌بودن گزینه‌ی لاگ", "امتیاز CVSS شدت فنی است، نه ریسک سازمان؛ مواجهه، کنترل جبرانی و اهمیت دارایی جداگانه سنجیده می‌شوند. فعال‌کردن 802.1X یا رمزنگاری بدون آزمون سازگاری می‌تواند دوربین را از دسترس خارج کند.")),
                HeadingBlock("block:t417:24", 24, "24", SourceTrace("#lesson-34/body/24", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t417:25", 25, "25", SourceTrace("#lesson-34/body/25", null, null), ordered = true, items = listOf("دارایی‌ها و نسخه‌ها را از منبع معتبر فهرست کن", "هر دستگاه را با خط مبنای مصوب مقایسه کن", "اطلاعیه‌های امنیتی سازنده را با نسخه‌ها تطبیق بده", "برای دستگاه بدون پشتیبانی کنترل جبرانی و تاریخ جایگزینی تعیین کن", "تغییر را مرحله‌ای، با پشتیبان و بازآزمایی اجرا کن")),
                HeadingBlock("block:t417:30", 30, "30", SourceTrace("#lesson-34/body/30", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t417:31", 31, "31", SourceTrace("#lesson-34/body/31", null, null), ordered = false, items = listOf("اتکا به VLAN به‌عنوان تنها کنترل", "انتشار مستقیم درگاه دستگاه در اینترنت", "اسکن فعال بدون مجوز")),
                HeadingBlock("block:t417:34", 34, "34", SourceTrace("#lesson-34/body/34", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t417:35", 35, "35", SourceTrace("#lesson-34/body/35", null, null), "quiz:t417:1"),
                HeadingBlock("block:t417:42", 42, "42", SourceTrace("#lesson-34/body/42", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t417:43", 43, "43", SourceTrace("#lesson-34/body/43", null, null), "دوربین‌ها دیگر وصله دریافت نمی‌کنند و تعویض فوری ممکن نیست. اقدام مناسب؟"),
                ParagraphBlock("block:t417:44", 44, "44", SourceTrace("#lesson-34/body/44", null, null), "تفکیک و محدودکردن ارتباطات، ثبت ریسک با مالک و برنامه‌ی جایگزینی"),
                ParagraphBlock("block:t417:45", 45, "45", SourceTrace("#lesson-34/body/45", null, null), "ادامه‌ی کار بدون تغییر، چون هنوز تصویر سالم دارند"),
                ParagraphBlock("block:t417:46", 46, "46", SourceTrace("#lesson-34/body/46", null, null), "نصب ثابت‌افزار اصلاح‌شده‌ی منتشرشده در منبع نامعتبر و بازبینی دوباره‌ی ریسک"),
                ParagraphBlock("block:t417:47", 47, "47", SourceTrace("#lesson-34/body/47", null, null), "خاموش‌کردن ثبت رویداد تا بار دستگاه قدیمی کم شود"),
                HeadingBlock("block:t417:48", 48, "48", SourceTrace("#lesson-34/body/48", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t417:49", 49, "49", SourceTrace("#lesson-34/body/49", null, null), "پاسخ صحیح: گزینه الف. کنترل جبرانی همراه پذیرش مستند ریسک و تاریخ جایگزینی لازم است."),
                HeadingBlock("block:t417:50", 50, "50", SourceTrace("#lesson-34/body/50", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t417:51", 51, "51", SourceTrace("#lesson-34/body/51", null, null), "امتیاز CVSS بالای یک آسیب‌پذیری به‌تنهایی چه چیزی را تعیین نمی‌کند؟"),
                ParagraphBlock("block:t417:52", 52, "52", SourceTrace("#lesson-34/body/52", null, null), "شدت فنی اعلام‌شده برای همان آسیب‌پذیری"),
                ParagraphBlock("block:t417:53", 53, "53", SourceTrace("#lesson-34/body/53", null, null), "ریسک واقعی آن برای این سازمان"),
                ParagraphBlock("block:t417:54", 54, "54", SourceTrace("#lesson-34/body/54", null, null), "لزوم بررسی نسخه‌ی دستگاه‌های سازمان"),
                ParagraphBlock("block:t417:55", 55, "55", SourceTrace("#lesson-34/body/55", null, null), "وجود یک شناسه‌ی ثبت‌شده برای آسیب‌پذیری"),
                HeadingBlock("block:t417:56", 56, "56", SourceTrace("#lesson-34/body/56", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t417:57", 57, "57", SourceTrace("#lesson-34/body/57", null, null), "پاسخ صحیح: گزینه ب. ریسک به مواجهه، کنترل‌ها و اهمیت دارایی نیز وابسته است."),
                HeadingBlock("block:t417:58", 58, "58", SourceTrace("#lesson-34/body/58", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t417:59", 59, "59", SourceTrace("#lesson-34/body/59", null, null), "سخت‌سازی ۶۰ دوربین را چگونه ممیزی می‌کنید؟"),
                ParagraphBlock("block:t417:60", 60, "60", SourceTrace("#lesson-34/body/60", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t417:61", 61, "61", SourceTrace("#lesson-34/body/61", null, null), "خط مبنای مصوب و فهرست دارایی می‌گیرم، روش نمونه‌گیری بر اساس مدل و ناحیه را اعلام می‌کنم، تنظیمات را با مجوز مشاهده می‌کنم، نتیجه را به نمونه محدود می‌کنم و انحراف هر گروه را با مسئول و موعد ثبت می‌کنم."),
                HeadingBlock("block:t417:62", 62, "62", SourceTrace("#lesson-34/body/62", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t417:63", 63, "63", SourceTrace("#lesson-34/body/63", null, null), "حساب پیش‌فرض و مشترک تعیین تکلیف شده"),
                ChecklistBlock("block:t417:64", 64, "64", SourceTrace("#lesson-34/body/64", null, null), "دسترسی راه دور مستقیم وجود ندارد"),
                ChecklistBlock("block:t417:65", 65, "65", SourceTrace("#lesson-34/body/65", null, null), "دستگاه‌های خارج از پشتیبانی فهرست شده‌اند"),
                ChecklistBlock("block:t417:66", 66, "66", SourceTrace("#lesson-34/body/66", null, null), "رویداد ورود ناموفق ثبت و بازبینی می‌شود"),
                ParagraphBlock("block:t417:67", 67, "67", SourceTrace("#lesson-34/body/67", null, null), "مراجع مرتبط (شماره‌ی بند ذکر نشده است): IEC 62443 (محیط‌های صنعتی، در محدوده‌ی کاربرد)؛ ISO/IEC 27001 و 27002؛ NIST SP 800-82 Rev.3.")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t417:1", source = SourceTrace("#lesson-34/body/35", null, null), topicId = "t417", ordinalInTopic = 1, question = "پشتیبانی از راه دور لازم است. کدام طرح دفاع‌پذیرتر است؟", options = listOf("بازکردن درگاه NVR روی اینترنت با رمز بسیار طولانی", "تغییر درگاه پیش‌فرض و انتشار آن فقط برای پیمانکار", "حساب مشترک دائمی پیمانکار با دسترسی کامل مدیریتی", "VPN با حساب فردی، احراز چندعاملی، دسترسی زمان‌دار و ثبت"), correctOptionIndexes = listOf(3), explanation = "پاسخ صحیح: گزینه د. دسترسی محدود، قابل انتساب و زمان‌دار سطح مواجهه را کم می‌کند.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
