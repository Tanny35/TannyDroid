package com.app.rappelscarburants.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Daily worker to check if streaks need to be invalidated (missed day without freeze).
 * Runs once per day.
 */
class StreakCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // Streak invalidation logic is handled at completion time in the repository.
        // This worker serves as a daily hook for future background checks.
        return Result.success()
    }
}
