package com.assiya.translateandfix.coreTests

import com.assiya.translateandfix.core.data.remote.LiteralTranslationPromptBuilder
import com.assiya.translateandfix.core.data.remote.OpenRouterApi
import com.assiya.translateandfix.core.data.remote.WritingFeedbackPromptBuilder
import com.assiya.translateandfix.core.data.remote.dto.ChatChoiceDTO
import com.assiya.translateandfix.core.data.remote.dto.ChatChoiceMessageDTO
import com.assiya.translateandfix.core.data.remote.dto.ChatCompletionRequestDTO
import com.assiya.translateandfix.core.data.remote.dto.ChatCompletionResponseDTO
import com.assiya.translateandfix.core.data.repository.TranslationRepositoryImpl
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.TranslationResult
import com.assiya.translateandfix.core.domain.model.WritingFeedbackResult
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.Response

class TranslationRepositoryImplTest {

    private val openRouterApi: OpenRouterApi = mockk()
    private val promptBuilder = LiteralTranslationPromptBuilder()
    private val writingFeedbackPromptBuilder = WritingFeedbackPromptBuilder()
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private val repository = TranslationRepositoryImpl(
        openRouterApi,
        promptBuilder,
        writingFeedbackPromptBuilder,
        json
    )

    @Test
    fun translateLiterally_whenSourceEqualsTarget_returnsSkippedSameLanguage() = runTest {
        val result = repository.translateLiterally(
            text = "Hello world",
            sourceLanguage = SupportedLanguage.ENGLISH,
            targetLanguage = SupportedLanguage.ENGLISH,
            apiKey = "sk-test",
            modelId = "google/gemini-2.5-flash-lite"
        )

        assertThat(result).isEqualTo(TranslationResult.SkippedSameLanguage)
        coVerify(exactly = 0) { openRouterApi.createChatCompletion(any(), any()) }
    }

    @Test
    fun translateLiterally_whenApiKeyIsBlank_returnsMissingApiKey() = runTest {
        val result = repository.translateLiterally(
            text = "Hello world",
            sourceLanguage = SupportedLanguage.ENGLISH,
            targetLanguage = SupportedLanguage.POLISH,
            apiKey = "   ",
            modelId = "google/gemini-2.5-flash-lite"
        )

        assertThat(result).isEqualTo(TranslationResult.MissingApiKey)
        coVerify(exactly = 0) { openRouterApi.createChatCompletion(any(), any()) }
    }

    @Test
    fun translateLiterally_whenModelRejectsReasoningParam_retriesWithoutReasoningAndSucceeds() = runTest {
        val errorJson = """{"error":{"message":"Reasoning is mandatory for this model","code":400}}"""
        val errorResponse = Response.error<ChatCompletionResponseDTO>(
            400,
            errorJson.toResponseBody("application/json".toMediaType())
        )
        val successResponse = Response.success(
            ChatCompletionResponseDTO(
                choices = listOf(ChatChoiceDTO(ChatChoiceMessageDTO(content = "Cześć świecie")))
            )
        )

        coEvery {
            openRouterApi.createChatCompletion(
                any(),
                match<ChatCompletionRequestDTO> { it.reasoning != null }
            )
        } returns errorResponse
        coEvery {
            openRouterApi.createChatCompletion(
                any(),
                match<ChatCompletionRequestDTO> { it.reasoning == null }
            )
        } returns successResponse

        val result = repository.translateLiterally(
            text = "Hello world",
            sourceLanguage = SupportedLanguage.ENGLISH,
            targetLanguage = SupportedLanguage.POLISH,
            apiKey = "sk-test",
            modelId = "some/reasoning-model"
        )

        assertThat(result).isEqualTo(TranslationResult.Success("Cześć świecie"))
        coVerify(exactly = 2) { openRouterApi.createChatCompletion(any(), any()) }
    }

    @Test
    fun improveWriting_whenApiKeyIsBlank_returnsMissingApiKey() = runTest {
        val result = repository.improveWriting(
            text = "I am working here since two years.",
            userDoubt = "Not sure about since",
            sourceLanguage = SupportedLanguage.ENGLISH,
            apiKey = " ",
            modelId = "openai/gpt-6-luna"
        )

        assertThat(result).isEqualTo(WritingFeedbackResult.MissingApiKey)
        coVerify(exactly = 0) { openRouterApi.createChatCompletion(any(), any()) }
    }

    @Test
    fun improveWriting_whenValidResponseReturned_returnsImprovedText() = runTest {
        coEvery { openRouterApi.createChatCompletion(any(), any()) } returns Response.success(
            ChatCompletionResponseDTO(
                choices = listOf(
                    ChatChoiceDTO(ChatChoiceMessageDTO(content = "I have been working here for two years."))
                )
            )
        )

        val result = repository.improveWriting(
            text = "I am working here since two years.",
            userDoubt = "Czy 'since' pasuje?",
            sourceLanguage = SupportedLanguage.ENGLISH,
            apiKey = "sk-test",
            modelId = "openai/gpt-6-luna"
        )

        assertThat(result).isEqualTo(
            WritingFeedbackResult.Success("I have been working here for two years.")
        )
    }
}
