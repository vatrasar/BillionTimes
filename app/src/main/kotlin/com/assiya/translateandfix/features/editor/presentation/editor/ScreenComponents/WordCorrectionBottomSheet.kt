package com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.assiya.translateandfix.R
import com.assiya.translateandfix.core.domain.model.MisspelledWord

/**
 * Purpose: Modal bottom sheet allowing the user to pick a dictionary suggestion, enter a manual
 * replacement, add the word permanently to their custom dictionary, or ignore it once.
 * Usage: Shown by EditorScreen when selectedMisspelledWord is non-null.
 * Key UI elements: SuggestionChip FlowRow, manual OutlinedTextField, Apply Button,
 * FilledTonalButton for Add to my dictionary, and OutlinedButton for Ignore once.
 * Used In: EditorScreen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordCorrectionBottomSheet(
    misspelledWord: MisspelledWord,
    onDismiss: () -> Unit,
    onApplyReplacement: (String) -> Unit,
    onIgnoreOnce: (String) -> Unit,
    onAddToDictionary: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var manualText by remember(misspelledWord) { mutableStateOf(misspelledWord.word) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.correction_title),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = stringResource(id = R.string.correction_original_label, misspelledWord.word),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            SuggestionsSection(
                suggestions = misspelledWord.suggestions,
                onSuggestionClick = onApplyReplacement
            )
            ManualReplacementRow(
                value = manualText,
                onValueChange = { manualText = it },
                onApplyClick = { onApplyReplacement(manualText) }
            )
            HorizontalDivider()
            DictionaryActionsSection(
                word = misspelledWord.word,
                onIgnoreOnce = onIgnoreOnce,
                onAddToDictionary = onAddToDictionary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SuggestionsSection(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(id = R.string.correction_suggestions_label),
            style = MaterialTheme.typography.labelLarge
        )
        if (suggestions.isEmpty()) {
            Text(
                text = stringResource(id = R.string.correction_no_suggestions),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                suggestions.forEachIndexed { index, suggestion ->
                    SuggestionChip(
                        onClick = { onSuggestionClick(suggestion) },
                        label = { Text(text = suggestion) },
                        modifier = Modifier.testTag("suggestionChip_$index")
                    )
                }
            }
        }
    }
}

@Composable
private fun ManualReplacementRow(
    value: String,
    onValueChange: (String) -> Unit,
    onApplyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            label = { Text(text = stringResource(id = R.string.correction_manual_label)) },
            modifier = Modifier
                .weight(1f)
                .testTag("manualWordTextField")
        )
        Spacer(modifier = Modifier.width(10.dp))
        Button(
            onClick = onApplyClick,
            enabled = value.isNotBlank(),
            modifier = Modifier.testTag("applyManualWordButton")
        ) {
            Text(
                text = stringResource(id = R.string.correction_apply),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun DictionaryActionsSection(
    word: String,
    onIgnoreOnce: (String) -> Unit,
    onAddToDictionary: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilledTonalButton(
            onClick = { onAddToDictionary(word) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("addToDictionaryButton")
        ) {
            Icon(
                imageVector = Icons.Default.BookmarkAdd,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.correction_add_to_dictionary),
                maxLines = 1,
                softWrap = false
            )
        }
        OutlinedButton(
            onClick = { onIgnoreOnce(word) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ignoreWordButton")
        ) {
            Text(
                text = stringResource(id = R.string.correction_ignore_once),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
