package com.example.puzzles

sealed interface KakuroCell {
    data object Solid : KakuroCell
    data class Clue(val downSum: Int? = null, val rightSum: Int? = null) : KakuroCell
    data class Playable(val solutionDigit: Int) : KakuroCell
}

data class KakuroPuzzle(
    val level: Int,
    val size: Int, // Grid is size x size (includes clue row/col)
    val cells: List<KakuroCell>
)

object KakuroEngine {

    /**
     * Helper to build a Kakuro puzzle from a raw matrix where:
     * - 0 = Solid/Blocked
     * - 1..9 = Playable cell with verified solution digit
     * Clue cells (downSum, rightSum) are placed automatically at blocked cells immediately
     * above/left of playable runs with exact sums computed from the solution digits.
     */
    private fun buildFromSolutionMatrix(level: Int, matrix: Array<IntArray>): KakuroPuzzle {
        val size = matrix.size
        val cells = MutableList<KakuroCell>(size * size) { KakuroCell.Solid }

        for (r in 0 until size) {
            for (c in 0 until size) {
                val v = matrix[r][c]
                if (v in 1..9) {
                    cells[r * size + c] = KakuroCell.Playable(v)
                } else {
                    var downSum: Int? = null
                    if (r + 1 < size && matrix[r + 1][c] in 1..9) {
                        var sum = 0
                        var rr = r + 1
                        while (rr < size && matrix[rr][c] in 1..9) {
                            sum += matrix[rr][c]
                            rr++
                        }
                        downSum = sum
                    }
                    var rightSum: Int? = null
                    if (c + 1 < size && matrix[r][c + 1] in 1..9) {
                        var sum = 0
                        var cc = c + 1
                        while (cc < size && matrix[r][cc] in 1..9) {
                            sum += matrix[r][cc]
                            cc++
                        }
                        rightSum = sum
                    }
                    cells[r * size + c] = if (downSum != null || rightSum != null) {
                        KakuroCell.Clue(downSum = downSum, rightSum = rightSum)
                    } else {
                        KakuroCell.Solid
                    }
                }
            }
        }
        return KakuroPuzzle(level = level, size = size, cells = cells)
    }

    private val rawBoards: List<Array<IntArray>> = listOf(
        // Level 1 (4x4 -> 3x3 playable corner)
        arrayOf(
            intArrayOf(0, 0, 0, 0),
            intArrayOf(0, 1, 2, 0),
            intArrayOf(0, 3, 4, 0),
            intArrayOf(0, 0, 0, 0)
        ),
        // Level 2 (4x4 full 3x3)
        arrayOf(
            intArrayOf(0, 0, 0, 0),
            intArrayOf(0, 2, 5, 1),
            intArrayOf(0, 4, 1, 3),
            intArrayOf(0, 1, 3, 0)
        ),
        // Level 3 (5x5 staggered)
        arrayOf(
            intArrayOf(0, 0, 0, 0, 0),
            intArrayOf(0, 1, 3, 0, 0),
            intArrayOf(0, 4, 2, 7, 0),
            intArrayOf(0, 0, 5, 1, 8),
            intArrayOf(0, 0, 0, 2, 6)
        ),
        // Level 4 (5x5)
        arrayOf(
            intArrayOf(0, 0, 0, 0, 0),
            intArrayOf(0, 9, 7, 0, 0),
            intArrayOf(0, 8, 6, 3, 1),
            intArrayOf(0, 2, 1, 9, 4),
            intArrayOf(0, 0, 0, 7, 2)
        ),
        // Level 5 (5x5 cross)
        arrayOf(
            intArrayOf(0, 0, 0, 0, 0),
            intArrayOf(0, 0, 3, 8, 0),
            intArrayOf(0, 1, 4, 2, 9),
            intArrayOf(0, 2, 7, 1, 6),
            intArrayOf(0, 0, 5, 4, 0)
        ),
        // Level 6 (6x6)
        arrayOf(
            intArrayOf(0, 0, 0, 0, 0, 0),
            intArrayOf(0, 4, 1, 0, 8, 9),
            intArrayOf(0, 2, 3, 5, 1, 7),
            intArrayOf(0, 0, 6, 4, 2, 0),
            intArrayOf(0, 7, 2, 1, 9, 3),
            intArrayOf(0, 8, 5, 0, 6, 1)
        ),
        // Level 7 (6x6)
        arrayOf(
            intArrayOf(0, 0, 0, 0, 0, 0),
            intArrayOf(0, 9, 8, 0, 1, 3),
            intArrayOf(0, 7, 6, 2, 4, 5),
            intArrayOf(0, 0, 1, 9, 2, 0),
            intArrayOf(0, 3, 4, 7, 5, 1),
            intArrayOf(0, 2, 5, 0, 8, 6)
        ),
        // Level 8 (6x6)
        arrayOf(
            intArrayOf(0, 0, 0, 0, 0, 0),
            intArrayOf(0, 0, 2, 6, 0, 0),
            intArrayOf(0, 5, 9, 1, 3, 0),
            intArrayOf(0, 8, 4, 2, 7, 9),
            intArrayOf(0, 0, 3, 5, 8, 1),
            intArrayOf(0, 0, 0, 4, 2, 6)
        ),
        // Level 9 (6x6)
        arrayOf(
            intArrayOf(0, 0, 0, 0, 0, 0),
            intArrayOf(0, 6, 9, 1, 0, 0),
            intArrayOf(0, 8, 5, 3, 7, 0),
            intArrayOf(0, 2, 1, 0, 9, 4),
            intArrayOf(0, 0, 7, 4, 8, 5),
            intArrayOf(0, 0, 0, 6, 3, 2)
        ),
        // Level 10 (6x6 rich grid)
        arrayOf(
            intArrayOf(0, 0, 0, 0, 0, 0),
            intArrayOf(0, 3, 8, 0, 7, 9),
            intArrayOf(0, 9, 5, 2, 6, 1),
            intArrayOf(0, 0, 4, 9, 3, 8),
            intArrayOf(0, 6, 1, 7, 2, 0),
            intArrayOf(0, 4, 2, 0, 5, 3)
        )
    )

