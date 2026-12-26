package ir.cctvacademy.nativeapp.ui

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import ir.cctvacademy.nativeapp.content.GroupKind
import ir.cctvacademy.nativeapp.content.NativeContentRepository
import ir.cctvacademy.nativeapp.data.AcademyRepository
import ir.cctvacademy.nativeapp.data.SeedData

internal data class ChapterRow(val number: Int, val title: String, val topicIds: List<String>)

/** Chapters, topic titles and reading progress shared by the home and topics screens. */
internal data class ChapterCatalog(
    val chapters: List<ChapterRow>,
    val titles: Map<String, String>,
    val visitedIds: Set<String>,
    val recentTopicId: String?
) {
    val topicCount get() = chapters.sumOf { it.topicIds.size }
    val firstTopicId get() = chapters.firstNotNullOfOrNull { it.topicIds.firstOrNull() }
}

@Composable
internal fun rememberChapterCatalog(repo: AcademyRepository): ChapterCatalog {
    val context = LocalContext.current
    var bundle by remember(context) { mutableStateOf(NativeContentRepository.cachedOrNull()) }
    LaunchedEffect(context) { bundle = NativeContentRepository.load(context) }

    val (chapters, titles) = remember(bundle) {
        val groups = bundle?.chapterGroups?.filter { it.kind == GroupKind.CHAPTER }.orEmpty()
        val sourceTopics = bundle?.topics.orEmpty()
        val sourceIds = sourceTopics.map { it.id }.toSet()
        val rows = SeedData.chapters.map { chapter ->
            val group = groups.firstOrNull { it.displayOrder == chapter.number }
            // A present source group is authoritative, even when its topic list is empty.
            val ids = group?.topicIds?.filter { it in sourceIds }
                ?: SeedData.topics.filter { it.chapter == chapter.number }.map { it.id }
            ChapterRow(chapter.number, group?.title ?: chapter.title, ids)
        }
        rows to (SeedData.topics.associate { it.id to it.title } + sourceTopics.associate { it.id to it.title })
    }
    var visitedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var recentTopicId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(chapters) {
        val all = chapters.flatMap { it.topicIds }.distinct()
        visitedIds = repo.visitedTopicIds(all)
        recentTopicId = repo.latestVisitedTopic()?.topicId?.takeIf { it in all }
    }
    return ChapterCatalog(chapters, titles, visitedIds, recentTopicId)
}
