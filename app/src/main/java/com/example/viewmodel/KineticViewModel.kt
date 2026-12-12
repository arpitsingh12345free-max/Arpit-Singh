package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KineticRepository
import com.example.data.PreferencesRepository
import com.example.data.local.KineticDatabase
import com.example.models.ActivityLevel
import com.example.models.AppThemeMode
import com.example.models.BmiResult
import com.example.models.CaloriePlan
import com.example.models.EatingStyle
import com.example.models.FitnessGoal
import com.example.models.InjuryArea
import com.example.models.MealItem
import com.example.models.ProgressPhotoUi
import com.example.models.ReminderSettings
import com.example.models.RoadmapDayUi
import com.example.models.Sex
import com.example.models.TrainingLocation
import com.example.models.UserProfile
import com.example.models.WeightEntryUi
import com.example.services.BillingManager
import com.example.services.BillingUiState
import com.example.services.HealthConnectManager
import com.example.services.HealthSyncSnapshot
import com.example.services.MediaAndExportHelper
import com.example.services.NotificationHelper
import com.example.services.RoadmapGenerator
import com.example.services.TransformationCalculator
import com.example.ui.components.ConfettiBurst
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingDraft(
  val step: Int = -1, // -1 = Interactive Charge-Up Welcome, 0..3 = Details..Timeline, 4 = Generating
  val welcomeCharge: Int = 0,
  val age: Int = 25,
  val sex: Sex = Sex.MALE,
  val heightCm: Double = 170.0,
  val weightKg: Double = 75.0,
  val useMetricHeight: Boolean = true,
  val useMetricWeight: Boolean = true,
  val activityLevel: ActivityLevel = ActivityLevel.LIGHT,
  val disclaimerAccepted: Boolean = true,
  val goal: FitnessGoal = FitnessGoal.LOSE_FAT,
  val targetWeightKg: Double = 68.0,
  val eatingStyle: EatingStyle = EatingStyle.NON_VEG,
  val trainingLocation: TrainingLocation = TrainingLocation.HOME,
  val injuries: Set<InjuryArea> = setOf(InjuryArea.NONE),
  val totalDays: Int = 210,
) {
  val bmiResult: BmiResult
    get() = TransformationCalculator.evaluateBmi(weightKg, heightCm)

  val caloriePlan: CaloriePlan
    get() =
      TransformationCalculator.calculateCaloriePlan(
        age = age,
        sex = sex,
        heightCm = heightCm,
        currentWeightKg = weightKg,
        targetWeightKg = targetWeightKg,
        activityLevel = activityLevel,
        goal = goal,
        days = totalDays,
        startEpochDay = LocalDate.now().toEpochDay(),
      )
}

data class RestTimerState(
  val secondsRemaining: Int = 0,
  val hasRun: Boolean = false,
  val justFinishedTick: Long = 0L,
)

data class MainAppUiState(
  val isLoaded: Boolean = false,
  val onboardingComplete: Boolean = false,
  val isPremium: Boolean = false,
  val themeMode: AppThemeMode = AppThemeMode.DARK,
  val profile: UserProfile? = null,
  val roadmapDays: List<RoadmapDayUi> = emptyList(),
  val selectedWeek: Int = 1,
  val weightLogs: List<WeightEntryUi> = emptyList(),
  val progressPhotos: List<ProgressPhotoUi> = emptyList(),
  val waterGlassesToday: Int = 0,
  val reminderSettings: ReminderSettings = ReminderSettings(),
  val healthSnapshot: HealthSyncSnapshot = HealthSyncSnapshot(sdkAvailable = false, hasPermissions = false),
  val currentStreak: Int = 0,
  val completedDaysCount: Int = 0,
  val totalDaysCount: Int = 210,
  val caloriePlan: CaloriePlan? = null,
  val sampleMeals: List<MealItem> = emptyList(),
)

class KineticViewModel(application: Application) : AndroidViewModel(application) {

  private val db = KineticDatabase.getInstance(application)
  private val prefs = PreferencesRepository(application)
  private val repository = KineticRepository(application, db.kineticDao(), prefs)
  val healthConnectManager = HealthConnectManager(application)

