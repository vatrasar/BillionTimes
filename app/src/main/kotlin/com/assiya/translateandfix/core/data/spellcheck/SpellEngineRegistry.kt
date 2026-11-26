package com.assiya.translateandfix.core.data.spellcheck

import android.content.Context
import com.assiya.translateandfix.core.config.AppConstants
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.EnumMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpellEngineRegistry @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val mutex = Mutex()
    private val engines = EnumMap<SupportedLanguage, SymSpellEngine>(SupportedLanguage::class.java)

    /**
     * Lazily or eagerly loads and returns the [SymSpellEngine] for the requested [language]
     * using parallel shard construction off the main thread.
     *
     * Invoked by: SpellCheckRepositoryImpl.
     */
    suspend fun getEngine(language: SupportedLanguage): SymSpellEngine {
        engines[language]?.let { return it }

        return mutex.withLock {
            engines[language]?.let { return@withLock it }
            val loaded = loadEngineForLanguage(language)
            engines[language] = loaded
            loaded
        }
    }

    private suspend fun loadEngineForLanguage(language: SupportedLanguage): SymSpellEngine {
        val assetPath = when (language) {
            SupportedLanguage.ENGLISH -> AppConstants.EN_DICTIONARY_ASSET_PATH
            SupportedLanguage.POLISH -> AppConstants.PL_DICTIONARY_ASSET_PATH
        }

        val engine = SymSpellEngine()
        withContext(Dispatchers.IO) {
            context.assets.open(assetPath).use { rawStream ->
                engine.loadFromStreamParallel(rawStream)
            }
        }
        return engine
    }
}
