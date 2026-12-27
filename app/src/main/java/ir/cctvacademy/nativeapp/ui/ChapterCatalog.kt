package ir.cctvacademy.nativeapp.ui

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import ir.cctvacademy.nativeapp.content.GroupKind
import ir.cctvacademy.nativeapp.content.NativeContentRepository
import ir.cctvacademy.nativeapp.content.NativeCourseCatalog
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
    // Supplementary AFTA chapter 28 is not part of the 383-topic audited core catalog yet.
    LaunchedEffect(context) { bundle = NativeContentRepository.load(context) }

    val (chapters, titles) = remember(bundle) {
        val coreRows = NativeCourseCatalog.chapters.map { chapter ->
            ChapterRow(chapter.number, chapter.title, chapter.topicIds)
        }
        val supplementalGroups = bundle?.chapterGroups.orEmpty()
            .filter { it.kind == GroupKind.CHAPTER && it.displayOrder > NativeCourseCatalog.chapterCount }
            .sortedBy { it.displayOrder }
        val extraRows = if (supplementalGroups.isNotEmpty()) {
            supplementalGroups.map { group ->
                ChapterRow(group.displayOrder, group.title, group.topicIds)
            }
        } else {
            // Keep the chapter shell visible if its supplementary content failed to load.
            SeedData.chapters.filter { it.number > NativeCourseCatalog.chapterCount }
                .map { ChapterRow(it.number, it.title, emptyList()) }
        }
        val supplementalTopics = bundle?.topics.orEmpty()
            .filter { NativeCourseCatalog.topic(it.id) == null }
        val titleMap = NativeCourseCatalog.topics.associate { it.id to it.title } +
            supplementalTopics.associate { it.id to it.title }
        (coreRows + extraRows) to titleMap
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