  val billingManager =
    BillingManager(application) { unlocked ->
      viewModelScope.launch {
        prefs.setPremium(unlocked)
        repository.syncWidgetFromCurrentState()
      }
    }

  private val _onboardingDraft = MutableStateFlow(OnboardingDraft())
  val onboardingDraft: StateFlow<OnboardingDraft> = _onboardingDraft.asStateFlow()

  private val _isEditingGoal = MutableStateFlow(false)
  val isEditingGoal: StateFlow<Boolean> = _isEditingGoal.asStateFlow()

  private val _selectedWeek = MutableStateFlow(1)
  private val _healthSnapshot =
    MutableStateFlow(
      HealthSyncSnapshot(
        sdkAvailable = healthConnectManager.isSdkAvailable(),
        hasPermissions = false,
      )
    )

  private val _confettiBurst = MutableStateFlow<ConfettiBurst?>(null)
  val confettiBurst: StateFlow<ConfettiBurst?> = _confettiBurst.asStateFlow()

  private val _restTimer = MutableStateFlow(RestTimerState())
  val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()
  private var restTimerJob: Job? = null

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  val billingState: StateFlow<BillingUiState> = billingManager.state

  private val coreDataFlow =
    combine(
      prefs.onboardingComplete,
      prefs.isPremium,
      prefs.themeMode,
      repository.profileFlow,
      repository.roadmapFlow,
    ) { onboardingDone, isPremium, themeMode, profile, roadmapDays ->
      CoreBundle(onboardingDone, isPremium, themeMode, profile, roadmapDays)
    }

  private val trackingFlow =
    combine(
      repository.weightLogsFlow,
      repository.progressPhotosFlow,
      prefs.waterGlassesToday,
      prefs.reminderSettings,
      _selectedWeek,
    ) { weights, photos, water, reminders, selectedWeek ->
      TrackingBundle(weights, photos, water, reminders, selectedWeek)
    }

