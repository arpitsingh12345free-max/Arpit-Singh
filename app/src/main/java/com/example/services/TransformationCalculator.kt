package com.example.services

import com.example.models.ActivityLevel
import com.example.models.BmiCategory
import com.example.models.BmiResult
import com.example.models.CaloriePlan
import com.example.models.FitnessGoal
import com.example.models.Sex
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

object TransformationCalculator {

  fun calculateBmi(weightKg: Double, heightCm: Double): Double {
    val safeHeightM = (heightCm / 100.0).coerceAtLeast(0.5)
    return weightKg / (safeHeightM * safeHeightM)
  }

  fun evaluateBmi(weightKg: Double, heightCm: Double): BmiResult {
    val bmi = calculateBmi(weightKg, heightCm)
    val category =
      when {
        bmi < 18.5 -> BmiCategory.UNDERWEIGHT
        bmi < 25.0 -> BmiCategory.HEALTHY
        else -> BmiCategory.ABOVE_RANGE
      }
    val needsDoctorCheck = bmi < 16.0 || bmi >= 30.0

    val (message, exerciseTips, dietTips) =
      when (category) {
        BmiCategory.UNDERWEIGHT ->
          Triple(
            "Light as a feather. Time to add some power to that frame.",
            listOf(
              "Strength train 3 to 4 days a week. Muscle is the healthiest weight to add.",
              "Keep cardio light: walks and easy cycling.",
              "Sleep 8 hours. Growth happens while you recover.",
            ),
            listOf(
              "Eat a gentle surplus, about 300 to 500 kcal above maintenance.",
              "Add calorie-dense whole foods: nuts, nut butter, milk or soy milk, olive oil.",
              "Eat 4 to 5 times a day with protein at every meal.",
            ),
          )
        BmiCategory.HEALTHY ->
          Triple(
            "Right in the sweet spot. Now let’s sharpen it.",
            listOf(
              "Mix strength on 3 days with cardio on 2 days.",
              "Aim for 7,000 to 10,000 steps daily.",
              "Add mobility work to stay injury-free.",
            ),
            listOf(
              "Eat around maintenance calories.",
              "Build plates around protein, vegetables and smart carbs.",
              "Drink 2.5 to 3 litres of water a day.",
            ),
          )
        BmiCategory.ABOVE_RANGE ->
          Triple(
            "You’ve got room to move. Every step counts, so let’s start.",
            listOf(
              "Start with brisk walking, 30 to 45 minutes daily.",
              "Add 2 to 3 beginner strength sessions a week.",
              "Pick low-impact cardio (cycling, swimming) if your joints complain.",
            ),
            listOf(
              "Use a small deficit, about 300 to 500 kcal below maintenance.",
              "Fill half your plate with vegetables and add protein to every meal.",
              "Swap sugary drinks for water and keep treats occasional.",
            ),
          )
      }

    return BmiResult(
      bmi = bmi,
      category = category,
      needsDoctorCheck = needsDoctorCheck,
      friendlyMessage = message,
      exerciseTips = exerciseTips,
      dietTips = dietTips,
    )
  }

  fun calculateBmr(weightKg: Double, heightCm: Double, age: Int, sex: Sex): Double {
    val sexOffset = if (sex == Sex.MALE) 5.0 else -161.0
    return (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age) + sexOffset
  }

  fun calculateTdee(
    weightKg: Double,
    heightCm: Double,
    age: Int,
    sex: Sex,
    activityLevel: ActivityLevel,
  ): Double {
    return calculateBmr(weightKg, heightCm, age, sex) * activityLevel.multiplier
  }

  fun sensibleTargetWeightRange(
    currentWeightKg: Double,
    heightCm: Double,
    goal: FitnessGoal,
  ): ClosedFloatingPointRange<Float> {
    val heightM = (heightCm / 100.0).coerceAtLeast(1.2)
    val bmi18_5 = 18.5 * heightM * heightM
    return when (goal) {
      FitnessGoal.LOSE_FAT -> {
        val minKg = max(bmi18_5, currentWeightKg * 0.70).coerceAtMost(currentWeightKg - 1.0)
        val maxKg = max(minKg + 1.0, currentWeightKg - 1.0)
        minKg.toFloat()..maxKg.toFloat()
      }
      FitnessGoal.BUILD_MUSCLE -> {
        val minKg = (currentWeightKg + 1.0)
        val maxKg = currentWeightKg + max(8.0, currentWeightKg * 0.22)
        minKg.toFloat()..maxKg.toFloat()
      }
      FitnessGoal.LEAN_ATHLETIC -> {
        val minKg = max(bmi18_5, currentWeightKg * 0.85)
        val maxKg = max(minKg + 2.0, currentWeightKg * 1.06)
        minKg.toFloat()..maxKg.toFloat()
      }
      FitnessGoal.MAINTAIN -> {
        val minKg = max(bmi18_5, currentWeightKg - 2.0)
        val maxKg = max(minKg + 1.0, currentWeightKg + 2.0)
        minKg.toFloat()..maxKg.toFloat()
      }
    }
  }

