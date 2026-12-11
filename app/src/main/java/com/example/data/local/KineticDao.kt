package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KineticDao {
  @Query("SELECT * FROM user_profile WHERE id = 1")
  fun observeProfile(): Flow<UserProfileEntity?>

  @Query("SELECT * FROM user_profile WHERE id = 1")
  suspend fun getProfileOnce(): UserProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProfile(profile: UserProfileEntity)

  @Query("SELECT * FROM roadmap_days ORDER BY dayNumber ASC")
  fun observeRoadmapDays(): Flow<List<RoadmapDayEntity>>

  @Query("SELECT * FROM roadmap_days ORDER BY dayNumber ASC")
  suspend fun getRoadmapDaysOnce(): List<RoadmapDayEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRoadmapDays(days: List<RoadmapDayEntity>)

  @Query("UPDATE roadmap_days SET isCompleted = :completed WHERE dayNumber = :dayNumber")
  suspend fun setDayCompleted(dayNumber: Int, completed: Boolean)

  @Query("DELETE FROM roadmap_days")
  suspend fun clearRoadmapDays()

  @Query("SELECT * FROM weight_logs ORDER BY epochDay ASC, id ASC")
  fun observeWeightLogs(): Flow<List<WeightLogEntity>>

  @Query("SELECT * FROM weight_logs ORDER BY epochDay ASC, id ASC")
  suspend fun getWeightLogsOnce(): List<WeightLogEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertWeightLog(entry: WeightLogEntity)

  @Query("DELETE FROM weight_logs WHERE id = :id")
  suspend fun deleteWeightLog(id: Long)

  @Query("SELECT * FROM progress_photos ORDER BY epochDay DESC, id DESC")
  fun observeProgressPhotos(): Flow<List<ProgressPhotoEntity>>

  @Query("SELECT * FROM progress_photos ORDER BY epochDay DESC, id DESC")
  suspend fun getProgressPhotosOnce(): List<ProgressPhotoEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProgressPhoto(photo: ProgressPhotoEntity)

  @Query("DELETE FROM progress_photos WHERE id = :id")
  suspend fun deleteProgressPhoto(id: Long)

  @Query("DELETE FROM user_profile")
  suspend fun clearProfile()

  @Query("DELETE FROM weight_logs")
  suspend fun clearWeightLogs()

  @Query("DELETE FROM progress_photos")
  suspend fun clearProgressPhotos()
}
