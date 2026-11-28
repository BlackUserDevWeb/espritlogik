package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lightbulb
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
import com.example.puzzles.SudokuEngine
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ActiveBoardState

@Composable
fun SudokuBoard(
    state: ActiveBoardState.Sudoku,
    onSelectCell: (Int) -> Unit,
    onEnterDigit: (Int) -> Unit,
    onToggleNotes: () -> Unit,
    onHint: () -> Unit
) {
    val selectedIdx = state.selectedIndex
    val selectedVal = selectedIdx?.let { state.board[it] } ?: 0
    val selRow = selectedIdx?.div(9)
    val selCol = selectedIdx?.rem(9)

    Column(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .border(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
        ) {
            val cellSize = maxWidth / 9
            Column(modifier = Modifier.fillMaxSize()) {
                for (r in 0..8) {
                    Row(modifier = Modifier.weight(1f)) {
                        for (c in 0..8) {
                            val idx = r * 9 + c
                            val value = state.board[idx]
                            val isGiven = state.puzzle.initialBoard[idx] != 0
                            val isSelected = idx == selectedIdx
                            val isRelated = selectedIdx != null && (r == selRow || c == selCol || (r / 3 == selRow!! / 3 && c / 3 == selCol!! / 3))
                            val isSameDigit = selectedVal != 0 && value == selectedVal
                            val hasConflict = value != 0 && (SudokuEngine.hasConflict(state.board, idx) || (!isGiven && value != state.puzzle.solution[idx]))

                            val bgColor = when {
                                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                hasConflict -> MaterialTheme.colorScheme.errorContainer
                                isSameDigit -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                isRelated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                                else -> MaterialTheme.colorScheme.surface
                            }

                            val rightBorder = if (c == 2 || c == 5) 2.dp else 0.5.dp
                            val bottomBorder = if (r == 2 || r == 5) 2.dp else 0.5.dp
                            val borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                            val strongBorder = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(bgColor)
                                    .clickable { onSelectCell(idx) }
                                    .testTag("sudoku_cell_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                // Grid hairlines
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .size(width = rightBorder, height = cellSize)
                                        .background(if (c == 2 || c == 5) strongBorder else borderColor)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .size(width = cellSize, height = bottomBorder)
                                        .background(if (r == 2 || r == 5) strongBorder else borderColor)
                                )

                                if (value != 0) {
                                    Text(
                                        text = value.toString(),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 18.sp,
                                        fontWeight = if (isGiven) FontWeight.Bold else FontWeight.SemiBold,
                                        color = when {
                                            hasConflict -> MaterialTheme.colorScheme.error
                                            isGiven -> MaterialTheme.colorScheme.onSurface
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                    )
                                } else {
                                    val cellNotes = state.notes[idx]
                                    if (!cellNotes.isNullOrEmpty()) {
                                        SudokuCellNotes(notes = cellNotes)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.notesMode) {
                FilledTonalButton(
                    onClick = onToggleNotes,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("sudoku_notes_btn")
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Brouillon ON", maxLines = 1)
                }
            } else {
                OutlinedButton(
                    onClick = onToggleNotes,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("sudoku_notes_btn")
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Brouillon", maxLines = 1)
                }
            }

            OutlinedButton(
                onClick = { onEnterDigit(0) },
                modifier = Modifier.height(48.dp).testTag("sudoku_erase_btn")
            ) {
                Icon(Icons.Outlined.Backspace, contentDescription = "Effacer", modifier = Modifier.size(18.dp))
            }

            OutlinedButton(
                onClick = onHint,
                modifier = Modifier.height(48.dp).testTag("sudoku_hint_btn")
            ) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = "Indice", modifier = Modifier.size(18.dp))
                Text(" Indice")
            }
        }

        // Number pad 1..9
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (d in 1..9) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onEnterDigit(d) }
                        .testTag("sudoku_digit_$d"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = d.toString(),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SudokuCellNotes(notes: Set<Int>) {
    Column(
        modifier = Modifier.fillMaxSize().padding(2.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        for (row in 0..2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 1..3) {
                    val num = row * 3 + col
                    Text(
                        text = if (num in notes) num.toString() else " ",
                        fontSize = 8.sp,
                        lineHeight = 9.sp,
                        fontFamily = JetBrainsMonoFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
