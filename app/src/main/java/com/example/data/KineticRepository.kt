package com.example.data

import android.content.Context
import com.example.data.local.KineticDao
import com.example.data.local.ProgressPhotoEntity
import com.example.data.local.RoadmapDayEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeightLogEntity
import com.example.models.ActivityLevel
import com.example.models.EatingStyle
import com.example.models.FitnessGoal
import com.example.models.InjuryArea
import com.example.models.ProgressPhotoUi
import com.example.models.RoadmapDayUi
import com.example.models.RoadmapPhase
import com.example.models.Sex
import com.example.models.TrainingLocation
import com.example.models.UserProfile
import com.example.models.WeightEntryUi
import com.example.models.WorkoutDayType
import com.example.services.RoadmapGenerator
import com.example.widget.KineticGlanceWidget
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class KineticRepository(
  private val context: Context,
  private val dao: KineticDao,
  val prefs: PreferencesRepository,
) {

  private val json = Json { ignoreUnknownKeys = true }

  val profileFlow: Flow<UserProfile?> =
    dao.observeProfile().map { entity -> entity?.toDomain() }

  val roadmapFlow: Flow<List<RoadmapDayUi>> =
    dao.observeRoadmapDays().map { list -> list.map { it.toDomain() } }

  val weightLogsFlow: Flow<List<WeightEntryUi>> =
    dao.observeWeightLogs().map { list ->
      list.map { WeightEntryUi(it.id, it.epochDay, it.weightKg, it.note) }
    }

  val progressPhotosFlow: Flow<List<ProgressPhotoUi>> =
    dao.observeProgressPhotos().map { list ->
      list.map { ProgressPhotoUi(it.id, it.epochDay, it.filePath, it.caption) }
    }

  suspend fun saveOnboardingPlan(profile: UserProfile) {
    dao.upsertProfile(profile.toEntity())
    val generated = RoadmapGenerator.generateRoadmap(profile)
    dao.clearRoadmapDays()
    dao.insertRoadmapDays(generated.map { it.toEntity() })
    dao.insertWeightLog(
      WeightLogEntity(
        epochDay = profile.startEpochDay,
        weightKg = profile.currentWeightKg,
        note = "Starting weight",
      )
    )
    prefs.setOnboardingComplete(true)
    syncWidgetFromCurrentState()
  }

  suspend fun toggleDayCompleted(dayNumber: Int, completed: Boolean) {
    dao.setDayCompleted(dayNumber, completed)
    syncWidgetFromCurrentState()
  }

  suspend fun addWeightLog(weightKg: Double, note: String, epochDay: Long = LocalDate.now().toEpochDay()) {
    dao.insertWeightLog(WeightLogEntity(epochDay = epochDay, weightKg = weightKg, note = note))
  }

  suspend fun deleteWeightLog(id: Long) {
    dao.deleteWeightLog(id)
  }

  suspend fun addProgressPhoto(filePath: String, caption: String, epochDay: Long = LocalDate.now().toEpochDay()) {
    dao.insertProgressPhoto(ProgressPhotoEntity(epochDay = epochDay, filePath = filePath, caption = caption))
  }

  suspend fun deleteProgressPhoto(photo: ProgressPhotoUi) {
    runCatching { File(photo.filePath).delete() }
    dao.deleteProgressPhoto(photo.id)
  }

  suspend fun updateUnitPreferences(useMetricHeight: Boolean, useMetricWeight: Boolean) {
    val existing = dao.getProfileOnce() ?: return
    dao.upsertProfile(
      existing.copy(useMetricHeight = useMetricHeight, useMetricWeight = useMetricWeight)
    )
  }

  suspend fun syncWidgetFromCurrentState() {
    val profile = dao.getProfileOnce()?.toDomain()
    val days = dao.getRoadmapDaysOnce().map { it.toDomain() }
    if (profile == null || days.isEmpty()) {
      prefs.saveWidgetSnapshot(
        title = "Start your 210-day plan",
        subtitle = "Tap to set up your Kinetic 210 roadmap",
        streak = 0,
      )
    } else {
      val streak = computeCurrentStreak(days)
      val todayIndex = (LocalDate.now().toEpochDay() - profile.startEpochDay).toInt()
        .coerceIn(0, days.lastIndex)
      val todayDay = days.firstOrNull { !it.isCompleted } ?: days[todayIndex]
      prefs.saveWidgetSnapshot(
        title = todayDay.title,
        subtitle = "Week ${todayDay.weekNumber} • ${todayDay.phase.label} • Day ${todayDay.dayNumber}",
        streak = streak,
      )
    }
    runCatching { KineticGlanceWidget.updateAllWidgets(context) }
  }

  fun computeCurrentStreak(days: List<RoadmapDayUi>): Int {
    if (days.isEmpty()) return 0
    val highestCompletedIndex = days.indexOfLast { it.isCompleted }
    if (highestCompletedIndex < 0) return 0
    var streak = 0
    for (i in highestCompletedIndex downTo 0) {
      if (days[i].isCompleted) streak++ else break
    }
    return streak
  }

  suspend fun buildCsvExport(): String {
    val profile = dao.getProfileOnce()?.toDomain()
    val days = dao.getRoadmapDaysOnce().map { it.toDomain() }
    val weights = dao.getWeightLogsOnce()

    return buildString {
      appendLine("KINETIC 210 EXPORT")
      if (profile != null) {
        appendLine("PROFILE,Age,Sex,HeightCm,StartWeightKg,TargetWeightKg,Goal,Location,TotalDays")
        appendLine(
          "PROFILE,${profile.age},${profile.sex.label},${profile.heightCm},${profile.currentWeightKg},${profile.targetWeightKg},${profile.goal.label},${profile.trainingLocation.label},${profile.totalDays}"
        )
      }
      appendLine()
      appendLine("WEIGHT_LOG,Date,WeightKg,Note")
      weights.forEach { w ->
        val safeNote = w.note.replace(",", ";").replace("\n", " ")
        appendLine("WEIGHT,${LocalDate.ofEpochDay(w.epochDay)},${w.weightKg},$safeNote")
      }
      appendLine()
      appendLine("ROADMAP,Day,Week,Phase,Deload,Type,Title,ExpectedKg,Completed")
      days.forEach { d ->
        appendLine(
          "DAY,${d.dayNumber},${d.weekNumber},${d.phase.label},${d.isDeloadWeek},${d.workoutType.label},${d.title},${d.expectedWeightKg},${d.isCompleted}"
        )
      }
    }
  }

  suspend fun deleteAllUserData() {
    val photos = dao.getProgressPhotosOnce()
    photos.forEach { runCatching { File(it.filePath).delete() } }
    File(context.filesDir, "progress_photos").deleteRecursively()
    dao.clearProgressPhotos()
    dao.clearWeightLogs()
    dao.clearRoadmapDays()
    dao.clearProfile()
    prefs.clearAll()
    syncWidgetFromCurrentState()
  }

  private fun UserProfile.toEntity(): UserProfileEntity {
    return UserProfileEntity(
      id = 1,
      age = age,
      sex = sex.name,
      heightCm = heightCm,
      currentWeightKg = currentWeightKg,
      targetWeightKg = targetWeightKg,
      activityLevel = activityLevel.name,
      goal = goal.name,
      eatingStyle = eatingStyle.name,
      trainingLocation = trainingLocation.name,
      injuriesJson = json.encodeToString(injuries.map { it.name }),
      totalDays = totalDays,
      startEpochDay = startEpochDay,
      useMetricHeight = useMetricHeight,
      useMetricWeight = useMetricWeight,
    )
  }

  private fun UserProfileEntity.toDomain(): UserProfile {
    val parsedInjuries =
      runCatching {
          json.decodeFromString<List<String>>(injuriesJson).mapNotNull { name ->
            InjuryArea.entries.firstOrNull { it.name == name }
          }
        }
        .getOrDefault(listOf(InjuryArea.NONE))

    return UserProfile(
      age = age,
      sex = Sex.entries.firstOrNull { it.name == sex } ?: Sex.MALE,
      heightCm = heightCm,
      currentWeightKg = currentWeightKg,
      targetWeightKg = targetWeightKg,
      activityLevel = ActivityLevel.entries.firstOrNull { it.name == activityLevel }
        ?: ActivityLevel.MODERATE,
      goal = FitnessGoal.entries.firstOrNull { it.name == goal } ?: FitnessGoal.LEAN_ATHLETIC,
      eatingStyle = EatingStyle.entries.firstOrNull { it.name == eatingStyle }
        ?: EatingStyle.NON_VEG,
      trainingLocation = TrainingLocation.entries.firstOrNull { it.name == trainingLocation }
        ?: TrainingLocation.HOME,
      injuries = parsedInjuries.ifEmpty { listOf(InjuryArea.NONE) },
      totalDays = totalDays,
      startEpochDay = startEpochDay,
      useMetricHeight = useMetricHeight,
      useMetricWeight = useMetricWeight,
    )
  }

  private fun RoadmapDayUi.toEntity(): RoadmapDayEntity {
    return RoadmapDayEntity(
      dayNumber = dayNumber,
      weekNumber = weekNumber,
      dayOfWeek = dayOfWeek,
      phaseName = phase.name,
      isDeloadWeek = isDeloadWeek,
      workoutTypeName = workoutType.name,
      title = title,
      repScheme = repScheme,
      exercisesJson = json.encodeToString(exercises),
      adaptationNote = adaptationNote,
      expectedWeightKg = expectedWeightKg,
      isCompleted = isCompleted,
    )
  }

  private fun RoadmapDayEntity.toDomain(): RoadmapDayUi {
    val exercises = runCatching { json.decodeFromString<List<String>>(exercisesJson) }.getOrDefault(emptyList())
    return RoadmapDayUi(
      dayNumber = dayNumber,
      weekNumber = weekNumber,
      dayOfWeek = dayOfWeek,
      phase = RoadmapPhase.entries.firstOrNull { it.name == phaseName } ?: RoadmapPhase.FOUNDATION,
      isDeloadWeek = isDeloadWeek,
      workoutType = WorkoutDayType.entries.firstOrNull { it.name == workoutTypeName }
        ?: WorkoutDayType.FULL_BODY,
      title = title,
      repScheme = repScheme,
      exercises = exercises,
      adaptationNote = adaptationNote,
      expectedWeightKg = expectedWeightKg,
      isCompleted = isCompleted,
    )
  }
}
