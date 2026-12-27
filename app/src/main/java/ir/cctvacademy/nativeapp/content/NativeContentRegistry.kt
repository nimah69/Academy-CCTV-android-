package ir.cctvacademy.nativeapp.content

interface NativeContentPack {
    val id: String
    val bundle: ContentBundle
}

/**
 * Full native Chapter 1: every topic pack owns complete audited text/blocks/quizzes/practices.
 * No runtime JSON for these IDs. Generated from source-index offline.
 */
object NativeContentRegistry {
    private val packs: List<NativeContentPack> = listOf(
        ChapterOneTopic_t1Pack,
        ChapterOneTopic_t2Pack,
        ChapterOneTopic_t3Pack,
        ChapterOneTopic_t10Pack,
        ChapterOneTopic_t5Pack,
        ChapterOneTopic_t6Pack,
        ChapterOneTopic_t7Pack,
        ChapterOneTopic_t381Pack,
        ChapterOneTopic_t8Pack,
        ChapterOneTopic_t382Pack,
        ChapterOneTopic_t9Pack,
        ChapterOneTopic_t11Pack,
        ChapterOneTopic_t12Pack,
        ChapterOneTopic_t137Pack,
        ChapterOneTopic_t138Pack,
        ChapterOneTopic_t13Pack,
        ChapterOneTopic_t14Pack,
        ChapterOneTopic_t15Pack,
        ChapterOneTopic_t4Pack,
    )

    fun load(): ContentBundle? = merge(packs)

    internal fun merge(packs: List<NativeContentPack>): ContentBundle? {
        if (packs.isEmpty()) return null
        require(packs.all { it.id.isNotBlank() }) { "Native content pack IDs must not be blank" }
        require(packs.map { it.id }.distinct().size == packs.size) { "Duplicate native content pack ID" }
        val first = packs.first().bundle
        require(packs.all { it.bundle.schemaVersion == first.schemaVersion }) { "schema mismatch" }
        require(packs.all { it.bundle.sourceHtmlSha256 == first.sourceHtmlSha256 }) { "source revision mismatch" }
        requireUnique("topic", packs.flatMap { it.bundle.topics }.map { it.id })
        requireUnique("appendix", packs.flatMap { it.bundle.appendices }.map { it.id })
        requireUnique("quiz", packs.flatMap { it.bundle.quizzes }.map { it.id })
        requireUnique("practice", packs.flatMap { it.bundle.practices }.map { it.id })
        requireUnique("lab", packs.flatMap { it.bundle.labs }.map { it.id })
        requireUnique("scenario", packs.flatMap { it.bundle.scenarios }.map { it.id })
        requireUnique("internal reference", packs.flatMap { it.bundle.internalReferences }.map { it.id })
        return packs.drop(1).fold(first) { merged, pack -> ContentBundleMerger.merge(merged, pack.bundle) }
    }

    private fun requireUnique(kind: String, ids: List<String>) {
        require(ids.all { it.isNotBlank() }) { "Native $kind IDs must not be blank" }
        require(ids.distinct().size == ids.size) { "Duplicate native $kind ID across packs" }
    }
}
