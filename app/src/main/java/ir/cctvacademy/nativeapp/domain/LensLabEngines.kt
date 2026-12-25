package ir.cctvacademy.nativeapp.domain

import kotlin.math.atan
import kotlin.math.tan

/** Behaviour of the chapter 8 HTML-control labs, transcribed from the scripts in index.html. */
object LensLabEngines {
    /** Horizontal field of view on the 1/2.8" reference sensor (5.6 mm wide). */
    fun focalLength(lensText: String, distanceText: String): SourceLabResult {
        val distance = labNumber(distanceText, 0.000001) ?: return invalidLabValue("fl-dist")
        val lens = lensText.toDouble()
        val fov = 2 * atan(5.6 / (2 * lens))
        val width = distance * 2 * tan(fov / 2)
        val level = when {
            width < distance * 0.3 -> "Identification"
            width < distance * 0.6 -> "Recognition"
            width < distance * 1.2 -> "Observation"
            else -> "Detection"
        }
        return SourceLabResult(
            SourceLabTone.SUCCESS,
            "نتیجه\n" +
                "زاویه دید افقی: ~${toFixed(fov * 180 / Math.PI, 0)}°\n" +
                "عرض FOV در ${plainNumber(distance)} متر: ${toFixed(width, 1)} متر\n" +
                "سطح تخمینی: $level\n" +
                "تخمین بر اساس سنسور 1/2.8\". برای پروژه واقعی، از دیتاشیت سازنده استفاده کن."
        )
    }

    fun fixedOrVarifocal(values: List<String>): SourceLabResult {
        val correct = values.zip(listOf("vari", "fixed", "vari")).count { it.first == it.second }
        return if (correct == 3) SourceLabResult(
            SourceLabTone.SUCCESS,
            "✓ همه درست\nفاصله دقیق معلوم → Fixed. فاصله نامعلوم یا متغیر → Varifocal."
        ) else SourceLabResult(
            SourceLabTone.ERROR,
            "$correct از ۳ درست\nفاصله دقیق معلوم → Fixed (ارزان‌تر). فاصله نامعلوم → Varifocal (قابل تنظیم)."
        )
    }
}
