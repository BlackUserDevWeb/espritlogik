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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ActiveBoardState

@Composable
fun CrosswordBoard(
    state: ActiveBoardState.Crossword,
    onSelectCell: (Int) -> Unit,
    onSelectClue: (Int, Int, Boolean) -> Unit,
    onEnterLetter: (Char?) -> Unit,
    onHint: () -> Unit
) {
    val size = state.puzzle.size
    val selIdx = state.selectedIndex
    val selRow = selIdx?.div(size)
    val selCol = selIdx?.rem(size)

    val activeClue = state.puzzle.clues.firstOrNull { clue ->
        clue.isHorizontal == state.isHorizontal && (
            (clue.isHorizontal && selRow == clue.row) ||
                (!clue.isHorizontal && selCol == clue.col)
            )
    } ?: state.puzzle.clues.firstOrNull { clue ->
        (clue.isHorizontal && selRow == clue.row) || (!clue.isHorizontal && selCol == clue.col)
    }

    Column(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Active clue banner
        if (activeClue != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = if (activeClue.isHorizontal) "Horizontal · ${activeClue.number}" else "Vertical · ${activeClue.number}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = activeClue.clueFr,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // 5x5 Crossword Grid
        Column(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .fillMaxWidth()
                .aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (r in 0 until size) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val expected = state.puzzle.grid[idx]
                        if (expected == null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                            )
                        } else {
                            val isSelected = idx == selIdx
                            val isInActiveWord = (state.isHorizontal && r == selRow) || (!state.isHorizontal && c == selCol)
                            val letter = state.entries[idx]
                            val clueStart = state.puzzle.clues.firstOrNull { it.row == r && it.col == c }

                            val bg = when {
                                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                isInActiveWord -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surface
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectCell(idx) }
                                    .testTag("crossword_cell_$idx"),
                                shape = RoundedCornerShape(8.dp),
                                color = bg,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (clueStart != null) {
                                        Text(
                                            text = clueStart.number.toString(),
                                            fontSize = 9.sp,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                        )
                                    }
                                    if (letter != null) {
                                        Text(
                                            text = letter.toString(),
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clues quick list
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.puzzle.clues.forEach { clue ->
                    val prefix = if (clue.isHorizontal) "H${clue.number}" else "V${clue.number}"
                    val isActive = clue == activeClue
                    Text(
                        text = "$prefix · ${clue.clueFr}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onSelectClue(clue.row, clue.col, clue.isHorizontal) }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Built-in AZERTY Keyboard
        val rows = listOf(
            "AZERTYUIOP",
            "QSDFGHJKLM",
            "WXCVBN"
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            rows.forEachIndexed { rIdx, rowChars ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rowChars.forEach { ch ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onEnterLetter(ch) }
                                .testTag("kb_$ch"),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ch.toString(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                    if (rIdx == 2) {
                        Surface(
                            modifier = Modifier
                                .weight(1.6f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onEnterLetter(null) }
                                .testTag("kb_backspace"),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                    contentDescription = "Effacer",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onHint,
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("crossword_hint_btn")
        ) {
            Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(" Révéler une lettre")
        }
    }
}
