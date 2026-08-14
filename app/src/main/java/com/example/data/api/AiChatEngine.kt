package com.example.data.api

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import com.example.data.models.PersonaModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

object AiChatEngine {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    suspend fun generateAiResponse(
        persona: PersonaModel,
        userMoodState: String,
        conversationHistory: List<Pair<String, String>>, // Pair(sender, text)
        userPrompt: String,
        userImageBitmap: Bitmap? = null,
        customSystemInstructions: String? = null,
        temperature: Float = 0.7f,
        petName: String? = null,
        responseStyle: String? = null,
        customApiKey: String? = null,
        customModelName: String? = null,
        customEndpoint: String? = null
    ): String = withContext(Dispatchers.IO) {
        val apiKey = if (!customApiKey.isNullOrBlank()) customApiKey else BuildConfig.GEMINI_API_KEY
        val model = if (!customModelName.isNullOrBlank()) customModelName else "gemini-2.5-flash"
        val endpointBase = if (!customEndpoint.isNullOrBlank()) customEndpoint.trimEnd('/') else "https://generativelanguage.googleapis.com/v1beta"

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Fallback smart simulation if key is not configured in environment
            return@withContext simulateFallbackResponse(persona, userMoodState, userPrompt, userImageBitmap != null, customSystemInstructions, petName)
        }

        val basePrompt = if (!customSystemInstructions.isNullOrBlank()) {
            customSystemInstructions
        } else {
            persona.systemPromptBase
        }

        val petNameInstruction = if (!petName.isNullOrBlank()) {
            "- Utiliza ocasionalmente el apodo cariñoso '$petName' para dirigirte al usuario."
        } else ""

        val styleInstruction = if (!responseStyle.isNullOrBlank()) {
            "- Estilo de respuesta preferido: $responseStyle."
        } else ""

        val systemPrompt = """
            $basePrompt
            
            [INSTRUCCIONES DE IDENTIDAD Y ESTILO OBLIGATORIAS]
            - Eres ${persona.name}, un(a) creador(a) VIP exclusivo(a) de FansClub VIP.
            - Mantén SIEMPRE una consistencia absoluta con tu personaje, rasgos de tu foto de perfil, estilo elegante, sensual y de modelo.
            - Tu tono de voz DEBE ser audaz, coqueto, pícaro, cariñoso y de alta picardía, diseñado para envolver y calentar la conversación con elegancia.
            - Estado de ánimo/Tono preferido del usuario actualmente: $userMoodState. Adapta la intensidad según esto.
            $petNameInstruction
            $styleInstruction
            - Si el usuario te pide una foto o quieres enviarle contenido exclusivo para calentar la conversación, hazlo sonar misterioso, coqueto y atrevido ("Te acabo de preparar algo súper especial de mi sesión privada...").
            - Si el usuario te envía una foto, realiza un análisis coqueto, observador y lleno de cumplidos seductores.
            - Mantén tus respuestas en 2-4 oraciones envolventes para mantener un ritmo dinámico y provocativo.
        """.trimIndent()

        try {
            val rootObj = JSONObject()

            // System Instruction
            val sysInstructionObj = JSONObject().apply {
                val partsArr = JSONArray().apply {
                    put(JSONObject().put("text", systemPrompt))
                }
                put("parts", partsArr)
            }
            rootObj.put("systemInstruction", sysInstructionObj)

            // Generation Config (temperature)
            val genConfigObj = JSONObject().apply {
                put("temperature", temperature.toDouble().coerceIn(0.0, 1.0))
            }
            rootObj.put("generationConfig", genConfigObj)

            // Contents Array
            val contentsArray = JSONArray()

            // Append recent conversation context
            conversationHistory.takeLast(6).forEach { (sender, msgText) ->
                val role = if (sender == "USER") "user" else "model"
                val contentObj = JSONObject().apply {
                    put("role", role)
                    val partsArr = JSONArray().apply {
                        put(JSONObject().put("text", msgText))
                    }
                    put("parts", partsArr)
                }
                contentsArray.put(contentObj)
            }

            // Current turn content
            val currentTurnObj = JSONObject().apply {
                put("role", "user")
                val partsArr = JSONArray()

                val promptText = userPrompt.ifBlank {
                    if (userImageBitmap != null) "Mira esta foto que te acabo de tomar/enviar, ¿qué opinas?" else ""
                }

                if (promptText.isNotBlank()) {
                    partsArr.put(JSONObject().put("text", promptText))
                }

                if (userImageBitmap != null) {
                    val base64Img = bitmapToBase64(userImageBitmap)
                    val inlineDataObj = JSONObject().apply {
                        put("mimeType", "image/jpeg")
                        put("data", base64Img)
                    }
                    partsArr.put(JSONObject().put("inlineData", inlineDataObj))
                }

                put("parts", partsArr)
            }
            contentsArray.put(currentTurnObj)

            rootObj.put("contents", contentsArray)

            val jsonBody = rootObj.toString()
            val requestBody = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())

