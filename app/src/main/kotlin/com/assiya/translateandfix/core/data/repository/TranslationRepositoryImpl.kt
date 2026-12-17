package com.assiya.translateandfix.core.data.repository

import com.assiya.translateandfix.core.config.AppConstants
import com.assiya.translateandfix.core.data.remote.LiteralTranslationPromptBuilder
import com.assiya.translateandfix.core.data.remote.OpenRouterApi
import com.assiya.translateandfix.core.data.remote.WritingFeedbackPromptBuilder
import com.assiya.translateandfix.core.data.remote.dto.ChatCompletionRequestDTO
import com.assiya.translateandfix.core.data.remote.dto.ChatCompletionResponseDTO
import com.assiya.translateandfix.core.data.remote.dto.ChatMessageDTO
import com.assiya.translateandfix.core.data.remote.dto.ReasoningDTO
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.TranslationResult
import com.assiya.translateandfix.core.domain.model.WritingFeedbackResult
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
    private val writingFeedbackPromptBuilder: WritingFeedbackPromptBuilder,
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

        val resolvedModel = resolveModel(modelId)
        val messages = promptBuilder.buildMessages(text, sourceLanguage, targetLanguage)
        val authHeader = buildAuthHeader(apiKey)

        return when (val outcome = executeCompletion(authHeader, resolvedModel, messages)) {
            is CompletionOutcome.Success -> TranslationResult.Success(outcome.content)
            is CompletionOutcome.Error -> TranslationResult.Error(outcome.message)
        }
    }

    /**
     * Rewrites [text] in [sourceLanguage] for naturalness and grammar via OpenRouter, addressing
     * [userDoubt] and returning only the improved text.
     *
     * Invoked by: ImproveWritingUseCase.
     */
    override suspend fun improveWriting(
        text: String,
        userDoubt: String,
        sourceLanguage: SupportedLanguage,
        apiKey: String,
        modelId: String
    ): WritingFeedbackResult {
        if (apiKey.isBlank()) return WritingFeedbackResult.MissingApiKey
        if (text.isBlank()) return WritingFeedbackResult.Success("")

        val resolvedModel = resolveModel(modelId)
        val messages = writingFeedbackPromptBuilder.buildMessages(
            text = text,
            userDoubt = userDoubt,
            sourceLanguage = sourceLanguage
        )
        val authHeader = buildAuthHeader(apiKey)

        return when (val outcome = executeCompletion(authHeader, resolvedModel, messages)) {
            is CompletionOutcome.Success -> WritingFeedbackResult.Success(outcome.content)
            is CompletionOutcome.Error -> WritingFeedbackResult.Error(outcome.message)
        }
    }

    private suspend fun executeCompletion(
        authHeader: String,
        modelId: String,
        messages: List<ChatMessageDTO>
    ): CompletionOutcome {
        return withContext(Dispatchers.IO) {
            try {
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
                CompletionOutcome.Error(e.message ?: "Network error while contacting OpenRouter")
            }
        }
    }

    private suspend fun handleInitialResponse(
        response: Response<ChatCompletionResponseDTO>,
        authHeader: String,
        modelId: String,
        messages: List<ChatMessageDTO>
    ): CompletionOutcome {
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
                CompletionOutcome.Error(extractErrorMessage(fallbackResponse.code(), fallbackError))
            }
        }

        return CompletionOutcome.Error(extractErrorMessage(response.code(), rawError))
    }

    private fun parseSuccessBody(body: ChatCompletionResponseDTO?): CompletionOutcome {
        val content = body?.choices?.firstOrNull()?.message?.content?.trim()
        if (!content.isNullOrEmpty()) {
            return CompletionOutcome.Success(content)
        }
        val apiError = body?.error?.message
        return CompletionOutcome.Error(apiError ?: "Empty response from OpenRouter")
    }

    private fun resolveModel(modelId: String): String {
        return modelId.trim().ifBlank { AppConstants.DEFAULT_OPENROUTER_MODEL }
    }

    private fun buildAuthHeader(apiKey: String): String {
        return "Bearer ${apiKey.trim()}"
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

    private sealed interface CompletionOutcome {
        data class Success(val content: String) : CompletionOutcome
        data class Error(val message: String) : CompletionOutcome
    }
}
