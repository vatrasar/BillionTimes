package com.assiya.translateandfix.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.assiya.translateandfix.features.editor.navigation.EditorScreen
import com.assiya.translateandfix.features.editor.navigation.setupEditorNavigation
import com.assiya.translateandfix.features.settings.navigation.SettingsScreen
import com.assiya.translateandfix.features.settings.navigation.setupSettingsNavigation

/**
 * Purpose: Root navigation host connecting Editor and Settings feature navigation graphs.
 * Usage: Hosted inside MainActivity within AssiyaTheme.
 * Key UI elements: NavHost with EditorScreen.Editor as startDestination.
 * Used In: MainActivity.
 */
@Composable
fun AssiyaNavGraph(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = EditorScreen.Editor,
        enterTransition = { fadeIn(animationSpec = tween(180)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
        popEnterTransition = { fadeIn(animationSpec = tween(180)) },
        popExitTransition = { fadeOut(animationSpec = tween(180)) },
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        setupEditorNavigation(
            navController = navController,
            onNavigateToSettings = { navController.navigate(SettingsScreen.Settings) }
        )
        setupSettingsNavigation(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
