package com.example.services

import com.example.models.EatingStyle
import com.example.models.FitnessGoal
import com.example.models.InjuryArea
import com.example.models.MealItem
import com.example.models.RoadmapDayUi
import com.example.models.RoadmapPhase
import com.example.models.TrainingLocation
import com.example.models.UserProfile
import com.example.models.WorkoutDayType
import kotlin.math.roundToInt

object RoadmapGenerator {

  fun phaseForWeek(weekNumber: Int, totalWeeks: Int): RoadmapPhase {
    val safeTotal = totalWeeks.coerceAtLeast(1)
    val ratio = (weekNumber - 1).toDouble() / safeTotal.toDouble()
    return when {
      ratio < 0.20 -> RoadmapPhase.FOUNDATION
      ratio < 0.55 -> RoadmapPhase.BUILD
      ratio < 0.85 -> RoadmapPhase.INTENSIFY
      else -> RoadmapPhase.PEAK
    }
  }

  fun isDeloadWeek(weekNumber: Int): Boolean = weekNumber % 4 == 0

  fun workoutTypeForDayOfWeek(dayOfWeek: Int): WorkoutDayType {
    return when ((dayOfWeek - 1) % 7 + 1) {
      1 -> WorkoutDayType.PUSH
      2 -> WorkoutDayType.PULL
      3 -> WorkoutDayType.LEGS
      4 -> WorkoutDayType.CARDIO
      5 -> WorkoutDayType.FULL_BODY
      6 -> WorkoutDayType.ACTIVE_RECOVERY
      else -> WorkoutDayType.REST
    }
  }

  fun generateRoadmap(profile: UserProfile): List<RoadmapDayUi> {
    val totalDays = profile.totalDays.coerceAtLeast(210)
    val totalWeeks = (totalDays / 7).coerceAtLeast(30)
    val activeInjuries = profile.injuries.filter { it != InjuryArea.NONE }.toSet()

    val result = ArrayList<RoadmapDayUi>(totalDays)
    for (dayIndex in 0 until totalDays) {
      val dayNumber = dayIndex + 1
      val weekNumber = (dayIndex / 7) + 1
      val dayOfWeek = (dayIndex % 7) + 1
      val phase = phaseForWeek(weekNumber, totalWeeks)
      val deload = isDeloadWeek(weekNumber)
      val workoutType = workoutTypeForDayOfWeek(dayOfWeek)

      val progressFraction = weekNumber.toDouble() / totalWeeks.toDouble()
      val expectedWeight =
        profile.currentWeightKg +
          (profile.targetWeightKg - profile.currentWeightKg) * progressFraction

      val (exercises, adaptationNote) =
        buildExercises(
          workoutType = workoutType,
          location = profile.trainingLocation,
          goal = profile.goal,
          injuries = activeInjuries,
          phase = phase,
          isDeload = deload,
        )

      val title =
        when (workoutType) {
          WorkoutDayType.PUSH ->
            if (profile.trainingLocation == TrainingLocation.HOME) "Upper Push Power"
            else "Gym Push Strength"
          WorkoutDayType.PULL ->
            if (profile.trainingLocation == TrainingLocation.HOME) "Upper Pull & Posture"
            else "Gym Pull & Back"
          WorkoutDayType.LEGS ->
            if (profile.trainingLocation == TrainingLocation.HOME) "Lower Body Sculpt"
            else "Gym Leg Drive"
          WorkoutDayType.CARDIO ->
            when (profile.goal) {
              FitnessGoal.LOSE_FAT -> "Fat-Burn Intervals"
              FitnessGoal.BUILD_MUSCLE -> "LISS Heart Health"
              FitnessGoal.LEAN_ATHLETIC -> "Athletic Tempo Run/Ride"
              FitnessGoal.MAINTAIN -> "Zone 2 Endurance"
            }
          WorkoutDayType.FULL_BODY ->
            if (profile.trainingLocation == TrainingLocation.HOME) "Total Body Kinetic"
            else "Compound Full Body"
          WorkoutDayType.ACTIVE_RECOVERY -> "Mobility & Flow"
          WorkoutDayType.REST -> "Deep Rest & Reset"
        }

      val repScheme =
        when (workoutType) {
          WorkoutDayType.CARDIO,
          WorkoutDayType.ACTIVE_RECOVERY,
          WorkoutDayType.REST ->
            if (deload) "Deload pace (60% effort) • Easy breathing" else phase.label + " cadence"
          else -> if (deload) phase.deloadGuidance else phase.repGuidance
        }

      result.add(
        RoadmapDayUi(
          dayNumber = dayNumber,
          weekNumber = weekNumber,
          dayOfWeek = dayOfWeek,
          phase = phase,
          isDeloadWeek = deload,
          workoutType = workoutType,
          title = title,
          repScheme = repScheme,
          exercises = exercises,
          adaptationNote = adaptationNote,
          expectedWeightKg = (expectedWeight * 10.0).roundToInt() / 10.0,
          isCompleted = false,
        )
      )
    }
    return result
  }

