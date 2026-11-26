package com.assiya.translateandfix.features.editor.navigation

import kotlinx.serialization.Serializable

sealed interface EditorScreen {
    @Serializable
    data object Editor : EditorScreen
}
