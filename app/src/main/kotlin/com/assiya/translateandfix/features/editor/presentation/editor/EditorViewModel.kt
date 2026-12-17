package com.assiya.translateandfix.features.editor.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.assiya.translateandfix.R
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.AppSettings
import com.assiya.translateandfix.core.domain.model.MisspelledWord
import com.assiya.translateandfix.core.domain.model.TranslationResult
import com.assiya.translateandfix.core.domain.model.WritingFeedbackResult
import com.assiya.translateandfix.core.domain.repository.SettingsRepository
import com.assiya.translateandfix.features.editor.domain.usecase.AddCustomWordUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.ApplyWordReplacementUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.CheckTextUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.ImproveWritingUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.PreloadSpellCheckUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.TranslateTextUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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
class EditorViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val checkTextUseCase: CheckTextUseCase,
    private val preloadSpellCheckUseCase: PreloadSpellCheckUseCase,
    private val translateTextUseCase: TranslateTextUseCase,
    private val applyWordReplacementUseCase: ApplyWordReplacementUseCase,
    private val addCustomWordUseCase: AddCustomWordUseCase,
    private val improveWritingUseCase: ImproveWritingUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<EditorEffect>()
    val effect: SharedFlow<EditorEffect> = _effect.asSharedFlow()

    private val _navEffect = MutableSharedFlow<EditorNavEffect>()
    val navEffect: SharedFlow<EditorNavEffect> = _navEffect.asSharedFlow()

    private var currentSettings = AppSettings()
    private var lastPreloadedLanguage: SupportedLanguage? = null
    private var spellCheckJob: Job? = null
    private var translationJob: Job? = null
    private var writingFeedbackJob: Job? = null

    init {
        observeSettings()
    }

    fun onEvent(event: EditorEvent) {
        when (event) {
            is EditorEvent.OnTextChanged -> handleTextChanged(event.value)
            is EditorEvent.OnPasteText -> handlePasteText(event.clipboardText)
            EditorEvent.OnClearTextClicked -> handleClearText()
            EditorEvent.OnCopyTextClicked -> handleCopyText(_state.value.text)
            is EditorEvent.OnCopyTranslationClicked -> handleCopyText(event.text)
            EditorEvent.OnCheckClicked -> handleCheckClicked()
            EditorEvent.OnRetranslateClicked -> handleRetranslateClicked()
            EditorEvent.OnSwitchToEditMode -> handleSwitchToEditMode()
            is EditorEvent.OnWordSelected -> handleWordSelected(event.word)
            EditorEvent.OnDismissWordSheet -> handleDismissWordSheet()
            is EditorEvent.OnApplyWordFix -> handleApplyWordFix(event.replacement)
            is EditorEvent.OnIgnoreWordOnce -> handleIgnoreWordOnce(event.word)
            is EditorEvent.OnAddWordToDictionary -> handleAddWordToDictionary(event.word)
            is EditorEvent.OnDoubtChanged -> handleDoubtChanged(event.value)
            EditorEvent.OnToggleDoubtInput -> handleToggleDoubtInput()
            EditorEvent.OnImproveWritingClicked -> handleImproveWritingClicked()
            EditorEvent.OnSettingsClicked -> emitNavEffect(EditorNavEffect.NavigateToSettings)
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.observeSettings().collect { settings ->
                currentSettings = settings
                _state.update {
                    it.copy(
                        sourceLanguage = settings.sourceLanguage,
                        targetLanguage = settings.targetLanguage
                    )
                }
                if (lastPreloadedLanguage != settings.sourceLanguage) {
                    lastPreloadedLanguage = settings.sourceLanguage
                    launch { preloadSpellCheckUseCase(settings.sourceLanguage) }
                }
            }
        }
    }

    private fun handleTextChanged(value: String) {
        _state.update {
            it.copy(
                text = value,
                misspelledWords = emptyList(),
                ignoredWordsInSession = emptySet()
            )
        }
    }

    private fun handlePasteText(clipboardText: String?) {
        if (clipboardText.isNullOrBlank()) {
            emitEffect(EditorEffect.ShowSnackbar(R.string.editor_clipboard_empty_snackbar))
            return
        }
        _state.update {
            it.copy(
                text = clipboardText,
                misspelledWords = emptyList(),
                ignoredWordsInSession = emptySet(),
                translationText = null,
                translationError = null,
                isMissingApiKey = false,
                isTranslationStale = false
            )
        }
    }

    private fun handleClearText() {
        spellCheckJob?.cancel()
        translationJob?.cancel()
        writingFeedbackJob?.cancel()
        _state.update {
            it.copy(
                text = "",
                mode = EditorMode.EDIT,
                misspelledWords = emptyList(),
                ignoredWordsInSession = emptySet(),
                selectedMisspelledWord = null,
                isCheckingSpelling = false,
                isTranslating = false,
                translationText = null,
                translationError = null,
                isMissingApiKey = false,
                isTranslationStale = false,
                userDoubt = "",
                isDoubtExpanded = false,
                isImprovingWriting = false,
                improvedText = null,
                writingFeedbackError = null,
                isWritingFeedbackMissingApiKey = false
            )
        }
    }

    private fun handleCopyText(textToCopy: String) {
        if (textToCopy.isBlank()) return
        emitEffect(EditorEffect.CopyToClipboard(textToCopy))
        emitEffect(EditorEffect.ShowSnackbar(R.string.editor_copied_snackbar))
    }

    private fun handleCheckClicked() {
        val currentText = _state.value.text
        if (currentText.isBlank()) {
            emitEffect(EditorEffect.ShowSnackbar(R.string.editor_empty_text_snackbar))
            return
        }

        _state.update {
            it.copy(
                mode = EditorMode.VERIFY,
                selectedMisspelledWord = null,
                isTranslationStale = false
            )
        }
        runSpellCheck(currentText)
        runTranslation(currentText)
    }

    private fun handleRetranslateClicked() {
        val currentText = _state.value.text
        if (currentText.isBlank()) return
        _state.update { it.copy(isTranslationStale = false) }
        runTranslation(currentText)
    }

    private fun handleSwitchToEditMode() {
        _state.update {
            it.copy(
                mode = EditorMode.EDIT,
                selectedMisspelledWord = null
            )
        }
    }

    private fun handleWordSelected(word: MisspelledWord) {
        _state.update { it.copy(selectedMisspelledWord = word) }
    }

    private fun handleDismissWordSheet() {
        _state.update { it.copy(selectedMisspelledWord = null) }
    }

    private fun handleApplyWordFix(replacement: String) {
        val selected = _state.value.selectedMisspelledWord ?: return
        val updatedText = applyWordReplacementUseCase(_state.value.text, selected, replacement)
        val hasTranslation = !_state.value.isSameLanguage &&
            (_state.value.translationText != null || _state.value.translationError != null)

        _state.update {
            it.copy(
                text = updatedText,
                selectedMisspelledWord = null,
                isTranslationStale = hasTranslation
            )
        }
        runSpellCheck(updatedText)
    }

    private fun handleIgnoreWordOnce(word: String) {
        val updatedIgnored = _state.value.ignoredWordsInSession + word.lowercase()
        _state.update {
            it.copy(
                ignoredWordsInSession = updatedIgnored,
                selectedMisspelledWord = null
            )
        }
        runSpellCheck(_state.value.text)
    }

    private fun handleAddWordToDictionary(word: String) {
        val language = currentSettings.sourceLanguage
        _state.update { it.copy(selectedMisspelledWord = null) }
        viewModelScope.launch {
            addCustomWordUseCase(word, language)
            runSpellCheck(_state.value.text)
        }
    }

    private fun handleDoubtChanged(value: String) {
        _state.update { it.copy(userDoubt = value) }
    }

    private fun handleToggleDoubtInput() {
        _state.update { it.copy(isDoubtExpanded = !it.isDoubtExpanded) }
    }

    private fun handleImproveWritingClicked() {
        val currentText = _state.value.text
        if (currentText.isBlank()) return
        val doubt = _state.value.userDoubt

        writingFeedbackJob?.cancel()
        writingFeedbackJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    isImprovingWriting = true,
                    writingFeedbackError = null,
                    isWritingFeedbackMissingApiKey = false
                )
            }
            val result = improveWritingUseCase(currentText, doubt, currentSettings)
            applyWritingFeedbackResult(result)
        }
    }

    private fun applyWritingFeedbackResult(result: WritingFeedbackResult) {
        when (result) {
            is WritingFeedbackResult.Success -> _state.update {
                it.copy(
                    isImprovingWriting = false,
                    improvedText = result.improvedText,
                    writingFeedbackError = null,
                    isWritingFeedbackMissingApiKey = false
                )
            }
            WritingFeedbackResult.MissingApiKey -> _state.update {
                it.copy(
                    isImprovingWriting = false,
                    writingFeedbackError = null,
                    isWritingFeedbackMissingApiKey = true
                )
            }
            is WritingFeedbackResult.Error -> _state.update {
                it.copy(
                    isImprovingWriting = false,
                    writingFeedbackError = result.message,
                    isWritingFeedbackMissingApiKey = false
                )
            }
        }
    }

    private fun runSpellCheck(textToCheck: String) {
        spellCheckJob?.cancel()
        spellCheckJob = viewModelScope.launch {
            _state.update { it.copy(isCheckingSpelling = true) }
            val result = checkTextUseCase(
                text = textToCheck,
                language = currentSettings.sourceLanguage,
                ignoredWords = _state.value.ignoredWordsInSession
            )
            _state.update {
                it.copy(
                    misspelledWords = result.misspelledWords,
                    isCheckingSpelling = false
                )
            }
        }
    }

    private fun runTranslation(textToTranslate: String) {
        translationJob?.cancel()
        if (currentSettings.sourceLanguage == currentSettings.targetLanguage) {
            _state.update {
                it.copy(
                    isTranslating = false,
                    translationText = null,
                    translationError = null,
                    isMissingApiKey = false,
                    isTranslationStale = false
                )
            }
            return
        }

        translationJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    isTranslating = true,
                    translationError = null,
                    isMissingApiKey = false
                )
            }
            val result = translateTextUseCase(textToTranslate, currentSettings)
            applyTranslationResult(result)
        }
    }

    private fun applyTranslationResult(result: TranslationResult) {
        when (result) {
            is TranslationResult.Success -> _state.update {
                it.copy(
                    isTranslating = false,
                    translationText = result.translatedText,
                    translationError = null,
                    isMissingApiKey = false,
                    isTranslationStale = false
                )
            }
            TranslationResult.SkippedSameLanguage -> _state.update {
                it.copy(
                    isTranslating = false,
                    translationText = null,
                    translationError = null,
                    isMissingApiKey = false,
                    isTranslationStale = false
                )
            }
            TranslationResult.MissingApiKey -> _state.update {
                it.copy(
                    isTranslating = false,
                    translationError = null,
                    isMissingApiKey = true
                )
            }
            is TranslationResult.Error -> _state.update {
                it.copy(
                    isTranslating = false,
                    translationError = result.message,
                    isMissingApiKey = false
                )
            }
        }
    }

    private fun emitEffect(effect: EditorEffect) {
        viewModelScope.launch { _effect.emit(effect) }
    }

    private fun emitNavEffect(navEffect: EditorNavEffect) {
        viewModelScope.launch { _navEffect.emit(navEffect) }
    }
}
