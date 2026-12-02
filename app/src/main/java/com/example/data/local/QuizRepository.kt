package com.example.data.local

import com.example.engine.AnswerEvaluation
import com.example.engine.QuizEngine
import com.example.model.ALL_ACHIEVEMENTS
import com.example.model.AchievementCategory
import com.example.model.AppLanguage
import com.example.model.Question
import com.example.model.QuizMode
import com.example.model.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuizRepository(
    private val dao: QuizDao
) {
    val progressFlow: Flow<UserProgressEntity> = dao.observeProgress().map {
        it ?: UserProgressEntity(id = 1)
    }

    val levelCompletionsFlow: Flow<Map<Int, LevelCompletionEntity>> =
        dao.observeAllLevelCompletions().map { list -> list.associateBy { it.level } }

    val subjectStatsFlow: Flow<Map<Subject, SubjectStatsEntity>> =
        dao.observeSubjectStats().map { list ->
            val byName = list.associateBy { it.subjectName }
            Subject.entries.associateWith { subject ->
                byName[subject.name] ?: SubjectStatsEntity(subjectName = subject.name)
            }
        }

    val unlockedAchievementsFlow: Flow<Set<String>> =
        dao.observeUnlockedAchievements().map { list -> list.map { it.id }.toSet() }

    val settingsFlow: Flow<AppSettingsEntity> = dao.observeSettings().map {
        it ?: AppSettingsEntity(id = 1)
    }

    suspend fun ensureInitialized() {
        if (dao.getProgressOnce() == null) {
            dao.upsertProgress(UserProgressEntity(id = 1))
        }
        if (dao.getSettingsOnce() == null) {
            dao.upsertSettings(AppSettingsEntity(id = 1))
        }
    }

    suspend fun recordAnswer(
        question: Question,
        selectedIndex: Int,
        mode: QuizMode
    ): AnswerEvaluation {
        ensureInitialized()
        val currentProgress = dao.getProgressOnce() ?: UserProgressEntity(id = 1)
        val existingCompletion = dao.getLevelCompletionOnce(question.level)
        val alreadyCompleted = existingCompletion?.isCompleted == true

        val evaluation = QuizEngine.evaluateAnswer(
            question = question,
            selectedIndex = selectedIndex,
            mode = mode,
            currentStars = currentProgress.totalStars,
            currentHighestUnlocked = currentProgress.highestUnlockedLevel,
            alreadyCompletedInAdventure = alreadyCompleted
        )

        val now = System.currentTimeMillis()
        val newStreak = if (evaluation.isCorrect) currentProgress.currentStreak + 1 else 0
        val newBestStreak = maxOf(currentProgress.bestStreak, newStreak)
        val newlyCompletedHard = if (
            evaluation.isCorrect &&
            mode == QuizMode.ADVENTURE &&
            !alreadyCompleted &&
            question.isHardChallenge
        ) 1 else 0

        if (mode == QuizMode.ADVENTURE) {
            dao.upsertLevelCompletion(
                LevelCompletionEntity(
                    level = question.level,
                    isCompleted = alreadyCompleted || evaluation.isCorrect,
                    earnedStar = (existingCompletion?.earnedStar == true) || evaluation.isCorrect,
                    lastSelectedIndex = selectedIndex,
                    attemptsCount = (existingCompletion?.attemptsCount ?: 0) + 1,
                    subjectName = question.subject.name,
                    isHardChallenge = question.isHardChallenge,
                    completedAtMillis = now
                )
            )
        }

        val updatedProgress = currentProgress.copy(
            highestUnlockedLevel = evaluation.newHighestUnlockedLevel,
            totalStars = evaluation.newTotalStars,
            totalCorrect = currentProgress.totalCorrect + if (evaluation.isCorrect) 1 else 0,
            totalWrong = currentProgress.totalWrong + if (evaluation.isCorrect) 0 else 1,
            currentStreak = newStreak,
            bestStreak = newBestStreak,
            hardChallengesCompleted = currentProgress.hardChallengesCompleted + newlyCompletedHard,
            updatedAtMillis = now
        )
        dao.upsertProgress(updatedProgress)

        val currentSubStats = dao.getSubjectStatsOnce(question.subject.name)
            ?: SubjectStatsEntity(subjectName = question.subject.name)
        dao.upsertSubjectStats(
            currentSubStats.copy(
                correctCount = currentSubStats.correctCount + if (evaluation.isCorrect) 1 else 0,
                wrongCount = currentSubStats.wrongCount + if (evaluation.isCorrect) 0 else 1,
                starsEarned = currentSubStats.starsEarned + evaluation.starsAdded
            )
        )

        checkAndUnlockAchievements(updatedProgress, now)
        return evaluation
    }

    private suspend fun checkAndUnlockAchievements(progress: UserProgressEntity, now: Long) {
        ALL_ACHIEVEMENTS.forEach { def ->
            val achieved = when (def.category) {
                AchievementCategory.STARS,
                AchievementCategory.WORLDS -> progress.totalStars >= def.requiredCount
                AchievementCategory.HARD_CHALLENGES -> progress.hardChallengesCompleted >= def.requiredCount
                AchievementCategory.STREAK -> progress.bestStreak >= def.requiredCount
            }
            if (achieved) {
                dao.insertAchievement(AchievementEntity(id = def.id, unlockedAtMillis = now))
            }
        }
    }

    suspend fun addPlayTimeSeconds(seconds: Long) {
        if (seconds <= 0) return
        ensureInitialized()
        val current = dao.getProgressOnce() ?: UserProgressEntity(id = 1)
        dao.upsertProgress(
            current.copy(
                totalPlaySeconds = current.totalPlaySeconds + seconds,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateLanguage(language: AppLanguage) {
        ensureInitialized()
        val current = dao.getSettingsOnce() ?: AppSettingsEntity(id = 1)
        dao.upsertSettings(current.copy(languageCode = language.code))
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        ensureInitialized()
        val current = dao.getSettingsOnce() ?: AppSettingsEntity(id = 1)
        dao.upsertSettings(current.copy(soundEnabled = enabled))
    }

    suspend fun updateDailyReminder(enabled: Boolean, hour: Int, minute: Int) {
        ensureInitialized()
        val current = dao.getSettingsOnce() ?: AppSettingsEntity(id = 1)
        dao.upsertSettings(
            current.copy(
                dailyReminderEnabled = enabled,
                reminderHour = hour,
                reminderMinute = minute
            )
        )
    }

    suspend fun updateBreakReminderMinutes(minutes: Int) {
        ensureInitialized()
        val current = dao.getSettingsOnce() ?: AppSettingsEntity(id = 1)
        dao.upsertSettings(current.copy(breakReminderMinutes = minutes.coerceIn(20, 30)))
    }

    suspend fun resetProgress() {
        dao.resetAllGameProgress()
    }
}
