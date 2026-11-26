package com.assiya.translateandfix.coreTests

import com.assiya.translateandfix.core.data.spellcheck.WordTokenizer
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class WordTokenizerTest {

    private val tokenizer = WordTokenizer()

    @Test
    fun tokenize_withPunctuationAndContractions_preservesExactIndices() {
        val text = "Hello, don't stop!"

        val tokens = tokenizer.tokenize(text)

        assertThat(tokens).hasSize(3)
        assertThat(tokens[0].word).isEqualTo("Hello")
        assertThat(text.substring(tokens[0].startIndex, tokens[0].endIndex)).isEqualTo("Hello")
        assertThat(tokens[1].word).isEqualTo("don't")
        assertThat(text.substring(tokens[1].startIndex, tokens[1].endIndex)).isEqualTo("don't")
        assertThat(tokens[2].word).isEqualTo("stop")
        assertThat(text.substring(tokens[2].startIndex, tokens[2].endIndex)).isEqualTo("stop")
    }

    @Test
    fun tokenize_withPolishDiacriticsAndNumbers_skipsStandaloneNumbers() {
        val text = "Zażółć 123 gęślą jaźń"

        val tokens = tokenizer.tokenize(text)

        assertThat(tokens.map { it.word }).containsExactly("Zażółć", "gęślą", "jaźń").inOrder()
    }

    @Test
    fun tokenize_withUrlsAndEmails_excludesThemFromTokens() {
        val text = "Check https://example.com or test@domain.org today."

        val tokens = tokenizer.tokenize(text)

        assertThat(tokens.map { it.word }).containsExactly("Check", "or", "today").inOrder()
    }
}
