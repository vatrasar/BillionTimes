package com.assiya.translateandfix.features.settings.presentation.settings.ScreenComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.assiya.translateandfix.R
import com.assiya.translateandfix.core.domain.model.CustomWord

/**
 * Purpose: Settings card listing user-added custom dictionary words with per-word delete actions.
 * Usage: Rendered inside SettingsScreen.
 * Key UI elements: CustomWordRow items, delete IconButtons, empty state text.
 * Used In: SettingsScreen.
 */
@Composable
fun CustomDictionarySection(
    customWords: List<CustomWord>,
    onRemoveWord: (CustomWord) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("customDictionaryList"),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.settings_dictionary_section_title),
                style = MaterialTheme.typography.titleMedium
            )
            if (customWords.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.settings_dictionary_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                customWords.forEachIndexed { index, customWord ->
                    if (index > 0) {
                        HorizontalDivider()
                    }
                    CustomWordRow(
                        customWord = customWord,
                        onRemoveClick = { onRemoveWord(customWord) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomWordRow(
    customWord: CustomWord,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = customWord.word,
            style = MaterialTheme.typography.bodyLarge
        )
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = customWord.language.shortCode,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
            onClick = onRemoveClick,
            modifier = Modifier.testTag("removeCustomWordButton_${customWord.id}")
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = stringResource(id = R.string.settings_remove_word_cd)
            )
        }
    }
}
