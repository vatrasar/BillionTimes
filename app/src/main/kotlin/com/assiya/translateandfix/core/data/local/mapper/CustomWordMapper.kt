package com.assiya.translateandfix.core.data.local.mapper

import com.assiya.translateandfix.core.data.local.entities.CustomWordEntity
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.CustomWord

fun CustomWordEntity.toDomain(): CustomWord {
    return CustomWord(
        id = id,
        word = displayWord,
        language = SupportedLanguage.fromCode(languageCode)
    )
}

fun CustomWord.toEntity(): CustomWordEntity {
    return CustomWordEntity(
        id = id,
        displayWord = word.trim(),
        normalizedWord = word.trim().lowercase(),
        languageCode = language.code
    )
}
