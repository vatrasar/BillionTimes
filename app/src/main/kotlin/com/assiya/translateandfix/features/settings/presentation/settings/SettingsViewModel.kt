package com.assiya.translateandfix.features.settings.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.assiya.translateandfix.R
import com.assiya.translateandfix.core.domain.model.AppSettings
import com.assiya.translateandfix.features.settings.domain.usecase.ObserveCustomWordsUseCase
import com.assiya.translateandfix.features.settings.domain.usecase.ObserveSettingsUseCase
import com.assiya.translateandfix.features.settings.domain.usecase.RemoveCustomWordUseCase
import com.assiya.translateandfix.features.settings.domain.usecase.UpdateSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase,
    private val observeCustomWordsUseCase: ObserveCustomWordsUseCase,
    private val removeCustomWordUseCase: RemoveCustomWordUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<SettingsEffect>()
    val effect: SharedFlow<SettingsEffect> = _effect.asSharedFlow()

    private val _navEffect = MutableSharedFlow<SettingsNavEffect>()
    val navEffect: SharedFlow<SettingsNavEffect> = _navEffect.asSharedFlow()

    private var savedSettings = AppSettings()
    private var isInitialized = false

    init {
        observeSettings()
        observeCustomWords()
    }

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.OnApiKeyChanged -> updateDraft { it.copy(apiKey = event.value) }
            SettingsEvent.OnToggleApiKeyVisibility -> _state.update {
                it.copy(isApiKeyVisible = !it.isApiKeyVisible)
            }
            is SettingsEvent.OnModelIdChanged -> updateDraft { it.copy(modelId = event.value) }
            is SettingsEvent.OnSourceLanguageSelected -> updateDraft {
                it.copy(sourceLanguage = event.language)
            }
            is SettingsEvent.OnTargetLanguageSelected -> updateDraft {
                it.copy(targetLanguage = event.language)
            }
            is SettingsEvent.OnRemoveCustomWord -> viewModelScope.launch {
                removeCustomWordUseCase(event.word)
            }
            SettingsEvent.OnSaveClicked -> handleSaveClicked()
            SettingsEvent.OnBackClicked -> viewModelScope.launch {
                _navEffect.emit(SettingsNavEffect.NavigateBack)
            }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            observeSettingsUseCase().collect { settings ->
                savedSettings = settings
                if (!isInitialized || !_state.value.hasUnsavedChanges) {
                    isInitialized = true
                    _state.update {
                        it.copy(
                            apiKey = settings.apiKey,
                            modelId = settings.modelId,
                            sourceLanguage = settings.sourceLanguage,
                            targetLanguage = settings.targetLanguage,
                            hasUnsavedChanges = false
                        )
                    }
                }
            }
        }
    }

    private fun observeCustomWords() {
        viewModelScope.launch {
            observeCustomWordsUseCase().collect { words ->
                _state.update { it.copy(customWords = words) }
            }
        }
    }

    private fun updateDraft(transform: (SettingsState) -> SettingsState) {
        _state.update { current ->
            val updated = transform(current)
            updated.copy(hasUnsavedChanges = hasChanges(updated))
        }
    }

    private fun hasChanges(draft: SettingsState): Boolean {
        return draft.apiKey.trim() != savedSettings.apiKey.trim() ||
            draft.modelId.trim() != savedSettings.modelId.trim() ||
            draft.sourceLanguage != savedSettings.sourceLanguage ||
            draft.targetLanguage != savedSettings.targetLanguage
    }

    private fun handleSaveClicked() {
        val current = _state.value
        val updatedSettings = AppSettings(
            apiKey = current.apiKey.trim(),
            modelId = current.modelId.trim(),
            sourceLanguage = current.sourceLanguage,
            targetLanguage = current.targetLanguage
        )

        viewModelScope.launch {
            updateSettingsUseCase.updateApiKey(updatedSettings.apiKey)
            updateSettingsUseCase.updateModelId(updatedSettings.modelId)
            updateSettingsUseCase.updateSourceLanguage(updatedSettings.sourceLanguage)
            updateSettingsUseCase.updateTargetLanguage(updatedSettings.targetLanguage)
            savedSettings = updatedSettings
            _state.update { it.copy(hasUnsavedChanges = false) }
            _effect.emit(SettingsEffect.ShowSnackbar(R.string.settings_saved_snackbar))
        }
    }
}
