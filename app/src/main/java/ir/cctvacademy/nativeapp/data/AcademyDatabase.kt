package ir.cctvacademy.nativeapp.data
import androidx.room.*

@Entity(tableName = "topic_progress")
data class TopicProgress(@PrimaryKey val topicId: String, val visited: Boolean, val updatedAt: Long)
@Entity(tableName = "quiz_progress")
data class QuizProgress(@PrimaryKey val topicId: String, val correct: Int, val total: Int)
@Entity(tableName = "practice_progress")
data class PracticeProgress(@PrimaryKey val practiceId: String, val answered: Boolean)

@Dao
interface AcademyDao {
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putTopic(item: TopicProgress)
 @Query("SELECT * FROM topic_progress WHERE topicId = :id") suspend fun topic(id: String): TopicProgress?
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putQuiz(item: QuizProgress)
 @Query("SELECT * FROM quiz_progress WHERE topicId = :id") suspend fun quiz(id: String): QuizProgress?
 @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun putPractice(item: PracticeProgress)
 @Query("SELECT * FROM practice_progress WHERE practiceId = :id") suspend fun practice(id: String): PracticeProgress?
 @Query("SELECT COUNT(*) FROM topic_progress WHERE visited = 1") suspend fun visitedCount(): Int
}
@Database(entities = [TopicProgress::class, QuizProgress::class, PracticeProgress::class], version = 1, exportSchema = false)
abstract class AcademyDatabase : RoomDatabase() { abstract fun academyDao(): AcademyDao }

class AcademyRepository(private val dao: AcademyDao) {
 suspend fun markVisited(id: String) = dao.putTopic(TopicProgress(id, true, System.currentTimeMillis()))
 suspend fun recordQuiz(id: String, correct: Boolean) {
  val old = dao.quiz(id)
  dao.putQuiz(QuizProgress(id, (old?.correct ?: 0) + if (correct) 1 else 0, (old?.total ?: 0) + 1))
 }
 suspend fun quizProgress(id: String): QuizProgress? = dao.quiz(id)
 suspend fun markPracticeAnswered(id: String) {
  if (dao.practice(id) == null) dao.putPractice(PracticeProgress(id, true))
 }
 suspend fun visitedCount(): Int = dao.visitedCount()
}