package ir.cctvacademy.nativeapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.ui.graphics.vector.ImageVector

internal class MainTab(val route: String, val label: String, val icon: ImageVector, private val prefixes: List<String> = emptyList()) {
    fun owns(current: String) = current == route || prefixes.any { current.startsWith(it) }
}

internal val mainTabs = listOf(
    MainTab("home", "خانه", Icons.Default.Home),
    MainTab("topics", "موضوعات", Icons.Default.MenuBook, listOf("chapter/", "topic/")),
    MainTab("practice", "تمرین", Icons.Default.FactCheck, listOf("practice/")),
    MainTab("menu", "منو", Icons.Default.Menu, listOf("labs", "appendix/", "bookmarks", "history"))
)
