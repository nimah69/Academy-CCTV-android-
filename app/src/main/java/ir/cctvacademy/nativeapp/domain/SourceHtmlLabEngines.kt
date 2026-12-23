package ir.cctvacademy.nativeapp.domain

enum class SourceLabTone { SUCCESS, WARNING, ERROR }
data class SourceLabResult(val tone: SourceLabTone, val text: String) : java.io.Serializable


object SourceHtmlLabEngines {

    fun classifyPrivatePublicIp(ip: String): SourceLabResult {
        val address = ipv4ToLong(ip.trim())
            ?: return SourceLabResult(SourceLabTone.ERROR, "✗ IP نامعتبر؛ هر اکتت باید عدد صحیح ۰ تا ۲۵۵ باشد.")
        val first = ((address shr 24) and 255L).toInt()
        val second = ((address shr 16) and 255L).toInt()
        val isPrivate = first == 10 ||
            (first == 172 && second in 16..31) ||
            (first == 192 && second == 168)
        val special = first == 0 || first == 127 ||
            (first == 169 && second == 254) ||
            (first == 100 && second in 64..127) ||
            inPrefix(address, "192.0.2.0", 24) ||
            inPrefix(address, "198.51.100.0", 24) ||
            inPrefix(address, "203.0.113.0", 24) ||
            first >= 224
        return when {
            isPrivate -> SourceLabResult(SourceLabTone.SUCCESS, "Private IPv4 (RFC 1918)\n$ip در یکی از سه محدوده خصوصی قرار دارد.")
            special -> SourceLabResult(SourceLabTone.WARNING, "آدرس ویژه/رزروشده\n$ip آدرس عمومی قابل‌مسیریابی معمولی نیست؛ محدوده‌های ویژه IANA را بررسی کن.")
            else -> SourceLabResult(SourceLabTone.WARNING, "خارج از محدوده Private RFC 1918\n$ip خصوصی RFC 1918 نیست؛ برای تأیید Public و قابل‌مسیریابی بودن، محدوده‌های ویژه IANA و وضعیت تخصیص را هم بررسی کن.")
        }
    }

    fun sameSubnet(cameraIp: String, nvrIp: String, prefix: Int): SourceLabResult {
        val camera = ipv4ToLong(cameraIp)
        val nvr = ipv4ToLong(nvrIp)
        val mask = prefixMask(prefix)
        if (camera == null || nvr == null) return SourceLabResult(SourceLabTone.ERROR, "✗ IP نامعتبر؛ هر چهار بخش باید عدد صحیح بین ۰ تا ۲۵۵ باشند.")
        if (mask == null) return SourceLabResult(SourceLabTone.ERROR, "✗ پیشوند CIDR باید بین ۰ تا ۳۲ باشد.")
        if (camera == nvr) return SourceLabResult(SourceLabTone.ERROR, "✗ IP تکراری (IP Conflict)؛ دو دستگاه نباید یک نشانی داشته باشند.")
        val cameraNetwork = camera and mask
        val nvrNetwork = nvr and mask
        return if (cameraNetwork == nvrNetwork) {
            SourceLabResult(SourceLabTone.SUCCESS, "✓ در یک شبکه\nشناسه شبکه: ${longToIpv4(cameraNetwork)}/$prefix. ارتباط محلی به Gateway نیاز ندارد." +
                if (prefix == 31) "\nدر /31، هر دو نشانی برای لینک نقطه‌به‌نقطه قابل استفاده‌اند." else if (prefix == 32) "\n/32 یک مسیر میزبان است؛ دو IP متفاوت در یک /32 قرار نمی‌گیرند." else "")
        } else {
            SourceLabResult(SourceLabTone.ERROR, "✗ دو شبکه جدا\nشناسه شبکه دوربین: ${longToIpv4(cameraNetwork)}/$prefix\nشناسه شبکه NVR: ${longToIpv4(nvrNetwork)}/$prefix")
        }
    }

