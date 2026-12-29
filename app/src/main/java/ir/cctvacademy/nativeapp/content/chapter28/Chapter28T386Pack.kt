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

                HeadingBlock("block:t386:100", 100, "100", SourceTrace("#t386/native-practice[1]"), 3, "تمرین مهارتی", "section_heading"),
                PracticeBlock("block:t386:101", 101, "101", SourceTrace("#t386/native-practice[1]"), Chapter28PracticalTraining.practiceId("t386")),
                HeadingBlock("block:t386:102", 102, "102", SourceTrace("#t386/native-lab[1]"), 3, "کارگاه اجرایی", "section_heading"),
                LabBlock("block:t386:103", 103, "103", SourceTrace("#t386/native-lab[1]"), Chapter28PracticalTraining.labId("t386")),

                HeadingBlock("block:t386:104", 104, "104", SourceTrace("#t386/native-technical[1]"), 3, "زنجیره سیگنال و اجزای واقعی سامانه", "section_heading"),
                ParagraphBlock("block:t386:105", 105, "105", SourceTrace("#t386/native-technical[1]"), "در یک سامانه CVBS متداول، حسگر و پردازشگر دوربین تصویر را به سیگنال ویدئویی مرکب تبدیل می‌کنند. سیگنال شامل اطلاعات روشنایی، رنگ و هم‌زمان‌سازی است و از خروجی ۷۵ اهم دوربین، کابل کواکسیال و اتصال BNC به ورودی متناظر DVR می‌رسد. DVR سیگنال را دریافت و دیجیتال‌سازی می‌کند، آن را با کُدک انتخاب‌شده فشرده می‌سازد و در دیسک ذخیره می‌کند؛ خروجی HDMI دستگاه مسیر جداگانه‌ای برای نمایش است. قطع تصویر در مانیتور الزاماً به معنی قطع ضبط نیست؛ وضعیت Live، Recording و Playback باید مستقل بررسی شود."),
                CodeBlock("block:t386:106", 106, "106", SourceTrace("#t386/native-technical[1]"), "Camera / CVBS OUT (75 Ω)\n        │\n        └── BNC ── Coax ── BNC ── DVR Analog IN\n                                  ├── Decoder / digitizer\n                                  ├── Video encoder ── HDD\n                                  └── HDMI / VGA ── Monitor", "text"),
                ParagraphBlock("block:t386:107", 107, "107", SourceTrace("#t386/native-technical[1]"), "در طراحی مسیر، کابل تصویر و تغذیه را دو مسیر مستقل در نظر بگیر. تغذیه ممکن است از آداپتور محلی یا منبع چندخروجی مرکزی تأمین شود. در منبع مرکزی، افت ولتاژ کابل تغذیه، اتصال مشترک زمین و ظرفیت واقعی منبع زیر بار می‌تواند باعث ریست دوربین یا ناپایداری تصویر شود. مسیر سیگنال را از نظر طول، نوع کابل، کیفیت شیلد، شعاع خمش، اتصالات میانی و عبور موازی از کابل‌های قدرت بررسی کن؛ حد مجاز طول را از مشخصات همان کابل و تجهیزات بگیر، نه از یک عدد عمومی."),
                HeadingBlock("block:t386:108", 108, "108", SourceTrace("#t386/native-technical[1]"), 3, "اصطلاحات و معیارهای الکتریکی مسیر", "section_heading"),
                TableBlock("block:t386:109", 109, "109", SourceTrace("#t386/native-technical[1]"), rows = listOf(
                    listOf(TableCell("مفهوم", true), TableCell("معنا در پروژه", true), TableCell("خطای رایج", true)),
                    listOf(TableCell("۷۵ Ω", false), TableCell("امپدانس مشخصه مسیر و ورودی/خروجی ویدئو", false), TableCell("استفاده از کابل یا اتصال نامتناسب و ایجاد بازتاب", false)),
                    listOf(TableCell("BNC", false), TableCell("رابط فیزیکی اتصال کواکسیال", false), TableCell("فرض سازگاری فرمت فقط از روی یکسان بودن فیش", false)),
                    listOf(TableCell("CVBS", false), TableCell("ویدئوی مرکب با روشنایی، رنگ و هم‌زمان‌سازی", false), TableCell("اشتباه گرفتن آن با فرمت‌های HD آنالوگ", false)),
                    listOf(TableCell("Ground loop", false), TableCell("اختلاف پتانسیل زمین میان تجهیزات متصل", false), TableCell("حذف ارت حفاظتی به‌جای یافتن علت اختلاف زمین", false)),
                    listOf(TableCell("Video balun", false), TableCell("تبدیل اتصال نامتعادل کواکسیال به زوج‌تابیده متعادل", false), TableCell("استفاده از یک سمت یا نوع نامتناسب و انتظار عملکرد تضمینی", false))
                )),
                ParagraphBlock("block:t386:110", 110, "110", SourceTrace("#t386/native-technical[1]"), "در اتصال ۷۵ اهم، امپدانس خروجی دوربین، کابل، اتصالات و ورودی DVR باید با هم سازگار باشند. اتصال T یا تقسیم غیرفعال بدون طراحی مناسب می‌تواند امپدانس را تغییر دهد. اگر ورودی دارای ترمینیشن داخلی است، ترمیناتور اضافی را کورکورانه اضافه نکن. در مسیرهای زوج‌تابیده، از بالون‌های سازگار و زوج‌های مستقل استفاده کن و از کنار هم قرار دادن چند کانال روی یک زوج بدون تجهیز چندکاناله مناسب خودداری کن."),
                HeadingBlock("block:t386:111", 111, "111", SourceTrace("#t386/native-technical[1]"), 3, "عیب‌یابی بر اساس نشانه، نه تعویض حدسی", "section_heading"),
                TableBlock("block:t386:112", 112, "112", SourceTrace("#t386/native-technical[1]"), rows = listOf(
                    listOf(TableCell("نشانه", true), TableCell("علت‌های محتمل", true), TableCell("آزمون تفکیکی", true)),
                    listOf(TableCell("No Video / تصویر کاملاً قطع", false), TableCell("قطع تغذیه، قطعی یا اتصال کوتاه کواکسیال، BNC معیوب، انتخاب ورودی نادرست، خرابی دوربین یا کانال DVR", false), TableCell("تستر/مانیتور مرجع کنار دوربین؛ سپس منبع تصویر مرجع روی همان کابل و ورودی", false)),
                    listOf(TableCell("نوارهای متحرک یا Hum", false), TableCell("Ground loop، ریپل منبع تغذیه، اتصال زمین نامناسب یا تداخل الکترومغناطیسی", false), TableCell("بررسی تغذیه زیر بار و مقایسه تصویر با منبع تغذیه مستقلِ ایمن و مجاز؛ ارت حفاظتی را قطع نکن", false)),
                    listOf(TableCell("تصویر دوتایی یا Ghosting", false), TableCell("عدم تطبیق امپدانس، ترمینیشن مضاعف، اتصال نامناسب یا انشعاب غیراصولی", false), TableCell("حذف انشعاب موقت، بررسی ترمینیشن و جایگزینی کابل/اتصال مرجع", false)),
                    listOf(TableCell("نویز یا برفک", false), TableCell("شیلد آسیب‌دیده، BNC شل، مسیر نزدیک کابل قدرت، منبع تغذیه پرنویز", false), TableCell("آزمون کابل کوتاه مرجع و بازدید مسیر و اتصالات؛ اندازه‌گیری تغذیه در سمت دوربین", false)),
                    listOf(TableCell("قطع‌و‌وصل یا ریست شبانه", false), TableCell("افت ولتاژ زیر بار، افزایش مصرف IR، اتصال مقاومتی یا ظرفیت ناکافی منبع", false), TableCell("اندازه‌گیری ولتاژ در ترمینال دوربین هنگام روشن‌شدن IR و مقایسه با بازه مجاز سازنده", false))
                )),
                ParagraphBlock("block:t386:113", 113, "113", SourceTrace("#t386/native-technical[1]"), "روند ایزوله‌سازی: ابتدا کانال و زمان شروع عیب را ثبت کن؛ سپس تغذیه و وضعیت دوربین را بررسی کن؛ بعد دوربین را با کابل کوتاه و نمایشگر مرجع آزمایش کن؛ در مرحله بعد کابل موجود را با تستر مناسب و ورودی DVR را با منبع تصویر مرجع بررسی کن. در هر مرحله فقط یک متغیر را تغییر بده. اگر عیب با دوربین به محل تست منتقل شد، دوربین/تغذیه محتمل‌تر است؛ اگر دوربین در تست مرجع سالم بود اما روی مسیر اصلی خراب شد، کابل، اتصالات، زمین یا تداخل را بررسی کن؛ اگر منبع مرجع نیز روی همان ورودی مشکل داشت، کانال DVR یا تنظیم ورودی را بررسی کن."),
                HeadingBlock("block:t386:114", 114, "114", SourceTrace("#t386/native-technical[1]"), 3, "محاسبه افت ولتاژ تغذیه دوربین", "section_heading"),
                ParagraphBlock("block:t386:115", 115, "115", SourceTrace("#t386/native-technical[1]"), "برای تغذیه DC، افت ولتاژ مسیر را با مقاومت حلقه رفت‌وبرگشت محاسبه کن. مقاومت کابل در طول مسیر و سطح مقطع هادی وابسته است؛ مقدار واقعی را از دیتاشیت کابل یا اندازه‌گیری معتبر بگیر. محاسبه بدون درنظرگرفتن جریان لحظه‌ای مصرف‌کننده، مخصوصاً هنگام فعال‌شدن IR، ممکن است نتیجه خوش‌بینانه بدهد."),
                FormulaBlock("block:t386:116", 116, "116", SourceTrace("#t386/native-technical[1]"), "R_loop = R_forward + R_return\nV_drop = I_load × R_loop\nV_camera = V_supply − V_drop", "DC voltage drop"),
                ParagraphBlock("block:t386:117", 117, "117", SourceTrace("#t386/native-technical[1]"), "مثال آموزشی: اگر ولتاژ منبع ۱۲٫۰ ولت، جریان بار ۰٫۵ آمپر و مقاومت حلقه اندازه‌گیری‌شده ۰٫۸ اهم باشد، افت مسیر ۰٫۴ ولت و ولتاژ ترمینال دوربین ۱۱٫۶ ولت است. این مقدار فقط وقتی قابل قبول است که در محدوده ورودی مجاز همان دوربین و در بدترین حالت بار قرار گیرد. اگر دوربین هنگام فعال‌شدن IR ریست می‌شود، اندازه‌گیری را در همان لحظه و در ترمینال دوربین تکرار کن؛ اندازه‌گیری بی‌باری کافی نیست."),
                HeadingBlock("block:t386:118", 118, "118", SourceTrace("#t386/native-technical[1]"), 3, "ابزارهای موردنیاز و تفسیر نتیجه", "section_heading"),
                ListBlock("block:t386:119", 119, "119", SourceTrace("#t386/native-technical[1]"), ordered = false, items = listOf(
                    "CCTV tester یا مانیتور مرجع: وجود تصویر، پایداری هم‌زمانی و تفاوت خروجی دوربین با ورودی DVR را بررسی می‌کند.",
                    "مولتی‌متر: ولتاژ DC را در ترمینال دوربین و زیر بار می‌سنجد؛ پیوستگی کابل را فقط در حالت بی‌برق و جداشده از تجهیزات بررسی کن.",
                    "کابل‌تستر/تستر کواکسیال: قطعی، اتصال کوتاه و برخی خطاهای مسیر را آشکار می‌کند؛ تست پیوستگی به‌تنهایی سلامت کیفیت ویدئو را ثابت نمی‌کند.",
                    "اسیلوسکوپ یا ابزار تحلیل شکل موج ویدئو: برای فرد آموزش‌دیده، بررسی دامنه، نویز و شکل موج؛ تنظیم ورودی و پروب باید متناسب با سیگنال و امپدانس باشد.",
                    "ابزار بررسی مسیر و نقشه: نقاط اتصال، انشعاب، مسیر عبور و مجاورت با کابل قدرت را مشخص می‌کند."
                )),
                HeadingBlock("block:t386:120", 120, "120", SourceTrace("#t386/native-technical[1]"), 3, "روش اجرای کارگاه میدانی", "section_heading"),
                ListBlock("block:t386:121", 121, "121", SourceTrace("#t386/native-technical[1]"), ordered = true, items = listOf(
                    "با مجوز مالک سامانه، کانال آزمایشی را انتخاب کن و وضعیت Live، Recording و Playback را پیش از آزمون ثبت کن.",
                    "نوع سیگنال را از برچسب/مستندات دوربین و DVR مشخص کن؛ CVBS را با AHD، HD-TVI یا HD-CVI یکسان فرض نکن.",
                    "در سمت دوربین، تغذیه را از نظر قطبیت و ولتاژ زیر بار بررسی کن؛ فقط در مدار کم‌ولتاژ و توسط فرد صلاحیت‌دار اندازه‌گیری انجام بده.",
                    "با تستر مرجع، خروجی دوربین را در محل دوربین بررسی کن؛ سپس با همان ابزار در سمت DVR مسیر را ارزیابی کن.",
                    "اگر در محل دوربین تصویر سالم و در DVR معیوب است، کابل، BNC، بالون، تقسیم‌کننده، ترمینیشن و تداخل را مرحله‌ای بررسی کن.",
                    "اگر چند دوربین روی منبع مشترک‌اند، جریان کل و افت ولتاژ هر شاخه را در بدترین حالت بار با ظرفیت نامی منبع مقایسه کن.",
                    "پس از پایان، اتصالات را به وضعیت مصوب برگردان و Live، ضبط، بازپخش، زمان و کانال‌های مجاور را کنترل کن."
                )),
                HeadingBlock("block:t386:122", 122, "122", SourceTrace("#t386/native-technical[1]"), 3, "معیار پذیرش فنی", "section_heading"),
                ListBlock("block:t386:123", 123, "123", SourceTrace("#t386/native-technical[1]"), ordered = false, items = listOf(
                    "تصویر در شرایط نور و صحنه موردنیاز پایدار باشد و نویز، نوار، Ghosting یا قطع هم‌زمانیِ مؤثر مشاهده نشود.",
                    "ولتاژ ترمینال دوربین در بدترین حالت بار داخل محدوده مجاز دیتاشیت همان تجهیز باشد.",
                    "نوع سیگنال و حالت ورودی DVR با هم سازگار باشند؛ معیار پذیرش را از قابلیت همان کانال استخراج کن.",
                    "ضبط و بازپخش مستقل از نمایش زنده آزموده شوند و بازه آزمون، کانال و نتیجه ثبت شود.",
                    "هیچ حد طول کابل یا دامنه سیگنال عمومی جایگزین مشخصات کابل، دوربین، DVR و ابزار اندازه‌گیری نشود."
                )),
                CalloutBlock("block:t386:124", 124, "124", SourceTrace("#t386/native-technical[1]"), CalloutStyle.ALERT, "ایمنی و حدود آزمون", "هرگز ارت حفاظتی را برای حذف نوارهای تصویر قطع نکن. آزمون‌های تغییردهنده روی سامانه فعال فقط با مجوز، پنجره اجرا و برنامه بازگشت انجام شوند. اندازه‌گیری برق شهر یا بازکردن منبع تغذیه به فرد صلاحیت‌دار سپرده شود؛ این کارگاه فقط مسیرهای کم‌ولتاژ مجاز را پوشش می‌دهد."),
                ),
            )),
            appendices = emptyList(), quizzes = listOf(AcademyQuiz(id = "quiz:t386:1", source = SourceTrace("#lesson-3/body/23", null, null), topicId = "t386", ordinalInTopic = 1, question = "مهم‌ترین بررسی متناسب با معماری آنالوگ چیست؟", options = listOf("ردیابی مسیر سیگنال، اتصالات، تغذیه و محل ضبط.", "بررسی نقش‌بندی VLAN و فهرست کنترل دسترسی دوربین‌ها.", "بررسی اعتبار گواهی TLS و تاریخ انقضای آن.", "بررسی اتصال حساب اپراتورها به سرویس دایرکتوری."), correctOptionIndexes = listOf(0), explanation = "پاسخ صحیح: گزینه الف. پاسخ درست با مسیر واقعی آنالوگ ارتباط مستقیم دارد؛ کنترل‌های شبکه‌ای فقط در صورت وجود زیرساخت مرتبط بررسی می‌شوند.")), practices = listOf(Chapter28PracticalTraining.practice("t386")), labs = listOf(Chapter28PracticalTraining.lab("t386")), scenarios = emptyList(), internalReferences = emptyList(),
        )
    }
}
