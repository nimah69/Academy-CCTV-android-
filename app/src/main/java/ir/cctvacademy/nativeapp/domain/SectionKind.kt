package ir.cctvacademy.nativeapp.domain

import ir.cctvacademy.nativeapp.content.CalloutStyle

/** What a part of the app or a lesson box is about; the light theme gives each its own colour. */
enum class SectionKind { WHY, WARNING, EXAMPLE, BEGINNER, SECURITY, EXTRA, SOURCE, QUIZ, LAB }

/** Most source boxes share one style, so the box label decides when the style does not. */
fun sectionKind(style: CalloutStyle?, label: String?): SectionKind {
    val name = label.orEmpty().trim()
    fun starts(vararg prefixes: String) = prefixes.any { name.startsWith(it) }
    return when {
        starts("متن کامل PDF", "متن منبع") -> SectionKind.SOURCE
        starts("چرا مهم") -> SectionKind.WHY
        starts("تکمیل", "نکته", "ارتباط") -> SectionKind.EXTRA
        style == CalloutStyle.TRAP || style == CalloutStyle.ALERT || starts("دام") -> SectionKind.WARNING
        starts("آزمایشگاه") -> SectionKind.LAB
        starts("آزمون", "تمرین") -> SectionKind.QUIZ
        style == CalloutStyle.EXAMPLE || starts("مثال", "سناریوی آموزشی", "کارگاه", "جدول") -> SectionKind.EXAMPLE
        starts("آموزش برای مبتدی", "واژه", "پیش‌نیاز") -> SectionKind.BEGINNER
        style == CalloutStyle.SECTION || starts("تحلیل امنیتی", "سناریوی تخصصی") -> SectionKind.SECURITY
        style == CalloutStyle.TIP || style == CalloutStyle.NOTE || starts("تکمیل", "نکته", "ارتباط") -> SectionKind.EXTRA
        else -> SectionKind.SOURCE
    }
}
