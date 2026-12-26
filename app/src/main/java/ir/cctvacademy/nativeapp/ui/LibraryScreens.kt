package ir.cctvacademy.nativeapp.ui

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ir.cctvacademy.nativeapp.data.AcademyRepository

/** Bookmarks, text size and view choices. The file and key names must stay stable to keep saved data. */
internal fun uiPrefs(context: Context): SharedPreferences = context.getSharedPreferences("academy_ui", Context.MODE_PRIVATE)

/** Applies the reader's text size on top of the system font scale. */
@Composable
internal fun ReaderTextScale(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { uiPrefs(context) }
    var scale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1f)) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> scale = prefs.getFloat("font_scale", 1f) }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * scale), content = content)
}

@Composable
internal fun TextSizeSetting() {
    val context = LocalContext.current
    val prefs = remember(context) { uiPrefs(context) }
    var scale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1f)) }
    Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
        Text("اندازه متن: ${(scale * 100).toInt()}٪", style = MaterialTheme.typography.titleSmall)
        Slider(
            value = scale,
            onValueChange = { scale = it },
            onValueChangeFinished = { prefs.edit().putFloat("font_scale", scale).apply() },
            valueRange = 0.85f..1.4f
        )
    }
}

@Composable
internal fun BookmarkButton(topicId: String) {
    val context = LocalContext.current
    val prefs = remember(context) { uiPrefs(context) }
    var bookmarked by remember(topicId) { mutableStateOf(topicId in prefs.getStringSet("bookmarks", emptySet()).orEmpty()) }
    IconButton(onClick = {
        val ids = prefs.getStringSet("bookmarks", emptySet()).orEmpty().toMutableSet()
        if (bookmarked) ids.remove(topicId) else ids.add(topicId)
        prefs.edit().putStringSet("bookmarks", ids).apply()
        bookmarked = !bookmarked
    }) {
        Icon(
            if (bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = if (bookmarked) "حذف نشان" else "نشان‌گذاری",
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

/** The "bookmarks" and "history" lists. */
@Composable
internal fun SavedTopicsScreen(nav: NavHostController, repo: AcademyRepository, history: Boolean) {
    val context = LocalContext.current
    val catalog = rememberChapterCatalog(repo)
    var ids by remember { mutableStateOf<List<String>?>(null) }
    LaunchedEffect(history, catalog.chapters) {
        ids = if (history) {
            catalog.chapters.flatMap { it.topicIds }.distinct()
                .mapNotNull { id -> repo.topicProgress(id)?.takeIf { it.visited }?.let { id to it.updatedAt } }
                .sortedByDescending { it.second }
                .map { it.first }
        } else {
            uiPrefs(context).getStringSet("bookmarks", emptySet()).orEmpty().toList()
        }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text(if (history) "تاریخچه" else "نشان‌ها", style = MaterialTheme.typography.titleLarge) }
        if (ids?.isEmpty() == true) item { Text("موردی برای نمایش نیست.") }
        items(ids.orEmpty()) { id ->
            HomeCard(onClick = { nav.navigate("topic/" + Uri.encode(id)) }, modifier = Modifier.fillMaxWidth()) {
                Text(catalog.titles[id] ?: id, Modifier.padding(14.dp), style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}
