package com.assiya.translateandfix.core.domain.repository

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.SpellCheckResult

interface SpellCheckRepository {

    /**
     * Preloads the offline dictionary engine for [language] in the background so subsequent
     * spell-check requests run immediately.
     *
     * Invoked by: PreloadSpellCheckUseCase.
     */
    suspend fun preload(language: SupportedLanguage)

    /**
     * Checks the spelling of [text] for the specified [language], ignoring words present in
     * [customWords] or [ignoredWords].
     *
     * Invoked by: CheckTextUseCase.
     */
    suspend fun checkText(
        text: String,
        language: SupportedLanguage,
        customWords: Set<String>,
        ignoredWords: Set<String>
    ): SpellCheckResult
}
