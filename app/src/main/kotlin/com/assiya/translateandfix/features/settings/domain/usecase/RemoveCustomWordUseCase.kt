package com.assiya.translateandfix.features.settings.domain.usecase

import com.assiya.translateandfix.core.domain.model.CustomWord
import com.assiya.translateandfix.core.domain.repository.CustomDictionaryRepository
import javax.inject.Inject

/**
 * Removes a [CustomWord] from the local custom dictionary.
 *
 * Invoked by: SettingsViewModel.
 */
class RemoveCustomWordUseCase @Inject constructor(
    private val customDictionaryRepository: CustomDictionaryRepository
) {

    suspend operator fun invoke(word: CustomWord) {
        customDictionaryRepository.removeWord(word)
    }
}
