package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonPink
import com.example.viewmodel.MainAppUiState
import kotlin.math.roundToInt

@Composable
fun NutritionScreen(
  uiState: MainAppUiState,
  onAdjustWater: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val plan = uiState.caloriePlan
  val profile = uiState.profile
  val waterGoalGlasses = ((plan?.waterLiters ?: 2.5) / 0.25).roundToInt().coerceAtLeast(8)
  val waterFraction = (uiState.waterGlassesToday.toFloat() / waterGoalGlasses.toFloat()).coerceIn(0f, 1f)

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Box(
          modifier = Modifier.fillMaxWidth().height(150.dp).clip(MaterialTheme.shapes.large)
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_nutrition_banner_1797018804883),
            contentDescription = "Fresh balanced athletic nutrition banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.08f), Color(0xFF0A1436).copy(alpha = 0.84f))
                  )
                )
                .padding(18.dp),
            contentAlignment = Alignment.BottomStart,
          ) {
            Column {
              Text(
                text = "Daily fuel & hydration",
                style = MaterialTheme.typography.headlineMedium,
                color = ElectricCyan,
              )
              Text(
                text = "${profile?.eatingStyle?.label ?: "Balanced"} sample day tailored to your target",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
              )
            }
          }
        }
      }

      if (plan != null) {
        item {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroTargetCard(
              label = "Daily calories",
              value = "${plan.dailyCalories}",
              unit = "kcal",
              accent = ElectricCyan,
              icon = Icons.Default.LocalFireDepartment,
              modifier = Modifier.weight(1f),
            )
            MacroTargetCard(
              label = "Protein goal",
              value = "${plan.proteinGrams}",
              unit = "grams",
              accent = NeonPink,
              icon = Icons.Default.Restaurant,
              modifier = Modifier.weight(1f),
            )
            MacroTargetCard(
              label = "Water goal",
              value = "${plan.waterLiters}",
              unit = "liters",
              accent = MaterialTheme.colorScheme.primary,
              icon = Icons.Default.LocalDrink,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Interactive hydration tracker
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text("Today's water tracker", style = MaterialTheme.typography.titleMedium)
                Text(
                  text = "${uiState.waterGlassesToday} / $waterGoalGlasses glasses (250 ml)",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalIconButton(onClick = { onAdjustWater(-1) }) {
                  Icon(Icons.Default.Remove, contentDescription = "Remove glass")
                }
                FilledTonalIconButton(onClick = { onAdjustWater(1) }) {
                  Icon(Icons.Default.Add, contentDescription = "Add glass")
                }
              }
            }
            LinearProgressIndicator(
              progress = { waterFraction },
              color = ElectricCyan,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
            )
          }
        }
      }

      item {
        Text(
          text = "Sample day (${profile?.eatingStyle?.label ?: "Balanced"})",
          style = MaterialTheme.typography.titleMedium,
        )
      }

      items(uiState.sampleMeals) { meal ->
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                  text = meal.slot,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text = "${meal.calories} kcal • ${meal.proteinGrams}g protein",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Text(meal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
              meal.details,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MacroTargetCard(
  label: String,
  value: String,
  unit: String,
  accent: Color,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
      Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
