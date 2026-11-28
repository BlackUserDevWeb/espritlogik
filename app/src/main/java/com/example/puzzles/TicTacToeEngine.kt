package com.example.puzzles

import kotlin.random.Random

enum class TttCell { EMPTY, PLAYER_X, AI_O, BLOCKED }

data class TicTacToeConfig(
    val level: Int,
    val gridSize: Int,
    val winLength: Int,
    val blockedCells: Set<Int>,
    val aiSkill: Int // 1 = novice, 2 = tactical, 3 = minimax/alpha-beta
)

object TicTacToeEngine {

    fun configForLevel(level: Int, seedOffset: Int = 0): TicTacToeConfig {
        val l = level.coerceIn(1, 10)
        return when (l) {
            1 -> TicTacToeConfig(l, 3, 3, emptySet(), aiSkill = 1)
            2 -> TicTacToeConfig(l, 3, 3, emptySet(), aiSkill = 2)
            3 -> TicTacToeConfig(l, 3, 3, emptySet(), aiSkill = 3)
            4 -> TicTacToeConfig(l, 4, 3, setOf(5, 10), aiSkill = 2)
            5 -> TicTacToeConfig(l, 4, 4, emptySet(), aiSkill = 2)
            6 -> TicTacToeConfig(l, 4, 4, setOf(0, 15), aiSkill = 3)
            7 -> TicTacToeConfig(l, 5, 4, setOf(12), aiSkill = 2)
            8 -> TicTacToeConfig(l, 5, 4, setOf(6, 18), aiSkill = 3)
            9 -> TicTacToeConfig(l, 5, 4, setOf(2, 12, 22), aiSkill = 3)
            else -> {
                val rng = Random(l * 911 + seedOffset * 131)
                val candidates = listOf(1, 3, 6, 8, 12, 16, 18, 21, 23).shuffled(rng).take(3).toSet()
                TicTacToeConfig(l, 5, 4, candidates, aiSkill = 3)
            }
        }
    }

    fun initialBoard(config: TicTacToeConfig): List<TttCell> {
        return List(config.gridSize * config.gridSize) { idx ->
            if (idx in config.blockedCells) TttCell.BLOCKED else TttCell.EMPTY
        }
    }

    fun checkWinner(board: List<TttCell>, size: Int, winLength: Int): TttCell? {
        val dirs = listOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for (r in 0 until size) {
            for (c in 0 until size) {
                val cell = board[r * size + c]
                if (cell != TttCell.PLAYER_X && cell != TttCell.AI_O) continue
                for ((dr, dc) in dirs) {
                    var count = 1
                    var nr = r + dr
                    var nc = c + dc
                    while (nr in 0 until size && nc in 0 until size && board[nr * size + nc] == cell) {
                        count++
                        if (count >= winLength) return cell
                        nr += dr
                        nc += dc
                    }
                }
            }
        }
        return null
    }

    fun winningLineIndices(board: List<TttCell>, size: Int, winLength: Int): Set<Int> {
        val dirs = listOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for (r in 0 until size) {
            for (c in 0 until size) {
                val cell = board[r * size + c]
                if (cell != TttCell.PLAYER_X && cell != TttCell.AI_O) continue
                for ((dr, dc) in dirs) {
                    val line = mutableListOf(r * size + c)
                    var nr = r + dr
                    var nc = c + dc
                    while (nr in 0 until size && nc in 0 until size && board[nr * size + nc] == cell) {
                        line.add(nr * size + nc)
                        if (line.size >= winLength) return line.toSet()
                        nr += dr
                        nc += dc
                    }
                }
            }
        }
        return emptySet()
    }

    fun isBoardFull(board: List<TttCell>): Boolean = board.none { it == TttCell.EMPTY }

    fun pickAiMove(board: List<TttCell>, config: TicTacToeConfig): Int {
        val emptyIndices = board.indices.filter { board[it] == TttCell.EMPTY }
        if (emptyIndices.isEmpty()) return -1

        // Skill 1: occasional smart block/win, mostly random
        if (config.aiSkill == 1) {
            findImmediateWin(board, config, TttCell.AI_O)?.let { return it }
            if (Random.nextFloat() < 0.45f) {
                findImmediateWin(board, config, TttCell.PLAYER_X)?.let { return it }
            }
            return emptyIndices.random()
        }

        // Immediate win or immediate block always checked for skill >= 2
        findImmediateWin(board, config, TttCell.AI_O)?.let { return it }
        findImmediateWin(board, config, TttCell.PLAYER_X)?.let { return it }

        if (config.aiSkill == 2) {
            // Prefer center or cells adjacent to existing AI marks
            val center = (config.gridSize / 2) * config.gridSize + (config.gridSize / 2)
            if (board[center] == TttCell.EMPTY) return center
            return emptyIndices.maxByOrNull { scoreCellHeuristic(board, it, config) } ?: emptyIndices.random()
        }

        // Skill 3: Full minimax for 3x3, depth-limited alpha-beta for 4x4/5x5
        val maxDepth = when (config.gridSize) {
            3 -> 9
            4 -> 4
            else -> 3
        }
        var bestScore = Int.MIN_VALUE
        var bestMove = emptyIndices.first()
        val mutable = board.toMutableList()
        val orderedMoves = emptyIndices.sortedByDescending { scoreCellHeuristic(board, it, config) }

        for (move in orderedMoves) {
            mutable[move] = TttCell.AI_O
            val score = minimax(
                board = mutable,
                size = config.gridSize,
                winLength = config.winLength,
                depth = maxDepth - 1,
                alpha = Int.MIN_VALUE,
                beta = Int.MAX_VALUE,
                isMaximizing = false
            )
            mutable[move] = TttCell.EMPTY
            if (score > bestScore) {
                bestScore = score
                bestMove = move
            }
        }
        return bestMove
    }

