package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.services.BillingUiState
import com.example.ui.components.AmbientCyberBackground
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.NeonPink

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallScreen(
  billingState: BillingUiState,
  isPremium: Boolean,
  onBack: () -> Unit,
  onSubscribe: (Activity, String) -> Unit,
  onRestorePurchases: () -> Unit,
) {
  val activity = LocalContext.current as? Activity
  var selectedProductId by remember { mutableStateOf(BillingUiState.PRODUCT_YEARLY) }

  AmbientCyberBackground {
    Scaffold(
      containerColor = Color.Transparent,
      contentColor = MaterialTheme.colorScheme.onBackground,
      topBar = {
        TopAppBar(
          colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
          title = { Text("KINETIC 210 PRO", style = MaterialTheme.typography.headlineSmall) },
          navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.testTag("paywall_back_button")) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          },
        )
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = 620.dp)
              .verticalScroll(rememberScrollState())
              .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                  text = "GO THE FULL 210–728 DAY DISTANCE",
                  style = MaterialTheme.typography.headlineMedium,
                )
              }
              Text(
                text = "Weeks 1–4, BMI assessment, and tips are always free. Upgrade to Pro to unlock your complete multi-phase journey.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          val benefits =
            listOf(
              "Complete Weeks 5 through 104 across Build, Intensify, and Peak phases",
              "Interactive weight trend line chart against your goal line",
              "Live Android Home Screen Widget with today's workout & streak",
              "Two-way Health Connect steps & weight synchronization",
            )

          Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Included in Pro", style = MaterialTheme.typography.titleMedium)
              benefits.forEach { item ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldMint)
                  Text(item, style = MaterialTheme.typography.bodyMedium)
                }
              }
            }
          }

          if (isPremium) {
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Your Kinetic 210 Pro subscription is active.",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(16.dp),
              )
            }
          } else {
            billingState.plans.forEach { plan ->
              val selected = selectedProductId == plan.productId
              Card(
                shape = MaterialTheme.shapes.medium,
                colors =
                  CardDefaults.cardColors(
                    containerColor =
                      if (selected) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surface
                  ),
                border =
                  BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                  ),
                modifier = Modifier.fillMaxWidth().clickable { selectedProductId = plan.productId },
              ) {
                Row(
                  modifier = Modifier.padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Text(plan.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                      if (plan.badge != null) {
                        Surface(shape = RoundedCornerShape(6.dp), color = NeonPink) {
                          Text(
                            plan.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                          )
                        }
                      }
                    }
                    Text(
                      plan.periodLabel,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(
                    text = plan.formattedPrice,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }

            if (!billingState.statusMessage.isNullOrBlank()) {
              Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = billingState.statusMessage,
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            Button(
              onClick = { activity?.let { onSubscribe(it, selectedProductId) } },
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("subscribe_pro_button"),
            ) {
              Text("Continue with Google Play", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
              onClick = onRestorePurchases,
              modifier = Modifier.fillMaxWidth().testTag("restore_purchases_button"),
            ) {
              Text("Restore purchases")
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoDocumentScreen(
  title: String,
  sections: List<Pair<String, String>>,
  onBack: () -> Unit,
) {
  AmbientCyberBackground {
    Scaffold(
      containerColor = Color.Transparent,
      contentColor = MaterialTheme.colorScheme.onBackground,
      topBar = {
        TopAppBar(
          colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
          title = { Text(title.uppercase(), style = MaterialTheme.typography.headlineSmall) },
          navigationIcon = {
            IconButton(onClick = onBack) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          },
        )
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = 640.dp)
              .verticalScroll(rememberScrollState())
              .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          sections.forEach { (heading, body) ->
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(heading, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }
    }
  }
}

fun medicalDisclaimerSections(): List<Pair<String, String>> =
  listOf(
    "Educational fitness guidance only" to
      "Kinetic 210 provides structured workout templates and general nutrition estimates based on standard equations (BMI and Mifflin-St Jeor). It is not a medical device and does not diagnose, treat, cure, or prevent any condition.",
    "Consult a clinician when needed" to
      "Check with a doctor or qualified healthcare professional before starting an exercise or calorie plan, especially if your BMI is under 16 or 30+, if you are pregnant, recovering from injury, or managing a chronic medical condition.",
    "Safe pace guardrails" to
      "Kinetic 210 enforces gradual timelines (minimum 210 days) and blocks extreme deficits or rapid weight-change paces. Stop any movement that causes sharp pain.",
  )

fun privacyPolicySections(): List<Pair<String, String>> =
  listOf(
    "Offline-first by design" to
      "Kinetic 210 does not require an account and stores your profile, workout roadmap, weight logs, and selected progress photos exclusively on your device.",
    "Minimal permissions" to
      "Progress photos use the zero-permission Android Photo Picker. Notification permission is requested only when you enable workout or meal reminders. Health Connect permissions (steps read, weight read/write) are optional and requested only when you tap sync.",
    "Full user control" to
      "You can export your complete roadmap and weight log to CSV or permanently erase all stored local data anytime from Settings.",
  )

fun aboutSections(): List<Pair<String, String>> =
  listOf(
    "Kinetic 210 • Version ${BuildConfig.VERSION_NAME}" to
      "Kinetic 210 turns long-term 210 to 728 day body-transformation goals into approachable 7-day blocks across four progressive phases: Foundation, Build, Intensify, and Peak—with scheduled deload weeks every 4th week.",
    "Built for consistency" to
      "No crash diets, no account lock-in, and no guesswork. Log check-ins, use the built-in rest timer, celebrate streaks, and keep your plan right on your home screen.",
  )
