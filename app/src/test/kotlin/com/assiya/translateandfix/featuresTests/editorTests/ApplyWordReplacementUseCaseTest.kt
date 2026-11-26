package com.assiya.translateandfix.featuresTests.editorTests

import com.assiya.translateandfix.core.domain.model.MisspelledWord
import com.assiya.translateandfix.features.editor.domain.usecase.ApplyWordReplacementUseCase
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ApplyWordReplacementUseCaseTest {

    private val useCase = ApplyWordReplacementUseCase()

    @Test
    fun invoke_withValidIndices_replacesOnlyTargetWordPreservingPunctuation() {
        val original = "Hello, wrld! How are you?"
        val target = MisspelledWord(
            word = "wrld",
            startIndex = 7,
            endIndex = 11,
            suggestions = listOf("world")
        )

        val updated = useCase(original, target, "world")

        assertThat(updated).isEqualTo("Hello, world! How are you?")
    }

    @Test
    fun invoke_withBlankReplacement_returnsOriginalText() {
        val original = "Helo!"
        val target = MisspelledWord("Helo", 0, 4, listOf("Hello"))

        val updated = useCase(original, target, "   ")

        assertThat(updated).isEqualTo(original)
    }
}
