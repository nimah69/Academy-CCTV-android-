package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.cctvacademy.nativeapp.content.AcademyGlossaryTerm
import ir.cctvacademy.nativeapp.content.filterAcademyGlossary

/**
 * Native Appendix A glossary: search box, category filter, result counter, term list and empty state.
 * Behavior follows the source: a category selection and a trimmed/lower-cased text query are combined,
 * the counter reads "N اصطلاح", and source order is preserved.
 */
@Composable
fun GlossarySection(
    terms: List<AcademyGlossaryTerm>,
    categories: Map<String, String>,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    val filtered = remember(terms, query, category) { filterAcademyGlossary(terms, query, category) }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().testTag("glossary-search"),
            label = { Text("جستجوی اصطلاح... (فارسی یا انگلیسی)") },
            singleLine = true,
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).testTag("glossary-categories"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(category == null, { category = null }, label = { Text("همه") },
                modifier = Modifier.testTag("glossary-cat-all"))
            categories.forEach { (key, label) ->
                FilterChip(category == key, { category = key }, label = { Text(label) },
                    modifier = Modifier.testTag("glossary-cat-$key"))
            }
        }
        Text(
            "${filtered.size} اصطلاح",
            modifier = Modifier.testTag("glossary-count"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        if (filtered.isEmpty()) {
            Text(
                "نتیجه‌ای پیدا نشد.",
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp).testTag("glossary-empty"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            filtered.forEach { term ->
                key(term.en) { GlossaryTermCard(term, categories[term.category] ?: term.category) }
            }
        }
    }
}

@Composable
private fun GlossaryTermCard(term: AcademyGlossaryTerm, categoryLabel: String) {
    Card(Modifier.fillMaxWidth().testTag("glossary-term-${term.en}")) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(term.en, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
                Text(categoryLabel, style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
            if (term.fa.isNotBlank()) {
                Text(term.fa, style = MaterialTheme.typography.titleSmall)
            }
            Text(term.definition, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
