package com.assiya.translateandfix.core.domain.repository

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.TranslationResult

interface TranslationRepository {

    /**
     * Translates [text] strictly literally from [sourceLanguage] to [targetLanguage] using the
     * OpenRouter API with [apiKey] and [modelId].
     *
     * Invoked by: TranslateTextUseCase.
     */
    suspend fun translateLiterally(
        text: String,
        sourceLanguage: SupportedLanguage,
        targetLanguage: SupportedLanguage,
        apiKey: String,
        modelId: String
    ): TranslationResult
}
