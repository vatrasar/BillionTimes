package com.assiya.translateandfix.core.domain.model

data class MisspelledWord(
    val word: String,
    val startIndex: Int,
    val endIndex: Int,
    val suggestions: List<String>
)
