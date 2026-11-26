package com.assiya.translateandfix.core.domain.model

data class SpellCheckResult(
    val originalText: String,
    val misspelledWords: List<MisspelledWord>
)
