// Generated from the approved 37-lesson CCTV curriculum project.
package ir.cctvacademy.nativeapp.content

object Chapter28T416Pack : NativeContentPack {
    override val id: String = "chapter-28-t416"
    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t416"), SourceTrace("project:CCTV_Chapter_37_Lessons.html", null, null))),
            topics = listOf(AcademyTopic(
                id = "t416", sourceHtmlId = "lesson-33", source = SourceTrace("project:CCTV_Chapter_37_Lessons.html#lesson-33", "lesson-33", null),
                chapterGroupId = "group:nav-28", displayLabel = "فصل ۲۸ · موضوع 33", learningNumber = 33, title = "فشرده‌سازی، پهنای باند، پروتکل‌ها و درگاه‌ها", displayOrder = 33,
                blocks = listOf(
                ParagraphBlock("block:t416:1", 1, "1", SourceTrace("#lesson-33/body/1", null, null), "طراحی IP بدون شناخت جریان داده ناقص است. کدک (Codec) مانند H.264 و H.265، نرخ بیت ثابت یا متغیر (CBR/VBR)، نرخ فریم و فاصله‌ی فریم کلیدی (GOP) بر پهنای باند، ذخیره‌سازی و کیفیت اثر دارند. ارزیاب باید بداند هر درگاه باز چه کارکردی دارد؛ شماره‌ی درگاه قابل تغییر است و به‌تنهایی هویت سرویس را ثابت نمی‌کند."),
                HeadingBlock("block:t416:2", 2, "2", SourceTrace("#lesson-33/body/2", null, null), 3, "محورهای یادگیری و کنترل", "section_heading"),
                ListBlock("block:t416:3", 3, "3", SourceTrace("#lesson-33/body/3", null, null), ordered = false, items = listOf("جریان اصلی (Main Stream) برای ضبط و جریان فرعی (Sub Stream) برای نمایش چندتصویری", "Unicast در برابر Multicast و نقش IGMP Snooping در سوئیچ", "ONVIF برای تعامل‌پذیری؛ Profile T برای ویدئو، G برای ضبط و بازیابی، M برای فراداده و رویداد", "پایان پشتیبانی ONVIF از Profile S در ۳۱ مارس ۲۰۲۷؛ سامانه‌های نصب‌شده از کار نمی‌افتند ولی باید در برنامه‌ی ارتقا ثبت شوند", "همگام‌سازی زمان با NTP", "سرویس", "درگاه متداول", "نکته‌ی ارزیابی", "RTSP", "۵۵۴ TCP", "کنترل جریان؛ ممکن است رمزنشده باشد", "RTSPS", "۳۲۲ TCP", "RTSP روی TLS", "HTTP / HTTPS", "۸۰ / ۴۴۳", "مدیریت وب؛ HTTP رمزنشده است", "WS-Discovery (کشف ONVIF)", "۳۷۰۲ UDP", "سرویس ONVIF معمولاً روی HTTP/HTTPS است", "SNMP / Trap", "۱۶۱ / ۱۶۲ UDP", "SNMPv3 را ترجیح دهید", "NTP", "۱۲۳ UDP", "مبنای خط زمانی شواهد", "Syslog / روی TLS", "۵۱۴ / ۶۵۱۴", "۵۱۴ متداول و رمزنشده است", "RADIUS", "۱۸۱۲ / ۱۸۱۳ UDP", "احراز هویت و حساب‌داری", "RTP / RTCP", "پویا", "داده‌ی رسانه و گزارش کیفیت؛ SRTP برای رمزنگاری", "درگاه‌های خدمت اختصاصی دستگاه‌ها متفاوت‌اند و باید از مستندات رسمی همان محصول و تنظیمات واقعی استخراج شوند.", "مثال محاسباتی: پهنای باند ضبط", "۳۲ دوربین × ۴ Mbps = ۱۲۸ Mbps ورودی ضبط‌کننده. با حاشیه‌ی ۲۰٪ حدود ۱۵۴ Mbps. مشاهده‌ی هم‌زمان، بازپخش و ارسال بین‌سایتی جداگانه افزوده می‌شوند. ظرفیت ورودی اعلامی ضبط‌کننده (Incoming Bandwidth) باید با این مجموع مقایسه شود.")),
                HeadingBlock("block:t416:41", 41, "41", SourceTrace("#lesson-33/body/41", null, null), 3, "رویه پیشنهادی اجرای بررسی", "section_heading"),
                ListBlock("block:t416:42", 42, "42", SourceTrace("#lesson-33/body/42", null, null), ordered = true, items = listOf("کدک، نرخ بیت، فریم و GOP هر گروه دوربین را ثبت کن", "نرخ واقعی را در صحنه‌ی شلوغ و شب اندازه بگیر", "بودجه‌ی پهنای باند هر لینک و ضبط‌کننده را بساز", "سرویس‌های فعال را با فهرست مجاز تطبیق بده", "سازگاری قابلیت‌های موردنیاز را عملاً آزمون کن")),
                HeadingBlock("block:t416:47", 47, "47", SourceTrace("#lesson-33/body/47", null, null), 3, "خطاهای رایج در قضاوت کارشناسی", "section_heading"),
                ListBlock("block:t416:48", 48, "48", SourceTrace("#lesson-33/body/48", null, null), ordered = false, items = listOf("فرض سازگاری کامل فقط از روی نشان ONVIF", "محاسبه با نرخ بیت تبلیغاتی H.265", "بستن درگاه بدون شناخت وابستگی")),
                HeadingBlock("block:t416:51", 51, "51", SourceTrace("#lesson-33/body/51", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                QuizBlock("block:t416:52", 52, "52", SourceTrace("#lesson-33/body/52", null, null), "quiz:t416:1"),
                HeadingBlock("block:t416:59", 59, "59", SourceTrace("#lesson-33/body/59", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t416:60", 60, "60", SourceTrace("#lesson-33/body/60", null, null), "درگاه پیش‌فرض RTSP کدام است؟"),
                ParagraphBlock("block:t416:61", 61, "61", SourceTrace("#lesson-33/body/61", null, null), "۴۴۳"),
                ParagraphBlock("block:t416:62", 62, "62", SourceTrace("#lesson-33/body/62", null, null), "۱۶۱"),
                ParagraphBlock("block:t416:63", 63, "63", SourceTrace("#lesson-33/body/63", null, null), "۱۲۳"),
                ParagraphBlock("block:t416:64", 64, "64", SourceTrace("#lesson-33/body/64", null, null), "۵۵۴"),
                HeadingBlock("block:t416:65", 65, "65", SourceTrace("#lesson-33/body/65", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t416:66", 66, "66", SourceTrace("#lesson-33/body/66", null, null), "پاسخ صحیح: گزینه د. ۴۴۳ مربوط به HTTPS، ۱۶۱ به SNMP و ۱۲۳ به NTP است."),
                HeadingBlock("block:t416:67", 67, "67", SourceTrace("#lesson-33/body/67", null, null), 3, "آزمون چهارگزینه‌ای", "section_heading"),
                ParagraphBlock("block:t416:68", 68, "68", SourceTrace("#lesson-33/body/68", null, null), "دوربین جدید نشان ONVIF دارد ولی رویداد تشخیص حرکت در VMS دریافت نمی‌شود. اقدام درست چیست؟"),
                ParagraphBlock("block:t416:69", 69, "69", SourceTrace("#lesson-33/body/69", null, null), "دوربین را جعلی اعلام و تعویض آن را از پیمانکار مطالبه کنم"),
                ParagraphBlock("block:t416:70", 70, "70", SourceTrace("#lesson-33/body/70", null, null), "درگاه RTSP را از ۵۵۴ تغییر دهم و دوربین را دوباره اضافه کنم"),
                ParagraphBlock("block:t416:71", 71, "71", SourceTrace("#lesson-33/body/71", null, null), "پروفایل‌ها و قابلیت مشخص هر دو سمت را بررسی و عملاً آزمون کنم"),
                ParagraphBlock("block:t416:72", 72, "72", SourceTrace("#lesson-33/body/72", null, null), "رمزنگاری را خاموش کنم تا رویدادها بدون مانع ارسال شوند"),
                HeadingBlock("block:t416:73", 73, "73", SourceTrace("#lesson-33/body/73", null, null), 3, "نمایش پاسخ و تحلیل", "section_heading"),
                ParagraphBlock("block:t416:74", 74, "74", SourceTrace("#lesson-33/body/74", null, null), "پاسخ صحیح: گزینه ج. انطباق باید برای هر دو سمت و برای قابلیت موردنیاز احراز شود."),
                HeadingBlock("block:t416:75", 75, "75", SourceTrace("#lesson-33/body/75", null, null), 3, "پرسش مصاحبه تخصصی", "section_heading"),
                ParagraphBlock("block:t416:76", 76, "76", SourceTrace("#lesson-33/body/76", null, null), "چرا درگاه غیراستاندارد امنیت محسوب نمی‌شود؟"),
                ParagraphBlock("block:t416:77", 77, "77", SourceTrace("#lesson-33/body/77", null, null), "پاسخ نمونه"),
                ParagraphBlock("block:t416:78", 78, "78", SourceTrace("#lesson-33/body/78", null, null), "تغییر شماره‌ی درگاه سرویس را پنهان نمی‌کند و احراز هویت یا رمزنگاری نمی‌افزاید. کنترل اصلی محدودکردن دسترسی، احراز هویت قوی، رمزنگاری، وصله و ثبت رویداد است."),
                HeadingBlock("block:t416:79", 79, "79", SourceTrace("#lesson-33/body/79", null, null), 3, "چک‌لیست میدانی", "section_heading"),
                ChecklistBlock("block:t416:80", 80, "80", SourceTrace("#lesson-33/body/80", null, null), "جدول جریان با مالک و هدف موجود است"),
                ChecklistBlock("block:t416:81", 81, "81", SourceTrace("#lesson-33/body/81", null, null), "سرویس‌های رمزنشده مشخص و تعیین تکلیف شده‌اند"),
                ChecklistBlock("block:t416:82", 82, "82", SourceTrace("#lesson-33/body/82", null, null), "ظرفیت لینک تجمیعی کافی است"),
                ChecklistBlock("block:t416:83", 83, "83", SourceTrace("#lesson-33/body/83", null, null), "اختلاف زمان دستگاه‌ها پایش می‌شود"),
                ParagraphBlock("block:t416:84", 84, "84", SourceTrace("#lesson-33/body/84", null, null), "مراجع مرتبط (شماره‌ی بند ذکر نشده است): اسناد رسمی ONVIF؛ IEC 62676-2 (پروتکل‌های انتقال ویدئو)؛ فهرست درگاه‌های IANA.")
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t416:1", source = SourceTrace("#lesson-33/body/52", null, null), topicId = "t416", ordinalInTopic = 1, question = "برای نمایش هم‌زمان ۱۶ دوربین روی یک ایستگاه، کدام رویکرد معمولاً بار کمتری ایجاد می‌کند؟", options = listOf("دریافت هر ۱۶ جریان اصلی و کوچک‌کردن آن‌ها در ایستگاه", "توقف موقت ضبط هنگام نمایش تا بار ضبط‌کننده کم شود", "استفاده از جریان فرعی در چیدمان چندتصویری", "افزایش زیاد GOP آرشیو تا بار رمزگشایی ایستگاه کم شود"), correctOptionIndexes = listOf(2), explanation = "پاسخ صحیح: گزینه ج. جریان فرعی وضوح و نرخ بیت کمتری دارد و برای کاشی‌های کوچک کافی است.")), practices = emptyList(), labs = emptyList(), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
