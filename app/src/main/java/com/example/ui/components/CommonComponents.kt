package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Brightness4
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Grid4x4
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CognitivePillar
import com.example.data.model.GameType
import com.example.data.model.ThemeMode
import com.example.ui.viewmodel.GameCompletionResult

fun gameIcon(gameType: GameType): ImageVector = when (gameType) {
    GameType.SUDOKU -> Icons.Outlined.GridOn
    GameType.MORPION -> Icons.Outlined.Close
    GameType.MINESWEEPER -> Icons.Outlined.Flag
    GameType.CROSSWORD -> Icons.Outlined.EditNote
    GameType.RIDDLES -> Icons.Outlined.Lightbulb
    GameType.GAME_2048 -> Icons.Outlined.Calculate
    GameType.MEMORY -> Icons.Outlined.Extension
    GameType.WORD_SEARCH -> Icons.Outlined.Tag
    GameType.MATCHSTICKS -> Icons.Outlined.Grid4x4
    GameType.HANOI -> Icons.Outlined.Balance
}

@Composable
fun pillarAccentColor(pillar: CognitivePillar): Color = when (pillar) {
    CognitivePillar.LOGIC -> MaterialTheme.colorScheme.primary
    CognitivePillar.NUMERIC -> MaterialTheme.colorScheme.tertiary
    CognitivePillar.STRATEGY -> MaterialTheme.colorScheme.secondary
    CognitivePillar.VERBAL -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
}

fun formatSeconds(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return "%02d:%02d".format(mins, secs)
}

@Composable
fun ThemeToggleButton(
    themeMode: ThemeMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (themeMode) {
        ThemeMode.LIGHT -> Icons.Outlined.LightMode
        ThemeMode.DARK -> Icons.Outlined.DarkMode
        ThemeMode.SYSTEM -> Icons.Outlined.Brightness4
    }
    IconButton(
        onClick = onClick,
        modifier = modifier.testTag("theme_toggle_button")
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Mode d'affichage : ${themeMode.labelFr}"
        )
    }
}

@Composable
fun NoticeDialog(
    gameType: GameType,
    onDismiss: () -> Unit
) {
    val notice = gameType.notice
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = gameIcon(gameType),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column {
                    Text(
                        text = "Notice · ${gameType.titleFr}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = gameType.pillar.labelFr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NoticeSection(title = "Objectif", body = notice.goalFr)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Règles",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    notice.rulesFr.forEachIndexed { index, rule ->
                        Text(
                            text = "${index + 1}. $rule",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                NoticeSection(title = "Commandes", body = notice.controlsFr)
                NoticeSection(title = "Score & progression", body = notice.scoringFr)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_notice_button")
            ) {
                Text("Compris")
            }
        }
    )
}

@Composable
private fun NoticeSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun GameResultDialog(
    result: GameCompletionResult,
    hasNextLevel: Boolean,
    isDailyChallenge: Boolean,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onExit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = if (i <= result.stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = if (i <= result.stars) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Text(
                    text = if (result.won) "Niveau réussi !" else "Partie terminée",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = result.messageFr,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ResultStat(label = "Score", value = "+${result.score}")
                        ResultStat(label = "Temps", value = formatSeconds(result.timeSeconds))
                        ResultStat(label = "Indice de progression", value = "${result.newEstimatedIq}")
                    }
                }
            }
        },
        confirmButton = {
            if (result.won && hasNextLevel && !isDailyChallenge) {
                Button(
                    onClick = onNextLevel,
                    modifier = Modifier.testTag("result_next_level_button")
                ) {
                    Text("Niveau suivant")
                }
            } else {
                Button(
                    onClick = onExit,
                    modifier = Modifier.testTag("result_exit_button")
                ) {
                    Text("Continuer")
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("result_back_button")
                ) {
                    Text("Menu")
                }
                OutlinedButton(
                    onClick = onReplay,
                    modifier = Modifier.testTag("result_replay_button")
                ) {
                    Text("Rejouer")
                }
            }
        }
    )
}

@Composable
private fun ResultStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun IqBadgeChip(
    iq: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Psychology,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Indice ~$iq",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
