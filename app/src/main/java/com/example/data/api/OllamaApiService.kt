package com.example.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url

interface OllamaApiService {
    @POST
    suspend fun chatCustomUrl(
        @Url url: String,
        @Header("Authorization") authHeader: String?,
        @Body request: OllamaChatRequest
    ): Response<OllamaChatResponse>

    @POST("api/chat")
    suspend fun chat(
        @Header("Authorization") authHeader: String?,
        @Body request: OllamaChatRequest
    ): Response<OllamaChatResponse>
}
