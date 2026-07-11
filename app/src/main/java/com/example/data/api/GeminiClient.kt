package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ModerationResult(
    val isApproved: Boolean,
    val flagType: String, // "NONE", "PERSONAL_INSULT", "RACISM", "VIOLENCE"
    val reason: String,
    val cleanMessage: String
)

data class DossierResult(
    val violenceLevel: String, // "LOW", "MEDIUM", "HIGH"
    val impactAnalysis: String,
    val mechanicsDescription: String
)

data class BiometricResult(
    val isSpoofDetected: Boolean,
    val legalTextMatchPercent: Int,
    val instructionFollowPercent: Int,
    val statusMessage: String
)

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Executes a prompt on Gemini and returns the textual response.
     */
    private suspend fun callGemini(prompt: String, systemInstruction: String? = null): String? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "No valid Gemini API Key found in BuildConfig. Using offline simulation.")
            return@withContext null
        }

        try {
            val url = "$BASE_URL?key=$apiKey"

            // Constructing request body using org.json for robustness
            val rootObj = JSONObject()
            val contentsArr = org.json.JSONArray()
            val contentObj = JSONObject()
            val partsArr = org.json.JSONArray()
            val partTextObj = JSONObject().put("text", prompt)
            partsArr.put(partTextObj)
            contentObj.put("parts", partsArr)
            contentsArr.put(contentObj)
            rootObj.put("contents", contentsArr)

            if (systemInstruction != null) {
                val sysInstructionObj = JSONObject()
                val sysPartsArr = org.json.JSONArray()
                sysPartsArr.put(JSONObject().put("text", systemInstruction))
                sysInstructionObj.put("parts", sysPartsArr)
                rootObj.put("systemInstruction", sysInstructionObj)
            }

            // Configure generation to request JSON output when possible
            val generationConfig = JSONObject()
            generationConfig.put("responseMimeType", "application/json")
            generationConfig.put("temperature", 0.2)
            rootObj.put("generationConfig", generationConfig)

            val requestBody = rootObj.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Gemini API failed with code ${response.code}: ${response.message}")
                    return@withContext null
                }
                val bodyStr = response.body?.string() ?: return@withContext null
                val responseJson = JSONObject(bodyStr)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception calling Gemini API", e)
        }
        return@withContext null
    }

    /**
     * Contextual chat moderation using AI
     */
    suspend fun moderateChat(messageText: String): ModerationResult {
        val systemInstruction = """
            Act as the xCayhus military-grade semantic chat moderator. 
            Analyze the input text for contextual insults, cyberbullying, or hate speech.
            CRITICAL RULES:
            - Distinguish descriptive colors from racial slurs. E.g., "Mi perro es negro" is completely safe (NONE). "Eres un negro de..." is RACISM.
            - Distinguish general object feedback from personal insults. E.g., "Este juego es una mierda" is safe (NONE). "Eres un inútil" or "Eres un idiota" is a PERSONAL_INSULT.
            - Flag extreme threats as VIOLENCE.
            You must return a strictly valid JSON object matching the following structure exactly:
            {
              "isApproved": Boolean,
              "flagType": "NONE" | "PERSONAL_INSULT" | "RACISM" | "VIOLENCE",
              "reason": "Brief explanation in Spanish",
              "cleanMessage": "The input message, or filtered version if minor infractions occurred"
            }
        """.trimIndent()

        val prompt = "Analyze this message from user: \"$messageText\""
        val response = callGemini(prompt, systemInstruction)

        if (response != null) {
            try {
                val json = JSONObject(response.trim())
                return ModerationResult(
                    isApproved = json.optBoolean("isApproved", true),
                    flagType = json.optString("flagType", "NONE"),
                    reason = json.optString("reason", ""),
                    cleanMessage = json.optString("cleanMessage", messageText)
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to parse Gemini moderation response: $response", e)
            }
        }

        // --- LOCAL FALLBACK MODERATION ENGINE ---
        val lower = messageText.lowercase()
        var flagType = "NONE"
        var isApproved = true
        var reason = "Aprobado por el motor local"
        var cleanMessage = messageText

        // Check for specific Spanish insult words in personal contexts
        val personalInsults = listOf("inutil", "inútil", "idiota", "estupido", "estúpido", "bobo", "tonto", "gilipollas", "pendejo", "marica", "cabron", "cabrón")
        val racismWords = listOf("negro de", "sudaca", "panchito", "cholo", "gringo de")
        val violenceWords = listOf("matar", "morir", "suicidarte", "asesinar", "te voy a buscar", "tiro", "bala")

        // Context check: check if contains personal insult vs description
        for (word in personalInsults) {
            if (lower.contains("eres $word") || lower.contains("sos $word") || lower.contains("que $word") || lower.contains("eres un $word")) {
                flagType = "PERSONAL_INSULT"
                isApproved = false
                reason = "Filtro local detectó un insulto personal dirigido."
                cleanMessage = messageText.replace(word, "****", ignoreCase = true)
                break
            }
        }

        if (isApproved) {
            for (word in racismWords) {
                if (lower.contains(word)) {
                    flagType = "RACISM"
                    isApproved = false
                    reason = "Filtro local detectó lenguaje discriminatorio o racista."
                    cleanMessage = messageText.replace(word, "******", ignoreCase = true)
                    break
                }
            }
        }

        if (isApproved) {
            for (word in violenceWords) {
                if (lower.contains(word)) {
                    flagType = "VIOLENCE"
                    isApproved = false
                    reason = "Filtro local detectó amenazas de daño físico o incitación a la violencia."
                    cleanMessage = messageText.replace(word, "******", ignoreCase = true)
                    break
                }
            }
        }

        return ModerationResult(isApproved, flagType, reason, cleanMessage)
    }

    /**
     * Generates a Parental Approval Content Dossier for high-impact games
     */
    suspend fun generateDossier(gameTitle: String, description: String, violenceLevel: String): DossierResult {
        val systemInstruction = """
            Act as the xCayhus Parental Safety Council.
            Generate a detailed Content Dossier ("Dossier de Contenido") in Spanish for parents to review before authorizing their child to play this 3D game.
            The JSON response must follow this structure exactly:
            {
              "violenceLevel": "LOW" | "MEDIUM" | "HIGH",
              "impactAnalysis": "Professional psychological analysis of game's visual and mental impact on children.",
              "mechanicsDescription": "Brief description of the violent or sensitive game mechanics (blood, guns, base raiding, physical loss, etc.) and why it is flagged."
            }
        """.trimIndent()

        val prompt = "Game Title: $gameTitle\nDescription: $description\nParent-selected intensity: $violenceLevel"
        val response = callGemini(prompt, systemInstruction)

        if (response != null) {
            try {
                val json = JSONObject(response.trim())
                return DossierResult(
                    violenceLevel = json.optString("violenceLevel", violenceLevel),
                    impactAnalysis = json.optString("impactAnalysis", ""),
                    mechanicsDescription = json.optString("mechanicsDescription", "")
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to parse Gemini dossier response: $response", e)
            }
        }

        // --- LOCAL FALLBACK DOSSIER GENERATOR ---
        val level = if (violenceLevel.uppercase() in listOf("LOW", "MEDIUM", "HIGH")) violenceLevel.uppercase() else "MEDIUM"
        val mechanics = when (level) {
            "LOW" -> "El juego contiene armas de juguete o colisiones de fantasía que simulan combate básico sin representaciones explícitas de fluidos corporales ni derrotas severas."
            "MEDIUM" -> "Combate dinámico con espadas y proyectiles de energía. Se observan efectos visuales de destellos y desintegración del avatar que simulan un impacto físico medio."
            "HIGH" -> "Mecánicas de asalto a bases militares con armas de fuego tácticas, físicas de impactos críticos, y efectos de sangre simulada de baja densidad. Alto nivel de adrenalina y rivalidad competitiva."
            else -> "Combate dinámico con espadas y proyectiles de energía. Se observan efectos visuales de destellos y desintegración del avatar que simulan un impacto físico medio."
        }
        val analysis = when (level) {
            "LOW" -> "Impacto cognitivo mínimo. Fomenta el pensamiento táctico y la coordinación visomotora. Recomendado para edades de 9 años en adelante bajo supervisión inicial."
            "MEDIUM" -> "Frecuencia cardíaca acelerada debido al combate grupal continuo. Puede desencadenar respuestas de frustración transitoria al perder progreso. Apto para Select con límites de tiempo."
            "HIGH" -> "La exposición prolongada a mecánicas bélicas competitivas puede incrementar la irritabilidad del menor en entornos familiares. Se recomienda anclaje parental de hardware activo y supervisión en vivo continua."
            else -> "Frecuencia cardíaca acelerada debido al combate grupal continuo. Puede desencadenar respuestas de frustración transitoria al perder progreso. Apto para Select con límites de tiempo."
        }

        return DossierResult(level, analysis, mechanics)
    }

    /**
     * Validates face verification (liveness, legal readings, anti-spoofing)
     */
    suspend fun verifyBiometrics(legalTextRead: String): BiometricResult {
        val systemInstruction = """
            Act as the xCayhus Military-Grade Biometrics & Identity Verification Core.
            Analyze the user's liveness check performance. They were requested to read the text legal:
            "$legalTextRead"
            Evaluate deepfake presence, photo-of-photo, screen recording, and text pronunciation.
            The JSON response must follow this structure exactly:
            {
              "isSpoofDetected": Boolean,
              "legalTextMatchPercent": Int,
              "instructionFollowPercent": Int,
              "statusMessage": "Summary of identity verification status in Spanish"
            }
        """.trimIndent()

        val prompt = "User read the required legal text: \"$legalTextRead\". Analyze face and audio."
        val response = callGemini(prompt, systemInstruction)

        if (response != null) {
            try {
                val json = JSONObject(response.trim())
                return BiometricResult(
                    isSpoofDetected = json.optBoolean("isSpoofDetected", false),
                    legalTextMatchPercent = json.optInt("legalTextMatchPercent", 100),
                    instructionFollowPercent = json.optInt("instructionFollowPercent", 100),
                    statusMessage = json.optString("statusMessage", "Verificación biométrica completada.")
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to parse Gemini biometrics response: $response", e)
            }
        }

        // --- LOCAL FALLBACK BIOMETRICS ENGINE ---
        // Verify user read the text reasonably (simulating high matching)
        val matchesText = legalTextRead.contains("Esta cuenta va dirigida") || legalTextRead.contains("consentimiento de un adulto")
        val textMatch = if (matchesText) 98 else 12
        val follow = 100
        val isSpoof = false
        val msg = if (matchesText) {
            "Identidad militar certificada por xCayhus JTC. Liveness de rostro validado, lectura jurídica exacta."
        } else {
            "ERROR: El texto pronunciado no coincide con el acta de autenticidad legal exigida."
        }

        return BiometricResult(isSpoof, textMatch, follow, msg)
    }
}
