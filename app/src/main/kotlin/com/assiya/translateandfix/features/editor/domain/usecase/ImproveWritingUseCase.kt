package com.assiya.translateandfix.features.editor.domain.usecase

import com.assiya.translateandfix.core.domain.model.AppSettings
import com.assiya.translateandfix.core.domain.model.WritingFeedbackResult
import com.assiya.translateandfix.core.domain.repository.TranslationRepository
import javax.inject.Inject

/**
 * Generates a more natural and grammatically accurate version of [text], taking [userDoubt] into
 * account.
 *
 * Invoked by: EditorViewModel.
 */
class ImproveWritingUseCase @Inject constructor(
    private val translationRepository: TranslationRepository
) {

    suspend operator fun invoke(
        text: String,
        userDoubt: String,
        settings: AppSettings
    ): WritingFeedbackResult {
        return translationRepository.improveWriting(
            text = text,
            userDoubt = userDoubt,
            sourceLanguage = settings.sourceLanguage,
            apiKey = settings.apiKey,
            modelId = settings.modelId
        )
    }
}
