package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ir.cctvacademy.nativeapp.content.NativeContentRepository
import ir.cctvacademy.nativeapp.content.ContentBundle
import ir.cctvacademy.nativeapp.content.GroupKind
import ir.cctvacademy.nativeapp.data.SeedData
import ir.cctvacademy.nativeapp.domain.lessonNeighbors

/** Lessons with a hand-written screen that are not part of the content fixture. */
private val handWrittenLessons = setOf("t381", "t15", "t383")

/** Previous / index / next keys pinned below every lesson and appendix. */
@Composable
fun LessonNavigationBar(currentId: String, nav: NavHostController) {
    val context = LocalContext.current
    // Start from the cache so the bar is there on the first frame.
    var bundle by remember(context) { mutableStateOf<ContentBundle?>(NativeContentRepository.cachedOrNull()) }
    LaunchedEffect(context) {
        bundle = NativeContentRepository.load(context)
    }
    val content = bundle ?: return
    val loaded = content.topics.map { it.id }.toSet()
    val chapter = content.chapterGroups.firstOrNull { it.kind == GroupKind.CHAPTER && currentId in it.topicIds }?.displayOrder
        ?: SeedData.topics.firstOrNull { it.id == currentId }?.chapter
    val neighbors = lessonNeighbors(currentId, loaded + handWrittenLessons + SeedData.appendices.map { it.id })

    fun open(id: String) {
        val route = if (id.startsWith("ap")) "appendix/$id" else "topic/$id"
        val current = nav.currentBackStackEntry?.destination?.id
        // Replace the current lesson so Back returns to the list, not through every lesson read.
        nav.navigate(route) { current?.let { popUpTo(it) { inclusive = true } } }
    }

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).testTag("lesson-nav"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = { neighbors.previous?.let(::open) },
            enabled = neighbors.previous != null,
            modifier = Modifier.weight(1f).testTag("lesson-previous"),
        ) { Text("→ قبلی") }
        OutlinedButton(
            onClick = {
                val route = chapter?.let { "chapter/$it" } ?: "home"
                if (!nav.popBackStack(route, inclusive = false)) {
                    nav.navigate(route) { launchSingleTop = true }
                }
            },
            modifier = Modifier.weight(1f).testTag("lesson-index"),
        ) { Text("فهرست") }
        OutlinedButton(
            onClick = { neighbors.next?.let(::open) },
            enabled = neighbors.next != null,
            modifier = Modifier.weight(1f).testTag("lesson-next"),
        ) { Text("بعدی ←") }
    }
}
