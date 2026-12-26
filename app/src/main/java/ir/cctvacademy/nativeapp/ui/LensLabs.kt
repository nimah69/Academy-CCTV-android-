package ir.cctvacademy.nativeapp.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import ir.cctvacademy.nativeapp.content.AcademyLab
import ir.cctvacademy.nativeapp.domain.SourceLabResult
import ir.cctvacademy.nativeapp.domain.LensLabEngines as Engines

private val lensTypes = listOf("fixed" to "Fixed", "vari" to "Varifocal")

@Composable
internal fun FocalLengthHtmlLab(lab: AcademyLab) {
    var lens by rememberSaveable(lab.id) { mutableStateOf("4") }
    var distance by rememberSaveable(lab.id) { mutableStateOf("10") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        Choices("فاصله کانونی (mm)", lab.choices("fl-lens"), lens) { lens = it; result = null }
        NumberField(distance, "فاصله تا هدف (متر)") { distance = it; result = null }
        AcademyButton(onClick = { result = Engines.focalLength(lens, distance) }) { Text("محاسبه") }
        result?.let { LabResultText(it) }
    }
}

@Composable
internal fun FixedVarifocalHtmlLab(lab: AcademyLab) {
    var warehouse by rememberSaveable(lab.id) { mutableStateOf("") }
    var entrance by rememberSaveable(lab.id) { mutableStateOf("") }
    var project by rememberSaveable(lab.id) { mutableStateOf("") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        Choices("سناریو ۱: نصب در انبار، فاصله دقیق معلوم نیست", lensTypes, warehouse) { warehouse = it; result = null }
        Choices("سناریو ۲: نصب در ورودی، فاصله دقیق ۵ متر", lensTypes, entrance) { entrance = it; result = null }
        Choices("سناریو ۳: پروژه بزرگ ۵۰ دوربین، فاصله‌ها متفاوت", lensTypes, project) { project = it; result = null }
        AcademyButton(onClick = { result = Engines.fixedOrVarifocal(listOf(warehouse, entrance, project)) }) { Text("بررسی") }
        result?.let { LabResultText(it) }
    }
}
