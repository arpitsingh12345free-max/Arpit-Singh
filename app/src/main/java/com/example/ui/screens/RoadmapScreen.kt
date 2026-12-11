package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.models.RoadmapDayUi
import com.example.models.WorkoutDayType
import com.example.services.TransformationCalculator
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.SignalYellow
import com.example.viewmodel.MainAppUiState
import java.util.Locale

@Composable
fun RoadmapScreen(
  uiState: MainAppUiState,
  onSelectWeek: (Int) -> Unit,
  onToggleDay: (RoadmapDayUi) -> Unit,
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

  val overallFraction =
    if (uiState.totalDaysCount > 0) uiState.completedDaysCount.toFloat() / uiState.totalDaysCount.toFloat()
    else 0f

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero summary card
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = CobaltBlue),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = uiState.profile?.goal?.label ?: "Kinetic 210",
                  style = MaterialTheme.typography.headlineMedium,
                  color = Color.White,
                )
                Text(
                  text = "${uiState.completedDaysCount} of ${uiState.totalDaysCount} days complete",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.85f),
                )
              }
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = SignalYellow,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = "Streak",
                    tint = Color(0xFF0F172A),
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "${uiState.currentStreak}d streak",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.testTag("streak_badge"),
                  )
                }
              }
            }
            Spacer(modifier = Modifier.height(14.dp))
            LinearProgressIndicator(
              progress = { overallFraction.coerceIn(0f, 1f) },
              color = SignalYellow,
              trackColor = Color.White.copy(alpha = 0.22f),
              modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
            )
          }
        }
      }

      // Week Selector Strip
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Select week", style = MaterialTheme.typography.titleSmall)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(weekList) { week ->
              val isSelected = week == selectedWeek
              val isLocked = !uiState.isPremium && week > 4
              Surface(
                shape = RoundedCornerShape(14.dp),
                color =
                  when {
                    isSelected -> CobaltBlue
                    isLocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    else -> MaterialTheme.colorScheme.surface
                  },
                border =
                  if (isSelected) null
                  else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clickable {
                      if (isLocked) onOpenPaywall() else onSelectWeek(week)
                    }
                    .testTag("week_pill_$week"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "W$week",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) SignalYellow else MaterialTheme.colorScheme.onSurface,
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
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Text(
                    text = "${firstDayOfWeek.phase.label} Phase",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Text(
                  text = "Week $selectedWeek target: $expectedDisplay",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Text(
                text =
                  if (firstDayOfWeek.isDeloadWeek) firstDayOfWeek.phase.deloadGuidance
                  else firstDayOfWeek.phase.repGuidance,
                style = MaterialTheme.typography.bodyMedium,
              )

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
          if (day.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
          else MaterialTheme.colorScheme.surface
      ),
    border =
      if (day.isCompleted) BorderStroke(1.5.dp, EmeraldMint) else null,
    modifier = Modifier.fillMaxWidth().testTag("roadmap_day_${day.dayNumber}"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (day.isCompleted) EmeraldMint.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primaryContainer,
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
            tint = SignalYellow,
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
