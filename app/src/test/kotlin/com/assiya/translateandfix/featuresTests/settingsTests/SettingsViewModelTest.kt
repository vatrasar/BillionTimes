package com.assiya.translateandfix.featuresTests.settingsTests

import app.cash.turbine.test
import com.assiya.translateandfix.R
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.AppSettings
import com.assiya.translateandfix.core.domain.model.CustomWord
import com.assiya.translateandfix.core.domain.repository.CustomDictionaryRepository
import com.assiya.translateandfix.core.domain.repository.SettingsRepository
import com.assiya.translateandfix.coreTests.MainDispatcherRule
import com.assiya.translateandfix.features.settings.domain.usecase.ObserveCustomWordsUseCase
import com.assiya.translateandfix.features.settings.domain.usecase.ObserveSettingsUseCase
import com.assiya.translateandfix.features.settings.domain.usecase.RemoveCustomWordUseCase
import com.assiya.translateandfix.features.settings.domain.usecase.UpdateSettingsUseCase
import com.assiya.translateandfix.features.settings.presentation.settings.SettingsEffect
import com.assiya.translateandfix.features.settings.presentation.settings.SettingsEvent
import com.assiya.translateandfix.features.settings.presentation.settings.SettingsViewModel
import com.google.common.truth.Truth.assertThat
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settingsFlow = MutableStateFlow(AppSettings())
    private val customWordsFlow = MutableStateFlow(
        listOf(CustomWord(id = 1L, word = "Assiya", language = SupportedLanguage.ENGLISH))
    )

    private val settingsRepository: SettingsRepository = mockk(relaxed = true) {
        every { observeSettings() } returns settingsFlow
    }
    private val customDictionaryRepository: CustomDictionaryRepository = mockk(relaxed = true) {
        every { observeAllWords() } returns customWordsFlow
    }

    private fun createViewModel(): SettingsViewModel {
        return SettingsViewModel(
            observeSettingsUseCase = ObserveSettingsUseCase(settingsRepository),
            updateSettingsUseCase = UpdateSettingsUseCase(settingsRepository),
            observeCustomWordsUseCase = ObserveCustomWordsUseCase(customDictionaryRepository),
            removeCustomWordUseCase = RemoveCustomWordUseCase(customDictionaryRepository)
        )
    }

    @Test
    fun onSourceLanguageSelected_beforeSave_marksUnsavedChangesWithoutPersisting() = runTest {
        val viewModel = createViewModel()

        viewModel.onEvent(SettingsEvent.OnSourceLanguageSelected(SupportedLanguage.POLISH))

        assertThat(viewModel.state.value.hasUnsavedChanges).isTrue()
        assertThat(viewModel.state.value.isSameLanguage).isTrue()
        coVerify(exactly = 0) { settingsRepository.updateSourceLanguage(any()) }
    }

    @Test
    fun onSaveClicked_withDraftChanges_persistsAllSettingsAndEmitsSnackbar() = runTest {
        val viewModel = createViewModel()
        viewModel.onEvent(SettingsEvent.OnApiKeyChanged("sk-or-test"))
        viewModel.onEvent(SettingsEvent.OnModelIdChanged("openai/gpt-4o-mini"))
        viewModel.onEvent(SettingsEvent.OnSourceLanguageSelected(SupportedLanguage.POLISH))

        viewModel.effect.test {
            viewModel.onEvent(SettingsEvent.OnSaveClicked)
            assertThat(awaitItem()).isEqualTo(SettingsEffect.ShowSnackbar(R.string.settings_saved_snackbar))
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { settingsRepository.updateApiKey("sk-or-test") }
        coVerify(exactly = 1) { settingsRepository.updateModelId("openai/gpt-4o-mini") }
        coVerify(exactly = 1) { settingsRepository.updateSourceLanguage(SupportedLanguage.POLISH) }
        coVerify(exactly = 1) { settingsRepository.updateTargetLanguage(SupportedLanguage.POLISH) }
        assertThat(viewModel.state.value.hasUnsavedChanges).isFalse()
    }

    @Test
    fun onRemoveCustomWord_callsRepositoryRemoveWord() = runTest {
        val word = CustomWord(id = 1L, word = "Assiya", language = SupportedLanguage.ENGLISH)
        val viewModel = createViewModel()

        viewModel.onEvent(SettingsEvent.OnRemoveCustomWord(word))

        coVerify(exactly = 1) { customDictionaryRepository.removeWord(word) }
    }
}
