package com.assiya.translateandfix.features.editor.domain.usecase

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.repository.CustomDictionaryRepository
import javax.inject.Inject

/**
 * Adds a word to the user's persistent custom dictionary for the given [language].
 *
 * Invoked by: EditorViewModel.
 */
class AddCustomWordUseCase @Inject constructor(
    private val customDictionaryRepository: CustomDictionaryRepository
) {

    suspend operator fun invoke(word: String, language: SupportedLanguage) {
        customDictionaryRepository.addWord(word, language)
    }
}
