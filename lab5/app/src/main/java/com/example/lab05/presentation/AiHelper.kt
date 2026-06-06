package com.example.lab05.presentation

import com.example.lab05.BuildConfig
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class AiHelper {
    private val client = OkHttpClient()
    private val gson = Gson()

    suspend fun getMotivationAndSuggestion(steps: Int, calories: Double, score: Int): String {
        return withContext(Dispatchers.IO) {
            if (BuildConfig.HF_TOKEN.isBlank()) {
                return@withContext "No AI token yet. Add HF_TOKEN to local.properties to unlock coaching."
            }

            try {
                val prompt = """
                    Act as a friendly micro fitness coach for a WearOS app named Trail Quest.
                    Current progress: $steps steps, ${String.format("%.2f", calories)} calories, $score points.
                    Reply with one short encouragement and one practical next move.
                    Keep it under 22 words, no markdown, no numbered list.
                """.trimIndent()

                val payload = JsonObject().apply {
                    addProperty("model", AppConstants.AI_MODEL)
                    add(
                        "messages",
                        gson.toJsonTree(
                            listOf(
                                mapOf(
                                    "role" to "user",
                                    "content" to prompt
                                )
                            )
                        )
                    )
                }

                val requestBody = gson.toJson(payload)
                    .toRequestBody("application/json; charset=utf-8".toMediaType())

                val request = Request.Builder()
                    .url(AppConstants.AI_BASE_URL)
                    .addHeader("Authorization", "Bearer ${BuildConfig.HF_TOKEN}")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext "Coach is offline (${response.code}). Keep walking and try again soon."
                    }

                    val responseBody = response.body?.string().orEmpty()
                    val json = gson.fromJson(responseBody, JsonObject::class.java)
                    val choices = json.getAsJsonArray("choices")
                    val firstChoice = choices?.firstOrNull()?.asJsonObject
                    val message = firstChoice?.getAsJsonObject("message")
                    val content = message?.get("content")
                    val text = when {
                        content == null || content.isJsonNull -> null
                        content.isJsonPrimitive -> content.asString
                        content.isJsonArray -> extractTextFromContentArray(content.asJsonArray)
                        else -> null
                    }

                    text?.trim() ?: "Nice pace. Add two steady minutes and keep your breathing easy."
                }
            } catch (e: Exception) {
                e.printStackTrace()
                "Coach cannot connect now. Keep a steady pace and check again later."
            }
        }
    }

    private fun extractTextFromContentArray(content: JsonArray): String? {
        return content.firstNotNullOfOrNull { item ->
            if (!item.isJsonObject) {
                return@firstNotNullOfOrNull null
            }

            val obj = item.asJsonObject
            obj.get("text")?.asString
        }
    }
}
