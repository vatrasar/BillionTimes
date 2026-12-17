package com.assiya.translateandfix.featuresTests.editorTests

import app.cash.turbine.test
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.AppSettings
import com.assiya.translateandfix.core.domain.model.MisspelledWord
import com.assiya.translateandfix.core.domain.model.SpellCheckResult
import com.assiya.translateandfix.core.domain.model.TranslationResult
import com.assiya.translateandfix.core.domain.model.WritingFeedbackResult
import com.assiya.translateandfix.core.domain.repository.CustomDictionaryRepository
import com.assiya.translateandfix.core.domain.repository.SettingsRepository
import com.assiya.translateandfix.core.domain.repository.SpellCheckRepository
import com.assiya.translateandfix.core.domain.repository.TranslationRepository
import com.assiya.translateandfix.coreTests.MainDispatcherRule
import com.assiya.translateandfix.features.editor.domain.usecase.AddCustomWordUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.ApplyWordReplacementUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.CheckTextUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.ImproveWritingUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.PreloadSpellCheckUseCase
import com.assiya.translateandfix.features.editor.domain.usecase.TranslateTextUseCase
import com.assiya.translateandfix.features.editor.presentation.editor.EditorEffect
import com.assiya.translateandfix.features.editor.presentation.editor.EditorEvent
import com.assiya.translateandfix.features.editor.presentation.editor.EditorMode
import com.assiya.translateandfix.features.editor.presentation.editor.EditorViewModel
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class EditorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settingsFlow = MutableStateFlow(
        AppSettings(
            apiKey = "sk-test",
            modelId = "google/gemini-2.5-flash-lite",
            sourceLanguage = SupportedLanguage.ENGLISH,
            targetLanguage = SupportedLanguage.POLISH
        )
    )

    private val settingsRepository: SettingsRepository = mockk {
        every { observeSettings() } returns settingsFlow
    }
    private val spellCheckRepository: SpellCheckRepository = mockk(relaxed = true)
    private val customDictionaryRepository: CustomDictionaryRepository = mockk(relaxed = true) {
        coEvery { getWordsForLanguage(any()) } returns emptySet()
    }
    private val translationRepository: TranslationRepository = mockk()

    private fun createViewModel(): EditorViewModel {
        return EditorViewModel(
            settingsRepository = settingsRepository,
            checkTextUseCase = CheckTextUseCase(spellCheckRepository, customDictionaryRepository),
            preloadSpellCheckUseCase = PreloadSpellCheckUseCase(spellCheckRepository),
            translateTextUseCase = TranslateTextUseCase(translationRepository),
            applyWordReplacementUseCase = ApplyWordReplacementUseCase(),
            addCustomWordUseCase = AddCustomWordUseCase(customDictionaryRepository),
            improveWritingUseCase = ImproveWritingUseCase(translationRepository)
        )
    }

    @Test
    fun init_withConfiguredSourceLanguage_preloadsSpellCheckDictionary() = runTest {
        createViewModel()

        coVerify(exactly = 1) { spellCheckRepository.preload(SupportedLanguage.ENGLISH) }
    }

    @Test
    fun onCheckClicked_withDifferentLanguages_runsSpellCheckAndLiteralTranslation() = runTest {
        val issue = MisspelledWord("Helo", 0, 4, listOf("Hello"))
        coEvery {
            spellCheckRepository.checkText("Helo world", SupportedLanguage.ENGLISH, emptySet(), emptySet())
        } returns SpellCheckResult("Helo world", listOf(issue))
        coEvery {
            translationRepository.translateLiterally(
                "Helo world",
                SupportedLanguage.ENGLISH,
                SupportedLanguage.POLISH,
                "sk-test",
                "google/gemini-2.5-flash-lite"
            )
        } returns TranslationResult.Success("Cześć świat")

        val viewModel = createViewModel()
        viewModel.onEvent(EditorEvent.OnTextChanged("Helo world"))
        viewModel.onEvent(EditorEvent.OnCheckClicked)

        val state = viewModel.state.value
        assertThat(state.mode).isEqualTo(EditorMode.VERIFY)
        assertThat(state.misspelledWords).containsExactly(issue)
        assertThat(state.translationText).isEqualTo("Cześć świat")
    }

    @Test
    fun onApplyWordFix_thenSwitchToEditMode_persistsFixesAndMarksTranslationStale() = runTest {
        val issue = MisspelledWord("Helo", 0, 4, listOf("Hello"))
        coEvery {
            spellCheckRepository.checkText("Helo world", SupportedLanguage.ENGLISH, emptySet(), emptySet())
        } returns SpellCheckResult("Helo world", listOf(issue))
        coEvery {
            spellCheckRepository.checkText("Hello world", SupportedLanguage.ENGLISH, emptySet(), emptySet())
        } returns SpellCheckResult("Hello world", emptyList())
        coEvery {
            translationRepository.translateLiterally(any(), any(), any(), any(), any())
        } returns TranslationResult.Success("Cześć świat")

        val viewModel = createViewModel()
        viewModel.onEvent(EditorEvent.OnTextChanged("Helo world"))
        viewModel.onEvent(EditorEvent.OnCheckClicked)
        viewModel.onEvent(EditorEvent.OnWordSelected(issue))
        viewModel.onEvent(EditorEvent.OnApplyWordFix("Hello"))

        assertThat(viewModel.state.value.text).isEqualTo("Hello world")
        assertThat(viewModel.state.value.misspelledWords).isEmpty()
        assertThat(viewModel.state.value.isTranslationStale).isTrue()

        viewModel.onEvent(EditorEvent.OnSwitchToEditMode)
        assertThat(viewModel.state.value.mode).isEqualTo(EditorMode.EDIT)
        assertThat(viewModel.state.value.text).isEqualTo("Hello world")
    }

    @Test
    fun onCheckClicked_whenSameLanguageSelected_skipsLlmTranslation() = runTest {
        settingsFlow.value = AppSettings(
            apiKey = "sk-test",
            sourceLanguage = SupportedLanguage.POLISH,
            targetLanguage = SupportedLanguage.POLISH
        )
        coEvery {
            spellCheckRepository.checkText("Dzień dobry", SupportedLanguage.POLISH, emptySet(), emptySet())
        } returns SpellCheckResult("Dzień dobry", emptyList())

        val viewModel = createViewModel()
        viewModel.onEvent(EditorEvent.OnTextChanged("Dzień dobry"))
        viewModel.onEvent(EditorEvent.OnCheckClicked)

        assertThat(viewModel.state.value.isSameLanguage).isTrue()
        assertThat(viewModel.state.value.translationText).isNull()
        coVerify(exactly = 0) { translationRepository.translateLiterally(any(), any(), any(), any(), any()) }
    }

    @Test
    fun onCopyTextClicked_withFixedText_emitsCopyToClipboardEffect() = runTest {
        val viewModel = createViewModel()
        viewModel.onEvent(EditorEvent.OnTextChanged("Corrected text"))

        viewModel.effect.test {
            viewModel.onEvent(EditorEvent.OnCopyTextClicked)
            assertThat(awaitItem()).isEqualTo(EditorEffect.CopyToClipboard("Corrected text"))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun onImproveWritingClicked_passesDoubtAndUpdatesImprovedTextState() = runTest {
        val improved = "I have been working here for two years."
        coEvery {
            translationRepository.improveWriting(
                text = "I am working here since two years.",
                userDoubt = "Nie jestem pewny co do since",
                sourceLanguage = SupportedLanguage.ENGLISH,
                apiKey = "sk-test",
                modelId = "google/gemini-2.5-flash-lite"
            )
        } returns WritingFeedbackResult.Success(improved)

        val viewModel = createViewModel()
        viewModel.onEvent(EditorEvent.OnTextChanged("I am working here since two years."))
        viewModel.onEvent(EditorEvent.OnDoubtChanged("Nie jestem pewny co do since"))
        viewModel.onEvent(EditorEvent.OnImproveWritingClicked)

        val state = viewModel.state.value
        assertThat(state.isImprovingWriting).isFalse()
        assertThat(state.improvedText).isEqualTo(improved)
        assertThat(state.writingFeedbackError).isNull()
    }

    @Test
    fun onToggleDoubtInput_togglesExpandedStateAndClearResetsIt() = runTest {
        val viewModel = createViewModel()
        assertThat(viewModel.state.value.isDoubtExpanded).isFalse()

        viewModel.onEvent(EditorEvent.OnToggleDoubtInput)
        assertThat(viewModel.state.value.isDoubtExpanded).isTrue()

        viewModel.onEvent(EditorEvent.OnClearTextClicked)
        assertThat(viewModel.state.value.isDoubtExpanded).isFalse()
    }
}
