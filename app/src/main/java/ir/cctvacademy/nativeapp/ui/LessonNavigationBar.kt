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

/** Previous/next buttons shown at the end of every lesson and appendix, as in the HTML. */
@Composable
fun LessonNavigationBar(currentId: String, nav: NavHostController) {
    val context = LocalContext.current
    // Start from the cache: at the end of a LazyColumn, a footer that is first empty and then grows is
    // scrolled out, disposed and recreated empty again, so the list never becomes idle.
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

    Column(Modifier.fillMaxWidth()) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag("lesson-nav"),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        neighbors.previous?.let { id ->
            OutlinedButton(onClick = { open(id) }, modifier = Modifier.testTag("lesson-previous")) { Text("→ قبلی") }
        } ?: Spacer(Modifier)
        neighbors.next?.let { id ->
            OutlinedButton(onClick = { open(id) }, modifier = Modifier.testTag("lesson-next")) { Text("بعدی ←") }
        } ?: Spacer(Modifier)
    }
    OutlinedButton(
        onClick = {
            val route = chapter?.let { "chapter/$it" } ?: "home"
            if (!nav.popBackStack(route, inclusive = false)) {
                nav.navigate(route) { launchSingleTop = true }
            }
        },
        modifier = Modifier.fillMaxWidth().testTag("lesson-index")
    ) { Text("فهرست") }
    }
}
