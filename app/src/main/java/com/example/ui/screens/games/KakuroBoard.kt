package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzles.KakuroCell
import com.example.puzzles.KakuroEngine
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ActiveBoardState

@Composable
fun KakuroBoard(
    state: ActiveBoardState.Kakuro,
    onSelectCell: (Int) -> Unit,
    onEnterDigit: (Int) -> Unit,
    onHint: () -> Unit
) {
    val size = state.puzzle.size
    val clueBg = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
    val clueFg = MaterialTheme.colorScheme.surface
    val diagColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)

    Column(
        modifier = Modifier
            .widthIn(max = 500.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                        when (val cell = state.puzzle.cells[idx]) {
                            is KakuroCell.Solid -> {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(clueBg)
                                )
                            }
                            is KakuroCell.Clue -> {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(clueBg)
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawLine(
                                            color = diagColor,
                                            start = Offset(0f, 0f),
                                            end = Offset(this.size.width, this.size.height),
                                            strokeWidth = 1.5.dp.toPx()
                                        )
                                    }
                                    if (cell.rightSum != null) {
                                        Text(
                                            text = cell.rightSum.toString(),
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = if (size >= 6) 11.sp else 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = clueFg,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 3.dp, end = 5.dp)
                                        )
                                    }
                                    if (cell.downSum != null) {
                                        Text(
                                            text = cell.downSum.toString(),
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = if (size >= 6) 11.sp else 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = clueFg,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(bottom = 3.dp, start = 5.dp)
                                        )
                                    }
                                }
                            }
                            is KakuroCell.Playable -> {
                                val valDigit = state.values[idx]
                                val isSelected = state.selectedIndex == idx
                                val conflict = valDigit != null && KakuroEngine.hasRunConflict(state.puzzle, state.values, idx)
                                val bg = when {
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    conflict -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onSelectCell(idx) }
                                        .testTag("kakuro_cell_$idx"),
                                    shape = RoundedCornerShape(6.dp),
                                    color = bg,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = when {
                                            conflict -> MaterialTheme.colorScheme.error
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.outline
                                        }
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (valDigit != null) {
                                            Text(
                                                text = valDigit.toString(),
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = if (size >= 6) 18.sp else 22.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (conflict) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onEnterDigit(0) },
                modifier = Modifier.weight(1f).height(48.dp).testTag("kakuro_erase_btn")
            ) {
                Icon(Icons.Outlined.Backspace, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Effacer")
            }
            OutlinedButton(
                onClick = onHint,
                modifier = Modifier.weight(1f).height(48.dp).testTag("kakuro_hint_btn")
            ) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Indice")
            }
        }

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
                        .testTag("kakuro_digit_$d"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = d.toString(),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
