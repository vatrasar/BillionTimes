package com.assiya.translateandfix.features.settings.domain.usecase

import com.assiya.translateandfix.core.domain.model.CustomWord
import com.assiya.translateandfix.core.domain.repository.CustomDictionaryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observes all user-added custom dictionary words.
 *
 * Invoked by: SettingsViewModel.
 */
class ObserveCustomWordsUseCase @Inject constructor(
    private val customDictionaryRepository: CustomDictionaryRepository
) {

    operator fun invoke(): Flow<List<CustomWord>> = customDictionaryRepository.observeAllWords()
}
