package com.example

import com.example.data.IqCalculator
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.ScoreHistoryEntity
import com.example.data.model.GameType
import com.example.puzzles.CrosswordEngine
import com.example.puzzles.DilemmaEngine
import com.example.puzzles.HitoriEngine
import com.example.puzzles.HitoriMark
import com.example.puzzles.KakuroCell
import com.example.puzzles.KakuroEngine
import com.example.puzzles.MathRiddlesEngine
import com.example.puzzles.MinesweeperEngine
import com.example.puzzles.NonogramEngine
import com.example.puzzles.NonogramMark
import com.example.puzzles.PopularRiddlesEngine
import com.example.puzzles.SudokuEngine
import com.example.puzzles.TicTacToeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleEnginesTest {

    @Test
    fun `all 30 sudoku levels generate valid complete solutions and solvable boards`() {
        for (level in 1..30) {
            val puzzle = SudokuEngine.generate(level)
            assertEquals(level, puzzle.level)
            assertEquals(81, puzzle.initialBoard.size)
            assertEquals(81, puzzle.solution.size)
            assertTrue("Level $level solution must be valid", SudokuEngine.isSolved(puzzle.solution))
            assertFalse("Level $level initial board must have blanks", SudokuEngine.isSolved(puzzle.initialBoard))
        }
    }

    @Test
    fun `legacy hitori fixtures remain internally valid`() {
        for (level in 1..10) {
            val puzzle = HitoriEngine.getPuzzle(level)
            val emptyMarks = List(puzzle.size * puzzle.size) { HitoriMark.UNMARKED }
            assertFalse("Hitori level $level should not be solved unmarked", HitoriEngine.isSolved(puzzle, emptyMarks))

            val solvedMarks = List(puzzle.size * puzzle.size) { idx ->
                if (idx in puzzle.solutionShaded) HitoriMark.SHADED else HitoriMark.CIRCLED
            }
            assertTrue("Hitori level $level solutionShaded must solve all 3 rules", HitoriEngine.isSolved(puzzle, solvedMarks))
        }
    }

    @Test
    fun `legacy kakuro fixtures solve cleanly with solution digits`() {
        for (level in 1..10) {
            val puzzle = KakuroEngine.getPuzzle(level)
            val solutionMap = mutableMapOf<Int, Int>()
            puzzle.cells.forEachIndexed { idx, cell ->
                if (cell is KakuroCell.Playable) {
                    solutionMap[idx] = cell.solutionDigit
                }
            }
            assertTrue("Kakuro level $level must have playable cells", solutionMap.isNotEmpty())
            assertTrue("Kakuro level $level solution must pass validation", KakuroEngine.isSolved(puzzle, solutionMap))
        }
    }

    @Test
    fun `crossword progression exposes thirty numbered levels with matching clues`() {
        for (level in 1..30) {
            val puzzle = CrosswordEngine.getPuzzle(level)
            assertEquals(level, puzzle.level)
            val entries = mutableMapOf<Int, Char>()
            puzzle.grid.forEachIndexed { idx, ch ->
                if (ch != null) entries[idx] = ch
            }
            assertTrue("Crossword level $level must solve", CrosswordEngine.isSolved(puzzle, entries))
            for (clue in puzzle.clues) {
                for (offset in clue.answer.indices) {
                    val r = if (clue.isHorizontal) clue.row else clue.row + offset
                    val c = if (clue.isHorizontal) clue.col + offset else clue.col
                    assertEquals(
                        "Crossword level $level clue ${clue.answer} mismatch at ($r,$c)",
                        clue.answer[offset],
                        puzzle.grid[r * puzzle.size + c]
                    )
                }
            }
        }
    }

    @Test
    fun `legacy nonogram fixtures solve with their target solution`() {
        for (level in 1..10) {
            val puzzle = NonogramEngine.getPuzzle(level)
            val marks = puzzle.solution.map { if (it) NonogramMark.FILLED else NonogramMark.CROSSED }
            assertTrue("Nonogram level $level must solve", NonogramEngine.isSolved(puzzle, marks))
        }
    }

    @Test
    fun `ten games expose thirty levels and retained engines scale progressively`() {
        assertEquals(10, GameType.entries.size)
        assertTrue(GameType.entries.all { it.totalLevels == 30 })
        for (level in 1..30) {
            assertTrue(MathRiddlesEngine.getQuestionsForLevel(level).size >= 3)
            assertTrue(PopularRiddlesEngine.getQuestionsForLevel(level).size >= 3)
            assertEquals(level, TicTacToeEngine.configForLevel(level).level)
            assertEquals(level, MinesweeperEngine.configForLevel(level).level)
        }
        val extraMathIds = (11..30).flatMap { MathRiddlesEngine.getQuestionsForLevel(it).map { question -> question.id } }
        val extraPopularIds = (11..30).flatMap { PopularRiddlesEngine.getQuestionsForLevel(it).map { question -> question.id } }
        assertEquals(60, extraMathIds.distinct().size)
        assertEquals(60, extraPopularIds.distinct().size)
    }

    @Test
    fun `iq calculator adjusts smoothly with age and completed puzzles`() {
        val profile = PlayerProfileEntity(name = "Test", age = 28)
        val initial = IqCalculator.calculate(profile, emptyList(), emptyList(), 0, emptyList())
        assertEquals(100, initial.estimatedIq)

        val progress = listOf(
            LevelProgressEntity("sudoku_1", GameType.SUDOKU.id, 1, true, 600, 3, 95, 1),
            LevelProgressEntity("kakuro_1", GameType.MEMORY.id, 1, true, 550, 3, 80, 1),
            LevelProgressEntity("dilemma_decision_1", GameType.HANOI.id, 1, true, 520, 3, 60, 1),
            LevelProgressEntity("crossword_1", GameType.CROSSWORD.id, 1, true, 580, 3, 75, 1),
            LevelProgressEntity("2048_1", GameType.GAME_2048.id, 1, true, 530, 3, 85, 1)
        )
        val history = progress.map {
            ScoreHistoryEntity(
                gameId = it.gameId,
                level = it.level,
                score = it.bestScore,
                stars = it.stars,
                timeSeconds = it.bestTimeSeconds,
                mistakes = 0,
                hintsUsed = 0,
                isDailyChallenge = false,
                iqAfterPlay = 112
            )
        }
        val updated = IqCalculator.calculate(profile, progress, history, dailyStreak = 2, allDailies = emptyList())
        assertTrue("IQ should rise above baseline with clean multi-pillar solves", updated.estimatedIq > 100)
        assertTrue(updated.pillarScores.values.all { it > 0 })
    }
}
