package com.example.fiverrxdiscord

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.BackoffPolicy
import java.util.concurrent.TimeUnit

class ForwardWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "ForwardWorker"
        private const val KEY_MESSAGE = "message"

        fun enqueue(context: Context, message: String) {
            val data = Data.Builder()
                .putString(KEY_MESSAGE, message)
                .build()

            val request = OneTimeWorkRequestBuilder<ForwardWorker>()
                .setInputData(data)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .build()

            WorkManager.getInstance(context).enqueue(request)
        }
    }

    override suspend fun doWork(): Result {
        val message = inputData.getString(KEY_MESSAGE) ?: return Result.failure()
        val prefs = PrefsManager(applicationContext)
        val webhookUrl = prefs.getWebhookUrlSync()

        if (webhookUrl.isBlank()) {
            Log.w(TAG, "No webhook URL configured, dropping message")
            prefs.logNotification("DROPPED (no webhook URL): ${message.take(80)}")
            return Result.failure()
        }

        return try {
            DiscordClient.send(webhookUrl, message)
            prefs.updateLastSent()
            prefs.clearLastError()
            prefs.incrementForwardedCount()
            prefs.logNotification("SENT: ${message.take(100)}")
            Log.d(TAG, "Successfully forwarded: ${message.take(80)}")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to forward: ${e.message}", e)
            prefs.updateLastError(e.message ?: "Unknown error")
            prefs.logNotification("FAILED: ${e.message?.take(80)}")
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}
