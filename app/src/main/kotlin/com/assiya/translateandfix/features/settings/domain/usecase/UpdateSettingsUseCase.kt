package com.assiya.translateandfix.features.settings.domain.usecase

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.repository.SettingsRepository
import javax.inject.Inject

/**
 * Persists updates to the OpenRouter API key, model identifier, and source/target languages.
 *
 * Invoked by: SettingsViewModel.
 */
class UpdateSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {

    suspend fun updateApiKey(apiKey: String) = settingsRepository.updateApiKey(apiKey)

    suspend fun updateModelId(modelId: String) = settingsRepository.updateModelId(modelId)

    suspend fun updateSourceLanguage(language: SupportedLanguage) =
        settingsRepository.updateSourceLanguage(language)

    suspend fun updateTargetLanguage(language: SupportedLanguage) =
        settingsRepository.updateTargetLanguage(language)
}