  val uiState: StateFlow<MainAppUiState> =
    combine(coreDataFlow, trackingFlow, _healthSnapshot) { core, tracking, health ->
        val profile = core.profile
        val days = core.roadmapDays
        val totalWeeks = (days.maxOfOrNull { it.weekNumber } ?: 30).coerceAtLeast(1)
        val safeSelectedWeek = tracking.selectedWeek.coerceIn(1, totalWeeks)
        val streak = repository.computeCurrentStreak(days)
        val completedCount = days.count { it.isCompleted }

        val plan =
          profile?.let {
            TransformationCalculator.calculateCaloriePlan(
              age = it.age,
              sex = it.sex,
              heightCm = it.heightCm,
              currentWeightKg = it.currentWeightKg,
              targetWeightKg = it.targetWeightKg,
              activityLevel = it.activityLevel,
              goal = it.goal,
              days = it.totalDays,
              startEpochDay = it.startEpochDay,
            )
          }

        val meals =
          if (profile != null && plan != null) {
            RoadmapGenerator.sampleMeals(profile.eatingStyle, plan.dailyCalories, plan.proteinGrams)
          } else {
            emptyList()
          }

        MainAppUiState(
          isLoaded = true,
          onboardingComplete = core.onboardingDone && profile != null,
          isPremium = core.isPremium,
          themeMode = core.themeMode,
          profile = profile,
          roadmapDays = days,
          selectedWeek = safeSelectedWeek,
          weightLogs = tracking.weightLogs,
          progressPhotos = tracking.progressPhotos,
          waterGlassesToday = tracking.waterGlassesToday,
          reminderSettings = tracking.reminderSettings,
          healthSnapshot = health,
          currentStreak = streak,
          completedDaysCount = completedCount,
          totalDaysCount = days.size.coerceAtLeast(profile?.totalDays ?: 210),
          caloriePlan = plan,
          sampleMeals = meals,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainAppUiState(),
      )

  init {
    billingManager.startConnection()
    refreshHealthConnect()
  }

  override fun onCleared() {
    restTimerJob?.cancel()
    billingManager.endConnection()
    super.onCleared()
  }

  // --- Welcome charge & Onboarding draft mutations ---

  fun tapChargeCore() {
    _onboardingDraft.update { d ->
      d.copy(welcomeCharge = (d.welcomeCharge + 10).coerceAtMost(100))
    }
  }

  fun startFromWelcome() {
    _onboardingDraft.update { it.copy(welcomeCharge = 0, step = 0) }
  }

  fun updateOnboardingStep(step: Int) {
    if (step < 0 && _isEditingGoal.value) {
      _isEditingGoal.value = false
      return
    }
    _onboardingDraft.update { it.copy(step = step.coerceIn(-1, 4)) }
  }

  fun updateDetails(
    age: Int? = null,
    sex: Sex? = null,
    heightCm: Double? = null,
    weightKg: Double? = null,
    useMetricHeight: Boolean? = null,
    useMetricWeight: Boolean? = null,
    activityLevel: ActivityLevel? = null,
    disclaimerAccepted: Boolean? = null,
  ) {
    _onboardingDraft.update { d ->
      val newWeight = weightKg ?: d.weightKg
      val newHeight = heightCm ?: d.heightCm
      val defaultTarget =
        if (weightKg != null || heightCm != null) {
          TransformationCalculator.defaultTargetWeight(newWeight, newHeight, d.goal)
        } else {
          d.targetWeightKg
        }
      d.copy(
        age = age ?: d.age,
        sex = sex ?: d.sex,
        heightCm = newHeight,
        weightKg = newWeight,
        useMetricHeight = useMetricHeight ?: d.useMetricHeight,
        useMetricWeight = useMetricWeight ?: d.useMetricWeight,
        activityLevel = activityLevel ?: d.activityLevel,
        disclaimerAccepted = disclaimerAccepted ?: d.disclaimerAccepted,
        targetWeightKg = defaultTarget,
      )
    }
  }

  fun updateGoal(goal: FitnessGoal) {
    _onboardingDraft.update { d ->
      val newTarget =
        if (goal == FitnessGoal.MAINTAIN) d.weightKg
        else TransformationCalculator.defaultTargetWeight(d.weightKg, d.heightCm, goal)
      d.copy(goal = goal, targetWeightKg = newTarget)
    }
  }

  fun updateTargetWeight(targetKg: Double) {
    _onboardingDraft.update { it.copy(targetWeightKg = targetKg) }
  }

  fun updateEatingStyle(style: EatingStyle) {
    _onboardingDraft.update { it.copy(eatingStyle = style) }
  }

  fun updateTrainingLocation(location: TrainingLocation) {
    _onboardingDraft.update { it.copy(trainingLocation = location) }
  }

  fun toggleInjury(area: InjuryArea) {
    _onboardingDraft.update { d ->
      val updated =
        if (area == InjuryArea.NONE) {
          setOf(InjuryArea.NONE)
        } else {
          val next = d.injuries.toMutableSet().apply { remove(InjuryArea.NONE) }
          if (area in next) next.remove(area) else next.add(area)
          if (next.isEmpty()) setOf(InjuryArea.NONE) else next
        }
      d.copy(injuries = updated)
    }
  }

  fun updateTimelineDays(days: Int) {
    val snapped = ((days - 210) / 7.0).let { kotlin.math.round(it).toInt() * 7 + 210 }.coerceIn(210, 728)
    _onboardingDraft.update { it.copy(totalDays = snapped) }
  }

  fun jumpToSafeMinimumDays() {
    val minSafe = _onboardingDraft.value.caloriePlan.minSafeDays.coerceIn(210, 728)
    updateTimelineDays(minSafe)
  }

  fun generateAndSaveRoadmap() {
    val draft = _onboardingDraft.value
    updateOnboardingStep(4)
    viewModelScope.launch {
      val finalTarget =
        if (draft.goal == FitnessGoal.MAINTAIN) draft.weightKg else draft.targetWeightKg
      val profile =
        UserProfile(
          age = draft.age,
          sex = draft.sex,
          heightCm = draft.heightCm,
          currentWeightKg = draft.weightKg,
          targetWeightKg = finalTarget,
          activityLevel = draft.activityLevel,
          goal = draft.goal,
          eatingStyle = draft.eatingStyle,
          trainingLocation = draft.trainingLocation,
          injuries = draft.injuries.toList(),
          totalDays = draft.totalDays,
          startEpochDay = LocalDate.now().toEpochDay(),
          useMetricHeight = draft.useMetricHeight,
          useMetricWeight = draft.useMetricWeight,
        )
      repository.saveOnboardingPlan(profile)
      delay(900)
      _selectedWeek.value = 1
      _isEditingGoal.value = false
      _onboardingDraft.value = OnboardingDraft()
    }
  }

  fun editGoalFromRoadmap() {
    val p = uiState.value.profile ?: return
    _onboardingDraft.value =
      OnboardingDraft(
        step = 2,
        age = p.age,
        sex = p.sex,
        heightCm = p.heightCm,
        weightKg = p.currentWeightKg,
        useMetricHeight = p.useMetricHeight,
        useMetricWeight = p.useMetricWeight,
        activityLevel = p.activityLevel,
        disclaimerAccepted = true,
        goal = p.goal,
        targetWeightKg = p.targetWeightKg,
        eatingStyle = p.eatingStyle,
        trainingLocation = p.trainingLocation,
        injuries = p.injuries.toSet(),
        totalDays = p.totalDays.coerceIn(210, 728),
      )
    _isEditingGoal.value = true
  }

  fun cancelGoalEdit() {
    _isEditingGoal.value = false
  }

  fun startOverToWelcome() {
    restTimerJob?.cancel()
    _restTimer.value = RestTimerState()
    viewModelScope.launch {
      NotificationHelper.cancelAll(getApplication())
      repository.deleteAllUserData()
      _isEditingGoal.value = false
      _onboardingDraft.value = OnboardingDraft(step = -1)
    }
  }

  // --- Rest Timer ---

  fun startRestTimer(seconds: Int) {
    restTimerJob?.cancel()
    _restTimer.value = RestTimerState(secondsRemaining = seconds, hasRun = true)
    restTimerJob =
      viewModelScope.launch {
        var remaining = seconds
        while (remaining > 0) {
          delay(1_000)
          remaining -= 1
          if (remaining > 0) {
            _restTimer.update { it.copy(secondsRemaining = remaining) }
          } else {
            _restTimer.update {
              it.copy(secondsRemaining = 0, justFinishedTick = System.currentTimeMillis())
            }
          }
        }
      }
  }

  // --- Main App actions ---

  fun selectWeek(week: Int) {
    _selectedWeek.value = week.coerceAtLeast(1)
  }

  fun jumpToCurrentUncompletedWeek() {
    val days = uiState.value.roadmapDays
    val nextWeek = days.firstOrNull { !it.isCompleted }?.weekNumber ?: (days.maxOfOrNull { it.weekNumber } ?: 1)
    _selectedWeek.value = nextWeek
  }

  fun toggleDayCompleted(day: RoadmapDayUi) {
    val nextCompleted = !day.isCompleted
    viewModelScope.launch {
      repository.toggleDayCompleted(day.dayNumber, nextCompleted)
      if (nextCompleted) {
        val currentDays = uiState.value.roadmapDays
        val weekDays = currentDays.filter { it.weekNumber == day.weekNumber }
        val completedInWeekAfterToggle =
          weekDays.count { if (it.dayNumber == day.dayNumber) true else it.isCompleted }
        val count =
          if (weekDays.isNotEmpty() && completedInWeekAfterToggle == weekDays.size) 80 else 16
        _confettiBurst.value = ConfettiBurst(id = System.currentTimeMillis(), count = count)
      }
    }
  }

  fun dismissConfetti() {
    _confettiBurst.value = null
  }

  fun adjustWaterGlasses(delta: Int) {
    viewModelScope.launch { prefs.adjustWaterGlasses(delta) }
  }

  fun addWeightEntry(weightKg: Double, note: String) {
    viewModelScope.launch {
      repository.addWeightLog(weightKg, note.ifBlank { "Check-in" })
      if (uiState.value.isPremium && uiState.value.healthSnapshot.hasPermissions) {
        healthConnectManager.writeWeight(weightKg)
        refreshHealthConnect()
      }
      _snackbarMessage.value = "Weight check-in saved"
    }
  }

  fun deleteWeightEntry(id: Long) {
    viewModelScope.launch { repository.deleteWeightLog(id) }
  }

  fun saveProgressPhoto(uri: Uri, caption: String) {
    viewModelScope.launch(Dispatchers.IO) {
      val path = MediaAndExportHelper.copyPhotoToPrivateStorage(getApplication(), uri)
      if (path != null) {
        repository.addProgressPhoto(path, caption.ifBlank { "Progress check-in" })
        _snackbarMessage.value = "Progress photo saved locally"
      } else {
        _snackbarMessage.value = "Could not import selected photo"
      }
    }
  }

  fun deleteProgressPhoto(photo: ProgressPhotoUi) {
    viewModelScope.launch(Dispatchers.IO) { repository.deleteProgressPhoto(photo) }
  }

  fun refreshHealthConnect() {
    viewModelScope.launch {
      _healthSnapshot.value = healthConnectManager.readSnapshot()
    }
  }

  fun onHealthConnectPermissionsResult(granted: Set<String>) {
    viewModelScope.launch {
      val snapshot = healthConnectManager.readSnapshot()
      _healthSnapshot.value = snapshot
      val syncedWeight = snapshot.latestWeightKg
      if (syncedWeight != null && uiState.value.weightLogs.none { it.epochDay == LocalDate.now().toEpochDay() }) {
        repository.addWeightLog(syncedWeight, "Synced from Health Connect")
      }
      _snackbarMessage.value =
        if (granted.containsAll(healthConnectManager.requiredPermissions)) {
          "Health Connect synced!"
        } else {
          "Health Connect permissions not fully granted."
        }
    }
  }

  fun updateThemeMode(mode: AppThemeMode) {
    viewModelScope.launch { prefs.setThemeMode(mode) }
  }

  fun toggleUnitPreferences(useMetricHeight: Boolean, useMetricWeight: Boolean) {
    viewModelScope.launch { repository.updateUnitPreferences(useMetricHeight, useMetricWeight) }
  }

  fun updateReminderSettings(settings: ReminderSettings) {
    viewModelScope.launch {
      prefs.updateReminderSettings(settings)
      NotificationHelper.scheduleReminders(getApplication(), settings)
      _snackbarMessage.value = "Reminder schedule updated"
    }
  }

  fun exportCsvToUri(uri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      val csv = repository.buildCsvExport()
      val ok = MediaAndExportHelper.writeCsvToUri(getApplication(), uri, csv)
      _snackbarMessage.value = if (ok) "CSV exported successfully" else "CSV export failed"
    }
  }

  fun deleteAllData() {
    restTimerJob?.cancel()
    _restTimer.value = RestTimerState()
    viewModelScope.launch {
      NotificationHelper.cancelAll(getApplication())
      repository.deleteAllUserData()
      _isEditingGoal.value = false
      _onboardingDraft.value = OnboardingDraft(step = -1)
      _snackbarMessage.value = "All local data deleted"
    }
  }

  fun launchPurchase(activity: Activity, productId: String) {
    billingManager.launchPurchase(activity, productId)
  }

  fun restorePurchases() {
    billingManager.restorePurchases(silent = false)
  }

  fun clearSnackbar() {
    _snackbarMessage.value = null
    billingManager.clearStatusMessage()
  }

  private data class CoreBundle(
    val onboardingDone: Boolean,
    val isPremium: Boolean,
    val themeMode: AppThemeMode,
    val profile: UserProfile?,
    val roadmapDays: List<RoadmapDayUi>,
  )

  private data class TrackingBundle(
    val weightLogs: List<WeightEntryUi>,
    val progressPhotos: List<ProgressPhotoUi>,
    val waterGlassesToday: Int,
    val reminderSettings: ReminderSettings,
    val selectedWeek: Int,
  )
}
