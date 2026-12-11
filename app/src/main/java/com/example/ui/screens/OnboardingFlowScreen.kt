package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.models.ActivityLevel
import com.example.models.BmiCategory
import com.example.models.EatingStyle
import com.example.models.FitnessGoal
import com.example.models.InjuryArea
import com.example.models.Sex
import com.example.models.TrainingLocation
import com.example.services.TransformationCalculator
import com.example.ui.components.BmiSlidingGauge
import com.example.ui.components.OnboardingStepBar
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.SignalYellow
import com.example.viewmodel.OnboardingDraft
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingFlowScreen(
  draft: OnboardingDraft,
  onStepChange: (Int) -> Unit,
  onDetailsChange: (
    age: Int?,
    sex: Sex?,
    heightCm: Double?,
    weightKg: Double?,
    useMetricHeight: Boolean?,
    useMetricWeight: Boolean?,
    activityLevel: ActivityLevel?,
    disclaimerAccepted: Boolean?,
  ) -> Unit,
  onGoalChange: (FitnessGoal) -> Unit,
  onTargetWeightChange: (Double) -> Unit,
  onEatingStyleChange: (EatingStyle) -> Unit,
  onLocationChange: (TrainingLocation) -> Unit,
  onToggleInjury: (InjuryArea) -> Unit,
  onTimelineChange: (Int) -> Unit,
  onJumpToSafeMinimum: () -> Unit,
  onGenerateRoadmap: () -> Unit,
  onOpenDisclaimer: () -> Unit,
) {
  if (draft.step in 1..3) {
    BackHandler { onStepChange(draft.step - 1) }
  }

  Scaffold(
    topBar = {
      if (draft.step < 4) {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = SignalYellow,
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "KINETIC 210",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          },
          navigationIcon = {
            if (draft.step > 0) {
              IconButton(
                onClick = { onStepChange(draft.step - 1) },
                modifier = Modifier.testTag("onboarding_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Previous step",
                )
              }
            }
          },
          actions = {
            TextButton(onClick = onOpenDisclaimer) {
              Text("Safety info")
            }
          },
        )
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 620.dp)
      ) {
        if (draft.step < 4) {
          OnboardingStepBar(
            currentStep = draft.step,
            totalSteps = 4,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
          )
        }

        AnimatedContent(
          targetState = draft.step,
          transitionSpec = {
            if (targetState > initialState) {
              (slideInHorizontally { it / 3 } + fadeIn(tween(260))) togetherWith
                (slideOutHorizontally { -it / 3 } + fadeOut(tween(200)))
            } else {
              (slideInHorizontally { -it / 3 } + fadeIn(tween(260))) togetherWith
                (slideOutHorizontally { it / 3 } + fadeOut(tween(200)))
            }
          },
          label = "onboarding_step_transition",
          modifier = Modifier.fillMaxSize(),
        ) { step ->
          when (step) {
            0 ->
              DetailsStep(
                draft = draft,
                onDetailsChange = onDetailsChange,
                onOpenDisclaimer = onOpenDisclaimer,
                onContinue = { onStepChange(1) },
              )
            1 ->
              BmiRevealStep(
                draft = draft,
                onContinue = { onStepChange(2) },
              )
            2 ->
              GoalLifestyleStep(
                draft = draft,
                onGoalChange = onGoalChange,
                onTargetWeightChange = onTargetWeightChange,
                onEatingStyleChange = onEatingStyleChange,
                onLocationChange = onLocationChange,
                onToggleInjury = onToggleInjury,
                onContinue = { onStepChange(3) },
              )
            3 ->
              TimelineStep(
                draft = draft,
                onTimelineChange = onTimelineChange,
                onJumpToSafeMinimum = onJumpToSafeMinimum,
                onContinue = onGenerateRoadmap,
              )
            else -> GeneratingRoadmapStep(goal = draft.goal, totalDays = draft.totalDays)
          }
        }
      }
    }
  }
}

