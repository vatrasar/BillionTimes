package com.assiya.translateandfix.features.editor.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.assiya.translateandfix.features.editor.presentation.editor.EditorNavEffect
import com.assiya.translateandfix.features.editor.presentation.editor.EditorScreen
import com.assiya.translateandfix.features.editor.presentation.editor.EditorViewModel

fun NavGraphBuilder.setupEditorNavigation(
    navController: NavController,
    onNavigateToSettings: () -> Unit
) {
    composable<EditorScreen.Editor> {
        val viewModel: EditorViewModel = hiltViewModel()

        LaunchedEffect(viewModel) {
            viewModel.navEffect.collect { navEffect ->
                when (navEffect) {
                    EditorNavEffect.NavigateToSettings -> onNavigateToSettings()
                }
            }
        }

        EditorScreen(viewModel = viewModel)
    }
}
