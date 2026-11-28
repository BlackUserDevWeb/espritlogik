package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzles.TttCell
import com.example.ui.viewmodel.ActiveBoardState

@Composable
fun TicTacToeBoard(
    state: ActiveBoardState.TicTacToe,
    onCellTap: (Int) -> Unit
) {
    val size = state.config.gridSize
    val skillLabel = when (state.config.aiSkill) {
        1 -> "Novice"
        2 -> "Tactique"
        else -> "Expert Minimax"
    }

    Column(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Objectif : aligner ${state.config.winLength} (X)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "IA : $skillLabel",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (r in 0 until size) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val cell = state.board[idx]
                        val isWinCell = idx in state.winningLine
                        val bgColor = when {
                            cell == TttCell.BLOCKED -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            isWinCell -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = cell == TttCell.EMPTY && state.outcome == null) {
                                    onCellTap(idx)
                                }
                                .testTag("ttt_cell_$idx"),
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(
                                width = if (isWinCell) 2.dp else 1.dp,
                                color = if (isWinCell) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when (cell) {
                                    TttCell.PLAYER_X -> Text(
                                        text = "X",
                                        fontSize = if (size <= 3) 42.sp else 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    TttCell.AI_O -> Text(
                                        text = "O",
                                        fontSize = if (size <= 3) 42.sp else 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    TttCell.BLOCKED -> Text(
                                        text = "■",
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                    TttCell.EMPTY -> {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