    fun getPuzzle(level: Int, seedOffset: Int = 0): KakuroPuzzle {
        val idx = ((level - 1 + seedOffset) % rawBoards.size).coerceIn(0, rawBoards.lastIndex)
        return buildFromSolutionMatrix(level, rawBoards[idx])
    }

    fun hasRunConflict(puzzle: KakuroPuzzle, userValues: Map<Int, Int>, index: Int): Boolean {
        val digit = userValues[index] ?: return false
        if (digit !in 1..9) return false
        val size = puzzle.size
        val r = index / size
        val c = index % size

        // Check horizontal run
        val hIndices = mutableListOf<Int>()
        var cc = c
        while (cc >= 0 && puzzle.cells[r * size + cc] is KakuroCell.Playable) cc--
        val hClueCell = if (cc >= 0) puzzle.cells[r * size + cc] as? KakuroCell.Clue else null
        cc++
        while (cc < size && puzzle.cells[r * size + cc] is KakuroCell.Playable) {
            hIndices.add(r * size + cc)
            cc++
        }

        if (hIndices.any { it != index && userValues[it] == digit }) return true
        if (hClueCell?.rightSum != null) {
            val sum = hIndices.sumOf { userValues[it] ?: 0 }
            val allFilled = hIndices.all { (userValues[it] ?: 0) in 1..9 }
            if (sum > hClueCell.rightSum || (allFilled && sum != hClueCell.rightSum)) return true
        }

        // Check vertical run
        val vIndices = mutableListOf<Int>()
        var rr = r
        while (rr >= 0 && puzzle.cells[rr * size + c] is KakuroCell.Playable) rr--
        val vClueCell = if (rr >= 0) puzzle.cells[rr * size + c] as? KakuroCell.Clue else null
        rr++
        while (rr < size && puzzle.cells[rr * size + c] is KakuroCell.Playable) {
            vIndices.add(rr * size + c)
            rr++
        }

        if (vIndices.any { it != index && userValues[it] == digit }) return true
        if (vClueCell?.downSum != null) {
            val sum = vIndices.sumOf { userValues[it] ?: 0 }
            val allFilled = vIndices.all { (userValues[it] ?: 0) in 1..9 }
            if (sum > vClueCell.downSum || (allFilled && sum != vClueCell.downSum)) return true
        }

        return false
    }

    fun isSolved(puzzle: KakuroPuzzle, userValues: Map<Int, Int>): Boolean {
        for (i in puzzle.cells.indices) {
            if (puzzle.cells[i] is KakuroCell.Playable) {
                val v = userValues[i] ?: 0
                if (v !in 1..9) return false
                if (hasRunConflict(puzzle, userValues, i)) return false
            }
        }
        return true
    }
}
