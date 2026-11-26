package com.assiya.translateandfix.core.domain.repository

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.CustomWord
import kotlinx.coroutines.flow.Flow

interface CustomDictionaryRepository {

    /**
     * Observes all user-added custom dictionary words ordered by creation.
     *
     * Invoked by: ObserveCustomWordsUseCase.
     */
    fun observeAllWords(): Flow<List<CustomWord>>

    /**
     * Returns the set of normalized custom words for the given [language].
     *
     * Invoked by: CheckTextUseCase.
     */
    suspend fun getWordsForLanguage(language: SupportedLanguage): Set<String>

    /**
     * Persists a new [word] for [language] in the local custom dictionary.
     *
     * Invoked by: AddCustomWordUseCase.
     */
    suspend fun addWord(word: String, language: SupportedLanguage)

    /**
     * Removes the given [customWord] from the local custom dictionary.
     *
     * Invoked by: RemoveCustomWordUseCase.
     */
    suspend fun removeWord(customWord: CustomWord)
}
