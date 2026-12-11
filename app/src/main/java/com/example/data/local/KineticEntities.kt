package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
  @PrimaryKey val id: Int = 1,
  val age: Int,
  val sex: String,
  val heightCm: Double,
  val currentWeightKg: Double,
  val targetWeightKg: Double,
  val activityLevel: String,
  val goal: String,
  val eatingStyle: String,
  val trainingLocation: String,
  val injuriesJson: String,
  val totalDays: Int,
  val startEpochDay: Long,
  val useMetricHeight: Boolean,
  val useMetricWeight: Boolean,
)

@Entity(tableName = "roadmap_days")
data class RoadmapDayEntity(
  @PrimaryKey val dayNumber: Int,
  val weekNumber: Int,
  val dayOfWeek: Int,
  val phaseName: String,
  val isDeloadWeek: Boolean,
  val workoutTypeName: String,
  val title: String,
  val repScheme: String,
  val exercisesJson: String,
  val adaptationNote: String?,
  val expectedWeightKg: Double,
  val isCompleted: Boolean,
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val epochDay: Long,
  val weightKg: Double,
  val note: String,
)

@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val epochDay: Long,
  val filePath: String,
  val caption: String,
)
