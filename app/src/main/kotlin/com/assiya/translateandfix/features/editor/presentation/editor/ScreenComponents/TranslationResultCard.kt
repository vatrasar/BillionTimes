package com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.assiya.translateandfix.R

/**
 * Purpose: Displays the strict literal translation from OpenRouter, loading state, missing API key
 * prompt, error message, and a Re-translate button when the user has edited spelling.
 * Usage: Displayed in EditorScreen when EditorMode is VERIFY and sourceLanguage != targetLanguage.
 * Key UI elements: TranslationHeader, Copy IconButton, Re-translate Button, Open Settings Button.
 * Used In: EditorScreen.
 */
@Composable
fun TranslationResultCard(
    translationText: String?,
    translationError: String?,
    isTranslating: Boolean,
    isMissingApiKey: Boolean,
    isTranslationStale: Boolean,
    onRetranslateClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onCopyTranslationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TranslationHeader(
                translationText = translationText,
                onCopyTranslationClick = onCopyTranslationClick
            )
            if (isTranslating) {
                TranslationLoadingContent()
            } else {
                TranslationBodyContent(
                    translationText = translationText,
                    translationError = translationError,
                    isMissingApiKey = isMissingApiKey,
                    isTranslationStale = isTranslationStale,
                    onRetranslateClick = onRetranslateClick,
                    onOpenSettingsClick = onOpenSettingsClick
                )
            }
        }
    }
}

@Composable
private fun TranslationHeader(
    translationText: String?,
    onCopyTranslationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(id = R.string.translation_title),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.weight(1f))
        if (!translationText.isNullOrBlank()) {
            IconButton(
                onClick = { onCopyTranslationClick(translationText) },
                modifier = Modifier.testTag("copyTranslationButton")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = stringResource(id = R.string.translation_copy_cd)
                )
            }
        }
    }
}

@Composable
private fun TranslationLoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Text(
            text = stringResource(id = R.string.translation_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TranslationBodyContent(
    translationText: String?,
    translationError: String?,
    isMissingApiKey: Boolean,
    isTranslationStale: Boolean,
    onRetranslateClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider()
        if (isMissingApiKey) {
            MissingApiKeyNotice(onOpenSettingsClick = onOpenSettingsClick)
        } else if (translationError != null) {
            Text(
                text = translationError,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("translationErrorText")
            )
        } else if (!translationText.isNullOrBlank()) {
            Text(
                text = translationText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("translationResultText")
            )
        }

        if (isTranslationStale) {
            StaleTranslationBanner(onRetranslateClick = onRetranslateClick)
        }
    }
}

@Composable
private fun MissingApiKeyNotice(
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(id = R.string.translation_missing_key),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        TextButton(
            onClick = onOpenSettingsClick,
            modifier = Modifier.testTag("openSettingsFromTranslationButton")
        ) {
            Text(text = stringResource(id = R.string.translation_go_to_settings))
        }
    }
}

@Composable
private fun StaleTranslationBanner(
    onRetranslateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(id = R.string.translation_stale_hint),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedButton(
            onClick = onRetranslateClick,
            modifier = Modifier.testTag("retranslateButton")
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(id = R.string.translation_retranslate))
        }
    }
}
