package ir.cctvacademy.nativeapp.ui

import ir.cctvacademy.nativeapp.domain.SectionKind
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ir.cctvacademy.nativeapp.data.AcademyRepository
import ir.cctvacademy.nativeapp.data.SettingsRepository
import kotlinx.coroutines.launch

private class Shortcut(val id: String, val label: String, val route: String, val icon: ImageVector, val kind: SectionKind)

private val allShortcuts = listOf(
    Shortcut("ports", "پورت‌ها", "appendix/apB", Icons.Default.Lan, SectionKind.LAB),
    Shortcut("calculators", "محاسبه‌گرها", "labs", Icons.Default.Calculate, SectionKind.EXTRA),
    Shortcut("challenges", "چالش‌ها", "appendix/apE", Icons.Default.Build, SectionKind.SECURITY),
    Shortcut("glossary", "واژه‌نامه", "appendix/apA", Icons.Default.MenuBook, SectionKind.BEGINNER),
    Shortcut("quickref", "مرجع میدانی", "appendix/apD", Icons.Default.Bolt, SectionKind.WARNING),
    Shortcut("forms", "فرم و چک‌لیست", "appendix/apC", Icons.Default.Checklist, SectionKind.EXAMPLE),
    Shortcut("interview", "سؤال مصاحبه", "appendix/apH", Icons.Default.QuestionAnswer, SectionKind.WHY),
    Shortcut("practice", "تمرین‌ها", "practice", Icons.Default.FactCheck, SectionKind.QUIZ)
)
private val defaultShortcuts = setOf("ports", "calculators", "challenges", "glossary")

private val quickSearches = listOf("Ping" to "Ping", "PoE" to "PoE", "پورت‌ها" to "پورت", "Subnet" to "Subnet")

@Composable
internal fun HomeScreen(nav: NavHostController, repo: AcademyRepository, settings: SettingsRepository) {
    val catalog = rememberChapterCatalog(repo)
    val saved by settings.homeShortcuts.collectAsState(initial = null)
    val chosen = saved ?: defaultShortcuts
    val scope = rememberCoroutineScope()
    var editing by rememberSaveable { mutableStateOf(false) }
    fun search(query: String) = nav.navigate("search?q=" + Uri.encode(query)) { launchSingleTop = true }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("home-list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeCard(onClick = { search("") }, modifier = Modifier.fillMaxWidth().testTag("home-search")) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text("سؤال فنی‌ات چیست؟", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                quickSearches.forEach { (label, query) ->
                    AssistChip(onClick = { search(query) }, label = { Text(label) }, modifier = Modifier.testTag("chip-$query"))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
                PathCard("مسیر تازه‌کار", "از مبانی، قدم‌به‌قدم", Icons.Default.School, SectionKind.EXAMPLE, Modifier.weight(1f).fillMaxHeight()) {
                    nav.navigate("topics") { popUpTo("home"); launchSingleTop = true }
                }
                PathCard("مسیر باتجربه", "عیب‌یابی و مرجع سریع", Icons.Default.Build, SectionKind.SECURITY, Modifier.weight(1f).fillMaxHeight()) { search("") }
            }
        }
        item {
            val recent = catalog.recentTopicId
            val target = recent ?: catalog.firstTopicId
            HomeCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (recent == null) "شروع یادگیری" else "ادامه یادگیری", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            target?.let { catalog.titles[it] } ?: "",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        AcademyButton(onClick = { target?.let { nav.navigate("topic/" + Uri.encode(it)) } }, enabled = target != null) {
                            Text(if (recent == null) "شروع" else "ادامه")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { if (catalog.topicCount == 0) 0f else catalog.visitedIds.size.toFloat() / catalog.topicCount },
                        modifier = Modifier.fillMaxWidth().height(4.dp),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        "${catalog.visitedIds.size} از ${catalog.topicCount} موضوع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("میان‌برها", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = { editing = true }) { Text("ویرایش") }
            }
        }
        items(allShortcuts.filter { it.id in chosen }.chunked(2).size) { index ->
            val row = allShortcuts.filter { it.id in chosen }.chunked(2)[index]
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { shortcut ->
                    HomeCard(onClick = { nav.navigate(shortcut.route) }, modifier = Modifier.weight(1f).testTag("shortcut-" + shortcut.id)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(shortcut.icon, shortcut.kind)
                            Spacer(Modifier.width(10.dp))
                            Text(shortcut.label, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }

    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("ویرایش میان‌برها") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    allShortcuts.forEach { shortcut ->
                        val on = shortcut.id in chosen
                        val toggle = { scope.launch { settings.setHomeShortcuts(if (on) chosen - shortcut.id else chosen + shortcut.id) }; Unit }
                        Row(
                            Modifier.fillMaxWidth().clickable(role = Role.Checkbox) { toggle() }.padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = on, onCheckedChange = { toggle() })
                            Text(shortcut.label)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { editing = false }) { Text("تمام") } }
        )
    }
}

@Composable
private fun PathCard(title: String, subtitle: String, icon: ImageVector, kind: SectionKind, modifier: Modifier, onClick: () -> Unit) {
    HomeCard(onClick = onClick, modifier = modifier) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            IconBadge(icon, kind)
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Flat card with a thin border, the only card style of the new design. */
@Composable
internal fun HomeCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Surface(
        modifier = if (onClick == null) modifier else modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content
    )
}
