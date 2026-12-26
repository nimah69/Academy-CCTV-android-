package ir.cctvacademy.nativeapp.domain

enum class LabResultTone { SUCCESS, WARNING, DANGER }

data class ChecklistSpec(
    val sourceRef: String,
    val items: List<String>,
    val threshold: Int = 100,
    val warningThreshold: Int = 0,
    val mode: ChecklistMode = ChecklistMode.THRESHOLDS,
    val showInitialResult: Boolean = false,
    val completeMessage: String = "✓ همه موارد تکمیل شد.",
    val warningMessage: String = "موارد باقی‌مانده: %d",
    val dangerMessage: String = "موارد باقی‌مانده: %d",
)
enum class ChecklistMode { THRESHOLDS, COUNT_ONLY }
data class ChecklistResult(val completed: Int, val total: Int, val percent: Int, val tone: LabResultTone, val message: String)
data class LabCard(val label: String, val answer: String)
data class CableTesterCase(val key: String, val label: String, val transmitToReceiver: Map<Int, List<Int>>, val explanation: String)
data class EolCase(val key: String, val label: String, val explanation: String)
data class WizardQuestion(val key: String, val prompt: String, val yesKey: String, val noKey: String) : java.io.Serializable
data class WizardTerminal(val key: String, val explanation: String) : java.io.Serializable
sealed interface WizardNode : java.io.Serializable {
    data class Question(val value: WizardQuestion) : WizardNode
    data class Terminal(val value: WizardTerminal) : WizardNode
}

