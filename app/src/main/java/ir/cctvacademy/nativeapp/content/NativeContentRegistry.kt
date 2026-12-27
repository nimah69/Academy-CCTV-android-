package ir.cctvacademy.nativeapp.content

/**
 * A compile-time, Kotlin-owned content pack.
 *
 * Packs must contain typed content only. They must not open Assets, read JSON/HTML,
 * access the network, or depend on Android Context.
 */
interface NativeContentPack {
    val id: String
    val bundle: ContentBundle
}

/**
 * Single entry point for content migrated into Kotlin.
 *
 * The registry contains reviewed Kotlin-owned packs. The repository merges these
 * ahead of the legacy bundle so unmigrated lessons remain visible while migrated
 * lessons are served from native data.
 */
object NativeContentRegistry {
    /**
     * Add reviewed Kotlin packs here in deterministic order as chapters/appendices migrate.
     * Do not add JSON-backed adapters or generated wrappers around legacy fixtures.
     */
    private val packs: List<NativeContentPack> = listOf(
        ChapterOneLessonOnePack,
        ChapterOneLessonTwoPack,
        ChapterOneLessonThreePack,
        ChapterOneTopicT10Pack,
        ChapterOneTopicT5Pack,
    )

    fun load(): ContentBundle? = merge(packs)

    internal fun merge(packs: List<NativeContentPack>): ContentBundle? {
        if (packs.isEmpty()) return null

        require(packs.all { it.id.isNotBlank() }) { "Native content pack IDs must not be blank" }
        require(packs.map { it.id }.distinct().size == packs.size) {
            "Duplicate native content pack ID"
        }

        val first = packs.first().bundle
        require(packs.all { it.bundle.schemaVersion == first.schemaVersion }) {
            "Native content packs use different schema versions"
        }
        require(packs.all { it.bundle.sourceHtmlSha256 == first.sourceHtmlSha256 }) {
            "Native content packs refer to different audited source revisions"
        }

        requireUnique("topic", packs.flatMap { it.bundle.topics }.map { it.id })
        requireUnique("appendix", packs.flatMap { it.bundle.appendices }.map { it.id })
        requireUnique("quiz", packs.flatMap { it.bundle.quizzes }.map { it.id })
        requireUnique("practice", packs.flatMap { it.bundle.practices }.map { it.id })
        requireUnique("lab", packs.flatMap { it.bundle.labs }.map { it.id })
        requireUnique("scenario", packs.flatMap { it.bundle.scenarios }.map { it.id })
        requireUnique("internal reference", packs.flatMap { it.bundle.internalReferences }.map { it.id })

        return packs.drop(1).fold(first) { merged, pack ->
            ContentBundleMerger.merge(merged, pack.bundle)
        }
    }

    private fun requireUnique(kind: String, ids: List<String>) {
        require(ids.all { it.isNotBlank() }) { "Native $kind IDs must not be blank" }
        require(ids.distinct().size == ids.size) { "Duplicate native $kind ID across packs" }
    }
}
