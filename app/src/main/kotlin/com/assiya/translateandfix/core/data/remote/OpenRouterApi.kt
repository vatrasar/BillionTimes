package com.assiya.translateandfix.core.data.remote

import com.assiya.translateandfix.core.config.AppConstants
import com.assiya.translateandfix.core.data.remote.dto.ChatCompletionRequestDTO
import com.assiya.translateandfix.core.data.remote.dto.ChatCompletionResponseDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

interface OpenRouterApi {

    @Headers(
        "Content-Type: application/json",
        "X-Title: ${AppConstants.OPENROUTER_APP_TITLE}"
    )
    @POST("chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: ChatCompletionRequestDTO
    ): Response<ChatCompletionResponseDTO>
}
