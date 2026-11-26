package com.assiya.translateandfix.core.domain.model

data class TextToken(
    val word: String,
    val startIndex: Int,
    val endIndex: Int
)
