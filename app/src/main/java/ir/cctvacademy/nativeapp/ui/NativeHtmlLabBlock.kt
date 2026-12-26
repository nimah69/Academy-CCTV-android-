package ir.cctvacademy.nativeapp.ui

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import ir.cctvacademy.nativeapp.content.AcademyLab
import ir.cctvacademy.nativeapp.domain.*

/** Native counterparts for the migrated HTML-control labs. */
@Composable
fun NativeHtmlLabBlock(lab: AcademyLab) {
    when (lab.source.sourceRef) {
        "#t309 .lab[1]" -> Chapter19to22Calculator(lab, true)
        "#t322 .lab[1]" -> Chapter19to22Calculator(lab, false)
        "#t224 .lab[1]" -> EnvironmentChoiceLab(lab, false)
        "#t238 .lab[1]" -> EnvironmentChoiceLab(lab, true)
        "#t119 .lab[1]" -> CameraTypeHtmlLab(lab)
        "#t127 .lab[1]" -> ChapterCalculatorLab(lab, "t127")
        "#t130 .lab[1]" -> ChapterCalculatorLab(lab, "t130")
        "#t380 .lab[1]" -> ChapterCalculatorLab(lab, "t380")
        "#t161 .lab[1]" -> ChapterCalculatorLab(lab, "t161")
        "#t175 .lab[1]" -> ChapterCalculatorLab(lab, "t175")
        "#t194 .lab[1]" -> ChapterCalculatorLab(lab, "t194")
        "#t183 .lab[1]" -> ChapterCalculatorLab(lab, "t183")

        "#t5 .lab[1]" -> PrivatePublicHtmlLab(lab)
        "#t7 .lab[1]" -> SameSubnetHtmlLab(lab)
        "#t8 .lab[1]" -> GatewayHtmlLab(lab)
        "#t381 .lab[1]" -> SubnetCalculatorHtmlLab(lab)
        "#t14 .lab[1]" -> PingHtmlLab(lab)
        "#t109 .lab[1]" -> CameraBodyHtmlLab(lab)
        "#t382 .lab[1]" -> RouterHtmlLab(lab)
        "#t33 .lab[1]" -> MtuHtmlLab(lab)
        "#t25 .lab[1]" -> UplinkHtmlLab(lab)
        "#t383 .lab[1]" -> MacTableHtmlLab(lab)
        "#t27 .lab[1]" -> PoeStandardHtmlLab(lab)
        "#t28 .lab[1]" -> PoeBudgetHtmlLab(lab)
        "#t29 .lab[1]" -> VlanAssignmentHtmlLab(lab)
        "#t30 .lab[1]" -> AclHtmlLab(lab)
        "#t31 .lab[1]" -> PortModeHtmlLab(lab)
        "#t32 .lab[1]" -> QosHtmlLab(lab)
        "#t53 .lab[1]" -> RemoteAccessHtmlLab(lab)
        "#t71 .lab[1]" -> BitrateStorageHtmlLab(lab)
        "#t76 .lab[1]" -> CodecStorageHtmlLab(lab)
        "#t80 .lab[1]" -> FocalLengthHtmlLab(lab)
        "#t83 .lab[1]" -> FixedVarifocalHtmlLab(lab)
        "#t114 .lab[1]" -> DoriHtmlLab(lab)
        else -> Text("Renderer بومی این آزمایشگاه HTML هنوز پیاده‌سازی نشده است: ${lab.source.sourceRef}")
    }
}

