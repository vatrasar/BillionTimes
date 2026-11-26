package com.assiya.translateandfix.features.settings.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.assiya.translateandfix.R
import com.assiya.translateandfix.features.settings.presentation.settings.ScreenComponents.ApiConfigurationSection
import com.assiya.translateandfix.features.settings.presentation.settings.ScreenComponents.CustomDictionarySection
import com.assiya.translateandfix.features.settings.presentation.settings.ScreenComponents.LanguageSelectionSection

/**
 * Purpose: Settings screen for configuring OpenRouter API credentials, model ID, source/target
 * languages, and managing the user's custom dictionary.
 * Available Functionalities: Edit API key and model ID, select source/target languages (including
 * same-language spell-check-only mode), save changes via the Save button with snackbar confirmation,
 * and remove saved custom dictionary words.
 * Key UI elements: TopAppBar with back button, ApiConfigurationSection, LanguageSelectionSection,
 * CustomDictionarySection, bottom Save Button, SnackbarHost.
 * Navigation: Navigated to from EditorScreen; returns via SettingsNavEffect.NavigateBack.
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SettingsEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(context.getString(effect.messageResId))
                }
            }
        }
    }

    SettingsScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreenContent(
    state: SettingsState,
    snackbarHostState: SnackbarHostState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { onEvent(SettingsEvent.OnBackClicked) },
                        modifier = Modifier.testTag("settingsBackButton")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.settings_back_cd)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            SettingsSaveBar(
                enabled = state.hasUnsavedChanges,
                onSaveClick = { onEvent(SettingsEvent.OnSaveClicked) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ApiConfigurationSection(
                apiKey = state.apiKey,
                isApiKeyVisible = state.isApiKeyVisible,
                modelId = state.modelId,
                onApiKeyChanged = { onEvent(SettingsEvent.OnApiKeyChanged(it)) },
                onToggleApiKeyVisibility = { onEvent(SettingsEvent.OnToggleApiKeyVisibility) },
                onModelIdChanged = { onEvent(SettingsEvent.OnModelIdChanged(it)) }
            )
            LanguageSelectionSection(
                sourceLanguage = state.sourceLanguage,
                targetLanguage = state.targetLanguage,
                isSameLanguage = state.isSameLanguage,
                onSourceLanguageSelected = { onEvent(SettingsEvent.OnSourceLanguageSelected(it)) },
                onTargetLanguageSelected = { onEvent(SettingsEvent.OnTargetLanguageSelected(it)) }
            )
            CustomDictionarySection(
                customWords = state.customWords,
                onRemoveWord = { onEvent(SettingsEvent.OnRemoveCustomWord(it)) }
            )
        }
    }
}

@Composable
private fun SettingsSaveBar(
    enabled: Boolean,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        tonalElevation = 3.dp
    ) {
        Button(
            onClick = onSaveClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("saveSettingsButton")
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(id = R.string.settings_save_button))
        }
    }
}
