package ir.cctvacademy.nativeapp.data
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Entity(tableName = "topic_progress")
data class TopicProgress(@PrimaryKey val topicId: String, val visited: Boolean, val updatedAt: Long)
@Entity(tableName = "quiz_progress")
data class QuizProgress(@PrimaryKey val topicId: String, val correct: Int, val total: Int)
@Entity(tableName = "quiz_answer_progress")
data class QuizAnswerProgress(@PrimaryKey val quizId: String, val topicId: String, val correct: Boolean, val answeredAt: Long)

@Entity(tableName = "practice_progress")
data class PracticeProgress(@PrimaryKey val practiceId: String, val answered: Boolean, val correct: Boolean?) : java.io.Serializable

@Dao
interface AcademyDao {
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putTopic(item: TopicProgress)
 @Query("SELECT * FROM topic_progress WHERE topicId = :id") suspend fun topic(id: String): TopicProgress?
 @Query("SELECT topicId FROM topic_progress WHERE visited = 1 AND topicId IN (:ids)") suspend fun visitedTopicIds(ids: List<String>): List<String>
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putQuiz(item: QuizProgress)
 @Query("SELECT * FROM quiz_progress WHERE topicId = :id") suspend fun quiz(id: String): QuizProgress?
 @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertQuizAnswer(item: QuizAnswerProgress): Long
 @Query("SELECT * FROM quiz_answer_progress WHERE correct = 0 ORDER BY answeredAt DESC") suspend fun wrongQuizAnswers(): List<QuizAnswerProgress>
 @Query("SELECT * FROM quiz_answer_progress WHERE quizId = :id") suspend fun quizAnswer(id: String): QuizAnswerProgress?
 @Query("SELECT * FROM quiz_answer_progress WHERE quizId IN (:ids)") suspend fun quizAnswers(ids: List<String>): List<QuizAnswerProgress>
 @Query("UPDATE quiz_progress SET correct = correct + :correctDelta, total = total + 1 WHERE topicId = :topicId") suspend fun incrementQuizSummary(topicId: String, correctDelta: Int)
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putPractice(item: PracticeProgress)
 @Query("DELETE FROM practice_progress WHERE practiceId = :id") suspend fun resetPractice(id: String)
 @Query("DELETE FROM practice_progress WHERE practiceId IN (:ids)") suspend fun resetPractices(ids: List<String>)
 @Query("SELECT * FROM practice_progress WHERE practiceId = :id") suspend fun practice(id: String): PracticeProgress?
 @Query("SELECT * FROM practice_progress WHERE practiceId IN (:ids)") suspend fun practices(ids: List<String>): List<PracticeProgress>
 @Query("SELECT COUNT(*) FROM topic_progress WHERE visited = 1") suspend fun visitedCount(): Int
 @Query("SELECT * FROM topic_progress WHERE visited = 1 ORDER BY updatedAt DESC LIMIT 1") suspend fun latestVisitedTopic(): TopicProgress?
 @Transaction
 suspend fun recordQuizAnswerOnce(item: QuizAnswerProgress): Boolean {
  val inserted = insertQuizAnswer(item)
  if (inserted == -1L) return false
  val summary = quiz(item.topicId)
  if (summary == null) putQuiz(QuizProgress(item.topicId, if (item.correct) 1 else 0, 1))
  else incrementQuizSummary(item.topicId, if (item.correct) 1 else 0)
  return true
 }
}
@Database(entities = [TopicProgress::class, QuizProgress::class, QuizAnswerProgress::class, PracticeProgress::class], version = 3, exportSchema = false)
abstract class AcademyDatabase : RoomDatabase() {
    abstract fun academyDao(): AcademyDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Older prototype builds stored only "answered"; NULL preserves the unknown result.
                db.execSQL("ALTER TABLE practice_progress ADD COLUMN correct INTEGER")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS quiz_answer_progress (quizId TEXT NOT NULL, topicId TEXT NOT NULL, correct INTEGER NOT NULL, answeredAt INTEGER NOT NULL, PRIMARY KEY(quizId))")
            }
        }
    }
}

class AcademyRepository(private val dao: AcademyDao) {
 suspend fun markVisited(id: String) = dao.putTopic(TopicProgress(id, true, System.currentTimeMillis()))
 suspend fun recordQuiz(id: String, correct: Boolean) {
  val old = dao.quiz(id)
  dao.putQuiz(QuizProgress(id, (old?.correct ?: 0) + if (correct) 1 else 0, (old?.total ?: 0) + 1))
 }
 suspend fun quizProgress(id: String): QuizProgress? = dao.quiz(id)
 suspend fun wrongQuizIds(): Set<String> = dao.wrongQuizAnswers().map { it.quizId }.toSet()
 suspend fun quizAnswer(id: String): QuizAnswerProgress? = dao.quizAnswer(id)
 suspend fun quizAnswers(ids: List<String>): Map<String, QuizAnswerProgress> =
  if (ids.isEmpty()) emptyMap() else dao.quizAnswers(ids).associateBy { it.quizId }
 suspend fun recordQuizAnswer(id: String, topicId: String, correct: Boolean): Boolean = dao.recordQuizAnswerOnce(QuizAnswerProgress(id, topicId, correct, System.currentTimeMillis()))
 suspend fun markPracticeAnswered(id: String, correct: Boolean) {
  dao.putPractice(PracticeProgress(id, true, correct))
 }
 suspend fun resetPractice(id: String) = dao.resetPractice(id)
 suspend fun resetPractices(ids: List<String>) { if (ids.isNotEmpty()) dao.resetPractices(ids) }
 suspend fun practiceProgress(id: String): PracticeProgress? = dao.practice(id)
 suspend fun practiceProgresses(ids: List<String>): Map<String, PracticeProgress> =
  if (ids.isEmpty()) emptyMap() else dao.practices(ids).associateBy { it.practiceId }
 suspend fun visitedCount(): Int = dao.visitedCount()
 suspend fun topicProgress(id: String): TopicProgress? = dao.topic(id)
 suspend fun visitedTopicIds(ids: List<String>): Set<String> = if (ids.isEmpty()) emptySet() else dao.visitedTopicIds(ids).toSet()
 suspend fun latestVisitedTopic(): TopicProgress? = dao.latestVisitedTopic()
}