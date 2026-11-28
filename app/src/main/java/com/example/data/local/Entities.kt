package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val age: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val key: String, // "${gameId}_${level}"
    val gameId: String,
    val level: Int,
    val completed: Boolean,
    val bestScore: Int,
    val stars: Int, // 1..3
    val bestTimeSeconds: Int,
    val attempts: Int,
    val lastPlayedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "score_history")
data class ScoreHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: String,
    val level: Int,
    val score: Int,
    val stars: Int,
    val timeSeconds: Int,
    val mistakes: Int,
    val hintsUsed: Int,
    val isDailyChallenge: Boolean,
    val iqAfterPlay: Int,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_challenges")
data class DailyChallengeEntity(
    @PrimaryKey val dateKey: String, // YYYY-MM-DD
    val slot1GameId: String,
    val slot1Completed: Boolean = false,
    val slot1Score: Int = 0,
    val slot2GameId: String,
    val slot2Completed: Boolean = false,
    val slot2Score: Int = 0,
    val slot3GameId: String,
    val slot3Completed: Boolean = false,
    val slot3Score: Int = 0
) {
    val allCompleted: Boolean get() = slot1Completed && slot2Completed && slot3Completed
    val completedCount: Int get() = listOf(slot1Completed, slot2Completed, slot3Completed).count { it }
}
