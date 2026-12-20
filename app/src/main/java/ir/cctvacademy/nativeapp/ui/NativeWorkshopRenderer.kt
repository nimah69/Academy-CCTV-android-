package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.cctvacademy.nativeapp.content.AcademyLab
import ir.cctvacademy.nativeapp.content.WorkshopContentParser

/** Instruction-only source workshops are presented as ordered steps, without adding simulated controls. */
@Composable
fun NativeWorkshopRenderer(lab: AcademyLab) {
    val workshop = WorkshopContentParser.parse(lab)
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).semantics { contentDescription = lab.source.sourceRef }) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(ir.cctvacademy.nativeapp.content.BidiText.display(workshop.title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (workshop.description.isNotBlank()) Text(ir.cctvacademy.nativeapp.content.BidiText.display(workshop.description), style = MaterialTheme.typography.bodyMedium)
            workshop.steps.forEachIndexed { index, step ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${index + 1}.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(ir.cctvacademy.nativeapp.content.BidiText.display(step), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                }
            }
            workshop.acceptanceCriteria.forEach { criterion ->
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(ir.cctvacademy.nativeapp.content.BidiText.display(criterion), Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
