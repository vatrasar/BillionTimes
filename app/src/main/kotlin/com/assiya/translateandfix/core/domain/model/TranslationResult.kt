package com.assiya.translateandfix.core.domain.model

sealed interface TranslationResult {
    data class Success(val translatedText: String) : TranslationResult
    data object SkippedSameLanguage : TranslationResult
    data object MissingApiKey : TranslationResult
    data class Error(val message: String) : TranslationResult
}
