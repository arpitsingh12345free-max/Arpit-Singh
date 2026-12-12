package com.example

import com.example.models.ActivityLevel
import com.example.models.BmiCategory
import com.example.models.EatingStyle
import com.example.models.FitnessGoal
import com.example.models.InjuryArea
import com.example.models.RoadmapPhase
import com.example.models.Sex
import com.example.models.TrainingLocation
import com.example.models.UserProfile
import com.example.models.WorkoutDayType
import com.example.services.RoadmapGenerator
import com.example.services.TransformationCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransformationCalculatorTest {

  @Test
  fun `bmi calculation and categories with doctor notice boundaries`() {
    val under16 = TransformationCalculator.evaluateBmi(weightKg = 46.0, heightCm = 175.0)
    assertEquals(15.02, under16.bmi, 0.05)
    assertEquals(BmiCategory.UNDERWEIGHT, under16.category)
    assertTrue(under16.needsDoctorCheck)
    assertEquals(3, under16.exerciseTips.size)
    assertEquals(3, under16.dietTips.size)

    val healthy = TransformationCalculator.evaluateBmi(weightKg = 70.0, heightCm = 175.0)
    assertEquals(22.86, healthy.bmi, 0.05)
    assertEquals(BmiCategory.HEALTHY, healthy.category)
    assertFalse(healthy.needsDoctorCheck)

    val above30 = TransformationCalculator.evaluateBmi(weightKg = 100.0, heightCm = 175.0)
    assertEquals(32.65, above30.bmi, 0.05)
    assertEquals(BmiCategory.ABOVE_RANGE, above30.category)
    assertTrue(above30.needsDoctorCheck)
  }

  @Test
  fun `mifflin st jeor bmr and tdee calculations`() {
    val maleBmr = TransformationCalculator.calculateBmr(weightKg = 80.0, heightCm = 180.0, age = 30, sex = Sex.MALE)
    assertEquals(1780.0, maleBmr, 0.01)

    val femaleBmr = TransformationCalculator.calculateBmr(weightKg = 60.0, heightCm = 165.0, age = 28, sex = Sex.FEMALE)
    assertEquals(1330.25, femaleBmr, 0.01)

    val tdee = TransformationCalculator.calculateTdee(80.0, 180.0, 30, Sex.MALE, ActivityLevel.MODERATE)
    assertEquals(1780.0 * 1.55, tdee, 0.01)
  }

  @Test
  fun `safe pace blocks aggressive weight loss and suggests safe minimum days`() {
    val unsafeLoss =
      TransformationCalculator.calculateCaloriePlan(
        age = 30,
        sex = Sex.MALE,
        heightCm = 180.0,
        currentWeightKg = 80.0,
        targetWeightKg = 55.0,
        activityLevel = ActivityLevel.MODERATE,
        goal = FitnessGoal.LOSE_FAT,
        days = 210,
        startEpochDay = 20000L,
      )
    assertFalse(unsafeLoss.isSafePace)
    assertTrue(unsafeLoss.minSafeDays > 210)
    assertEquals(0, unsafeLoss.minSafeDays % 7)

    val safeLoss =
      TransformationCalculator.calculateCaloriePlan(
        age = 30,
        sex = Sex.MALE,
        heightCm = 180.0,
        currentWeightKg = 80.0,
        targetWeightKg = 55.0,
        activityLevel = ActivityLevel.MODERATE,
        goal = FitnessGoal.LOSE_FAT,
        days = unsafeLoss.minSafeDays,
        startEpochDay = 20000L,
      )
    assertTrue(safeLoss.isSafePace)
  }

  @Test
  fun `safe pace allows 0_5kg per week gain if underweight and 0_25kg otherwise`() {
    val underweightGain =
      TransformationCalculator.calculateCaloriePlan(
        age = 24,
        sex = Sex.MALE,
        heightCm = 180.0,
        currentWeightKg = 50.0,
        targetWeightKg = 62.0,
        activityLevel = ActivityLevel.LIGHT,
        goal = FitnessGoal.BUILD_MUSCLE,
        days = 210,
        startEpochDay = 20000L,
      )
    assertTrue(underweightGain.isSafePace)

    val normalGainTooFast =
      TransformationCalculator.calculateCaloriePlan(
        age = 24,
        sex = Sex.MALE,
        heightCm = 180.0,
        currentWeightKg = 75.0,
        targetWeightKg = 87.0,
        activityLevel = ActivityLevel.LIGHT,
        goal = FitnessGoal.BUILD_MUSCLE,
        days = 210,
        startEpochDay = 20000L,
      )
    assertFalse(normalGainTooFast.isSafePace)
  }

  @Test
  fun `daily calories respect clamping floors muscle surplus and protein multipliers`() {
    val lowFemale =
      TransformationCalculator.calculateCaloriePlan(
        age = 55,
        sex = Sex.FEMALE,
        heightCm = 150.0,
        currentWeightKg = 45.0,
        targetWeightKg = 42.0,
        activityLevel = ActivityLevel.BARELY,
        goal = FitnessGoal.LOSE_FAT,
        days = 210,
        startEpochDay = 20000L,
      )
    assertTrue(lowFemale.dailyCalories >= 1200)
    assertEquals((45.0 * 1.8).toInt(), lowFemale.proteinGrams)

    val musclePlan =
      TransformationCalculator.calculateCaloriePlan(
        age = 28,
        sex = Sex.MALE,
        heightCm = 178.0,
        currentWeightKg = 75.0,
        targetWeightKg = 76.0,
        activityLevel = ActivityLevel.MODERATE,
        goal = FitnessGoal.BUILD_MUSCLE,
        days = 210,
        startEpochDay = 20000L,
      )
    assertTrue(musclePlan.dailyCalories >= (musclePlan.tdee + 200.0).toInt() - 1)
    assertEquals((75.0 * 1.8).toInt(), musclePlan.proteinGrams)

    val leanPlan =
      TransformationCalculator.calculateCaloriePlan(
        age = 28,
        sex = Sex.MALE,
        heightCm = 178.0,
        currentWeightKg = 75.0,
        targetWeightKg = 73.0,
        activityLevel = ActivityLevel.MODERATE,
        goal = FitnessGoal.LEAN_ATHLETIC,
        days = 210,
        startEpochDay = 20000L,
      )
    assertEquals((75.0 * 1.4).toInt(), leanPlan.proteinGrams)
  }

  @Test
  fun `unit conversions and sensible target weight ranges are consistent`() {
    val lb = TransformationCalculator.kgToLb(70.0)
    assertEquals(70.0, TransformationCalculator.lbToKg(lb), 0.01)

    val (ft, inches) = TransformationCalculator.cmToFeetInches(180.0)
    assertEquals(5, ft)
    assertEquals(11, inches)

    val loseRange = TransformationCalculator.sensibleTargetWeightRange(85.0, 175.0, FitnessGoal.LOSE_FAT)
    assertTrue(loseRange.endInclusive < 85f)

    val muscleRange = TransformationCalculator.sensibleTargetWeightRange(70.0, 175.0, FitnessGoal.BUILD_MUSCLE)
    assertTrue(muscleRange.start > 70f)
  }

  @Test
  fun `roadmap generator builds 4 phases deload weeks home vs gym and meal styles`() {
    val homeProfile =
      UserProfile(
        age = 30,
        sex = Sex.MALE,
        heightCm = 178.0,
        currentWeightKg = 82.0,
        targetWeightKg = 76.0,
        activityLevel = ActivityLevel.MODERATE,
        goal = FitnessGoal.LOSE_FAT,
        eatingStyle = EatingStyle.VEGAN,
        trainingLocation = TrainingLocation.HOME,
        injuries = listOf(InjuryArea.KNEE),
        totalDays = 210,
        startEpochDay = 20000L,
      )
    val homeDays = RoadmapGenerator.generateRoadmap(homeProfile)
    assertEquals(210, homeDays.size)
    assertEquals(RoadmapPhase.FOUNDATION, homeDays.first().phase)
    assertEquals(RoadmapPhase.PEAK, homeDays.last().phase)
    assertEquals(WorkoutDayType.PUSH, homeDays[0].workoutType)
    assertEquals(WorkoutDayType.PULL, homeDays[1].workoutType)
    assertEquals(WorkoutDayType.LEGS, homeDays[2].workoutType)
    assertEquals(WorkoutDayType.CARDIO, homeDays[3].workoutType)
    assertEquals(WorkoutDayType.FULL_BODY, homeDays[4].workoutType)
    assertEquals(WorkoutDayType.ACTIVE_RECOVERY, homeDays[5].workoutType)
    assertEquals(WorkoutDayType.REST, homeDays[6].workoutType)

    val week4Day = homeDays.first { it.weekNumber == 4 }
    assertTrue(week4Day.isDeloadWeek)
    assertTrue(week4Day.exercises.first().contains("60% effort"))

    val legDay = homeDays.first { it.workoutType == WorkoutDayType.LEGS }
    assertTrue(legDay.adaptationNote?.contains("Knee care") == true)

    val gymDays = RoadmapGenerator.generateRoadmap(homeProfile.copy(trainingLocation = TrainingLocation.GYM))
    assertNotEquals(homeDays[0].exercises, gymDays[0].exercises)

    val veganMeals = RoadmapGenerator.sampleMeals(EatingStyle.VEGAN, 2200, 140)
    val vegMeals = RoadmapGenerator.sampleMeals(EatingStyle.VEGETARIAN, 2200, 140)
    val nonVegMeals = RoadmapGenerator.sampleMeals(EatingStyle.NON_VEG, 2200, 140)
    assertEquals(4, veganMeals.size)
    assertNotEquals(veganMeals.first().title, nonVegMeals.first().title)
    assertNotEquals(vegMeals[1].title, nonVegMeals[1].title)
  }

  @Test
  fun `supports 728 day roadmap horizon and stay as i am goal`() {
    val maintainPlan =
      TransformationCalculator.calculateCaloriePlan(
        age = 29,
        sex = Sex.FEMALE,
        heightCm = 168.0,
        currentWeightKg = 62.0,
        targetWeightKg = 62.0,
        activityLevel = ActivityLevel.MODERATE,
        goal = FitnessGoal.MAINTAIN,
        days = 728,
        startEpochDay = 20000L,
      )
    assertTrue(maintainPlan.isSafePace)
    assertEquals(0.0, maintainPlan.weeklyChangeKg, 0.001)
    assertEquals(maintainPlan.tdee, maintainPlan.dailyCalories.toDouble(), 1.0)

    val longProfile =
      UserProfile(
        age = 29,
        sex = Sex.FEMALE,
        heightCm = 168.0,
        currentWeightKg = 62.0,
        targetWeightKg = 62.0,
        activityLevel = ActivityLevel.MODERATE,
        goal = FitnessGoal.MAINTAIN,
        eatingStyle = EatingStyle.NON_VEG,
        trainingLocation = TrainingLocation.GYM,
        injuries = listOf(InjuryArea.NONE),
        totalDays = 728,
        startEpochDay = 20000L,
      )
    val days = RoadmapGenerator.generateRoadmap(longProfile)
    assertEquals(728, days.size)
    assertEquals(104, days.last().weekNumber)
    assertEquals(RoadmapPhase.FOUNDATION, days.first().phase)
    assertEquals(RoadmapPhase.PEAK, days.last().phase)
  }
}
