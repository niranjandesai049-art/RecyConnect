package com.example.data.repository

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.ByteArrayOutputStream

class AiRepository {
    private val apiKey = BuildConfig.GEMINI_API_KEY

    suspend fun analyzeWasteImage(bitmap: Bitmap): WasteAnalysisResult = withContext(Dispatchers.IO) {
        val prompt = """
            Analyze this image of waste.
            Determine if it is recyclable.
            Provide the material category (e.g., PET Plastic, Cardboard, Glass, Metal, E-waste, General Waste).
            Estimate the quantity or weight (e.g., 2-3 kg, 1 item).
            Provide a confidence score as a percentage (e.g., 94%).
            Provide the recyclability status (e.g., Highly recyclable, Not recyclable).
            
            Return ONLY a valid JSON object with the following fields:
            - category: string
            - quantity: string
            - confidence: double
            - recyclability: string
        """.trimIndent()

        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val base64Image = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)

        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image))
                    )
                )
            ),
            generationConfig = GenerationConfig(
                thinkingConfig = ThinkingConfig(thinkingLevel = "HIGH")
            )
        )

        try {
            val response = RetrofitClient.service.generateProContent(apiKey, request)
            val jsonText = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            // Remove markdown code blocks if present
            val cleanJson = jsonText.replace("```json", "").replace("```", "").trim()
            
            val jsonObject = Json.parseToJsonElement(cleanJson).jsonObject
            WasteAnalysisResult(
                category = jsonObject["category"]?.jsonPrimitive?.content ?: "Unknown",
                quantity = jsonObject["quantity"]?.jsonPrimitive?.content ?: "Unknown",
                confidence = jsonObject["confidence"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0,
                recyclability = jsonObject["recyclability"]?.jsonPrimitive?.content ?: "Unknown"
            )
        } catch (e: Exception) {
            WasteAnalysisResult("Error", "N/A", 0.0, "N/A", e.message)
        }
    }
    suspend fun generateSpeech(text: String): String? = withContext(Dispatchers.IO) {
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = text)))),
            generationConfig = GenerationConfig(
                responseModalities = listOf("AUDIO"),
                speechConfig = SpeechConfig(
                    voiceConfig = VoiceConfig(
                        prebuiltVoiceConfig = PrebuiltVoiceConfig(voiceName = "Puck")
                    )
                )
            )
        )
        try {
            val response = RetrofitClient.service.generateTtsContent(apiKey, request)
            response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.inlineData?.data
        } catch (e: Exception) {
            null
        }
    }
}

data class WasteAnalysisResult(
    val category: String,
    val quantity: String,
    val confidence: Double,
    val recyclability: String,
    val error: String? = null
)
