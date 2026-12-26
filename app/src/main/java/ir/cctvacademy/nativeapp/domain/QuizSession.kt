package ir.cctvacademy.nativeapp.domain

import ir.cctvacademy.nativeapp.content.AcademyQuiz
import kotlin.random.Random

enum class QuizMode { PRACTICE, EXAM }

const val NO_ANSWER = -1

/**
 * One run through a set of questions. PRACTICE locks and grades each answer when it is checked;
 * EXAM allows changes until the whole run is finished. Nothing here touches saved lesson answers.
 */
data class QuizSession(
    val mode: QuizMode,
    val questionIds: List<String>,
    val answers: List<Int> = List(questionIds.size) { NO_ANSWER },
    val checked: List<Boolean> = List(questionIds.size) { false },
    val index: Int = 0,
    val finished: Boolean = false,
) {
    val size get() = questionIds.size
    val unanswered get() = answers.count { it == NO_ANSWER }
    val isLast get() = index == size - 1

    fun choose(option: Int): QuizSession =
        if (finished || checked[index]) this else copy(answers = answers.toMutableList().also { it[index] = option })

    fun check(): QuizSession =
        if (mode != QuizMode.PRACTICE || answers[index] == NO_ANSWER) this
        else copy(checked = checked.toMutableList().also { it[index] = true })

    fun move(step: Int): QuizSession = copy(index = (index + step).coerceIn(0, size - 1))
    fun finish(): QuizSession = copy(finished = true)

    fun correctCount(quizzes: Map<String, AcademyQuiz>): Int =
        questionIds.indices.count { isCorrect(quizzes[questionIds[it]], answers[it]) }
}

fun isCorrect(quiz: AcademyQuiz?, answer: Int): Boolean = quiz != null && answer in quiz.correctOptionIndexes

/** Picks up to [limit] questions in random order; a null limit takes them all. */
fun newQuizSession(mode: QuizMode, pool: List<String>, limit: Int?, random: Random = Random.Default): QuizSession {
    val shuffled = pool.shuffled(random)
    return QuizSession(mode, if (limit == null) shuffled else shuffled.take(limit))
}
