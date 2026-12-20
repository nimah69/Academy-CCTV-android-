package ir.cctvacademy.nativeapp.domain

import java.util.concurrent.ConcurrentHashMap

data class QuizCounts(val correct: Int, val total: Int)

/**
 * Source behaviour (index.html, cctvAcademyQuizProgress.v1): only an aggregate {correct,total} per topic is stored,
 * never per-question answers, and "already answered" lives in the page session only. The native app keeps exactly that
 * (no per-question persistence, no Room schema change) and adds the missing sanity rule: total can never exceed the
 * number of questions of the topic, and correct can never exceed total.
 */
object QuizProgressPolicy {
    /** Repairs impossible stored values (for example totals inflated by re-answering after a restart). */
    fun sanitize(old: QuizCounts?, questionCount: Int?): QuizCounts? {
        if (old == null) return null
        var total = old.total.coerceAtLeast(0)
        if (questionCount != null && questionCount > 0) total = minOf(total, questionCount)
        return QuizCounts(old.correct.coerceIn(0, total), total)
    }

    /**
     * New stored value after an answer, or null when nothing must change. When the topic's questions are already
     * all counted, further answers (re-entry, restart) are practice only and never alter the stored progress.
     */
    fun afterAnswer(old: QuizCounts?, correct: Boolean, questionCount: Int?): QuizCounts? {
        val base = sanitize(old, questionCount)
        val limit = questionCount?.takeIf { it > 0 }
        if (limit != null && (base?.total ?: 0) >= limit) return base?.takeIf { it != old }
        val next = QuizCounts((base?.correct ?: 0) + if (correct) 1 else 0, (base?.total ?: 0) + 1)
        return next
    }
}

/**
 * In-memory (process lifetime) record of the quizzes answered in this app session, the native counterpart of the
 * `answered` flag inside the source page. Never persisted: a fresh start may answer again, like reloading the source.
 */
object QuizSession {
    private val answers = ConcurrentHashMap<String, Int>()

    /** True only for the first answer of this quiz in the session; later calls are ignored (no double counting). */
    fun tryAnswer(quizId: String, selectedIndex: Int): Boolean = answers.putIfAbsent(quizId, selectedIndex) == null

    fun answerOf(quizId: String): Int? = answers[quizId]

    fun clearForTests() = answers.clear()
}
