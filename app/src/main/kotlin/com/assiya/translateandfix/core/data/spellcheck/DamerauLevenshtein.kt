package com.assiya.translateandfix.core.data.spellcheck

import kotlin.math.abs
import kotlin.math.min

object DamerauLevenshtein {

    /**
     * Computes optimal string alignment Damerau-Levenshtein distance between [source] and [target],
     * returning [maxDistance] + 1 early when the edit distance exceeds [maxDistance].
     *
     * Invoked by: SymSpellEngine.
     */
    fun distance(source: String, target: String, maxDistance: Int): Int {
        if (source == target) return 0
        if (abs(source.length - target.length) > maxDistance) return maxDistance + 1
        if (source.isEmpty()) return target.length
        if (target.isEmpty()) return source.length

        val rows = source.length + 1
        val cols = target.length + 1
        val matrix = Array(rows) { IntArray(cols) }

        for (i in 0 until rows) matrix[i][0] = i
        for (j in 0 until cols) matrix[0][j] = j

        for (i in 1 until rows) {
            val rowMin = fillRow(matrix, source, target, i, cols)
            if (rowMin > maxDistance && i >= target.length) {
                return maxDistance + 1
            }
        }

        val result = matrix[source.length][target.length]
        return if (result <= maxDistance) result else maxDistance + 1
    }

    private fun fillRow(
        matrix: Array<IntArray>,
        source: String,
        target: String,
        row: Int,
        cols: Int
    ): Int {
        var rowMin = Int.MAX_VALUE
        for (col in 1 until cols) {
            val cell = computeCell(matrix, source, target, row, col)
            matrix[row][col] = cell
            if (cell < rowMin) {
                rowMin = cell
            }
        }
        return rowMin
    }

    private fun computeCell(
        matrix: Array<IntArray>,
        source: String,
        target: String,
        row: Int,
        col: Int
    ): Int {
        val cost = if (source[row - 1] == target[col - 1]) 0 else 1
        val deletion = matrix[row - 1][col] + 1
        val insertion = matrix[row][col - 1] + 1
        val substitution = matrix[row - 1][col - 1] + cost
        var best = min(deletion, min(insertion, substitution))

        if (isTransposition(source, target, row, col)) {
            val transposition = matrix[row - 2][col - 2] + cost
            best = min(best, transposition)
        }
        return best
    }

    private fun isTransposition(source: String, target: String, row: Int, col: Int): Boolean {
        return row > 1 &&
            col > 1 &&
            source[row - 1] == target[col - 2] &&
            source[row - 2] == target[col - 1]
    }
}
