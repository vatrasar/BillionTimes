package com.assiya.translateandfix.features.editor.presentation.editor

import android.content.ClipData
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents.EditorInputCard
import com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents.EditorTopBar
import com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents.TranslationResultCard
import com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents.VerificationTextCard
import com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents.WordCorrectionBottomSheet
import com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents.WritingFeedbackCard

/**
 * Purpose: Main screen for entering text, verifying offline spelling with tap-to-fix corrections,
 * and viewing strict literal translations from OpenRouter.
 * Available Functionalities: Paste/Clear/Copy text, run offline spell check and literal translation
 * in parallel, tap highlighted words to fix/ignore/save to custom dictionary, edit corrected text
 * with preserved fixes, request naturalness/grammar feedback with optional user doubts, and
 * navigate to Settings.
 * Key UI elements: EditorTopBar, EditorInputCard, VerificationTextCard, TranslationResultCard,
 * WritingFeedbackCard, WordCorrectionBottomSheet.
 * Navigation: Start destination; navigates to SettingsScreen via EditorNavEffect.NavigateToSettings.
 */
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    BackHandler(enabled = state.mode == EditorMode.VERIFY) {
        viewModel.onEvent(EditorEvent.OnSwitchToEditMode)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is EditorEffect.CopyToClipboard -> {
                    val clip = ClipData.newPlainText(context.packageName, effect.text)
                    clipboard.setClipEntry(ClipEntry(clip))
                }
                is EditorEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(context.getString(effect.messageResId))
                }
            }
        }
    }

    EditorScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onPasteRequest = {
            coroutineScope.launch {
                val clipData = clipboard.getClipEntry()?.clipData
                val clipText = if (clipData != null && clipData.itemCount > 0) {
                    clipData.getItemAt(0).coerceToText(context)?.toString()
                } else {
                    null
                }
                viewModel.onEvent(EditorEvent.OnPasteText(clipText))
            }
        },
        modifier = modifier
    )
}

@Composable
private fun EditorScreenContent(
    state: EditorState,
    snackbarHostState: SnackbarHostState,
    onEvent: (EditorEvent) -> Unit,
    onPasteRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            EditorTopBar(
                sourceLanguage = state.sourceLanguage,
                targetLanguage = state.targetLanguage,
                onSettingsClick = { onEvent(EditorEvent.OnSettingsClicked) }
            )
        }
    ) { innerPadding ->
        EditorBodyContent(
            state = state,
            onEvent = onEvent,
            onPasteRequest = onPasteRequest,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

        state.selectedMisspelledWord?.let { selectedWord ->
            WordCorrectionBottomSheet(
                misspelledWord = selectedWord,
                onDismiss = { onEvent(EditorEvent.OnDismissWordSheet) },
                onApplyReplacement = { onEvent(EditorEvent.OnApplyWordFix(it)) },
                onIgnoreOnce = { onEvent(EditorEvent.OnIgnoreWordOnce(it)) },
                onAddToDictionary = { onEvent(EditorEvent.OnAddWordToDictionary(it)) }
            )
        }
    }
}

@Composable
private fun EditorBodyContent(
    state: EditorState,
    onEvent: (EditorEvent) -> Unit,
    onPasteRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (state.mode == EditorMode.EDIT) {
            EditorInputCard(
                text = state.text,
                onTextChanged = { onEvent(EditorEvent.OnTextChanged(it)) },
                onPasteClick = onPasteRequest,
                onClearClick = { onEvent(EditorEvent.OnClearTextClicked) },
                onCopyClick = { onEvent(EditorEvent.OnCopyTextClicked) },
                onCheckClick = { onEvent(EditorEvent.OnCheckClicked) }
            )
        } else {
            VerificationTextCard(
                text = state.text,
                misspelledWords = state.misspelledWords,
                isCheckingSpelling = state.isCheckingSpelling,
                onWordClick = { onEvent(EditorEvent.OnWordSelected(it)) },
                onEditClick = { onEvent(EditorEvent.OnSwitchToEditMode) },
                onCopyClick = { onEvent(EditorEvent.OnCopyTextClicked) }
            )
            if (!state.isSameLanguage) {
                TranslationResultCard(
                    translationText = state.translationText,
                    translationError = state.translationError,
                    isTranslating = state.isTranslating,
                    isMissingApiKey = state.isMissingApiKey,
                    isTranslationStale = state.isTranslationStale,
                    onRetranslateClick = { onEvent(EditorEvent.OnRetranslateClicked) },
                    onOpenSettingsClick = { onEvent(EditorEvent.OnSettingsClicked) },
                    onCopyTranslationClick = { onEvent(EditorEvent.OnCopyTranslationClicked(it)) }
                )
            }
            WritingFeedbackCard(
                userDoubt = state.userDoubt,
                isDoubtExpanded = state.isDoubtExpanded,
                improvedText = state.improvedText,
                errorMessage = state.writingFeedbackError,
                isLoading = state.isImprovingWriting,
                isMissingApiKey = state.isWritingFeedbackMissingApiKey,
                onToggleDoubtInput = { onEvent(EditorEvent.OnToggleDoubtInput) },
                onDoubtChanged = { onEvent(EditorEvent.OnDoubtChanged(it)) },
                onImproveClick = { onEvent(EditorEvent.OnImproveWritingClicked) },
                onOpenSettingsClick = { onEvent(EditorEvent.OnSettingsClicked) }
            )
        }
    }
}
