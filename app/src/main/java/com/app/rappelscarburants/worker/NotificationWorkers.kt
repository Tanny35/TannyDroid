package com.app.rappelscarburants.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.app.rappelscarburants.MainActivity
import com.app.rappelscarburants.R
import com.app.rappelscarburants.domain.repository.TaskRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

const val CHANNEL_RAPPELS = "channel_rappels"
const val CHANNEL_COUNTDOWN = "channel_countdown"
const val EXTRA_TASK_ID = "task_id"
const val EXTRA_TASK_TITLE = "task_title"

@HiltWorker
class RappelWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val taskRepository: TaskRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(EXTRA_TASK_ID, -1L)
        val taskTitle = inputData.getString(EXTRA_TASK_TITLE) ?: return Result.failure()

        createNotificationChannels(applicationContext)
        showTaskNotification(applicationContext, taskId, taskTitle)

        return Result.success()
    }
}

fun createNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_RAPPELS, "Rappels de tâches",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Notifications pour vos rappels quotidiens" }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_COUNTDOWN, "Compte à rebours",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Timer progressif avant minuit" }
        )
    }
}

fun showTaskNotification(context: Context, taskId: Long, taskTitle: String) {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        putExtra(EXTRA_TASK_ID, taskId)
    }
    val pendingIntent = PendingIntent.getActivity(
        context, taskId.toInt(), intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val completeIntent = Intent(context, NotificationReceiver::class.java).apply {
        action = ACTION_COMPLETE_TASK
        putExtra(EXTRA_TASK_ID, taskId)
    }
    val completePendingIntent = PendingIntent.getBroadcast(
        context, taskId.toInt() + 10000, completeIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_RAPPELS)
        .setSmallIcon(R.drawable.ic_splash)
        .setContentTitle("⏰ Rappel : $taskTitle")
        .setContentText("N'oubliez pas votre tâche d'aujourd'hui !")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(pendingIntent)
        .addAction(0, "✅ Fait !", completePendingIntent)
        .setAutoCancel(true)
        .build()

    try {
        NotificationManagerCompat.from(context).notify(taskId.toInt(), notification)
    } catch (e: SecurityException) {
        // Permission not granted
    }
}

const val ACTION_COMPLETE_TASK = "com.app.rappelscarburants.COMPLETE_TASK"

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_COMPLETE_TASK -> {
                val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
                if (taskId != -1L) {
                    // Dismiss notification
                    NotificationManagerCompat.from(context).cancel(taskId.toInt())
                    // Schedule WorkManager job to complete the task
                    val work = OneTimeWorkRequestBuilder<CompleteTaskWorker>()
                        .setInputData(workDataOf(EXTRA_TASK_ID to taskId))
                        .build()
                    WorkManager.getInstance(context).enqueue(work)
                }
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Re-schedule all notifications after reboot
            val work = OneTimeWorkRequestBuilder<RescheduleNotificationsWorker>()
                .build()
            WorkManager.getInstance(context).enqueue(work)
        }
    }
}

@HiltWorker
class CompleteTaskWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val taskRepository: TaskRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(EXTRA_TASK_ID, -1L)
        if (taskId == -1L) return Result.failure()
        taskRepository.completeTask(taskId)
        return Result.success()
    }
}

@HiltWorker
class RescheduleNotificationsWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val taskRepository: TaskRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        // Tasks with reminders will be re-enqueued
        // This worker is triggered on boot
        createNotificationChannels(applicationContext)
        return Result.success()
    }
}

fun scheduleTaskNotification(context: Context, taskId: Long, taskTitle: String, delayMinutes: Long) {
    val inputData = workDataOf(
        EXTRA_TASK_ID to taskId,
        EXTRA_TASK_TITLE to taskTitle
    )
    val request = OneTimeWorkRequestBuilder<RappelWorker>()
        .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
        .setInputData(inputData)
        .addTag("task_$taskId")
        .build()

    WorkManager.getInstance(context)
        .enqueueUniqueWork("notification_$taskId", ExistingWorkPolicy.REPLACE, request)
}

fun cancelTaskNotification(context: Context, taskId: Long) {
    WorkManager.getInstance(context).cancelUniqueWork("notification_$taskId")
    NotificationManagerCompat.from(context).cancel(taskId.toInt())
}
