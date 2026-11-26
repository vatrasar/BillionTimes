package com.assiya.translateandfix.core.data.repository

import com.assiya.translateandfix.core.data.spellcheck.SpellEngineRegistry
import com.assiya.translateandfix.core.data.spellcheck.SymSpellEngine
import com.assiya.translateandfix.core.data.spellcheck.WordTokenizer
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import com.assiya.translateandfix.core.domain.model.MisspelledWord
import com.assiya.translateandfix.core.domain.model.SpellCheckResult
import com.assiya.translateandfix.core.domain.model.TextToken
import com.assiya.translateandfix.core.domain.repository.SpellCheckRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SpellCheckRepositoryImpl @Inject constructor(
    private val spellEngineRegistry: SpellEngineRegistry,
    private val wordTokenizer: WordTokenizer
) : SpellCheckRepository {

    /**
     * Preloads the offline dictionary engine for [language] off the main thread.
     *
     * Invoked by: PreloadSpellCheckUseCase.
     */
    override suspend fun preload(language: SupportedLanguage) {
        spellEngineRegistry.getEngine(language)
    }

    /**
     * Checks the spelling of [text] for [language] using the offline SymSpell engine, skipping
     * tokens present in [customWords] or [ignoredWords].
     *
     * Invoked by: CheckTextUseCase.
     */
    override suspend fun checkText(
        text: String,
        language: SupportedLanguage,
        customWords: Set<String>,
        ignoredWords: Set<String>
    ): SpellCheckResult {
        if (text.isBlank()) {
            return SpellCheckResult(originalText = text, misspelledWords = emptyList())
        }

        val engine = spellEngineRegistry.getEngine(language)
        return withContext(Dispatchers.Default) {
            val tokens = wordTokenizer.tokenize(text)
            val misspelled = ArrayList<MisspelledWord>()

            for (token in tokens) {
                coroutineContext.ensureActive()
                val issue = evaluateToken(token, engine, customWords, ignoredWords)
                if (issue != null) {
                    misspelled.add(issue)
                }
            }

            SpellCheckResult(originalText = text, misspelledWords = misspelled)
        }
    }

    private fun evaluateToken(
        token: TextToken,
        engine: SymSpellEngine,
        customWords: Set<String>,
        ignoredWords: Set<String>
    ): MisspelledWord? {
        val normalized = token.word.lowercase()
        if (normalized.length <= 1) return null
        if (normalized in customWords || normalized in ignoredWords) return null
        if (engine.isKnownWord(normalized)) return null

        return MisspelledWord(
            word = token.word,
            startIndex = token.startIndex,
            endIndex = token.endIndex,
            suggestions = engine.suggest(token.word)
        )
    }
}
