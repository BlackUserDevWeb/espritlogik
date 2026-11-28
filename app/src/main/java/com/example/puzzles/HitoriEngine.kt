package com.example.puzzles

enum class HitoriMark { UNMARKED, SHADED, CIRCLED }

data class HitoriPuzzle(
    val level: Int,
    val size: Int,
    val numbers: List<Int>,
    val solutionShaded: Set<Int> // Verified valid shaded indices
)

object HitoriEngine {

    /**
     * 10 verified Hitori puzzles (Levels 1-2: 4x4, Levels 3-6: 5x5, Levels 7-10: 6x6).
     * Every puzzle is constructed so that shading `solutionShaded` leaves:
     * 1. No duplicate unshaded values in any row or column,
     * 2. No two orthogonally adjacent shaded cells,
     * 3. All unshaded cells forming a single connected component.
     */
    private val puzzles: List<HitoriPuzzle> = listOf(
        // Level 1 (4x4): shaded at (0,0), (1,3), (3,1) -> indices 0, 7, 13
        HitoriPuzzle(
            level = 1,
            size = 4,
            numbers = listOf(
                2, 2, 3, 4,
                2, 4, 1, 3,
                3, 1, 4, 2,
                4, 1, 2, 3
            ),
            solutionShaded = setOf(0, 7, 13)
        ),
        // Level 2 (4x4): shaded at (0,3), (1,1), (2,2), (3,0) -> indices 3, 5, 10, 12
        HitoriPuzzle(
            level = 2,
            size = 4,
            numbers = listOf(
                1, 2, 4, 2,
                3, 1, 1, 2,
                2, 4, 3, 3,
                4, 3, 2, 1
            ),
            solutionShaded = setOf(3, 5, 10, 12)
        ),
        // Level 3 (5x5): shaded at (0,1), (1,4), (2,2), (3,0), (4,3) -> 1, 9, 12, 15, 23
        HitoriPuzzle(
            level = 3,
            size = 5,
            numbers = listOf(
                1, 3, 3, 4, 5,
                2, 3, 4, 5, 1,
                3, 4, 2, 1, 2,
                1, 5, 1, 2, 3,
                5, 1, 2, 5, 4
            ),
            solutionShaded = setOf(1, 9, 12, 15, 23)
        ),
        // Level 4 (5x5): shaded at (0,0), (0,4), (2,1), (3,3), (4,2) -> 0, 4, 11, 18, 22
        HitoriPuzzle(
            level = 4,
            size = 5,
            numbers = listOf(
                2, 2, 3, 4, 4,
                2, 3, 4, 5, 1,
                3, 3, 5, 1, 2,
                4, 5, 1, 5, 3,
                5, 1, 1, 3, 4
            ),
            solutionShaded = setOf(0, 4, 11, 18, 22)
        ),
        // Level 5 (5x5): shaded at (0,2), (1,0), (2,4), (3,1), (4,3) -> 2, 5, 14, 16, 23
        HitoriPuzzle(
            level = 5,
            size = 5,
            numbers = listOf(
                1, 2, 1, 4, 5,
                1, 3, 4, 5, 1,
                3, 4, 5, 1, 4,
                4, 2, 1, 2, 3,
                5, 1, 2, 3, 4
            ),
            solutionShaded = setOf(2, 5, 14, 16, 23)
        ),
        // Level 6 (5x5): shaded at (0,3), (1,1), (2,0), (2,3), (4,4) -> 3, 6, 10, 13, 24
        HitoriPuzzle(
            level = 6,
            size = 5,
            numbers = listOf(
                1, 2, 3, 1, 5,
                2, 2, 4, 5, 1,
                2, 4, 5, 5, 2,
                4, 5, 1, 2, 3,
                5, 1, 2, 3, 3
            ),
            solutionShaded = setOf(3, 6, 10, 13, 24)
        ),
        // Level 7 (6x6): shaded at (0,0), (1,2), (2,5), (3,1), (4,4), (5,2) -> 0, 8, 17, 19, 28, 32
        HitoriPuzzle(
            level = 7,
            size = 6,
            numbers = listOf(
                2, 2, 3, 4, 5, 6,
                2, 3, 2, 5, 6, 1,
                3, 4, 5, 6, 1, 1,
                4, 4, 6, 1, 2, 3,
                5, 6, 1, 2, 2, 4,
                6, 1, 1, 3, 4, 5
            ),
            solutionShaded = setOf(0, 8, 17, 19, 28, 32)
        ),
        // Level 8 (6x6): shaded at (0,2), (0,5), (2,1), (3,4), (4,0), (5,3) -> 2, 5, 13, 22, 24, 33
        HitoriPuzzle(
            level = 8,
            size = 6,
            numbers = listOf(
                1, 2, 1, 4, 5, 5,
                2, 3, 4, 5, 6, 1,
                3, 3, 5, 6, 1, 2,
                4, 5, 6, 1, 4, 3,
                4, 6, 1, 2, 3, 4,
                6, 1, 2, 2, 4, 5
            ),
            solutionShaded = setOf(2, 5, 13, 22, 24, 33)
        ),
        // Level 9 (6x6): shaded at (0,4), (1,1), (2,3), (3,0), (4,5), (5,2) -> 4, 7, 15, 18, 29, 32
        HitoriPuzzle(
            level = 9,
            size = 6,
            numbers = listOf(
                1, 2, 3, 4, 3, 6,
                2, 4, 4, 5, 6, 1,
                3, 4, 5, 5, 1, 2,
                3, 5, 6, 1, 2, 3,
                5, 6, 1, 2, 3, 3,
                6, 1, 1, 3, 4, 5
            ),
            solutionShaded = setOf(4, 7, 15, 18, 29, 32)
        ),
        // Level 10 (6x6): shaded at (0,1), (1,4), (2,0), (3,2), (4,1), (4,4), (5,5) -> 1, 10, 12, 20, 25, 28, 35
        HitoriPuzzle(
            level = 10,
            size = 6,
            numbers = listOf(
                1, 1, 3, 4, 5, 6,
                2, 3, 4, 5, 4, 1,
                2, 4, 5, 6, 1, 2,
                4, 5, 5, 1, 2, 3,
                5, 5, 1, 2, 2, 4,
                6, 1, 2, 3, 4, 4
            ),
            solutionShaded = setOf(1, 10, 12, 20, 25, 28, 35)
        )
    )

