package ir.cctvacademy.nativeapp.content

object Chapter28T394Pack : NativeContentPack {
    override val id: String = "chapter-28-t394"

    private fun src(n: Int) = SourceTrace("#lesson-11/body/$n", null, null)
    private fun h(n: Int, t: String) = HeadingBlock("block:t394:$n", n, "$n", src(n), 3, t, "section_heading")
    private fun p(n: Int, t: String) = ParagraphBlock("block:t394:$n", n, "$n", src(n), t)
    private fun list(n: Int, ordered: Boolean, vararg items: String) = ListBlock("block:t394:$n", n, "$n", src(n), ordered = ordered, items = items.toList())
    private fun table(n: Int, vararg rows: String) = TableBlock("block:t394:$n", n, "$n", src(n), rows.mapIndexed { i, r -> r.split("|").map { TableCell(it, i == 0, 1, 1) } })
    private fun check(n: Int, t: String) = ChecklistBlock("block:t394:$n", n, "$n", src(n), t)
    private fun q(n: Int) = QuizBlock("block:t394:${30 + n}", 30 + n, "${30 + n}", src(30 + n), "quiz:t394:$n")

    private fun quiz(n: Int, question: String, correct: Int, why: String, vararg options: String) = AcademyQuiz(
        id = "quiz:t394:$n", source = src(30 + n), topicId = "t394", ordinalInTopic = n, question = question,
        options = options.toList(), correctOptionIndexes = listOf(correct),
        explanation = "پاسخ صحیح: گزینه ${listOf("الف", "ب", "ج", "د")[correct]}. $why",
    )

    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t394"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t394", sourceHtmlId = "lesson-11", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-11", "lesson-11", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 11", learningNumber = 11, title = "امنیت فیزیکی دوربین‌ها و زیرساخت", displayOrder = 11,
                blocks = listOf(
                    p(1, "هدف: دوربین، کابل، تغذیه، سوئیچ PoE، رک و NVR طوری محافظت شوند که دستکاری یا قطع تصویر سریع کشف و ثبت شود."),
                    h(2, "اصطلاحات کلیدی"),
                    table(3, "اصطلاح|معنی و کاربرد", "Tamper Detection|کشف پوشاندن، تار کردن یا چرخاندن دوربین (بسته به مدل)", "Video Loss|قطع سیگنال تصویر کانال", "IP66|ضد نفوذ گردوغبار و مقاوم در برابر فوران قوی آب", "IK10|مقاومت بدنه در برابر ضربه ۲۰ ژول", "PoE 802.3af / at|حداکثر توان خروجی پورت: ۱۵٫۴ / ۳۰ وات", "Port Security|محدود کردن MAC مجاز روی پورت سوئیچ", "802.1X|احراز هویت تجهیز پیش از ورود به شبکه"),
                    h(4, "مراحل تنظیم و آزمون (مسیر منو در برندها متفاوت است)"),
                    list(5, true, "Tamper Detection را فعال و ناحیه، حساسیت و زمان‌بندی را تنظیم کن", "برای Tamper، Video Loss، قطع شبکه و خطای HDD اعلان و ثبت Log تعریف کن", "ساعت دوربین‌ها و NVR را با NTP یکسان کن", "پورت‌های بدون استفاده سوئیچ را خاموش کن", "با مجوز و در پنجره زمانی مصوب: لنز را بپوشان، کابل را جدا کن و هشدار، Log و زمان اعلان را ثبت کن"),
                    h(6, "نمونه دستور سوئیچ Cisco"),
                    list(7, false, "switchport mode access", "switchport port-security", "switchport port-security maximum 1", "switchport port-security mac-address sticky", "switchport port-security violation shutdown", "show port-security interface gi0/5", "show power inline gi0/5"),
                    h(8, "محاسبه افت ولتاژ ۱۲ ولت DC"),
                    p(9, "فرمول: ΔV = 2 × L × I × (ρ ÷ A). برای L=50 متر، I=1 آمپر، مس با ρ=0.0175 و A=0.75 میلی‌متر مربع: ΔV ≈ 2.33 ولت؛ پس حدود 9.67 ولت به دوربین می‌رسد. آن را با حداقل ولتاژ دیتاشیت مقایسه کن."),
                    h(10, "عیب‌یابی"),
                    table(11, "علامت|علت محتمل|آزمون|رفع", "پورت err-disabled|تخلف Port Security|show port-security|بررسی تجهیز، سپس shutdown و no shutdown", "دوربین PoE خاموش است|کابل، استاندارد PoE یا بودجه توان|show power inline و تست کابل|اصلاح کابل یا تأمین توان", "قطعی تصویر در شب|افت ولتاژ با روشن شدن IR|اندازه‌گیری ولتاژ زیر بار|کابل ضخیم‌تر یا تغذیه نزدیک‌تر", "هشدار Tamper کاذب|حساسیت زیاد، تغییر نور یا حشره|بازبینی تصویر لحظه رخداد|تنظیم حساسیت و تمیزکاری"),
                    h(12, "سناریوی میدانی"),
                    p(13, "دوربین ورودی ساعت ۰۲:۰۰ قطع و ۰۲:۰۷ وصل شده است. Log دوربین، NVR و سوئیچ، سابقه ورود به محل رک و تصاویر دوربین‌های مجاور را تطبیق بده و علت برق، کابل یا دستکاری را با شاهد تفکیک کن."),
                    h(14, "چک‌لیست تحویل"),
                    check(15, "رک و اتاق ضبط قفل و ثبت ورود دارد"),
                    check(16, "کابل در داکت یا لوله و اتصالات خارج از دسترس است"),
                    check(17, "هشدار Tamper و قطع تصویر آزموده و ثبت شده است"),
                    h(18, "آزمون چهارگزینه‌ای"),
                    q(1), q(2), q(3), q(4), q(5),
                ),
            )),
            appendices = emptyList(),
            quizzes = listOf(
                quiz(1, "دوربین روشن و متصل است اما زاویه آن به سمت دیوار چرخانده شده. کدام هشدار مناسب‌تر است؟", 2, "سیگنال قطع نشده و فقط صحنه تغییر کرده است.", "Video Loss", "HDD Error", "Tamper یا Scene Change", "IP Conflict"),
                quiz(2, "پس از تعویض دوربین، پورت سوئیچ err-disabled شده است. محتمل‌ترین علت؟", 0, "MAC جدید با MAC ثبت‌شده sticky تطابق ندارد.", "تخلف Port Security به دلیل MAC جدید", "پر شدن هارد NVR", "کم بودن Bitrate دوربین", "خاموش بودن WDR"),
                quiz(3, "دوربین فقط شب‌ها ری‌استارت می‌شود. نخستین آزمون مناسب؟", 1, "روشن شدن IR مصرف را بالا می‌برد.", "تغییر رمز کاربر", "اندازه‌گیری ولتاژ یا توان PoE هنگام روشن بودن IR", "فرمت هارد", "تغییر کدک به H.264"),
                quiz(4, "برای دوربین در دسترس عموم و در معرض ضربه، کدام مشخصه مقاومت مکانیکی را نشان می‌دهد؟", 3, "IK درجه مقاومت ضربه است و IP مقاومت نفوذ آب و گردوغبار.", "IP66", "WDR 120 dB", "802.3at", "IK10"),
                quiz(5, "چرا پیش از تطبیق Logهای دوربین، NVR و سوئیچ باید NTP بررسی شود؟", 0, "بدون ساعت یکسان ترتیب رخدادها قابل اثبات نیست.", "برای درست بودن ترتیب زمانی رخدادها", "برای افزایش ظرفیت هارد", "برای کاهش افت ولتاژ", "برای افزایش برد IR"),
            ),
            practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
