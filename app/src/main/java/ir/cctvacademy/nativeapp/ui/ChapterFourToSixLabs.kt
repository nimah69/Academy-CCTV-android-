package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.cctvacademy.nativeapp.content.AcademyLab
import ir.cctvacademy.nativeapp.domain.ChapterFourToSixLabEngines as Engines
import ir.cctvacademy.nativeapp.domain.SourceLabResult

private val vlanChoices = listOf("10" to "VLAN 10", "20" to "VLAN 20", "30" to "VLAN 30")
private val portChoices = listOf("access" to "Access", "trunk" to "Trunk")
private val macDevices = listOf("1" to "دوربین ۱ (پورت ۱)", "2" to "دوربین ۲ (پورت ۲)", "3" to "NVR (پورت ۳)", "4" to "لپ‌تاپ (پورت ۴)")

@Composable
internal fun NumberField(value: String, label: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value, onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
}

@Composable
internal fun Choices(label: String, options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        options.forEach { (value, text) ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .selectable(selected = selected == value, role = Role.RadioButton) { onSelect(value) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = selected == value, onClick = null)
                Spacer(Modifier.width(8.dp))
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** The options of one source <select>, taken from the audited lab record. */
internal fun AcademyLab.choices(htmlId: String): List<Pair<String, String>> =
    controls.firstOrNull { it.htmlId == htmlId }?.options.orEmpty()
        .mapNotNull { option -> option.value?.let { it to option.label } }

@Composable
private fun SingleChoiceLab(lab: AcademyLab, htmlId: String, label: String, initial: String, button: String, evaluate: (String) -> SourceLabResult) {
    var selected by rememberSaveable(lab.id) { mutableStateOf(initial) }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        Choices(label, lab.choices(htmlId), selected) { selected = it; result = null }
        AcademyButton(onClick = { result = evaluate(selected) }) { Text(button) }
        result?.let { LabResultText(it) }
    }
}

@Composable
internal fun UplinkHtmlLab(lab: AcademyLab) {
    var count by rememberSaveable(lab.id) { mutableStateOf("16") }
    var bitrate by rememberSaveable(lab.id) { mutableStateOf("4") }
    var uplink by rememberSaveable(lab.id) { mutableStateOf("1000") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        NumberField(count, "تعداد دوربین") { count = it; result = null }
        NumberField(bitrate, "Bitrate هر دوربین (Mbps)") { bitrate = it; result = null }
        NumberField(uplink, "ظرفیت Uplink (Mbps)") { uplink = it; result = null }
        AcademyButton(onClick = { result = Engines.uplink(count, bitrate, uplink) }) { Text("محاسبه") }
        result?.let { LabResultText(it) }
    }
}

@Composable
internal fun PoeStandardHtmlLab(lab: AcademyLab) {
    var watts by rememberSaveable(lab.id) { mutableStateOf("20") }
    var standard by rememberSaveable(lab.id) { mutableStateOf("at") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        NumberField(watts, "توان دوربین (وات)") { watts = it; result = null }
        Choices("استاندارد سوئیچ", lab.choices("ps-std"), standard) { standard = it; result = null }
        AcademyButton(onClick = { result = Engines.poeStandard(watts, standard) }) { Text("بررسی") }
        result?.let { LabResultText(it) }
    }
}

@Composable
internal fun PoeBudgetHtmlLab(lab: AcademyLab) {
    var count by rememberSaveable(lab.id) { mutableStateOf("8") }
    var watts by rememberSaveable(lab.id) { mutableStateOf("7") }
    var budget by rememberSaveable(lab.id) { mutableStateOf("60") }
    var margin by rememberSaveable(lab.id) { mutableStateOf("20") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        NumberField(count, "تعداد دوربین") { count = it; result = null }
        NumberField(watts, "توان تخصیص‌یافته به هر دوربین از بودجه PSE (وات)") { watts = it; result = null }
        NumberField(budget, "ظرفیت PoE سوئیچ (وات)") { budget = it; result = null }
        NumberField(margin, "حاشیه طراحی انتخابی (درصد)") { margin = it; result = null }
        AcademyButton(onClick = { result = Engines.poeBudget(count, watts, budget, margin) }) { Text("محاسبه") }
        result?.let { LabResultText(it) }
    }
}

@Composable
internal fun VlanAssignmentHtmlLab(lab: AcademyLab) {
    var first by rememberSaveable(lab.id) { mutableStateOf("") }
    var second by rememberSaveable(lab.id) { mutableStateOf("") }
    var user by rememberSaveable(lab.id) { mutableStateOf("") }
    var nvr by rememberSaveable(lab.id) { mutableStateOf("") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        Choices("دوربین ۱", vlanChoices, first) { first = it; result = null }
        Choices("دوربین ۲", vlanChoices, second) { second = it; result = null }
        Choices("کاربر PC", vlanChoices, user) { user = it; result = null }
        Choices("NVR", vlanChoices, nvr) { nvr = it; result = null }
        AcademyButton(onClick = { result = Engines.vlanAssignment(listOf(first, second, user, nvr)) }) { Text("بررسی") }
        result?.let { LabResultText(it) }
    }
}

@Composable
internal fun AclHtmlLab(lab: AcademyLab) =
    SingleChoiceLab(lab, "ac-sel", "ACL فعال است؟", "no", "تست") { Engines.acl(it == "yes") }

@Composable
internal fun PortModeHtmlLab(lab: AcademyLab) {
    var camera by rememberSaveable(lab.id) { mutableStateOf("") }
    var uplink by rememberSaveable(lab.id) { mutableStateOf("") }
    var nvr by rememberSaveable(lab.id) { mutableStateOf("") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        Choices("دوربین به سوئیچ", portChoices, camera) { camera = it; result = null }
        Choices("سوئیچ طبقه ۱ به سوئیچ مرکزی", portChoices, uplink) { uplink = it; result = null }
        Choices("NVR به سوئیچ", portChoices, nvr) { nvr = it; result = null }
        AcademyButton(onClick = { result = Engines.portModes(camera, uplink, nvr) }) { Text("بررسی") }
        result?.let { LabResultText(it) }
    }
}

@Composable
internal fun QosHtmlLab(lab: AcademyLab) =
    SingleChoiceLab(lab, "qs-sel", "وضعیت", "no", "شبیه‌سازی") { Engines.qos(it == "yes") }

@Composable
internal fun RemoteAccessHtmlLab(lab: AcademyLab) =
    SingleChoiceLab(lab, "vpn-sel", "روش دسترسی", "vpn", "تحلیل ریسک") { Engines.remoteAccess(it == "pf") }

@Composable
internal fun MacTableHtmlLab(lab: AcademyLab) {
    var source by rememberSaveable(lab.id) { mutableStateOf("1") }
    var destination by rememberSaveable(lab.id) { mutableStateOf("3") }
    // Learned ports as a digit string, so the table survives scrolling and rotation.
    var learned by rememberSaveable(lab.id) { mutableStateOf("") }
    var output by rememberSaveable(lab.id) { mutableStateOf(Engines.macTableText("آماده.", emptySet())) }
    HtmlLabCard(lab) {
        Choices("مبدأ", macDevices, source) { source = it }
        Choices("مقصد", macDevices, destination) { destination = it }
        AcademyButton(onClick = {
            val (next, text) = Engines.macSend(source.toInt(), destination.toInt(), learned.map { it.digitToInt() }.toSet())
            learned = next.sorted().joinToString("")
            output = text
        }) { Text("ارسال فریم") }
        OutlinedButton(onClick = {
            learned = ""
            output = Engines.macTableText("جدول پاک شد.", emptySet())
        }) { Text("پاک‌کردن جدول") }
        Text(output, style = MaterialTheme.typography.bodyMedium)
    }
}
