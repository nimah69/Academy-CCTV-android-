package ir.cctvacademy.nativeapp.domain

import java.math.BigDecimal
import java.math.RoundingMode

/** Behaviour of the chapter 7 HTML-control labs, transcribed from the scripts in index.html. */
object VideoLabEngines {
    private fun ok(text: String) = SourceLabResult(SourceLabTone.SUCCESS, text)

    private fun bitrateInputs(
        countId: String, count: String, bitrateId: String, bitrate: String, daysId: String, days: String,
    ): Pair<Triple<Double, Double, Double>?, SourceLabResult?> {
        val n = labNumber(count, 1.0, integer = true) ?: return null to invalidLabValue(countId, integer = true)
        val mb = labNumber(bitrate, 0.000001) ?: return null to invalidLabValue(bitrateId)
        val d = labNumber(days, 1.0, integer = true) ?: return null to invalidLabValue(daysId, integer = true)
        return Triple(n, mb, d) to null
    }

    fun bitrateStorage(count: String, bitrate: String, days: String): SourceLabResult {
        val (values, failure) = bitrateInputs("br-n", count, "br-mb", bitrate, "br-d", days)
        val (n, mb, d) = values ?: return failure!!
        val perDay = mb * 10.8
        val total = perDay * n * d
        val tb = total / 1000
        val withReserve = tb * 1.1
        val raid = when {
            withReserve <= 4 -> "RAID 1 با ۲×۴TB"
            withReserve <= 8 -> "RAID 5 با ۳×۴TB"
            withReserve <= 12 -> "RAID 5 با ۴×۴TB یا ۳×۶TB"
            withReserve <= 16 -> "RAID 6 با ۴×۶TB"
            else -> "RAID 6 با ۴×۸TB+"
        }
        return ok(
            "ظرفیت لازم\n" +
                "GB/day هر دوربین: ${toFixed(perDay, 1)}\n" +
                "${plainNumber(n)} دوربین: ${toFixed(perDay * n, 1)} GB/day\n" +
                "${plainNumber(d)} روز: ${toFixed(total, 0)} GB ≈ ${toFixed(tb, 2)} TB\n" +
                "با رزرو ۱۰٪: ${toFixed(withReserve, 2)} TB\n" +
                "پیشنهاد RAID: $raid"
        )
    }

    fun codecStorage(count: String, bitrate264: String, days: String): SourceLabResult {
        val (values, failure) = bitrateInputs("h-n", count, "h-264", bitrate264, "h-d", days)
        val (n, mb, d) = values ?: return failure!!
        val perDay264 = mb * 10.8 * n
        val total264 = perDay264 * d / 1000
        val total265 = perDay264 * 0.5 * d / 1000
        val saved = total264 - total265
        return ok(
            "مقایسه Storage (تخمینی)\n" +
                "H.264: ${toFixed(total264, 2)} TB\n" +
                "H.265: ${toFixed(total265, 2)} TB\n" +
                "صرفه‌جویی: ${toFixed(saved, 2)} TB ≈ ${Math.round(saved / total264 * 100)}٪\n" +
                "تخمین: H.265 معمولاً ۴۰-۵۰٪ Storage کمتر. قبل از خرید، سازگاری NVR/مانیتور را چک کن."
        )
    }
}

/** JavaScript's Number.toFixed: rounds the exact binary value, unlike String.format. */
internal fun toFixed(value: Double, digits: Int): String =
    BigDecimal(value).setScale(digits, RoundingMode.HALF_UP).toPlainString()

/** JavaScript's number-to-string for the values these labs accept. */
internal fun plainNumber(value: Double): String =
    if (value == Math.rint(value)) value.toLong().toString() else value.toString()

/** The source's capture-phase numeric validation: blank, non-finite, below minimum or fractional fail. */
internal fun labNumber(text: String, min: Double, integer: Boolean = false): Double? {
    val value = text.trim().toDoubleOrNull() ?: return null
    if (!value.isFinite() || value < min || (integer && value != Math.floor(value))) return null
    return value
}

internal fun invalidLabValue(id: String, integer: Boolean = false) = SourceLabResult(
    SourceLabTone.ERROR,
    "✗ مقدار $id نامعتبر است؛ مقدار باید ${if (integer) "عدد صحیح " else ""}و در بازه مجاز باشد.",
)
