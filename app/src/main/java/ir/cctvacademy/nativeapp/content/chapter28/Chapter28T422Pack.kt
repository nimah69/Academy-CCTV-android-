// AI-authored technical lesson, added on the owner's request. Not part of the original source.
package ir.cctvacademy.nativeapp.content

object Chapter28T422Pack : NativeContentPack {
    override val id: String = "chapter-28-t422"

    override val bundle: ContentBundle by lazy {
        ContentBundle(
            schemaVersion = 1,
            sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
            chapterGroups = listOf(
                ChapterGroup("group:nav-28", "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)", 28, GroupKind.CHAPTER, listOf("t422"), SourceTrace("project:ch28-technical", null, null)),
            ),
            topics = listOf(
                AcademyTopic(
                    id = "t422",
                    sourceHtmlId = "t422",
                    source = SourceTrace("project:ch28-technical#t422", "t422", null),
                    chapterGroupId = "group:nav-28",
                    displayLabel = "فصل ۲۸ · موضوع 39",
                    learningNumber = 39,
                    title = "مسیر تصویر روی شبکه؛ ONVIF، RTSP، RTP و Multicast",
                    displayOrder = 39,
                    blocks = listOf(block1(), block2(), block3(), block4(), block5(), block6(), block7(), block8(), block9(), block10(), block11(), block12(), block13(), block14(), block15(), block16(), block17(), block18(), block19(), block20(), block21(), block22(), block23(), block24(), block25(), block26(), block27(), block28(), block29(), block30(), block31(), block32(), block33(), block34(), block35(), block36(), block37(), block38(), block39(), block40(), block41(), block42(), block43(), block44()),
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
        HeadingBlock("block:t422:1", 1, "1", SourceTrace("project:ch28-technical#t422.1", null, null), 2, "مسیر تصویر روی شبکه؛ ONVIF، RTSP، RTP و Multicast", "topic_title")

    private fun block2(): ContentBlock =
        CalloutBlock("block:t422:2", 2, "2", SourceTrace("project:ch28-technical#t422.2", null, null), CalloutStyle.NOTE, "متن تکمیلی", "درس فنی تألیف هوش مصنوعی است و جزو منبع اصلی دوره نیست. فرمان‌ها روی تجهیز واقعی آزمایش نشده‌اند و آزمون‌ها سؤال رسمی افتا نیستند.", emptyList())

    private fun block3(): ContentBlock =
        HeadingBlock("block:t422:3", 3, "3", SourceTrace("project:ch28-technical#t422.3", null, null), 2, "تقسیم کار پروتکل‌ها", "section_heading")

    private fun block4(): ContentBlock =
        ParagraphBlock("block:t422:4", 4, "4", SourceTrace("project:ch28-technical#t422.4", null, null), "«دوربین وصل نمی‌شود» یک مشکل واحد نیست. چهار گفت‌وگوی جدا انجام می‌شود و هرکدام جداگانه خراب می‌شود: کشف، مدیریت، کنترل پخش و حمل رسانه.")

    private fun block5(): ContentBlock =
        TableBlock("block:t422:5", 5, "5", SourceTrace("project:ch28-technical#t422.5", null, null), listOf(
            listOf(TableCell("کار", true, 1, 1), TableCell("پروتکل", true, 1, 1), TableCell("حمل", true, 1, 1)),
            listOf(TableCell("کشف", false, 1, 1), TableCell("WS-Discovery", false, 1, 1), TableCell("UDP 3702 به 239.255.255.250", false, 1, 1)),
            listOf(TableCell("مدیریت و تنظیم", false, 1, 1), TableCell("ONVIF (SOAP/XML)", false, 1, 1), TableCell("HTTP یا HTTPS", false, 1, 1)),
            listOf(TableCell("کنترل پخش", false, 1, 1), TableCell("RTSP", false, 1, 1), TableCell("TCP 554", false, 1, 1)),
            listOf(TableCell("رسانه", false, 1, 1), TableCell("RTP (و گزارش RTCP)", false, 1, 1), TableCell("UDP، یا درون TCP", false, 1, 1)),
        ))

    private fun block6(): ContentBlock =
        HeadingBlock("block:t422:6", 6, "6", SourceTrace("project:ch28-technical#t422.6", null, null), 2, "ONVIF از درون", "section_heading")

    private fun block7(): ContentBlock =
        ParagraphBlock("block:t422:7", 7, "7", SourceTrace("project:ch28-technical#t422.7", null, null), "VMS ابتدا پیام Probe را Multicast می‌فرستد و دوربین با ProbeMatch و آدرس سرویس پاسخ می‌دهد. Multicast کشف معمولاً از Router عبور نمی‌کند؛ پس دوربینی در VLAN دیگر «پیدا نمی‌شود» ولی با افزودن دستی IP کار می‌کند. سپس VMS این زنجیره را طی می‌کند:")

    private fun block8(): ContentBlock =
        CodeBlock("block:t422:8", 8, "8", SourceTrace("project:ch28-technical#t422.8", null, null), "http://IP/onvif/device_service\n GetCapabilities / GetServices  -> service addresses\n GetProfiles                    -> resolution, codec, profile token\n GetStreamUri(token)            -> rtsp://IP:554/...")

    private fun block9(): ContentBlock =
        ParagraphBlock("block:t422:9", 9, "9", SourceTrace("project:ch28-technical#t422.9", null, null), "در احراز هویت WS-UsernameToken رمز خام ارسال نمی‌شود:")

    private fun block10(): ContentBlock =
        CodeBlock("block:t422:10", 10, "10", SourceTrace("project:ch28-technical#t422.10", null, null), "PasswordDigest = Base64( SHA1( Nonce + Created + Password ) )")

    private fun block11(): ContentBlock =
        ParagraphBlock("block:t422:11", 11, "11", SourceTrace("project:ch28-technical#t422.11", null, null), "Created زمان است. دوربین ممکن است درخواست با زمان دور از ساعت خود را رد کند. نتیجه معروف: رمز درست است، Web UI باز می‌شود، ولی VMS خطای Unauthorized می‌دهد؛ علت، اختلاف ساعت است. علت‌های دیگر: کاربر ONVIF جدا تعریف نشده یا سرویس ONVIF خاموش است.")

    private fun block12(): ContentBlock =
        TableBlock("block:t422:12", 12, "12", SourceTrace("project:ch28-technical#t422.12", null, null), listOf(
            listOf(TableCell("Profile", true, 1, 1), TableCell("حوزه", true, 1, 1)),
            listOf(TableCell("S", false, 1, 1), TableCell("Streaming و PTZ پایه (پایان پشتیبانی: ۳۱ مارس ۲۰۲۷)", false, 1, 1)),
            listOf(TableCell("T", false, 1, 1), TableCell("Streaming پیشرفته، H.265، HTTPS streaming", false, 1, 1)),
            listOf(TableCell("G", false, 1, 1), TableCell("ضبط و بازیابی روی دستگاه", false, 1, 1)),
            listOf(TableCell("M", false, 1, 1), TableCell("Metadata و رویداد تحلیل تصویر", false, 1, 1)),
            listOf(TableCell("A / C / D", false, 1, 1), TableCell("کنترل دسترسی", false, 1, 1)),
        ))

    private fun block13(): ContentBlock =
        ParagraphBlock("block:t422:13", 13, "13", SourceTrace("project:ch28-technical#t422.13", null, null), "سازگاری Profile باید در هر دو طرف (دوربین و VMS) تأیید شود؛ همه قابلیت‌های اختصاصی سازنده از ONVIF عبور نمی‌کند.")

    private fun block14(): ContentBlock =
        HeadingBlock("block:t422:14", 14, "14", SourceTrace("project:ch28-technical#t422.14", null, null), 2, "گفت‌وگوی RTSP", "section_heading")

    private fun block15(): ContentBlock =
        CodeBlock("block:t422:15", 15, "15", SourceTrace("project:ch28-technical#t422.15", null, null), "C: OPTIONS  rtsp://192.168.30.10:554/stream1\nC: DESCRIBE ...\nS: 401 Unauthorized  (WWW-Authenticate: Digest ...)\nC: DESCRIBE + Authorization\nS: 200 OK + SDP\nC: SETUP  Transport: RTP/AVP;unicast;client_port=50000-50001\nC: PLAY\nC: TEARDOWN")

    private fun block16(): ContentBlock =
        ParagraphBlock("block:t422:16", 16, "16", SourceTrace("project:ch28-technical#t422.16", null, null), "401 اول طبیعی است؛ Challenge احراز هویت است. 401 تکراری یعنی رمز یا روش احراز ناسازگار. 404 معمولاً مسیر Stream غلط و 461 Unsupported Transport نوع حمل ناسازگار است. مسیر URL استاندارد ثابت ندارد؛ برای نمونه Hikvision از /Streaming/Channels/101 و Dahua از /cam/realmonitor?channel=1&subtype=0 استفاده می‌کنند.")

    private fun block17(): ContentBlock =
        ParagraphBlock("block:t422:17", 17, "17", SourceTrace("project:ch28-technical#t422.17", null, null), "پاسخ DESCRIBE متن SDP است و می‌گوید چه چیزی می‌آید:")

    private fun block18(): ContentBlock =
        CodeBlock("block:t422:18", 18, "18", SourceTrace("project:ch28-technical#t422.18", null, null), "m=video 0 RTP/AVP 96\na=rtpmap:96 H264/90000\na=fmtp:96 packetization-mode=1;sprop-parameter-sets=...")

    private fun block19(): ContentBlock =
        ParagraphBlock("block:t422:19", 19, "19", SourceTrace("project:ch28-technical#t422.19", null, null), "96 یک Payload Type پویا و 90000 ساعت RTP است. sprop-parameter-sets همان SPS/PPS است: ابعاد و پارامترهای لازم برای Decode. بدون آن‌ها تصویر سیاه می‌ماند، حتی اگر بسته‌ها برسند.")

    private fun block20(): ContentBlock =
        HeadingBlock("block:t422:20", 20, "20", SourceTrace("project:ch28-technical#t422.20", null, null), 2, "RTP: از فریم تا بسته", "section_heading")

    private fun block21(): ContentBlock =
        ParagraphBlock("block:t422:21", 21, "21", SourceTrace("project:ch28-technical#t422.21", null, null), "سرآیند RTP دست‌کم ۱۲ بایت است: Sequence Number برای تشخیص گم‌شدن و ترتیب، Timestamp برای زمان نمایش، SSRC شناسه منبع، و بیت Marker که در ویدئو معمولاً پایان فریم است. در ۲۵ فریم، Timestamp هر فریم 90000÷25 = 3600 واحد جلو می‌رود.")

    private fun block22(): ContentBlock =
        ParagraphBlock("block:t422:22", 22, "22", SourceTrace("project:ch28-technical#t422.22", null, null), "یک I-Frame ده‌ها کیلوبایت است و در MTU برابر ۱۵۰۰ جا نمی‌شود. H.264 آن را با FU-A (نوع NAL 28) تکه می‌کند. گم شدن یک تکه، کل آن NAL را از کار می‌اندازد. انواع مهم در Capture:")

    private fun block23(): ContentBlock =
        TableBlock("block:t422:23", 23, "23", SourceTrace("project:ch28-technical#t422.23", null, null), listOf(
            listOf(TableCell("داده", true, 1, 1), TableCell("H.264 NAL", true, 1, 1), TableCell("H.265 NAL", true, 1, 1)),
            listOf(TableCell("SPS / PPS", false, 1, 1), TableCell("7 / 8", false, 1, 1), TableCell("33 / 34 (و VPS=32)", false, 1, 1)),
            listOf(TableCell("IDR", false, 1, 1), TableCell("5", false, 1, 1), TableCell("19 یا 20", false, 1, 1)),
            listOf(TableCell("Fragment", false, 1, 1), TableCell("FU-A = 28", false, 1, 1), TableCell("FU = 49", false, 1, 1)),
        ))

    private fun block24(): ContentBlock =
        HeadingBlock("block:t422:24", 24, "24", SourceTrace("project:ch28-technical#t422.24", null, null), 2, "UDP یا TCP", "section_heading")

    private fun block25(): ContentBlock =
        ParagraphBlock("block:t422:25", 25, "25", SourceTrace("project:ch28-technical#t422.25", null, null), "RTP روی UDP تأخیر کم دارد ولی بسته گم‌شده برنمی‌گردد. در حالت Interleaved، RTP درون همان اتصال TCP پورت 554 می‌رود: از Firewall و NAT آسان‌تر می‌گذرد، ولی بازارسال TCP در لینک ضعیف مکث و تأخیر انباشته می‌سازد. نشانه کلاسیک: RTSP موفق است، تصویر سیاه است، با انتخاب TCP درست می‌شود؛ یعنی پورت‌های UDP رسانه مسدود یا NAT شده‌اند.")

    private fun block26(): ContentBlock =
        HeadingBlock("block:t422:26", 26, "26", SourceTrace("project:ch28-technical#t422.26", null, null), 2, "Unicast و Multicast", "section_heading")

    private fun block27(): ContentBlock =
        ParagraphBlock("block:t422:27", 27, "27", SourceTrace("project:ch28-technical#t422.27", null, null), "در Unicast برای هر گیرنده یک نسخه جدا ارسال می‌شود: ۱۰ Client × ۶ Mbps = ۶۰ Mbps خروجی دوربین، و خود دوربین سقف تعداد اتصال دارد. در Multicast دوربین یک نسخه به گروه می‌فرستد و سوئیچ تکثیر می‌کند. گیرنده با IGMP Join عضو می‌شود.")

    private fun block28(): ContentBlock =
        ParagraphBlock("block:t422:28", 28, "28", SourceTrace("project:ch28-technical#t422.28", null, null), "IGMP Snooping به سوئیچ لایه ۲ می‌گوید گروه را فقط به پورت‌های عضو بدهد؛ بدون آن ترافیک مانند Broadcast پخش می‌شود. Snooping به IGMP Querier نیاز دارد تا عضویت‌ها تازه شوند. نشانه نبود Querier: تصویر Multicast چند دقیقه کار می‌کند و بعد قطع می‌شود. برای عبور بین VLAN، پروتکلی مانند PIM لازم است. آدرس داخلی را از محدوده 239.0.0.0/8 انتخاب کنید.")

    private fun block29(): ContentBlock =
        HeadingBlock("block:t422:29", 29, "29", SourceTrace("project:ch28-technical#t422.29", null, null), 2, "امنیت هر لایه", "section_heading")

    private fun block30(): ContentBlock =
        ParagraphBlock("block:t422:30", 30, "30", SourceTrace("project:ch28-technical#t422.30", null, null), "Digest در RTSP هویت را بررسی می‌کند ولی RTP همچنان آشکار است و هرکس ترافیک را بگیرد می‌تواند تصویر را بازسازی کند. SRTP رمزنگاری و تمامیت رسانه را می‌دهد و تبادل کلید باید محافظت شود (مثلاً RTSP روی TLS). HTTPS فقط مدیریت و وب را حفظ می‌کند و خودبه‌خود Stream روی UDP را رمز نمی‌کند.")

    private fun block31(): ContentBlock =
        HeadingBlock("block:t422:31", 31, "31", SourceTrace("project:ch28-technical#t422.31", null, null), 2, "عیب‌یابی لایه‌به‌لایه با Capture", "section_heading")

    private fun block32(): ContentBlock =
        CodeBlock("block:t422:32", 32, "32", SourceTrace("project:ch28-technical#t422.32", null, null), "wireshark / tcpdump filters\n udp.port == 3702        discovery\n rtsp                    control\n rtp                     media  (Analyze > RTP > Streams: loss, jitter)\n igmp                    join / query\n tcpdump -i eth0 host 192.168.30.10 -w cam.pcap")

    private fun block33(): ContentBlock =
        TableBlock("block:t422:33", 33, "33", SourceTrace("project:ch28-technical#t422.33", null, null), listOf(
            listOf(TableCell("آخرین مرحله موفق", true, 1, 1), TableCell("گلوگاه", true, 1, 1), TableCell("بررسی بعدی", true, 1, 1)),
            listOf(TableCell("Ping نه", false, 1, 1), TableCell("لایه ۱ تا ۳", false, 1, 1), TableCell("Link، PoE، VLAN، IP", false, 1, 1)),
            listOf(TableCell("Ping، ولی کشف نه", false, 1, 1), TableCell("Multicast بین VLAN", false, 1, 1), TableCell("افزودن دستی IP", false, 1, 1)),
            listOf(TableCell("کشف، ولی ONVIF 401", false, 1, 1), TableCell("کاربر ONVIF یا ساعت", false, 1, 1), TableCell("NTP و کاربر", false, 1, 1)),
            listOf(TableCell("RTSP 200، ولی تصویر نه", false, 1, 1), TableCell("UDP، Firewall، Codec", false, 1, 1), TableCell("TCP transport؛ Codec سازگار", false, 1, 1)),
            listOf(TableCell("تصویر با لکه", false, 1, 1), TableCell("Packet loss", false, 1, 1), TableCell("RTP loss و خطای پورت", false, 1, 1)),
        ))

    private fun block34(): ContentBlock =
        ParagraphBlock("block:t422:34", 34, "34", SourceTrace("project:ch28-technical#t422.34", null, null), "موفقیت Ping فقط ICMP را اثبات می‌کند. برای تحلیل بسته روی سوئیچ از Port Mirroring (SPAN) و فقط با مجوز استفاده کنید.")

    private fun block35(): ContentBlock =
        ParagraphBlock("block:t422:35", 35, "35", SourceTrace("project:ch28-technical#t422.35", null, null), "مراجع: RFC 2326 (RTSP 1.0 رایج در دوربین‌ها؛ نسخه 2.0 در RFC 7826)، RFC 3550 (RTP/RTCP)، RFC 6184 و RFC 7798 (حمل H.264 و H.265)، RFC 3711 (SRTP)، RFC 3376 (IGMPv3) و مشخصات Profileهای ONVIF.")

    private fun block36(): ContentBlock =
        HeadingBlock("block:t422:36", 36, "36", SourceTrace("project:ch28-technical#t422.36", null, null), 2, "آزمون", "section_heading")

    private fun block37(): ContentBlock =
        QuizBlock("block:t422:37", 37, "37", SourceTrace("project:ch28-technical#t422.37", null, null), "quiz:t422:1")

    private fun block38(): ContentBlock =
        QuizBlock("block:t422:38", 38, "38", SourceTrace("project:ch28-technical#t422.38", null, null), "quiz:t422:2")

    private fun block39(): ContentBlock =
        QuizBlock("block:t422:39", 39, "39", SourceTrace("project:ch28-technical#t422.39", null, null), "quiz:t422:3")

    private fun block40(): ContentBlock =
        QuizBlock("block:t422:40", 40, "40", SourceTrace("project:ch28-technical#t422.40", null, null), "quiz:t422:4")

    private fun block41(): ContentBlock =
        QuizBlock("block:t422:41", 41, "41", SourceTrace("project:ch28-technical#t422.41", null, null), "quiz:t422:5")

    private fun block42(): ContentBlock =
        QuizBlock("block:t422:42", 42, "42", SourceTrace("project:ch28-technical#t422.42", null, null), "quiz:t422:6")

    private fun block43(): ContentBlock =
        ParagraphBlock("block:t422:43", 43, "43", SourceTrace("project:ch28-technical#t422.43", null, null), "پرسش تشریحی: دوربین 4 مگاپیکسل در VLAN 30 از VMS در VLAN 20 پیدا نمی‌شود. بدون فرض خرابی دوربین، مسیر تحلیل را بنویسید.")

    private fun block44(): ContentBlock =
        CalloutBlock("block:t422:44", 44, "44", SourceTrace("project:ch28-technical#t422.44", null, null), CalloutStyle.DISCLOSURE, "پاسخ نمونه", "کشف WS-Discovery Multicast محلی است، پس نبودن در جست‌وجو طبیعی است. مسیر Unicast را جدا می‌آزمایم: Route و Gateway دوربین، ACL، دسترسی TCP به پورت وب و 554. دستگاه را دستی اضافه می‌کنم. اگر ONVIF خطای احراز داد، کاربر و ساعت؛ اگر RTSP موفق و تصویر نبود، مسیر UDP و Codec را با Capture بررسی می‌کنم.", emptyList())

    private fun quiz1(): AcademyQuiz =
        AcademyQuiz("quiz:t422:1", SourceTrace("project:ch28-technical#t422.quiz1", null, null), "t422", 1, "رمز درست است و Web UI کار می‌کند، ولی افزودن ONVIF خطای Unauthorized می‌دهد. کدام علت با سازوکار UsernameToken سازگار است؟", listOf("کوتاه بودن GOP دوربین", "فعال بودن IGMP Snooping", "اختلاف زمان دوربین و VMS", "پر بودن دیسک ضبط"), listOf(2), "Created در Digest وارد می‌شود؛ کاربر ONVIF جدا را هم بررسی کنید.")

    private fun quiz2(): AcademyQuiz =
        AcademyQuiz("quiz:t422:2", SourceTrace("project:ch28-technical#t422.quiz2", null, null), "t422", 2, "DESCRIBE و PLAY موفق‌اند ولی تصویر نمی‌آید؛ با RTP over TCP درست می‌شود. محتمل‌ترین علت؟", listOf("مسدود بودن مسیر UDP رسانه", "غلط بودن رمز RTSP", "خاموش بودن WS-Discovery", "اشتباه بودن مسیر URL"), listOf(0), "کنترل سالم است و مشکل در حمل UDP است.")

    private fun quiz3(): AcademyQuiz =
        AcademyQuiz("quiz:t422:3", SourceTrace("project:ch28-technical#t422.quiz3", null, null), "t422", 3, "Multicast حدود چند دقیقه کار و سپس قطع می‌شود و Snooping روشن است. نخست چه چیزی بررسی شود؟", listOf("سطح RAID", "مقدار QP", "توان PoE Budget دیسک", "وجود IGMP Querier"), listOf(3), "بدون Query عضویت‌ها منقضی می‌شوند.")

    private fun quiz4(): AcademyQuiz =
        AcademyQuiz("quiz:t422:4", SourceTrace("project:ch28-technical#t422.quiz4", null, null), "t422", 4, "در H.264 با ساعت 90000 و ۲۰ فریم بر ثانیه، اختلاف Timestamp دو فریم متوالی چیست؟", listOf("3600", "4500", "1800", "90000"), listOf(1), "90000÷20.")

    private fun quiz5(): AcademyQuiz =
        AcademyQuiz("quiz:t422:5", SourceTrace("project:ch28-technical#t422.quiz5", null, null), "t422", 5, "بسته‌های RTP می‌رسند ولی Decoder شروع نمی‌کند و SPS/PPS دیده نمی‌شود. چه چیزی کم است؟", listOf("پاسخ ICMP دوربین", "پیام ProbeMatch", "اتصال HTTPS مدیریت", "پارامترهای لازم برای Decode"), listOf(3), "SPS/PPS باید در SDP یا درون Stream برسد.")

    private fun quiz6(): AcademyQuiz =
        AcademyQuiz("quiz:t422:6", SourceTrace("project:ch28-technical#t422.quiz6", null, null), "t422", 6, "کدام گزاره درباره امنیت درست است؟", listOf("HTTPS وب همه RTPها را رمز می‌کند", "Digest روی RTSP تصویر RTP را رمز نمی‌کند", "Multicast ذاتاً محرمانه است", "تغییر پورت 554 تصویر را رمز می‌کند"), listOf(1), "محرمانگی رسانه به SRTP یا تونل امن نیاز دارد.")
}
