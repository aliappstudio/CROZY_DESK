package com.example

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiFocusCoach"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface AiCoachState {
    data object Idle : AiCoachState
    data object Loading : AiCoachState
    data class Success(val goal: String, val steps: List<String>) : AiCoachState
    data class Error(val goal: String, val message: String) : AiCoachState
}

class AiFocusCoach {

    private val stepsSchema = Schema.obj(
        properties = mapOf(
            "steps" to Schema.array(
                items = Schema.string(description = "One concrete 25-minute cozy micro-step"),
                description = "Exactly 3 actionable micro-steps for the user's goal"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = stepsSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun breakDownGoal(goal: String): AiCoachState {
        val cleanGoal = goal.trim()
        if (cleanGoal.isBlank()) {
            return AiCoachState.Error("", "Enter a task or goal to break down.")
        }

        val prompt = """
            You are a warm, gentle Focus Coach. Break this goal into exactly 3 tiny, concrete, encouraging micro-steps that each fit comfortably into one 25-minute Pomodoro session. Keep each step concise (under 14 words).
            Goal: "$cleanGoal"
        """.trimIndent()

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return AiCoachState.Error(cleanGoal, "Gemini returned an empty response.")
            }

            val json = JSONObject(jsonString)
            val stepsArray = json.getJSONArray("steps")
            val parsed = (0 until stepsArray.length())
                .map { stepsArray.getString(it).trim() }
                .filter { it.isNotEmpty() }
                .take(3)

            if (parsed.isEmpty()) {
                AiCoachState.Error(cleanGoal, "No steps returned by Gemini.")
            } else {
                AiCoachState.Success(cleanGoal, parsed)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Break Down Task timed out after fallback", e)
            AiCoachState.Error(cleanGoal, "Request timed out. Check your connection or try offline template.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Break Down Task failed", e)
            AiCoachState.Error(cleanGoal, e.localizedMessage ?: "AI Coach unavailable right now.")
        }
    }

    fun offlineTemplateSteps(goal: String): List<String> {
        val clean = goal.trim().ifEmpty { "your task" }
        return listOf(
            "Outline the first tiny 10-minute step for \"$clean\"",
            "Focus on the core draft or action for \"$clean\" (25m)",
            "Review, polish, and wrap up \"$clean\""
        )
    }
}
