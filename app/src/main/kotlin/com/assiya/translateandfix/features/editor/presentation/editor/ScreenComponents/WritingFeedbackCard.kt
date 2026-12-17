package com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
 * Purpose: Lets the user trigger an LLM-based naturalness and grammar review, optionally
 * expanding a note field for doubts, and read the suggested more accurate phrasing.
 * Usage: Displayed in EditorScreen below TranslationResultCard when EditorMode is VERIFY.
 * Key UI elements: Optional doubt toggle TextButton, collapsible Doubt OutlinedTextField,
 * Improve Button, Loading indicator, Suggested phrasing Surface, Missing API key notice.
 * Used In: EditorScreen.
 */
@Composable
fun WritingFeedbackCard(
    userDoubt: String,
    isDoubtExpanded: Boolean,
    improvedText: String?,
    errorMessage: String?,
    isLoading: Boolean,
    isMissingApiKey: Boolean,
    onToggleDoubtInput: () -> Unit,
    onDoubtChanged: (String) -> Unit,
    onImproveClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(id = R.string.writing_feedback_title),
                style = MaterialTheme.typography.titleMedium
            )
            DoubtToggleButton(
                isExpanded = isDoubtExpanded,
                onClick = onToggleDoubtInput
            )
            AnimatedVisibility(visible = isDoubtExpanded) {
                DoubtInputField(
                    value = userDoubt,
                    enabled = !isLoading,
                    onValueChange = onDoubtChanged
                )
            }
            ImproveActionButton(
                isLoading = isLoading,
                onClick = onImproveClick
            )
            WritingFeedbackOutput(
                improvedText = improvedText,
                errorMessage = errorMessage,
                isLoading = isLoading,
                isMissingApiKey = isMissingApiKey,
                onOpenSettingsClick = onOpenSettingsClick
            )
        }
    }
}

@Composable
private fun DoubtToggleButton(
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labelRes = if (isExpanded) {
        R.string.writing_feedback_hide_doubt
    } else {
        R.string.writing_feedback_add_doubt
    }
    val icon = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.Add

    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
        modifier = modifier.testTag("toggleDoubtInputButton")
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(id = labelRes),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun DoubtInputField(
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        label = { Text(text = stringResource(id = R.string.writing_feedback_doubt_label)) },
        placeholder = { Text(text = stringResource(id = R.string.writing_feedback_doubt_placeholder)) },
        minLines = 1,
        maxLines = 3,
        modifier = modifier
            .fillMaxWidth()
            .testTag("doubtInputField")
    )
}

@Composable
private fun ImproveActionButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .testTag("improveWritingButton")
    ) {
        Icon(
            imageVector = Icons.Default.AutoFixHigh,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(id = R.string.writing_feedback_improve_button))
    }
}

@Composable
private fun WritingFeedbackOutput(
    improvedText: String?,
    errorMessage: String?,
    isLoading: Boolean,
    isMissingApiKey: Boolean,
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasOutput = isLoading || isMissingApiKey || errorMessage != null || !improvedText.isNullOrBlank()
    if (!hasOutput) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider()
        if (isLoading) {
            FeedbackLoadingContent()
        } else if (isMissingApiKey) {
            FeedbackMissingApiKeyNotice(onOpenSettingsClick = onOpenSettingsClick)
        } else if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("writingFeedbackErrorText")
            )
        } else if (!improvedText.isNullOrBlank()) {
            FeedbackResultContent(improvedText = improvedText)
        }
    }
}

@Composable
private fun FeedbackLoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Text(
            text = stringResource(id = R.string.writing_feedback_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FeedbackMissingApiKeyNotice(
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
            modifier = Modifier.testTag("openSettingsFromFeedbackButton")
        ) {
            Text(text = stringResource(id = R.string.translation_go_to_settings))
        }
    }
}

@Composable
private fun FeedbackResultContent(
    improvedText: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(id = R.string.writing_feedback_improved_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = improvedText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(12.dp)
                    .testTag("improvedWritingText")
            )
        }
    }
}
