package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val highestUnlockedLevel: Int = 1,
    val totalStars: Int = 0,
    val totalCorrect: Int = 0,
    val totalWrong: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val hardChallengesCompleted: Int = 0,
    val totalPlaySeconds: Long = 0L,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "level_completions")
data class LevelCompletionEntity(
    @PrimaryKey val level: Int,
    val isCompleted: Boolean,
    val earnedStar: Boolean,
    val lastSelectedIndex: Int,
    val attemptsCount: Int,
    val subjectName: String,
    val isHardChallenge: Boolean,
    val completedAtMillis: Long
)

@Entity(tableName = "subject_stats")
data class SubjectStatsEntity(
    @PrimaryKey val subjectName: String,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val starsEarned: Int = 0
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlockedAtMillis: Long
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val languageCode: String = "en",
    val soundEnabled: Boolean = true,
    val dailyReminderEnabled: Boolean = false,
    val reminderHour: Int = 17,
    val reminderMinute: Int = 0,
    val breakReminderMinutes: Int = 25
)
