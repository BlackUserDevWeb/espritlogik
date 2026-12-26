package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PuzzleRepository
import com.example.data.model.GameType
import com.example.puzzles.CrosswordEngine
import com.example.puzzles.CrosswordPuzzle
import com.example.puzzles.Game2048Engine
import com.example.puzzles.HanoiEngine
import com.example.puzzles.HanoiState
import com.example.puzzles.MatchstickPuzzleEngine
import com.example.puzzles.MatchstickPuzzle
import com.example.puzzles.MemoryCard
import com.example.puzzles.MemoryGameEngine
import com.example.puzzles.MemoryPuzzle
import com.example.puzzles.Move2048
import com.example.puzzles.WordSearchEngine
import com.example.puzzles.WordSearchPuzzle
import com.example.puzzles.DilemmaEngine
import com.example.puzzles.HitoriEngine
import com.example.puzzles.HitoriMark
import com.example.puzzles.HitoriPuzzle
import com.example.puzzles.KakuroCell
import com.example.puzzles.KakuroEngine
import com.example.puzzles.KakuroPuzzle
import com.example.puzzles.MathRiddlesEngine
import com.example.puzzles.MinesweeperCell
import com.example.puzzles.MinesweeperConfig
import com.example.puzzles.MinesweeperEngine
import com.example.puzzles.NonogramEngine
import com.example.puzzles.NonogramMark
import com.example.puzzles.NonogramPuzzle
import com.example.puzzles.PopularRiddlesEngine
import com.example.puzzles.QuizQuestion
import com.example.puzzles.SudokuEngine
import com.example.puzzles.SudokuPuzzle
import com.example.puzzles.TicTacToeConfig
import com.example.puzzles.TicTacToeEngine
import com.example.puzzles.TttCell
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

sealed interface ActiveBoardState {
    data class Sudoku(
        val puzzle: SudokuPuzzle,
        val board: List<Int>,
        val notes: Map<Int, Set<Int>> = emptyMap(),
        val selectedIndex: Int? = null,
        val notesMode: Boolean = false
    ) : ActiveBoardState

    data class TicTacToe(
        val config: TicTacToeConfig,
        val board: List<TttCell>,
        val winningLine: Set<Int> = emptySet(),
        val outcome: TttOutcome? = null
    ) : ActiveBoardState

    data class Minesweeper(
        val config: MinesweeperConfig,
        val board: List<MinesweeperCell>,
        val minesPlaced: Boolean = false,
        val flagMode: Boolean = false,
        val exploded: Boolean = false
    ) : ActiveBoardState

    data class Hitori(
        val puzzle: HitoriPuzzle,
        val marks: List<HitoriMark>
    ) : ActiveBoardState

    data class Kakuro(
        val puzzle: KakuroPuzzle,
        val values: Map<Int, Int> = emptyMap(),
        val selectedIndex: Int? = null
    ) : ActiveBoardState

    data class Crossword(
        val puzzle: CrosswordPuzzle,
        val entries: Map<Int, Char> = emptyMap(),
        val selectedIndex: Int? = null,
        val isHorizontal: Boolean = true
    ) : ActiveBoardState

    data class Quiz(
        val questions: List<QuizQuestion>,
        val currentIndex: Int = 0,
        val selectedChoice: Int? = null,
        val isAnswerSubmitted: Boolean = false,
        val correctCount: Int = 0,
        val showHint: Boolean = false
    ) : ActiveBoardState

    data class Nonogram(
        val puzzle: NonogramPuzzle,
        val marks: List<NonogramMark>,
        val crossMode: Boolean = false
    ) : ActiveBoardState

    data class Game2048(
        val board: List<Int>,
        val target: Int,
        val score: Int = 0,
        val moveCount: Int = 0
    ) : ActiveBoardState

    data class Memory(
        val puzzle: MemoryPuzzle,
        val firstCardId: Int? = null,
        val attempts: Int = 0,
        val isResolving: Boolean = false
    ) : ActiveBoardState

    data class WordSearch(
        val puzzle: WordSearchPuzzle,
        val selectedIndices: List<Int> = emptyList(),
        val foundWords: Set<String> = emptySet()
    ) : ActiveBoardState

    data class Matchsticks(
        val puzzle: MatchstickPuzzle,
        val currentEquation: String,
        val movesUsed: Int = 0
    ) : ActiveBoardState

