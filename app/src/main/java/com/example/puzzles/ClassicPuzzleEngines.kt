package com.example.puzzles

import kotlin.random.Random

/** Shared deterministic puzzle models for the five games introduced in EspritLogik Pro. */

enum class Move2048 { LEFT, RIGHT, UP, DOWN }

data class Move2048Result(val board: List<Int>, val changed: Boolean, val mergedValue: Int)

object Game2048Engine {
    const val SIZE = 4

    fun targetForLevel(level: Int): Int = 128 shl ((level - 1).coerceIn(0, 20) / 3)

    fun initialBoard(level: Int, seed: Int = level): List<Int> {
        val board = MutableList(SIZE * SIZE) { 0 }
        spawn(board, Random(seed))
        spawn(board, Random(seed * 31 + 7))
        return board
    }

    fun move(board: List<Int>, direction: Move2048, seed: Int): Move2048Result {
        require(board.size == SIZE * SIZE)
        val next = board.toMutableList()
        var totalMerged = 0
        for (line in 0 until SIZE) {
            val indices = when (direction) {
                Move2048.LEFT -> (0 until SIZE).map { line * SIZE + it }
                Move2048.RIGHT -> (0 until SIZE).map { line * SIZE + (SIZE - 1 - it) }
                Move2048.UP -> (0 until SIZE).map { it * SIZE + line }
                Move2048.DOWN -> (0 until SIZE).map { (SIZE - 1 - it) * SIZE + line }
            }
            val values = indices.map { next[it] }.filter { it != 0 }.toMutableList()
            val merged = mutableListOf<Int>()
            var i = 0
            while (i < values.size) {
                if (i + 1 < values.size && values[i] == values[i + 1]) {
                    val value = values[i] * 2
                    merged += value
                    totalMerged += value
                    i += 2
                } else {
                    merged += values[i]
                    i++
                }
            }
            while (merged.size < SIZE) merged += 0
            indices.forEachIndexed { index, cell -> next[cell] = merged[index] }
        }
        val changed = next != board
        if (changed) spawn(next, Random(seed))
        return Move2048Result(next, changed, totalMerged)
    }

    fun hasWon(board: List<Int>, level: Int): Boolean = board.any { it >= targetForLevel(level) }

    fun canMove(board: List<Int>): Boolean {
        if (board.any { it == 0 }) return true
        for (r in 0 until SIZE) for (c in 0 until SIZE) {
            val value = board[r * SIZE + c]
            if (c + 1 < SIZE && board[r * SIZE + c + 1] == value) return true
            if (r + 1 < SIZE && board[(r + 1) * SIZE + c] == value) return true
        }
        return false
    }

    private fun spawn(board: MutableList<Int>, random: Random) {
        val empty = board.indices.filter { board[it] == 0 }
        if (empty.isNotEmpty()) board[empty[random.nextInt(empty.size)]] = if (random.nextInt(10) == 0) 4 else 2
    }
}

data class MemoryCard(val id: Int, val pairId: Int, val isRevealed: Boolean = false, val isMatched: Boolean = false)
data class MemoryPuzzle(val cards: List<MemoryCard>, val pairsCount: Int)

object MemoryGameEngine {
    fun create(level: Int, seed: Int = level): MemoryPuzzle {
        val pairs = (4 + (level - 1) / 4).coerceAtMost(12)
        val cards = (0 until pairs).flatMap { pair -> listOf(pair, pair) }
            .shuffled(Random(seed))
            .mapIndexed { index, pair -> MemoryCard(id = index, pairId = pair) }
        return MemoryPuzzle(cards, pairs)
    }

    fun reveal(cards: List<MemoryCard>, firstId: Int, secondId: Int): List<MemoryCard> {
        require(firstId != secondId)
        val first = cards.firstOrNull { it.id == firstId } ?: return cards
        val second = cards.firstOrNull { it.id == secondId } ?: return cards
        if (first.isMatched || second.isMatched || first.isRevealed || second.isRevealed) return cards
        val match = first.pairId == second.pairId
        return cards.map { card ->
            when (card.id) {
                firstId, secondId -> card.copy(isRevealed = match, isMatched = match)
                else -> card
            }
        }
    }

    fun hideUnmatched(cards: List<MemoryCard>): List<MemoryCard> =
        cards.map { if (it.isMatched) it else it.copy(isRevealed = false) }

    fun isSolved(cards: List<MemoryCard>): Boolean = cards.isNotEmpty() && cards.all { it.isMatched }
}

data class WordPlacement(val word: String, val startIndex: Int, val rowStep: Int, val colStep: Int)
data class WordSearchPuzzle(
    val size: Int,
    val letters: List<Char>,
    val words: List<String>,
    val placements: List<WordPlacement>
)