/** Behavior-only models transcribed from the 12 javascript_generated labs in index.html. */
object GeneratedLabEngines {
    val checklists: Map<String, ChecklistSpec> = listOf(
        ChecklistSpec("#t15 .lab[1]", listOf(
            "نام کاربری و رمز عبور", "پورت سرویس", "پروتکل ارتباطی", "ONVIF", "سازگاری دوربین و NVR",
            "تنظیمات Stream", "پهنای باند", "Firewall", "ACL", "Firmware", "تنظیمات Codec",
            "وضعیت سرویس‌های دوربین", "وضعیت SIM/eSIM و فعال‌بودن سرویس داده",
            "ثبت شبکه، نشست داده و تطبیق APN با اطلاعات اپراتور",
            "باند فعال، Cell ID و مقادیر RSRP/RSRQ/SINR",
            "CGNAT، DNS و وضعیت Cloud/Relay یا VPN خروجی",
            "آپلود پایدار، RTT، Jitter و Packet Loss در زمان‌های مختلف"
        ), mode = ChecklistMode.COUNT_ONLY, completeMessage = "✓ چک‌لیست کامل"),
        ChecklistSpec("#t54 .lab[1]", listOf(
            "تغییر رمز پیش‌فرض همه تجهیزات", "رمز منحصربه‌فرد و قوی برای هر تجهیز",
            "جداسازی VLAN دوربین از کاربران", "ACL و Firewall بین شبکه‌ها",
            "اعمال Least Privilege برای کاربران", "غیرفعال کردن سرویس‌های غیرضروری",
            "به‌روزرسانی Firmware از منبع معتبر", "استفاده از HTTPS و SSH",
            "VPN برای دسترسی راه دور (بدون Port Forwarding)", "ثبت و بررسی Log ها",
            "هماهنگی زمان با NTP", "تهیه Backup از تنظیمات",
            "بررسی امنیت فیزیکی (دوربین، سوئیچ، NVR، کابل، اتاق مانیتورینگ)",
            "در سامانه سلولی: مالکیت SIM/eSIM و حساب اپراتور به نام مالک/سازمان ثبت شده است",
            "در سامانه سلولی: PIN/PUK، ICCID، IMSI، IMEI و کلیدهای دسترسی در گزارش عمومی افشا نشده‌اند",
            "در سامانه سلولی: APN خصوصی، VPN یا Cloud/Relay با دامنه دسترسی و رمزنگاری مستند شده است",
            "در سامانه سلولی: نشست‌ها و دسترسی نصاب پس از تحویل لغو و ورود مستقل مالک آزموده شده است",
            "در سامانه سلولی: سقف مصرف، هشدار هزینه و دسترسی به پنل اپراتور کنترل شده است"
        ), threshold = 100, warningThreshold = 70, completeMessage = "✓ امن‌سازی کامل! همه ۱۸ مرحله انجام شد. سیستم شما در برابر اکثر حملات رایج مقاوم است.",
            warningMessage = "%d٪ — خوب · %d مرحله باقی مانده. توصیه: حتماً کامل کن.",
            dangerMessage = "%d٪ — ناکافی · %d مرحله باقی مانده. سیستم در برابر حملات آسیب‌پذیر است."),
        ChecklistSpec("#t214 .lab[1]", listOf(
            "رک قفل‌دار است", "تهویه مناسب دارد (جریان هوا)", "PDU نصب شده", "کابل‌مدیریت دارد",
            "ارت (Grounding) مناسب", "کنترل دسترسی (کارت یا رمز)", "دما و رطوبت پایش می‌شود", "Labeling کابل و پورت"
        ), warningThreshold = 60, completeMessage = "✓ رک امن کامل · همه موارد رعایت شده.",
            warningMessage = "%d٪ — رک قابل قبول · %d مورد باقی مانده.",
            dangerMessage = "%d٪ — رک ناامن · %d مورد نیاز است."),
        ChecklistSpec("#t239 .lab[1]", listOf(
            "دوربین‌ها در ارتفاع مناسب و دور از دسترس", "کابل‌ها در Conduit و مسیر امن",
            "رک قفل‌دار با تهویه و ارت", "NVR و Storage در اتاق امن",
            "اتاق مانیتورینگ با کنترل دسترسی", "ثبت ورود و خروج", "UPS برای تجهیزات حیاتی",
            "ارت مناسب همه تجهیزات", "SPD برای حفاظت Surge", "Fire Detection و Suppression",
            "Environmental Monitoring (دما، رطوبت، دود، نشت آب)", "IP/IK Rating مناسب محیط",
            "Tamper Detection در دوربین‌ها", "دوربین مکمل برای نقاط حساس", "Backup تنظیمات و داده‌ها"
        ), warningThreshold = 70, completeMessage = "✓ امنیت فیزیکی کامل · همه ۱۵ مورد رعایت شده. سیستم در برابر تهدیدهای فیزیکی محافظت می‌شود.",
            warningMessage = "%d٪ — تقریباً کامل · %d مورد باقی مانده. حتماً تکمیل کن.",
            dangerMessage = "%d٪ — نیاز به تقویت جدی · %d مورد از ۱۵ مورد رعایت نشده."),
        ChecklistSpec("#t263 .lab[1]", listOf(
            "تغییر رمز پیش‌فرض", "رمز قوی حداقل ۱۲ کاراکتر", "حساب مجزا برای هر نقش",
            "Least Privilege (حداقل دسترسی)", "Firmware رسمی و به‌روز",
            "غیرفعال کردن سرویس‌های غیرضروری مانند Telnet و FTP ناامن", "غیرفعال کردن UPnP",
            "IP Allowlist برای پنل مدیریت", "فعال کردن Log", "تنظیم NTP",
            "VLAN جدا و VPN برای دسترسی راه دور"
        ), mode = ChecklistMode.COUNT_ONLY, showInitialResult = true),
        ChecklistSpec("#t294 .lab[1]", listOf(
            "برق دوربین را بررسی کن", "PoE را بررسی کن", "Link LED را بررسی کن", "کابل را تست کن",
            "IP را بررسی کن", "Ping را بررسی کن", "VLAN را بررسی کن", "IP Conflict را بررسی کن",
            "تنظیمات دوربین را بررسی کن", "NVR/VMS را بررسی کن", "Log را بررسی کن",
            "در صورت نیاز Recovery یا Reset را طبق روش سازنده انجام بده"
        ), mode = ChecklistMode.COUNT_ONLY, showInitialResult = true),
        ChecklistSpec("#t294 .lab[2]", listOf(
            "هدف هر دوربین مشخص است", "محل نصب مناسب است", "نقاط کور مشخص شده‌اند", "لنز مناسب انتخاب شده",
            "نور روز بررسی شده", "نور شب بررسی شده", "IR بررسی شده", "WDR بررسی شده", "Focus بررسی شده",
            "IP Addressing مستند شده", "VLAN مشخص است", "PoE Budget محاسبه شده", "Uplink ظرفیت کافی دارد",
            "Storage محاسبه شده", "Retention مشخص است", "NTP تنظیم شده", "کاربران و Roleها تعریف شده‌اند",
            "Passwordهای پیش‌فرض تغییر کرده‌اند", "سرویس‌های غیرضروری غیرفعال شده‌اند", "Firmware بررسی شده",
            "Remote Access امن شده", "Backup Configuration گرفته شده", "UPS بررسی شده",
            "رک و کابل‌ها مرتب و Label شده‌اند", "Log بررسی می‌شود", "Recording تست شده",
            "Playback تست شده", "Export تست شده", "سناریوی خرابی برق بررسی شده", "مستندات As-Built تحویل شده"
        ), mode = ChecklistMode.COUNT_ONLY, showInitialResult = true)
    ).associateBy { it.sourceRef }

