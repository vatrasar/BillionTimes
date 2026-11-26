package com.assiya.translateandfix.core.domain.model

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage

data class CustomWord(
    val id: Long = 0L,
    val word: String,
    val language: SupportedLanguage
)