    fun gatewayRequired(firstIp: String, secondIp: String, prefix: Int): SourceLabResult {
        val first = ipv4ToLong(firstIp)
        val second = ipv4ToLong(secondIp)
        val mask = prefixMask(prefix)
        if (first == null || second == null) return SourceLabResult(SourceLabTone.ERROR, "✗ IP نامعتبر؛ هر چهار بخش باید عدد صحیح بین ۰ تا ۲۵۵ باشند.")
        if (mask == null) return SourceLabResult(SourceLabTone.ERROR, "✗ پیشوند CIDR باید بین ۰ تا ۳۲ باشد.")
        if (first == second) return SourceLabResult(SourceLabTone.ERROR, "✗ IP تکراری؛ برای دو دستگاه نشانی یکتا لازم است.")
        val firstNetwork = first and mask
        val secondNetwork = second and mask
        return if (firstNetwork == secondNetwork) {
            SourceLabResult(SourceLabTone.SUCCESS, "✓ در یک شبکه — Gateway برای ارتباط مستقیم لازم نیست\nشناسه شبکه: ${longToIpv4(firstNetwork)}/$prefix\nGateway برای رسیدن به شبکه‌های دیگر لازم می‌شود." +
                if (prefix == 31) "\n/31 معمولاً برای لینک نقطه‌به‌نقطه است." else if (prefix == 32) "\n/32 فقط یک نشانی میزبان را مشخص می‌کند." else "")
        } else {
            SourceLabResult(SourceLabTone.ERROR, "✗ دو شبکه جدا — برای ارتباط بین آن‌ها Router/Gateway لازم است\nشبکه دستگاه ۱: ${longToIpv4(firstNetwork)}/$prefix\nشبکه دستگاه ۲: ${longToIpv4(secondNetwork)}/$prefix")
        }
    }

    fun subnetCalculator(ip: String, prefixText: String): String {
        val prefix = prefixText.trim().toIntOrNull()
        if (ipv4ToLong(ip) == null || prefix == null || prefix !in 0..32) return "Invalid IP or prefix"
        val mask = prefixMask(prefix) ?: return "Invalid IP or prefix"
        val address = ipv4ToLong(ip) ?: return "Invalid IP or prefix"
        val network = address and mask
        val broadcast = network or (mask xor 0xFFFFFFFFL)
        val hosts = when (prefix) {
            32 -> "1 (host route)"
            31 -> "2 (point-to-point, RFC 3021)"
            else -> ((1L shl (32 - prefix)) - 2L).toString()
        }
        return "Mask: ${longToIpv4(mask)}\nNetwork: ${longToIpv4(network)}\nBroadcast: ${longToIpv4(broadcast)}" +
            (if (prefix < 31) "\nRange: ${longToIpv4(network + 1)} - ${longToIpv4(broadcast - 1)}" else "") +
            "\nUsable hosts: $hosts"
    }

    private fun inPrefix(address: Long, base: String, prefix: Int): Boolean {
        val mask = prefixMask(prefix) ?: return false
        val baseAddress = ipv4ToLong(base) ?: return false
        return (address and mask) == (baseAddress and mask)
    }