  private fun buildExercises(
    workoutType: WorkoutDayType,
    location: TrainingLocation,
    goal: FitnessGoal,
    injuries: Set<InjuryArea>,
    phase: RoadmapPhase,
    isDeload: Boolean,
  ): Pair<List<String>, String?> {
    val notes = mutableListOf<String>()

    val baseExercises: List<String> =
      when (workoutType) {
        WorkoutDayType.PUSH ->
          if (location == TrainingLocation.HOME) {
            listOf(
              if (InjuryArea.SHOULDER in injuries) {
                notes.add("Shoulder care: neutral-grip floor press replaces overhead press")
                "Neutral-grip floor press"
              } else {
                "Incline or standard push-ups"
              },
              if (InjuryArea.WRIST in injuries) {
                notes.add("Wrist care: use fist/parallettes or dumbbell neutral grip")
                "Neutral-grip dumbbell chest press"
              } else {
                "Pike shoulder press"
              },
              "Resistance-band chest fly",
              "Close-grip triceps extension",
              "Forearm plank hold (40 sec)",
            )
          } else {
            listOf(
              if (InjuryArea.SHOULDER in injuries) {
                notes.add("Shoulder care: landmine press replaces barbell overhead press")
                "Flat dumbbell press (neutral grip)"
              } else {
                "Barbell or dumbbell bench press"
              },
              if (InjuryArea.SHOULDER in injuries) "Half-kneeling landmine press"
              else "Seated dumbbell overhead press",
              "Cable chest fly",
              "Rope triceps pushdown",
              "Cable Pallof core press",
            )
          }
        WorkoutDayType.PULL ->
          if (location == TrainingLocation.HOME) {
            listOf(
              if (InjuryArea.LOWER_BACK in injuries) {
                notes.add("Lower back care: chest-supported/band rows replace bent-over hinges")
                "Door-anchor resistance band row"
              } else {
                "Single-arm dumbbell or backpack row"
              },
              "Reverse snow angels (upper back)",
              "Band face pulls",
              if (InjuryArea.WRIST in injuries) "Hammer curls (neutral wrist)"
              else "Alternating biceps curls",
              "Dead bug core control",
            )
          } else {
            listOf(
              "Wide-grip lat pulldown",
              if (InjuryArea.LOWER_BACK in injuries) {
                notes.add("Lower back care: chest-supported machine row protects spine")
                "Chest-supported T-bar or machine row"
              } else {
                "Seated cable row"
              },
              "Rope face pulls",
              if (InjuryArea.WRIST in injuries) "EZ-bar or hammer curls"
              else "Incline dumbbell curls",
              "Hanging knee raises",
            )
          }
        WorkoutDayType.LEGS ->
          if (location == TrainingLocation.HOME) {
            listOf(
              if (InjuryArea.KNEE in injuries) {
                notes.add("Knee care: box squats & glute bridges replace deep lunges")
                "Box goblet squat (chair height)"
              } else {
                "Tempo bodyweight or goblet squats"
              },
              if (InjuryArea.LOWER_BACK in injuries) {
                notes.add("Lower back care: glute bridges replace stiff-leg hinges")
                "Single-leg glute bridge"
              } else {
                "Romanian split-stance hinge"
              },
              if (InjuryArea.KNEE in injuries) "Side-lying hip abductions"
              else "Reverse lunges (controlled)",
              "Standing calf raises",
              "Side plank (35 sec each side)",
            )
          } else {
            listOf(
              if (InjuryArea.KNEE in injuries) {
                notes.add("Knee care: high-foot leg press & hamstring curl protect knees")
                "High-foot leg press (controlled depth)"
              } else {
                "Goblet or barbell back squat"
              },
              if (InjuryArea.LOWER_BACK in injuries) "Seated leg curl machine"
              else "Dumbbell Romanian deadlift",
              if (InjuryArea.KNEE in injuries) "Hip thrust on bench"
              else "Walking dumbbell lunges",
              "Seated or standing calf raises",
              "Ab wheel or cable crunch",
            )
          }
        WorkoutDayType.CARDIO -> {
          val minutes =
            when {
              isDeload -> 20
              phase == RoadmapPhase.FOUNDATION -> 25
              phase == RoadmapPhase.BUILD -> 30
              else -> 35
            }
          val lowImpact = InjuryArea.KNEE in injuries || InjuryArea.LOWER_BACK in injuries
          if (lowImpact) {
            notes.add("Joint-friendly low-impact cardio selected")
          }
          when (goal) {
            FitnessGoal.LOSE_FAT ->
              listOf(
                if (lowImpact) "$minutes min brisk incline walk or stationary bike intervals"
                else "$minutes min interval walk/jog (60s brisk / 90s easy)",
                "5 min cooldown stretch",
              )
            FitnessGoal.BUILD_MUSCLE ->
              listOf(
                if (lowImpact) "25 min steady flat bike or brisk walk (Zone 2)"
                else "25 min brisk outdoor walk or incline treadmill (Zone 2)",
                "5 min thoracic & hip mobility",
              )
            FitnessGoal.LEAN_ATHLETIC ->
              listOf(
                if (lowImpact) "$minutes min rowing or elliptical tempo intervals"
                else "$minutes min tempo run/cycle + 4 × 20s strides",
                "5 min ankle & hip mobility",
              )
            FitnessGoal.MAINTAIN ->
              listOf(
                "$minutes min enjoyable Zone 2 cardio (walk, cycle, or swim)",
                "5 min deep breathing & stretch",
              )
          }
        }
        WorkoutDayType.FULL_BODY ->
          if (location == TrainingLocation.HOME) {
            listOf(
              if (InjuryArea.KNEE in injuries) "Glute bridge march" else "Split squats",
              if (InjuryArea.SHOULDER in injuries) "Band pull-aparts" else "Push-up to shoulder tap",
              "Resistance band or backpack row",
              if (InjuryArea.WRIST in injuries) "Forearm bear hold" else "Mountain climbers (steady)",
              "Bird-dog core stability",
            )
          } else {
            listOf(
              if (InjuryArea.KNEE in injuries) "Cable pull-throughs" else "Dumbbell thruster or leg press",
              if (InjuryArea.SHOULDER in injuries) "Incline dumbbell press" else "Dumbbell clean & press",
              "Assisted pull-ups or lat pulldown",
              "Farmer's carry (3 × 30m)",
              "Cable woodchoppers",
            )
          }
        WorkoutDayType.ACTIVE_RECOVERY ->
          listOf(
            "20–30 min easy outdoor walk",
            "World's greatest stretch (5 reps/side)",
            "Cat-cow & thoracic rotations (2 min)",
            "Hip flexor & hamstring stretch (5 min)",
          )
        WorkoutDayType.REST ->
          listOf(
            "Full training rest — prioritize 7–9 hours of sleep",
            "Hit your daily protein & hydration target",
            "Light 10-minute stroll if you want fresh air",
          )
      }

    val finalExercises =
      if (isDeload && workoutType != WorkoutDayType.REST && workoutType != WorkoutDayType.ACTIVE_RECOVERY) {
        baseExercises.map { "$it (60% effort)" }
      } else {
        baseExercises
      }

    return finalExercises to notes.distinct().takeIf { it.isNotEmpty() }?.joinToString(" • ")
  }