  fun defaultTargetWeight(
    currentWeightKg: Double,
    heightCm: Double,
    goal: FitnessGoal,
  ): Double {
    val range = sensibleTargetWeightRange(currentWeightKg, heightCm, goal)
    val raw =
      when (goal) {
        FitnessGoal.LOSE_FAT -> currentWeightKg * 0.90
        FitnessGoal.BUILD_MUSCLE -> currentWeightKg + 4.0
        FitnessGoal.LEAN_ATHLETIC -> currentWeightKg * 0.96
        FitnessGoal.MAINTAIN -> currentWeightKg
      }
    return raw.toFloat().coerceIn(range.start, range.endInclusive).toDouble()
  }

  fun calculateCaloriePlan(
    age: Int,
    sex: Sex,
    heightCm: Double,
    currentWeightKg: Double,
    targetWeightKg: Double,
    activityLevel: ActivityLevel,
    goal: FitnessGoal,
    days: Int,
    startEpochDay: Long,
  ): CaloriePlan {
    val safeDays = days.coerceAtLeast(210)
    val bmi = calculateBmi(currentWeightKg, heightCm)
    val bmr = calculateBmr(currentWeightKg, heightCm, age, sex)
    val tdee = bmr * activityLevel.multiplier
    val weeks = safeDays / 7.0
    val weeklyChangeKg = (targetWeightKg - currentWeightKg) / weeks

    val isSafePace: Boolean
    val minSafeDays: Int

    if (weeklyChangeKg < -0.0001) {
      val maxSafeLossPerWeek = currentWeightKg * 0.0075
      isSafePace = (-weeklyChangeKg) <= maxSafeLossPerWeek + 1e-6
      val rawDays = ceil((abs(targetWeightKg - currentWeightKg) / maxSafeLossPerWeek) * 7.0)
      minSafeDays = max(210, (ceil(rawDays / 7.0).toInt()) * 7)
    } else if (weeklyChangeKg > 0.0001) {
      val maxSafeGainPerWeek = if (bmi < 18.5) 0.5 else 0.25
      isSafePace = weeklyChangeKg <= maxSafeGainPerWeek + 1e-6
      val rawDays = ceil((abs(targetWeightKg - currentWeightKg) / maxSafeGainPerWeek) * 7.0)
      minSafeDays = max(210, (ceil(rawDays / 7.0).toInt()) * 7)
    } else {
      isSafePace = true
      minSafeDays = 210
    }

    val rawAdjustment = weeklyChangeKg * 1100.0
    val adjustedWithGoal =
      if (goal == FitnessGoal.BUILD_MUSCLE) max(rawAdjustment, 200.0) else rawAdjustment
    val clampedToTdee = (tdee + adjustedWithGoal).coerceIn(tdee * 0.75, tdee * 1.15)
    val calorieFloor = if (sex == Sex.MALE) 1500.0 else 1200.0
    val dailyCalories = max(clampedToTdee, calorieFloor).roundToInt()

    val proteinMultiplier =
      if (goal == FitnessGoal.LOSE_FAT || goal == FitnessGoal.BUILD_MUSCLE) 1.8 else 1.4
    val proteinGrams = (currentWeightKg * proteinMultiplier).roundToInt()
    val waterLiters = ((currentWeightKg * 0.035).coerceIn(2.0, 4.5) * 10.0).roundToInt() / 10.0

    return CaloriePlan(
      bmr = bmr,
      tdee = tdee,
      weeklyChangeKg = weeklyChangeKg,
      isSafePace = isSafePace,
      minSafeDays = minSafeDays,
      dailyCalories = dailyCalories,
      proteinGrams = proteinGrams,
      waterLiters = waterLiters,
      estimatedFinishEpochDay = startEpochDay + safeDays.toLong(),
    )
  }

  fun kgToLb(kg: Double): Double = kg * 2.2046226218

  fun lbToKg(lb: Double): Double = lb / 2.2046226218

  fun cmToFeetInches(cm: Double): Pair<Int, Int> {
    val totalInches = (cm / 2.54).roundToInt()
    return (totalInches / 12) to (totalInches % 12)
  }

  fun feetInchesToCm(feet: Int, inches: Int): Double = ((feet * 12) + inches) * 2.54
}
