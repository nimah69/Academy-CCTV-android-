// Empty navigation anchor for the chapter while its curriculum is being rebuilt.
package ir.cctvacademy.nativeapp.content

object Chapter28T0Pack : NativeContentPack {
    override val id: String = "chapter-28-foundation"

    override val bundle: ContentBundle = ContentBundle(
        schemaVersion = 1,
        sourceHtmlSha256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039",
        chapterGroups = listOf(
            ChapterGroup(
                "group:nav-28",
                "فصل ۲۸ — آمادگی آزمون افتا (تکمیلی)",
                28,
                GroupKind.CHAPTER,
                emptyList(),
                SourceTrace("native:chapter-28-rebuild", null, null),
            ),
        ),
        topics = emptyList(),
        appendices = emptyList(),
        quizzes = emptyList(),
        practices = emptyList(),
        labs = emptyList(),
        scenarios = emptyList(),
        internalReferences = emptyList(),
    )
}
