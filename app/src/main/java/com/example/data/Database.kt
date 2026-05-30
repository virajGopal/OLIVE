package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("SELECT COUNT(*) FROM students")
    suspend fun getStudentCount(): Int
}

@Dao
interface NoticeDao {
    @Query("SELECT * FROM notices ORDER BY isImportant DESC, timestamp DESC")
    fun getAllNotices(): Flow<List<Notice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: Notice)

    @Delete
    suspend fun deleteNotice(notice: Notice)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM messages")
    suspend fun clearChatHistory()
}

@Dao
interface HomeworkSubmissionDao {
    @Query("SELECT * FROM homework_submissions ORDER BY timestamp DESC")
    fun getAllSubmissions(): Flow<List<HomeworkSubmission>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: HomeworkSubmission)

    @Update
    suspend fun updateSubmission(submission: HomeworkSubmission)

    @Delete
    suspend fun deleteSubmission(submission: HomeworkSubmission)
}

@Dao
interface ClassScheduleDao {
    @Query("SELECT * FROM schedules ORDER BY date ASC, startTime ASC")
    fun getAllSchedules(): Flow<List<ClassSchedule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ClassSchedule)

    @Query("SELECT COUNT(*) FROM schedules")
    suspend fun getScheduleCount(): Int
}

@Database(
    entities = [
        Student::class,
        Notice::class,
        ChatMessage::class,
        HomeworkSubmission::class,
        ClassSchedule::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun noticeDao(): NoticeDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun homeworkSubmissionDao(): HomeworkSubmissionDao
    abstract fun classScheduleDao(): ClassScheduleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smartclass_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
