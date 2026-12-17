package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OllamaMessage(
    @Json(name = "role") val role: String,
    @Json(name = "content") val content: String
)

@JsonClass(generateAdapter = true)
data class OllamaChatRequest(
    @Json(name = "model") val model: String,
    @Json(name = "messages") val messages: List<OllamaMessage>,
    @Json(name = "stream") val stream: Boolean = false,
    @Json(name = "format") val format: String? = null,
    @Json(name = "options") val options: Map<String, Any>? = null
)

@JsonClass(generateAdapter = true)
data class OllamaChatResponse(
    @Json(name = "model") val model: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "message") val message: OllamaMessage? = null,
    @Json(name = "done") val done: Boolean? = true,
    @Json(name = "total_duration") val totalDuration: Long? = null,
    @Json(name = "eval_count") val evalCount: Int? = null,
    @Json(name = "error") val error: String? = null
)

sealed class ConnectionTestResult {
    data class Success(
        val model: String,
        val latencyMs: Long,
        val endpoint: String,
        val responseSnippet: String
    ) : ConnectionTestResult()

    data class AuthFailure(
        val message: String,
        val statusCode: Int = 401
    ) : ConnectionTestResult()

    data class NetworkFailure(
        val message: String,
        val isTimeout: Boolean = false
    ) : ConnectionTestResult()

    data class ModelNotFound(
        val model: String,
        val message: String
    ) : ConnectionTestResult()

    data class ServerError(
        val statusCode: Int,
        val message: String
    ) : ConnectionTestResult()
}
