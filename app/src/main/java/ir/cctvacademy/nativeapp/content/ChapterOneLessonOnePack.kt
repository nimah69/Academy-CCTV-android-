package ir.cctvacademy.nativeapp.content

/**
 * First fully typed Native lesson pack.
 *
 * Source: audited lesson t1 and its two quiz records.
 * Legacy HTML fragments are intentionally not embedded in the runtime model.
 */
object ChapterOneLessonOnePack : NativeContentPack {
    override val id: String = "chapter-01-topic-01"

    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                id = "group:nav-01",
                title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
                displayOrder = 1,
                kind = GroupKind.CHAPTER,
                topicIds = listOf("t1"),
                source = SourceTrace(sourceRef = "source-index:chapters[1]", sourceHtmlId = null, rawHtmlSha256 = null, safeRawHtml = null)
            )
        ),
        topics = listOf(
            AcademyTopic(
                id = "t1",
                sourceHtmlId = "t1",
                source = SourceTrace(sourceRef = "#t1", sourceHtmlId = "t1", rawHtmlSha256 = "43a34671d1efa011801282262770c98f0a473b06ae30686aa805320666c8b0dd", safeRawHtml = null),
                chapterGroupId = "group:nav-01",
                displayLabel = "فصل ۱ · موضوع ۱",
                learningNumber = 1,
                title = "شبکه چیست + چرا کارشناس CCTV باید شبکه بداند",
                displayOrder = 1,
                blocks = listOf(
                    SourceMetadataBlock("block:t1:e53e2ec5e9080fc5", 2, "2", SourceTrace(sourceRef = "#t1::node[2]", sourceHtmlId = null, rawHtmlSha256 = "1509c31c733b97996e7ed41c15bd9153aa7b24502fda14c09d1f54475fc0dc15", safeRawHtml = null), "فصل ۱ · موضوع ۱"),
HeadingBlock("block:t1:58dd1ac1d5a82fad", 4, "4", SourceTrace(sourceRef = "#t1::node[4]", sourceHtmlId = null, rawHtmlSha256 = "28a7523271a27828d55b23a7b4eae131ae4fdb9eed371ef47ac39fa0b49b0a8e", safeRawHtml = null), 2, "شبکه چیست + چرا کارشناس CCTV باید شبکه بداند", "topic_title"),
ParagraphBlock("block:t1:77d58088a1f8e55d", 7, "7", SourceTrace(sourceRef = "#t1::node[7]", sourceHtmlId = null, rawHtmlSha256 = "3aeacddcf4623ffbe29ad846f9c2d01bd04886a078be5294ee997c12cf85eda0", safeRawHtml = null), "شبکه مجموعه‌ای از تجهیزات متصل به یکدیگر است که برای تبادل اطلاعات و استفاده از منابع مشترک به کار می‌رود.\n\nدر سیستم نظارت تصویری تحت شبکه، دوربین‌ها، سوئیچ‌ها، NVR سرورها و سیستم‌های مانیتورینگ از طریق شبکه با یکدیگر ارتباط برقرار می‌کنند.\n\nچرا کارشناس نظارت تصویری باید شبکه را بداند؟\nزیرا دوربین IP یک تجهیز شبکه‌ای است. کارشناس باید بتواند IP دوربین را تنظیم کند، ارتباط دوربین با NVR را بررسی کند، مشکلات شبکه را تشخیص دهد، پهنای باند را محاسبه کند، سوئیچ مناسب انتخاب کند، VLAN ایجاد کند و امنیت شبکه دوربین‌ها را برقرار کند."),
CalloutBlock("block:t1:aedd9d25246d60e3", 9, "9", SourceTrace(sourceRef = "#t1::node[9]", sourceHtmlId = null, rawHtmlSha256 = "4dcd8cd01532fe8f950ea4cda52839e56d5ad535e165d5c6bc823b71b9f84d4d", safeRawHtml = null), CalloutStyle.GENERIC, "چرا مهم است", "در CCTV آنالوگ کارشناس بیشتر با کابل کواکسیال و DVR کار می‌کرد؛ اما دوربین IP یک تجهیز نهفته و شبکه‌ای است. برای نصب و عیب‌یابی آن باید آدرس‌دهی، سوئیچ، مسیر ارتباط و امنیت شبکه را بشناسی. هر ضعف شبکه (پورت آزاد، شبکهٔ مشترک با کاربران، رمز پیش‌فرض) هم‌زمان یک ضعف امنیتی است؛ بنابراین در این آکادمی شبکه و امنیت را با هم یاد می‌گیری.", listOf(TextFragmentBlock("block:t1:c7004222acaceab3", 2, "9.2", SourceTrace(sourceRef = "#t1::node[9.2]", sourceHtmlId = null, rawHtmlSha256 = "7b34a7459f3b5f315f5d5fb63d9ccebde834f6835514a8281571773027aeeb56", safeRawHtml = null), "در CCTV آنالوگ کارشناس بیشتر با کابل کواکسیال و DVR کار می‌کرد؛ اما دوربین IP یک تجهیز نهفته و شبکه‌ای است. برای نصب و عیب‌یابی آن باید آدرس‌دهی، سوئیچ، مسیر ارتباط و امنیت شبکه را بشناسی. هر ضعف شبکه (پورت آزاد، شبکهٔ مشترک با کاربران، رمز پیش‌فرض) هم‌زمان یک ضعف امنیتی است؛ بنابراین در این آکادمی شبکه و امنیت را با هم یاد می‌گیری."))),
CalloutBlock("block:t1:9f498c8818cfbaf1", 11, "11", SourceTrace(sourceRef = "#t1::node[11]", sourceHtmlId = null, rawHtmlSha256 = "66926529847f770e361336f7dc67a8b0c4a83e1d089c7ef4cb10dc35818f1989", safeRawHtml = null), CalloutStyle.GENERIC, "تکمیلی — اجزای ارتباط", "در یک ارتباط شبکه‌ای، فقط کابل و IP کافی نیستند: رابط شبکه، سوئیچ یا نقطه دسترسی، آدرس‌دهی، مسیر و سرویس مقصد هم باید درست کار کنند. خرابی هر کدام می‌تواند ارتباط دوربین با NVR را مختل کند؛ بنابراین «شبکه وصل است» را با «سرویس تصویر سالم است» یکی ندان.", listOf(TextFragmentBlock("block:t1:243ab454e74c2e9d", 2, "11.2", SourceTrace(sourceRef = "#t1::node[11.2]", sourceHtmlId = null, rawHtmlSha256 = "ef0cfe8f7b8092fa122382bc3f98f3dd881987d19410676d40014a6112b68493", safeRawHtml = null), "در یک ارتباط شبکه‌ای، فقط کابل و IP کافی نیستند: رابط شبکه، سوئیچ یا نقطه دسترسی، آدرس‌دهی، مسیر و سرویس مقصد هم باید درست کار کنند. خرابی هر کدام می‌تواند ارتباط دوربین با NVR را مختل کند؛ بنابراین «شبکه وصل است» را با «سرویس تصویر سالم است» یکی ندان."))),
CalloutBlock("block:t1:fbb03ccbcb1142c9", 13, "13", SourceTrace(sourceRef = "#t1::node[13]", sourceHtmlId = null, rawHtmlSha256 = "eea5a07257c2bc89e496ec3bd883e312b55857e3aa8778e7964bf1fc423238c6", safeRawHtml = null), CalloutStyle.SECTION, "چارچوب تحلیل امنیتی — فصل ۱ تا ۳", "واژگان کاربردی با نمونهٔ CCTV Asset (دارایی): هر چیز ارزشمند؛ مثل تصویر ضبط‌شده، NVR، رمز مدیر. Threat (تهدید): رخدادی که می‌تواند به دارایی آسیب بزند؛ مثل سرقت دوربین. Vulnerability (آسیب‌پذیری): ضعفی که تهدید از آن استفاده می‌کند؛ مثل نصب دوربین در ارتفاع کم. Impact و Likelihood (پیامد و احتمال): ریسک را از ترکیب این دو برآورد کن؛ در سطح مبتدی از مقیاس کیفی «کم/متوسط/زیاد» استفاده کن. Risk و Residual Risk: ریسک پیش از کنترل و ریسک باقی‌مانده پس از اجرای کنترل؛ باقی‌مانده باید به‌صورت آگاهانه پذیرفته شود. Attack Surface، Trust Boundary، Defense in Depth: مجموع راه‌های ورود؛ مرز میان بخش‌های با سطح اعتماد متفاوت؛ چند لایه کنترل مستقل. Baseline، Hardening، Gap Analysis: پیکربندی پایه‌ای مورد انتظار؛ بستن راه‌های غیرضروری؛ مقایسهٔ وضع موجود با پایه. نمونه: دوربین محوطه در ارتفاع کم نصب شده → تهدید: دست‌کاری یا سرقت → آسیب‌پذیری: دسترسی آسان → پیامد: نقطهٔ کور → کنترل: ارتفاع مناسب، محفظه مقاوم، حفاظت کابل، هشدار قطع تصویر → آزمون: شبیه‌سازی کنترل‌شدهٔ قطع تصویر → شواهد: نقشه نصب، عکس بازدید، گزارش آزمون و ثبت هشدار. قاعدهٔ این آکادمی: برای هر موضوع، دارایی، تهدید، آسیب‌پذیری، پیامد، کنترل، آزمون و مدرک را بنویس. اگر موضوعی تهدید مستقیم ندارد (مثل MTU)، وابستگی امنیتی آن را بیان کن، نه تهدید ساختگی.", listOf(HeadingBlock("block:t1:2c75014927f0ded3", 2, "13.2", SourceTrace(sourceRef = "#t1::node[13.2]", sourceHtmlId = null, rawHtmlSha256 = "1b65fbb5c5d79ccc83888962f852fa633eeb29347a929a30e178bf1d4be1aa27", safeRawHtml = null), 3, "واژگان کاربردی با نمونهٔ CCTV", "section_heading"),
ListBlock("block:t1:e9f77e39ab7e81fa", 3, "13.3", SourceTrace(sourceRef = "#t1::node[13.3]", sourceHtmlId = null, rawHtmlSha256 = "488e2063ae281b4cedb95296d82078a127da07029858eda45312ddbe8b2e6986", safeRawHtml = null), false, listOf("Asset (دارایی): هر چیز ارزشمند؛ مثل تصویر ضبط‌شده، NVR، رمز مدیر.", "Threat (تهدید): رخدادی که می‌تواند به دارایی آسیب بزند؛ مثل سرقت دوربین.", "Vulnerability (آسیب‌پذیری): ضعفی که تهدید از آن استفاده می‌کند؛ مثل نصب دوربین در ارتفاع کم.", "Impact و Likelihood (پیامد و احتمال): ریسک را از ترکیب این دو برآورد کن؛ در سطح مبتدی از مقیاس کیفی «کم/متوسط/زیاد» استفاده کن.", "Risk و Residual Risk: ریسک پیش از کنترل و ریسک باقی‌مانده پس از اجرای کنترل؛ باقی‌مانده باید به‌صورت آگاهانه پذیرفته شود.", "Attack Surface، Trust Boundary، Defense in Depth: مجموع راه‌های ورود؛ مرز میان بخش‌های با سطح اعتماد متفاوت؛ چند لایه کنترل مستقل.", "Baseline، Hardening، Gap Analysis: پیکربندی پایه‌ای مورد انتظار؛ بستن راه‌های غیرضروری؛ مقایسهٔ وضع موجود با پایه.")),
ParagraphBlock("block:t1:79dbb89a909d54a4", 5, "13.5", SourceTrace(sourceRef = "#t1::node[13.5]", sourceHtmlId = null, rawHtmlSha256 = "5230a4629d09c760930ecc9eb231c23c253acb61c97945a985c9af19248819f7", safeRawHtml = null), "نمونه: دوربین محوطه در ارتفاع کم نصب شده → تهدید: دست‌کاری یا سرقت → آسیب‌پذیری: دسترسی آسان → پیامد: نقطهٔ کور → کنترل: ارتفاع مناسب، محفظه مقاوم، حفاظت کابل، هشدار قطع تصویر → آزمون: شبیه‌سازی کنترل‌شدهٔ قطع تصویر → شواهد: نقشه نصب، عکس بازدید، گزارش آزمون و ثبت هشدار."),
ParagraphBlock("block:t1:67c7f9aea67d869e", 7, "13.7", SourceTrace(sourceRef = "#t1::node[13.7]", sourceHtmlId = null, rawHtmlSha256 = "c2fd6b574eb7fe371eeaa16add7d1cfb982eb2eb66c560e8933d48e1edea645a", safeRawHtml = null), "قاعدهٔ این آکادمی: برای هر موضوع، دارایی، تهدید، آسیب‌پذیری، پیامد، کنترل، آزمون و مدرک را بنویس. اگر موضوعی تهدید مستقیم ندارد (مثل MTU)، وابستگی امنیتی آن را بیان کن، نه تهدید ساختگی."))),
CalloutBlock("block:t1:d74f7dfc227d8106", 14, "14", SourceTrace(sourceRef = "#t1::node[14]", sourceHtmlId = null, rawHtmlSha256 = "4e3fa63c6bc84a6c871d3870fd8699249963d6484ce596379ee06b753189b241", safeRawHtml = null), CalloutStyle.SECTION, "تحلیل امنیتی اختصاصی این موضوع", "دارایی: تصاویر ضبط‌شده و زنده، NVR/VMS، حساب‌ها، مسیر شبکه و ایستگاه‌های اپراتوری. تهدید و عامل: اتصال لپ‌تاپ یا دستگاه آلوده به پورت آزاد؛ کاربر داخلی بدون مجوز؛ مهاجم از شبکهٔ اداری یا مهمان. آسیب‌پذیری: CCTV روی همان شبکهٔ مشترک اداری؛ پورت‌های آزاد و فعال؛ نبود فهرست دارایی. پیامد: مشاهده، حذف یا توقف ضبط؛ استفاده از دوربین‌ها به‌عنوان پایگاه حمله علیه سایر سامانه‌ها. کنترل و روش پیاده‌سازی: شبکه/VLAN اختصاصی CCTV؛ غیرفعال‌سازی پورت‌های بلااستفاده؛ فهرست دارایی (مدل، IP، MAC، Firmware، محل نصب). آزمون اثربخشی: در بازهٔ مجاز، یک لپ‌تاپ آزمون را به پورت آزاد وصل کن و تأیید کن به دوربین‌ها و NVR دسترسی ندارد. مدارک و شواهد: نقشهٔ شبکه، فهرست دارایی، خروجی پیکربندی پورت‌ها، گزارش آزمون.", listOf(ListBlock("block:t1:8d6361edd983850a", 2, "14.2", SourceTrace(sourceRef = "#t1::node[14.2]", sourceHtmlId = null, rawHtmlSha256 = "09fa99ba60558288ecd1da60d523a6548bf7754815d70260f5c26af2ab45e0b8", safeRawHtml = null), false, listOf("دارایی: تصاویر ضبط‌شده و زنده، NVR/VMS، حساب‌ها، مسیر شبکه و ایستگاه‌های اپراتوری.", "تهدید و عامل: اتصال لپ‌تاپ یا دستگاه آلوده به پورت آزاد؛ کاربر داخلی بدون مجوز؛ مهاجم از شبکهٔ اداری یا مهمان.", "آسیب‌پذیری: CCTV روی همان شبکهٔ مشترک اداری؛ پورت‌های آزاد و فعال؛ نبود فهرست دارایی.", "پیامد: مشاهده، حذف یا توقف ضبط؛ استفاده از دوربین‌ها به‌عنوان پایگاه حمله علیه سایر سامانه‌ها.", "کنترل و روش پیاده‌سازی: شبکه/VLAN اختصاصی CCTV؛ غیرفعال‌سازی پورت‌های بلااستفاده؛ فهرست دارایی (مدل، IP، MAC، Firmware، محل نصب).", "آزمون اثربخشی: در بازهٔ مجاز، یک لپ‌تاپ آزمون را به پورت آزاد وصل کن و تأیید کن به دوربین‌ها و NVR دسترسی ندارد.", "مدارک و شواهد: نقشهٔ شبکه، فهرست دارایی، خروجی پیکربندی پورت‌ها، گزارش آزمون.")))),
CalloutBlock("block:t1:bf81b453c6fad4b0", 15, "15", SourceTrace(sourceRef = "#t1::node[15]", sourceHtmlId = null, rawHtmlSha256 = "c186ff3d8c5c771f98793b5c285f4579272a0b618f36e0e418a2a4ab8f19edd3", safeRawHtml = null), CalloutStyle.SECTION, "سناریوی تخصصی", "شبکهٔ مشترک اداری CCTV روی همان شبکهٔ کارکنان است و سوئیچ پورت آزاد در راهرو دارد. پاسخ تشریحی شبکه یا VLAN اختصاصی ایجاد کن، پورت‌های آزاد را غیرفعال کن، ACL بین کاربران و دوربین‌ها بنویس و فهرست دارایی تهیه کن. دلیل: هر کاربر یا دستگاه آلوده می‌تواند به دوربین برسد. روش ارزیابی: لپ‌تاپ آزمون به پورت وصل شود و دوربین‌ها دیده نشوند.", listOf(HeadingBlock("block:t1:72ac785ade7363c6", 2, "15.2", SourceTrace(sourceRef = "#t1::node[15.2]", sourceHtmlId = null, rawHtmlSha256 = "225204be4ebe4c0f851ee97302a2e5887822529e67b433260becfc8e68ff964d", safeRawHtml = null), 3, "شبکهٔ مشترک اداری", "section_heading"),
ParagraphBlock("block:t1:623d854cce571ba4", 3, "15.3", SourceTrace(sourceRef = "#t1::node[15.3]", sourceHtmlId = null, rawHtmlSha256 = "20c4a9e7a81d69e61781b47761dce47cc744a788f3bf6fb27f5911b950807c3b", safeRawHtml = null), "CCTV روی همان شبکهٔ کارکنان است و سوئیچ پورت آزاد در راهرو دارد."),
CalloutBlock("block:t1:df0f8f6383bba778", 4, "15.4", SourceTrace(sourceRef = "#t1::node[15.4]", sourceHtmlId = null, rawHtmlSha256 = "eb621ba9a793d28b926a165b8912c8cc88b9c59f8bf3b1cf2aad5602e80de414", safeRawHtml = null), CalloutStyle.DISCLOSURE, null, "پاسخ تشریحی شبکه یا VLAN اختصاصی ایجاد کن، پورت‌های آزاد را غیرفعال کن، ACL بین کاربران و دوربین‌ها بنویس و فهرست دارایی تهیه کن. دلیل: هر کاربر یا دستگاه آلوده می‌تواند به دوربین برسد. روش ارزیابی: لپ‌تاپ آزمون به پورت وصل شود و دوربین‌ها دیده نشوند.", listOf(ContainerBlock("block:t1:3b3b733409f7df3d", 1, "15.4.1", SourceTrace(sourceRef = "#t1::node[15.4.1]", sourceHtmlId = null, rawHtmlSha256 = "5e24255a636f1c4d7ae68a4e9416e9d5a49b42f5c2432768c30d1c037a27a7d9", safeRawHtml = null), "html_fragment", "", listOf(TextFragmentBlock("block:t1:73b1f7a579058474", 1, "15.4.1.1", SourceTrace(sourceRef = "#t1::node[15.4.1.1]", sourceHtmlId = null, rawHtmlSha256 = "68d25336ed88377289086e1f2f0c4a28ce09fe4e2bf32b5fd4334eb8f48138e1", safeRawHtml = null), "پاسخ تشریحی"))),
ParagraphBlock("block:t1:e173d4c6d7788470", 2, "15.4.2", SourceTrace(sourceRef = "#t1::node[15.4.2]", sourceHtmlId = null, rawHtmlSha256 = "4d2917edb051d078351570c8ab81cdbc00577c6d0f87c111a8c2e01fd782fefc", safeRawHtml = null), "شبکه یا VLAN اختصاصی ایجاد کن، پورت‌های آزاد را غیرفعال کن، ACL بین کاربران و دوربین‌ها بنویس و فهرست دارایی تهیه کن. دلیل: هر کاربر یا دستگاه آلوده می‌تواند به دوربین برسد."),
ParagraphBlock("block:t1:2fb39f0801415612", 3, "15.4.3", SourceTrace(sourceRef = "#t1::node[15.4.3]", sourceHtmlId = null, rawHtmlSha256 = "8180cc2919142b95c021fc6bc8fc1d9eabcba035c1bc27e0ed95b6498396c75f", safeRawHtml = null), "روش ارزیابی: لپ‌تاپ آزمون به پورت وصل شود و دوربین‌ها دیده نشوند."))))),
QuizBlock("block:t1:2ad070146567991c", 16, "16", SourceTrace(sourceRef = "#t1 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = "62e5584caa1b52af34c6bc7887804405bd3589fa13c76c29fe5968f0d8c1e629", safeRawHtml = null), "quiz:1f51f3638b7ae504"),
QuizBlock("block:t1:7cacb2e99b5a114f", 18, "18", SourceTrace(sourceRef = "#t1 .exercise[2]", sourceHtmlId = null, rawHtmlSha256 = "ca1b819ee894dacadb0f38d1c275304819d436608f73f81c33058d42fa829ed9", safeRawHtml = null), "quiz:c8740fc4a7b24ea5"),
CalloutBlock("block:t1:470d84f96d4c2392", 20, "20", SourceTrace(sourceRef = "#t1::node[20]", sourceHtmlId = null, rawHtmlSha256 = "3a56eb50087aa0ccd355132d4f7458b28da57f07fb9cc1ed0300705d1300ad2a", safeRawHtml = null), CalloutStyle.EXAMPLE, "سناریوی آموزشی", "تصویر یک دوربین قطع شده است. به‌ترتیب مسیر را بررسی کن: برق یا PoE دوربین، کابل و چراغ لینک پورت، سوئیچ، سپس پینگ از NVR یا لپ‌تاپ به IP دوربین. هر مرحله یک بخش از زنجیرهٔ شبکه را جدا می‌کند و از حدس‌زدن جلوگیری می‌کند.", listOf(TextFragmentBlock("block:t1:a45f0953b71a1994", 2, "20.2", SourceTrace(sourceRef = "#t1::node[20.2]", sourceHtmlId = null, rawHtmlSha256 = "597491aab193ea0364633e5908b1dd797a61fcbc7df6995a4b3b4fc42ed04b3a", safeRawHtml = null), "تصویر یک دوربین قطع شده است. به‌ترتیب مسیر را بررسی کن: برق یا PoE دوربین، کابل و چراغ لینک پورت، سوئیچ، سپس پینگ از NVR یا لپ‌تاپ به IP دوربین. هر مرحله یک بخش از زنجیرهٔ شبکه را جدا می‌کند و از حدس‌زدن جلوگیری می‌کند.")))
                )
            )
        ),
        appendices = emptyList(),
        quizzes = listOf(
            AcademyQuiz(
        id = "quiz:1f51f3638b7ae504",
        source = SourceTrace(sourceRef = "#t1 .exercise[1]", sourceHtmlId = null, rawHtmlSha256 = "58f0f6bf65c1750b1c1d29f727c1d2fcdfddfbb22f88bcd70d874b7edcef7ad1", safeRawHtml = null),
        topicId = "t1",
        ordinalInTopic = 1,
        question = "۱. کدام‌یک جزء وظایف کارشناس CCTV طبق PDF نیست؟",
        options = listOf("تنظیم IP، Subnet و Gateway دوربین‌ها در شبکه", "طراحی مدار الکترونیکی سنسور دوربین", "محاسبه پهنای باند", "ایجاد VLAN"),
        correctOptionIndexes = listOf(1),
        explanation = "طراحی مدار الکترونیکی سنسور، وظیفه طراحی سخت‌افزار دوربین است؛ این موضوع وظایف شبکه‌ای کارشناس CCTV مانند تنظیم IP، محاسبه پهنای باند و VLAN را فهرست می‌کند."
    ),
AcademyQuiz(
        id = "quiz:c8740fc4a7b24ea5",
        source = SourceTrace(sourceRef = "#t1 .exercise[2]", sourceHtmlId = null, rawHtmlSha256 = "3f02e7b443be8f9a7c411ab17b0eafab048dcc6c46f368e2ce41c616ad1606b3", safeRawHtml = null),
        topicId = "t1",
        ordinalInTopic = 2,
        question = "۲. چرا کارشناس CCTV باید شبکه بداند؟ (طبق PDF)",
        options = listOf("چون دوربین آنالوگ هم IP مستقل دارد", "چون فقط نصب کابل کواکسیال مهم است", "دوربین IP یک تجهیز شبکه‌ای است", "چون طراحی مدار دوربین وظیفهٔ او است"),
        correctOptionIndexes = listOf(2),
        explanation = "دوربین IP یک عضو شبکه است؛ بنابراین کارشناس باید آدرس آن را تنظیم و ارتباطش با NVR را عیب‌یابی کند. گزینه‌های مربوط به مدار یا کابل کواکسیال این نیاز شبکه‌ای را پوشش نمی‌دهند."
    )
        ),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList()
    )
}
