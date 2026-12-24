package ir.cctvacademy.nativeapp.domain

import java.util.Locale

/** Behaviour of the chapter 4-6 HTML-control labs, transcribed from the scripts in index.html. */
object ChapterFourToSixLabEngines {
    private fun ok(text: String) = SourceLabResult(SourceLabTone.SUCCESS, text)
    private fun warn(text: String) = SourceLabResult(SourceLabTone.WARNING, text)
    private fun error(text: String) = SourceLabResult(SourceLabTone.ERROR, text)

    private fun fixed(value: Double, digits: Int): String = String.format(Locale.US, "%.${digits}f", value)
    private fun plain(value: Double): String =
        if (value == Math.rint(value)) value.toLong().toString() else value.toString()

    private fun number(text: String, min: Double, integer: Boolean = false): Double? {
        val value = text.trim().toDoubleOrNull() ?: return null
        if (!value.isFinite() || value < min || (integer && value != Math.floor(value))) return null
        return value
    }

    private fun invalid(id: String, integer: Boolean = false) =
        error("✗ مقدار $id نامعتبر است؛ مقدار باید ${if (integer) "عدد صحیح " else ""}و در بازه مجاز باشد.")

    fun uplink(countText: String, bitrateText: String, uplinkText: String): SourceLabResult {
        val n = number(countText, 1.0, integer = true) ?: return invalid("sw-n", integer = true)
        val bitrate = number(bitrateText, 0.000001) ?: return invalid("sw-br")
        val capacity = number(uplinkText, 0.000001) ?: return invalid("sw-up")
        val total = n * bitrate
        val overhead = total * 1.15
        val margin = overhead * 1.25
        val percent = margin / capacity * 100
        val detail = "مجموع Bitrate: ${plain(n)}×${plain(bitrate)} = ${plain(total)} Mbps\n" +
            "با سربار ۱۵٪: ${fixed(overhead, 1)} Mbps\n" +
            "با حاشیه ۲۵٪: ${fixed(margin, 1)} Mbps\n" +
            "ظرفیت Uplink: ${plain(capacity)} Mbps\n" +
            "درصد استفاده: ${fixed(percent, 0)}٪"
        return when {
            margin > capacity -> error("✗ Uplink کمبود دارد\n$detail\nکمبود: ${fixed(margin - capacity, 0)} Mbps. باید Uplink را افزایش بدهی یا ترافیک را توزیع کنی.")
            percent > 80 -> warn("⚠️ Uplink کافی است اما حاشیه کم\n$detail\nتوصیه: Uplink بالاتر یا توزیع ترافیک در آینده.")
            else -> ok("✓ Uplink کافی است\n$detail\nظرفیت آزاد: ${fixed(capacity - margin, 0)} Mbps.")
        }
    }

    fun poeStandard(wattsText: String, standard: String): SourceLabResult {
        val watts = number(wattsText, 0.000001) ?: return invalid("ps-w")
        val (limit, name) = when (standard) {
            "af" -> 12.95 to "IEEE 802.3af"
            "at" -> 25.5 to "IEEE 802.3at"
            "bt" -> 51.0 to "IEEE 802.3bt Type 3"
            "bt4" -> 71.3 to "IEEE 802.3bt Type 4"
            else -> return error("✗ استاندارد PoE انتخاب‌شده معتبر نیست.")
        }
        if (watts > limit) {
            val fix = when (standard) {
                "af" -> "استفاده از PoE+ (802.3at)"
                "at" -> "استفاده از 802.3bt Type 3/4"
                else -> "انتخاب کلاس/استانداردی با توان PD کافی"
            }
            return error("✗ ناسازگار\nدوربین ${plain(watts)}W نیاز دارد، $name حداکثر ${plain(limit)}W در سمت PD فراهم می‌کند.\nراه‌حل: $fix یا کاهش مصرف دوربین.")
        }
        return ok("✓ از نظر سقف توان اسمی PD سازگار است\nدوربین ${plain(watts)}W با $name (حداکثر ${plain(limit)}W در سمت PD) در محدوده نامی قرار می‌گیرد.\nحاشیه اسمی: ${fixed(limit - watts, 1)}W. کلاس، افت کابل، توان پورت و بودجه کل سوئیچ را نیز بررسی کن.")
    }

    fun poeBudget(countText: String, wattsText: String, budgetText: String, marginText: String): SourceLabResult {
        val n = number(countText, 1.0, integer = true) ?: return invalid("poe-n", integer = true)
        val watts = number(wattsText, 0.000001) ?: return invalid("poe-w")
        val budget = number(budgetText, 0.000001) ?: return invalid("poe-b")
        val margin = number(marginText, 0.0)?.takeIf { it <= 100 } ?: return invalid("poe-m")
        val total = n * watts
        val required = total * (1 + margin / 100)
        return when {
            budget < total -> error("✗ بودجه ناکافی است: بار ${fixed(total, 1)}W از ظرفیت ${plain(budget)}W بیشتر است.")
            budget < required -> warn("⚠ بار ${fixed(total, 1)}W است؛ با حاشیه انتخابی ${fixed(margin, 0)}٪ به ${fixed(required, 1)}W نیاز داری. ظرفیت فعلی ${plain(budget)}W است.")
            else -> ok("✓ بودجه بر اساس ورودی‌ها کافی است. بار ${fixed(total, 1)}W؛ نیاز با حاشیه انتخابی ${fixed(margin, 0)}٪: ${fixed(required, 1)}W؛ ظرفیت سوئیچ: ${plain(budget)}W. محدودیت هر پورت را جداگانه بررسی کن.")
        }
    }

