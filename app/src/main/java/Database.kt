package com.example.nizam

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Dao
interface NizamDao {
    @Query("SELECT * FROM subjects")
    suspend fun getSubjects(): List<Subject>

    @Query("SELECT * FROM lectures")
    suspend fun getLectures(): List<Lecture>

    @Query("SELECT * FROM exams")
    suspend fun getExams(): List<Exam>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<Subject>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLecture(lecture: Lecture)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLectures(lectures: List<Lecture>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: Exam)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(exams: List<Exam>)

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteSubject(id: Int)

    @Query("DELETE FROM lectures WHERE id = :id")
    suspend fun deleteLecture(id: Int)

    @Query("DELETE FROM exams WHERE id = :id")
    suspend fun deleteExam(id: Int)

    @Query("DELETE FROM lectures WHERE subjectId = :subjectId")
    suspend fun deleteLecturesOfSubject(subjectId: Int)

    @Query("DELETE FROM exams WHERE subjectId = :subjectId")
    suspend fun deleteExamsOfSubject(subjectId: Int)
}

@Database(
    entities = [Subject::class, Lecture::class, Exam::class],
    version = 2,
    exportSchema = false
)
abstract class NizamDatabase : RoomDatabase() {
    abstract fun dao(): NizamDao

    companion object {
        @Volatile
        private var instance: NizamDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `subjects` (" +
                            "`id` INTEGER NOT NULL, " +
                            "`name` TEXT NOT NULL, " +
                            "`doctor` TEXT NOT NULL, " +
                            "`code` TEXT NOT NULL, " +
                            "PRIMARY KEY(`id`))"
                )
            }
        }

        fun get(context: Context): NizamDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NizamDatabase::class.java,
                    "nizam.db"
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}