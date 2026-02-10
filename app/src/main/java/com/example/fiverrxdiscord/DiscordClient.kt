package com.example.fiverrxdiscord

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object DiscordClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Sends a message to a Discord channel via webhook.
     * Returns true on success, throws on failure.
     */
    fun send(webhookUrl: String, content: String): Boolean {
        val safe = content.take(1800) // Discord content limit margin
        val escaped = safe.jsonEscape()
        val json = """{"content":$escaped}"""
        val body = json.toRequestBody(jsonMediaType)

        val request = Request.Builder()
            .url(webhookUrl)
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            if (response.code == 429) {
                // Rate limited - read retry-after and wait
                val retryAfterMs = response.header("Retry-After")?.toLongOrNull()?.let {
                    it * 1000L
                } ?: 5000L
                Thread.sleep(retryAfterMs)
                // Retry once
                client.newCall(request).execute().use { retryResp ->
                    if (!retryResp.isSuccessful) {
                        throw RuntimeException("Discord rate-limited retry failed: ${retryResp.code}")
                    }
                }
                return true
            }

            if (response.code == 204 || response.isSuccessful) {
                return true
            }

            throw RuntimeException("Discord send failed: ${response.code} ${response.body?.string()?.take(200)}")
        }
    }

    private fun String.jsonEscape(): String {
        val escaped = this
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
        return "\"$escaped\""
    }
}
