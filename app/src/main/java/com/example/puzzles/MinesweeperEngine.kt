package com.example.puzzles

import kotlin.random.Random

data class MinesweeperCell(
    val index: Int,
    val isMine: Boolean = false,
    val adjacentMines: Int = 0,
    val isRevealed: Boolean = false,
    val isFlagged: Boolean = false
)

data class MinesweeperConfig(
    val level: Int,
    val size: Int,
    val mineCount: Int
)

object MinesweeperEngine {

    fun configForLevel(level: Int): MinesweeperConfig {
        return when (level.coerceIn(1, 10)) {
            1 -> MinesweeperConfig(1, 6, 5)
            2 -> MinesweeperConfig(2, 6, 7)
            3 -> MinesweeperConfig(3, 7, 9)
            4 -> MinesweeperConfig(4, 7, 11)
            5 -> MinesweeperConfig(5, 8, 12)
            6 -> MinesweeperConfig(6, 8, 15)
            7 -> MinesweeperConfig(7, 9, 16)
            8 -> MinesweeperConfig(8, 9, 19)
            9 -> MinesweeperConfig(9, 10, 20)
            else -> MinesweeperConfig(10, 10, 24)
        }
    }

    fun emptyBoard(config: MinesweeperConfig): List<MinesweeperCell> =
        List(config.size * config.size) { MinesweeperCell(index = it) }

    fun populateMines(
        config: MinesweeperConfig,
        safeIndex: Int,
        seedOffset: Int = 0
    ): List<MinesweeperCell> {
        val size = config.size
        val safeRow = safeIndex / size
        val safeCol = safeIndex % size
        val excluded = mutableSetOf<Int>()
        for (dr in -1..1) {
            for (dc in -1..1) {
                val nr = safeRow + dr
                val nc = safeCol + dc
                if (nr in 0 until size && nc in 0 until size) {
                    excluded.add(nr * size + nc)
                }
            }
        }

        val rng = Random(config.level * 31337 + safeIndex * 97 + seedOffset * 7919)
        val candidates = (0 until size * size).filter { it !in excluded }.shuffled(rng)
        val mineIndices = candidates.take(config.mineCount).toSet()

        return List(size * size) { idx ->
            val r = idx / size
            val c = idx % size
            var adj = 0
            for (dr in -1..1) {
                for (dc in -1..1) {
                    if (dr == 0 && dc == 0) continue
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until size && nc in 0 until size) {
                        if ((nr * size + nc) in mineIndices) adj++
                    }
                }
            }
            MinesweeperCell(
                index = idx,
                isMine = idx in mineIndices,
                adjacentMines = adj
            )
        }
    }

    fun revealCell(board: List<MinesweeperCell>, size: Int, index: Int): List<MinesweeperCell> {
        val target = board[index]
        if (target.isRevealed || target.isFlagged) return board

        val mutable = board.toMutableList()
        if (target.isMine) {
            // Reveal all mines on explosion
            for (i in mutable.indices) {
                if (mutable[i].isMine) {
                    mutable[i] = mutable[i].copy(isRevealed = true)
                }
            }
            return mutable
        }

        // Flood-fill BFS for zero-adjacent cells
        val queue = ArrayDeque<Int>()
        val visited = mutableSetOf<Int>()
        queue.add(index)
        visited.add(index)

        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            val cell = mutable[curr]
            if (cell.isFlagged || cell.isMine) continue
            mutable[curr] = cell.copy(isRevealed = true)

            if (cell.adjacentMines == 0) {
                val r = curr / size
                val c = curr % size
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0 until size && nc in 0 until size) {
                            val nIdx = nr * size + nc
                            if (nIdx !in visited && !mutable[nIdx].isRevealed && !mutable[nIdx].isMine) {
                                visited.add(nIdx)
                                queue.add(nIdx)
                            }
                        }
                    }
                }
            }
        }
        return mutable
    }

    fun isWon(board: List<MinesweeperCell>): Boolean {
        return board.all { it.isMine || it.isRevealed }
    }

    fun isLost(board: List<MinesweeperCell>): Boolean {
        return board.any { it.isMine && it.isRevealed }
    }
}
