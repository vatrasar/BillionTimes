package com.assiya.translateandfix.features.editor.presentation.editor.ScreenComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.assiya.translateandfix.R
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage

/**
 * Purpose: Top app bar for the Editor screen displaying the app title, active language pair badge,
 * and Settings navigation button.
 * Usage: Rendered in the Scaffold topBar slot of EditorScreen.
 * Key UI elements: TopAppBar, language pair Surface pill, Settings IconButton.
 * Used In: EditorScreen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorTopBar(
    sourceLanguage: SupportedLanguage,
    targetLanguage: SupportedLanguage,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.editor_title),
                    style = MaterialTheme.typography.titleLarge
                )
                LanguageBadge(
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage
                )
            }
        },
        actions = {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("settingsButton")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(id = R.string.editor_settings_cd)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
private fun LanguageBadge(
    sourceLanguage: SupportedLanguage,
    targetLanguage: SupportedLanguage,
    modifier: Modifier = Modifier
) {
    val label = if (sourceLanguage == targetLanguage) {
        stringResource(id = R.string.editor_mode_spell_only, sourceLanguage.shortCode)
    } else {
        stringResource(
            id = R.string.editor_mode_translate,
            sourceLanguage.shortCode,
            targetLanguage.shortCode
        )
    }

    Surface(
        modifier = modifier.testTag("languagePairBadge"),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