    fun vlanAssignment(values: List<String>): SourceLabResult {
        if (values.size != 4 || values.any { it.isBlank() }) return error("✗ ابتدا برای همه موارد یک گزینه انتخاب کن.")
        val score = values.zip(listOf("10", "10", "20", "30")).count { it.first == it.second }
        val detail = "دوربین‌ها VLAN 10، کاربر VLAN 20 و NVR VLAN 30؛ برای ارتباط مجاز بین VLANها Routing و ACL لازم است."
        val text = (if (score == 4) "✓ همه پاسخ‌ها درست است. " else "نتیجه: ") + "$score از 4 مورد درست است. $detail"
        return if (score == 4) ok(text) else warn(text)
    }

    fun acl(enabled: Boolean): SourceLabResult =
        if (enabled) ok("✓ امن — با ACL\nکاربر VLAN 20 نمی‌تواند به VLAN 10 (دوربین) دسترسی داشته باشد.\nNVR در VLAN 30 همچنان می‌تواند دوربین‌ها را ببیند.")
        else error("✗ ناامن — بدون ACL\nکاربر VLAN 20 می‌تواند به دوربین‌های VLAN 10 دسترسی داشته باشد.\nVLAN تنها جداسازی لایه ۲ است، نه امنیت. باید ACL بگذاری.")

    fun portModes(camera: String, uplink: String, nvr: String): SourceLabResult {
        val correct = listOf(camera == "access", uplink == "trunk", nvr == "access").count { it }
        return if (correct == 3) ok("✓ همه درست\nدوربین و NVR: Access (عضو یک VLAN). سوئیچ به سوئیچ: Trunk (حمل چند VLAN).")
        else error("✗ $correct از ۳ درست\nدوربین → Access · سوئیچ به سوئیچ → Trunk · NVR → Access.")
    }

    fun qos(enabled: Boolean): SourceLabResult =
        if (enabled) ok("✓ با QoS — ترافیک ویدئو اولویت دارد\nوقتی شبکه شلوغ می‌شود، جریان ویدئو جلوتر از دانلود فایل‌های بزرگ عبور می‌کند.\nنتیجه: تصویر روان، تأخیر کم.")
        else warn("⚠️ بدون QoS\nترافیک ویدئو پشت ترافیک سنگین (فایل، آپدیت، بکاپ) گیر می‌کند.\nنتیجه: تصویر پیکسلی، تأخیر، قطعی.")

    fun remoteAccess(portForwarding: Boolean): SourceLabResult =
        if (portForwarding) error("✗ پرخطر — Port Forwarding مستقیم\n• دوربین/NVR مستقیم از اینترنت قابل دسترسی است\n• اسکنرهای خودکار در چند ساعت آن را پیدا می‌کنند\n• رمز پیش‌فرض یا ضعیف = هک در چند دقیقه\n• نمونه‌های واقعی: باج‌گیری، انتشار تصاویر، بات‌نت\nراه‌حل: Port Forwarding را ببند و VPN راه‌اندازی کن.")
        else ok("✓ امن — VPN\n• ترافیک رمزنگاری‌شده است\n• NVR در اینترنت دیده نمی‌شود\n• فقط کاربر با اعتبارنامه و کلید VPN وارد می‌شود\n• می‌توان با MFA تقویت کرد\nگزینه‌ها: WireGuard، OpenVPN، یا VPN تجاری سازنده.")

    private val macNames = mapOf(1 to "دوربین ۱", 2 to "دوربین ۲", 3 to "NVR", 4 to "لپ‌تاپ")

    /** Ports learned so far; the device number equals its port number in this lab. */
    fun macTableText(message: String, learned: Set<Int>): String {
        val table = if (learned.isEmpty()) "(خالی)"
        else learned.sorted().joinToString("\n") { "${macNames[it]} ← پورت $it" }
        return "$message\n\nجدول MAC:\n$table"
    }

    fun macSend(source: Int, destination: Int, learned: Set<Int>): Pair<Set<Int>, String> {
        if (source == destination) return learned to macTableText("مبدأ و مقصد یکی است.", learned)
        val next = learned + source
        val learning = if (source in learned) "" else "یادگیری: ${macNames[source]} پشت پورت $source. "
        val forwarding = if (destination in next) "ارسال مستقیم فقط به پورت $destination."
        else "مقصد ناشناخته است: Flooding به همهٔ پورت‌ها جز $source."
        return next to macTableText(learning + forwarding, next)
    }
}
