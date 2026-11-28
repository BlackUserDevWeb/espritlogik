package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dangerous
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ActiveBoardState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MinesweeperBoard(
    state: ActiveBoardState.Minesweeper,
    onTapCell: (Int, Boolean) -> Unit,
    onToggleFlagMode: () -> Unit
) {
    val size = state.config.size
    val flagsPlaced = state.board.count { it.isFlagged }
    val remainingMines = state.config.mineCount - flagsPlaced

    Column(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    text = "Grille ${size}×${size}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Mines restantes : $remainingMines",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (r in 0 until size) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val cell = state.board[idx]

                        val bg = when {
                            cell.isRevealed && cell.isMine -> MaterialTheme.colorScheme.errorContainer
                            cell.isRevealed -> MaterialTheme.colorScheme.surface
                            cell.isFlagged -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(6.dp))
                                .combinedClickable(
                                    onClick = { onTapCell(idx, false) },
                                    onLongClick = { onTapCell(idx, true) }
                                )
                                .testTag("mine_cell_$idx"),
                            shape = RoundedCornerShape(6.dp),
                            color = bg,
                            border = BorderStroke(
                                1.dp,
                                if (cell.isRevealed) MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when {
                                    cell.isRevealed && cell.isMine -> Icon(
                                        imageVector = Icons.Outlined.Dangerous,
                                        contentDescription = "Mine",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    cell.isRevealed && cell.adjacentMines > 0 -> Text(
                                        text = cell.adjacentMines.toString(),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = if (size >= 9) 13.sp else 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = mineNumberColor(cell.adjacentMines)
                                    )
                                    !cell.isRevealed && cell.isFlagged -> Icon(
                                        imageVector = Icons.Outlined.Flag,
                                        contentDescription = "Drapeau",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mode switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!state.flagMode) {
                FilledTonalButton(
                    onClick = onToggleFlagMode,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("mine_mode_reveal")
                ) {
                    Icon(Icons.Outlined.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Révéler (actif)")
                }
                OutlinedButton(
                    onClick = onToggleFlagMode,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("mine_mode_flag")
                ) {
                    Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Drapeau")
                }
            } else {
                OutlinedButton(
                    onClick = onToggleFlagMode,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("mine_mode_reveal")
                ) {
                    Icon(Icons.Outlined.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Révéler")
                }
                FilledTonalButton(
                    onClick = onToggleFlagMode,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    ),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("mine_mode_flag")
                ) {
                    Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Drapeau (actif)")
                }
            }
        }
    }
}

@Composable
private fun mineNumberColor(n: Int): Color = when (n) {
    1 -> MaterialTheme.colorScheme.primary
    2 -> MaterialTheme.colorScheme.secondary
    3 -> MaterialTheme.colorScheme.error
    4 -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.onSurface
}
