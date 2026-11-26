package com.assiya.translateandfix.core.data.spellcheck

import com.assiya.translateandfix.core.domain.model.TextToken

class WordTokenizer {

    private val urlOrEmailRegex = Regex("""https?://\S+|www\.\S+|\S+@\S+\.\S+""", RegexOption.IGNORE_CASE)
    private val wordRegex = Regex("""[\p{L}]+(?:['’][\p{L}]+)*""")

    /**
     * Extracts alphabetic word tokens with exact character indices from [text], skipping URLs,
     * emails, and standalone numbers.
     *
     * Invoked by: SpellCheckRepositoryImpl.
     */
    fun tokenize(text: String): List<TextToken> {
        if (text.isBlank()) return emptyList()

        val excludedRanges = urlOrEmailRegex.findAll(text).map { it.range }.toList()
        return wordRegex.findAll(text)
            .filter { match -> isNotExcluded(match.range, excludedRanges) }
            .map { match ->
                TextToken(
                    word = match.value.replace('’', '\''),
                    startIndex = match.range.first,
                    endIndex = match.range.last + 1
                )
            }
            .toList()
    }

    private fun isNotExcluded(range: IntRange, excludedRanges: List<IntRange>): Boolean {
        return excludedRanges.none { excluded ->
            range.first >= excluded.first && range.last <= excluded.last
        }
    }
}
