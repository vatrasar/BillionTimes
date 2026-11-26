package com.assiya.translateandfix.features.editor.domain.usecase

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.repository.SpellCheckRepository
import javax.inject.Inject

/**
 * Triggers background preloading of the offline spell-check dictionary for [language].
 *
 * Invoked by: EditorViewModel.
 */
class PreloadSpellCheckUseCase @Inject constructor(
    private val spellCheckRepository: SpellCheckRepository
) {

    suspend operator fun invoke(language: SupportedLanguage) {
        spellCheckRepository.preload(language)
    }
}
