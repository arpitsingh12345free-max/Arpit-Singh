package com.example.models

import kotlinx.serialization.Serializable

@Serializable
enum class Sex(val label: String) {
  MALE("Male"),
  FEMALE("Female"),
}

@Serializable
enum class ActivityLevel(val label: String, val subtitle: String, val multiplier: Double) {
  BARELY("Barely active", "Desk job, minimal daily walking", 1.2),
  LIGHT("Lightly active", "Light walks or 1–2 workouts/week", 1.375),
  MODERATE("Moderately active", "On your feet often or 3–4 workouts/week", 1.55),
  VERY("Very active", "Physical job or 5–6 intense sessions/week", 1.725),
}

@Serializable
enum class FitnessGoal(val label: String, val tagline: String) {
  LOSE_FAT("Lose fat", "Drop body fat steadily while preserving lean muscle"),
  BUILD_MUSCLE("Build muscle", "Add strength and lean mass with a controlled surplus"),
  LEAN_ATHLETIC("Lean & athletic", "Boost stamina, definition, and everyday power"),
  MAINTAIN("Maintain", "Lock in energy, consistency, and balanced performance"),
}

@Serializable
enum class EatingStyle(val label: String) {
  NON_VEG("Non-veg"),
  VEGETARIAN("Vegetarian"),
  VEGAN("Vegan"),
}

@Serializable
enum class TrainingLocation(val label: String) {
  HOME("Home"),
  GYM("Gym"),
}

@Serializable
enum class InjuryArea(val label: String) {
  NONE("No injuries"),
  KNEE("Knee sensitivity"),
  LOWER_BACK("Lower back care"),
  SHOULDER("Shoulder care"),
  WRIST("Wrist / elbow care"),
}

enum class BmiCategory(val label: String) {
  UNDERWEIGHT("Underweight"),
  HEALTHY("Healthy range"),
  ABOVE_RANGE("Above range"),
}

data class BmiResult(
  val bmi: Double,
  val category: BmiCategory,
  val needsDoctorCheck: Boolean,
  val friendlyMessage: String,
  val exerciseTips: List<String>,
  val dietTips: List<String>,
)

data class CaloriePlan(
  val bmr: Double,
  val tdee: Double,
  val weeklyChangeKg: Double,
  val isSafePace: Boolean,
  val minSafeDays: Int,
  val dailyCalories: Int,
  val proteinGrams: Int,
  val waterLiters: Double,
  val estimatedFinishEpochDay: Long,
)

@Serializable
enum class RoadmapPhase(val label: String, val repGuidance: String, val deloadGuidance: String) {
  FOUNDATION(
    label = "Foundation",
    repGuidance = "2–3 sets × 12–15 reps • Smooth tempo & crisp form",
    deloadGuidance = "Deload (60% effort): 2 light sets × 10 reps + extra mobility",
  ),
  BUILD(
    label = "Build",
    repGuidance = "3–4 sets × 8–12 reps • Controlled progressive overload",
    deloadGuidance = "Deload (60% effort): 2 sets × 8 reps, keep 4 reps in reserve",
  ),
  INTENSIFY(
    label = "Intensify",
    repGuidance = "4 sets × 6–10 reps • Strong output & focused rest",
    deloadGuidance = "Deload (60% effort): 2 sets × 6–8 reps, recharge joints",
  ),
  PEAK(
    label = "Peak",
    repGuidance = "4–5 sets × 5–8 reps • Athletic power & crisp finishers",
    deloadGuidance = "Deload (60% effort): 2 light primer sets + recovery walk",
  ),
}

@Serializable
enum class WorkoutDayType(val label: String) {
  PUSH("Push"),
  PULL("Pull"),
  LEGS("Legs"),
  CARDIO("Cardio"),
  FULL_BODY("Full Body"),
  ACTIVE_RECOVERY("Active Recovery"),
  REST("Rest"),
}

@Serializable
data class MealItem(
  val slot: String,
  val title: String,
  val details: String,
  val calories: Int,
  val proteinGrams: Int,
)

@Serializable
data class UserProfile(
  val age: Int,
  val sex: Sex,
  val heightCm: Double,
  val currentWeightKg: Double,
  val targetWeightKg: Double,
  val activityLevel: ActivityLevel,
  val goal: FitnessGoal,
  val eatingStyle: EatingStyle,
  val trainingLocation: TrainingLocation,
  val injuries: List<InjuryArea>,
  val totalDays: Int,
  val startEpochDay: Long,
  val useMetricHeight: Boolean = true,
  val useMetricWeight: Boolean = true,
)

data class RoadmapDayUi(
  val dayNumber: Int,
  val weekNumber: Int,
  val dayOfWeek: Int,
  val phase: RoadmapPhase,
  val isDeloadWeek: Boolean,
  val workoutType: WorkoutDayType,
  val title: String,
  val repScheme: String,
  val exercises: List<String>,
  val adaptationNote: String?,
  val expectedWeightKg: Double,
  val isCompleted: Boolean,
)

data class WeightEntryUi(
  val id: Long,
  val epochDay: Long,
  val weightKg: Double,
  val note: String,
)

data class ProgressPhotoUi(
  val id: Long,
  val epochDay: Long,
  val filePath: String,
  val caption: String,
)

enum class AppThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark"),
}

data class ReminderSettings(
  val workoutEnabled: Boolean = false,
  val workoutHour: Int = 7,
  val workoutMinute: Int = 30,
  val mealEnabled: Boolean = false,
  val mealHour: Int = 12,
  val mealMinute: Int = 30,
)
