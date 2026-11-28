package com.example.puzzles

enum class NonogramMark { EMPTY, FILLED, CROSSED }

data class NonogramPuzzle(
    val level: Int,
    val titleFr: String,
    val size: Int,
    val solution: List<Boolean>, // size * size
    val rowClues: List<List<Int>>,
    val colClues: List<List<Int>>
)

object NonogramEngine {

    private fun computeLineClues(line: List<Boolean>): List<Int> {
        val clues = mutableListOf<Int>()
        var run = 0
        for (cell in line) {
            if (cell) {
                run++
            } else if (run > 0) {
                clues.add(run)
                run = 0
            }
        }
        if (run > 0) clues.add(run)
        return if (clues.isEmpty()) listOf(0) else clues
    }

    private fun build(level: Int, titleFr: String, rows: List<String>): NonogramPuzzle {
        val size = rows.size
        val sol = rows.flatMap { row -> row.map { it == '#' } }
        val rowClues = (0 until size).map { r ->
            computeLineClues((0 until size).map { c -> sol[r * size + c] })
        }
        val colClues = (0 until size).map { c ->
            computeLineClues((0 until size).map { r -> sol[r * size + c] })
        }
        return NonogramPuzzle(
            level = level,
            titleFr = titleFr,
            size = size,
            solution = sol,
            rowClues = rowClues,
            colClues = colClues
        )
    }

    private val puzzles: List<NonogramPuzzle> = listOf(
        // Level 1 (5x5): Croix / Plus
        build(
            1, "Croix suisse", listOf(
                "..#..",
                "..#..",
                "#####",
                "..#..",
                "..#.."
            )
        ),
        // Level 2 (5x5): Coeur
        build(
            2, "Cœur", listOf(
                ".#.#.",
                "#####",
                "#####",
                ".###.",
                "..#.."
            )
        ),
        // Level 3 (5x5): Sablier
        build(
            3, "Sablier", listOf(
                "#####",
                ".###.",
                "..#..",
                ".###.",
                "#####"
            )
        ),
        // Level 4 (5x5): Flèche
        build(
            4, "Flèche", listOf(
                "..#..",
                ".###.",
                "#.#.#",
                "..#..",
                "..#.."
            )
        ),
        // Level 5 (6x6): Maison
        build(
            5, "Maison", listOf(
                "..##..",
                ".####.",
                "######",
                ".#..#.",
                ".####.",
                ".#..#."
            )
        ),
        // Level 6 (6x6): Ancre
        build(
            6, "Ancre", listOf(
                "..##..",
                "..##..",
                "######",
                "..##..",
                "#.##.#",
                ".####."
            )
        ),
        // Level 7 (6x6): Couronne
        build(
            7, "Couronne", listOf(
                "#....#",
                "##..##",
                "######",
                "######",
                ".####.",
                "######"
            )
        ),
        // Level 8 (7x7): Diamant
        build(
            8, "Diamant", listOf(
                "..###..",
                ".#####.",
                "#######",
                ".#####.",
                "..###..",
                "...#...",
                "...#..."
            )
        ),
        // Level 9 (7x7): Fusée
        build(
            9, "Fusée", listOf(
                "...#...",
                "..###..",
                "..#.#..",
                ".#####.",
                ".#####.",
                "#..#..#",
                "..#.#.."
            )
        ),
        // Level 10 (7x7): Labyrinthe / Clé
        build(
            10, "Clé géométrique", listOf(
                ".###...",
                "#...#..",
                ".###...",
                "..#....",
                "..###..",
                "..#....",
                "..###.."
            )
        )
    )

    fun getPuzzle(level: Int, seedOffset: Int = 0): NonogramPuzzle {
        val idx = ((level - 1 + seedOffset) % puzzles.size).coerceIn(0, puzzles.lastIndex)
        return puzzles[idx].copy(level = level)
    }

    fun isSolved(puzzle: NonogramPuzzle, marks: List<NonogramMark>): Boolean {
        val size = puzzle.size
        // Check by matching rowClues & colClues so even if symmetric, exact clues match
        for (r in 0 until size) {
            val rowFilled = (0 until size).map { c -> marks[r * size + c] == NonogramMark.FILLED }
            if (computeLineClues(rowFilled) != puzzle.rowClues[r]) return false
        }
        for (c in 0 until size) {
            val colFilled = (0 until size).map { r -> marks[r * size + c] == NonogramMark.FILLED }
            if (computeLineClues(colFilled) != puzzle.colClues[c]) return false
        }
        return true
    }

    fun isRowSatisfied(puzzle: NonogramPuzzle, marks: List<NonogramMark>, row: Int): Boolean {
        val size = puzzle.size
        val rowFilled = (0 until size).map { c -> marks[row * size + c] == NonogramMark.FILLED }
        return computeLineClues(rowFilled) == puzzle.rowClues[row]
    }

    fun isColSatisfied(puzzle: NonogramPuzzle, marks: List<NonogramMark>, col: Int): Boolean {
        val size = puzzle.size
        val colFilled = (0 until size).map { r -> marks[r * size + col] == NonogramMark.FILLED }
        return computeLineClues(colFilled) == puzzle.colClues[col]
    }
}
