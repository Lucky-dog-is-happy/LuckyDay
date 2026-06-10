package com.example.epcalendar.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.epcalendar.MainActivity
import com.example.epcalendar.R
import com.example.epcalendar.data.repository.ReviewScheduleRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

@HiltWorker
class NotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val reviewScheduleRepository: ReviewScheduleRepository
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val CHANNEL_ID = "ebcalendar_reminder"
        const val NOTIFICATION_ID = 1001
        const val WORK_NAME = "daily_review_reminder"
        private const val PREFS_NAME = "settings"
        private const val KEY_HOUR = "reminder_hour"
        private const val KEY_MINUTE = "reminder_minute"

        fun getReminderTime(context: Context): LocalTime {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val hour = prefs.getInt(KEY_HOUR, 8)
            val minute = prefs.getInt(KEY_MINUTE, 0)
            return LocalTime.of(hour, minute)
        }

        fun setReminderTime(context: Context, hour: Int, minute: Int) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_HOUR, hour)
                .putInt(KEY_MINUTE, minute)
                .apply()
        }

        fun scheduleDailyReminder(context: Context) {
            val reminderTime = getReminderTime(context)
            val now = ZonedDateTime.now(ZoneId.systemDefault())
            var nextReminder = now.with(reminderTime)
            if (now.isAfter(nextReminder)) {
                nextReminder = nextReminder.plusDays(1)
            }
            val initialDelay = Duration.between(now, nextReminder).toMillis()

            val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        }

        fun cancelDailyReminder(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }

    override suspend fun doWork(): Result {
        val count = reviewScheduleRepository.getPendingReviewCountByDate(LocalDate.now())

        if (count > 0) {
            createNotificationChannel()
            showNotification(count)
        }

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "每日复习提醒",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "提醒你今天有需要复习的学习内容"
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(count: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("LuckyDay")
            .setContentText("今天有${count}条内容需要复习")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
