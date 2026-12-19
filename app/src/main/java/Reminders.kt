package com.example.nizam

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Exam reminder"
        val text = intent.getStringExtra("text") ?: "You have an exam coming up"

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Exam reminders",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    companion object {
        const val CHANNEL_ID = "exam_reminders"
    }
}

object ReminderScheduler {
    private const val HOUR = 3_600_000L
    private const val DAY = 86_400_000L

    private fun alarmManager(context: Context): AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(context: Context, exam: Exam) {
        val app = context.applicationContext
        val subject = SampleData.subjects
            .firstOrNull { it.id == exam.subjectId }?.name ?: "Exam"
        val now = System.currentTimeMillis()
        val reminders = listOf(
            Triple(1, DAY, "Your exam is tomorrow"),
            Triple(2, HOUR, "Your exam starts in 1 hour")
        )
        reminders.forEach { (slot, before, message) ->
            val code = exam.id * 10 + slot
            val triggerAt = exam.dateMillis - before
            if (triggerAt > now) {
                val intent = Intent(app, ReminderReceiver::class.java)
                intent.putExtra("title", subject)
                intent.putExtra("text", message)
                val pending = PendingIntent.getBroadcast(
                    app,
                    code,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                ) ?: return@forEach
                alarmManager(app).setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pending
                )
            } else {
                cancelCode(app, code)
            }
        }
    }

    fun cancel(context: Context, examId: Int) {
        val app = context.applicationContext
        cancelCode(app, examId * 10 + 1)
        cancelCode(app, examId * 10 + 2)
    }

    fun scheduleAll(context: Context) {
        SampleData.exams.forEach { schedule(context, it) }
    }

    private fun cancelCode(context: Context, code: Int) {
        val existing = PendingIntent.getBroadcast(
            context,
            code,
            Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            alarmManager(context).cancel(existing)
            existing.cancel()
        }
    }
}