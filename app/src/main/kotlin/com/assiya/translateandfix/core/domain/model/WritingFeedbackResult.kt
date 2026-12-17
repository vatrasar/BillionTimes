package com.assiya.translateandfix.core.domain.model

sealed interface WritingFeedbackResult {
    data class Success(val improvedText: String) : WritingFeedbackResult
    data object MissingApiKey : WritingFeedbackResult
    data class Error(val message: String) : WritingFeedbackResult
}
