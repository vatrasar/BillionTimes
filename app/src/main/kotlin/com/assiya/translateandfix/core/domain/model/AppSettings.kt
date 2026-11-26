package com.assiya.translateandfix.core.domain.model

import com.assiya.translateandfix.core.config.AppConstants
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage

data class AppSettings(
    val apiKey: String = "",
    val modelId: String = AppConstants.DEFAULT_OPENROUTER_MODEL,
    val sourceLanguage: SupportedLanguage = SupportedLanguage.ENGLISH,
    val targetLanguage: SupportedLanguage = SupportedLanguage.POLISH
)
