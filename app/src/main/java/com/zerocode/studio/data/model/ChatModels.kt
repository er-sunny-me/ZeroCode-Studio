package com.zerocode.studio.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ========== NVIDIA NIM API Models ==========

@JsonClass(generateAdapter = true)
data class ChatRequest(
    @Json(name = "model") val model: String = "qwen/qwen2.5-coder-32b-instruct",
    @Json(name = "messages") val messages: List<ChatMessage>,
    @Json(name = "temperature") val temperature: Double = 0.1,
    @Json(name = "top_p") val topP: Double = 0.95,
    @Json(name = "max_tokens") val maxTokens: Int = 4096,
    @Json(name = "stream") val stream: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ChatMessage(
    @Json(name = "role") val role: String,   // "system", "user", "assistant"
    @Json(name = "content") val content: String
)

@JsonClass(generateAdapter = true)
data class ChatResponse(
    @Json(name = "id") val id: String,
    @Json(name = "object") val objectType: String,
    @Json(name = "created") val created: Long,
    @Json(name = "model") val model: String,
    @Json(name = "choices") val choices: List<Choice>,
    @Json(name = "usage") val usage: Usage?
)

@JsonClass(generateAdapter = true)
data class Choice(
    @Json(name = "index") val index: Int,
    @Json(name = "message") val message: ChatMessage?,
    @Json(name = "delta") val delta: Delta?,
    @Json(name = "finish_reason") val finishReason: String?
)

@JsonClass(generateAdapter = true)
data class Delta(
    @Json(name = "role") val role: String?,
    @Json(name = "content") val content: String?
)

@JsonClass(generateAdapter = true)
data class Usage(
    @Json(name = "prompt_tokens") val promptTokens: Int,
    @Json(name = "completion_tokens") val completionTokens: Int,
    @Json(name = "total_tokens") val totalTokens: Int
)

// ========== Generated Project Model ==========

data class GeneratedProject(
    val appTsx: String,
    val packageJson: String,
    val appJson: String,
    val prompt: String
)

// ========== App UI State ==========

sealed class GenerationState {
    object Idle : GenerationState()
    object Loading : GenerationState()
    data class Streaming(val partialCode: String) : GenerationState()
    data class Success(val project: GeneratedProject, val projectId: Long) : GenerationState()
    data class Error(val message: String) : GenerationState()
}
