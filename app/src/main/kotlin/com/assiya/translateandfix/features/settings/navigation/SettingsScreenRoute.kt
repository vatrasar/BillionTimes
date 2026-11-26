package com.assiya.translateandfix.features.settings.navigation

import kotlinx.serialization.Serializable

sealed interface SettingsScreen {
    @Serializable
    data object Settings : SettingsScreen
}
