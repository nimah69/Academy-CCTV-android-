package ir.cctvacademy.nativeapp.domain

import kotlin.math.atan
import kotlin.math.tan

/** Behaviour of the chapter 9 DORI calculator, transcribed from the script in index.html. */
object DoriLabEngine {
    fun calculate(resolutionText: String, distanceText: String, lensText: String, sensorText: String): SourceLabResult {
        val resolution = labNumber(resolutionText, 1.0, integer = true)
            ?: return invalidLabValue("dr-res", integer = true)
        val distance = labNumber(distanceText, 0.000001) ?: return invalidLabValue("dr-dist")
        val focal = lensText.toDouble()
        val sensorWidth = sensorText.toDouble()
        val width = distance * 2 * tan(2 * atan(sensorWidth / (2 * focal)) / 2)
        if (!width.isFinite() || width <= 0) {
            return SourceLabResult(SourceLabTone.ERROR, "✗ با این ورودی‌ها محاسبه معتبر نیست.")
        }
        val density = resolution / width
        val (level, tone) = when {
            density >= 250 -> "Identification — شناسایی" to SourceLabTone.SUCCESS
            density >= 125 -> "Recognition — تشخیص" to SourceLabTone.SUCCESS
            density >= 62.5 -> "Observation — مشاهده" to SourceLabTone.WARNING
            density >= 25 -> "Detection — کشف" to SourceLabTone.WARNING
            else -> "ناکافی — دوربین نزدیک‌تر یا لنز بلندتر لازم است" to SourceLabTone.ERROR
        }
        return SourceLabResult(
            tone,
            "سطح: $level\n" +
                "عرض حسگر انتخاب‌شده: ${toFixed(sensorWidth, 1)} mm\n" +
                "عرض FOV در ${plainNumber(distance)} متر: ${toFixed(width, 2)} متر\n" +
                "چگالی پیکسل: ${toFixed(density, 1)} px/m\n" +
                "آستانه‌ها: Detection=۲۵، Observation=۶۲٫۵، Recognition=۱۲۵، Identification=۲۵۰ px/m. نتیجه تخمینی است."
        )
    }
}
