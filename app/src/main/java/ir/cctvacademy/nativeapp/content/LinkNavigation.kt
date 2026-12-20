package ir.cctvacademy.nativeapp.content

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Bridges source anchors (`href="#t18"`) to the app's NavHost. The renderer only knows this tiny interface,
 * so every chapter that is migrated later gets working links without further renderer changes.
 */
class InternalLinkNavigator(
    val index: SourceNavigationIndex,
    private val navigate: (route: String) -> Unit,
) {
    fun resolve(href: String): LinkTarget = InternalLinks.resolve(href, index)

    /** Returns true when the link led to a destination; invalid targets are ignored (never a crash). */
    fun open(href: String): Boolean {
        val route = resolve(href).route ?: return false
        navigate(route)
        return true
    }
}

val LocalInternalLinkNavigator = staticCompositionLocalOf<InternalLinkNavigator?> { null }
