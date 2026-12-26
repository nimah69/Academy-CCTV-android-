package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ir.cctvacademy.nativeapp.data.SeedData

@Composable
internal fun MenuScreen(nav: NavHostController, dark: Boolean, setDark: (Boolean) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("menu-list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { MenuRow("آزمایشگاه‌ها", Icons.Default.Science, Modifier.testTag("menu-labs")) { nav.navigate("labs") } }
        item { MenuRow("تمرین‌ها", Icons.Default.FactCheck) { nav.navigate("practice") { popUpTo("home"); launchSingleTop = true } } }
        item { MenuRow("نشان‌ها", Icons.Default.Bookmark) { nav.navigate("bookmarks") } }
        item { MenuRow("تاریخچه", Icons.Default.History) { nav.navigate("history") } }
        item { Text("پیوست‌ها و فرم‌ها", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp)) }
        items(SeedData.appendices, key = { it.id }) { appendix ->
            MenuRow("${appendixDisplayLabel(appendix.id)} — ${appendix.title}", Icons.Default.Description) { nav.navigate("appendix/" + appendix.id) }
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
    }
}

@Composable
private fun MenuRow(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    HomeCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        }
    }
}