    data class Hanoi(
        val state: HanoiState,
        val selectedPeg: Int? = null
    ) : ActiveBoardState
}

enum class TttOutcome { WIN, DRAW, LOSS }

data class GameCompletionResult(
    val won: Boolean,
    val score: Int,
    val stars: Int,
    val timeSeconds: Int,
    val mistakes: Int,
    val hintsUsed: Int,
    val newEstimatedIq: Int,
    val messageFr: String
)

data class GameUiState(
    val gameType: GameType,
    val level: Int,
    val isDailyChallenge: Boolean,
    val dailySlotIndex: Int,
    val elapsedSeconds: Int = 0,
    val mistakes: Int = 0,
    val hintsUsed: Int = 0,
    val statusBannerFr: String? = null,
    val boardState: ActiveBoardState,
    val completionResult: GameCompletionResult? = null
)

class GamePlayViewModel(
    private val repository: PuzzleRepository,
    val gameType: GameType,
    val level: Int,
    val isDailyChallenge: Boolean,
    val dailySlotIndex: Int,
    private val seedOffset: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialUiState(replayCount = 0))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var replayCounter = 0

    init {
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value
                if (current.completionResult == null) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    fun restartGame() {
        replayCounter++
        _uiState.value = createInitialUiState(replayCounter)
    }

    private fun createInitialUiState(replayCount: Int): GameUiState {
        val effectiveSeed = seedOffset + replayCount * 17
        val contentSeed = if (isDailyChallenge) seedOffset else effectiveSeed
        val board: ActiveBoardState = when (gameType) {
            GameType.SUDOKU -> {
                val p = SudokuEngine.generate(level, effectiveSeed)
                ActiveBoardState.Sudoku(puzzle = p, board = p.initialBoard)
            }
            GameType.MORPION -> {
                val cfg = TicTacToeEngine.configForLevel(level, effectiveSeed)
                ActiveBoardState.TicTacToe(config = cfg, board = TicTacToeEngine.initialBoard(cfg))
            }
            GameType.MINESWEEPER -> {
                val cfg = MinesweeperEngine.configForLevel(level)
                ActiveBoardState.Minesweeper(config = cfg, board = MinesweeperEngine.emptyBoard(cfg))
            }
            GameType.CROSSWORD -> {
                val p = CrosswordEngine.getPuzzle(level, contentSeed)
                val firstEditable = p.grid.indexOfFirst { it != null }.takeIf { it >= 0 }
                ActiveBoardState.Crossword(puzzle = p, selectedIndex = firstEditable)
            }
            GameType.RIDDLES -> {
                val questions = MathRiddlesEngine.getQuestionsForLevel(level, contentSeed) +
                    PopularRiddlesEngine.getQuestionsForLevel(level, contentSeed)
                ActiveBoardState.Quiz(questions = questions)
            }
            GameType.GAME_2048 -> ActiveBoardState.Game2048(
                board = Game2048Engine.initialBoard(level, effectiveSeed),
                target = Game2048Engine.targetForLevel(level)
            )
            GameType.MEMORY -> ActiveBoardState.Memory(
                puzzle = MemoryGameEngine.create(level, effectiveSeed)
            )
            GameType.WORD_SEARCH -> ActiveBoardState.WordSearch(
                puzzle = WordSearchEngine.create(level, effectiveSeed)
            )
            GameType.MATCHSTICKS -> {
                val puzzle = MatchstickPuzzleEngine.getPuzzle(level)
                ActiveBoardState.Matchsticks(puzzle = puzzle, currentEquation = puzzle.equation)
            }
            GameType.HANOI -> ActiveBoardState.Hanoi(state = HanoiEngine.initialState(level))
        }
        return GameUiState(
            gameType = gameType,
            level = level,
            isDailyChallenge = isDailyChallenge,
            dailySlotIndex = dailySlotIndex,
            boardState = board
        )
    }

    // --- SUDOKU ---
    fun selectSudokuCell(index: Int) {
        val state = _uiState.value.boardState as? ActiveBoardState.Sudoku ?: return
        _uiState.update { it.copy(boardState = state.copy(selectedIndex = index)) }
    }

    fun toggleSudokuNotesMode() {
        val state = _uiState.value.boardState as? ActiveBoardState.Sudoku ?: return
        _uiState.update { it.copy(boardState = state.copy(notesMode = !state.notesMode)) }
    }

    fun enterSudokuDigit(digit: Int) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Sudoku ?: return
        val idx = state.selectedIndex ?: return
        if (state.puzzle.initialBoard[idx] != 0) return

        if (state.notesMode && digit in 1..9) {
            val newNotes = state.notes.toMutableMap()
            val cellNotes = newNotes[idx]?.toMutableSet() ?: mutableSetOf()
            if (digit in cellNotes) cellNotes.remove(digit) else cellNotes.add(digit)
            newNotes[idx] = cellNotes
            _uiState.update { it.copy(boardState = state.copy(notes = newNotes)) }
            return
        }

        val mutableBoard = state.board.toMutableList()
        mutableBoard[idx] = digit
        val isWrong = digit != 0 && digit != state.puzzle.solution[idx]
        val newMistakes = if (isWrong) current.mistakes + 1 else current.mistakes
        val newNotes = state.notes.toMutableMap().apply { remove(idx) }

        val updatedState = state.copy(board = mutableBoard, notes = newNotes)
        _uiState.update {
            it.copy(
                mistakes = newMistakes,
                boardState = updatedState,
                statusBannerFr = if (isWrong) "Conflit ou chiffre incorrect" else null
            )
        }
        if (SudokuEngine.isSolved(mutableBoard)) {
            finishGame(won = true, customMessage = "Grille Sudoku résolue !")
        }
    }

    fun useSudokuHint() {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Sudoku ?: return
        val targetIdx = state.selectedIndex?.takeIf { state.board[it] != state.puzzle.solution[it] }
            ?: state.board.indices.firstOrNull { state.board[it] != state.puzzle.solution[it] }
            ?: return

        val mutableBoard = state.board.toMutableList()
        mutableBoard[targetIdx] = state.puzzle.solution[targetIdx]
        _uiState.update {
            it.copy(
                hintsUsed = it.hintsUsed + 1,
                boardState = state.copy(board = mutableBoard, selectedIndex = targetIdx),
                statusBannerFr = "Indice placé en case ${targetIdx / 9 + 1},${targetIdx % 9 + 1}"
            )
        }
        if (SudokuEngine.isSolved(mutableBoard)) {
            finishGame(won = true, customMessage = "Grille Sudoku résolue !")
        }
    }

    // --- TIC TAC TOE ---
    fun playTicTacToeCell(index: Int) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.TicTacToe ?: return
        if (state.outcome != null || state.board[index] != TttCell.EMPTY) return

        val boardAfterPlayer = state.board.toMutableList()
        boardAfterPlayer[index] = TttCell.PLAYER_X

        val playerWin = TicTacToeEngine.checkWinner(boardAfterPlayer, state.config.gridSize, state.config.winLength)
        if (playerWin == TttCell.PLAYER_X) {
            val line = TicTacToeEngine.winningLineIndices(boardAfterPlayer, state.config.gridSize, state.config.winLength)
            _uiState.update {
                it.copy(boardState = state.copy(board = boardAfterPlayer, winningLine = line, outcome = TttOutcome.WIN))
            }
            finishGame(won = true, customMessage = "Victoire stratégique sur l'IA !")
            return
        }

        if (TicTacToeEngine.isBoardFull(boardAfterPlayer)) {
            _uiState.update {
                it.copy(boardState = state.copy(board = boardAfterPlayer, outcome = TttOutcome.DRAW))
            }
            val drawCountsAsPass = state.config.aiSkill >= 3
            finishGame(
                won = drawCountsAsPass,
                forcedStars = if (drawCountsAsPass) 2 else 0,
                customMessage = if (drawCountsAsPass) "Match nul face à l'IA optimale !" else "Match nul — essayez de décrocher la victoire !"
            )
            return
        }

        val aiMove = TicTacToeEngine.pickAiMove(boardAfterPlayer, state.config)
        if (aiMove >= 0) {
            boardAfterPlayer[aiMove] = TttCell.AI_O
        }

        val aiWin = TicTacToeEngine.checkWinner(boardAfterPlayer, state.config.gridSize, state.config.winLength)
        if (aiWin == TttCell.AI_O) {
            val line = TicTacToeEngine.winningLineIndices(boardAfterPlayer, state.config.gridSize, state.config.winLength)
            _uiState.update {
                it.copy(
                    mistakes = it.mistakes + 1,
                    boardState = state.copy(board = boardAfterPlayer, winningLine = line, outcome = TttOutcome.LOSS)
                )
            }
            finishGame(won = false, customMessage = "L'IA a réussi un alignement. Retentez votre chance !")
            return
        }

        if (TicTacToeEngine.isBoardFull(boardAfterPlayer)) {
            _uiState.update {
                it.copy(boardState = state.copy(board = boardAfterPlayer, outcome = TttOutcome.DRAW))
            }
            val drawCountsAsPass = state.config.aiSkill >= 3
            finishGame(
                won = drawCountsAsPass,
                forcedStars = if (drawCountsAsPass) 2 else 0,
                customMessage = if (drawCountsAsPass) "Match nul face à l'IA optimale !" else "Match nul — essayez de battre l'IA !"
            )
            return
        }

        _uiState.update { it.copy(boardState = state.copy(board = boardAfterPlayer)) }
    }

    // --- MINESWEEPER ---
    fun toggleMinesweeperFlagMode() {
        val state = _uiState.value.boardState as? ActiveBoardState.Minesweeper ?: return
        _uiState.update { it.copy(boardState = state.copy(flagMode = !state.flagMode)) }
    }

    fun tapMinesweeperCell(index: Int, forceFlag: Boolean = false) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Minesweeper ?: return
        if (state.exploded) return

        var board = state.board
        var minesPlaced = state.minesPlaced

        if (forceFlag || state.flagMode) {
            if (!minesPlaced) return
            val cell = board[index]
            if (cell.isRevealed) return
            val mutable = board.toMutableList()
            mutable[index] = cell.copy(isFlagged = !cell.isFlagged)
            _uiState.update { it.copy(boardState = state.copy(board = mutable)) }
            return
        }

        if (!minesPlaced) {
            board = MinesweeperEngine.populateMines(state.config, safeIndex = index, seedOffset = seedOffset + replayCounter)
            minesPlaced = true
        }

        if (board[index].isFlagged || board[index].isRevealed) return
        val revealed = MinesweeperEngine.revealCell(board, state.config.size, index)

        if (MinesweeperEngine.isLost(revealed)) {
            _uiState.update {
                it.copy(
                    mistakes = it.mistakes + 1,
                    boardState = state.copy(board = revealed, minesPlaced = true, exploded = true)
                )
            }
            finishGame(won = false, customMessage = "Boum ! Une mine a explosé.")
        } else {
            _uiState.update {
                it.copy(boardState = state.copy(board = revealed, minesPlaced = minesPlaced))
            }
            if (MinesweeperEngine.isWon(revealed)) {
                finishGame(won = true, customMessage = "Terrain entièrement déminé !")
            }
        }
    }

    // --- HITORI ---
    fun cycleHitoriCell(index: Int) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Hitori ?: return
        val nextMark = when (state.marks[index]) {
            HitoriMark.UNMARKED -> HitoriMark.SHADED
            HitoriMark.SHADED -> HitoriMark.CIRCLED
            HitoriMark.CIRCLED -> HitoriMark.UNMARKED
        }
        val updatedMarks = state.marks.toMutableList().apply { this[index] = nextMark }
        val adjacentConflict = HitoriEngine.isShadedConflict(updatedMarks, state.puzzle.size, index)
        val connected = HitoriEngine.areUnshadedConnected(updatedMarks, state.puzzle.size)

        val banner = when {
            adjacentConflict -> "Attention : deux cases noircies ne peuvent pas se toucher !"
            !connected -> "Attention : les cases blanches doivent former un seul bloc relié !"
            else -> null
        }
        _uiState.update {
            it.copy(
                boardState = state.copy(marks = updatedMarks),
                statusBannerFr = banner
            )
        }
        if (HitoriEngine.isSolved(state.puzzle, updatedMarks)) {
            finishGame(won = true, customMessage = "Grille Hitori parfaitement résolue !")
        }
    }

    fun useHitoriHint() {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Hitori ?: return
        val target = state.puzzle.solutionShaded.firstOrNull { state.marks[it] != HitoriMark.SHADED }
            ?: state.marks.indices.firstOrNull { it !in state.puzzle.solutionShaded && state.marks[it] == HitoriMark.SHADED }
            ?: return

        val updatedMarks = state.marks.toMutableList()
        updatedMarks[target] = if (target in state.puzzle.solutionShaded) HitoriMark.SHADED else HitoriMark.CIRCLED
        _uiState.update {
            it.copy(
                hintsUsed = it.hintsUsed + 1,
                boardState = state.copy(marks = updatedMarks),
                statusBannerFr = "Indice appliqué sur la grille."
            )
        }
        if (HitoriEngine.isSolved(state.puzzle, updatedMarks)) {
            finishGame(won = true, customMessage = "Grille Hitori parfaitement résolue !")
        }
    }

    // --- KAKURO ---
    fun selectKakuroCell(index: Int) {
        val state = _uiState.value.boardState as? ActiveBoardState.Kakuro ?: return
        if (state.puzzle.cells[index] !is KakuroCell.Playable) return
        _uiState.update { it.copy(boardState = state.copy(selectedIndex = index)) }
    }

    fun enterKakuroDigit(digit: Int) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Kakuro ?: return
        val idx = state.selectedIndex ?: return
        if (state.puzzle.cells[idx] !is KakuroCell.Playable) return

        val mutableValues = state.values.toMutableMap()
        if (digit == 0) {
            mutableValues.remove(idx)
        } else {
            mutableValues[idx] = digit
        }
        val conflict = digit != 0 && KakuroEngine.hasRunConflict(state.puzzle, mutableValues, idx)
        _uiState.update {
            it.copy(
                mistakes = if (conflict) it.mistakes + 1 else it.mistakes,
                boardState = state.copy(values = mutableValues),
                statusBannerFr = if (conflict) "Somme dépassée ou chiffre en double dans la séquence." else null
            )
        }
        if (KakuroEngine.isSolved(state.puzzle, mutableValues)) {
            finishGame(won = true, customMessage = "Sommes Kakuro validées !")
        }
    }

    fun useKakuroHint() {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Kakuro ?: return
        val idx = state.selectedIndex?.takeIf {
            val c = state.puzzle.cells[it] as? KakuroCell.Playable
            c != null && state.values[it] != c.solutionDigit
        } ?: state.puzzle.cells.indices.firstOrNull {
            val c = state.puzzle.cells[it] as? KakuroCell.Playable
            c != null && state.values[it] != c.solutionDigit
        } ?: return

        val solutionDigit = (state.puzzle.cells[idx] as KakuroCell.Playable).solutionDigit
        val mutableValues = state.values.toMutableMap().apply { put(idx, solutionDigit) }
        _uiState.update {
            it.copy(
                hintsUsed = it.hintsUsed + 1,
                boardState = state.copy(values = mutableValues, selectedIndex = idx),
                statusBannerFr = "Un chiffre Kakuro révélé."
            )
        }
        if (KakuroEngine.isSolved(state.puzzle, mutableValues)) {
            finishGame(won = true, customMessage = "Sommes Kakuro validées !")
        }
    }

    // --- CROSSWORD ---
    fun selectCrosswordCell(index: Int) {
        val state = _uiState.value.boardState as? ActiveBoardState.Crossword ?: return
        if (state.puzzle.grid[index] == null) return
        val toggleDir = state.selectedIndex == index
        val nextHoriz = if (toggleDir) !state.isHorizontal else state.isHorizontal
        _uiState.update {
            it.copy(boardState = state.copy(selectedIndex = index, isHorizontal = nextHoriz))
        }
    }

    fun selectCrosswordClue(row: Int, col: Int, isHorizontal: Boolean) {
        val state = _uiState.value.boardState as? ActiveBoardState.Crossword ?: return
        _uiState.update {
            it.copy(boardState = state.copy(selectedIndex = row * state.puzzle.size + col, isHorizontal = isHorizontal))
        }
    }

    fun enterCrosswordLetter(letter: Char?) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Crossword ?: return
        val idx = state.selectedIndex ?: return
        val size = state.puzzle.size
        if (state.puzzle.grid[idx] == null) return

        val mutable = state.entries.toMutableMap()
        if (letter == null) {
            if (mutable[idx] != null) {
                mutable.remove(idx)
            } else {
                // Move backward
                val prev = stepCrosswordIndex(state.puzzle, idx, state.isHorizontal, -1)
                if (prev != null) {
                    mutable.remove(prev)
                    _uiState.update { it.copy(boardState = state.copy(entries = mutable, selectedIndex = prev)) }
                    return
                }
            }
            _uiState.update { it.copy(boardState = state.copy(entries = mutable)) }
            return
        }

        val upper = letter.uppercaseChar()
        mutable[idx] = upper
        val next = stepCrosswordIndex(state.puzzle, idx, state.isHorizontal, +1) ?: idx
        _uiState.update {
            it.copy(
                boardState = state.copy(entries = mutable, selectedIndex = next),
                statusBannerFr = null
            )
        }
        if (CrosswordEngine.isSolved(state.puzzle, mutable)) {
            finishGame(won = true, customMessage = "Mots croisés complétés avec succès !")
        }
    }

    private fun stepCrosswordIndex(puzzle: CrosswordPuzzle, idx: Int, horiz: Boolean, delta: Int): Int? {
        val size = puzzle.size
        var r = idx / size
        var c = idx % size
        if (horiz) c += delta else r += delta
        if (r in 0 until size && c in 0 until size) {
            val nIdx = r * size + c
            if (puzzle.grid[nIdx] != null) return nIdx
        }
        return null
    }

    fun useCrosswordHint() {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Crossword ?: return
        val idx = state.selectedIndex?.takeIf {
            val exp = state.puzzle.grid[it]
            exp != null && state.entries[it] != exp
        } ?: state.puzzle.grid.indices.firstOrNull {
            val exp = state.puzzle.grid[it]
            exp != null && state.entries[it] != exp
        } ?: return

        val expected = state.puzzle.grid[idx] ?: return
        val mutable = state.entries.toMutableMap().apply { put(idx, expected) }
        _uiState.update {
            it.copy(
                hintsUsed = it.hintsUsed + 1,
                boardState = state.copy(entries = mutable, selectedIndex = idx),
                statusBannerFr = "Lettre révélée."
            )
        }
        if (CrosswordEngine.isSolved(state.puzzle, mutable)) {
            finishGame(won = true, customMessage = "Mots croisés complétés avec succès !")
        }
    }

    // --- QUIZ / MATH / POPULAR RIDDLES / DILEMMAS ---
    fun selectQuizChoice(choiceIndex: Int) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Quiz ?: return
        if (state.isAnswerSubmitted) return

        val q = state.questions[state.currentIndex]
        val isCorrect = choiceIndex == q.correctIndex
        _uiState.update {
            it.copy(
                mistakes = if (!isCorrect) it.mistakes + 1 else it.mistakes,
                boardState = state.copy(
                    selectedChoice = choiceIndex,
                    isAnswerSubmitted = true,
                    correctCount = if (isCorrect) state.correctCount + 1 else state.correctCount
                )
            )
        }
    }

    fun toggleQuizHint() {
        val current = _uiState.value
        val state = current.boardState as? ActiveBoardState.Quiz ?: return
        if (state.showHint || state.isAnswerSubmitted) return
        _uiState.update {
            it.copy(
                hintsUsed = it.hintsUsed + 1,
                boardState = state.copy(showHint = true)
            )
        }
    }

    fun nextQuizQuestion() {
        val current = _uiState.value
        val state = current.boardState as? ActiveBoardState.Quiz ?: return
        if (!state.isAnswerSubmitted) return
        if (state.currentIndex < state.questions.lastIndex) {
            _uiState.update {
                it.copy(
                    boardState = state.copy(
                        currentIndex = state.currentIndex + 1,
                        selectedChoice = null,
                        isAnswerSubmitted = false,
                        showHint = false
                    )
                )
            }
        } else {
            val total = state.questions.size
            val passed = state.correctCount >= ((total + 1) / 2)
            val stars = when {
                state.correctCount == total && current.hintsUsed == 0 -> 3
                state.correctCount == total -> 2
                passed -> 1
                else -> 0
            }
            finishGame(
                won = passed,
                forcedStars = stars,
                customMessage = "${state.correctCount}/$total bonnes réponses !"
            )
        }
    }

    // --- NONOGRAM ---
    fun toggleNonogramCrossMode() {
        val state = _uiState.value.boardState as? ActiveBoardState.Nonogram ?: return
        _uiState.update { it.copy(boardState = state.copy(crossMode = !state.crossMode)) }
    }

    fun tapNonogramCell(index: Int) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Nonogram ?: return
        val currentMark = state.marks[index]
        val nextMark = if (state.crossMode) {
            if (currentMark == NonogramMark.CROSSED) NonogramMark.EMPTY else NonogramMark.CROSSED
        } else {
            if (currentMark == NonogramMark.FILLED) NonogramMark.EMPTY else NonogramMark.FILLED
        }
        val updated = state.marks.toMutableList().apply { this[index] = nextMark }
        _uiState.update { it.copy(boardState = state.copy(marks = updated)) }
        if (NonogramEngine.isSolved(state.puzzle, updated)) {
            finishGame(won = true, customMessage = "Logimage révélé : ${state.puzzle.titleFr} !")
        }
    }

    fun useNonogramHint() {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Nonogram ?: return
        val idx = state.puzzle.solution.indices.firstOrNull { i ->
            val shouldBeFilled = state.puzzle.solution[i]
            val mark = state.marks[i]
            (shouldBeFilled && mark != NonogramMark.FILLED) || (!shouldBeFilled && mark == NonogramMark.FILLED)
        } ?: return

        val updated = state.marks.toMutableList()
        updated[idx] = if (state.puzzle.solution[idx]) NonogramMark.FILLED else NonogramMark.CROSSED
        _uiState.update {
            it.copy(
                hintsUsed = it.hintsUsed + 1,
                boardState = state.copy(marks = updated),
                statusBannerFr = "Case Nonogram corrigée."
            )
        }
        if (NonogramEngine.isSolved(state.puzzle, updated)) {
            finishGame(won = true, customMessage = "Logimage révélé : ${state.puzzle.titleFr} !")
        }
    }


    // --- 2048 ---
    fun move2048(direction: Move2048) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Game2048 ?: return
        val result = Game2048Engine.move(state.board, direction, seedOffset + state.moveCount + replayCounter * 97)
        if (!result.changed) return
        val updated = state.copy(board = result.board, score = state.score + result.mergedValue, moveCount = state.moveCount + 1)
        _uiState.update { it.copy(boardState = updated) }
        when {
            Game2048Engine.hasWon(result.board, current.level) ->
                finishGame(won = true, customMessage = "Objectif ${state.target} atteint !")
            !Game2048Engine.canMove(result.board) ->
                finishGame(won = false, customMessage = "Plus aucun déplacement possible.")
        }
    }

    // --- MEMORY ---
    fun tapMemoryCard(cardId: Int) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Memory ?: return
        val card = state.puzzle.cards.firstOrNull { it.id == cardId } ?: return
        if (state.isResolving || card.isMatched || card.isRevealed) return
        val firstId = state.firstCardId
        if (firstId == null) {
            val cards = state.puzzle.cards.map { if (it.id == cardId) it.copy(isRevealed = true) else it }
            _uiState.update { it.copy(boardState = state.copy(puzzle = state.puzzle.copy(cards = cards), firstCardId = cardId)) }
            return
        }
        if (firstId == cardId) return
        val first = state.puzzle.cards.first { it.id == firstId }
        val matched = first.pairId == card.pairId
        val cards = state.puzzle.cards.map {
            if (it.id == firstId || it.id == cardId) it.copy(isRevealed = true, isMatched = matched) else it
        }
        val updated = state.copy(puzzle = state.puzzle.copy(cards = cards), firstCardId = null, attempts = state.attempts + 1, isResolving = !matched)
        _uiState.update { it.copy(boardState = updated) }
        if (MemoryGameEngine.isSolved(cards)) {
            finishGame(won = true, customMessage = "Toutes les paires ont été retrouvées !")
        } else if (!matched) {
            viewModelScope.launch {
                delay(850)
                val latest = _uiState.value.boardState as? ActiveBoardState.Memory ?: return@launch
                if (latest.firstCardId == null && latest.isResolving) {
                    val hidden = MemoryGameEngine.hideUnmatched(latest.puzzle.cards)
                    _uiState.update {
                        it.copy(boardState = latest.copy(puzzle = latest.puzzle.copy(cards = hidden), isResolving = false))
                    }
                }
            }
        }
    }

    // --- WORD SEARCH ---
    fun selectWordSearchCells(indices: List<Int>) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.WordSearch ?: return
        if (indices.isEmpty() || indices.any { it !in state.puzzle.letters.indices }) return
        val matchedWord = state.puzzle.words.firstOrNull { word ->
            word !in state.foundWords && WordSearchEngine.isWordSelected(state.puzzle, word, indices)
        }
        val found = if (matchedWord != null) state.foundWords + matchedWord else state.foundWords
        _uiState.update {
            it.copy(
                mistakes = if (matchedWord == null) it.mistakes + 1 else it.mistakes,
                boardState = state.copy(selectedIndices = indices, foundWords = found),
                statusBannerFr = if (matchedWord == null) "Ce tracé ne correspond pas à un mot de la liste." else "$matchedWord trouvé !"
            )
        }
        if (found.size == state.puzzle.words.size) {
            finishGame(won = true, customMessage = "Tous les mots ont été retrouvés !")
        }
    }

    // --- MATCHSTICKS ---
    fun setMatchstickEquation(value: String) {
        val state = _uiState.value.boardState as? ActiveBoardState.Matchsticks ?: return
        _uiState.update { it.copy(boardState = state.copy(currentEquation = value)) }
    }

    fun validateMatchstickPuzzle() {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Matchsticks ?: return
        val won = state.currentEquation.replace(" ", "") == state.puzzle.solution.replace(" ", "")
        if (won) {
            finishGame(won = true, customMessage = "Équation corrigée !")
        } else {
            _uiState.update { it.copy(mistakes = it.mistakes + 1, statusBannerFr = "L'équation n'est pas encore correcte.") }
        }
    }

    // --- HANOI ---
    fun tapHanoiPeg(pegIndex: Int) {
        val current = _uiState.value
        if (current.completionResult != null) return
        val state = current.boardState as? ActiveBoardState.Hanoi ?: return
        val selected = state.selectedPeg
        if (selected == null) {
            if (state.state.pegs[pegIndex].isNotEmpty()) {
                _uiState.update { it.copy(boardState = state.copy(selectedPeg = pegIndex)) }
            }
            return
        }
        if (selected == pegIndex) {
            _uiState.update { it.copy(boardState = state.copy(selectedPeg = null)) }
            return
        }
        val moved = HanoiEngine.move(state.state, selected, pegIndex)
        if (moved == null) {
            _uiState.update { it.copy(mistakes = it.mistakes + 1, boardState = state.copy(selectedPeg = null), statusBannerFr = "Un grand disque ne peut pas être posé sur un plus petit.") }
            return
        }
        _uiState.update { it.copy(boardState = state.copy(state = moved, selectedPeg = null), statusBannerFr = null) }
        if (moved.isSolved) finishGame(won = true, customMessage = "Tour déplacée en ${moved.moves} coups.")
    }

    // --- FINISH & SCORING ---
    private fun finishGame(
        won: Boolean,
        forcedStars: Int? = null,
        customMessage: String
    ) {
        val current = _uiState.value
        if (current.completionResult != null) return

        val timeBonus = (240 - current.elapsedSeconds).coerceIn(0, 240)
        val baseScore = 300 + (current.level * 60) + (if (current.isDailyChallenge) 250 else 0)
        val penalty = current.mistakes * 35 + current.hintsUsed * 50
        val finalScore = if (won) (baseScore + timeBonus - penalty).coerceAtLeast(100) else 0

        val stars = forcedStars ?: if (!won) {
            0
        } else {
            when {
                current.mistakes == 0 && current.hintsUsed == 0 -> 3
                current.mistakes <= 2 && current.hintsUsed <= 1 -> 2
                else -> 1
            }
        }

        viewModelScope.launch {
            val newIq = repository.recordGameResult(
                gameType = current.gameType,
                level = current.level,
                won = won,
                score = finalScore,
                stars = stars,
                timeSeconds = current.elapsedSeconds,
                mistakes = current.mistakes,
                hintsUsed = current.hintsUsed,
                isDailyChallenge = current.isDailyChallenge,
                dailySlotIndex = current.dailySlotIndex
            )
            _uiState.update {
                it.copy(
                    completionResult = GameCompletionResult(
                        won = won,
                        score = finalScore,
                        stars = stars,
                        timeSeconds = current.elapsedSeconds,
                        mistakes = current.mistakes,
                        hintsUsed = current.hintsUsed,
                        newEstimatedIq = newIq,
                        messageFr = customMessage
                    )
                )
            }
        }
    }
}