object WordSearchEngine {
    private val wordBank = listOf(
        "LOGIQUE", "MEMOIRE", "CALCUL", "SUDOKU", "RAISON", "PUZZLE", "ENIGME", "ESPRIT",
        "PLANETE", "SCIENCE", "ENERGIE", "VECTEUR", "MATRICE", "FORMULE", "STRATEGIE",
        "OBSERVE", "DEDUCTION", "PROBLEME", "SOLUTION", "REFLEXION", "GEOMETRIE", "NOMBRE",
        "LANGAGE", "ANALYSE", "PATTERN", "MYSTERE", "CHIFFRE", "EQUATION", "HORIZON", "MENTAL"
    )

    fun create(level: Int, seed: Int = level): WordSearchPuzzle {
        val size = (8 + (level - 1) / 6).coerceAtMost(12)
        val count = (4 + (level - 1) / 4).coerceAtMost(10)
        val random = Random(seed)
        val words = wordBank.shuffled(random).filter { it.length <= size }.take(count)
        val grid = MutableList(size * size) { '\u0000' }
        val placements = mutableListOf<WordPlacement>()
        val directions = listOf(0 to 1, 1 to 0, 1 to 1, -1 to 1, 0 to -1, -1 to 0, -1 to -1, 1 to -1)

        words.forEach { word ->
            var placement: WordPlacement? = null
            repeat(120) {
                if (placement == null) {
                    val (dr, dc) = directions[random.nextInt(directions.size)]
                    val row = random.nextInt(size)
                    val col = random.nextInt(size)
                    val endRow = row + (word.length - 1) * dr
                    val endCol = col + (word.length - 1) * dc
                    if (endRow in 0 until size && endCol in 0 until size) {
                        val indices = word.indices.map { (row + it * dr) * size + col + it * dc }
                        if (indices.indices.all { grid[indices[it]] == '\u0000' || grid[indices[it]] == word[it] }) {
                            indices.forEachIndexed { i, index -> grid[index] = word[i] }
                            placement = WordPlacement(word, row * size + col, dr, dc)
                        }
                    }
                }
            }
            if (placement == null) {
                val row = placements.size % size
                val start = row * size
                word.forEachIndexed { i, ch -> grid[start + i] = ch }
                placement = WordPlacement(word, start, 0, 1)
            }
            placements += placement!!
        }
        grid.indices.filter { grid[it] == '\u0000' }.forEach { grid[it] = ('A'.code + random.nextInt(26)).toChar() }
        return WordSearchPuzzle(size, grid, words, placements)
    }

    fun isWordSelected(puzzle: WordSearchPuzzle, word: String, selectedIndices: List<Int>): Boolean {
        val placement = puzzle.placements.firstOrNull { it.word == word } ?: return false
        val expected = word.indices.map { i ->
            val row = placement.startIndex / puzzle.size + i * placement.rowStep
            val col = placement.startIndex % puzzle.size + i * placement.colStep
            row * puzzle.size + col
        }
        return selectedIndices == expected || selectedIndices == expected.reversed()
    }
}

data class MatchstickPuzzle(
    val level: Int,
    val equation: String,
    val solution: String,
    val movesRequired: Int,
    val hintFr: String
)

object MatchstickPuzzleEngine {
    private val puzzles = listOf(
        MatchstickPuzzle(1, "6 - 4 = 4", "6 - 2 = 4", 1, "Déplacez une allumette pour transformer le 4 de gauche."),
        MatchstickPuzzle(2, "9 + 3 = 5", "9 - 3 = 6", 2, "Modifiez le signe et le résultat."),
        MatchstickPuzzle(3, "8 - 3 = 3", "8 - 5 = 3", 1, "Un seul chiffre doit changer."),
        MatchstickPuzzle(4, "5 + 5 = 9", "5 + 4 = 9", 1, "Réduisez le deuxième terme d'une unité.")
    )

    fun getPuzzle(level: Int): MatchstickPuzzle {
        val base = puzzles[(level - 1) % puzzles.size]
        return base.copy(level = level)
    }
}

data class HanoiState(val pegs: List<List<Int>>, val moves: Int, val diskCount: Int) {
    val isSolved: Boolean get() = pegs[2].size == diskCount
}

object HanoiEngine {
    fun diskCountForLevel(level: Int): Int = (3 + (level - 1) / 5).coerceAtMost(8)

    fun initialState(level: Int): HanoiState {
        val disks = diskCountForLevel(level)
        return HanoiState(listOf((disks downTo 1).toList(), emptyList(), emptyList()), 0, disks)
    }

    fun move(state: HanoiState, from: Int, to: Int): HanoiState? {
        if (from !in 0..2 || to !in 0..2 || from == to) return null
        val source = state.pegs[from]
        val target = state.pegs[to]
        val disk = source.lastOrNull() ?: return null
        if (target.lastOrNull()?.let { it < disk } == true) return null
        val pegs = state.pegs.map { it.toMutableList() }
        pegs[from].removeAt(pegs[from].lastIndex)
        pegs[to].add(disk)
        return HanoiState(pegs.map { it.toList() }, state.moves + 1, state.diskCount)
    }

    fun minimumMoves(level: Int): Int = (1 shl diskCountForLevel(level)) - 1
}
