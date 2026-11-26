package com.assiya.translateandfix.core.data.repository

import com.assiya.translateandfix.core.data.local.dao.CustomWordDao
import com.assiya.translateandfix.core.data.local.mapper.toDomain
import com.assiya.translateandfix.core.data.local.mapper.toEntity
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.CustomWord
import com.assiya.translateandfix.core.domain.repository.CustomDictionaryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CustomDictionaryRepositoryImpl @Inject constructor(
    private val customWordDao: CustomWordDao
) : CustomDictionaryRepository {

    /**
     * Observes all custom dictionary words mapped to domain models.
     *
     * Invoked by: ObserveCustomWordsUseCase.
     */
    override fun observeAllWords(): Flow<List<CustomWord>> {
        return customWordDao.observeAllWords().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * Returns normalized custom words for [language] off the main thread.
     *
     * Invoked by: CheckTextUseCase.
     */
    override suspend fun getWordsForLanguage(language: SupportedLanguage): Set<String> {
        return withContext(Dispatchers.IO) {
            customWordDao.getNormalizedWordsForLanguage(language.code).toHashSet()
        }
    }

    /**
     * Inserts [word] for [language] into the Room database.
     *
     * Invoked by: AddCustomWordUseCase.
     */
    override suspend fun addWord(word: String, language: SupportedLanguage) {
        val trimmed = word.trim()
        if (trimmed.isEmpty()) return

        withContext(Dispatchers.IO) {
            customWordDao.insertWord(
                CustomWord(word = trimmed, language = language).toEntity()
            )
        }
    }

    /**
     * Deletes [customWord] from the Room database.
     *
     * Invoked by: RemoveCustomWordUseCase.
     */
    override suspend fun removeWord(customWord: CustomWord) {
        withContext(Dispatchers.IO) {
            customWordDao.deleteWord(customWord.toEntity())
        }
    }
}
