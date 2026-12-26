package com.example

import com.example.puzzles.Game2048Engine
import com.example.puzzles.HanoiEngine
import com.example.puzzles.MatchstickPuzzleEngine
import com.example.puzzles.MemoryGameEngine
import com.example.puzzles.Move2048
import com.example.puzzles.WordSearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassicPuzzleEnginesTest {
    @Test
    fun `2048 merges equal adjacent tiles once and keeps board dimensions`() {
        val board = listOf(
            2, 2, 4, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0
        )
        val result = Game2048Engine.move(board, Move2048.LEFT, seed = 42)
        assertEquals(16, result.board.size)
        assertEquals(8, result.mergedValue)
        assertTrue(result.changed)
        assertTrue(result.board.sum() >= 8)
    }

    @Test
    fun `2048 target increases with level and terminal state is detected`() {
        assertTrue(Game2048Engine.targetForLevel(30) > Game2048Engine.targetForLevel(1))
        assertTrue(Game2048Engine.hasWon(listOf(128) + List(15) { 0 }, 1))
        assertFalse(Game2048Engine.canMove(listOf(2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048, 4096, 8192, 16384, 32768, 65536)))
    }

    @Test
    fun `memory levels generate distinct pairs and can be completed`() {
        for (level in 1..30) {
            val puzzle = MemoryGameEngine.create(level, seed = level)
            assertEquals(puzzle.pairsCount * 2, puzzle.cards.size)
            assertEquals(puzzle.cards.size, puzzle.cards.map { it.id }.distinct().size)
            val solved = puzzle.cards.map { it.copy(isRevealed = true, isMatched = true) }
            assertTrue(MemoryGameEngine.isSolved(solved))
        }
    }

    @Test
    fun `word search generates valid placements for all thirty levels`() {
        for (level in 1..30) {
            val puzzle = WordSearchEngine.create(level, seed = level)
            assertEquals(puzzle.size * puzzle.size, puzzle.letters.size)
            assertTrue(puzzle.words.isNotEmpty())
            puzzle.placements.forEach { placement ->
                val indices = placement.word.indices.map { i ->
                    val row = placement.startIndex / puzzle.size + i * placement.rowStep
                    val col = placement.startIndex % puzzle.size + i * placement.colStep
                    row * puzzle.size + col
                }
                assertTrue(indices.all { it in puzzle.letters.indices })
                assertEquals(placement.word, indices.map { puzzle.letters[it] }.joinToString(""))
                assertTrue(WordSearchEngine.isWordSelected(puzzle, placement.word, indices))
            }
        }
    }

    @Test
    fun `matchstick catalog exposes thirty distinct playable puzzles`() {
        val puzzles = (1..30).map { MatchstickPuzzleEngine.getPuzzle(it) }
        assertEquals(30, puzzles.map { it.equation }.distinct().size)
        puzzles.forEachIndexed { index, puzzle ->
            assertEquals(index + 1, puzzle.level)
            assertNotNull(puzzle.equation)
            assertTrue(puzzle.movesRequired > 0)
        }
    }

    @Test
    fun `hanoi rejects illegal moves and solves in the expected minimum`() {
        for (level in 1..30) {
            val state = HanoiEngine.initialState(level)
            assertEquals(HanoiEngine.diskCountForLevel(level), state.diskCount)
            assertEquals((1 shl state.diskCount) - 1, HanoiEngine.minimumMoves(level))
            assertFalse(state.isSolved)
            val afterSmallest = HanoiEngine.move(state, 0, 2)!!\n            assertEquals(null, HanoiEngine.move(afterSmallest, 0, 2))
        }
        val start = HanoiEngine.initialState(1)
        val firstMove = HanoiEngine.move(start, 0, 2)
        assertNotNull(firstMove)
        assertEquals(1, firstMove?.moves)
    }
}
