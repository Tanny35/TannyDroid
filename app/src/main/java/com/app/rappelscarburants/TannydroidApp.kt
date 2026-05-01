package com.app.rappelscarburants

import android.app.Application
import androidx.work.*
import com.app.rappelscarburants.util.NotificationHelper
import com.app.rappelscarburants.worker.StreakCheckWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class TannydroidApp : Application() {

    @Inject lateinit var notificationHelper: NotificationHelper

    override fun onCreate() {
        super.onCreate()
        notificationHelper.createNotificationChannel(this)
        scheduleStreakCheck()
    }

    private fun scheduleStreakCheck() {
        val work = PeriodicWorkRequestBuilder<StreakCheckWorker>(1, TimeUnit.DAYS)
            .setConstraints(Constraints.Builder().build())
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "streak_check", ExistingPeriodicWorkPolicy.KEEP, work
        )
    }
}
