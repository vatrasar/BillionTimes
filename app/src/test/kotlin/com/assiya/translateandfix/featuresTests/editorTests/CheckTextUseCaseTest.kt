package com.assiya.translateandfix.featuresTests.editorTests

import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.SpellCheckResult
import com.assiya.translateandfix.core.domain.repository.CustomDictionaryRepository
import com.assiya.translateandfix.core.domain.repository.SpellCheckRepository
import com.assiya.translateandfix.features.editor.domain.usecase.CheckTextUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CheckTextUseCaseTest {

    private val spellCheckRepository: SpellCheckRepository = mockk()
    private val customDictionaryRepository: CustomDictionaryRepository = mockk()
    private val useCase = CheckTextUseCase(spellCheckRepository, customDictionaryRepository)

    @Test
    fun invoke_withCustomAndIgnoredWords_forwardsBothSetsToSpellCheckRepository() = runTest {
        val expected = SpellCheckResult(originalText = "Assiya wrld", misspelledWords = emptyList())
        coEvery { customDictionaryRepository.getWordsForLanguage(SupportedLanguage.ENGLISH) } returns setOf("assiya")
        coEvery {
            spellCheckRepository.checkText(
                text = "Assiya wrld",
                language = SupportedLanguage.ENGLISH,
                customWords = setOf("assiya"),
                ignoredWords = setOf("wrld")
            )
        } returns expected

        val result = useCase(
            text = "Assiya wrld",
            language = SupportedLanguage.ENGLISH,
            ignoredWords = setOf("wrld")
        )

        assertThat(result).isEqualTo(expected)
        coVerify(exactly = 1) {
            spellCheckRepository.checkText(
                text = "Assiya wrld",
                language = SupportedLanguage.ENGLISH,
                customWords = setOf("assiya"),
                ignoredWords = setOf("wrld")
            )
        }
    }
}
