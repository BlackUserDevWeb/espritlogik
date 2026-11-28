package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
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
import com.example.data.local.DailyChallengeEntity
import com.example.data.model.GameType
import com.example.ui.components.gameIcon
import com.example.ui.components.pillarAccentColor

@Composable
fun DailyChallengeScreen(
    daily: DailyChallengeEntity?,
    dailyStreak: Int,
    levelForSlot: (Int) -> Int,
    onStartDailyGame: (gameType: GameType, level: Int, slotIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val slot1Game = daily?.slot1GameId?.let { GameType.fromId(it) } ?: GameType.SUDOKU
    val slot2Game = daily?.slot2GameId?.let { GameType.fromId(it) } ?: GameType.MATH_RIDDLES
    val slot3Game = daily?.slot3GameId?.let { GameType.fromId(it) } ?: GameType.HITORI

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Défis Quotidiens",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "3 épreuves renouvelées chaque jour · Bonus +250 pts et boost de QI",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Série actuelle : $dailyStreak jour${if (dailyStreak > 1) "s" else ""}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Terminez au moins 1 défi par jour pour entretenir votre série.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            item {
                DailySlotCard(
                    slotIndex = 1,
                    title = "Échauffement · Défi 1",
                    game = slot1Game,
                    level = levelForSlot(1),
                    completed = daily?.slot1Completed == true,
                    score = daily?.slot1Score ?: 0,
                    onLaunch = { onStartDailyGame(slot1Game, levelForSlot(1), 1) }
                )
            }

            item {
                DailySlotCard(
                    slotIndex = 2,
                    title = "Réflexion · Défi 2",
                    game = slot2Game,
                    level = levelForSlot(2),
                    completed = daily?.slot2Completed == true,
                    score = daily?.slot2Score ?: 0,
                    onLaunch = { onStartDailyGame(slot2Game, levelForSlot(2), 2) }
                )
            }

            item {
                DailySlotCard(
                    slotIndex = 3,
                    title = "Maîtrise · Défi 3",
                    game = slot3Game,
                    level = levelForSlot(3),
                    completed = daily?.slot3Completed == true,
                    score = daily?.slot3Score ?: 0,
                    onLaunch = { onStartDailyGame(slot3Game, levelForSlot(3), 3) }
                )
            }
        }
    }
}

@Composable
private fun DailySlotCard(
    slotIndex: Int,
    title: String,
    game: GameType,
    level: Int,
    completed: Boolean,
    score: Int,
    onLaunch: () -> Unit
) {
    val accent = pillarAccentColor(game.pillar)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = gameIcon(game),
                    contentDescription = null,
                    tint = accent
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Text(
                    text = game.titleFr,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (completed) "Réussi · Score $score pts" else "Difficulté niveau $level · ${game.pillar.shortLabelFr}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (completed) {
                OutlinedButton(
                    onClick = onLaunch,
                    modifier = Modifier.testTag("daily_replay_$slotIndex")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(" Rejouer", modifier = Modifier.padding(start = 4.dp))
                }
            } else {
                Button(
                    onClick = onLaunch,
                    modifier = Modifier.testTag("daily_play_$slotIndex")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(" Jouer")
                }
            }
        }
    }
}
