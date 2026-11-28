package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)
}

@Dao
interface LevelProgressDao {
    @Query("SELECT * FROM level_progress")
    fun observeAllProgress(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress")
    suspend fun getAllProgressOnce(): List<LevelProgressEntity>

    @Query("SELECT * FROM level_progress WHERE gameId = :gameId ORDER BY level ASC")
    fun observeProgressForGame(gameId: String): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE `key` = :key LIMIT 1")
    suspend fun getProgressByKey(key: String): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: LevelProgressEntity)
}

@Dao
interface ScoreHistoryDao {
    @Query("SELECT * FROM score_history ORDER BY playedAt DESC")
    fun observeAllHistory(): Flow<List<ScoreHistoryEntity>>

    @Query("SELECT * FROM score_history ORDER BY playedAt DESC LIMIT :limit")
    fun observeRecentHistory(limit: Int): Flow<List<ScoreHistoryEntity>>

    @Query("SELECT * FROM score_history ORDER BY playedAt ASC")
    suspend fun getAllHistoryAsc(): List<ScoreHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: ScoreHistoryEntity)
}

@Dao
interface DailyChallengeDao {
    @Query("SELECT * FROM daily_challenges WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyChallenge(dateKey: String): Flow<DailyChallengeEntity?>

    @Query("SELECT * FROM daily_challenges WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyChallengeOnce(dateKey: String): DailyChallengeEntity?

    @Query("SELECT * FROM daily_challenges ORDER BY dateKey DESC")
    fun observeAllDailyChallenges(): Flow<List<DailyChallengeEntity>>

    @Query("SELECT * FROM daily_challenges ORDER BY dateKey DESC")
    suspend fun getAllDailyChallengesOnce(): List<DailyChallengeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChallenge(daily: DailyChallengeEntity)
}
