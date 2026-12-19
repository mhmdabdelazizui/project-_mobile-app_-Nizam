package com.example.nizam

import androidx.compose.runtime.mutableStateListOf
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey val id: Int,
    val name: String,
    val doctor: String,
    val code: String
)

@Entity(tableName = "lectures")
data class Lecture(
    @PrimaryKey val id: Int,
    val subjectId: Int,
    val day: String,
    val startTime: String,
    val endTime: String,
    val place: String,
    val type: String
)

@Entity(tableName = "exams")
data class Exam(
    @PrimaryKey val id: Int,
    val subjectId: Int,
    val dateMillis: Long,
    val place: String
)

fun makeSubjectCode(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        words.isEmpty() -> ""
        words.size == 1 -> words[0].take(2).uppercase()
        else -> (words[0].take(1) + words[1].take(1)).uppercase()
    }
}

object SampleData {
    private fun examTime(day: Int): Long =
        Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, day, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    val defaultSubjects = listOf(
        Subject(1, "Mobile App Development", "Dr. Mohamed Kazem", "MA"),
        Subject(2, "Computer Organization", "Dr. Abeer Haikal", "CO"),
        Subject(3, "Software Engineering", "Dr. Hany Said Khalifa", "SE"),
        Subject(4, "Big Data Management", "Dr. Walid Elodorsy", "BD"),
        Subject(5, "Digital Signal Processing", "Dr. Lobna Abu El-Magd", "DS"),
        Subject(6, "Algorithms Analysis", "Dr. Mohamed Abdel Fattah", "AL")
    )

    val defaultLectures = listOf(
        Lecture(1, 3, "Tuesday", "09:00", "10:10", "Hall B Eng", "Lecture"),
        Lecture(2, 3, "Tuesday", "10:10", "11:20", "L3", "Lab"),
        Lecture(3, 4, "Tuesday", "11:20", "12:30", "Hall B Eng", "Lecture"),
        Lecture(4, 1, "Saturday", "09:00", "10:10", "Hall G", "Lecture"),
        Lecture(5, 1, "Sunday", "13:40", "14:50", "D405", "Lab")
    )

    val defaultExams = listOf(
        Exam(1, 6, examTime(6), "Hall 1"),
        Exam(2, 5, examTime(9), "Hall 1"),
        Exam(3, 1, examTime(11), "Hall 1"),
        Exam(4, 2, examTime(12), "Hall 1")
    )

    val subjects = mutableStateListOf<Subject>()
    val lectures = mutableStateListOf<Lecture>()
    val exams = mutableStateListOf<Exam>()
}