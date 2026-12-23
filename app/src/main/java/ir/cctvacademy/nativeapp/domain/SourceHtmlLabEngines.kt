package ir.cctvacademy.nativeapp.domain

enum class SourceLabTone { SUCCESS, WARNING, ERROR }
data class SourceLabResult(val tone: SourceLabTone, val text: String) : java.io.Serializable


object SourceHtmlLabEngines {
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
