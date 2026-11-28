package com.example.ui.screens.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.ActiveBoardState

@Composable
fun QuizRiddleBoard(
    state: ActiveBoardState.Quiz,
    onSelectChoice: (Int) -> Unit,
    onToggleHint: () -> Unit,
    onNext: () -> Unit
) {
    val question = state.questions[state.currentIndex]
    val total = state.questions.size
    val progress = (state.currentIndex + 1).toFloat() / total

    Column(
        modifier = Modifier
            .widthIn(max = 580.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Énigme ${state.currentIndex + 1} sur $total",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${state.correctCount} réussie${if (state.correctCount > 1) "s" else ""}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                strokeCap = StrokeCap.Round
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = question.promptFr,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(20.dp)
            )
        }

        if (!state.isAnswerSubmitted && !state.showHint) {
            OutlinedButton(
                onClick = onToggleHint,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quiz_hint_btn")
            ) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Afficher un indice")
            }
        }

        AnimatedVisibility(visible = state.showHint && !state.isAnswerSubmitted) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
            ) {
                Text(
                    text = "Indice : ${question.hintFr}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.choicesFr.forEachIndexed { idx, choiceText ->
                val isSelected = state.selectedChoice == idx
                val isCorrectChoice = idx == question.correctIndex

                val bg = when {
                    !state.isAnswerSubmitted -> MaterialTheme.colorScheme.surface
                    isCorrectChoice -> MaterialTheme.colorScheme.secondaryContainer
                    isSelected -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !state.isAnswerSubmitted -> MaterialTheme.colorScheme.outline
                    isCorrectChoice -> MaterialTheme.colorScheme.secondary
                    isSelected -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !state.isAnswerSubmitted) { onSelectChoice(idx) }
                        .testTag("quiz_choice_$idx"),
                    shape = RoundedCornerShape(16.dp),
                    color = bg,
                    border = BorderStroke(if (state.isAnswerSubmitted && (isCorrectChoice || isSelected)) 2.dp else 1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = choiceText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected || (state.isAnswerSubmitted && isCorrectChoice)) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.isAnswerSubmitted) {
                            if (isCorrectChoice) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "Bonne réponse",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            } else if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Mauvaise réponse",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = state.isAnswerSubmitted) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Explication",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = question.explanationFr,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quiz_next_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (state.currentIndex < total - 1) "Énigme suivante" else "Voir le résultat",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