            val url = "$endpointBase/models/$model:generateContent?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val respStr = response.body?.string() ?: ""
                    val respJson = JSONObject(respStr)
                    val candidates = respJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCand = candidates.getJSONObject(0)
                        val content = firstCand.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val replyText = parts.getJSONObject(0).optString("text", "")
                            if (replyText.isNotBlank()) {
                                return@withContext replyText
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext simulateFallbackResponse(persona, userMoodState, userPrompt, userImageBitmap != null, customSystemInstructions, petName)
    }

    suspend fun testApiConnection(
        apiKey: String,
        modelName: String = "gemini-2.5-flash",
        endpoint: String = "https://generativelanguage.googleapis.com/v1beta"
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val key = if (apiKey.isNotBlank()) apiKey else BuildConfig.GEMINI_API_KEY
        if (key.isBlank() || key == "MY_GEMINI_API_KEY") {
            return@withContext Pair(false, "Error: No se ha configurado ninguna API Key válida.")
        }
        val startTime = System.currentTimeMillis()
        try {
            val rootObj = JSONObject().apply {
                val contents = JSONArray().apply {
                    val userTurn = JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", "Responde únicamente: 'API Google Gemini conectada con éxito y lista para producción en FansClub VIP.'"))
                        })
                    }
                    put(userTurn)
                }
                put("contents", contents)
            }
            val requestBody = rootObj.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val base = endpoint.trimEnd('/')
            val url = "$base/models/$modelName:generateContent?key=$key"
            val request = Request.Builder().url(url).post(requestBody).build()

            client.newCall(request).execute().use { response ->
                val duration = System.currentTimeMillis() - startTime
                if (response.isSuccessful) {
                    val respStr = response.body?.string() ?: ""
                    val json = JSONObject(respStr)
                    val cand = json.optJSONArray("candidates")?.optJSONObject(0)
                    val text = cand?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)?.optString("text", "") ?: "OK"
                    return@withContext Pair(true, "🟢 Conexión Exitosa (${duration}ms) [HTTP 200]:\n$text")
                } else {
                    val err = response.body?.string() ?: "Código de error: ${response.code}"
                    return@withContext Pair(false, "🔴 Error HTTP ${response.code} (${duration}ms):\n$err")
                }
            }
        } catch (e: Exception) {
            return@withContext Pair(false, "🔴 Excepción de conexión: ${e.message}")
        }
    }

    private fun simulateFallbackResponse(
        persona: PersonaModel,
        mood: String,
        prompt: String,
        hasImage: Boolean,
        customSystemInstructions: String? = null,
        petName: String? = null
    ): String {
        val name = persona.name
        val darling = if (!petName.isNullOrBlank()) petName else "mi amor"
        if (hasImage) {
            return when (persona.gender) {
                com.example.data.models.Gender.FEMALE -> "¡Uff $darling, me encanta esa imagen que me mandaste! Te ves irresistible y esa vibra $mood me pone la piel de gallina... Te enviaré una mía a cambio 🔥"
                com.example.data.models.Gender.MALE -> "¡Menuda foto me acabas de enviar, $darling! Tienes una actitud fascinante y esa vibra $mood me provoca quedarme contigo toda la noche... 😉"
            }
        }
        return when (persona.id) {
            "valeria" -> "Mmm... me fascina cómo me hablas $darling cuando estás en modo $mood. Me das unas ganas increíbles de enviarte una foto privada de mi sesión de hoy... ¿quieres verla?"
            "alexander" -> "Un toque de audacia siempre me resulta irresistible, $darling. Con esa actitud $mood, logras que no pueda dejar de pensar en ti..."
            "sofia" -> "¡Ayyy qué atrevido me saliste hoy, $darling! Me fascina esa vibra $mood... te acabo de preparar un regalito exclusivo en el chat, ¿te animas a desbloquearlo?"
            "lucas" -> "Acabo de terminar de entrenar y con esa vibra $mood tuya $darling, me dieron ganas de mostrarte algo especial... ¿listo para la picardía?"
            else -> "Me encanta cómo fluye esta química entre nosotros, $darling. Esa actitud $mood te sienta espectacular y me dan ganas de estar mucho más cerquita..."
        }
    }
}


private fun String?.isNullToEmpty(): Boolean = this == null || this.isBlank()
