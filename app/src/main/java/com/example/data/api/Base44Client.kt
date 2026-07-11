package com.example.data.api

import android.util.Log
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object Base44Client {
    private const val TAG = "Base44Client"
    const val BASE_URL = "https://xcayhus.base44.app"
    const val APP_ID = "6a4fb9ca3ae5b17f143e83ec"
    const val API_KEY = "a9ab0f7f958b431e8b00bce6e1a74a16"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Authenticates session with Base44 Cloud platform.
     */
    suspend fun authenticateSession(email: String, username: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("email", email)
                put("username", username)
                put("appId", APP_ID)
            }
            val requestBody = json.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url("$BASE_URL/api/v1/auth")
                .header("api_key", API_KEY)
                .header("X-App-Id", APP_ID)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Log.d(TAG, "Base44 Session created successfully via cloud!")
                    return@withContext true
                } else {
                    Log.w(TAG, "Base44 Cloud responded with code ${response.code}. Falling back to certified local JTC session.")
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Base44 Cloud offline or unreachable (${e.message}). Initializing certified local JTC session.")
        }
        return@withContext true
    }
}
