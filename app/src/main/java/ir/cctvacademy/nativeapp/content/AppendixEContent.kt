package ir.cctvacademy.nativeapp.content

import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream

data class AppendixEChallenge(
    val id: String, val order: Int, val title: String, val technology: String,
    val category: String, val cause: String, val steps: List<String>, val tip: String
) {
    fun searchableText() = listOf(title, cause, tip, steps.joinToString(" ")).joinToString(" ")
}
data class AppendixEFilter(val key: String, val label: String)
data class AppendixEReference(val href: String, val label: String)
data class AppendixEContent(
    val sourceHtmlSha256: String, val title: String, val introduction: String,
    val technologyFilters: List<AppendixEFilter>, val categories: List<AppendixEFilter>,
    val challenges: List<AppendixEChallenge>, val references: List<AppendixEReference>,
    val defaultCurrentA: Double, val defaultLengthM: Double,
    val defaultSectionMm2: Double, val defaultSupplyV: Double, val resistivity: Double,
    val commonMistakes: List<String>
)
data class DcVoltageDrop(val dropV: Double, val percent: Double, val cameraVoltageV: Double)

object AppendixEReader {
    const val SOURCE_SHA256 = "bf923c89e49b0edad8412596aa71b9e56a638b5238559c19d32abf2ab7fb2039"

    /** Accepts either raw JSON or gzip bytes, independent of the asset filename. */
    fun read(input: InputStream): AppendixEContent = read(PackagedAppendixLoader.readText(input))

    fun read(json: String): AppendixEContent {
        val root = JSONObject(json)
        require(root.optString("source_html_sha256") == SOURCE_SHA256) { "Appendix E source digest mismatch" }
        fun filters(key: String) = root.getJSONArray(key).objects().map {
            AppendixEFilter(it.getString("key"), it.getString("label"))
        }
        val cards = root.getJSONArray("challenges").objects().map { item ->
            AppendixEChallenge(
                id = item.getString("id"), order = item.getInt("order"), title = item.getString("title"),
                technology = item.getString("technology"), category = item.getString("category"),
                cause = item.getString("cause"),
                steps = item.getJSONArray("steps").strings(), tip = item.getString("tip")
            )
        }
        val calculator = root.getJSONObject("calculator")
        return AppendixEContent(
            sourceHtmlSha256 = root.getString("source_html_sha256"),
            title = root.getString("title"), introduction = root.getString("introduction"),
            technologyFilters = filters("technology_filters"), categories = filters("categories"),
            challenges = cards,
            references = root.getJSONArray("references").objects().map { AppendixEReference(it.getString("href"), it.getString("label")) },
            defaultCurrentA = calculator.getDouble("current_a"), defaultLengthM = calculator.getDouble("length_m"),
            defaultSectionMm2 = calculator.getDouble("section_mm2"), defaultSupplyV = calculator.getDouble("supply_v"),
            resistivity = calculator.getDouble("resistivity"),
            commonMistakes = root.getJSONArray("common_mistakes").strings()
        )
    }

    private fun JSONArray.objects() = (0 until length()).mapNotNull { optJSONObject(it) }
    private fun JSONArray.strings() = (0 until length()).map { optString(it) }
}

fun filterAppendixEChallenges(
    challenges: List<AppendixEChallenge>, technology: String = "all",
    category: String = "all", query: String = ""
): List<AppendixEChallenge> {
    val term = query.trim()
    return challenges.filter { item ->
        (technology == "all" || item.technology == "all" || item.technology == technology) &&
            (category == "all" || item.category == category) &&
            (term.isEmpty() || item.searchableText().contains(term, ignoreCase = true))
    }
}

fun calculateDcVoltageDrop(
    currentA: Double, oneWayLengthM: Double, sectionMm2: Double, supplyV: Double,
    resistivity: Double = 0.0175
): DcVoltageDrop? {
    if (!currentA.isFinite() || !oneWayLengthM.isFinite() || !sectionMm2.isFinite() ||
        !supplyV.isFinite() || !resistivity.isFinite()) return null
    if (currentA < 0.0 || oneWayLengthM < 0.0 || sectionMm2 <= 0.0 || supplyV <= 0.0 || resistivity <= 0.0) return null
    val drop = currentA * resistivity * 2.0 * oneWayLengthM / sectionMm2
    return DcVoltageDrop(drop, drop / supplyV * 100.0, supplyV - drop)
}
