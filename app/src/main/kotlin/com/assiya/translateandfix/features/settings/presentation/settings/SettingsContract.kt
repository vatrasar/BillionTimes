package com.assiya.translateandfix.features.settings.presentation.settings

import androidx.compose.runtime.Immutable
import com.assiya.translateandfix.core.config.AppConstants
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.CustomWord

sealed class SettingsNavEffect {
    data object NavigateBack : SettingsNavEffect()
}

sealed class SettingsEffect {
    data class ShowSnackbar(val messageResId: Int) : SettingsEffect()
}

sealed class SettingsEvent {
    data class OnApiKeyChanged(val value: String) : SettingsEvent()
    data object OnToggleApiKeyVisibility : SettingsEvent()
    data class OnModelIdChanged(val value: String) : SettingsEvent()
    data class OnSourceLanguageSelected(val language: SupportedLanguage) : SettingsEvent()
    data class OnTargetLanguageSelected(val language: SupportedLanguage) : SettingsEvent()
    data class OnRemoveCustomWord(val word: CustomWord) : SettingsEvent()
    data object OnSaveClicked : SettingsEvent()
    data object OnBackClicked : SettingsEvent()
}

@Immutable
data class SettingsState(
    val apiKey: String = "",
    val isApiKeyVisible: Boolean = false,
    val modelId: String = AppConstants.DEFAULT_OPENROUTER_MODEL,
    val sourceLanguage: SupportedLanguage = SupportedLanguage.ENGLISH,
    val targetLanguage: SupportedLanguage = SupportedLanguage.POLISH,
    val customWords: List<CustomWord> = emptyList(),
    val hasUnsavedChanges: Boolean = false
) {
    val isSameLanguage: Boolean
        get() = sourceLanguage == targetLanguage
}
