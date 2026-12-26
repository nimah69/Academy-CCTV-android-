package ir.cctvacademy.nativeapp.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import ir.cctvacademy.nativeapp.content.AcademyLab
import ir.cctvacademy.nativeapp.domain.*

@Composable
internal fun CameraTypeHtmlLab(lab: AcademyLab) {
    var a by rememberSaveable(lab.id) { mutableStateOf("") }
    var b by rememberSaveable(lab.id) { mutableStateOf("") }
    var c by rememberSaveable(lab.id) { mutableStateOf("") }
    var result by remember(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        Choices("ورودی ساختمان (هدف: شناسایی چهره)", lab.choices("pt1"), a) { a = it; result = null }
        Choices("پارکینگ (هدف: پوشش کامل، روز و شب)", lab.choices("pt2"), b) { b = it; result = null }
        Choices("محوطه وسیع (هدف: پایش کلی)", lab.choices("pt3"), c) { c = it; result = null }
        AcademyButton(onClick = { result = CameraTypeLabEngine.evaluate(listOf(a,b,c)) }) { Text("بررسی") }
        result?.let { LabResultText(it) }
    }
}
