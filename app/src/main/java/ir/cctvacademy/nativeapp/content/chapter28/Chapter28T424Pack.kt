// AI-authored technical lesson, added on the owner's request. Not part of the original source.
package ir.cctvacademy.nativeapp.content

object Chapter28T424Pack : NativeContentPack {
    override val id: String = "chapter-28-t424"

    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(
                ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t424"), SourceTrace("project:ch28-technical", null, null)),
            ),
            topics = listOf(
                AcademyTopic(
                    id = "t424",
                    sourceHtmlId = "t424",
                    source = SourceTrace("project:ch28-technical#t424", "t424", null),
                    chapterGroupId = "group:nav-28",
                    displayLabel = "فصل ۲۸ · موضوع 41",
                    learningNumber = 41,
                    title = "امنیت دوربین و شبکه: حمله، دفاع و رمزنگاری",
                    displayOrder = 41,
                    blocks = listOf(block1(), block2(), block3(), block4(), block5(), block6(), block7(), block8(), block9(), block10(), block11(), block12(), block13(), block14(), block15(), block16(), block17(), block18(), block19(), block20(), block21(), block22(), block23(), block24(), block25(), block26(), block27(), block28(), block29(), block30(), block31(), block32(), block33()),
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
        HeadingBlock("block:t424:1", 1, "1", SourceTrace("project:ch28-technical#t424.1", null, null), 2, "امنیت دوربین و شبکه: حمله، دفاع و رمزنگاری", "topic_title")

    private fun block2(): ContentBlock =
        CalloutBlock("block:t424:2", 2, "2", SourceTrace("project:ch28-technical#t424.2", null, null), CalloutStyle.NOTE, "متن تکمیلی", "درس فنی تألیف هوش مصنوعی است و جزو منبع اصلی دوره نیست. فرمان‌ها روی تجهیز واقعی آزمایش نشده‌اند و آزمون‌ها سؤال رسمی افتا نیستند.", emptyList())

    private fun block3(): ContentBlock =
        HeadingBlock("block:t424:3", 3, "3", SourceTrace("project:ch28-technical#t424.3", null, null), 2, "مدل تهدید", "section_heading")

    private fun block4(): ContentBlock =
        ParagraphBlock("block:t424:4", 4, "4", SourceTrace("project:ch28-technical#t424.4", null, null), "در امنیت سه هدف داریم: Confidentiality (کسی غیرمجاز تصویر را نبیند)، Integrity (تصویر و تنظیم دستکاری نشود) و Availability (ضبط قطع نشود). در CCTV دسترس‌پذیری معمولاً بسیار مهم است؛ کنترلی که ضبط را قطع کند خود یک خرابی امنیتی است.")

    private fun block5(): ContentBlock =
        ParagraphBlock("block:t424:5", 5, "5", SourceTrace("project:ch28-technical#t424.5", null, null), "Vulnerability ضعف است، Threat عامل یا رویداد بالقوه و Risk ترکیب احتمال و پیامد. CVE شناسه یک آسیب‌پذیری و CVSS امتیاز شدت آن است (۹ تا ۱۰: Critical). شدت فنی با ریسک سایت شما یکی نیست؛ در دسترس بودن از اینترنت اولویت را بالا می‌برد.")

    private fun block6(): ContentBlock =
        HeadingBlock("block:t424:6", 6, "6", SourceTrace("project:ch28-technical#t424.6", null, null), 2, "حمله‌ها از درون", "section_heading")

    private fun block7(): ContentBlock =
        HeadingBlock("block:t424:7", 7, "7", SourceTrace("project:ch28-technical#t424.7", null, null), 3, "Default Credential و Botnet", "section_heading")

    private fun block8(): ContentBlock =
        ParagraphBlock("block:t424:8", 8, "8", SourceTrace("project:ch28-technical#t424.8", null, null), "بدافزار Mirai آدرس‌ها را برای Telnet باز اسکن می‌کرد و فهرستی از نام و رمز پیش‌فرض را می‌آزمود. دوربین آلوده خود اسکن و حمله DDoS انجام می‌داد؛ تصویر ممکن بود عادی بماند. دفاع: تغییر رمز، بستن Telnet، محدود کردن خروجی دوربین به اینترنت.")

    private fun block9(): ContentBlock =
        HeadingBlock("block:t424:9", 9, "9", SourceTrace("project:ch28-technical#t424.9", null, null), 3, "ARP Spoofing", "section_heading")

    private fun block10(): ContentBlock =
        ParagraphBlock("block:t424:10", 10, "10", SourceTrace("project:ch28-technical#t424.10", null, null), "ARP احراز هویت ندارد. مهاجم در همان VLAN اعلام می‌کند IP دستگاه ضبط متعلق به MAC اوست و ترافیک از او عبور می‌کند (MITM). DHCP Snooping جدول IP، MAC و پورت را می‌سازد و Dynamic ARP Inspection پاسخ‌های ناسازگار را دور می‌ریزد. برای IP ثابت باید ARP ACL تعریف شود.")

    private fun block11(): ContentBlock =
        HeadingBlock("block:t424:11", 11, "11", SourceTrace("project:ch28-technical#t424.11", null, null), 3, "آسیب‌پذیری Firmware", "section_heading")

    private fun block12(): ContentBlock =
        ParagraphBlock("block:t424:12", 12, "12", SourceTrace("project:ch28-technical#t424.12", null, null), "CVE-2021-36260 در برخی محصولات Hikvision اجرای فرمان بدون احراز هویت از راه Web Server بود. CVE-2021-33044 و 33045 در برخی محصولات Dahua دور زدن احراز هویت بودند. رمز قوی جلوی چنین ضعفی را نمی‌گیرد؛ Patch و بستن دسترسی لازم است.")

    private fun block13(): ContentBlock =
        HeadingBlock("block:t424:13", 13, "13", SourceTrace("project:ch28-technical#t424.13", null, null), 2, "802.1X گام‌به‌گام", "section_heading")

    private fun block14(): ContentBlock =
        CodeBlock("block:t424:14", 14, "14", SourceTrace("project:ch28-technical#t424.14", null, null), "Camera (Supplicant)  <-EAPOL->  Switch (Authenticator)  <-RADIUS->  Server\n1. link up: port unauthorized, only EAPOL passes\n2. EAP identity exchange\n3. EAP-TLS: server and camera verify certificates\n4. Access-Accept (optional VLAN assignment) -> port opens")

    private fun block15(): ContentBlock =
        ParagraphBlock("block:t424:15", 15, "15", SourceTrace("project:ch28-technical#t424.15", null, null), "سوئیچ رمز یا Certificate را خودش داوری نمی‌کند؛ پیام EAP را به RADIUS می‌رساند. در EAP-TLS ساعت غلط دوربین یا گواهی منقضی باعث رد می‌شود. MAB فقط MAC را می‌سنجد و قابل جعل است، پس باید با VLAN و ACL محدود همراه شود.")

    private fun block16(): ContentBlock =
        HeadingBlock("block:t424:16", 16, "16", SourceTrace("project:ch28-technical#t424.16", null, null), 2, "رمزنگاری به زبان کاربردی", "section_heading")

    private fun block17(): ContentBlock =
        TableBlock("block:t424:17", 17, "17", SourceTrace("project:ch28-technical#t424.17", null, null), listOf(
            listOf(TableCell("ابزار", true, 1, 1), TableCell("چه می‌دهد", true, 1, 1), TableCell("مثال CCTV", true, 1, 1)),
            listOf(TableCell("Symmetric (AES)", false, 1, 1), TableCell("محرمانگی سریع با یک کلید مشترک", false, 1, 1), TableCell("SRTP، دیسک رمزشده", false, 1, 1)),
            listOf(TableCell("Asymmetric", false, 1, 1), TableCell("تبادل امن و امضا با جفت کلید", false, 1, 1), TableCell("Certificate", false, 1, 1)),
            listOf(TableCell("Hash (SHA-256)", false, 1, 1), TableCell("تشخیص تغییر", false, 1, 1), TableCell("صحت فایل خروجی", false, 1, 1)),
            listOf(TableCell("Digital Signature", false, 1, 1), TableCell("تغییرنیافتن و منشأ", false, 1, 1), TableCell("Firmware امضاشده", false, 1, 1)),
        ))

    private fun block18(): ContentBlock =
        ParagraphBlock("block:t424:18", 18, "18", SourceTrace("project:ch28-technical#t424.18", null, null), "در TLS سرور گواهی می‌دهد، Client زنجیره اعتماد تا CA، نام و تاریخ را بررسی می‌کند و سپس کلید نشست ساخته می‌شود. گواهی Self-signed ترافیک را رمز می‌کند ولی تا وقتی دستی Trust نشده هویت را اثبات نمی‌کند. Hash به‌تنهایی نشان نمی‌دهد فایل از ابتدا اصیل بوده؛ باید زمان محاسبه و زنجیره نگهداری هم ثبت شود.")

    private fun block19(): ContentBlock =
        HeadingBlock("block:t424:19", 19, "19", SourceTrace("project:ch28-technical#t424.19", null, null), 2, "طراحی Firewall بین VLANها", "section_heading")

    private fun block20(): ContentBlock =
        ParagraphBlock("block:t424:20", 20, "20", SourceTrace("project:ch28-technical#t424.20", null, null), "اصل Default Deny است. Firewall از نوع Stateful پاسخ اتصال مجاز را خودش برمی‌گرداند؛ پس قانون را در جهت آغازگر بنویسید.")

    private fun block21(): ContentBlock =
        TableBlock("block:t424:21", 21, "21", SourceTrace("project:ch28-technical#t424.21", null, null), listOf(
            listOf(TableCell("مبدأ", true, 1, 1), TableCell("مقصد", true, 1, 1), TableCell("سرویس", true, 1, 1), TableCell("دلیل", true, 1, 1)),
            listOf(TableCell("VMS", false, 1, 1), TableCell("Cameras", false, 1, 1), TableCell("TCP 443, 554", false, 1, 1), TableCell("تنظیم و Stream", false, 1, 1)),
            listOf(TableCell("Cameras", false, 1, 1), TableCell("NTP Server", false, 1, 1), TableCell("UDP 123", false, 1, 1), TableCell("زمان", false, 1, 1)),
            listOf(TableCell("Cameras", false, 1, 1), TableCell("Log Server", false, 1, 1), TableCell("TCP 6514", false, 1, 1), TableCell("Syslog روی TLS", false, 1, 1)),
            listOf(TableCell("Clients", false, 1, 1), TableCell("VMS", false, 1, 1), TableCell("پورت‌های مستند VMS", false, 1, 1), TableCell("نمایش", false, 1, 1)),
            listOf(TableCell("Cameras", false, 1, 1), TableCell("Internet", false, 1, 1), TableCell("Deny", false, 1, 1), TableCell("جلوگیری از Botnet و P2P", false, 1, 1)),
            listOf(TableCell("Any", false, 1, 1), TableCell("Any", false, 1, 1), TableCell("Deny + Log", false, 1, 1), TableCell("باقی ترافیک", false, 1, 1)),
        ))

    private fun block22(): ContentBlock =
        ParagraphBlock("block:t424:22", 22, "22", SourceTrace("project:ch28-technical#t424.22", null, null), "اگر رسانه روی UDP است، پورت‌های RTP را هم طبق تنظیم دستگاه باز کنید. برای دسترسی راه دور VPN با MFA به Port Forwarding ترجیح دارد؛ IPsec معمولاً UDP 500 و 4500 را به کار می‌برد.")

    private fun block23(): ContentBlock =
        HeadingBlock("block:t424:23", 23, "23", SourceTrace("project:ch28-technical#t424.23", null, null), 2, "پاسخ به حادثه", "section_heading")

    private fun block24(): ContentBlock =
        ParagraphBlock("block:t424:24", 24, "24", SourceTrace("project:ch28-technical#t424.24", null, null), "ترتیب منطقی: تشخیص، مهار، حفظ شواهد، ریشه‌کنی، بازیابی و درس‌آموزی. دوربین مشکوک را پیش از Factory Reset از شبکه جدا کنید (مثلاً پورت را به VLAN قرنطینه ببرید) و Log، تنظیمات و زمان را ثبت کنید. Reset شواهد را پاک می‌کند و اگر Firmware آسیب‌پذیر بماند، دستگاه دوباره آلوده می‌شود.")

    private fun block25(): ContentBlock =
        HeadingBlock("block:t424:25", 25, "25", SourceTrace("project:ch28-technical#t424.25", null, null), 2, "آزمون", "section_heading")

    private fun block26(): ContentBlock =
        QuizBlock("block:t424:26", 26, "26", SourceTrace("project:ch28-technical#t424.26", null, null), "quiz:t424:1")

    private fun block27(): ContentBlock =
        QuizBlock("block:t424:27", 27, "27", SourceTrace("project:ch28-technical#t424.27", null, null), "quiz:t424:2")

    private fun block28(): ContentBlock =
        QuizBlock("block:t424:28", 28, "28", SourceTrace("project:ch28-technical#t424.28", null, null), "quiz:t424:3")

    private fun block29(): ContentBlock =
        QuizBlock("block:t424:29", 29, "29", SourceTrace("project:ch28-technical#t424.29", null, null), "quiz:t424:4")

    private fun block30(): ContentBlock =
        QuizBlock("block:t424:30", 30, "30", SourceTrace("project:ch28-technical#t424.30", null, null), "quiz:t424:5")

    private fun block31(): ContentBlock =
        QuizBlock("block:t424:31", 31, "31", SourceTrace("project:ch28-technical#t424.31", null, null), "quiz:t424:6")

    private fun block32(): ContentBlock =
        ParagraphBlock("block:t424:32", 32, "32", SourceTrace("project:ch28-technical#t424.32", null, null), "پرسش تشریحی: پس از فعال کردن 802.1X تعدادی دوربین قطع شده‌اند. مسیر عیب‌یابی را بنویسید.")

    private fun block33(): ContentBlock =
        CalloutBlock("block:t424:33", 33, "33", SourceTrace("project:ch28-technical#t424.33", null, null), CalloutStyle.DISCLOSURE, "پاسخ نمونه", "از وضعیت احراز پورت سوئیچ و Log سرور RADIUS شروع می‌کنم تا رد شدن را از نرسیدن پیام جدا کنم. سپس ساعت دوربین، اعتبار و CA گواهی، نوع EAP، Shared Secret سوئیچ و RADIUS و VLAN تخصیصی را بررسی می‌کنم. تغییر را ابتدا روی یک پورت آزمایشی انجام می‌دهم و برای بازگشت برنامه دارم.", emptyList())

    private fun quiz1(): AcademyQuiz =
        AcademyQuiz("quiz:t424:1", SourceTrace("project:ch28-technical#t424.quiz1", null, null), "t424", 1, "دوربین تازه Patch نشده رمز بسیار قوی دارد و آسیب‌پذیری Authentication Bypass دارد. وضعیت؟", listOf("به‌دلیل رمز قوی ایمن است", "فقط اگر Telnet باز باشد در خطر است", "با تغییر پورت وب کاملاً ایمن است", "همچنان در خطر است"), listOf(3), "Bypass مرحله بررسی رمز را دور می‌زند.")

    private fun quiz2(): AcademyQuiz =
        AcademyQuiz("quiz:t424:2", SourceTrace("project:ch28-technical#t424.quiz2", null, null), "t424", 2, "در 802.1X داوری گواهی دوربین معمولاً با کیست؟", listOf("Access Switch", "RADIUS Server", "NVR", "DHCP Server"), listOf(1), "سوئیچ نقش Authenticator دارد.")

    private fun quiz3(): AcademyQuiz =
        AcademyQuiz("quiz:t424:3", SourceTrace("project:ch28-technical#t424.quiz3", null, null), "t424", 3, "کدام ترکیب مستقیماً ARP جعلی را مهار می‌کند؟", listOf("STP و LACP", "QoS و IGMP", "NTP و SNMP", "DHCP Snooping و DAI"), listOf(3), "DAI از جدول Binding استفاده می‌کند.")

    private fun quiz4(): AcademyQuiz =
        AcademyQuiz("quiz:t424:4", SourceTrace("project:ch28-technical#t424.quiz4", null, null), "t424", 4, "Hash فایل خروجی پس از تحویل تغییر کرده است. چه می‌توان گفت؟", listOf("قطعاً چهره در تصویر جعل شده است", "محتوای فایل نسبت به زمان Hash اول فرق کرده", "فقط نام فایل تغییر کرده است", "گواهی TLS دوربین منقضی شده است"), listOf(1), "Hash تغییر را نشان می‌دهد، نه نوع و عامل آن را.")

    private fun quiz5(): AcademyQuiz =
        AcademyQuiz("quiz:t424:5", SourceTrace("project:ch28-technical#t424.quiz5", null, null), "t424", 5, "پس از مشاهده اتصال مشکوک دوربین به اینترنت، نخستین اقدام مناسب؟", listOf("قرنطینه شبکه‌ای و حفظ Log", "Factory Reset فوری", "حذف آرشیو برای امنیت", "باز کردن Port Forwarding برای بررسی"), listOf(0), "مهار بدون نابود کردن شواهد.")

    private fun quiz6(): AcademyQuiz =
        AcademyQuiz("quiz:t424:6", SourceTrace("project:ch28-technical#t424.quiz6", null, null), "t424", 6, "گواهی Self-signed بدون Trust دستی چه مشکلی دارد؟", listOf("هیچ رمزنگاری انجام نمی‌دهد", "فقط روی UDP کار می‌کند", "هویت طرف مقابل را برای Client اثبات نمی‌کند", "Bitrate تصویر را دو برابر می‌کند"), listOf(2), "زنجیره اعتماد ندارد.")
}
