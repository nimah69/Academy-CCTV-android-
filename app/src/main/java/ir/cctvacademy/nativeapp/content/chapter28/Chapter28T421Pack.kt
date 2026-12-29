// AI-authored technical lesson, added on the owner's request. Not part of the original source.
package ir.cctvacademy.nativeapp.content

object Chapter28T421Pack : NativeContentPack {
    override val id: String = "chapter-28-t421"

    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(
                ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t421"), SourceTrace("project:ch28-technical", null, null)),
            ),
            topics = listOf(
                AcademyTopic(
                    id = "t421",
                    sourceHtmlId = "t421",
                    source = SourceTrace("project:ch28-technical#t421", "t421", null),
                    chapterGroupId = "group:nav-28",
                    displayLabel = "فصل ۲۸ · موضوع 38",
                    learningNumber = 38,
                    title = "فشرده‌سازی تصویر، Bitrate و طراحی ذخیره‌سازی",
                    displayOrder = 38,
                    blocks = listOf(block1(), block2(), block3(), block4(), block5(), block6(), block7(), block8(), block9(), block10(), block11(), block12(), block13(), block14(), block15(), block16(), block17(), block18(), block19(), block20(), block21(), block22(), block23(), block24(), block25(), block26(), block27(), block28(), block29(), block30(), block31(), block32(), block33(), block34(), block35(), block36(), block37(), block38(), block39(), block40(), block41(), block42()),
                ),
            ),
            appendices = emptyList(),
            quizzes = listOf(quiz1(), quiz2(), quiz3(), quiz4(), quiz5(), quiz6()),
            practices = emptyList(),
            labs = emptyList(),
            scenarios = emptyList(),
            internalReferences = emptyList(),
        )
    }

    private fun block1(): ContentBlock =
        HeadingBlock("block:t421:1", 1, "1", SourceTrace("project:ch28-technical#t421.1", null, null), 2, "فشرده‌سازی تصویر، Bitrate و طراحی ذخیره‌سازی", "topic_title")

    private fun block2(): ContentBlock =
        CalloutBlock("block:t421:2", 2, "2", SourceTrace("project:ch28-technical#t421.2", null, null), CalloutStyle.NOTE, "متن تکمیلی", "درس فنی تألیف هوش مصنوعی است و جزو منبع اصلی دوره نیست. فرمان‌ها روی تجهیز واقعی آزمایش نشده‌اند و آزمون‌ها سؤال رسمی افتا نیستند.", emptyList())

    private fun block3(): ContentBlock =
        HeadingBlock("block:t421:3", 3, "3", SourceTrace("project:ch28-technical#t421.3", null, null), 2, "چرا تصویر باید فشرده شود", "section_heading")

    private fun block4(): ContentBlock =
        ParagraphBlock("block:t421:4", 4, "4", SourceTrace("project:ch28-technical#t421.4", null, null), "حسگر تصویر در هر ثانیه چند ده فریم تولید می‌کند. پیش از فشرده‌سازی، دوربین رنگ را از RGB به YCbCr می‌برد: Y روشنایی است و Cb و Cr رنگ. چشم به جزئیات رنگ حساسیت کمتری دارد، پس در Chroma Subsampling 4:2:0 برای هر چهار پیکسل فقط یک نمونه Cb و یک نمونه Cr نگه داشته می‌شود. در عمق ۸ بیت، میانگین هر پیکسل ۱۲ بیت می‌شود.")

    private fun block5(): ContentBlock =
        CodeBlock("block:t421:5", 5, "5", SourceTrace("project:ch28-technical#t421.5", null, null), "Raw bitrate = Width x Height x 12 bit x FPS\n1920 x 1080 x 12 x 25 = 622,080,000 bit/s = 622 Mbps")

    private fun block6(): ContentBlock =
        ParagraphBlock("block:t421:6", 6, "6", SourceTrace("project:ch28-technical#t421.6", null, null), "یک دوربین 1080p معمولاً با حدود ۲ تا ۶ Mbps ارسال می‌کند؛ یعنی نسبت فشرده‌سازی حدود ۱۰۰ تا ۳۰۰ برابر. این نسبت از حذف دو نوع افزونگی به دست می‌آید: شباهت پیکسل‌های همسایه در یک فریم (Spatial) و شباهت فریم‌های پشت‌سرهم (Temporal).")

    private fun block7(): ContentBlock =
        HeadingBlock("block:t421:7", 7, "7", SourceTrace("project:ch28-technical#t421.7", null, null), 2, "درون Encoder چه می‌گذرد", "section_heading")

    private fun block8(): ContentBlock =
        ParagraphBlock("block:t421:8", 8, "8", SourceTrace("project:ch28-technical#t421.8", null, null), "فریم به بلوک تقسیم می‌شود: در H.264 ماکروبلاک ۱۶×۱۶ و در H.265 واحد CTU تا ۶۴×۶۴. بلوک بزرگ‌تر، دیوار و آسمان یکدست را با بیت بسیار کمتری توصیف می‌کند؛ دلیل اصلی برتری H.265 همین است. هزینه آن پردازش بیشتر در Encoder و Decoder است.")

    private fun block9(): ContentBlock =
        TableBlock("block:t421:9", 9, "9", SourceTrace("project:ch28-technical#t421.9", null, null), listOf(
            listOf(TableCell("مرحله", true, 1, 1), TableCell("کار", true, 1, 1), TableCell("اثر عملی", true, 1, 1)),
            listOf(TableCell("Prediction", false, 1, 1), TableCell("حدس بلوک از همسایه‌ها (Intra) یا فریم قبلی (Inter)؛ فقط اختلاف ارسال می‌شود", false, 1, 1), TableCell("صحنه ساکن بسیار کم‌حجم است", false, 1, 1)),
            listOf(TableCell("Motion Estimation", false, 1, 1), TableCell("یافتن محل قبلی بلوک و ارسال Motion Vector", false, 1, 1), TableCell("باران و برگ متحرک، پیش‌بینی را خراب می‌کند", false, 1, 1)),
            listOf(TableCell("Transform", false, 1, 1), TableCell("تبدیل اختلاف به ضرایب فرکانسی (شبیه DCT)", false, 1, 1), TableCell("جزئیات ریز در فرکانس بالا می‌رود", false, 1, 1)),
            listOf(TableCell("Quantization", false, 1, 1), TableCell("تقسیم و گرد کردن ضرایب با پارامتر QP", false, 1, 1), TableCell("تنها مرحله اصلی با اتلاف؛ QP بالا یعنی حجم کم و تصویر شطرنجی", false, 1, 1)),
            listOf(TableCell("Entropy Coding", false, 1, 1), TableCell("کدگذاری بدون اتلاف (CAVLC / CABAC)", false, 1, 1), TableCell("کاهش حجم بدون تغییر کیفیت", false, 1, 1)),
        ))

    private fun block10(): ContentBlock =
        ParagraphBlock("block:t421:10", 10, "10", SourceTrace("project:ch28-technical#t421.10", null, null), "نویز تصویر در شب تصادفی است و از فریمی به فریم دیگر تغییر می‌کند، پس پیش‌بینی نمی‌شود. به همین دلیل دوربینی که روز ۳ Mbps می‌سازد ممکن است شب با Gain بالا چند برابر آن نیاز داشته باشد. اگر سقف Bitrate بسته باشد، Encoder به‌جای افزایش حجم، QP را بالا می‌برد و چهره محو می‌شود. 3D-DNR و نور کافی هم‌زمان حجم و کیفیت را بهتر می‌کنند؛ DNR شدید هم روی سوژه متحرک رد (Ghosting) می‌اندازد.")

    private fun block11(): ContentBlock =
        HeadingBlock("block:t421:11", 11, "11", SourceTrace("project:ch28-technical#t421.11", null, null), 2, "GOP و انواع فریم", "section_heading")

    private fun block12(): ContentBlock =
        ParagraphBlock("block:t421:12", 12, "12", SourceTrace("project:ch28-technical#t421.12", null, null), "I-Frame تصویر کامل و مستقل است. P-Frame تغییر نسبت به مرجع قبلی را دارد. B-Frame از قبل و بعد مرجع می‌گیرد و تأخیر اضافه می‌کند. فاصله دو I-Frame کامل را GOP می‌گویند. IDR نوعی I-Frame است که زنجیره مراجع را قطع می‌کند و Decoder می‌تواند از آن شروع کند.")

    private fun block13(): ContentBlock =
        CodeBlock("block:t421:13", 13, "13", SourceTrace("project:ch28-technical#t421.13", null, null), "GOP = 50 , FPS = 25  ->  one I-frame every 2 s\nI P P P ... P | I P P P ...")

    private fun block14(): ContentBlock =
        ParagraphBlock("block:t421:14", 14, "14", SourceTrace("project:ch28-technical#t421.14", null, null), "پیامدهای عملی: Live View و Playback از I-Frame شروع می‌شود، پس GOP بلند، باز شدن تصویر را کند می‌کند. اگر بسته‌ای از یک P-Frame گم شود، خرابی تصویر تا I-Frame بعدی ادامه دارد. قابلیت‌های Smart Codec (مانند H.265+) GOP را بلند و QP پس‌زمینه را بالا می‌برند؛ صرفه‌جویی آن به صحنه وابسته است و در خیابان شلوغ کم می‌شود. این‌ها توسعه سازنده‌اند و ممکن است با VMS دیگر سازگار نباشند.")

    private fun block15(): ContentBlock =
        HeadingBlock("block:t421:15", 15, "15", SourceTrace("project:ch28-technical#t421.15", null, null), 2, "CBR و VBR", "section_heading")

    private fun block16(): ContentBlock =
        TableBlock("block:t421:16", 16, "16", SourceTrace("project:ch28-technical#t421.16", null, null), listOf(
            listOf(TableCell("حالت", true, 1, 1), TableCell("رفتار", true, 1, 1), TableCell("کاربرد", true, 1, 1)),
            listOf(TableCell("CBR", false, 1, 1), TableCell("نرخ تقریباً ثابت؛ کیفیت با شلوغی صحنه تغییر می‌کند", false, 1, 1), TableCell("لینک محدود و ظرفیت قابل پیش‌بینی", false, 1, 1)),
            listOf(TableCell("VBR", false, 1, 1), TableCell("کیفیت هدف ثابت؛ نرخ تا Max Bitrate تغییر می‌کند", false, 1, 1), TableCell("اغلب نظارت تصویری؛ صحنه ساکن حجم کم", false, 1, 1)),
        ))

    private fun block17(): ContentBlock =
        ParagraphBlock("block:t421:17", 17, "17", SourceTrace("project:ch28-technical#t421.17", null, null), "در VBR سقف را محدودیت شبکه و دیسک تعیین می‌کند، ولی طراحی لینک باید با سقف انجام شود، نه میانگین. عدد مناسب Bitrate را از دیتاشیت و ضبط آزمایشی همان صحنه در روز و شب بگیرید.")

    private fun block18(): ContentBlock =
        HeadingBlock("block:t421:18", 18, "18", SourceTrace("project:ch28-technical#t421.18", null, null), 2, "Main Stream و Sub Stream", "section_heading")

    private fun block19(): ContentBlock =
        ParagraphBlock("block:t421:19", 19, "19", SourceTrace("project:ch28-technical#t421.19", null, null), "دوربین هم‌زمان چند Stream می‌سازد. Main برای ضبط و تمام‌صفحه و Sub (کم‌رزولوشن) برای نمایش چندتایی است. اگر Client نمای ۱۶تایی را با Main بگیرد، ۱۶ تصویر 4MP را Decode می‌کند و CPU/GPU اشباع می‌شود؛ نشانه آن لگ در Client است در حالی که ضبط سالم است.")

    private fun block20(): ContentBlock =
        HeadingBlock("block:t421:20", 20, "20", SourceTrace("project:ch28-technical#t421.20", null, null), 2, "محاسبه ظرفیت", "section_heading")

    private fun block21(): ContentBlock =
        CodeBlock("block:t421:21", 21, "21", SourceTrace("project:ch28-technical#t421.21", null, null), "GB/day  = Bitrate(Mbps) x 86400 / 8 / 1000 = Bitrate x 10.8\nTotal   = sum of cameras x GB/day x retention days")

    private fun block22(): ContentBlock =
        CalloutBlock("block:t421:22", 22, "22", SourceTrace("project:ch28-technical#t421.22", null, null), CalloutStyle.EXAMPLE, "مثال: ۱۶ دوربین، هرکدام ۴ Mbps، ضبط دائم ۳۰ روز", "هر دوربین: ۴ × ۱۰٫۸ = ۴۳٫۲ GB در روز. کل: ۱۶ × ۴۳٫۲ × ۳۰ = ۲۰٬۷۳۶ GB ≈ ۲۰٫۷ TB.\nبا ۱۰٪ حاشیه (فرض طراحی): حدود ۲۲٫۸ TB فضای قابل استفاده.\nدیسک ۸ TB در RAID 6: ظرفیت = (n−2) × ۸. برای ۲۲٫۸ TB دست‌کم ۵ دیسک لازم است (۲۴ TB). Hot Spare جداگانه حساب می‌شود.", emptyList())

    private fun block23(): ContentBlock =
        ParagraphBlock("block:t421:23", 23, "23", SourceTrace("project:ch28-technical#t421.23", null, null), "سیستم‌عامل ظرفیت را اغلب با واحد دودویی نشان می‌دهد: ۸ TB برابر ۷٫۲۸ TiB است. این کمبود دیسک نیست. سربار فایل‌سیستم را هم از مستندات دستگاه بگیرید. Audio و Stream دوم ضبط‌شده نیز باید به Bitrate اضافه شوند.")

    private fun block24(): ContentBlock =
        HeadingBlock("block:t421:24", 24, "24", SourceTrace("project:ch28-technical#t421.24", null, null), 2, "RAID در ضبط تصویر", "section_heading")

    private fun block25(): ContentBlock =
        TableBlock("block:t421:25", 25, "25", SourceTrace("project:ch28-technical#t421.25", null, null), listOf(
            listOf(TableCell("سطح", true, 1, 1), TableCell("حداقل دیسک", true, 1, 1), TableCell("ظرفیت مفید", true, 1, 1), TableCell("تحمل خرابی", true, 1, 1), TableCell("Write Penalty", true, 1, 1)),
            listOf(TableCell("RAID 0", false, 1, 1), TableCell("2", false, 1, 1), TableCell("n", false, 1, 1), TableCell("هیچ", false, 1, 1), TableCell("1", false, 1, 1)),
            listOf(TableCell("RAID 1", false, 1, 1), TableCell("2", false, 1, 1), TableCell("1 دیسک (آرایه دو‌تایی)", false, 1, 1), TableCell("1", false, 1, 1), TableCell("2", false, 1, 1)),
            listOf(TableCell("RAID 5", false, 1, 1), TableCell("3", false, 1, 1), TableCell("n−1", false, 1, 1), TableCell("1", false, 1, 1), TableCell("4", false, 1, 1)),
            listOf(TableCell("RAID 6", false, 1, 1), TableCell("4", false, 1, 1), TableCell("n−2", false, 1, 1), TableCell("2", false, 1, 1), TableCell("6", false, 1, 1)),
            listOf(TableCell("RAID 10", false, 1, 1), TableCell("4", false, 1, 1), TableCell("n/2", false, 1, 1), TableCell("یک دیسک در هر جفت", false, 1, 1), TableCell("2", false, 1, 1)),
        ))

    private fun block26(): ContentBlock =
        ParagraphBlock("block:t421:26", 26, "26", SourceTrace("project:ch28-technical#t421.26", null, null), "در RAID 5 هر نوشتن کوچک تصادفی چهار عملیات دارد: خواندن داده، خواندن Parity، نوشتن داده، نوشتن Parity. نوشتن پیوسته بزرگ مانند ویدئو بخشی از این جریمه را کم می‌کند. خطر اصلی در Rebuild است: بازسازی دیسک ۸ TB با ۱۰۰ MB/s دست‌کم حدود ۲۲ ساعت طول می‌کشد و زیر بار ضبط بیشتر.")

    private fun block27(): ContentBlock =
        ParagraphBlock("block:t421:27", 27, "27", SourceTrace("project:ch28-technical#t421.27", null, null), "دیسک‌ها نرخ خطای خواندن غیرقابل‌بازیابی (URE) دارند. در RAID 5 با پنج دیسک ۸ TB، بازسازی باید ۳۲ TB یا ۲٫۵۶×۱۰^۱۴ بیت بخواند. با مشخصه اسمی «۱ خطا در ۱۰^۱۵» امید ریاضی خطا حدود ۰٫۲۶ و با «۱ در ۱۰^۱۴» حدود ۲٫۶ است. این برآورد نظری است، ولی نشان می‌دهد چرا برای دیسک‌های بزرگ RAID 6 ترجیح دارد. RAID جای Backup نیست: حذف عمدی، باج‌افزار و آتش‌سوزی همه دیسک‌ها را درگیر می‌کند.")

    private fun block28(): ContentBlock =
        HeadingBlock("block:t421:28", 28, "28", SourceTrace("project:ch28-technical#t421.28", null, null), 2, "تحلیل خرابی", "section_heading")

    private fun block29(): ContentBlock =
        TableBlock("block:t421:29", 29, "29", SourceTrace("project:ch28-technical#t421.29", null, null), listOf(
            listOf(TableCell("نشانه", true, 1, 1), TableCell("سازوکار محتمل", true, 1, 1), TableCell("آزمون تشخیصی", true, 1, 1)),
            listOf(TableCell("فقط شب تصویر شطرنجی می‌شود", false, 1, 1), TableCell("نویز و برخورد به Max Bitrate", false, 1, 1), TableCell("نمودار Bitrate روز و شب؛ Gain و DNR", false, 1, 1)),
            listOf(TableCell("تصویر هر چند ثانیه «نبض» می‌زند", false, 1, 1), TableCell("اختلاف کیفیت I و P در Bitrate کم", false, 1, 1), TableCell("تغییر GOP و Max Bitrate", false, 1, 1)),
            listOf(TableCell("لکه خاکستری تا چند ثانیه", false, 1, 1), TableCell("از دست رفتن بسته تا IDR بعدی", false, 1, 1), TableCell("Interface errors و drops؛ Capture", false, 1, 1)),
            listOf(TableCell("مدت آرشیو کمتر از محاسبه", false, 1, 1), TableCell("Bitrate واقعی بالاتر، تغییر زمان‌بندی، خرابی دیسک", false, 1, 1), TableCell("حجم روزانه واقعی هر کانال", false, 1, 1)),
        ))

    private fun block30(): ContentBlock =
        HeadingBlock("block:t421:30", 30, "30", SourceTrace("project:ch28-technical#t421.30", null, null), 3, "کار عملی", "section_heading")

    private fun block31(): ContentBlock =
        ParagraphBlock("block:t421:31", 31, "31", SourceTrace("project:ch28-technical#t421.31", null, null), "یک دوربین آزمایشی را سه حالت ۱۰ دقیقه ضبط کنید: H.264، H.265 و H.265 با Smart Codec. حجم فایل و خوانایی یک نوشته متحرک را مقایسه کنید. سپس نور را کم کنید و دوباره اندازه بگیرید. اطلاعات Stream با این فرمان دیده می‌شود:")

    private fun block32(): ContentBlock =
        CodeBlock("block:t421:32", 32, "32", SourceTrace("project:ch28-technical#t421.32", null, null), "ffprobe -rtsp_transport tcp -show_streams \"rtsp://USER:PASS@IP:554/...\"")

    private fun block33(): ContentBlock =
        ParagraphBlock("block:t421:33", 33, "33", SourceTrace("project:ch28-technical#t421.33", null, null), "استاندارد مبنا: ITU-T H.264 (برابر ISO/IEC 14496-10) و ITU-T H.265. این‌ها قالب Bitstream و روش Decode را تعریف می‌کنند، نه Bitrate لازم برای دوربین شما.")

    private fun block34(): ContentBlock =
        HeadingBlock("block:t421:34", 34, "34", SourceTrace("project:ch28-technical#t421.34", null, null), 2, "آزمون", "section_heading")

    private fun block35(): ContentBlock =
        QuizBlock("block:t421:35", 35, "35", SourceTrace("project:ch28-technical#t421.35", null, null), "quiz:t421:1")

    private fun block36(): ContentBlock =
        QuizBlock("block:t421:36", 36, "36", SourceTrace("project:ch28-technical#t421.36", null, null), "quiz:t421:2")

    private fun block37(): ContentBlock =
        QuizBlock("block:t421:37", 37, "37", SourceTrace("project:ch28-technical#t421.37", null, null), "quiz:t421:3")

    private fun block38(): ContentBlock =
        QuizBlock("block:t421:38", 38, "38", SourceTrace("project:ch28-technical#t421.38", null, null), "quiz:t421:4")

    private fun block39(): ContentBlock =
        QuizBlock("block:t421:39", 39, "39", SourceTrace("project:ch28-technical#t421.39", null, null), "quiz:t421:5")

    private fun block40(): ContentBlock =
        QuizBlock("block:t421:40", 40, "40", SourceTrace("project:ch28-technical#t421.40", null, null), "quiz:t421:6")

    private fun block41(): ContentBlock =
        ParagraphBlock("block:t421:41", 41, "41", SourceTrace("project:ch28-technical#t421.41", null, null), "پرسش تشریحی: چرا ظرفیت محاسبه‌شده ۳۰ روز، در عمل ۱۸ روز شد؟ روش اثبات بنویسید.")

    private fun block42(): ContentBlock =
        CalloutBlock("block:t421:42", 42, "42", SourceTrace("project:ch28-technical#t421.42", null, null), CalloutStyle.DISCLOSURE, "پاسخ نمونه", "حجم روزانه واقعی هر کانال را استخراج و با Bitrate×۱۰٫۸ مقایسه می‌کنم. علت‌های رقیب: VBR با سقف بالاتر از میانگین فرض‌شده، نویز شب، تغییر تنظیم پس از تحویل، ضبط دو Stream، دوربین‌های افزوده‌شده، دیسک خارج از آرایه. برای هر علت یک شاهد جدا می‌گیرم و پس از اصلاح، دست‌کم یک شبانه‌روز دوباره اندازه‌گیری می‌کنم.", emptyList())

    private fun quiz1(): AcademyQuiz =
        AcademyQuiz("quiz:t421:1", SourceTrace("project:ch28-technical#t421.quiz1", null, null), "t421", 1, "دوربین VBR در شب با سقف ۳ Mbps تصویر محو می‌دهد. سازوکار اصلی چیست؟", listOf("نور کم سرعت پورت سوئیچ را کاهش می‌دهد و بسته‌ها کوچک می‌شوند", "دوربین در شب به‌طور خودکار Chroma Subsampling را حذف می‌کند", "نویز پیش‌بینی را ضعیف و Encoder برای ماندن زیر سقف QP را بالا می‌برد", "دیسک ضبط در شب فریم‌های P را دوباره فشرده می‌کند"), listOf(2), "QP تنها اهرم اصلی Encoder برای ماندن زیر سقف نرخ است.")

    private fun quiz2(): AcademyQuiz =
        AcademyQuiz("quiz:t421:2", SourceTrace("project:ch28-technical#t421.quiz2", null, null), "t421", 2, "۸ دوربین ۶ Mbps، ۱۵ روز ضبط دائم. ظرفیت خام ویدئو؟", listOf("حدود ۷٫۸ TB", "حدود ۰٫۹۷ TB", "حدود ۶۲ TB", "حدود ۵٫۲ TB"), listOf(0), "۸×۶×۱۰٫۸×۱۵ = ۷٬۷۷۶ GB.")

    private fun quiz3(): AcademyQuiz =
        AcademyQuiz("quiz:t421:3", SourceTrace("project:ch28-technical#t421.quiz3", null, null), "t421", 3, "GOP=100 و FPS=25 است. یک بسته از P-Frame کمی پس از I-Frame گم می‌شود. اثر؟", listOf("فقط همان یک فریم خراب می‌شود", "RTP همیشه آن را دوباره ارسال می‌کند", "خرابی دقیقاً ۲۵ ثانیه می‌ماند", "خرابی می‌تواند نزدیک به ۴ ثانیه بماند"), listOf(3), "۱۰۰÷۲۵ = ۴ ثانیه تا I-Frame بعدی؛ RTP روی UDP بازارسال تضمین‌شده ندارد.")

    private fun quiz4(): AcademyQuiz =
        AcademyQuiz("quiz:t421:4", SourceTrace("project:ch28-technical#t421.quiz4", null, null), "t421", 4, "کدام مرحله Encoder عامل اصلی اتلاف اطلاعات است؟", listOf("Entropy Coding", "Quantization", "Packetization", "Motion Vector Coding"), listOf(1), "گرد کردن ضرایب برگشت‌پذیر نیست.")

    private fun quiz5(): AcademyQuiz =
        AcademyQuiz("quiz:t421:5", SourceTrace("project:ch28-technical#t421.quiz5", null, null), "t421", 5, "آرایه ۶ دیسک ۱۰ TB در RAID 6 چه ظرفیت مفید اسمی دارد؟", listOf("۵۰ TB", "۳۰ TB", "۶۰ TB", "۴۰ TB"), listOf(3), "(۶−۲)×۱۰.")

    private fun quiz6(): AcademyQuiz =
        AcademyQuiz("quiz:t421:6", SourceTrace("project:ch28-technical#t421.quiz6", null, null), "t421", 6, "نمای ۲۵تایی Client لگ دارد ولی Playback تک‌دوربین و ضبط سالم است. نخستین بررسی؟", listOf("تعویض همه دیسک‌های آرایه ضبط", "استفاده از Sub Stream و بار Decode", "افزایش GOP روی Main Stream", "تغییر سطح RAID به صفر"), listOf(1), "گلوگاه Decode هم‌زمان است.")
}
