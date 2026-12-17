package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class OllamaClient(
    private var customBaseUrl: String? = null,
    private var customApiKey: String? = null,
    private var customModel: String? = null
) {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private fun getEffectiveBaseUrl(): String {
        val configured = customBaseUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: runCatching { BuildConfig.OLLAMA_API_BASE_URL }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
            ?: "https://ollama.com"
        return if (configured.endsWith("/")) configured else "$configured/"
    }

    private fun getEffectiveApiKey(): String {
        return customApiKey?.trim()?.takeIf { it.isNotEmpty() }
            ?: runCatching { BuildConfig.OLLAMA_API_KEY }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
            ?: ""
    }

    fun getEffectiveModel(): String {
        return customModel?.trim()?.takeIf { it.isNotEmpty() }
            ?: runCatching { BuildConfig.OLLAMA_MODEL }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
            ?: "deepseek-v4.1-flash"
    }

    fun isApiKeyConfigured(): Boolean {
        val key = getEffectiveApiKey()
        return key.isNotEmpty() && !key.equals("YOUR_OLLAMA_API_KEY_HERE", ignoreCase = true)
    }

    private fun createService(baseUrl: String): OllamaApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        return retrofit.create(OllamaApiService::class.java)
    }

    suspend fun testConnection(
        testBaseUrl: String? = null,
        testApiKey: String? = null,
        testModel: String? = null
    ): ConnectionTestResult = withContext(Dispatchers.IO) {
        val baseUrl = (testBaseUrl ?: getEffectiveBaseUrl()).let { if (it.endsWith("/")) it else "$it/" }
        val apiKey = testApiKey ?: getEffectiveApiKey()
        val model = testModel ?: getEffectiveModel()

        val service = createService(baseUrl)
        val startTime = System.currentTimeMillis()

        val request = OllamaChatRequest(
            model = model,
            messages = listOf(
                OllamaMessage(
                    role = "user",
                    content = "Ping test for Algebrain South African CAPS Math Question Studio. Respond with 'PONG: CAPS Math Ready' only."
                )
            ),
            stream = false
        )

        val authHeader = if (apiKey.isNotEmpty() && !apiKey.equals("YOUR_OLLAMA_API_KEY_HERE", ignoreCase = true)) {
            "Bearer $apiKey"
        } else null

        try {
            val response = service.chat(authHeader, request)
            val latency = System.currentTimeMillis() - startTime

            if (response.isSuccessful) {
                val body = response.body()
                val content = body?.message?.content ?: "Connected successfully"
                ConnectionTestResult.Success(
                    model = body?.model ?: model,
                    latencyMs = latency,
                    endpoint = baseUrl,
                    responseSnippet = content.trim()
                )
            } else {
                when (response.code()) {
                    401, 403 -> {
                        ConnectionTestResult.AuthFailure(
                            message = "Authentication Failed (${response.code()}): Invalid or missing Ollama Cloud API key. Please check your key in the Secrets panel or Settings.",
                            statusCode = response.code()
                        )
                    }
                    404 -> {
                        ConnectionTestResult.ModelNotFound(
                            model = model,
                            message = "Endpoint or Model not found (${response.code()}). Verify model '$model' is deployed on your Ollama account."
                        )
                    }
                    else -> {
                        ConnectionTestResult.ServerError(
                            statusCode = response.code(),
                            message = "Ollama server returned HTTP ${response.code()}: ${response.errorBody()?.string()?.take(200) ?: response.message()}"
                        )
                    }
                }
            }
        } catch (e: SocketTimeoutException) {
            ConnectionTestResult.NetworkFailure(
                message = "Connection timed out after 30 seconds. Verify that Ollama Cloud or your proxy is reachable.",
                isTimeout = true
            )
        } catch (e: UnknownHostException) {
            ConnectionTestResult.NetworkFailure(
                message = "Network error: Unable to resolve host '${baseUrl}'. Check your internet connection.",
                isTimeout = false
            )
        } catch (e: IOException) {
            ConnectionTestResult.NetworkFailure(
                message = "Network I/O error: ${e.localizedMessage ?: "Connection reset or refused."}",
                isTimeout = false
            )
        } catch (e: Exception) {
            ConnectionTestResult.ServerError(
                statusCode = 0,
                message = "Unexpected error connecting to Ollama: ${e.localizedMessage}"
            )
        }
    }

    suspend fun generateMathContent(
        systemPrompt: String,
        userPrompt: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val baseUrl = getEffectiveBaseUrl()
        val apiKey = getEffectiveApiKey()
        val model = getEffectiveModel()

        val service = createService(baseUrl)
        val authHeader = if (apiKey.isNotEmpty() && !apiKey.equals("YOUR_OLLAMA_API_KEY_HERE", ignoreCase = true)) {
            "Bearer $apiKey"
        } else null

        val request = OllamaChatRequest(
            model = model,
            messages = listOf(
                OllamaMessage(role = "system", content = systemPrompt),
                OllamaMessage(role = "user", content = userPrompt)
            ),
            stream = false,
            options = mapOf(
                "temperature" to 0.2, // Low temperature for mathematical precision and correctness
                "top_p" to 0.95
            )
        )

        try {
            val response = service.chat(authHeader, request)
            if (response.isSuccessful) {
                val content = response.body()?.message?.content
                if (!content.isNullOrBlank()) {
                    Result.success(content)
                } else {
                    Result.failure(IOException("Empty response received from Ollama model ($model)"))
                }
            } else {
                val err = response.errorBody()?.string() ?: response.message()
                Result.failure(IOException("Ollama request failed [HTTP ${response.code()}]: $err"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun updateConfig(baseUrl: String?, apiKey: String?, model: String?) {
        this.customBaseUrl = baseUrl
        this.customApiKey = apiKey
        this.customModel = model
    }
}
