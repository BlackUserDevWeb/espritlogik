package com.example.ui.screens.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.puzzles.Move2048
import com.example.ui.viewmodel.ActiveBoardState

@Composable
fun Game2048Board(
    state: ActiveBoardState.Game2048,
    onMove: (Move2048) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Objectif : ${state.target}", style = MaterialTheme.typography.titleMedium)
        Text("Score : ${state.score}", style = MaterialTheme.typography.labelLarge)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            state.board.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    row.forEach { value ->
                        Surface(
                            modifier = Modifier.size(68.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (value == 0) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (value == 0) "" else value.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { onMove(Move2048.UP) }) { Text("Haut") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onMove(Move2048.LEFT) }) { Text("Gauche") }
                Button(onClick = { onMove(Move2048.DOWN) }) { Text("Bas") }
                Button(onClick = { onMove(Move2048.RIGHT) }) { Text("Droite") }
            }
        }
    }
}

@Composable
fun MemoryGameBoard(state: ActiveBoardState.Memory, onTapCard: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Paires trouvées : ${state.puzzle.cards.count { it.isMatched } / 2} / ${state.puzzle.pairsCount}", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.puzzle.cards.chunked(4).forEach { rowCards ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowCards.forEach { card ->
                        Surface(
                            modifier = Modifier.weight(1f).aspectRatio(1f)
                                .clickable(enabled = !card.isMatched && !card.isRevealed) { onTapCard(card.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (card.isRevealed || card.isMatched) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (card.isRevealed || card.isMatched) (card.pairId + 1).toString() else "?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    repeat(4 - rowCards.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Text("Tentatives : ${state.attempts}", style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun WordSearchBoard(
    state: ActiveBoardState.WordSearch,
    onSubmitSelection: (List<Int>) -> Unit
) {
    val selection = remember(state.puzzle) { mutableStateListOf<Int>() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Mots trouvés : ${state.foundWords.size} / ${state.puzzle.words.size}", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            state.puzzle.letters.chunked(state.puzzle.size).forEachIndexed { rowIndex, letters ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    letters.forEachIndexed { colIndex, letter ->
                        val index = rowIndex * state.puzzle.size + colIndex
                        val selected = index in selection
                        Surface(
                            modifier = Modifier.weight(1f).aspectRatio(1f).clickable {
                                if (selected) selection.remove(index) else selection.add(index)
                            },
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(letter.toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        Text("À trouver : ${state.puzzle.words.filterNot { it in state.foundWords }.joinToString(" · ")}", style = MaterialTheme.typography.bodyMedium)
        Button(onClick = {
            onSubmitSelection(selection.toList())
            selection.clear()
        }, enabled = selection.isNotEmpty(), modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Valider le mot sélectionné")
        }
    }
}

@Composable
fun MatchsticksBoard(
    state: ActiveBoardState.Matchsticks,
    onEquationChange: (String) -> Unit,
    onValidate: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Déplacez ${state.puzzle.movesRequired} allumette(s) pour corriger l'équation.", style = MaterialTheme.typography.titleMedium)
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Text(state.puzzle.hintFr, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
        }
        OutlinedTextField(
            value = state.currentEquation,
            onValueChange = onEquationChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Équation corrigée") },
            singleLine = true
        )
        Button(onClick = onValidate, modifier = Modifier.align(Alignment.End)) { Text("Vérifier") }
    }
}

@Composable
fun HanoiBoard(state: ActiveBoardState.Hanoi, onTapPeg: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Déplacements : ${state.state.moves} · Minimum : ${(1 shl state.state.diskCount) - 1}", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            state.state.pegs.forEachIndexed { pegIndex, disks ->
                Column(
                    modifier = Modifier.weight(1f).clickable { onTapPeg(pegIndex) }.background(
                        if (state.selectedPeg == pegIndex) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(10.dp)
                    ).padding(vertical = 10.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text("Tige ${pegIndex + 1}", style = MaterialTheme.typography.labelMedium)
                    repeat(state.state.diskCount - disks.size) { Box(Modifier.size(4.dp, 17.dp)) }
                    disks.asReversed().forEach { disk ->
                        Surface(
                            modifier = Modifier.size((24 + disk * 12).dp, 18.dp).padding(vertical = 1.dp),
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(5.dp)
                        ) {}
                    }
                }
            }
        }
        Text("Touchez une tige source, puis une tige de destination.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