@Composable
private fun DetailsStep(
  draft: OnboardingDraft,
  onDetailsChange: (
    age: Int?,
    sex: Sex?,
    heightCm: Double?,
    weightKg: Double?,
    useMetricHeight: Boolean?,
    useMetricWeight: Boolean?,
    activityLevel: ActivityLevel?,
    disclaimerAccepted: Boolean?,
  ) -> Unit,
  onOpenDisclaimer: () -> Unit,
  onContinue: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Hero Banner
    Box(
      modifier = Modifier.fillMaxWidth().height(152.dp).clip(MaterialTheme.shapes.large)
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_kinetic_hero_1797018805439),
        contentDescription = "Kinetic 210 athletic transformation banner",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(Color.Black.copy(alpha = 0.12f), Color(0xFF0A1436).copy(alpha = 0.85f))
              )
            )
            .padding(18.dp),
        contentAlignment = Alignment.BottomStart,
      ) {
        Column {
          Text(
            text = "Build your 210+ day blueprint",
            style = MaterialTheme.typography.headlineMedium,
            color = SignalYellow,
          )
          Text(
            text = "Offline-first training, realistic nutrition, zero account needed.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
          )
        }
      }
    }

    // Sex & Age
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("About you", style = MaterialTheme.typography.titleMedium)

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          Sex.entries.forEachIndexed { index, sex ->
            SegmentedButton(
              selected = draft.sex == sex,
              onClick = { onDetailsChange(null, sex, null, null, null, null, null, null) },
              shape = SegmentedButtonDefaults.itemShape(index = index, count = Sex.entries.size),
            ) {
              Text(sex.label)
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Age", style = MaterialTheme.typography.bodyLarge)
          Text(
            text = "${draft.age} years",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Slider(
          value = draft.age.toFloat(),
          onValueChange = { onDetailsChange(it.roundToInt(), null, null, null, null, null, null, null) },
          valueRange = 16f..80f,
          modifier = Modifier.testTag("age_slider"),
        )
      }
    }

    // Height with cm / ft-in toggle
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Height", style = MaterialTheme.typography.titleMedium)
          SingleChoiceSegmentedButtonRow {
            SegmentedButton(
              selected = draft.useMetricHeight,
              onClick = { onDetailsChange(null, null, null, null, true, null, null, null) },
              shape = SegmentedButtonDefaults.itemShape(0, 2),
            ) { Text("cm") }
            SegmentedButton(
              selected = !draft.useMetricHeight,
              onClick = { onDetailsChange(null, null, null, null, false, null, null, null) },
              shape = SegmentedButtonDefaults.itemShape(1, 2),
            ) { Text("ft / in") }
          }
        }

        val heightText =
          if (draft.useMetricHeight) {
            "${draft.heightCm.roundToInt()} cm"
          } else {
            val (ft, inches) = TransformationCalculator.cmToFeetInches(draft.heightCm)
            "$ft ft $inches in"
          }
        Text(
          text = heightText,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Slider(
          value = draft.heightCm.toFloat(),
          onValueChange = { onDetailsChange(null, null, it.toDouble(), null, null, null, null, null) },
          valueRange = 135f..215f,
          modifier = Modifier.testTag("height_slider"),
        )
      }
    }

    // Weight with kg / lb toggle
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Current weight", style = MaterialTheme.typography.titleMedium)
          SingleChoiceSegmentedButtonRow {
            SegmentedButton(
              selected = draft.useMetricWeight,
              onClick = { onDetailsChange(null, null, null, null, null, true, null, null) },
              shape = SegmentedButtonDefaults.itemShape(0, 2),
            ) { Text("kg") }
            SegmentedButton(
              selected = !draft.useMetricWeight,
              onClick = { onDetailsChange(null, null, null, null, null, false, null, null) },
              shape = SegmentedButtonDefaults.itemShape(1, 2),
            ) { Text("lb") }
          }
        }

        val weightText =
          if (draft.useMetricWeight) {
            "${String.format(Locale.US, "%.1f", draft.weightKg)} kg"
          } else {
            "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(draft.weightKg))} lb"
          }
        Text(
          text = weightText,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Slider(
          value = draft.weightKg.toFloat(),
          onValueChange = {
            val rounded = (it * 2f).roundToInt() / 2.0
            onDetailsChange(null, null, null, rounded, null, null, null, null)
          },
          valueRange = 40f..180f,
          modifier = Modifier.testTag("weight_slider"),
        )
      }
    }

    // Activity level
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Weekly activity level", style = MaterialTheme.typography.titleMedium)
        ActivityLevel.entries.forEach { level ->
          val selected = draft.activityLevel == level
          Surface(
            shape = MaterialTheme.shapes.small,
            color =
              if (selected) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
            modifier =
              Modifier.fillMaxWidth().clickable {
                onDetailsChange(null, null, null, null, null, null, level, null)
              },
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(level.label, style = MaterialTheme.typography.titleSmall)
                Text(
                  level.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (selected) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Selected",
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }

    // Medical Disclaimer Consent
    Surface(
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier =
          Modifier.clickable {
              onDetailsChange(null, null, null, null, null, null, null, !draft.disclaimerAccepted)
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Checkbox(
          checked = draft.disclaimerAccepted,
          onCheckedChange = {
            onDetailsChange(null, null, null, null, null, null, null, it)
          },
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Fitness guidance only — not medical advice.",
            style = MaterialTheme.typography.labelLarge,
          )
          Text(
            text = "Tap 'Safety info' above to read the full medical disclaimer.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    Button(
      onClick = onContinue,
      enabled = draft.disclaimerAccepted,
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_step1_continue"),
    ) {
      Text("Reveal my BMI", style = MaterialTheme.typography.labelLarge)
      Spacer(modifier = Modifier.width(8.dp))
      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
    }
    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun BmiRevealStep(
  draft: OnboardingDraft,
  onContinue: () -> Unit,
) {
  val result = draft.bmiResult
  var startAnim by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { startAnim = true }
  val animatedBmi by
    animateFloatAsState(
      targetValue = if (startAnim) result.bmi.toFloat() else 12f,
      animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
      label = "bmi_count_up",
    )

  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = CobaltBlue),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "Your starting BMI",
          style = MaterialTheme.typography.labelLarge,
          color = Color.White.copy(alpha = 0.85f),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = String.format(Locale.US, "%.1f", animatedBmi),
          style = MaterialTheme.typography.displayLarge,
          color = SignalYellow,
          modifier = Modifier.testTag("bmi_value_text"),
        )
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.White.copy(alpha = 0.16f),
        ) {
          Text(
            text = result.category.label,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = result.friendlyMessage,
          style = MaterialTheme.typography.bodyLarge,
          color = Color.White,
          textAlign = TextAlign.Center,
        )
      }
    }

    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BmiSlidingGauge(bmi = result.bmi)
        Text(
          text = "Note: BMI is only a rough guide — muscle mass, frame size, and body composition all count.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    if (result.needsDoctorCheck) {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Default.LocalHospital,
            contentDescription = "Medical notice",
            tint = MaterialTheme.colorScheme.error,
          )
          Column {
            Text(
              text = "Check with a doctor before starting",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text =
                "Because your BMI is ${if (result.bmi < 16.0) "under 16" else "30 or above"}, we strongly encourage checking in with a healthcare professional before beginning a new exercise or nutrition plan.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
      }
    }

    TipListCard(
      title = "3 exercise tips for you",
      icon = Icons.Default.FitnessCenter,
      tips = result.exerciseTips,
    )

    TipListCard(
      title = "3 nutrition tips for you",
      icon = Icons.Default.Restaurant,
      tips = result.dietTips,
    )

    Button(
      onClick = onContinue,
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_step2_continue"),
    ) {
      Text("Pick my goal", style = MaterialTheme.typography.labelLarge)
      Spacer(modifier = Modifier.width(8.dp))
      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
    }
    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun TipListCard(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tips: List<String>,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.titleMedium)
      }
      tips.forEachIndexed { idx, tip ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = SignalYellow,
          ) {
            Text(
              text = "${idx + 1}",
              style = MaterialTheme.typography.labelMedium,
              color = Color(0xFF0F172A),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
          Text(tip, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalLifestyleStep(
  draft: OnboardingDraft,
  onGoalChange: (FitnessGoal) -> Unit,
  onTargetWeightChange: (Double) -> Unit,
  onEatingStyleChange: (EatingStyle) -> Unit,
  onLocationChange: (TrainingLocation) -> Unit,
  onToggleInjury: (InjuryArea) -> Unit,
  onContinue: () -> Unit,
) {
  val targetRange =
    TransformationCalculator.sensibleTargetWeightRange(draft.weightKg, draft.heightCm, draft.goal)
  val clampedTarget = draft.targetWeightKg.toFloat().coerceIn(targetRange.start, targetRange.endInclusive)

  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text("Set your transformation focus", style = MaterialTheme.typography.headlineMedium)

    // Goal cards
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      FitnessGoal.entries.forEach { goal ->
        val selected = draft.goal == goal
        Card(
          shape = MaterialTheme.shapes.medium,
          colors =
            CardDefaults.cardColors(
              containerColor =
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface
            ),
          border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
          modifier = Modifier.fillMaxWidth().clickable { onGoalChange(goal) },
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(goal.label, style = MaterialTheme.typography.titleMedium)
              Text(
                goal.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (selected) {
              Icon(
                Icons.Default.CheckCircle,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }

    // Target weight slider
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
          Text("Target weight", style = MaterialTheme.typography.titleMedium)
          val display =
            if (draft.useMetricWeight) {
              "${String.format(Locale.US, "%.1f", clampedTarget)} kg"
            } else {
              "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(clampedTarget.toDouble()))} lb"
            }
          Text(
            text = display,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Slider(
          value = clampedTarget,
          onValueChange = { onTargetWeightChange(((it * 2f).roundToInt() / 2.0)) },
          valueRange = targetRange,
          modifier = Modifier.testTag("target_weight_slider"),
        )
        Text(
          text = "Range adjusted safely for your ${draft.goal.label.lowercase()} goal.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Eating Style
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Eating style", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          EatingStyle.entries.forEachIndexed { idx, style ->
            SegmentedButton(
              selected = draft.eatingStyle == style,
              onClick = { onEatingStyleChange(style) },
              shape = SegmentedButtonDefaults.itemShape(idx, EatingStyle.entries.size),
            ) {
              Text(style.label)
            }
          }
        }
      }
    }

    // Training Location
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Training location", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          TrainingLocation.entries.forEach { loc ->
            val selected = draft.trainingLocation == loc
            Card(
              shape = MaterialTheme.shapes.small,
              colors =
                CardDefaults.cardColors(
                  containerColor =
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
              border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
              modifier = Modifier.weight(1f).clickable { onLocationChange(loc) },
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector =
                    if (loc == TrainingLocation.HOME) Icons.Default.Home else Icons.Default.FitnessCenter,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(loc.label, style = MaterialTheme.typography.titleSmall)
              }
            }
          }
        }
      }
    }

    // Injuries
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Any injuries or sensitive joints?", style = MaterialTheme.typography.titleMedium)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          InjuryArea.entries.forEach { injury ->
            FilterChip(
              selected = injury in draft.injuries,
              onClick = { onToggleInjury(injury) },
              label = { Text(injury.label) },
            )
          }
        }
      }
    }

    Button(
      onClick = onContinue,
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_step3_continue"),
    ) {
      Text("Choose timeline", style = MaterialTheme.typography.labelLarge)
      Spacer(modifier = Modifier.width(8.dp))
      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
    }
    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun TimelineStep(
  draft: OnboardingDraft,
  onTimelineChange: (Int) -> Unit,
  onJumpToSafeMinimum: () -> Unit,
  onContinue: () -> Unit,
) {
  val plan = draft.caloriePlan
  val finishDateText =
    LocalDate.ofEpochDay(plan.estimatedFinishEpochDay)
      .format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US))
  val weeklyDisplay =
    if (draft.useMetricWeight) {
      "${String.format(Locale.US, "%+.2f", plan.weeklyChangeKg)} kg/wk"
    } else {
      "${String.format(Locale.US, "%+.2f", TransformationCalculator.kgToLb(plan.weeklyChangeKg))} lb/wk"
    }

  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text("Pick your transformation timeline", style = MaterialTheme.typography.headlineMedium)

    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = CobaltBlue),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column {
            Text(
              text = "${draft.totalDays} days",
              style = MaterialTheme.typography.displaySmall,
              color = SignalYellow,
            )
            Text(
              text = "${draft.totalDays / 7} structured weeks",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.85f),
            )
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "Target date",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.75f),
            )
            Text(
              text = finishDateText,
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
            )
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
        val stepCount = ((730 - 210) / 7) - 1
        Slider(
          value = draft.totalDays.toFloat(),
          onValueChange = { onTimelineChange(it.roundToInt()) },
          valueRange = 210f..730f,
          steps = stepCount,
          colors =
            SliderDefaults.colors(
              thumbColor = SignalYellow,
              activeTrackColor = SignalYellow,
              inactiveTrackColor = Color.White.copy(alpha = 0.25f),
            ),
          modifier = Modifier.testTag("timeline_slider"),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("210 days min", style = MaterialTheme.typography.labelSmall, color = Color.White)
          Text("730 days max", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
      }
    }

    // Pace & Daily Targets preview
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      StatPreviewCard(
        label = "Weekly pace",
        value = weeklyDisplay,
        accent = if (plan.isSafePace) EmeraldMint else CoralAlert,
        modifier = Modifier.weight(1f),
      )
      StatPreviewCard(
        label = "Daily fuel",
        value = "${plan.dailyCalories} kcal",
        accent = MaterialTheme.colorScheme.primary,
        modifier = Modifier.weight(1f),
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      StatPreviewCard(
        label = "Protein target",
        value = "${plan.proteinGrams} g/day",
        accent = MaterialTheme.colorScheme.primary,
        modifier = Modifier.weight(1f),
      )
      StatPreviewCard(
        label = "Hydration",
        value = "${plan.waterLiters} L/day",
        accent = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.weight(1f),
      )
    }

    if (!plan.isSafePace) {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.testTag("unsafe_pace_warning"),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.Warning, contentDescription = "Warning", tint = MaterialTheme.colorScheme.error)
            Text(
              "Pace is too aggressive for safe progress",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
          val suggestionText =
            if (plan.minSafeDays <= 730) {
              "For a healthy, sustainable pace, extend your timeline to at least ${plan.minSafeDays} days."
            } else {
              "This target change exceeds safe limits even at 730 days. Step back and adjust your target weight closer to your starting weight."
            }
          Text(
            text = suggestionText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
          if (plan.minSafeDays <= 730) {
            OutlinedButton(
              onClick = onJumpToSafeMinimum,
              modifier = Modifier.testTag("jump_safe_days_button"),
            ) {
              Text("Set safe minimum (${plan.minSafeDays} days)")
            }
          }
        }
      }
    }

    Button(
      onClick = onContinue,
      enabled = plan.isSafePace,
      colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue),
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("generate_roadmap_button"),
    ) {
      Text("Generate my Kinetic 210 roadmap", style = MaterialTheme.typography.labelLarge)
    }
    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun StatPreviewCard(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(modifier = Modifier.height(4.dp))
      Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
private fun GeneratingRoadmapStep(goal: FitnessGoal, totalDays: Int) {
  Box(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      CircularProgressIndicator(
        color = SignalYellow,
        trackColor = MaterialTheme.colorScheme.primaryContainer,
        strokeWidth = 6.dp,
        modifier = Modifier.size(64.dp),
      )
      Text(
        text = "Building your $totalDays-day roadmap",
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "Structuring Foundation, Build, Intensify, and Peak phases for ${goal.label.lowercase()}...",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}
