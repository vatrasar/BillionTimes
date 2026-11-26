package com.assiya.translateandfix.core.data.spellcheck

import com.assiya.translateandfix.core.config.AppConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import kotlin.math.min

class SymSpellEngine(
    private val maxEditDistance: Int = AppConstants.MAX_EDIT_DISTANCE,
    private val prefixLength: Int = AppConstants.SYMSPELL_PREFIX_LENGTH,
    private val maxIndexedSuggestionWords: Int = AppConstants.MAX_INDEXED_SUGGESTION_WORDS
) {

    private val words = HashMap<String, Long>(160_000)
    private var deleteShards: List<Map<String, List<String>>> = emptyList()
    private var maxDictionaryWordLength = 0

    private data class CandidateMatch(
        val term: String,
        val distance: Int,
        val frequency: Long
    )

    /**
     * Loads frequency dictionary entries (`word frequency` per line) from [inputStream] and builds
     * the suggestion index synchronously.
     *
     * Invoked by: SymSpellEngineTest.
     */
    fun loadFromStream(inputStream: InputStream) {
        readWordsFromStream(inputStream)
        val indexTerms = selectTermsToIndex()
        deleteShards = listOf(buildShard(indexTerms))
    }

    /**
     * Loads frequency dictionary entries from [inputStream] on Dispatchers.IO and builds the
     * SymSpell delete index across multiple parallel shards on Dispatchers.Default.
     *
     * Invoked by: SpellEngineRegistry.
     */
    suspend fun loadFromStreamParallel(inputStream: InputStream) {
        withContext(Dispatchers.IO) {
            readWordsFromStream(inputStream)
        }
        val indexTerms = withContext(Dispatchers.Default) {
            selectTermsToIndex()
        }
        if (indexTerms.isEmpty()) {
            deleteShards = emptyList()
            return
        }

        val shardCount = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
        val chunkSize = ((indexTerms.size + shardCount - 1) / shardCount).coerceAtLeast(1)
        val chunks = indexTerms.chunked(chunkSize)

        deleteShards = coroutineScope {
            chunks.map { chunk ->
                async(Dispatchers.Default) {
                    buildShardSuspend(chunk)
                }
            }.awaitAll()
        }
    }

    /**
     * Returns true if [word] exists in the loaded dictionary (case-insensitive).
     *
     * Invoked by: SpellCheckRepositoryImpl.
     */
    fun isKnownWord(word: String): Boolean {
        val normalized = word.lowercase().replace('’', '\'')
        return words.containsKey(normalized)
    }

    /**
     * Returns up to [maxResults] spelling suggestions for [word], ranked by edit distance and
     * corpus frequency while preserving the original capitalization style.
     *
     * Invoked by: SpellCheckRepositoryImpl.
     */
    fun suggest(
        word: String,
        maxResults: Int = AppConstants.MAX_SUGGESTIONS_COUNT
    ): List<String> {
        val normalized = word.lowercase().replace('’', '\'')
        if (normalized.isEmpty()) return emptyList()
        if (normalized.length - maxEditDistance > maxDictionaryWordLength) return emptyList()

        val matches = collectMatches(normalized)
        return matches
            .sortedWith(compareBy<CandidateMatch> { it.distance }.thenByDescending { it.frequency })
            .take(maxResults)
            .map { match -> applyCasing(original = word, suggestion = match.term) }
    }

    private fun readWordsFromStream(inputStream: InputStream) {
        BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
            reader.lineSequence().forEach { line ->
                parseAndStoreWord(line)
            }
        }
    }

    private fun parseAndStoreWord(line: String) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return

        val spaceIdx = trimmed.indexOf(' ')
        if (spaceIdx <= 0) return

        val term = trimmed.substring(0, spaceIdx).lowercase()
        val freq = trimmed.substring(spaceIdx + 1).trim().toLongOrNull() ?: return
        val previous = words[term]
        if (previous != null) {
            if (freq > previous) words[term] = freq
            return
        }

        words[term] = freq
        if (term.length > maxDictionaryWordLength) {
            maxDictionaryWordLength = term.length
        }
    }

    private fun selectTermsToIndex(): List<String> {
        if (words.size <= maxIndexedSuggestionWords) {
            return words.keys.toList()
        }
        return words.entries
            .sortedByDescending { it.value }
            .take(maxIndexedSuggestionWords)
            .map { it.key }
    }

    private fun buildShard(terms: List<String>): Map<String, List<String>> {
        val shard = HashMap<String, MutableList<String>>(terms.size * 4)
        for (term in terms) {
            indexTermIntoShard(term, shard)
        }
        return shard
    }

    private suspend fun buildShardSuspend(terms: List<String>): Map<String, List<String>> {
        val shard = HashMap<String, MutableList<String>>(terms.size * 4)
        for (term in terms) {
            currentCoroutineContext().ensureActive()
            indexTermIntoShard(term, shard)
        }
        return shard
    }

    private fun indexTermIntoShard(term: String, shard: HashMap<String, MutableList<String>>) {
        val edits = generateEditsPrefix(term)
        for (edit in edits) {
            val bucket = shard.getOrPut(edit) { ArrayList(2) }
            bucket.add(term)
        }
    }

    private fun collectMatches(input: String): List<CandidateMatch> {
        val consideredDeletes = HashSet<String>()
        val consideredSuggestions = HashSet<String>()
        val results = ArrayList<CandidateMatch>()
        var bestDistance = maxEditDistance

        words[input]?.let { freq ->
            results.add(CandidateMatch(input, 0, freq))
            return results
        }

        val prefix = if (input.length > prefixLength) input.substring(0, prefixLength) else input
        val queue = ArrayDeque<String>()
        queue.add(prefix)
        consideredDeletes.add(prefix)

        while (queue.isNotEmpty()) {
            val candidate = queue.removeFirst()
            val candidateDist = prefix.length - candidate.length
            if (candidateDist > bestDistance) continue

            bestDistance = evaluateCandidateAcrossShards(
                input = input,
                candidate = candidate,
                consideredSuggestions = consideredSuggestions,
                results = results,
                currentBestDistance = bestDistance
            )

            if (candidateDist < maxEditDistance && candidate.length > 1) {
                enqueueChildDeletes(candidate, consideredDeletes, queue)
            }
        }

        return results
    }

    private fun evaluateCandidateAcrossShards(
        input: String,
        candidate: String,
        consideredSuggestions: HashSet<String>,
        results: ArrayList<CandidateMatch>,
        currentBestDistance: Int
    ): Int {
        var bestDistance = currentBestDistance
        for (shard in deleteShards) {
            val suggestions = shard[candidate] ?: continue
            bestDistance = evaluateBucket(
                input = input,
                suggestions = suggestions,
                consideredSuggestions = consideredSuggestions,
                results = results,
                currentBestDistance = bestDistance
            )
        }
        return bestDistance
    }

    private fun evaluateBucket(
        input: String,
        suggestions: List<String>,
        consideredSuggestions: HashSet<String>,
        results: ArrayList<CandidateMatch>,
        currentBestDistance: Int
    ): Int {
        var bestDistance = currentBestDistance
        for (suggestion in suggestions) {
            if (!consideredSuggestions.add(suggestion)) continue
            val dist = DamerauLevenshtein.distance(input, suggestion, bestDistance)
            if (dist <= bestDistance) {
                val freq = words[suggestion] ?: 0L
                results.add(CandidateMatch(suggestion, dist, freq))
                bestDistance = min(bestDistance, dist)
            }
        }
        return bestDistance
    }

    private fun enqueueChildDeletes(
        word: String,
        consideredDeletes: HashSet<String>,
        queue: ArrayDeque<String>
    ) {
        for (i in word.indices) {
            val deleted = word.removeRange(i, i + 1)
            if (consideredDeletes.add(deleted)) {
                queue.add(deleted)
            }
        }
    }

    private fun generateEditsPrefix(word: String): Set<String> {
        val prefix = if (word.length > prefixLength) word.substring(0, prefixLength) else word
        val result = HashSet<String>()
        if (prefix.length <= maxEditDistance) {
            result.add("")
        }
        generateDeletesRecursive(prefix, 0, result)
        return result
    }

    private fun generateDeletesRecursive(word: String, editDistance: Int, result: HashSet<String>) {
        val nextDistance = editDistance + 1
        if (word.length <= 1) return

        for (i in word.indices) {
            val deleted = word.removeRange(i, i + 1)
            if (result.add(deleted) && nextDistance < maxEditDistance) {
                generateDeletesRecursive(deleted, nextDistance, result)
            }
        }
    }

    private fun applyCasing(original: String, suggestion: String): String {
        if (original.length > 1 && original.all { !it.isLetter() || it.isUpperCase() }) {
            return suggestion.uppercase()
        }
        if (original.firstOrNull()?.isUpperCase() == true) {
            return suggestion.replaceFirstChar { it.titlecase() }
        }
        return suggestion
    }
}
