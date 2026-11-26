package com.assiya.translateandfix.core.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.assiya.translateandfix.core.config.AppConstants
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.AppSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = AppConstants.DATASTORE_NAME
)

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val apiKeyPref = stringPreferencesKey("openrouter_api_key")
    private val modelIdPref = stringPreferencesKey("openrouter_model_id")
    private val sourceLangPref = stringPreferencesKey("source_language")
    private val targetLangPref = stringPreferencesKey("target_language")

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            apiKey = prefs[apiKeyPref].orEmpty(),
            modelId = prefs[modelIdPref]?.takeIf { it.isNotBlank() }
                ?: AppConstants.DEFAULT_OPENROUTER_MODEL,
            sourceLanguage = SupportedLanguage.fromCode(prefs[sourceLangPref]),
            targetLanguage = prefs[targetLangPref]?.let { SupportedLanguage.fromCode(it) }
                ?: SupportedLanguage.POLISH
        )
    }

    suspend fun updateApiKey(apiKey: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[apiKeyPref] = apiKey.trim()
        }
    }

    suspend fun updateModelId(modelId: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[modelIdPref] = modelId.trim()
        }
    }

    suspend fun updateSourceLanguage(language: SupportedLanguage) {
        context.settingsDataStore.edit { prefs ->
            prefs[sourceLangPref] = language.code
        }
    }

    suspend fun updateTargetLanguage(language: SupportedLanguage) {
        context.settingsDataStore.edit { prefs ->
            prefs[targetLangPref] = language.code
        }
    }
}
