package com.example.nizam

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object AppData {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var db: NizamDatabase? = null
    private var appContext: Context? = null
    private var loaded = false

    suspend fun init(context: Context) {
        if (loaded) return
        appContext = context.applicationContext
        val database = NizamDatabase.get(context)
        db = database
        val dao = database.dao()

        val prefs = context.applicationContext
            .getSharedPreferences("nizam_data", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("seeded", false)) {
            dao.insertLectures(SampleData.defaultLectures)
            dao.insertExams(SampleData.defaultExams)
            prefs.edit().putBoolean("seeded", true).apply()
        }
        if (!prefs.getBoolean("subjects_seeded", false)) {
            dao.insertSubjects(SampleData.defaultSubjects)
            prefs.edit().putBoolean("subjects_seeded", true).apply()
        }

        val subjects = dao.getSubjects().sortedBy { it.id }
        val lectures = dao.getLectures()
        val exams = dao.getExams()
        SampleData.subjects.clear()
        SampleData.subjects.addAll(subjects)
        SampleData.lectures.clear()
        SampleData.lectures.addAll(lectures)
        SampleData.exams.clear()
        SampleData.exams.addAll(exams)
        loaded = true
        ReminderScheduler.scheduleAll(context.applicationContext)
    }

    fun addSubject(subject: Subject) {
        SampleData.subjects.add(subject)
        scope.launch { db?.dao()?.insertSubject(subject) }
    }

    fun updateSubject(subject: Subject) {
        val index = SampleData.subjects.indexOfFirst { it.id == subject.id }
        if (index >= 0) {
            SampleData.subjects[index] = subject
        } else {
            SampleData.subjects.add(subject)
        }
        scope.launch { db?.dao()?.insertSubject(subject) }
    }

    fun deleteSubject(id: Int) {
        appContext?.let { context ->
            SampleData.exams
                .filter { it.subjectId == id }
                .forEach { ReminderScheduler.cancel(context, it.id) }
        }
        SampleData.lectures.removeAll { it.subjectId == id }
        SampleData.exams.removeAll { it.subjectId == id }
        SampleData.subjects.removeAll { it.id == id }
        scope.launch {
            val dao = db?.dao()
            dao?.deleteLecturesOfSubject(id)
            dao?.deleteExamsOfSubject(id)
            dao?.deleteSubject(id)
        }
    }

    fun addLecture(lecture: Lecture) {
        SampleData.lectures.add(lecture)
        scope.launch { db?.dao()?.insertLecture(lecture) }
    }

    fun addExam(exam: Exam) {
        SampleData.exams.add(exam)
        appContext?.let { ReminderScheduler.schedule(it, exam) }
        scope.launch { db?.dao()?.insertExam(exam) }
    }

    fun updateLecture(lecture: Lecture) {
        val index = SampleData.lectures.indexOfFirst { it.id == lecture.id }
        if (index >= 0) {
            SampleData.lectures[index] = lecture
        } else {
            SampleData.lectures.add(lecture)
        }
        scope.launch { db?.dao()?.insertLecture(lecture) }
    }

    fun updateExam(exam: Exam) {
        val index = SampleData.exams.indexOfFirst { it.id == exam.id }
        if (index >= 0) {
            SampleData.exams[index] = exam
        } else {
            SampleData.exams.add(exam)
        }
        appContext?.let {
            ReminderScheduler.cancel(it, exam.id)
            ReminderScheduler.schedule(it, exam)
        }
        scope.launch { db?.dao()?.insertExam(exam) }
    }

    fun deleteLecture(id: Int) {
        SampleData.lectures.removeAll { it.id == id }
        scope.launch { db?.dao()?.deleteLecture(id) }
    }

    fun deleteExam(id: Int) {
        SampleData.exams.removeAll { it.id == id }
        appContext?.let { ReminderScheduler.cancel(it, id) }
        scope.launch { db?.dao()?.deleteExam(id) }
    }
}