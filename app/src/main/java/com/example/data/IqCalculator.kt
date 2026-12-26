package com.example.data

import com.example.data.local.DailyChallengeEntity
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.ScoreHistoryEntity
import com.example.data.model.CognitivePillar
import com.example.data.model.GameType
import com.example.data.model.IqEstimate
import kotlin.math.roundToInt

object IqCalculator {

    /**
     * Computes an age-adjusted cognitive efficiency factor.
     * Young learners (5-15) and older adults (60+) receive appropriate normalization
     * relative to the 20-35 benchmark speed curve, so accuracy and problem solving
     * progression translate fairly across all ages.
     */
    fun ageNormalizationFactor(age: Int): Double {
        return when {
            age <= 9 -> 1.18
            age in 10..13 -> 1.12
            age in 14..17 -> 1.06
            age in 18..35 -> 1.00
            age in 36..50 -> 1.03
            age in 51..65 -> 1.07
            else -> 1.12
        }
    }

    fun calculate(
        profile: PlayerProfileEntity?,
        progressList: List<LevelProgressEntity>,
        historyList: List<ScoreHistoryEntity>,
        dailyStreak: Int,
        allDailies: List<DailyChallengeEntity>
    ): IqEstimate {
        val age = profile?.age ?: 25
        val ageFactor = ageNormalizationFactor(age)

        val completedLevels = progressList.filter { it.completed }
        val totalLevelsCompleted = completedLevels.size
        val totalLevelsAvailable = GameType.entries.sumOf { it.totalLevels }

        val totalScore = progressList.sumOf { it.bestScore.toLong() } +
            allDailies.sumOf { (it.slot1Score + it.slot2Score + it.slot3Score).toLong() }

        // Compute per-pillar scores on a 0..100 scale
        val pillarScores = CognitivePillar.entries.associateWith { pillar ->
            val pillarGames = GameType.entries.filter { it.pillar == pillar }
            val maxPossibleLevels = pillarGames.sumOf { it.totalLevels }.coerceAtLeast(1)
            val pillarCompleted = completedLevels.filter { p ->
                GameType.fromId(p.gameId)?.pillar == pillar
            }
            val pillarHistory = historyList.filter { h ->
                GameType.fromId(h.gameId)?.pillar == pillar
            }

            if (pillarCompleted.isEmpty() && pillarHistory.isEmpty()) {
                0
            } else {
                val completionRatio = (pillarCompleted.size.toDouble() / maxPossibleLevels).coerceIn(0.0, 1.0)
                val avgStars = if (pillarCompleted.isNotEmpty()) {
                    pillarCompleted.map { it.stars }.average() / 3.0
                } else 0.5
                val avgLevelDifficulty = if (pillarCompleted.isNotEmpty()) {
                    pillarCompleted.map { it.level }.average() / 30.0
                } else 0.1
                val accuracyFactor = if (pillarHistory.isNotEmpty()) {
                    val avgPenalty = pillarHistory.map { (it.mistakes * 0.08 + it.hintsUsed * 0.10) }.average()
                    (1.0 - avgPenalty).coerceIn(0.45, 1.0)
                } else 0.85

                val rawScore = ((completionRatio * 45.0) +
                    (avgStars * 25.0) +
                    (avgLevelDifficulty * 18.0) +
                    (accuracyFactor * 12.0)) * ageFactor
                rawScore.roundToInt().coerceIn(10, 100)
            }
        }

        val playedCount = historyList.size
        val confidenceProgress = (playedCount / 15f).coerceIn(0f, 1f)
        val confidenceLabel = when {
            playedCount == 0 -> "À calibrer (jouez une partie)"
            playedCount < 4 -> "Estimation initiale"
            playedCount < 10 -> "Calibrage en cours"
            playedCount < 20 -> "Fiabilité bonne"
            else -> "Historique étoffé"
        }

        // Baseline IQ = 100 when no games played, scales cleanly between 82 and 152
        // as accuracy, difficulty, speed, multi-pillar breadth, and daily streaks accumulate.
        val estimatedIq = if (playedCount == 0) {
            100
        } else {
            val activePillars = pillarScores.values.filter { it > 0 }
            val avgPillar = if (activePillars.isNotEmpty()) activePillars.average() else 30.0
            val breadthBonus = (activePillars.size - 1) * 2.5
            val avgMistakes = historyList.map { it.mistakes }.average()
            val avgHints = historyList.map { it.hintsUsed }.average()
            val efficiencyBonus = ((3.0 - avgMistakes) * 2.2 - avgHints * 1.5).coerceIn(-8.0, 8.0)
            val difficultyBonus = if (completedLevels.isNotEmpty()) {
                (completedLevels.maxOf { it.level } - 1) * 0.35
            } else 0.0
            val streakBonus = (dailyStreak * 0.8).coerceAtMost(6.0)

            val rawIq = 90.0 + (avgPillar * 0.42) + breadthBonus + efficiencyBonus + difficultyBonus + streakBonus
            // Smoothly blend from 100 toward calculated IQ as sample size grows
            val blendWeight = (playedCount / 6.0).coerceIn(0.25, 1.0)
            val blended = 100.0 * (1.0 - blendWeight) + rawIq * blendWeight
            blended.roundToInt().coerceIn(78, 152)
        }

        val iqHistory = historyList
            .sortedBy { it.playedAt }
            .takeLast(12)
            .map { it.iqAfterPlay }

        return IqEstimate(
            estimatedIq = estimatedIq,
            confidenceLabelFr = confidenceLabel,
            confidenceProgress = confidenceProgress,
            pillarScores = pillarScores,
            totalScore = totalScore,
            totalLevelsCompleted = totalLevelsCompleted,
            totalLevelsAvailable = totalLevelsAvailable,
            dailyStreak = dailyStreak,
            gamesPlayedCount = playedCount,
            iqHistory = iqHistory
        )
    }
}
