package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AmbientCyberBackground
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.screens.InfoDocumentScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.OnboardingFlowScreen
import com.example.ui.screens.PaywallScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.aboutSections
import com.example.ui.screens.medicalDisclaimerSections
import com.example.ui.screens.privacyPolicySections
import com.example.ui.theme.KineticTheme
import com.example.viewmodel.KineticViewModel
import kotlinx.serialization.Serializable

@Serializable object RouteHome

@Serializable object RoutePaywall

@Serializable object RouteDisclaimer

@Serializable object RoutePrivacy

@Serializable object RouteAbout

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { Kinetic210Root() }
  }
}

private data class NavTab(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Kinetic210Root(viewModel: KineticViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val draft by viewModel.onboardingDraft.collectAsStateWithLifecycle()
  val isEditingGoal by viewModel.isEditingGoal.collectAsStateWithLifecycle()
  val restTimer by viewModel.restTimer.collectAsStateWithLifecycle()
  val billingState by viewModel.billingState.collectAsStateWithLifecycle()
  val confettiBurst by viewModel.confettiBurst.collectAsStateWithLifecycle()
  val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val navController = rememberNavController()

  val combinedSnackbar = snackbarMsg ?: billingState.statusMessage
  LaunchedEffect(combinedSnackbar) {
    if (!combinedSnackbar.isNullOrBlank()) {
      snackbarHostState.showSnackbar(combinedSnackbar)
      viewModel.clearSnackbar()
    }
  }

  KineticTheme(themeMode = uiState.themeMode) {
    if (!uiState.isLoaded) {
      AmbientCyberBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      }
      return@KineticTheme
    }

    NavHost(navController = navController, startDestination = RouteHome) {
      composable<RouteHome> {
        if (!uiState.onboardingComplete || isEditingGoal) {
          OnboardingFlowScreen(
            draft = draft,
            isEditingGoal = isEditingGoal,
            onTapChargeCore = viewModel::tapChargeCore,
            onStartFromWelcome = viewModel::startFromWelcome,
            onStepChange = viewModel::updateOnboardingStep,
            onCancelGoalEdit = viewModel::cancelGoalEdit,
            onDetailsChange = viewModel::updateDetails,
            onGoalChange = viewModel::updateGoal,
            onTargetWeightChange = viewModel::updateTargetWeight,
            onEatingStyleChange = viewModel::updateEatingStyle,
            onLocationChange = viewModel::updateTrainingLocation,
            onToggleInjury = viewModel::toggleInjury,
            onTimelineChange = viewModel::updateTimelineDays,
            onJumpToSafeMinimum = viewModel::jumpToSafeMinimumDays,
            onGenerateRoadmap = viewModel::generateAndSaveRoadmap,
            onOpenDisclaimer = { navController.navigate(RouteDisclaimer) },
          )
        } else {
          var selectedTab by rememberSaveable { mutableIntStateOf(0) }
          val tabs =
            listOf(
              NavTab("Roadmap", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "tab_roadmap"),
              NavTab("Fuel", Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "tab_fuel"),
              NavTab("Progress", Icons.Filled.ShowChart, Icons.Outlined.ShowChart, "tab_progress"),
              NavTab("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "tab_settings"),
            )

          AmbientCyberBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
              val useRail = maxWidth >= 600.dp

              Scaffold(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                  TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                      Text(
                        text = "KINETIC 210",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    },
                  )
                },
                bottomBar = {
                  if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)) {
                      tabs.forEachIndexed { index, tab ->
                        val selected = selectedTab == index
                        NavigationBarItem(
                          selected = selected,
                          onClick = { selectedTab = index },
                          icon = {
                            Icon(
                              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                              contentDescription = tab.label,
                            )
                          },
                          label = { Text(tab.label) },
                          modifier = Modifier.testTag(tab.testTag),
                        )
                      }
                    }
                  }
                },
              ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                  if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)) {
                      tabs.forEachIndexed { index, tab ->
                        val selected = selectedTab == index
                        NavigationRailItem(
                          selected = selected,
                          onClick = { selectedTab = index },
                          icon = {
                            Icon(
                              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                              contentDescription = tab.label,
                            )
                          },
                          label = { Text(tab.label) },
                          modifier = Modifier.testTag(tab.testTag),
                        )
                      }
                    }
                  }

                  Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (selectedTab) {
                      0 ->
                        RoadmapScreen(
                          uiState = uiState,
                          restTimer = restTimer,
                          onStartRestTimer = viewModel::startRestTimer,
                          onSelectWeek = viewModel::selectWeek,
                          onJumpToCurrentWeek = viewModel::jumpToCurrentUncompletedWeek,
                          onToggleDay = viewModel::toggleDayCompleted,
                          onChangeGoal = viewModel::editGoalFromRoadmap,
                          onStartOver = viewModel::startOverToWelcome,
                          onOpenPaywall = { navController.navigate(RoutePaywall) },
                        )
                      1 ->
                        NutritionScreen(
                          uiState = uiState,
                          onAdjustWater = viewModel::adjustWaterGlasses,
                        )
                      2 ->
                        ProgressScreen(
                          uiState = uiState,
                          healthConnectManager = viewModel.healthConnectManager,
                          onAddWeight = viewModel::addWeightEntry,
                          onDeleteWeight = viewModel::deleteWeightEntry,
                          onSavePhoto = viewModel::saveProgressPhoto,
                          onDeletePhoto = viewModel::deleteProgressPhoto,
                          onHealthPermissionsResult = viewModel::onHealthConnectPermissionsResult,
                          onRefreshHealthConnect = viewModel::refreshHealthConnect,
                          onOpenPaywall = { navController.navigate(RoutePaywall) },
                        )
                      else ->
                        SettingsScreen(
                          uiState = uiState,
                          onUpdateTheme = viewModel::updateThemeMode,
                          onUpdateUnits = viewModel::toggleUnitPreferences,
                          onUpdateReminders = viewModel::updateReminderSettings,
                          onExportCsv = viewModel::exportCsvToUri,
                          onDeleteAllData = viewModel::deleteAllData,
                          onOpenPaywall = { navController.navigate(RoutePaywall) },
                          onRestorePurchases = viewModel::restorePurchases,
                          onOpenDisclaimer = { navController.navigate(RouteDisclaimer) },
                          onOpenPrivacy = { navController.navigate(RoutePrivacy) },
                          onOpenAbout = { navController.navigate(RouteAbout) },
                        )
                    }
                  }
                }
              }

              ConfettiBurstOverlay(
                burst = confettiBurst,
                onFinished = viewModel::dismissConfetti,
              )
            }
          }
        }
      }

      composable<RoutePaywall> {
        PaywallScreen(
          billingState = billingState,
          isPremium = uiState.isPremium,
          onBack = { navController.popBackStack() },
          onSubscribe = viewModel::launchPurchase,
          onRestorePurchases = viewModel::restorePurchases,
        )
      }

      composable<RouteDisclaimer> {
        InfoDocumentScreen(
          title = "Medical disclaimer",
          sections = medicalDisclaimerSections(),
          onBack = { navController.popBackStack() },
        )
      }

      composable<RoutePrivacy> {
        InfoDocumentScreen(
          title = "Privacy policy",
          sections = privacyPolicySections(),
          onBack = { navController.popBackStack() },
        )
      }

      composable<RouteAbout> {
        InfoDocumentScreen(
          title = "About Kinetic 210",
          sections = aboutSections(),
          onBack = { navController.popBackStack() },
        )
      }
    }
  }
}
