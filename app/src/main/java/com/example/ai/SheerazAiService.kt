package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.Product
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "SheerazAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val TRY_ON_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class SheerazAiService {

    private val primaryTextModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackTextModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val tryOnImageModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runTextWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryTextModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary text model timed out, switching to fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary text model hit transient failure, switching to fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackTextModel) }
    }

    suspend fun streamCreativeMessage(
        prompt: String,
        onChunk: (String) -> Unit
    ): Result<String> {
        return try {
            val fullText = runTextWithFallback { model ->
                val builder = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        builder.append(delta)
                        onChunk(builder.toString())
                    }
                }
                builder.toString()
            }
            if (fullText.isBlank()) {
                Result.failure(IllegalStateException("AI returned an empty response. Please try again."))
            } else {
                Result.success(fullText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Creative assistant timed out", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Creative assistant failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateVirtualTryOn(
        userPhoto: Bitmap,
        product: Product,
        selectedColor: String,
        selectedSize: String
    ): Result<Bitmap> {
        val regionInstruction = when (product.tryOnCategory.uppercase()) {
            "SUNGLASSES" -> "Place the ${product.name} sunglasses accurately across the bridge of the person's nose and ears, matching head tilt, facial width, lighting reflections, and natural shadows."
            "WATCH" -> "Place the ${product.name} luxury wristwatch naturally onto the person's visible wrist, aligned with wrist angle, skin lighting, and cuff boundary."
            "JEWELLERY" -> "Place the ${product.name} jewellery set naturally around the person's neck/ears, preserving realistic metallic sheen, shadows, and delicate drape against skin and clothing."
            "SHOES" -> "Replace only the person's footwear with the ${product.name} shoes, matching perspective, ground shadows, and realistic proportions."
            "BAG" -> "Style the person naturally carrying or holding the ${product.name} structured leather bag with realistic strap tension and shadows."
            "DRESS" -> "Dress the person naturally in the ${product.name} dress/gown, preserving graceful fabric folds, natural shoulder alignment, waist drape, and lighting consistency."
            "TROUSERS" -> "Replace only the person's lower-body trousers with the ${product.name}, matching posture, leg proportions, creases, and lighting."
            else -> "Dress the person's upper body naturally in the ${product.name}, preserving authentic tailoring, seams, fabric texture, realistic shoulder fit, and natural creases."
        }

        val instruction = buildString {
            append("You are an ultra-realistic luxury fashion AI virtual try-on studio. ")
            append("Edit the provided photograph of this person to realistically try on the following product:\n")
            append("- Product: ${product.name} (${product.category})\n")
            append("- Selected Color: $selectedColor\n")
            append("- Selected Size/Fit: $selectedSize\n")
            append("- Design Details: ${product.description}\n\n")
            append("Placement instruction: $regionInstruction\n\n")
            append("CRITICAL REQUIREMENTS:\n")
            append("1. Strictly preserve the person's exact face, facial features, expression, skin tone, hair, identity, body shape, and pose.\n")
            append("2. Keep the original background, camera angle, and ambient lighting completely unchanged.\n")
            append("3. Match shadows, fabric texture, reflections, and color realism seamlessly.\n")
            append("4. Return only the edited photorealistic image.")
        }

        return try {
            val resultBitmap = withTimeout(TRY_ON_TIMEOUT_MS) {
                val response = tryOnImageModel.generateContent(
                    content {
                        image(userPhoto)
                        text(instruction)
                    }
                )
                response.candidates.firstOrNull()
                    ?.content?.parts
                    ?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()
                    ?.image
            }
            if (resultBitmap != null) {
                Result.success(resultBitmap)
            } else {
                Result.failure(
                    IllegalStateException(
                        "No try-on image was returned by the AI model. Ensure Firebase Blaze billing is active for image generation and try a clearer portrait photo."
                    )
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Virtual try-on timed out after 60s", e)
            Result.failure(IllegalStateException("Virtual try-on timed out after 60 seconds. Please retry with a well-lit photo."))
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "Virtual try-on quota exceeded", e)
            Result.failure(IllegalStateException("AI image generation quota exceeded or Blaze billing plan required. Please check Firebase billing & quota."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Virtual try-on generation failed", e)
            Result.failure(e)
        }
    }
}
