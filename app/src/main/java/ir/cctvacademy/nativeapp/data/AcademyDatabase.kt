package ir.cctvacademy.nativeapp.data
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.sync.withLock

@Entity(tableName = "topic_progress")
data class TopicProgress(@PrimaryKey val topicId: String, val visited: Boolean, val updatedAt: Long)
@Entity(tableName = "quiz_progress")
data class QuizProgress(@PrimaryKey val topicId: String, val correct: Int, val total: Int)
@Entity(tableName = "practice_progress")
data class PracticeProgress(@PrimaryKey val practiceId: String, val answered: Boolean, val correct: Boolean?)

@Dao
interface AcademyDao {
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putTopic(item: TopicProgress)
 @Query("SELECT * FROM topic_progress WHERE topicId = :id") suspend fun topic(id: String): TopicProgress?
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putQuiz(item: QuizProgress)
 @Query("SELECT * FROM quiz_progress WHERE topicId = :id") suspend fun quiz(id: String): QuizProgress?
 @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putPractice(item: PracticeProgress)
 @Query("SELECT * FROM practice_progress WHERE practiceId = :id") suspend fun practice(id: String): PracticeProgress?
 @Query("SELECT COUNT(*) FROM topic_progress WHERE visited = 1") suspend fun visitedCount(): Int
 @Query("SELECT * FROM topic_progress WHERE visited = 1 ORDER BY updatedAt DESC LIMIT 1") suspend fun latestVisitedTopic(): TopicProgress?
}
@Database(entities = [TopicProgress::class, QuizProgress::class, PracticeProgress::class], version = 2, exportSchema = false)
abstract class AcademyDatabase : RoomDatabase() {
    abstract fun academyDao(): AcademyDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Older prototype builds stored only "answered"; NULL preserves the unknown result.
                db.execSQL("ALTER TABLE practice_progress ADD COLUMN correct INTEGER")
            }
        }
    }
}

class AcademyRepository(private val dao: AcademyDao) {
 suspend fun markVisited(id: String) = dao.putTopic(TopicProgress(id, true, System.currentTimeMillis()))
 private val quizLock = kotlinx.coroutines.sync.Mutex()
 /**
  * [questionCount] is the number of quiz questions of the topic; when given, total never exceeds it (see QuizProgressPolicy).
  * The write is not cancelled when the user leaves the screen right after answering.
  */
 suspend fun recordQuiz(id: String, correct: Boolean, questionCount: Int? = null) {
  kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
   quizLock.withLock {
    val old = dao.quiz(id)
    val oldCounts = old?.let { ir.cctvacademy.nativeapp.domain.QuizCounts(it.correct, it.total) }
    val next = ir.cctvacademy.nativeapp.domain.QuizProgressPolicy.afterAnswer(oldCounts, correct, questionCount)
    if (next != null && next != oldCounts) dao.putQuiz(QuizProgress(id, next.correct, next.total))
   }
  }
 }
 suspend fun quizProgress(id: String): QuizProgress? = dao.quiz(id)
 suspend fun markPracticeAnswered(id: String, correct: Boolean) {
  dao.putPractice(PracticeProgress(id, true, correct))
 }
 suspend fun practiceProgress(id: String): PracticeProgress? = dao.practice(id)
 suspend fun visitedCount(): Int = dao.visitedCount()
 suspend fun topicProgress(id: String): TopicProgress? = dao.topic(id)
 suspend fun latestVisitedTopic(): TopicProgress? = dao.latestVisitedTopic()
}