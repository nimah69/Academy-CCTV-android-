package ir.cctvacademy.nativeapp.content

/**
 * Pure Kotlin merger for already-typed content bundles.
 *
 * This class is deliberately independent of JSON, Android Assets and UI code so
 * NativeContentRegistry can compose Kotlin-owned packs without invoking a parser.
 */
object ContentBundleMerger {
    fun merge(primary: ContentBundle, additional: ContentBundle): ContentBundle {
        require(primary.schemaVersion == additional.schemaVersion) { "Content schema versions differ" }
        require(primary.sourceHtmlSha256 == additional.sourceHtmlSha256) { "Content source revisions differ" }

        val topics = (primary.topics + additional.topics).distinctBy { it.id }
        val topicsById = topics.associateBy { it.id }
        val groupsById = linkedMapOf<String, ChapterGroup>()
        (primary.chapterGroups + additional.chapterGroups).forEach { group ->
            val previous = groupsById[group.id]
            val ids = (previous?.topicIds.orEmpty() + group.topicIds).distinct()
                .sortedWith(compareBy<String> { topicsById[it]?.displayOrder ?: Int.MAX_VALUE })
            groupsById[group.id] = (previous ?: group).copy(topicIds = ids)
        }

        return primary.copy(
            chapterGroups = groupsById.values.sortedBy { it.displayOrder },
            topics = topics,
            appendices = (primary.appendices + additional.appendices).distinctBy { it.id },
            quizzes = (primary.quizzes + additional.quizzes).distinctBy { it.id },
            practices = (primary.practices + additional.practices).distinctBy { it.id },
            labs = (primary.labs + additional.labs).distinctBy { it.id },
            scenarios = (primary.scenarios + additional.scenarios).distinctBy { it.id },
            internalReferences = (primary.internalReferences + additional.internalReferences).distinctBy { it.id },
        )
    }
}
