package com.example.puzzles

import kotlin.random.Random

data class SudokuPuzzle(
    val level: Int,
    val initialBoard: List<Int>, // 81 ints, 0 = empty
    val solution: List<Int>      // 81 ints, 1..9
)

object SudokuEngine {

    // Verified valid solved 9x9 Sudoku grid
    private val baseSolution = intArrayOf(
        5, 3, 4, 6, 7, 8, 9, 1, 2,
        6, 7, 2, 1, 9, 5, 3, 4, 8,
        1, 9, 8, 3, 4, 2, 5, 6, 7,
        8, 5, 9, 7, 6, 1, 4, 2, 3,
        4, 2, 6, 8, 5, 3, 7, 9, 1,
        7, 1, 3, 9, 2, 4, 8, 5, 6,
        9, 6, 1, 5, 3, 7, 2, 8, 4,
        2, 8, 7, 4, 1, 9, 6, 3, 5,
        3, 4, 5, 2, 8, 6, 1, 7, 9
    )

    fun generate(level: Int, seedOffset: Int = 0): SudokuPuzzle {
        val clampedLevel = level.coerceIn(1, 30)\n        val difficultyTier = ((clampedLevel - 1) / 3 + 1).coerceIn(1, 10)
        val rng = Random(clampedLevel * 104729 + seedOffset * 7919)

        // 1. Copy base grid into 9x9 matrix
        val grid = Array(9) { r -> IntArray(9) { c -> baseSolution[r * 9 + c] } }

        // 2. Permute digits 1..9
        val digits = (1..9).shuffled(rng)
        for (r in 0..8) {
            for (c in 0..8) {
                grid[r][c] = digits[grid[r][c] - 1]
            }
        }

        // 3. Shuffle rows within each 3-row band
        for (band in 0..2) {
            val order = listOf(0, 1, 2).shuffled(rng)
            val copy = Array(3) { i -> grid[band * 3 + i].clone() }
            for (i in 0..2) grid[band * 3 + i] = copy[order[i]]
        }

        // 4. Shuffle columns within each 3-column stack
        for (stack in 0..2) {
            val order = listOf(0, 1, 2).shuffled(rng)
            for (r in 0..8) {
                val c0 = grid[r][stack * 3]
                val c1 = grid[r][stack * 3 + 1]
                val c2 = grid[r][stack * 3 + 2]
                val cols = intArrayOf(c0, c1, c2)
                for (i in 0..2) grid[r][stack * 3 + i] = cols[order[i]]
            }
        }

        // 5. Shuffle 3-row bands
        val bandOrder = listOf(0, 1, 2).shuffled(rng)
        val copyGrid = Array(9) { r -> grid[r].clone() }
        for (b in 0..2) {
            for (i in 0..2) {
                grid[b * 3 + i] = copyGrid[bandOrder[b] * 3 + i]
            }
        }

        // 6. Optional transpose
        if (rng.nextBoolean()) {
            for (r in 0..8) {
                for (c in r + 1..8) {
                    val tmp = grid[r][c]
                    grid[r][c] = grid[c][r]
                    grid[c][r] = tmp
                }
            }
        }

        val solutionList = MutableList(81) { idx -> grid[idx / 9][idx % 9] }

        // Givens decrease smoothly from 46 (Level 1) down to 26 (Level 10)
        val givensTarget = (46 - (difficultyTier - 1) * 2).coerceIn(26, 46)
        val board = solutionList.toMutableList()

        // Remove cells in symmetric pairs to keep clean visual balance
        val indices = (0 until 41).shuffled(rng)
        var remaining = 81
        for (idx in indices) {
            if (remaining <= givensTarget) break
            val sym = 80 - idx
            if (idx == sym) {
                board[idx] = 0
                remaining -= 1
            } else if (remaining - 2 >= givensTarget - 1) {
                board[idx] = 0
                board[sym] = 0
                remaining -= 2
            }
        }

        return SudokuPuzzle(
            level = clampedLevel,
            initialBoard = board,
            solution = solutionList
        )
    }

    fun hasConflict(board: List<Int>, index: Int): Boolean {
        val value = board[index]
        if (value == 0) return false
        val row = index / 9
        val col = index % 9
        val boxRow = (row / 3) * 3
        val boxCol = (col / 3) * 3

        for (i in 0..8) {
            if (i != col && board[row * 9 + i] == value) return true
            if (i != row && board[i * 9 + col] == value) return true
        }
        for (r in boxRow until boxRow + 3) {
            for (c in boxCol until boxCol + 3) {
                val idx = r * 9 + c
                if (idx != index && board[idx] == value) return true
            }
        }
        return false
    }

    fun isSolved(board: List<Int>): Boolean {
        if (board.any { it == 0 }) return false
        return (0 until 81).none { hasConflict(board, it) }
    }
}
