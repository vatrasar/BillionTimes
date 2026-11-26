package com.assiya.translateandfix.features.settings.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.assiya.translateandfix.features.settings.presentation.settings.SettingsNavEffect
import com.assiya.translateandfix.features.settings.presentation.settings.SettingsScreen
import com.assiya.translateandfix.features.settings.presentation.settings.SettingsViewModel

fun NavGraphBuilder.setupSettingsNavigation(
    onNavigateBack: () -> Unit
) {
    composable<SettingsScreen.Settings> {
        val viewModel: SettingsViewModel = hiltViewModel()

        LaunchedEffect(viewModel) {
            viewModel.navEffect.collect { navEffect ->
                when (navEffect) {
                    SettingsNavEffect.NavigateBack -> onNavigateBack()
                }
            }
        }

        SettingsScreen(viewModel = viewModel)
    }
}
