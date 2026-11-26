package com.assiya.translateandfix.core.data.repository

import com.assiya.translateandfix.core.data.local.datastore.SettingsDataStore
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.AppSettings
import com.assiya.translateandfix.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : SettingsRepository {

    /**
     * Observes persisted settings from DataStore.
     *
     * Invoked by: ObserveSettingsUseCase, TranslateTextUseCase, EditorViewModel.
     */
    override fun observeSettings(): Flow<AppSettings> {
        return settingsDataStore.settingsFlow
    }

    /**
     * Persists the OpenRouter API key.
     *
     * Invoked by: UpdateSettingsUseCase.
     */
    override suspend fun updateApiKey(apiKey: String) {
        settingsDataStore.updateApiKey(apiKey)
    }

    /**
     * Persists the OpenRouter model identifier.
     *
     * Invoked by: UpdateSettingsUseCase.
     */
    override suspend fun updateModelId(modelId: String) {
        settingsDataStore.updateModelId(modelId)
    }

    /**
     * Persists the source language.
     *
     * Invoked by: UpdateSettingsUseCase.
     */
    override suspend fun updateSourceLanguage(language: SupportedLanguage) {
        settingsDataStore.updateSourceLanguage(language)
    }

    /**
     * Persists the target language.
     *
     * Invoked by: UpdateSettingsUseCase.
     */
    override suspend fun updateTargetLanguage(language: SupportedLanguage) {
        settingsDataStore.updateTargetLanguage(language)
    }
}
