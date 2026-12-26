package ir.cctvacademy.nativeapp.ui

import ir.cctvacademy.nativeapp.domain.SectionKind
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ir.cctvacademy.nativeapp.data.AcademyRepository

private val chapterKinds = listOf(SectionKind.WHY, SectionKind.EXAMPLE, SectionKind.BEGINNER, SectionKind.SECURITY, SectionKind.LAB, SectionKind.WARNING)

@Composable
internal fun TopicsScreen(nav: NavHostController, repo: AcademyRepository) {
    val catalog = rememberChapterCatalog(repo)
    val context = LocalContext.current
    val prefs = remember(context) { uiPrefs(context) }
    var table by remember { mutableStateOf(prefs.getBoolean("table", false)) }
    fun showAsTable(value: Boolean) { table = value; prefs.edit().putBoolean("table", value).apply() }
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("topics-list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(if (table) 0.dp else 10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                Text("فصل‌ها · ${catalog.chapters.size} فصل", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                FilterChip(selected = !table, onClick = { showAsTable(false) }, label = { Text("کارت") })
                FilterChip(selected = table, onClick = { showAsTable(true) }, label = { Text("جدول") })
            }
        }
        items(catalog.chapters, key = { it.number }) { chapter ->
            val done = chapter.topicIds.count { it in catalog.visitedIds }
            val total = chapter.topicIds.size
            val open = { nav.navigate("chapter/" + chapter.number) }
            val tone = lightTone(chapterKinds[(chapter.number - 1) % chapterKinds.size])
            val stripe = if (tone == null) Modifier else Modifier.startStripe(tone.accent)
            if (table) {
                Column {
                    HomeCard(onClick = open, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.then(stripe).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(chapter.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text("$done/$total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            } else {
                HomeCard(onClick = open, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().then(stripe).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(chapter.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("$done از $total موضوع بازدید شده", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LinearProgressIndicator(
                            progress = { if (total == 0) 0f else done.toFloat() / total },
                            modifier = Modifier.fillMaxWidth().height(if (tone == null) 3.dp else 5.dp),
                            color = tone?.accent ?: MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }
    }
}
