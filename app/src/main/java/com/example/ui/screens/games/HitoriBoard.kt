package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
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
import com.example.puzzles.HitoriEngine
import com.example.puzzles.HitoriMark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.ActiveBoardState

@Composable
fun HitoriBoard(
    state: ActiveBoardState.Hitori,
    onCycleCell: (Int) -> Unit,
    onHint: () -> Unit
) {
    val size = state.puzzle.size
    val connected = HitoriEngine.areUnshadedConnected(state.marks, size)

    Column(
        modifier = Modifier
            .widthIn(max = 480.dp)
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
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Touchez : Blanc → Noir → Cerclé",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (connected) "Bloc relié ✓" else "Bloc coupé !",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (connected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (r in 0 until size) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val mark = state.marks[idx]
                        val adjConflict = HitoriEngine.isShadedConflict(state.marks, size, idx)
                        val dupConflict = HitoriEngine.hasUnshadedDuplicate(state.puzzle, state.marks, idx)

                        val bg = when {
                            mark == HitoriMark.SHADED && adjConflict -> MaterialTheme.colorScheme.error
                            mark == HitoriMark.SHADED -> MaterialTheme.colorScheme.onSurface
                            mark == HitoriMark.CIRCLED -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }

                        val border = when {
                            adjConflict -> BorderStroke(2.dp, MaterialTheme.colorScheme.error)
                            mark == HitoriMark.CIRCLED -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            dupConflict -> BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f))
                            else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onCycleCell(idx) }
                                .testTag("hitori_cell_$idx"),
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = border
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = state.puzzle.numbers[idx].toString(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = if (size >= 6) 19.sp else 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (mark) {
                                        HitoriMark.SHADED -> MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)
                                        HitoriMark.CIRCLED -> MaterialTheme.colorScheme.onPrimaryContainer
                                        HitoriMark.UNMARKED -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onHint,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("hitori_hint_btn")
        ) {
            Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(" Indice (révéler une case)")
        }
    }
}