    val osiCards = listOf(
        LabCard("کابل و کانکتور", "لایه ۱ — Physical: انتقال بیت روی رسانه فیزیکی."),
        LabCard("MAC و Ethernet Frame", "لایه ۲ — Data Link: فریم و آدرس MAC در شبکه محلی."),
        LabCard("IP و Router", "لایه ۳ — Network: آدرس‌دهی منطقی و مسیریابی."),
        LabCard("TCP و UDP", "لایه ۴ — Transport: ارتباط انتهابه‌انتها و پورت‌ها."),
        LabCard("Session", "لایه ۵ — Session: مدیریت نشست در مدل مرجع OSI."),
        LabCard("Encoding و Presentation", "لایه ۶ — Presentation: قالب‌بندی و نمایش داده."),
        LabCard("HTTP، RTSP و ONVIF", "لایه ۷ — Application: پروتکل‌ها و سرویس‌های کاربردی.")
    )
    val tcpUdpCards = listOf(
        LabCard("مدیریت وب HTTP/HTTPS", "TCP: ارتباط وب به تحویل مرتب و قابل‌اعتماد نیاز دارد."),
        LabCard("مدیریت SSH", "TCP: نشست تعاملی و تحویل مرتب داده لازم است."),
        LabCard("DHCP", "UDP: پیام‌های DHCP از UDP پورت‌های ۶۷ و ۶۸ استفاده می‌کنند."),
        LabCard("Syslog پیش‌فرض", "UDP: نگاشت متداول Syslog روی ۵۱۴/UDP است؛ TCP/TLS گزینه‌های جداگانه‌اند."),
        LabCard("RTSP Control", "معمولاً TCP برای کانال کنترل؛ RTP می‌تواند با UDP یا TCP interleaved حمل شود."),
        LabCard("جریان زنده RTP", "اغلب UDP برای تأخیر کمتر؛ TCP نیز در برخی پیاده‌سازی‌ها استفاده می‌شود.")
    )

    val eolCases = listOf(
        EolCase("n", "حلقه سالم", "مقاومت دیده‌شده: برابر EOL (مثلاً مقدار دفترچه). پنل: زون عادی است."),
        EolCase("a", "سنسور فعال (باز شد)", "مقاومت: بی‌نهایت (حلقه باز). پنل: هشدار یا قطع کابل."),
        EolCase("c", "قطع کابل", "مقاومت: بی‌نهایت. با EOL تک، هشدار و قطع کابل از هم متمایز نیستند؛ با دو EOL قابل تمایزند."),
        EolCase("s", "اتصال کوتاه (دست‌کاری)", "مقاومت: صفر. پنل: اتصال کوتاه یا Tamper، حتی اگر سنسور بسته به نظر برسد.")
    )

    val cableTesterCases = listOf(
        CableTesterCase("ok", "سالم", (1..8).associateWith { listOf(it) }, "همه‌ی چراغ‌ها به ترتیب و یکی‌یکی روشن می‌شوند."),
        CableTesterCase("o4", "قطع سیم ۴", (1..8).associateWith { if (it == 4) emptyList() else listOf(it) }, "چراغ ۴ سمت دوم روشن نمی‌شود: سیم ۴ قطع یا بد اتصال است."),
        CableTesterCase("sh", "اتصال کوتاه ۳ و ۴", (1..8).associateWith { if (it == 3 || it == 4) listOf(3, 4) else listOf(it) }, "هم‌زمان دو چراغ روشن می‌شود: سیم ۳ و ۴ اتصال کوتاه دارند."),
        CableTesterCase("rv", "جابه‌جایی ۱ و ۲", (1..8).associateWith { when (it) { 1 -> listOf(2); 2 -> listOf(1); else -> listOf(it) } }, "ترتیب عوض شده: سیم ۱ و ۲ جابه‌جا بسته شده‌اند."),
        CableTesterCase("cx", "Crossover (A↔B)", mapOf(1 to listOf(3), 2 to listOf(6), 3 to listOf(1), 4 to listOf(4), 5 to listOf(5), 6 to listOf(2), 7 to listOf(7), 8 to listOf(8)), "جفت‌های ۱‑۳ و ۲‑۶ جابه‌جا شده‌اند: یک سر A و سر دیگر B است.")
    )

