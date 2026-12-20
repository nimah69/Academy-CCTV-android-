package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.cctvacademy.nativeapp.domain.*

/** Compose presentation for the 12 source-identified JS-generated labs. No timers or motion are used. */
@Composable
fun GeneratedLabBlock(lab: ir.cctvacademy.nativeapp.content.AcademyLab) {
    val sourceRef = lab.source.sourceRef
    val title = lab.title
    val spec = GeneratedLabEngines.checklists[sourceRef]
    when {
        spec != null -> ChecklistLab(sourceRef, spec, title)
        sourceRef == "#t16 .lab[1]" -> CardLab(sourceRef, title, 7)
        sourceRef == "#t23 .lab[1]" -> CardLab(sourceRef, title, 6)
        sourceRef == "#t315 .lab[1]" -> EolLab(sourceRef, title)
        sourceRef == "#t316 .lab[1]" -> CableTesterLab(sourceRef, title)
        sourceRef == "#t324 .lab[1]" -> TroubleshootingWizardLab(sourceRef, title)
        else -> Text("Renderer بومی این آزمایشگاه هنوز پیاده‌سازی نشده است: $sourceRef")
    }
}

@Composable
private fun LabSurface(title: String, sourceRef: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).semantics { contentDescription = sourceRef }, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(ir.cctvacademy.nativeapp.content.BidiText.display(title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun ChecklistLab(sourceRef: String, spec: ChecklistSpec, title: String) {
    val checked = remember(sourceRef) { mutableStateListOf<Int>() }
    val result = GeneratedLabEngines.evaluateChecklist(sourceRef, checked.toSet())
    LabSurface(title, sourceRef) {
        spec.items.forEachIndexed { index, item ->
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = index in checked, onCheckedChange = { on ->
                    if (on) checked.add(index) else checked.remove(index)
                })
                Text(ir.cctvacademy.nativeapp.content.BidiText.display("${index + 1}. $item"), style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (result != null && (checked.isNotEmpty() || spec.showInitialResult || result.tone == LabResultTone.SUCCESS)) {
            Text("پیشرفت: ${result.percent}٪", style = MaterialTheme.typography.labelMedium)
            Text(ir.cctvacademy.nativeapp.content.BidiText.display(result.message), color = when (result.tone) {
                LabResultTone.SUCCESS -> MaterialTheme.colorScheme.primary
                LabResultTone.WARNING -> MaterialTheme.colorScheme.tertiary
                LabResultTone.DANGER -> MaterialTheme.colorScheme.error
            }, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CardLab(sourceRef: String, title: String, count: Int) {
    var selected by remember(sourceRef) { mutableIntStateOf(-1) }
    val cards = (0 until count).mapNotNull { GeneratedLabEngines.cardAnswer(sourceRef, it) }
    LabSurface(title, sourceRef) {
        cards.forEachIndexed { index, card ->
            OutlinedButton(onClick = { selected = index }, modifier = Modifier.fillMaxWidth()) {
                Text(ir.cctvacademy.nativeapp.content.BidiText.display(card.label))
            }
        }
        cards.getOrNull(selected)?.let { Text(ir.cctvacademy.nativeapp.content.BidiText.display(it.answer), style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun EolLab(sourceRef: String, title: String) {
    var selected by remember(sourceRef) { mutableStateOf<String?>(null) }
    LabSurface(title, sourceRef) {
        GeneratedLabEngines.eolCases.forEach { item ->
            OutlinedButton(onClick = { selected = item.key }, modifier = Modifier.fillMaxWidth()) { Text(ir.cctvacademy.nativeapp.content.BidiText.display(item.label)) }
        }
        selected?.let { key -> GeneratedLabEngines.eolCase(key)?.let { Text(ir.cctvacademy.nativeapp.content.BidiText.display(it.explanation), style = MaterialTheme.typography.bodyMedium) } }
    }
}

@Composable
private fun CableTesterLab(sourceRef: String, title: String) {
    var selected by remember(sourceRef) { mutableStateOf("ok") }
    val item = GeneratedLabEngines.cableTesterCase(selected)
    LabSurface(title, sourceRef) {
        GeneratedLabEngines.cableTesterCases.forEach { test ->
            OutlinedButton(onClick = { selected = test.key }, modifier = Modifier.fillMaxWidth()) { Text(ir.cctvacademy.nativeapp.content.BidiText.display(test.label)) }
        }
        Text("فرستنده → گیرنده", fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            (1..8).forEach { pin ->
                Column {
                    Text(pin.toString(), fontWeight = FontWeight.Bold)
                    Text(item?.transmitToReceiver?.get(pin)?.joinToString("/") ?: "—")
                }
            }
        }
        item?.let { Text(ir.cctvacademy.nativeapp.content.BidiText.display(it.explanation), style = MaterialTheme.typography.bodyMedium) }
        Text("نمایش ثابت؛ توالی چراغ‌ها و انیمیشن HTML عمداً اجرا نمی‌شود.", style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun TroubleshootingWizardLab(sourceRef: String, title: String) {
    var node by remember(sourceRef) { mutableStateOf(GeneratedLabEngines.wizardNode("s")) }
    LabSurface(title, sourceRef) {
        when (val current = node) {
            is WizardNode.Question -> {
                Text(ir.cctvacademy.nativeapp.content.BidiText.display(current.value.prompt), fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { node = GeneratedLabEngines.wizardAnswer(current.value.key, true) }) { Text("بله") }
                    OutlinedButton(onClick = { node = GeneratedLabEngines.wizardAnswer(current.value.key, false) }) { Text("خیر") }
                }
            }
            is WizardNode.Terminal -> {
                Text(ir.cctvacademy.nativeapp.content.BidiText.display(current.value.explanation), fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = { node = GeneratedLabEngines.wizardNode("s") }) { Text("شروع دوباره") }
            }
            null -> Text("وضعیت این مرحله در دسترس نیست.")
        }
    }
}
