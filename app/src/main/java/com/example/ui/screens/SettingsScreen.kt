package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.models.AppThemeMode
import com.example.models.ReminderSettings
import com.example.ui.theme.CoralAlert
import com.example.viewmodel.MainAppUiState
import java.util.Locale

@Composable
fun SettingsScreen(
  uiState: MainAppUiState,
  onUpdateTheme: (AppThemeMode) -> Unit,
  onUpdateUnits: (Boolean, Boolean) -> Unit,
  onUpdateReminders: (ReminderSettings) -> Unit,
  onExportCsv: (android.net.Uri) -> Unit,
  onDeleteAllData: () -> Unit,
  onOpenPaywall: () -> Unit,
  onRestorePurchases: () -> Unit,
  onOpenDisclaimer: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onOpenAbout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showDeleteDialog by remember { mutableStateOf(false) }
  var pendingReminderAction by remember { mutableStateOf<(() -> Unit)?>(null) }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission(),
      onResult = { granted ->
        if (granted) {
          pendingReminderAction?.invoke()
        }
        pendingReminderAction = null
      },
    )

  val csvCreateLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/csv"),
      onResult = { uri ->
        if (uri != null) {
          onExportCsv(uri)
        }
      },
    )

  fun runWithNotificationPermission(action: () -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      if (!granted) {
        pendingReminderAction = action
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        return
      }
    }
    action()
  }

  val reminders = uiState.reminderSettings
  val profile = uiState.profile

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Pro Card
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
          border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text(
                text = if (uiState.isPremium) "Kinetic 210 Pro active" else "Upgrade to Kinetic 210 Pro",
                style = MaterialTheme.typography.titleLarge,
              )
            }
            Text(
              text =
                if (uiState.isPremium) {
                  "You have full access to your 210–728 day roadmap, weight chart, Health Connect sync, and widget."
                } else {
                  "Unlock Weeks 5+, weight trend chart, Health Connect sync, and live home screen widget."
                },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              if (!uiState.isPremium) {
                Button(
                  onClick = onOpenPaywall,
                  modifier = Modifier.testTag("settings_unlock_pro_button"),
                ) {
                  Text("View Pro plans")
                }
              }
              OutlinedButton(onClick = onRestorePurchases) {
                Text("Restore purchases")
              }
            }
          }
        }
      }

      // Reminders Card
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("Daily local reminders", style = MaterialTheme.typography.titleMedium)
            }

            ReminderRow(
              title = "Workout reminder",
              timeText = String.format(Locale.US, "%02d:%02d", reminders.workoutHour, reminders.workoutMinute),
              enabled = reminders.workoutEnabled,
              onToggle = { enable ->
                if (enable) {
                  runWithNotificationPermission {
                    onUpdateReminders(reminders.copy(workoutEnabled = true))
                  }
                } else {
                  onUpdateReminders(reminders.copy(workoutEnabled = false))
                }
              },
              onPickTime = {
                TimePickerDialog(
                  context,
                  { _, h, m ->
                    runWithNotificationPermission {
                      onUpdateReminders(reminders.copy(workoutEnabled = true, workoutHour = h, workoutMinute = m))
                    }
                  },
                  reminders.workoutHour,
                  reminders.workoutMinute,
                  true,
                ).show()
              },
            )

            ReminderRow(
              title = "Meal & hydration reminder",
              timeText = String.format(Locale.US, "%02d:%02d", reminders.mealHour, reminders.mealMinute),
              enabled = reminders.mealEnabled,
              onToggle = { enable ->
                if (enable) {
                  runWithNotificationPermission {
                    onUpdateReminders(reminders.copy(mealEnabled = true))
                  }
                } else {
                  onUpdateReminders(reminders.copy(mealEnabled = false))
                }
              },
              onPickTime = {
                TimePickerDialog(
                  context,
                  { _, h, m ->
                    runWithNotificationPermission {
                      onUpdateReminders(reminders.copy(mealEnabled = true, mealHour = h, mealMinute = m))
                    }
                  },
                  reminders.mealHour,
                  reminders.mealMinute,
                  true,
                ).show()
              },
            )
          }
        }
      }

      // Appearance & Units
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Appearance & units", style = MaterialTheme.typography.titleMedium)

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              AppThemeMode.entries.forEachIndexed { idx, mode ->
                SegmentedButton(
                  selected = uiState.themeMode == mode,
                  onClick = { onUpdateTheme(mode) },
                  shape = SegmentedButtonDefaults.itemShape(idx, AppThemeMode.entries.size),
                ) {
                  Text(mode.label)
                }
              }
            }

            if (profile != null) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Weight units", style = MaterialTheme.typography.bodyMedium)
                SingleChoiceSegmentedButtonRow {
                  SegmentedButton(
                    selected = profile.useMetricWeight,
                    onClick = { onUpdateUnits(profile.useMetricHeight, true) },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                  ) { Text("kg") }
                  SegmentedButton(
                    selected = !profile.useMetricWeight,
                    onClick = { onUpdateUnits(profile.useMetricHeight, false) },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                  ) { Text("lb") }
                }
              }
            }
          }
        }
      }

      // Data & Privacy Controls
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Your data (100% offline)", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
              onClick = { csvCreateLauncher.launch("kinetic210_export.csv") },
              modifier = Modifier.fillMaxWidth().testTag("export_csv_button"),
            ) {
              Icon(Icons.Default.Download, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Export roadmap & weight log (CSV)")
            }
            OutlinedButton(
              onClick = { showDeleteDialog = true },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralAlert),
              modifier = Modifier.fillMaxWidth().testTag("delete_all_data_button"),
            ) {
              Icon(Icons.Default.DeleteForever, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Delete all my data")
            }
          }
        }
      }

      // Legal & Info Links
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column {
            SettingsLinkRow(
              icon = Icons.Default.LocalHospital,
              title = "Medical disclaimer",
              onClick = onOpenDisclaimer,
            )
            SettingsLinkRow(
              icon = Icons.Default.PrivacyTip,
              title = "Privacy policy",
              onClick = onOpenPrivacy,
            )
            SettingsLinkRow(
              icon = Icons.Default.Info,
              title = "About Kinetic 210",
              onClick = onOpenAbout,
            )
          }
        }
      }
    }
  }

  if (showDeleteDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = { Text("Delete all local data?") },
      text = {
        Text(
          "This permanently deletes your profile, roadmap progress, weight logs, locally stored photos, and reminder settings from this device."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteDialog = false
            onDeleteAllData()
          },
          colors = ButtonDefaults.buttonColors(containerColor = CoralAlert),
        ) {
          Text("Delete everything")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun ReminderRow(
  title: String,
  timeText: String,
  enabled: Boolean,
  onToggle: (Boolean) -> Unit,
  onPickTime: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).clickable(onClick = onPickTime)) {
      Text(title, style = MaterialTheme.typography.titleSmall)
      Text(
        text = "Tap time to adjust: $timeText",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }
    Switch(checked = enabled, onCheckedChange = onToggle)
  }
}

@Composable
private fun SettingsLinkRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    Spacer(modifier = Modifier.width(12.dp))
    Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
  }
}