@Composable
internal fun HtmlLabCard(lab: AcademyLab, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).semantics { contentDescription = lab.source.sourceRef }, colors = labCardColors()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(labHeading(lab.title, lab.controls.isNotEmpty()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

/** The audited lab title is the flattened text of the whole lab; keep only the instruction sentence(s), not the appended control labels. */
internal fun labHeading(title: String, hasControls: Boolean): String {
    val trimmed = title.trim()
    if (!hasControls) return trimmed
    val cut = trimmed.indexOfLast { it == '.' || it == '؟' || it == '?' || it == '!' }
    if (cut < 0 || trimmed.substring(cut + 1).isBlank()) return trimmed
    return trimmed.substring(0, cut + 1).trim()
}


@Composable
private fun PrivatePublicHtmlLab(lab: AcademyLab) {
    var ip by rememberSaveable(lab.id) { mutableStateOf("192.168.1.50") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(ip, { ip = it; result = null }, label = { Text("IP Address") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        AcademyButton(onClick = { result = SourceHtmlLabEngines.classifyPrivatePublicIp(ip) }) { Text("تشخیص") }
        result?.let { LabResultText(it) }
    }
}

@Composable
private fun SameSubnetHtmlLab(lab: AcademyLab) {
    var camera by rememberSaveable(lab.id) { mutableStateOf("192.168.1.50") }
    var nvr by rememberSaveable(lab.id) { mutableStateOf("192.168.1.200") }
    var prefix by rememberSaveable(lab.id) { mutableIntStateOf(24) }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    val prefixes = listOf(16, 24, 25, 26)
    HtmlLabCard(lab) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(camera, { camera = it; result = null }, label = { Text("IP دوربین") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(nvr, { nvr = it; result = null }, label = { Text("IP NVR") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        PrefixSelector(prefix, prefixes) { prefix = it; result = null }
        AcademyButton(onClick = { result = SourceHtmlLabEngines.sameSubnet(camera, nvr, prefix) }) { Text("بررسی") }
        result?.let { LabResultText(it) }
    }
}

@Composable
private fun GatewayHtmlLab(lab: AcademyLab) {
    var first by rememberSaveable(lab.id) { mutableStateOf("192.168.1.50") }
    var second by rememberSaveable(lab.id) { mutableStateOf("192.168.1.200") }
    var prefix by rememberSaveable(lab.id) { mutableIntStateOf(24) }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(first, { first = it; result = null }, label = { Text("IP دستگاه ۱") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(second, { second = it; result = null }, label = { Text("IP دستگاه ۲") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        PrefixSelector(prefix, listOf(24, 25, 16)) { prefix = it; result = null }
        AcademyButton(onClick = { result = SourceHtmlLabEngines.gatewayRequired(first, second, prefix) }) { Text("تحلیل") }
        result?.let { LabResultText(it) }
    }
}

@Composable
private fun PrefixSelector(prefix: Int, options: List<Int>, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text("/$prefix") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { value ->
                DropdownMenuItem(text = { Text("/$value") }, onClick = { onSelect(value); expanded = false })
            }
        }
    }
}

@Composable
private fun SubnetCalculatorHtmlLab(lab: AcademyLab) {
    var ip by rememberSaveable(lab.id) { mutableStateOf("192.168.10.77") }
    var prefix by rememberSaveable(lab.id) { mutableStateOf("26") }
    var result by rememberSaveable(lab.id) { mutableStateOf(SourceHtmlLabEngines.subnetCalculator(ip, prefix)) }
    HtmlLabCard(lab) {
        Text("آدرس IPv4 و طول پیشوند را وارد کن.")
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(ip, { ip = it }, label = { Text("IP Address") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(prefix, { prefix = it }, label = { Text("Prefix (۰ تا ۳۲)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
            AcademyButton(onClick = { result = SourceHtmlLabEngines.subnetCalculator(ip, prefix) }) { Text("محاسبه") }
            Text(result, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun PingHtmlLab(lab: AcademyLab) {
    var ip by rememberSaveable(lab.id) { mutableStateOf("192.168.1.50") }
    var condition by rememberSaveable(lab.id) { mutableStateOf(PingCondition.OK) }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    val labels = mapOf(
        PingCondition.OK to "همه چیز سالم",
        PingCondition.ICMP_BLOCKED to "ICMP در فایروال مسدود",
        PingCondition.VLAN_WRONG to "VLAN اشتباه",
        PingCondition.OFFLINE to "دستگاه خاموش است",
    )
    HtmlLabCard(lab) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(ip, { ip = it; result = null }, label = { Text("IP مقصد") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        var expanded by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(labels.getValue(condition)) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                PingCondition.values().forEach { value ->
                    DropdownMenuItem(text = { Text(labels.getValue(value)) }, onClick = { condition = value; result = null; expanded = false })
                }
            }
        }
        AcademyButton(onClick = { result = SourceHtmlLabEngines.ping(ip, condition) }) { Text("شبیه‌سازی Ping") }
        result?.let { LabResultText(it) }
    }
}

@Composable
private fun CameraBodyHtmlLab(lab: AcademyLab) {
    val labels = listOf("ورودی داخل ساختمان", "محوطه بیرونی با IR قوی", "صندوق فروشگاه")
    val options = listOf("—" to "", "Dome" to "dome", "Bullet" to "bullet", "Turret" to "turret")
    val values = rememberSaveable(lab.id, saver = StringStateListSaver) { mutableStateListOf("", "", "") }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    HtmlLabCard(lab) {
        labels.forEachIndexed { index, label ->
            var expanded by remember { mutableStateOf(false) }
            Text(label, fontWeight = FontWeight.Medium)
            Box {
                OutlinedButton(onClick = { expanded = true }) {
                    Text(options.firstOrNull { it.second == values[index] }?.first ?: "—")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    options.forEach { option ->
                        DropdownMenuItem(text = { Text(option.first) }, onClick = {
                            values[index] = option.second
                            result = null
                            expanded = false
                        })
                    }
                }
            }
        }
        AcademyButton(onClick = { result = SourceHtmlLabEngines.cameraBodyPicker(values[0], values[1], values[2]) }) { Text("بررسی") }
        result?.let { LabResultText(it) }
    }
}

@Composable
private fun RouterHtmlLab(lab: AcademyLab) {
    var source by rememberSaveable(lab.id) { mutableStateOf("192.168.1.20") }
    var prefix by rememberSaveable(lab.id) { mutableStateOf("24") }
    var destination by rememberSaveable(lab.id) { mutableStateOf("192.168.2.10") }
    var result by rememberSaveable(lab.id) { mutableStateOf(SourceHtmlLabEngines.routerRoute(source, prefix, destination)) }
    HtmlLabCard(lab) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(source, { source = it }, label = { Text("IP مبدأ") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(prefix, { prefix = it }, label = { Text("Prefix") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(destination, { destination = it }, label = { Text("IP مقصد") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        AcademyButton(onClick = { result = SourceHtmlLabEngines.routerRoute(source, prefix, destination) }) { Text("بررسی") }
        LabResultText(result)
    }
}

@Composable
private fun MtuHtmlLab(lab: AcademyLab) {
    var size by rememberSaveable(lab.id) { mutableStateOf("1600") }
    var mtu by rememberSaveable(lab.id) { mutableIntStateOf(1500) }
    var result by rememberSaveable(lab.id) { mutableStateOf<SourceLabResult?>(null) }
    val options = listOf(1500 to "1500 (Ethernet استاندارد)", 1400 to "1400 (VPN)", 1492 to "1492 (PPPoE)", 9000 to "9000 (Jumbo Frame)")
    HtmlLabCard(lab) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(size, { size = it; result = null }, label = { Text("اندازه بسته (بایت)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        var expanded by remember { mutableStateOf(false) }
        Text("MTU لینک (بایت)", fontWeight = FontWeight.Medium)
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(options.first { it.first == mtu }.second) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (value, label) ->
                    DropdownMenuItem(text = { Text(label) }, onClick = { mtu = value; result = null; expanded = false })
                }
            }
        }
        AcademyButton(onClick = { result = SourceHtmlLabEngines.mtuCheck(size, mtu) }) { Text("بررسی") }
        result?.let { LabResultText(it) }
    }
}

@Composable
internal fun LabResultText(result: SourceLabResult) {
    Text(
        result.text,
        color = when (result.tone) {
            SourceLabTone.SUCCESS -> MaterialTheme.colorScheme.primary
            SourceLabTone.WARNING -> MaterialTheme.colorScheme.tertiary
            SourceLabTone.ERROR -> MaterialTheme.colorScheme.error
        },
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** Choice exercises copied from the source HTML (HVAC and enclosure ratings). */
@Composable
private fun EnvironmentChoiceLab(lab: AcademyLab, enclosure: Boolean) {
    val labels = if (enclosure) listOf("اتاق اداری داخلی", "محوطه بیرونی با باران", "ورودی مدرسه (خطر تخریب)")
        else listOf("اتاق اداری با ۲ کارمند", "اتاق سرور با ۱۰ تجهیز فعال", "دیتاسنتر با ۱۰۰ سرور")
    val options = if (enclosure) listOf(listOf("IP20 / IK08", "IP66 / IK10"),
        listOf("IP20 / IK08", "IP66 / IK10"), listOf("IP20 / IK08", "IP66 / IK10"))
        else listOf(listOf("HVAC", "CRAC"), listOf("HVAC", "CRAC"), listOf("HVAC", "CRAH"))
    val expected = if (enclosure) listOf(0, 1, 1) else listOf(0, 1, 1)
    val values = rememberSaveable(lab.id, saver = StringStateListSaver) { mutableStateListOf("", "", "") }
    var score by rememberSaveable(lab.id) { mutableIntStateOf(-1) }
    HtmlLabCard(lab) {
        Text(if (enclosure) "ابتدا نوع مواجهه، دما، خوردگی و خطر ضربه را مشخص کن؛ گزینه‌های IP/IK زیر فقط نمونه آموزشی‌اند و نسخه ثابت طراحی نیستند."
            else "برای هر سناریو، سیستم سرمایش مناسب انتخاب کن.")
        labels.forEachIndexed { index, label ->
            var expanded by remember { mutableStateOf(false) }
            Text(label, fontWeight = FontWeight.Medium)
            Box {
                OutlinedButton(onClick = { expanded = true }) { Text(values[index].ifEmpty { "—" }) }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    (listOf("—") + options[index]).forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            values[index] = if (option == "—") "" else option
                            score = -1
                            expanded = false
                        })
                    }
                }
            }
        }
        AcademyButton(onClick = { score = labels.indices.count { values[it] == options[it][expected[it]] } }) { Text("بررسی") }
        if (score >= 0) {
            Text(if (score == 3) "✓ همه درست" else "$score از ۳ درست",
                color = if (score == 3) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            Text(if (enclosure) {
                if (score == 3) "اتاق اداری → IP20/IK08 · بیرون → IP66/IK10 · مدرسه → IP66/IK10 (خطر تخریب)."
                else "داخل → IP20/IK08 کافی. بیرون و محیط پرخطر → IP66/IK10."
            } else {
                if (score == 3) "اتاق اداری → HVAC · اتاق سرور → CRAC · دیتاسنتر بزرگ → CRAH."
                else "اتاق اداری → HVAC · اتاق سرور → CRAC (کمپرسور) · دیتاسنتر بزرگ → CRAH (آب سرد)."
            })
        }
    }
}
