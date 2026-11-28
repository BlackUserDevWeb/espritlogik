package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PuzzleRepository
import com.example.data.local.AppDatabase
import com.example.data.local.DailyChallengeEntity
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.ScoreHistoryEntity
import com.example.data.model.CognitivePillar
import com.example.data.model.GameType
import com.example.data.model.IqEstimate
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val repository = PuzzleRepository(db)
    private val prefsRepo = PreferencesRepository(application)

    private val _isProfileLoaded = MutableStateFlow(false)
    val isProfileLoaded: StateFlow<Boolean> = _isProfileLoaded.asStateFlow()

    val themeMode: StateFlow<ThemeMode> = prefsRepo.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThemeMode.SYSTEM
    )

    val playerProfile: StateFlow<PlayerProfileEntity?> = repository.playerProfile
        .onEach { _isProfileLoaded.value = true }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allProgress: StateFlow<List<LevelProgressEntity>> = repository.allLevelProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val progressByGame: StateFlow<Map<String, List<LevelProgressEntity>>> = allProgress
        .map { list -> list.groupBy { it.gameId } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val todayDaily: StateFlow<DailyChallengeEntity?> = repository.observeTodayDailyChallenge()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val recentHistory: StateFlow<List<ScoreHistoryEntity>> = repository.recentHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val iqEstimate: StateFlow<IqEstimate> = repository.observeIqEstimate()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = IqEstimate(
                estimatedIq = 100,
                confidenceLabelFr = "À calibrer",
                confidenceProgress = 0f,
                pillarScores = CognitivePillar.entries.associateWith { 0 },
                totalScore = 0L,
                totalLevelsCompleted = 0,
                totalLevelsAvailable = GameType.entries.sumOf { it.totalLevels },
                dailyStreak = 0,
                gamesPlayedCount = 0,
                iqHistory = emptyList()
            )
        )

    init {
        viewModelScope.launch {
            repository.ensureTodayDailyExists()
        }
    }

    fun saveProfile(name: String, age: Int) {
        viewModelScope.launch {
            repository.savePlayerProfile(name, age)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
        }
    }

    fun cycleThemeMode() {
        val next = when (themeMode.value) {
            ThemeMode.SYSTEM -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
        }
        setThemeMode(next)
    }

    fun dailySeedOffset(): Int = abs(repository.todayDateKey().hashCode()) % 100

    fun dailyLevelForSlot(slotIndex: Int): Int {
        val hash = abs(repository.todayDateKey().hashCode())
        return when (slotIndex) {
            1 -> ((hash % 4) + 2)       // Levels 2..5
            2 -> (((hash / 5) % 4) + 4) // Levels 4..7
            else -> (((hash / 11) % 4) + 6) // Levels 6..9
        }.coerceIn(1, 10)
    }

    fun isLevelUnlocked(gameType: GameType, level: Int, gameProgress: List<LevelProgressEntity>): Boolean {
        if (level <= 1) return true
        return gameProgress.any { it.level == level - 1 && it.completed }
    }
}
