package com.example.fiverrxdiscord

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fiverr_discord_prefs")

object PrefsKeys {
    val WEBHOOK_URL = stringPreferencesKey("webhook_url")
    val NOTIFICATION_LOG = stringPreferencesKey("notification_log")
    val LAST_SENT_TIME = stringPreferencesKey("last_sent_time")
    val LAST_ERROR = stringPreferencesKey("last_error")
    val FORWARDED_COUNT = stringPreferencesKey("forwarded_count")
}

class PrefsManager(private val context: Context) {

    val webhookUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.WEBHOOK_URL] ?: ""
    }

    val notificationLog: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.NOTIFICATION_LOG] ?: ""
    }

    val lastSentTime: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.LAST_SENT_TIME] ?: "Never"
    }

    val lastError: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.LAST_ERROR] ?: ""
    }

    val forwardedCount: Flow<Int> = context.dataStore.data.map { prefs ->
        (prefs[PrefsKeys.FORWARDED_COUNT] ?: "0").toIntOrNull() ?: 0
    }

    suspend fun saveWebhookUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[PrefsKeys.WEBHOOK_URL] = url
        }
    }

    suspend fun getWebhookUrlSync(): String {
        return context.dataStore.data.first()[PrefsKeys.WEBHOOK_URL] ?: ""
    }

    suspend fun logNotification(message: String) {
        context.dataStore.edit { prefs ->
            val existing = prefs[PrefsKeys.NOTIFICATION_LOG] ?: ""
            val timestamp = java.text.SimpleDateFormat(
                "HH:mm:ss",
                java.util.Locale.getDefault()
            ).format(java.util.Date())

            // Keep last 50 entries (each line is an entry)
            val lines = existing.lines().filter { it.isNotBlank() }
            val trimmed = if (lines.size >= 50) {
                lines.takeLast(49).joinToString("\n")
            } else {
                existing
            }

            val newEntry = "[$timestamp] $message"
            prefs[PrefsKeys.NOTIFICATION_LOG] = if (trimmed.isBlank()) {
                newEntry
            } else {
                "$newEntry\n$trimmed"
            }
        }
    }

    suspend fun updateLastSent() {
        context.dataStore.edit { prefs ->
            prefs[PrefsKeys.LAST_SENT_TIME] = java.text.SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                java.util.Locale.getDefault()
            ).format(java.util.Date())
        }
    }

    suspend fun updateLastError(error: String) {
        context.dataStore.edit { prefs ->
            prefs[PrefsKeys.LAST_ERROR] = error
        }
    }

    suspend fun clearLastError() {
        context.dataStore.edit { prefs ->
            prefs[PrefsKeys.LAST_ERROR] = ""
        }
    }

    suspend fun incrementForwardedCount() {
        context.dataStore.edit { prefs ->
            val current = (prefs[PrefsKeys.FORWARDED_COUNT] ?: "0").toIntOrNull() ?: 0
            prefs[PrefsKeys.FORWARDED_COUNT] = (current + 1).toString()
        }
    }

    suspend fun clearLog() {
        context.dataStore.edit { prefs ->
            prefs[PrefsKeys.NOTIFICATION_LOG] = ""
        }
    }
}
