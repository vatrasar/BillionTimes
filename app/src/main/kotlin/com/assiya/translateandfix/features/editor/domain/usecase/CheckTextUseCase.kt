package com.assiya.translateandfix.features.editor.domain.usecase

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.SpellCheckResult
import com.assiya.translateandfix.core.domain.repository.CustomDictionaryRepository
import com.assiya.translateandfix.core.domain.repository.SpellCheckRepository
import javax.inject.Inject

/**
 * Checks [text] for spelling errors in [language] while excluding words in the user's persisted
 * custom dictionary and session-ignored words.
 *
 * Invoked by: EditorViewModel.
 */
class CheckTextUseCase @Inject constructor(
    private val spellCheckRepository: SpellCheckRepository,
    private val customDictionaryRepository: CustomDictionaryRepository
) {

    suspend operator fun invoke(
        text: String,
        language: SupportedLanguage,
        ignoredWords: Set<String>
    ): SpellCheckResult {
        val customWords = customDictionaryRepository.getWordsForLanguage(language)
        return spellCheckRepository.checkText(
            text = text,
            language = language,
            customWords = customWords,
            ignoredWords = ignoredWords
        )
    }
}
