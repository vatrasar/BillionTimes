package com.assiya.translateandfix.features.editor.presentation.editor

import androidx.compose.runtime.Immutable
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.MisspelledWord

enum class EditorMode {
    EDIT,
    VERIFY
}

sealed class EditorNavEffect {
    data object NavigateToSettings : EditorNavEffect()
}

sealed class EditorEffect {
    data class CopyToClipboard(val text: String) : EditorEffect()
    data class ShowSnackbar(val messageResId: Int) : EditorEffect()
}

sealed class EditorEvent {
    data class OnTextChanged(val value: String) : EditorEvent()
    data class OnPasteText(val clipboardText: String?) : EditorEvent()
    data object OnClearTextClicked : EditorEvent()
    data object OnCopyTextClicked : EditorEvent()
    data class OnCopyTranslationClicked(val text: String) : EditorEvent()
    data object OnCheckClicked : EditorEvent()
    data object OnRetranslateClicked : EditorEvent()
    data object OnSwitchToEditMode : EditorEvent()
    data class OnWordSelected(val word: MisspelledWord) : EditorEvent()
    data object OnDismissWordSheet : EditorEvent()
    data class OnApplyWordFix(val replacement: String) : EditorEvent()
    data class OnIgnoreWordOnce(val word: String) : EditorEvent()
    data class OnAddWordToDictionary(val word: String) : EditorEvent()
    data class OnDoubtChanged(val value: String) : EditorEvent()
    data object OnToggleDoubtInput : EditorEvent()
    data object OnImproveWritingClicked : EditorEvent()
    data object OnSettingsClicked : EditorEvent()
}

@Immutable
data class EditorState(
    val text: String = "",
    val mode: EditorMode = EditorMode.EDIT,
    val sourceLanguage: SupportedLanguage = SupportedLanguage.ENGLISH,
    val targetLanguage: SupportedLanguage = SupportedLanguage.POLISH,
    val misspelledWords: List<MisspelledWord> = emptyList(),
    val ignoredWordsInSession: Set<String> = emptySet(),
    val selectedMisspelledWord: MisspelledWord? = null,
    val isCheckingSpelling: Boolean = false,
    val isTranslating: Boolean = false,
    val translationText: String? = null,
    val translationError: String? = null,
    val isMissingApiKey: Boolean = false,
    val isTranslationStale: Boolean = false,
    val userDoubt: String = "",
    val isDoubtExpanded: Boolean = false,
    val isImprovingWriting: Boolean = false,
    val improvedText: String? = null,
    val writingFeedbackError: String? = null,
    val isWritingFeedbackMissingApiKey: Boolean = false
) {
    val isSameLanguage: Boolean
        get() = sourceLanguage == targetLanguage
}
