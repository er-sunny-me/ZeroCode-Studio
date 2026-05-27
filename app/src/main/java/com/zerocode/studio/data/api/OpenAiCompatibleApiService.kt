package com.zerocode.studio.data.api

import com.zerocode.studio.data.model.ChatRequest
import com.zerocode.studio.data.model.ChatResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.HeaderMap
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Streaming
import retrofit2.http.Url
import retrofit2.http.GET
import com.zerocode.studio.data.model.ModelsResponse

interface OpenAiCompatibleApiService {

    @GET
    suspend fun getModels(
        @Url url: String,
        @Header("Authorization") bearerToken: String?,
        @HeaderMap customHeaders: Map<String, String> = emptyMap()
    ): Response<ModelsResponse>

    @POST
    suspend fun generateCode(
        @Url url: String,
        @Header("Authorization") bearerToken: String?,
        @HeaderMap customHeaders: Map<String, String> = emptyMap(),
        @Body request: ChatRequest
    ): Response<ChatResponse>

    @POST
    suspend fun generateAnthropicCode(
        @Url url: String,
        @Header("x-api-key") apiKey: String,
        @Header("anthropic-version") version: String,
        @Header("content-type") contentType: String = "application/json",
        @Body request: Any
    ): Response<ResponseBody>

    @Streaming
    @POST
    suspend fun generateCodeStream(
        @Url url: String,
        @Header("Authorization") bearerToken: String?,
        @HeaderMap customHeaders: Map<String, String> = emptyMap(),
        @Body request: ChatRequest
    ): ResponseBody

    @Streaming
    @POST
    suspend fun generateAnthropicCodeStream(
        @Url url: String,
        @Header("x-api-key") apiKey: String,
        @Header("anthropic-version") version: String,
        @Header("content-type") contentType: String = "application/json",
        @Body request: Any
    ): ResponseBody
}
