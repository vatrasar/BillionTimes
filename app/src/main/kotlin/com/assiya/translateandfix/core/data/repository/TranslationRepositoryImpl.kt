package com.assiya.translateandfix.core.data.repository

import com.assiya.translateandfix.core.config.AppConstants
import com.assiya.translateandfix.core.data.remote.LiteralTranslationPromptBuilder
import com.assiya.translateandfix.core.data.remote.OpenRouterApi
import com.assiya.translateandfix.core.data.remote.dto.ChatCompletionRequestDTO
import com.assiya.translateandfix.core.data.remote.dto.ChatCompletionResponseDTO
import com.assiya.translateandfix.core.data.remote.dto.ReasoningDTO
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.TranslationResult
import com.assiya.translateandfix.core.domain.repository.TranslationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import retrofit2.Response
import javax.inject.Inject

class TranslationRepositoryImpl @Inject constructor(
    private val openRouterApi: OpenRouterApi,
    private val promptBuilder: LiteralTranslationPromptBuilder,
    private val json: Json
) : TranslationRepository {

    /**
     * Translates [text] strictly literally from [sourceLanguage] to [targetLanguage] via
     * OpenRouter, disabling reasoning by default and retrying once without the reasoning field if
     * the selected model rejects it.
     *
     * Invoked by: TranslateTextUseCase.
     */
    override suspend fun translateLiterally(
        text: String,
        sourceLanguage: SupportedLanguage,
        targetLanguage: SupportedLanguage,
        apiKey: String,
        modelId: String
    ): TranslationResult {
        if (sourceLanguage == targetLanguage) return TranslationResult.SkippedSameLanguage
        if (apiKey.isBlank()) return TranslationResult.MissingApiKey
        if (text.isBlank()) return TranslationResult.Success("")

        val resolvedModel = modelId.trim().ifBlank { AppConstants.DEFAULT_OPENROUTER_MODEL }
        val messages = promptBuilder.buildMessages(text, sourceLanguage, targetLanguage)
        val authHeader = "Bearer ${apiKey.trim()}"

        return withContext(Dispatchers.IO) {
            executeTranslationRequest(authHeader, resolvedModel, messages)
        }
    }

    private suspend fun executeTranslationRequest(
        authHeader: String,
        modelId: String,
        messages: List<com.assiya.translateandfix.core.data.remote.dto.ChatMessageDTO>
    ): TranslationResult {
        return try {
            val initialRequest = ChatCompletionRequestDTO(
                model = modelId,
                messages = messages,
                reasoning = ReasoningDTO(effort = AppConstants.REASONING_EFFORT_NONE)
            )
            val initialResponse = openRouterApi.createChatCompletion(authHeader, initialRequest)
            handleInitialResponse(initialResponse, authHeader, modelId, messages)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            TranslationResult.Error(e.message ?: "Network error while translating")
        }
    }

    private suspend fun handleInitialResponse(
        response: Response<ChatCompletionResponseDTO>,
        authHeader: String,
        modelId: String,
        messages: List<com.assiya.translateandfix.core.data.remote.dto.ChatMessageDTO>
    ): TranslationResult {
        if (response.isSuccessful) {
            return parseSuccessBody(response.body())
        }

        val rawError = response.errorBody()?.string().orEmpty()
        if (response.code() == 400 && isReasoningUnsupportedError(rawError)) {
            val fallbackRequest = ChatCompletionRequestDTO(
                model = modelId,
                messages = messages,
                reasoning = null
            )
            val fallbackResponse = openRouterApi.createChatCompletion(authHeader, fallbackRequest)
            return if (fallbackResponse.isSuccessful) {
                parseSuccessBody(fallbackResponse.body())
            } else {
                val fallbackError = fallbackResponse.errorBody()?.string().orEmpty()
                TranslationResult.Error(extractErrorMessage(fallbackResponse.code(), fallbackError))
            }
        }

        return TranslationResult.Error(extractErrorMessage(response.code(), rawError))
    }

    private fun parseSuccessBody(body: ChatCompletionResponseDTO?): TranslationResult {
        val content = body?.choices?.firstOrNull()?.message?.content?.trim()
        if (!content.isNullOrEmpty()) {
            return TranslationResult.Success(content)
        }
        val apiError = body?.error?.message
        return TranslationResult.Error(apiError ?: "Empty response from OpenRouter")
    }

    private fun isReasoningUnsupportedError(rawError: String): Boolean {
        val lower = rawError.lowercase()
        return lower.contains("reasoning") || lower.contains("effort")
    }

    private fun extractErrorMessage(httpCode: Int, rawError: String): String {
        val parsedMessage = runCatching {
            json.decodeFromString<ChatCompletionResponseDTO>(rawError).error?.message
        }.getOrNull()

        return parsedMessage?.takeIf { it.isNotBlank() }
            ?: "OpenRouter request failed (HTTP $httpCode)"
    }
}
