package com.assiya.translateandfix.core.config

object AppConstants {

    const val DATABASE_NAME = "assiya_translate_db"
    const val DATASTORE_NAME = "assiya_settings"

    const val OPENROUTER_BASE_URL = "https://openrouter.ai/api/v1/"
    const val DEFAULT_OPENROUTER_MODEL = "google/gemini-2.5-flash-lite"
    const val REASONING_EFFORT_NONE = "none"
    const val NETWORK_TIMEOUT_SECONDS = 30L
    const val OPENROUTER_APP_TITLE = "AssiyaTranslateAndFix"

    const val EN_DICTIONARY_ASSET_PATH = "dictionaries/en_freq_82k.txt"
    const val PL_DICTIONARY_ASSET_PATH = "dictionaries/pl_freq_150k.txt"

    const val MAX_EDIT_DISTANCE = 2
    const val SYMSPELL_PREFIX_LENGTH = 7
    const val MAX_SUGGESTIONS_COUNT = 5
    const val MAX_INDEXED_SUGGESTION_WORDS = 30_000
}
