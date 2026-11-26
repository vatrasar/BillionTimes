package com.assiya.translateandfix.features.editor.domain.usecase

import com.assiya.translateandfix.core.domain.model.AppSettings
import com.assiya.translateandfix.core.domain.model.TranslationResult
import com.assiya.translateandfix.core.domain.repository.TranslationRepository
import javax.inject.Inject

/**
 * Performs strict literal translation of [text] using the user's configured [settings], skipping
 * the LLM call when source and target languages match.
 *
 * Invoked by: EditorViewModel.
 */
class TranslateTextUseCase @Inject constructor(
    private val translationRepository: TranslationRepository
) {

    suspend operator fun invoke(
        text: String,
        settings: AppSettings
    ): TranslationResult {
        return translationRepository.translateLiterally(
            text = text,
            sourceLanguage = settings.sourceLanguage,
            targetLanguage = settings.targetLanguage,
            apiKey = settings.apiKey,
            modelId = settings.modelId
        )
    }
}
