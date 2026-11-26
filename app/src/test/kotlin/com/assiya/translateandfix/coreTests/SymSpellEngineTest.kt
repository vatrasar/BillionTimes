package com.assiya.translateandfix.coreTests

import com.assiya.translateandfix.core.data.spellcheck.SymSpellEngine
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SymSpellEngineTest {

    private fun createEngineWithEntries(entries: String): SymSpellEngine {
        return SymSpellEngine().apply {
            loadFromStream(entries.byteInputStream())
        }
    }

    @Test
    fun isKnownWord_withLoadedEnglishWordsAndContractions_returnsTrueCaseInsensitively() {
        val engine = createEngineWithEntries(
            """
            hello 50000
            world 40000
            don't 30000
            """.trimIndent()
        )

        assertThat(engine.isKnownWord("Hello")).isTrue()
        assertThat(engine.isKnownWord("DON'T")).isTrue()
        assertThat(engine.isKnownWord("helo")).isFalse()
    }

    @Test
    fun suggest_withMisspelledCapitalizedWord_preservesCapitalizationAndRanksByFrequency() {
        val engine = createEngineWithEntries(
            """
            hello 500000
            halo 1000
            help 400000
            """.trimIndent()
        )

        val suggestions = engine.suggest("Helo")

        assertThat(suggestions).isNotEmpty()
        assertThat(suggestions.first()).isEqualTo("Hello")
    }

    @Test
    fun suggest_withPolishWordMissingDiacritics_returnsDiacriticCorrection() {
        val engine = createEngineWithEntries(
            """
            zrobić 25000
            żółć 12000
            """.trimIndent()
        )

        val suggestions = engine.suggest("zrobic")

        assertThat(suggestions).contains("zrobić")
    }

    @Test
    fun loadFromStreamParallel_withMultipleEntries_buildsShardsAndSuggestsAccurately() = runTest {
        val entries = """
            hello 500000
            world 400000
            apple 300000
            banana 200000
            orange 100000
            grape 50000
        """.trimIndent()
        val engine = SymSpellEngine()

        engine.loadFromStreamParallel(entries.byteInputStream())

        assertThat(engine.isKnownWord("banana")).isTrue()
        assertThat(engine.suggest("banan")).contains("banana")
        assertThat(engine.suggest("wrld")).contains("world")
    }
}
