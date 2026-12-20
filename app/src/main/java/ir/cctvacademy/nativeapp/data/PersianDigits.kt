package ir.cctvacademy.nativeapp.data

/**
 * Persian-digit rendering for numbers the app itself generates ("فصل ۳", "موضوع ۴۰"), matching how the source writes
 * its labels. Source/fixture text is never passed through this: its digits are kept exactly as authored.
 */
fun Int.toPersianDigits(): String = toString().map { if (it in '0'..'9') '\u06F0' + (it - '0') else it }.joinToString("")
