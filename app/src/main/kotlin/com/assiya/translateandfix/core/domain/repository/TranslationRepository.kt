package com.assiya.translateandfix.core.domain.repository

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.TranslationResult
import com.assiya.translateandfix.core.domain.model.WritingFeedbackResult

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

    /**
     * Rewrites [text] in [sourceLanguage] to sound natural and grammatically accurate, addressing
     * [userDoubt] if provided, and returning only the improved text.
     *
     * Invoked by: ImproveWritingUseCase.
     */
    suspend fun improveWriting(
        text: String,
        userDoubt: String,
        sourceLanguage: SupportedLanguage,
        apiKey: String,
        modelId: String
    ): WritingFeedbackResult
}
