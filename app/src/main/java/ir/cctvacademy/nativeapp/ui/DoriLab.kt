package ir.cctvacademy.nativeapp.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import ir.cctvacademy.nativeapp.content.AcademyLab
import ir.cctvacademy.nativeapp.domain.DoriLabEngine
import ir.cctvacademy.nativeapp.domain.SourceLabResult

/** The sensor selector sits outside the source lab element and is moved into it by script. */
private val sensorWidths = listOf(
    "4.8" to "۱/۳ اینچ — عرض مرجع ۴٫۸mm",
    "5.6" to "۱/۲٫۸ اینچ — عرض مرجع ۵٫۶mm",
    "5.3" to "۱/۲٫۷ اینچ — عرض مرجع ۵٫۳mm",
    "7.2" to "۱/۱٫۸ اینچ — عرض مرجع ۷٫۲mm",
    "13.2" to "۱ اینچ — عرض مرجع ۱۳٫۲mm",
)

@Composable
internal fun DoriHtmlLab(lab: AcademyLab) {
    var resolution by rememberSaveable(lab.id) { mutableStateOf("1920") }
    var distance by rememberSaveable(lab.id) { mutableStateOf("10") }
    var lens by rememberSaveable(lab.id) { mutableStateOf("4") }
    var sensor by rememberSaveable(lab.id) { mutableStateOf("5.6") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        NumberField(resolution, "رزولوشن افقی (پیکسل)") { resolution = it; result = null }
        NumberField(distance, "فاصله (متر)") { distance = it; result = null }
        Choices("فاصله کانونی لنز (mm)", lab.choices("dr-lens"), lens) { lens = it; result = null }
        Choices("اندازه حسگر", sensorWidths, sensor) { sensor = it; result = null }
        AcademyButton(onClick = { result = DoriLabEngine.calculate(resolution, distance, lens, sensor) }) { Text("محاسبه") }
        result?.let { LabResultText(it) }
    }
}
