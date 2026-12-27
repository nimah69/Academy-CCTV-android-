package ir.cctvacademy.nativeapp.ui

import ir.cctvacademy.nativeapp.domain.SectionKind
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ir.cctvacademy.nativeapp.data.SeedData
import ir.cctvacademy.nativeapp.data.SettingsRepository
import kotlinx.coroutines.launch

@Composable
internal fun MenuScreen(nav: NavHostController, dark: Boolean, setDark: (Boolean) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("menu-list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { MenuRow("آزمایشگاه‌ها", Icons.Default.Science, SectionKind.LAB, Modifier.testTag("menu-labs")) { nav.navigate("labs") } }
        item { MenuRow("تمرین‌ها", Icons.Default.FactCheck, SectionKind.QUIZ, Modifier.testTag("menu-practice")) { nav.navigate("practice") } }
        item { MenuRow("نشان‌ها", Icons.Default.Bookmark, SectionKind.SECURITY) { nav.navigate("bookmarks") } }
        item { MenuRow("تاریخچه", Icons.Default.History, SectionKind.EXTRA) { nav.navigate("history") } }
        item { Text("پیوست‌ها و فرم‌ها", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp)) }
        items(SeedData.appendices, key = { it.id }) { appendix ->
            MenuRow("${appendixDisplayLabel(appendix.id)} — ${appendix.title}", Icons.Default.Description, SectionKind.WHY) { nav.navigate("appendix/" + appendix.id) }
        }
        item { Text("تنظیمات", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp)) }
        item {
            HomeCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("پوسته‌ی تیره", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Switch(checked = dark, onCheckedChange = setDark)
                }
            }
        }
        item { HomeCard(modifier = Modifier.fillMaxWidth()) { TextSizeSetting() } }
        item { HomeCard(modifier = Modifier.fillMaxWidth()) { PictureDeleteSetting() } }
    }
}

@Composable
private fun PictureDeleteSetting() {
    val context = LocalContext.current
    val settings = remember(context) { SettingsRepository(context.applicationContext) }
    val shown by settings.pictureDeleteButton.collectAsState(initial = true)
    val scope = rememberCoroutineScope()
    Row(Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("دکمه‌ی حذف تصویر در درس‌ها", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        Switch(checked = shown, onCheckedChange = { scope.launch { settings.setPictureDeleteButton(it) } })
    }
}

@Composable
private fun MenuRow(label: String, icon: ImageVector, kind: SectionKind, modifier: Modifier = Modifier, onClick: () -> Unit) {
    HomeCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, kind)
            Spacer(Modifier.width(12.dp))
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        }
    }
}
