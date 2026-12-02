package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun observeProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getProgressOnce(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: UserProgressEntity)

    @Query("SELECT * FROM level_completions ORDER BY level ASC")
    fun observeAllLevelCompletions(): Flow<List<LevelCompletionEntity>>

    @Query("SELECT * FROM level_completions WHERE level = :level")
    suspend fun getLevelCompletionOnce(level: Int): LevelCompletionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelCompletion(completion: LevelCompletionEntity)

    @Query("SELECT * FROM subject_stats")
    fun observeSubjectStats(): Flow<List<SubjectStatsEntity>>

    @Query("SELECT * FROM subject_stats WHERE subjectName = :subjectName")
    suspend fun getSubjectStatsOnce(subjectName: String): SubjectStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjectStats(stats: SubjectStatsEntity)

    @Query("SELECT * FROM achievements")
    fun observeUnlockedAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    @Transaction
    suspend fun resetAllGameProgress() {
        clearLevelCompletions()
        clearSubjectStats()
        clearAchievements()
        upsertProgress(UserProgressEntity(id = 1))
    }

    @Query("DELETE FROM level_completions")
    suspend fun clearLevelCompletions()

    @Query("DELETE FROM subject_stats")
    suspend fun clearSubjectStats()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()
}
