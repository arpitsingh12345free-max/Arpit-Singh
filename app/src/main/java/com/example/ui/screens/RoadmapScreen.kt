package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.FitnessGoal
import com.example.models.RoadmapDayUi
import com.example.models.WorkoutDayType
import com.example.services.TransformationCalculator
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.NeonPink
import com.example.viewmodel.MainAppUiState
import com.example.viewmodel.RestTimerState
import java.util.Locale

@Composable
fun RoadmapScreen(
  uiState: MainAppUiState,
  restTimer: RestTimerState,
  onStartRestTimer: (Int) -> Unit,
  onSelectWeek: (Int) -> Unit,
  onJumpToCurrentWeek: () -> Unit,
  onToggleDay: (RoadmapDayUi) -> Unit,
  onChangeGoal: () -> Unit,
  onStartOver: () -> Unit,
  onOpenPaywall: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val days = uiState.roadmapDays
  val totalWeeks = (days.maxOfOrNull { it.weekNumber } ?: 30).coerceAtLeast(1)
  val weekList = (1..totalWeeks).toList()
  val selectedWeek = uiState.selectedWeek.coerceIn(1, totalWeeks)
  val weekLocked = !uiState.isPremium && selectedWeek > 4
  val weekDays = days.filter { it.weekNumber == selectedWeek }
  val firstDayOfWeek = weekDays.firstOrNull()
  val useMetricWeight = uiState.profile?.useMetricWeight ?: true

  LaunchedEffect(restTimer.justFinishedTick) {
    if (restTimer.justFinishedTick > 0L) {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
  }

  val overallFraction =
    if (uiState.totalDaysCount > 0) uiState.completedDaysCount.toFloat() / uiState.totalDaysCount.toFloat()
    else 0f

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Title
      item {
        Text(
          text = "YOUR ${uiState.totalDaysCount}-DAY ROADMAP",
          style = MaterialTheme.typography.headlineLarge,
        )
      }

      // 3-stat grid matching HTML `.stats`
      item {
        val plan = uiState.caloriePlan
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          RoadmapStatBox(
            value = "${plan?.dailyCalories ?: 2000}",
            label = "kcal a day",
            modifier = Modifier.weight(1f),
          )
          RoadmapStatBox(
            value = "${plan?.proteinGrams ?: 120} g",
            label = "protein a day",
            modifier = Modifier.weight(1f),
          )
          RoadmapStatBox(
            value = "${uiState.currentStreak}",
            label = "day streak",
            modifier = Modifier.weight(1f).testTag("streak_badge"),
          )
        }
      }

      // Progress Bar Card
      item {
        val profile = uiState.profile
        val progressSubtitle =
          if (profile == null) ""
          else if (profile.goal == FitnessGoal.MAINTAIN) {
            val w =
              if (useMetricWeight) "${String.format(Locale.US, "%.1f", profile.currentWeightKg)} kg"
              else "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(profile.currentWeightKg))} lb"
            "Goal: hold $w"
          } else {
            val cur =
              if (useMetricWeight) "${String.format(Locale.US, "%.1f", profile.currentWeightKg)} kg"
              else "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(profile.currentWeightKg))} lb"
            val tgt =
              if (useMetricWeight) "${String.format(Locale.US, "%.1f", profile.targetWeightKg)} kg"
              else "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(profile.targetWeightKg))} lb"
            "$cur to $tgt"
          }

        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "${uiState.completedDaysCount} of ${uiState.totalDaysCount} days done",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            LinearProgressIndicator(
              progress = { overallFraction.coerceIn(0f, 1f) },
              color = ElectricCyan,
              trackColor = MaterialTheme.colorScheme.outlineVariant,
              modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
            )
            Text(
              text = progressSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Built-in Rest Timer Card (matching HTML Rest Timer)
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("REST TIMER", style = MaterialTheme.typography.headlineSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(30, 60, 90).forEach { seconds ->
                OutlinedButton(
                  onClick = { onStartRestTimer(seconds) },
                  modifier = Modifier.weight(1f).testTag("rest_timer_${seconds}s"),
                ) {
                  Text("${seconds}s")
                }
              }
            }
            val displayTimer =
              when {
                !restTimer.hasRun -> "Ready"
                restTimer.secondsRemaining > 0 -> "${restTimer.secondsRemaining}s"
                else -> "Go!"
              }
            Text(
              text = displayTimer,
              style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp),
              color = if (displayTimer == "Go!") EmeraldMint else MaterialTheme.colorScheme.primary,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().testTag("rest_timer_display"),
            )
          }
        }
      }

      // Week Selector Strip + Prev / Next Controls
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = { if (selectedWeek > 1) onSelectWeek(selectedWeek - 1) },
              enabled = selectedWeek > 1,
            ) {
              Text("Prev")
            }
            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text("WEEK $selectedWeek OF $totalWeeks", style = MaterialTheme.typography.headlineSmall)
              if (firstDayOfWeek != null) {
                Surface(shape = RoundedCornerShape(6.dp), color = NeonPink) {
                  Text(
                    text = firstDayOfWeek.phase.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
              }
            }
            OutlinedButton(
              onClick = {
                val next = (selectedWeek + 1).coerceAtMost(totalWeeks)
                if (!uiState.isPremium && next > 4) onOpenPaywall() else onSelectWeek(next)
              },
              enabled = selectedWeek < totalWeeks,
            ) {
              Text("Next")
            }
          }

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(weekList) { week ->
              val isSelected = week == selectedWeek
              val isLocked = !uiState.isPremium && week > 4
              Surface(
                shape = RoundedCornerShape(12.dp),
                color =
                  when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isLocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    else -> MaterialTheme.colorScheme.surface
                  },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clickable {
                      if (isLocked) onOpenPaywall() else onSelectWeek(week)
                    }
                    .testTag("week_pill_$week"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "W$week",
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (isSelected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurface,
                  )
                  if (isLocked) {
                    Icon(
                      imageVector = Icons.Default.Lock,
                      contentDescription = "Pro week",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Phase & Deload Banner
      if (firstDayOfWeek != null) {
        item {
          val expectedDisplay =
            if (useMetricWeight) {
              "${String.format(Locale.US, "%.1f", firstDayOfWeek.expectedWeightKg)} kg"
            } else {
              "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(firstDayOfWeek.expectedWeightKg))} lb"
            }
          Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text =
                  if (firstDayOfWeek.isDeloadWeek) firstDayOfWeek.phase.deloadGuidance
                  else firstDayOfWeek.phase.repGuidance,
                style = MaterialTheme.typography.bodyMedium,
              )
              if (uiState.profile?.goal != FitnessGoal.MAINTAIN) {
                Text(
                  text = "Expected weight this week: about $expectedDisplay.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              if (firstDayOfWeek.isDeloadWeek) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Default.Spa,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "Deload Week (60% effort) — recover stronger for next block!",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                  }
                }
              }
            }
          }
        }
      }

      if (weekLocked) {
        item {
          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Locked",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "Weeks 5–$totalWeeks are part of Kinetic 210 Pro",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                text = "Your first 4 weeks are free forever. Unlock Pro for the complete ${uiState.totalDaysCount}-day transformation roadmap, weight chart, widget sync, and Health Connect.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Button(onClick = onOpenPaywall) { Text("Unlock full roadmap") }
            }
          }
        }
      } else {
        items(weekDays, key = { it.dayNumber }) { day ->
          RoadmapDayCard(
            day = day,
            useMetricWeight = useMetricWeight,
            onToggle = {
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onToggleDay(day)
            },
          )
        }
      }

      // Jump to current week + Change goal / Start over
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = {
              val nextWeek =
                days.firstOrNull { !it.isCompleted }?.weekNumber ?: totalWeeks
              if (!uiState.isPremium && nextWeek > 4) onOpenPaywall() else onJumpToCurrentWeek()
            },
            modifier = Modifier.fillMaxWidth().testTag("jump_current_week_button"),
          ) {
            Text("Jump to my current week")
          }

          Text(
            text = "Not medical advice. Stop if something hurts and see a doctor for pain, dizziness or health conditions.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
              onClick = onChangeGoal,
              modifier = Modifier.weight(1f).testTag("change_goal_button"),
            ) {
              Text("Change goal")
            }
            OutlinedButton(
              onClick = onStartOver,
              modifier = Modifier.weight(1f).testTag("start_over_button"),
            ) {
              Text("Start over")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RoadmapStatBox(
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun RoadmapDayCard(
  day: RoadmapDayUi,
  useMetricWeight: Boolean,
  onToggle: () -> Unit,
) {
  val icon =
    when (day.workoutType) {
      WorkoutDayType.PUSH,
      WorkoutDayType.PULL,
      WorkoutDayType.LEGS,
      WorkoutDayType.FULL_BODY -> Icons.Default.FitnessCenter
      WorkoutDayType.CARDIO -> Icons.Default.DirectionsRun
      WorkoutDayType.ACTIVE_RECOVERY -> Icons.Default.SelfImprovement
      WorkoutDayType.REST -> Icons.Default.Hotel
    }

  val expectedDisplay =
    if (useMetricWeight) "${String.format(Locale.US, "%.1f", day.expectedWeightKg)} kg"
    else "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(day.expectedWeightKg))} lb"

  Card(
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (day.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.surface
      ),
    border =
      BorderStroke(
        if (day.isCompleted) 1.5.dp else 1.dp,
        if (day.isCompleted) EmeraldMint else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = Modifier.fillMaxWidth().testTag("roadmap_day_${day.dayNumber}"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (day.isCompleted) EmeraldMint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = day.workoutType.label,
            tint = if (day.isCompleted) EmeraldMint else MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(10.dp).size(22.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Day ${day.dayNumber} • ${day.workoutType.label}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = day.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Expected: $expectedDisplay",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onToggle)
              .padding(6.dp)
              .testTag("day_checkbox_${day.dayNumber}"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector =
              if (day.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = if (day.isCompleted) "Completed" else "Mark day complete",
            tint = if (day.isCompleted) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(30.dp),
          )
        }
      }

      Text(
        text = day.repScheme,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      day.exercises.forEach { exercise ->
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(
            imageVector = Icons.Default.Bolt,
            contentDescription = null,
            tint = NeonPink,
            modifier = Modifier.padding(top = 2.dp).size(14.dp),
          )
          Text(exercise, style = MaterialTheme.typography.bodyMedium)
        }
      }

      if (!day.adaptationNote.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = day.adaptationNote,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
    }
  }
}