  fun sampleMeals(
    eatingStyle: EatingStyle,
    dailyCalories: Int,
    proteinGrams: Int,
  ): List<MealItem> {
    val bCal = (dailyCalories * 0.25).roundToInt()
    val lCal = (dailyCalories * 0.35).roundToInt()
    val dCal = (dailyCalories * 0.30).roundToInt()
    val sCal = dailyCalories - bCal - lCal - dCal

    val bPro = (proteinGrams * 0.25).roundToInt()
    val lPro = (proteinGrams * 0.35).roundToInt()
    val dPro = (proteinGrams * 0.28).roundToInt()
    val sPro = (proteinGrams - bPro - lPro - dPro).coerceAtLeast(10)

    return when (eatingStyle) {
      EatingStyle.NON_VEG ->
        listOf(
          MealItem(
            slot = "Breakfast",
            title = "Egg & Oat Power Plate",
            details = "Scrambled eggs with spinach, whole-grain toast, and berries",
            calories = bCal,
            proteinGrams = bPro,
          ),
          MealItem(
            slot = "Lunch",
            title = "Grilled Chicken Quinoa Bowl",
            details = "Herb chicken breast, quinoa, avocado, cucumber, and lemon dressing",
            calories = lCal,
            proteinGrams = lPro,
          ),
          MealItem(
            slot = "Dinner",
            title = "Baked Salmon & Roasted Greens",
            details = "Garlic salmon fillet with sweet potato wedges and steamed broccoli",
            calories = dCal,
            proteinGrams = dPro,
          ),
          MealItem(
            slot = "Snack",
            title = "Greek Yogurt Crunch",
            details = "Low-fat Greek yogurt with roasted almonds and chia seeds",
            calories = sCal,
            proteinGrams = sPro,
          ),
        )
      EatingStyle.VEGETARIAN ->
        listOf(
          MealItem(
            slot = "Breakfast",
            title = "Protein Berry Oats",
            details = "Rolled oats cooked with milk, whey or Greek yogurt, and blueberries",
            calories = bCal,
            proteinGrams = bPro,
          ),
          MealItem(
            slot = "Lunch",
            title = "Paneer & Chickpea Harvest Bowl",
            details = "Seared paneer, spiced chickpeas, brown rice, greens, and mint yogurt",
            calories = lCal,
            proteinGrams = lPro,
          ),
          MealItem(
            slot = "Dinner",
            title = "Cottage Cheese & Lentil Skillet",
            details = "High-protein lentil pasta or quinoa with roasted bell peppers and herbs",
            calories = dCal,
            proteinGrams = dPro,
          ),
          MealItem(
            slot = "Snack",
            title = "Roasted Edamame & Apple",
            details = "Sea-salted edamame pods with crisp apple slices and peanut butter",
            calories = sCal,
            proteinGrams = sPro,
          ),
        )
      EatingStyle.VEGAN ->
        listOf(
          MealItem(
            slot = "Breakfast",
            title = "Tofu Scramble & Avocado Toast",
            details = "Turmeric-spiced firm tofu with nutritional yeast, greens, and sourdough",
            calories = bCal,
            proteinGrams = bPro,
          ),
          MealItem(
            slot = "Lunch",
            title = "Tempeh & Black Bean Fiesta Bowl",
            details = "Grilled tempeh, black beans, farro, salsa, avocado, and lime",
            calories = lCal,
            proteinGrams = lPro,
          ),
          MealItem(
            slot = "Dinner",
            title = "Red Lentil & Broccoli Coconut Curry",
            details = "Simmered red lentils over jasmine rice with steamed broccoli",
            calories = dCal,
            proteinGrams = dPro,
          ),
          MealItem(
            slot = "Snack",
            title = "Plant Protein Shake & Pumpkin Seeds",
            details = "Pea-rice protein blended with soy milk, banana, and hemp seeds",
            calories = sCal,
            proteinGrams = sPro,
          ),
        )
    }
  }
}
