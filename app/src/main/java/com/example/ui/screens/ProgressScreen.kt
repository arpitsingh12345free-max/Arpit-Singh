package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.models.ProgressPhotoUi
import com.example.services.HealthConnectManager
import com.example.services.TransformationCalculator
import com.example.ui.components.WeightTrendChart
import com.example.viewmodel.MainAppUiState
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProgressScreen(
  uiState: MainAppUiState,
  healthConnectManager: HealthConnectManager,
  onAddWeight: (Double, String) -> Unit,
  onDeleteWeight: (Long) -> Unit,
  onSavePhoto: (Uri, String) -> Unit,
  onDeletePhoto: (ProgressPhotoUi) -> Unit,
  onHealthPermissionsResult: (Set<String>) -> Unit,
  onRefreshHealthConnect: () -> Unit,
  onOpenPaywall: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val useMetric = uiState.profile?.useMetricWeight ?: true
  val unitLabel = if (useMetric) "kg" else "lb"

  var weightInput by remember { mutableStateOf("") }
  var noteInput by remember { mutableStateOf("") }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
      onResult = { uri ->
        if (uri != null) {
          onSavePhoto(uri, "Progress check-in")
        }
      },
    )

  val healthPermissionsLauncher =
    rememberLauncherForActivityResult(
      contract = healthConnectManager.createPermissionContract(),
      onResult = onHealthPermissionsResult,
    )

  val latestWeightKg =
    uiState.weightLogs.lastOrNull()?.weightKg ?: uiState.profile?.currentWeightKg ?: 70.0
  val targetWeightKg = uiState.profile?.targetWeightKg ?: latestWeightKg
  val latestDisplay =
    if (useMetric) "${String.format(Locale.US, "%.1f", latestWeightKg)} kg"
    else "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(latestWeightKg))} lb"

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Quick Stats Row
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          ProgressMetricCard(
            title = "Latest weight",
            value = latestDisplay,
            modifier = Modifier.weight(1f),
          )
          ProgressMetricCard(
            title = "Current streak",
            value = "${uiState.currentStreak} days",
            modifier = Modifier.weight(1f),
          )
          ProgressMetricCard(
            title = "Completed",
            value = "${uiState.completedDaysCount}/${uiState.totalDaysCount}",
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Weight Log Form
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("Log today's weight", style = MaterialTheme.typography.titleMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(
                value = weightInput,
                onValueChange = { weightInput = it },
                label = { Text("Weight ($unitLabel)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("weight_log_input"),
              )
              OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                modifier = Modifier.weight(1.2f),
              )
            }
            Button(
              onClick = {
                val parsed = weightInput.trim().toDoubleOrNull()
                if (parsed != null && parsed in 25.0..450.0) {
                  val kg = if (useMetric) parsed else TransformationCalculator.lbToKg(parsed)
                  onAddWeight(kg, noteInput.trim())
                  weightInput = ""
                  noteInput = ""
                }
              },
              enabled = weightInput.trim().toDoubleOrNull() != null,
              modifier = Modifier.fillMaxWidth().testTag("save_weight_button"),
            ) {
              Text("Save check-in")
            }
          }
        }
      }

      // Weight Trend Chart (Pro feature)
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
              Text("Weight trend chart", style = MaterialTheme.typography.titleMedium)
              if (!uiState.isPremium) {
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                  Text(
                    "PRO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }

            if (uiState.isPremium) {
              WeightTrendChart(
                entries = uiState.weightLogs,
                targetWeightKg = targetWeightKg,
                useMetricWeight = useMetric,
              )
            } else {
              Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Default.Lock, contentDescription = "Pro chart", tint = MaterialTheme.colorScheme.primary)
                Text(
                  "Unlock Kinetic 210 Pro to view your interactive weight curve against your target goal.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = onOpenPaywall) { Text("Unlock weight chart") }
              }
            }
          }
        }
      }

      // Health Connect Card (Pro feature)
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
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Health Connect sync", style = MaterialTheme.typography.titleMedium)
              }
              if (!uiState.isPremium) {
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                  Text(
                    "PRO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }

            if (!uiState.isPremium) {
              Text(
                "Sync today's steps and two-way weight entries directly with Android Health Connect.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              OutlinedButton(onClick = onOpenPaywall) { Text("Unlock Health Connect sync") }
            } else {
              val health = uiState.healthSnapshot
              if (health.hasPermissions) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                      Text("Today's steps: ${health.todaySteps}", style = MaterialTheme.typography.titleSmall)
                      val syncedWeightStr =
                        health.latestWeightKg?.let { w ->
                          if (useMetric) "${String.format(Locale.US, "%.1f", w)} kg"
                          else "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(w))} lb"
                        } ?: "No recent weight"
                      Text(
                        "Health Connect weight: $syncedWeightStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  IconButton(onClick = onRefreshHealthConnect) {
                    Icon(Icons.Default.Sync, contentDescription = "Refresh Health Connect")
                  }
                }
              } else {
                Text(
                  text = health.statusMessage.ifBlank {
                    "Connect Android Health Connect to read daily steps and sync weight."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                  onClick = {
                    if (health.sdkAvailable) {
                      healthPermissionsLauncher.launch(healthConnectManager.requiredPermissions)
                    }
                  },
                  enabled = health.sdkAvailable,
                ) {
                  Text(if (health.sdkAvailable) "Grant Health Connect access" else "Health Connect unavailable")
                }
              }
            }
          }
        }
      }

      // Local Progress Photos (Zero-Permission Photo Picker)
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text("Progress photos (offline)", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Stored privately inside this app on your device.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              OutlinedButton(
                onClick = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                modifier = Modifier.testTag("add_progress_photo_button"),
              ) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add")
              }
            }

            if (uiState.progressPhotos.isEmpty()) {
              Text(
                "No check-in photos yet. Tap Add to choose a photo with the system Photo Picker.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.progressPhotos, key = { it.id }) { photo ->
                  Column(
                    modifier = Modifier.width(126.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Box {
                      AsyncImage(
                        model = File(photo.filePath),
                        contentDescription = photo.caption,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(126.dp).clip(MaterialTheme.shapes.small),
                      )
                      IconButton(
                        onClick = { onDeletePhoto(photo) },
                        modifier = Modifier.align(Alignment.TopEnd),
                      ) {
                        Icon(
                          Icons.Default.Delete,
                          contentDescription = "Delete photo",
                          tint = MaterialTheme.colorScheme.error,
                        )
                      }
                    }
                    Text(
                      text =
                        LocalDate.ofEpochDay(photo.epochDay)
                          .format(DateTimeFormatter.ofPattern("MMM d", Locale.US)),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Recent weight entries
      if (uiState.weightLogs.isNotEmpty()) {
        item {
          Text("Recent weight entries", style = MaterialTheme.typography.titleMedium)
        }
        items(uiState.weightLogs.reversed().take(10), key = { it.id }) { entry ->
          val wDisplay =
            if (useMetric) "${String.format(Locale.US, "%.1f", entry.weightKg)} kg"
            else "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(entry.weightKg))} lb"
          Card(
            shape = MaterialTheme.shapes.small,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(wDisplay, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                  "${LocalDate.ofEpochDay(entry.epochDay)} • ${entry.note}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (uiState.weightLogs.size > 1) {
                IconButton(onClick = { onDeleteWeight(entry.id) }) {
                  Icon(Icons.Default.Delete, contentDescription = "Delete weight entry")
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProgressMetricCard(
  title: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(modifier = Modifier.height(4.dp))
      Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
  }
}
