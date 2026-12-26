package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import ir.cctvacademy.nativeapp.content.AcademyLab
import kotlin.math.*

@Composable
internal fun Chapter19to22Calculator(lab: AcademyLab, poe: Boolean) {
    var a by rememberSaveable(lab.id) { mutableStateOf(if (poe) "16" else "15") }
    var b by rememberSaveable(lab.id) { mutableStateOf(if (poe) "7" else "90") }
    var c by rememberSaveable(lab.id) { mutableStateOf(if (poe) "25" else "2560") }
    var result by rememberSaveable(lab.id) { mutableStateOf("") }
    HtmlLabCard(lab) {
        OutlinedTextField(a, { a = it; result = "" }, label = { Text(if (poe) "تعداد دوربین" else "فاصلهٔ هدف (متر)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(b, { b = it; result = "" }, label = { Text(if (poe) "توان هر دوربین (وات)" else "زاویهٔ افقی HFOV (درجه)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(c, { c = it; result = "" }, label = { Text(if (poe) "حاشیهٔ اطمینان (٪)" else "پیکسل افقی دوربین") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        AcademyButton(onClick = {
            val x = a.toDoubleOrNull(); val y = b.toDoubleOrNull(); val z = c.toDoubleOrNull()
            result = if (x == null || y == null || z == null || !x.isFinite() || !y.isFinite() || !z.isFinite()) "ورودی‌ها معتبر نیستند."
            else if (poe) {
                if (x <= 0 || x != floor(x) || y <= 0 || z !in 0.0..100.0) "تعداد، توان و حاشیه را بررسی کنید."
                else {
                    val total = x*y; val budget = total*(1+z/100)
                    val cls = when { y <= 12.95 -> "IEEE 802.3af"; y <= 25.5 -> "IEEE 802.3at (PoE+)"; y <= 51 -> "IEEE 802.3bt نوع ۳"; y <= 71.3 -> "IEEE 802.3bt نوع ۴"; else -> "خارج از محدودهٔ PoE معمولی" }
                    if (!budget.isFinite()) "ورودی‌ها معتبر نیستند." else "مجموع توان: ${fmt(total)} وات\nBudget PoE پیشنهادی: ${fmt(budget)} وات\nجریان نظری ۱۲ ولت: ${fmt(budget/12)} آمپر\nرده توان (تأیید با دیتاشیت): $cls"
                }
            } else {
                if (x <= 0 || y <= 0 || y >= 180 || z <= 0) "فاصله و پیکسل مثبت و زاویه بین صفر و ۱۸۰ باشد."
                else {
                    val width = 2*x*tan(y*Math.PI/360); val ppm = z/width
                    if (!width.isFinite() || !ppm.isFinite() || width <= 0) "محاسبه معتبر نیست."
                    else {
                        val old = when { ppm >= 250 -> "Identification (شناسایی)"; ppm >= 125 -> "Recognition (تشخیص)"; ppm >= 62.5 -> "Observation (مشاهده)"; ppm >= 25 -> "Detection (آشکارسازی)"; else -> "کمتر از حد Detection" }
                        val current = when { ppm >= 1500 -> "Scrutinize"; ppm >= 500 -> "Validate"; ppm >= 250 -> "Characterize"; ppm >= 125 -> "Perceive"; ppm >= 80 -> "Discern"; ppm >= 40 -> "Outline"; ppm >= 20 -> "Overview"; else -> "کمتر از Overview" }
                        "عرض صحنه: ${fmt(width)} متر\nتراکم: ${round(ppm).toLong()} PPM\nDORI (۲۰۱۴): $old\nIEC 62676-4:2025: $current\nبرآورد هندسی به‌تنهایی کیفیت تصویر را تضمین نمی‌کند."
                    }
                }
            }
        }) { Text("محاسبه") }
        if (result.isNotEmpty()) Text(result)
    }
}
private fun fmt(x: Double): String = (round(x*10)/10).toString()
