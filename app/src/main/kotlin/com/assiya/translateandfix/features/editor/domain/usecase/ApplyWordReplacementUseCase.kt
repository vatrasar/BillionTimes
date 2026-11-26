package com.assiya.translateandfix.features.editor.domain.usecase

import com.assiya.translateandfix.core.domain.model.MisspelledWord
import javax.inject.Inject

/**
 * Replaces a [MisspelledWord] span inside the source text using exact character indices so
 * surrounding punctuation and whitespace remain intact.
 *
 * Invoked by: EditorViewModel.
 */
class ApplyWordReplacementUseCase @Inject constructor() {

    operator fun invoke(
        originalText: String,
        target: MisspelledWord,
        replacement: String
    ): String {
        val trimmedReplacement = replacement.trim()
        if (trimmedReplacement.isEmpty()) return originalText
        if (target.startIndex < 0 || target.endIndex > originalText.length || target.startIndex >= target.endIndex) {
            return originalText
        }

        return buildString(originalText.length) {
            append(originalText, 0, target.startIndex)
            append(trimmedReplacement)
            append(originalText, target.endIndex, originalText.length)
        }
    }
}