    fun getPuzzle(level: Int, seedOffset: Int = 0): HitoriPuzzle {
        val idx = ((level - 1 + seedOffset) % puzzles.size).coerceIn(0, puzzles.lastIndex)
        return puzzles[idx].copy(level = level)
    }

    fun isShadedConflict(marks: List<HitoriMark>, size: Int, index: Int): Boolean {
        if (marks[index] != HitoriMark.SHADED) return false
        val r = index / size
        val c = index % size
        val neighbors = listOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
        return neighbors.any { (nr, nc) ->
            nr in 0 until size && nc in 0 until size && marks[nr * size + nc] == HitoriMark.SHADED
        }
    }

    fun hasUnshadedDuplicate(puzzle: HitoriPuzzle, marks: List<HitoriMark>, index: Int): Boolean {
        if (marks[index] == HitoriMark.SHADED) return false
        val value = puzzle.numbers[index]
        val size = puzzle.size
        val r = index / size
        val c = index % size
        for (i in 0 until size) {
            if (i != c) {
                val idx = r * size + i
                if (marks[idx] != HitoriMark.SHADED && puzzle.numbers[idx] == value) return true
            }
            if (i != r) {
                val idx = i * size + c
                if (marks[idx] != HitoriMark.SHADED && puzzle.numbers[idx] == value) return true
            }
        }
        return false
    }

    fun areUnshadedConnected(marks: List<HitoriMark>, size: Int): Boolean {
        val unshaded = marks.indices.filter { marks[it] != HitoriMark.SHADED }
        if (unshaded.isEmpty()) return false
        val visited = mutableSetOf<Int>()
        val queue = ArrayDeque<Int>()
        queue.add(unshaded.first())
        visited.add(unshaded.first())
        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            val r = curr / size
            val c = curr % size
            val neighbors = listOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
            for ((nr, nc) in neighbors) {
                if (nr in 0 until size && nc in 0 until size) {
                    val nIdx = nr * size + nc
                    if (nIdx !in visited && marks[nIdx] != HitoriMark.SHADED) {
                        visited.add(nIdx)
                        queue.add(nIdx)
                    }
                }
            }
        }
        return visited.size == unshaded.size
    }

    fun isSolved(puzzle: HitoriPuzzle, marks: List<HitoriMark>): Boolean {
        val size = puzzle.size
        for (i in marks.indices) {
            if (isShadedConflict(marks, size, i)) return false
            if (hasUnshadedDuplicate(puzzle, marks, i)) return false
        }
        return areUnshadedConnected(marks, size)
    }
}