    private val wizardQuestions = listOf(
        WizardQuestion("s", "چراغ پورت سوئیچ برای این دوربین روشن است؟", "q2", "a1"),
        WizardQuestion("q2", "Ping به IP دوربین پاسخ می‌دهد؟", "q3", "a2"),
        WizardQuestion("q3", "وارد صفحهٔ وب یا ابزار سازنده می‌شوی؟", "q4", "a3"),
        WizardQuestion("q4", "تصویر زنده در صفحهٔ خود دوربین دیده می‌شود؟", "q5", "a4"),
        WizardQuestion("q5", "روی NVR/VMS هم تصویر می‌آید؟", "a6", "a5")
    ).associateBy { it.key }
    private val wizardTerminals = listOf(
        WizardTerminal("a1", "برق یا کابل: با PoE تستر توان پورت، با کابل‌تستر پیوستگی و با مولتی‌متر ولتاژ ۱۲V پای دوربین (زیر بار) را بررسی کن؛ پچ‌کورد و کانکتور را عوض کن."),
        WizardTerminal("a2", "IP/شبکه: IP لپ‌تاپ را با ipconfig ببین، هم‌زیرشبکه‌بودن و IP تکراری (arp -a) را بررسی کن، VLAN و پورت سوئیچ را کنترل کن."),
        WizardTerminal("a3", "سرویس یا ورود: آدرس/پورت HTTP یا HTTPS، رمز و فعال‌بودن سرویس را بررسی کن و در صورت نیاز با ابزار سازنده IP را دوباره تنظیم کن."),
        WizardTerminal("a4", "تصویر داخلی: پوشش لنز، فوکوس، IR-Cut، توان کافی منبع و Firmware را بررسی کن؛ دوربین ممکن است برق ناکافی داشته باشد."),
        WizardTerminal("a5", "تنظیمات ضبط: رمز/کاربر، پروتکل ONVIF یا RTSP، کدک (H.264/H.265)، ظرفیت کانال NVR، پهنای باند و ساعت دستگاه را کنترل کن."),
        WizardTerminal("a6", "تصویر سالم است؛ ضبط، Retention و ساعت را برای اطمینان کنترل کن.")
    ).associateBy { it.key }

    fun evaluateChecklist(sourceRef: String, checkedIndexes: Set<Int>): ChecklistResult? {
        val spec = checklists[sourceRef] ?: return null
        val completed = checkedIndexes.count { it in spec.items.indices }
        val total = spec.items.size
        val percent = if (total == 0) 0 else kotlin.math.floor(completed * 100.0 / total + 0.5).toInt()
        val tone: LabResultTone
        val message: String
        if (spec.mode == ChecklistMode.COUNT_ONLY) {
            tone = if (completed == total) LabResultTone.SUCCESS else LabResultTone.WARNING
            message = when {
                completed == total && spec.completeMessage != "✓ همه موارد تکمیل شد." -> spec.completeMessage
                sourceRef == "#t15 .lab[1]" -> "$completed از $total بررسی شده"
                else -> "$completed از $total مورد تکمیل شده ($percent٪)."
            }
        } else if (completed == total) {
            tone = LabResultTone.SUCCESS
            message = spec.completeMessage
        } else if (percent >= spec.warningThreshold) {
            tone = LabResultTone.WARNING
            message = spec.warningMessage.replaceFirst("%d", percent.toString())
                .replaceFirst("%d", (total - completed).toString())
        } else {
            tone = LabResultTone.DANGER
            message = spec.dangerMessage.replaceFirst("%d", percent.toString())
                .replaceFirst("%d", (total - completed).toString())
        }
        return ChecklistResult(completed, total, percent, tone, message)
    }

    fun cardAnswer(labId: String, index: Int): LabCard? = when (labId) {
        "#t16 .lab[1]" -> osiCards.getOrNull(index)
        "#t23 .lab[1]" -> tcpUdpCards.getOrNull(index)
        else -> null
    }

    fun eolCase(key: String): EolCase? = eolCases.firstOrNull { it.key == key }
    fun cableTesterCase(key: String): CableTesterCase? = cableTesterCases.firstOrNull { it.key == key }

    fun wizardNode(key: String): WizardNode? =
        wizardQuestions[key]?.let { WizardNode.Question(it) }
            ?: wizardTerminals[key]?.let { WizardNode.Terminal(it) }

    fun wizardAnswer(questionKey: String, yes: Boolean): WizardNode? {
        val question = wizardQuestions[questionKey] ?: return null
        return wizardNode(if (yes) question.yesKey else question.noKey)
    }

}
