package ir.cctvacademy.nativeapp.domain

/** Practice list filters. Category is the source practice bank; 0 means every category or level. */
data class PracticeFilter(
    val bank: Int = 0,
    val level: Int = 0,
    val type: String = "all",
    val status: String = "all",
)

/** [keepVisible] holds cards answered on screen, so their explanation does not vanish under "pending". */
fun filterPractices(
    items: List<PracticeItem>,
    filter: PracticeFilter,
    answeredIds: Set<String>,
    keepVisible: Set<String> = emptySet(),
): List<PracticeItem> = items.filter {
    (filter.bank == 0 || it.bankNumber == filter.bank) &&
        (filter.level == 0 || it.level == filter.level) &&
        (filter.type == "all" || it.type == filter.type) &&
        when (filter.status) {
            "done" -> it.id in answeredIds
            "pending" -> it.id !in answeredIds || it.id in keepVisible
            else -> true
        }
}