    private fun findImmediateWin(board: List<TttCell>, config: TicTacToeConfig, target: TttCell): Int? {
        val mutable = board.toMutableList()
        for (i in board.indices) {
            if (mutable[i] == TttCell.EMPTY) {
                mutable[i] = target
                val won = checkWinner(mutable, config.gridSize, config.winLength) == target
                mutable[i] = TttCell.EMPTY
                if (won) return i
            }
        }
        return null
    }

    private fun scoreCellHeuristic(board: List<TttCell>, idx: Int, config: TicTacToeConfig): Int {
        val size = config.gridSize
        val r = idx / size
        val c = idx % size
        val centerDist = kotlin.math.abs(r - size / 2) + kotlin.math.abs(c - size / 2)
        var score = 10 - centerDist * 2
        // Bonus for neighboring AI_O or PLAYER_X
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until size && nc in 0 until size) {
                    when (board[nr * size + nc]) {
                        TttCell.AI_O -> score += 3
                        TttCell.PLAYER_X -> score += 2
                        else -> {}
                    }
                }
            }
        }
        return score
    }

    private fun minimax(
        board: MutableList<TttCell>,
        size: Int,
        winLength: Int,
        depth: Int,
        alpha: Int,
        beta: Int,
        isMaximizing: Boolean
    ): Int {
        val winner = checkWinner(board, size, winLength)
        if (winner == TttCell.AI_O) return 1000 + depth
        if (winner == TttCell.PLAYER_X) return -1000 - depth
        if (depth == 0 || isBoardFull(board)) {
            return evaluateBoard(board, size, winLength)
        }

        var a = alpha
        var b = beta
        if (isMaximizing) {
            var maxEval = Int.MIN_VALUE
            for (i in board.indices) {
                if (board[i] == TttCell.EMPTY) {
                    board[i] = TttCell.AI_O
                    val ev = minimax(board, size, winLength, depth - 1, a, b, false)
                    board[i] = TttCell.EMPTY
                    if (ev > maxEval) maxEval = ev
                    if (ev > a) a = ev
                    if (b <= a) break
                }
            }
            return maxEval
        } else {
            var minEval = Int.MAX_VALUE
            for (i in board.indices) {
                if (board[i] == TttCell.EMPTY) {
                    board[i] = TttCell.PLAYER_X
                    val ev = minimax(board, size, winLength, depth - 1, a, b, true)
                    board[i] = TttCell.EMPTY
                    if (ev < minEval) minEval = ev
                    if (ev < b) b = ev
                    if (b <= a) break
                }
            }
            return minEval
        }
    }

    private fun evaluateBoard(board: List<TttCell>, size: Int, winLength: Int): Int {
        var score = 0
        val dirs = listOf(1 to 0, 0 to 1, 1 to 1, 1 to -1)
        for (r in 0 until size) {
            for (c in 0 until size) {
                for ((dr, dc) in dirs) {
                    val endR = r + dr * (winLength - 1)
                    val endC = c + dc * (winLength - 1)
                    if (endR !in 0 until size || endC !in 0 until size) continue
                    var aiCount = 0
                    var playerCount = 0
                    var blocked = false
                    for (step in 0 until winLength) {
                        when (board[(r + dr * step) * size + (c + dc * step)]) {
                            TttCell.AI_O -> aiCount++
                            TttCell.PLAYER_X -> playerCount++
                            TttCell.BLOCKED -> { blocked = true; break }
                            TttCell.EMPTY -> {}
                        }
                    }
                    if (!blocked) {
                        if (aiCount > 0 && playerCount == 0) score += aiCount * aiCount * 3
                        if (playerCount > 0 && aiCount == 0) score -= playerCount * playerCount * 4
                    }
                }
            }
        }
        return score
    }
}
