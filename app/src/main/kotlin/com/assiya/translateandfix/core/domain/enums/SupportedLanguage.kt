package com.assiya.translateandfix.core.domain.enums

enum class SupportedLanguage(
    val code: String,
    val englishName: String,
    val shortCode: String
) {
    ENGLISH(code = "en", englishName = "English", shortCode = "EN"),
    POLISH(code = "pl", englishName = "Polish", shortCode = "PL");

    companion object {
        fun fromCode(code: String?): SupportedLanguage {
            return entries.firstOrNull { it.code == code } ?: ENGLISH
        }
    }
}
