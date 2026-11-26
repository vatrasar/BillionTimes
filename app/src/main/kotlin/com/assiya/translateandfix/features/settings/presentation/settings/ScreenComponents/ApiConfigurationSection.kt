package com.assiya.translateandfix.features.settings.presentation.settings.ScreenComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.assiya.translateandfix.R

/**
 * Purpose: Settings card for entering the OpenRouter API key (with visibility toggle) and the
 * plain-text OpenRouter model ID.
 * Usage: Rendered inside SettingsScreen.
 * Key UI elements: API Key OutlinedTextField, visibility IconButton, Model ID OutlinedTextField.
 * Used In: SettingsScreen.
 */
@Composable
fun ApiConfigurationSection(
    apiKey: String,
    isApiKeyVisible: Boolean,
    modelId: String,
    onApiKeyChanged: (String) -> Unit,
    onToggleApiKeyVisibility: () -> Unit,
    onModelIdChanged: (String) -> Unit,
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
                text = stringResource(id = R.string.settings_api_section_title),
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = apiKey,
                onValueChange = onApiKeyChanged,
                singleLine = true,
                label = { Text(text = stringResource(id = R.string.settings_api_key_label)) },
                placeholder = { Text(text = stringResource(id = R.string.settings_api_key_placeholder)) },
                visualTransformation = if (isApiKeyVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    ApiKeyVisibilityButton(
                        isVisible = isApiKeyVisible,
                        onToggle = onToggleApiKeyVisibility
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apiKeyTextField")
            )
            OutlinedTextField(
                value = modelId,
                onValueChange = onModelIdChanged,
                singleLine = true,
                label = { Text(text = stringResource(id = R.string.settings_model_id_label)) },
                placeholder = { Text(text = stringResource(id = R.string.settings_model_id_placeholder)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("modelIdTextField")
            )
            Text(
                text = stringResource(id = R.string.settings_model_id_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ApiKeyVisibilityButton(
    isVisible: Boolean,
    onToggle: () -> Unit
) {
    IconButton(
        onClick = onToggle,
        modifier = Modifier.testTag("toggleApiKeyVisibilityButton")
    ) {
        Icon(
            imageVector = if (isVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
            contentDescription = stringResource(id = R.string.settings_toggle_api_key_cd)
        )
    }
}
