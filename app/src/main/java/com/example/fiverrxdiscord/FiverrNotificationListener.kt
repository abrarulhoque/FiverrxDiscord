package com.example.fiverrxdiscord

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class FiverrNotificationListener : NotificationListenerService() {

    companion object {
        private const val TAG = "FiverrListener"
        private const val FIVERR_PACKAGE = "com.fiverr.fiverr"

        // Simple dedup: store recent notification hashes
        private val recentHashes = LinkedHashSet<Int>()
        private const val MAX_HASHES = 100
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != FIVERR_PACKAGE) return

        val notification = sbn.notification ?: return
        val extras = notification.extras

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()

        // Also try to get inbox-style lines
        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.joinToString("\n") { it.toString().trim() }
            .orEmpty()

        val message = buildString {
            if (title.isNotBlank()) append("**$title**")
            val body = when {
                bigText.isNotBlank() -> bigText
                textLines.isNotBlank() -> textLines
                text.isNotBlank() -> text
                else -> ""
            }
            if (body.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                append(body)
            }
        }.ifBlank { return } // Skip empty notifications

        // Dedupe check
        val hash = message.hashCode()
        synchronized(recentHashes) {
            if (recentHashes.contains(hash)) {
                Log.d(TAG, "Duplicate notification, skipping")
                return
            }
            recentHashes.add(hash)
            if (recentHashes.size > MAX_HASHES) {
                recentHashes.remove(recentHashes.first())
            }
        }

        val payload = "\uD83D\uDFE2 **Fiverr Notification**\n$message"

        Log.d(TAG, "Captured: $payload")

        ForwardWorker.enqueue(applicationContext, payload)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        // No action needed on removal
    }
}