    private fun prefixMask(prefix: Int): Long? {
        if (prefix !in 0..32) return null
        return if (prefix == 0) 0L else (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
    }

    private fun longToIpv4(value: Long): String =
        listOf(24, 16, 8, 0).joinToString(".") { ((value shr it) and 255L).toString() }

    fun ping(ip: String, condition: PingCondition): SourceLabResult {
        if (ipv4ToLong(ip) == null) return SourceLabResult(SourceLabTone.ERROR, "✗ IP نامعتبر")
        return when (condition) {
            PingCondition.OK -> SourceLabResult(SourceLabTone.SUCCESS, "✓ Reply from ${ip}\nPing موفق. دستگاه در سطح IP قابل دسترسی است.\nولی: تصویر ممکن است هنوز کار نکند.")
            PingCondition.ICMP_BLOCKED -> SourceLabResult(SourceLabTone.WARNING, "⚠ Request timed out — ولی دوربین سالم است!\nICMP در فایروال مسدود شده. از ARP Table یا بررسی سرویس (پورت ۵۵۴) استفاده کن.")
            PingCondition.VLAN_WRONG -> SourceLabResult(SourceLabTone.ERROR, "✗ Request timed out — VLAN اشتباه\nدوربین در VLAN دیگری است. Packet شما به آن نمی‌رسد.")
            PingCondition.OFFLINE -> SourceLabResult(SourceLabTone.ERROR, "✗ Request timed out — دستگاه خاموش است\nبرق دوربین را بررسی کن.")
        }
    }

    fun cameraBodyPicker(first: String, second: String, third: String): SourceLabResult {
        val correct = listOf(first == "dome", second == "bullet", third == "turret").count { it }
        return if (correct == 3) {
            SourceLabResult(SourceLabTone.SUCCESS, "✓ همه درست\nورودی داخل: Dome (ضدتخریب) · محوطه بیرونی: Bullet (IR قوی) · صندوق: Turret (تنظیم آسان)")
        } else {
            SourceLabResult(SourceLabTone.ERROR, "${correct} از ۳ درست\nورودی داخلی → Dome · محوطه بیرونی با IR → Bullet · صندوق/فروشگاه → Turret.")
        }
    }

    fun routerRoute(sourceIp: String, prefixText: String, destinationIp: String): SourceLabResult {
        val source = ipv4ToLong(sourceIp)
        val destination = ipv4ToLong(destinationIp)
        val prefix = Regex("""^\s*[+-]?[0-9]+""").find(prefixText)?.value?.trim()?.toIntOrNull()
        if (source == null || destination == null || prefix == null || prefix !in 0..32) {
            return SourceLabResult(SourceLabTone.ERROR, "ورودی نامعتبر است.")
        }
        val mask = if (prefix == 0) 0L else (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
        return if ((source and mask) == (destination and mask)) {
            SourceLabResult(SourceLabTone.SUCCESS, "مقصد در همان شبکه است: بسته مستقیم (با ARP و MAC) ارسال می‌شود.")
        } else {
            SourceLabResult(SourceLabTone.WARNING, "مقصد در شبکهٔ دیگر است: بسته به Gateway (Router) داده می‌شود.")
        }
    }

    /** Mirrors source script "Lab 33: MTU" (#t33 .lab[1]): empty/zero/non-numeric size is rejected, size > MTU drops. */
    fun mtuCheck(sizeText: String, mtu: Int): SourceLabResult {
        val size = sizeText.trim().toDoubleOrNull()
        if (size == null || size == 0.0 || size.isNaN()) return SourceLabResult(SourceLabTone.ERROR, "✗ اندازه بسته را وارد کن")
        val sizeLabel = numberLabel(size)
        return if (size > mtu) {
            SourceLabResult(
                SourceLabTone.ERROR,
                "✗ بسته Drop یا Fragmentation می‌شود\nاندازه بسته: $sizeLabel بایت · MTU: $mtu بایت\nاضافه: ${numberLabel(size - mtu)} بایت\nنتیجه: یا بسته Fragmented می‌شود (کندتر) یا Drop می‌شود (تصویر پیکسلی).",
            )
        } else {
            SourceLabResult(SourceLabTone.SUCCESS, "✓ سازگار\nاندازه بسته: $sizeLabel بایت · MTU: $mtu بایت\nحاشیه: ${numberLabel(mtu - size)} بایت.")
        }
    }

    private fun numberLabel(value: Double): String =
        if (value == Math.rint(value) && Math.abs(value) < 1e15) value.toLong().toString() else value.toString()

    private fun ipv4ToLong(value: String): Long? {
        val parts = value.trim().split('.')
        if (parts.size != 4) return null
        var result = 0L
        for (part in parts) {
            if (part.isEmpty() || part.length > 3 || part.any { it !in '0'..'9' }) return null
            val octet = part.toIntOrNull() ?: return null
            if (octet !in 0..255) return null
            result = result * 256L + octet
        }
        return result
    }
}
