package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GameResultDialog
import com.example.ui.components.NoticeDialog
import com.example.ui.components.formatSeconds
import com.example.ui.screens.games.CrosswordBoard
import com.example.ui.screens.games.Game2048Board
import com.example.ui.screens.games.MemoryGameBoard
import com.example.ui.screens.games.WordSearchBoard
import com.example.ui.screens.games.MatchsticksBoard
import com.example.ui.screens.games.HanoiBoard
import com.example.ui.screens.games.HitoriBoard
import com.example.ui.screens.games.KakuroBoard
import com.example.ui.screens.games.MinesweeperBoard
import com.example.ui.screens.games.NonogramBoard
import com.example.ui.screens.games.QuizRiddleBoard
import com.example.ui.screens.games.SudokuBoard
import com.example.ui.screens.games.TicTacToeBoard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ActiveBoardState
import com.example.ui.viewmodel.GamePlayViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamePlayScreen(
    viewModel: GamePlayViewModel,
    onBack: () -> Unit,
    onNextLevel: (nextLevel: Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showNotice by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.gameType.titleFr,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = if (uiState.isDailyChallenge) "Défi du jour · Niv. ${uiState.level}" else "Niveau ${uiState.level}/${uiState.gameType.totalLevels}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Text(
                            text = formatSeconds(uiState.elapsedSeconds),
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = { showNotice = true },
                        modifier = Modifier.testTag("game_notice_btn")
                    ) {
                        Icon(Icons.Outlined.HelpOutline, contentDescription = "Notice du jeu")
                    }
                    IconButton(
                        onClick = { viewModel.restartGame() },
                        modifier = Modifier.testTag("game_restart_btn")
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Recommencer")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedVisibility(visible = uiState.statusBannerFr != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.statusBannerFr ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                when (val board = uiState.boardState) {
                    is ActiveBoardState.Sudoku -> SudokuBoard(
                        state = board,
                        onSelectCell = viewModel::selectSudokuCell,
                        onEnterDigit = viewModel::enterSudokuDigit,
                        onToggleNotes = viewModel::toggleSudokuNotesMode,
                        onHint = viewModel::useSudokuHint
                    )
                    is ActiveBoardState.TicTacToe -> TicTacToeBoard(
                        state = board,
                        onCellTap = viewModel::playTicTacToeCell
                    )
                    is ActiveBoardState.Minesweeper -> MinesweeperBoard(
                        state = board,
                        onTapCell = viewModel::tapMinesweeperCell,
                        onToggleFlagMode = viewModel::toggleMinesweeperFlagMode
                    )
                    is ActiveBoardState.Hitori -> HitoriBoard(
                        state = board,
                        onCycleCell = viewModel::cycleHitoriCell,
                        onHint = viewModel::useHitoriHint
                    )
                    is ActiveBoardState.Kakuro -> KakuroBoard(
                        state = board,
                        onSelectCell = viewModel::selectKakuroCell,
                        onEnterDigit = viewModel::enterKakuroDigit,
                        onHint = viewModel::useKakuroHint
                    )
                    is ActiveBoardState.Crossword -> CrosswordBoard(
                        state = board,
                        onSelectCell = viewModel::selectCrosswordCell,
                        onSelectClue = viewModel::selectCrosswordClue,
                        onEnterLetter = viewModel::enterCrosswordLetter,
                        onHint = viewModel::useCrosswordHint
                    )
                    is ActiveBoardState.Quiz -> QuizRiddleBoard(
                        state = board,
                        onSelectChoice = viewModel::selectQuizChoice,
                        onToggleHint = viewModel::toggleQuizHint,
                        onNext = viewModel::nextQuizQuestion
                    )
                    is ActiveBoardState.Nonogram -> NonogramBoard(
                        state = board,
                        onTapCell = viewModel::tapNonogramCell,
                        onToggleCrossMode = viewModel::toggleNonogramCrossMode,
                        onHint = viewModel::useNonogramHint
                    )
                    is ActiveBoardState.Game2048 -> Game2048Board(
                        state = board,
                        onMove = viewModel::move2048
                    )
                    is ActiveBoardState.Memory -> MemoryGameBoard(
                        state = board,
                        onTapCard = viewModel::tapMemoryCard
                    )
                    is ActiveBoardState.WordSearch -> WordSearchBoard(
                        state = board,
                        onSubmitSelection = viewModel::selectWordSearchCells
                    )
                    is ActiveBoardState.Matchsticks -> MatchsticksBoard(
                        state = board,
                        onEquationChange = viewModel::setMatchstickEquation,
                        onValidate = viewModel::validateMatchstickPuzzle
                    )
                    is ActiveBoardState.Hanoi -> HanoiBoard(
                        state = board,
                        onTapPeg = viewModel::tapHanoiPeg
                    )
                }
            }
        }
    }

    if (showNotice) {
        NoticeDialog(
            gameType = uiState.gameType,
            onDismiss = { showNotice = false }
        )
    }

    uiState.completionResult?.let { result ->
        GameResultDialog(
            result = result,
            hasNextLevel = uiState.level < uiState.gameType.totalLevels,
            isDailyChallenge = uiState.isDailyChallenge,
            onNextLevel = { onNextLevel(uiState.level + 1) },
            onReplay = { viewModel.restartGame() },
            onExit = onBack
        )
    }
}
