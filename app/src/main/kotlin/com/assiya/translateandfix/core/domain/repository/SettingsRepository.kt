package com.assiya.translateandfix.core.domain.repository

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    /**
     * Observes the persisted application settings as a reactive stream.
     *
     * Invoked by: ObserveSettingsUseCase, TranslateTextUseCase, EditorViewModel.
     */
    fun observeSettings(): Flow<AppSettings>

    /**
     * Updates the persisted OpenRouter API key.
     *
     * Invoked by: UpdateSettingsUseCase.
     */
    suspend fun updateApiKey(apiKey: String)

    /**
     * Updates the persisted OpenRouter model identifier.
     *
     * Invoked by: UpdateSettingsUseCase.
     */
    suspend fun updateModelId(modelId: String)

    /**
     * Updates the selected source language for spell checking and translation.
     *
     * Invoked by: UpdateSettingsUseCase.
     */
    suspend fun updateSourceLanguage(language: SupportedLanguage)

    /**
     * Updates the selected target language for literal translation.
     *
     * Invoked by: UpdateSettingsUseCase.
     */
    suspend fun updateTargetLanguage(language: SupportedLanguage)
}
