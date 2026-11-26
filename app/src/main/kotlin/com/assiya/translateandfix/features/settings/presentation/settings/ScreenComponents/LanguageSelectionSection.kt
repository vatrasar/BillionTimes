package com.assiya.translateandfix.features.settings.presentation.settings.ScreenComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.assiya.translateandfix.R
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage

/**
 * Purpose: Settings card for selecting source and target languages, showing an informational note
 * when both languages match and LLM translation is skipped.
 * Usage: Rendered inside SettingsScreen.
 * Key UI elements: Source/Target FilterChip rows, same-language Surface notice.
 * Used In: SettingsScreen.
 */
@Composable
fun LanguageSelectionSection(
    sourceLanguage: SupportedLanguage,
    targetLanguage: SupportedLanguage,
    isSameLanguage: Boolean,
    onSourceLanguageSelected: (SupportedLanguage) -> Unit,
    onTargetLanguageSelected: (SupportedLanguage) -> Unit,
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
            Text(
                text = stringResource(id = R.string.settings_languages_section_title),
                style = MaterialTheme.typography.titleMedium
            )
            LanguageChipGroup(
                label = stringResource(id = R.string.settings_source_language_label),
                selected = sourceLanguage,
                tagPrefix = "sourceLanguage",
                onSelect = onSourceLanguageSelected
            )
            LanguageChipGroup(
                label = stringResource(id = R.string.settings_target_language_label),
                selected = targetLanguage,
                tagPrefix = "targetLanguage",
                onSelect = onTargetLanguageSelected
            )
            if (isSameLanguage) {
                SameLanguageBanner()
            }
        }
    }
}

@Composable
private fun LanguageChipGroup(
    label: String,
    selected: SupportedLanguage,
    tagPrefix: String,
    onSelect: (SupportedLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.testTag("${tagPrefix}Selector"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SupportedLanguage.entries.forEach { language ->
                val textRes = when (language) {
                    SupportedLanguage.ENGLISH -> R.string.language_english
                    SupportedLanguage.POLISH -> R.string.language_polish
                }
                FilterChip(
                    selected = language == selected,
                    onClick = { onSelect(language) },
                    label = { Text(text = stringResource(id = textRes)) },
                    modifier = Modifier.testTag("${tagPrefix}_${language.code}")
                )
            }
        }
    }
}

@Composable
private fun SameLanguageBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = stringResource(id = R.string.settings_same_language_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(12.dp)
        )
    }
}
