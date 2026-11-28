package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Square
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzles.NonogramEngine
import com.example.puzzles.NonogramMark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ActiveBoardState

@Composable
fun NonogramBoard(
    state: ActiveBoardState.Nonogram,
    onTapCell: (Int) -> Unit,
    onToggleCrossMode: () -> Unit,
    onHint: () -> Unit
) {
    val puzzle = state.puzzle
    val size = puzzle.size
    val rowClueWidth = 56.dp
    val colClueHeight = 56.dp

    Column(
        modifier = Modifier
            .widthIn(max = 500.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Column Clues
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(colClueHeight)
        ) {
            Spacer(modifier = Modifier.width(rowClueWidth))
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (c in 0 until size) {
                    val satisfied = NonogramEngine.isColSatisfied(puzzle, state.marks, c)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Text(
                            text = puzzle.colClues[c].joinToString("\n"),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = if (satisfied) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Unified Row-by-Row Clue + Grid layout for 100% alignment
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (r in 0 until size) {
                val rowSatisfied = NonogramEngine.isRowSatisfied(puzzle, state.marks, r)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(rowClueWidth)
                            .padding(end = 6.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = puzzle.rowClues[r].joinToString(" "),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (rowSatisfied) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    for (c in 0 until size) {
                        val idx = r * size + c
                        val mark = state.marks[idx]
                        val bg = when (mark) {
                            NonogramMark.FILLED -> MaterialTheme.colorScheme.primary
                            NonogramMark.CROSSED -> MaterialTheme.colorScheme.surfaceVariant
                            NonogramMark.EMPTY -> MaterialTheme.colorScheme.surface
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onTapCell(idx) }
                                .testTag("nonogram_cell_$idx"),
                            shape = RoundedCornerShape(6.dp),
                            color = bg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (mark == NonogramMark.CROSSED) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Case exclue",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mode & Hint bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!state.crossMode) {
                FilledTonalButton(
                    onClick = onToggleCrossMode,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("nono_mode_fill")
                ) {
                    Icon(Icons.Outlined.Square, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(" Remplir")
                }
                OutlinedButton(
                    onClick = onToggleCrossMode,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("nono_mode_cross")
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(" Croix (X)")
                }
            } else {
                OutlinedButton(
                    onClick = onToggleCrossMode,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("nono_mode_fill")
                ) {
                    Icon(Icons.Outlined.Square, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(" Remplir")
                }
                FilledTonalButton(
                    onClick = onToggleCrossMode,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("nono_mode_cross")
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(" Croix (X)")
                }
            }

            OutlinedButton(
                onClick = onHint,
                modifier = Modifier.height(48.dp).testTag("nono_hint_btn")
            ) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = "Indice", modifier = Modifier.size(18.dp))
            }
        }
    }
}
