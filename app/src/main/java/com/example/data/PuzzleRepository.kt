package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.DailyChallengeEntity
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.ScoreHistoryEntity
import com.example.data.model.GameType
import com.example.data.model.IqEstimate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class PuzzleRepository(private val db: AppDatabase) {

    private val profileDao = db.playerProfileDao()
    private val progressDao = db.levelProgressDao()
    private val historyDao = db.scoreHistoryDao()
    private val dailyDao = db.dailyChallengeDao()

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Calendar.getInstance().time)
    }

    fun dateKeyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(cal.time)
    }

    val playerProfile: Flow<PlayerProfileEntity?> = profileDao.observeProfile()
    val allLevelProgress: Flow<List<LevelProgressEntity>> = progressDao.observeAllProgress()
    val recentHistory: Flow<List<ScoreHistoryEntity>> = historyDao.observeRecentHistory(25)
    val allDailies: Flow<List<DailyChallengeEntity>> = dailyDao.observeAllDailyChallenges()

    fun observeTodayDailyChallenge(): Flow<DailyChallengeEntity> {
        val today = todayDateKey()
        return dailyDao.observeDailyChallenge(today).combine(allDailies) { existing, _ ->
            existing ?: generateDailyForDate(today)
        }
    }

    fun observeIqEstimate(): Flow<IqEstimate> {
        return combine(
            playerProfile,
            allLevelProgress,
            historyDao.observeAllHistory(),
            allDailies
        ) { profile, progress, history, dailies ->
            val streak = computeStreak(dailies)
            IqCalculator.calculate(
                profile = profile,
                progressList = progress,
                historyList = history,
                dailyStreak = streak,
                allDailies = dailies
            )
        }
    }

    suspend fun savePlayerProfile(name: String, age: Int) {
        val existing = profileDao.getProfileOnce()
        profileDao.upsertProfile(
            PlayerProfileEntity(
                id = 1,
                name = name.trim(),
                age = age.coerceIn(5, 120),
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
        )
    }

    suspend fun ensureTodayDailyExists(): DailyChallengeEntity {
        val today = todayDateKey()
        val existing = dailyDao.getDailyChallengeOnce(today)
        if (existing != null) return existing
        val created = generateDailyForDate(today)
        dailyDao.upsertDailyChallenge(created)
        return created
    }

    private fun generateDailyForDate(dateKey: String): DailyChallengeEntity {
        val seed = abs(dateKey.hashCode())
        val allGames = GameType.entries
        // Pick 3 distinct games from different pillars when possible
        val idx1 = seed % allGames.size
        val idx2 = (seed / 7 + 3) % allGames.size
        val idx3 = (seed / 13 + 7) % allGames.size

        val g1 = allGames[idx1]
        val g2 = if (allGames[idx2] == g1) allGames[(idx2 + 1) % allGames.size] else allGames[idx2]
        var g3 = allGames[idx3]
        while (g3 == g1 || g3 == g2) {
            g3 = allGames[(allGames.indexOf(g3) + 1) % allGames.size]
        }

        return DailyChallengeEntity(
            dateKey = dateKey,
            slot1GameId = g1.id,
            slot2GameId = g2.id,
            slot3GameId = g3.id
        )
    }

    fun computeStreak(dailies: List<DailyChallengeEntity>): Int {
        if (dailies.isEmpty()) return 0
        val completedMap = dailies.associateBy { it.dateKey }
        var streak = 0
        // If today has at least 1 daily completed, start counting from today; otherwise from yesterday
        val today = todayDateKey()
        val startOffset = if ((completedMap[today]?.completedCount ?: 0) > 0) 0 else 1
        for (i in startOffset..365) {
            val key = dateKeyDaysAgo(i)
            val record = completedMap[key]
            if (record != null && record.completedCount > 0) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    suspend fun recordGameResult(
        gameType: GameType,
        level: Int,
        won: Boolean,
        score: Int,
        stars: Int,
        timeSeconds: Int,
        mistakes: Int,
        hintsUsed: Int,
        isDailyChallenge: Boolean,
        dailySlotIndex: Int = -1
    ): Int {
        val key = "${gameType.id}_$level"
        val existing = progressDao.getProgressByKey(key)

        if (!isDailyChallenge) {
            val updated = LevelProgressEntity(
                key = key,
                gameId = gameType.id,
                level = level,
                completed = (existing?.completed == true) || won,
                bestScore = maxOf(existing?.bestScore ?: 0, if (won) score else 0),
                stars = maxOf(existing?.stars ?: 0, if (won) stars else 0),
                bestTimeSeconds = when {
                    !won -> existing?.bestTimeSeconds ?: 0
                    existing == null || existing.bestTimeSeconds == 0 -> timeSeconds
                    else -> minOf(existing.bestTimeSeconds, timeSeconds)
                },
                attempts = (existing?.attempts ?: 0) + 1,
                lastPlayedAt = System.currentTimeMillis()
            )
            progressDao.upsertProgress(updated)
        } else if (won) {
            val daily = ensureTodayDailyExists()
            val updatedDaily = when (dailySlotIndex) {
                1 -> daily.copy(slot1Completed = true, slot1Score = maxOf(daily.slot1Score, score))
                2 -> daily.copy(slot2Completed = true, slot2Score = maxOf(daily.slot2Score, score))
                3 -> daily.copy(slot3Completed = true, slot3Score = maxOf(daily.slot3Score, score))
                else -> {
                    when (gameType.id) {
                        daily.slot1GameId -> daily.copy(slot1Completed = true, slot1Score = maxOf(daily.slot1Score, score))
                        daily.slot2GameId -> daily.copy(slot2Completed = true, slot2Score = maxOf(daily.slot2Score, score))
                        daily.slot3GameId -> daily.copy(slot3Completed = true, slot3Score = maxOf(daily.slot3Score, score))
                        else -> daily
                    }
                }
            }
            dailyDao.upsertDailyChallenge(updatedDaily)
        }

        // Compute new IQ snapshot after saving progress
        val profile = profileDao.getProfileOnce()
        val allProgress = progressDao.getAllProgressOnce()
        val allHistory = historyDao.getAllHistoryAsc()
        val allDailiesList = dailyDao.getAllDailyChallengesOnce()
        val streak = computeStreak(allDailiesList)

        val tempEntry = ScoreHistoryEntity(
            gameId = gameType.id,
            level = level,
            score = if (won) score else 0,
            stars = if (won) stars else 0,
            timeSeconds = timeSeconds,
            mistakes = mistakes,
            hintsUsed = hintsUsed,
            isDailyChallenge = isDailyChallenge,
            iqAfterPlay = 100
        )

        val estimate = IqCalculator.calculate(
            profile = profile,
            progressList = allProgress,
            historyList = allHistory + tempEntry,
            dailyStreak = streak,
            allDailies = allDailiesList
        )

        historyDao.insertHistory(tempEntry.copy(iqAfterPlay = estimate.estimatedIq))
        return estimate.estimatedIq
    }
}
