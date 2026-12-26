package ir.cctvacademy.nativeapp.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import ir.cctvacademy.nativeapp.content.AcademyLab
import ir.cctvacademy.nativeapp.domain.SourceLabResult
import ir.cctvacademy.nativeapp.domain.VideoLabEngines as Engines

/** Three numeric inputs, seeded with the source defaults, and one button. */
@Composable
private fun StorageLab(
    lab: AcademyLab,
    bitrateLabel: String,
    initial: Triple<String, String, String>,
    button: String,
    evaluate: (String, String, String) -> SourceLabResult,
) {
    var count by rememberSaveable(lab.id) { mutableStateOf(initial.first) }
    var bitrate by rememberSaveable(lab.id) { mutableStateOf(initial.second) }
    var days by rememberSaveable(lab.id) { mutableStateOf(initial.third) }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        NumberField(count, "تعداد دوربین") { count = it; result = null }
        NumberField(bitrate, bitrateLabel) { bitrate = it; result = null }
        NumberField(days, "تعداد روز") { days = it; result = null }
        AcademyButton(onClick = { result = evaluate(count, bitrate, days) }) { Text(button) }
        result?.let { LabResultText(it) }
    }
}

@Composable
internal fun BitrateStorageHtmlLab(lab: AcademyLab) =
    StorageLab(lab, "Bitrate هر دوربین (Mbps)", Triple("8", "4", "30"), "محاسبه", Engines::bitrateStorage)

@Composable
internal fun CodecStorageHtmlLab(lab: AcademyLab) =
    StorageLab(lab, "Bitrate H.264 (Mbps)", Triple("16", "4", "30"), "مقایسه", Engines::codecStorage)
