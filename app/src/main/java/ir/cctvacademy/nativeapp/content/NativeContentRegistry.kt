package ir.cctvacademy.nativeapp.content

interface NativeContentPack {
    val id: String
    val bundle: ContentBundle
}

/**
 * Bulk chapter packs generated offline from source-index.
 * Chapter 1 is split into A–D only for manageable source files; registry merges them.
 * Legacy JSON remains temporary fallback for unmigrated chapters only.
 */
object NativeContentRegistry {
    private val packs: List<NativeContentPack> = listOf(
        ChapterOneNativePackA,
        ChapterOneNativePackB,
        ChapterOneNativePackC,
        ChapterOneNativePackD,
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
