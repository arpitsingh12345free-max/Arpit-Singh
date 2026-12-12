package com.example.ui.screens

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.models.ActivityLevel
import com.example.models.EatingStyle
import com.example.models.FitnessGoal
import com.example.models.InjuryArea
import com.example.models.Sex
import com.example.models.TrainingLocation
import com.example.services.TransformationCalculator
import com.example.ui.components.AmbientCyberBackground
import com.example.ui.components.BmiSlidingGauge
import com.example.ui.components.FireLightningOrbAura
import com.example.ui.components.OnboardingStepBar
import com.example.ui.components.PhaseAllocationBar
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanInk
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.NeonPink
import com.example.viewmodel.OnboardingDraft
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingFlowScreen(
  draft: OnboardingDraft,
  isEditingGoal: Boolean,
  onTapChargeCore: () -> Unit,
  onStartFromWelcome: () -> Unit,
  onStepChange: (Int) -> Unit,
  onCancelGoalEdit: () -> Unit,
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
  if (draft.step in 0..3) {
    BackHandler {
      if (isEditingGoal && draft.step == 2) {
        onCancelGoalEdit()
      } else {
        onStepChange(draft.step - 1)
      }
    }
  }

  AmbientCyberBackground {
    Scaffold(
      containerColor = Color.Transparent,
      contentColor = MaterialTheme.colorScheme.onBackground,
      topBar = {
        if (draft.step in 0..3) {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            title = {
              Text(
                text = "KINETIC 210",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            },
            navigationIcon = {
              IconButton(
                onClick = {
                  if (isEditingGoal && draft.step == 2) onCancelGoalEdit()
                  else onStepChange(draft.step - 1)
                },
                modifier = Modifier.testTag("onboarding_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Previous step",
                )
              }
            },
            actions = {
              TextButton(onClick = onOpenDisclaimer) {
                Text("Safety", color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Text(
                text = "0${draft.step + 1}/05",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 16.dp),
              )
            },
          )
        }
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp)) {
          if (draft.step in 0..3) {
            OnboardingStepBar(
              currentStep = draft.step,
              totalSteps = 5,
              modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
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
              -1 ->
                WelcomeChargeStep(
                  charge = draft.welcomeCharge,
                  onTapCore = onTapChargeCore,
                  onStart = onStartFromWelcome,
                )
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
                  onBack = { onStepChange(0) },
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
                  onBack = {
                    if (isEditingGoal) onCancelGoalEdit() else onStepChange(1)
                  },
                  onContinue = { onStepChange(3) },
                )
              3 ->
                TimelineStep(
                  draft = draft,
                  onTimelineChange = onTimelineChange,
                  onJumpToSafeMinimum = onJumpToSafeMinimum,
                  onBack = { onStepChange(2) },
                  onContinue = onGenerateRoadmap,
                )
              else -> GeneratingRoadmapStep(goal = draft.goal, totalDays = draft.totalDays)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun WelcomeChargeStep(
  charge: Int,
  onTapCore: () -> Unit,
  onStart: () -> Unit,
) {
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val isCharged = charge >= 100

  val thumpScale = remember { Animatable(1f) }
  val thumpRot = remember { Animatable(0f) }
  val flashAlpha = remember { Animatable(0f) }
  val oathAlphas = remember { List(3) { Animatable(0f) } }
  val oathOffsets = remember { List(3) { Animatable(18f) } }

  LaunchedEffect(isCharged) {
    if (isCharged) {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      try {
        val vibrator =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
          } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
          }
        vibrator?.vibrate(
          VibrationEffect.createWaveform(longArrayOf(0L, 60L, 40L, 60L, 40L, 220L), -1)
        )
      } catch (_: Exception) {}

      launch {
        flashAlpha.snapTo(0.55f)
        flashAlpha.animateTo(0f, tween(durationMillis = 800, easing = FastOutSlowInEasing))
      }
      launch {
        thumpScale.animateTo(1.15f, tween(180))
        thumpScale.animateTo(0.97f, tween(120))
        thumpScale.animateTo(1f, tween(300))
      }
      launch {
        thumpRot.animateTo(-1.5f, tween(180))
        thumpRot.animateTo(1.5f, tween(120))
        thumpRot.animateTo(0f, tween(300))
      }
      val delays = listOf(500L, 1100L, 1700L)
      oathAlphas.forEachIndexed { idx, anim ->
        launch {
          delay(delays[idx])
          launch { anim.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
          launch { oathOffsets[idx].animateTo(0f, tween(600, easing = FastOutSlowInEasing)) }
        }
      }
    } else {
      flashAlpha.snapTo(0f)
      thumpScale.snapTo(1f)
      thumpRot.snapTo(0f)
      oathAlphas.forEach { it.snapTo(0f) }
      oathOffsets.forEach { it.snapTo(18f) }
    }
  }

  val quotes =
    listOf(
      "Tap to charge up",
      "Good. Keep going.",
      "Heart rate rising.",
      "Almost there.",
      "Pain is temporary. Results aren’t.",
      "Fully charged. Let’s build.",
    )
  val quote =
    if (isCharged) "Locked in. No turning back."
    else quotes[(charge / 20).coerceIn(0, quotes.lastIndex)]
  val animatedSweep by
    animateFloatAsState(
      targetValue = (charge / 100f) * 360f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "core_sweep",
    )

  val infinite = rememberInfiniteTransition(label = "welcome_motion")
  val tickerShift by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = -400f,
      animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
      label = "ticker_shift",
    )
  val pulseScale by
    infinite.animateFloat(
      initialValue = 1f,
      targetValue = 1.04f,
      animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
      label = "pulse_scale",
    )

  Box(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier =
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = "KINETIC 210",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(12.dp))

      // Ticker banner
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = "NO EXCUSES · 210 DAYS · EARN IT · NO EXCUSES · 210 DAYS · EARN IT · NO EXCUSES · 210 DAYS · ",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          softWrap = false,
          modifier = Modifier.offset { IntOffset(tickerShift.roundToInt(), 0) },
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text =
          buildAnnotatedString {
            append("FORGE THE BODY\nYOU’VE BEEN ")
            withStyle(
              SpanStyle(
                brush = Brush.horizontalGradient(listOf(ElectricCyan, NeonPink)),
              )
            ) {
              append("DREAMING OF")
            }
          },
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.displayLarge,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "Your personal roadmap, built from your own numbers. Tap the core to charge up.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(20.dp))

      // Interactive 210dp Tap-to-Charge Core with 3-shockwave lock-in + Fire & Lightning aura
      val trackColor = MaterialTheme.colorScheme.outlineVariant
      val accentColor = MaterialTheme.colorScheme.primary
      Box(
        modifier = Modifier.size(220.dp),
        contentAlignment = Alignment.Center,
      ) {
        FireLightningOrbAura(
          isCharged = isCharged,
          orbDiameterDp = 210f,
          modifier = Modifier.requiredSize(320.dp),
        )

        val effectiveScale = pulseScale * thumpScale.value
        Box(
          modifier =
            Modifier.size(210.dp)
              .graphicsLayer {
                scaleX = effectiveScale
                scaleY = effectiveScale
                rotationZ = thumpRot.value
              }
              .clip(CircleShape)
              .clickable {
                if (!isCharged) {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onTapCore()
                }
              }
              .testTag("charge_core_button"),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 14.dp.toPx()
            if (isCharged) {
              drawCircle(
                brush =
                  Brush.radialGradient(
                    listOf(
                      Color(0xFFD98245).copy(alpha = 0.14f),
                      Color(0xFF7CA7C9).copy(alpha = 0.10f),
                      Color.Transparent,
                    )
                  ),
              )
            }
            drawCircle(
              color = trackColor,
              style = Stroke(width = stroke),
            )
            val ringBrush =
              if (isCharged) {
                Brush.sweepGradient(
                  listOf(
                    Color(0xFFD6E9F8),
                    Color(0xFF7CA7C9),
                    Color(0xFFD98245),
                    Color(0xFFB3471E),
                    Color(0xFFD6E9F8),
                  )
                )
              } else {
                Brush.sweepGradient(listOf(ElectricCyan, NeonPink, ElectricCyan))
              }
            drawArc(
              brush = ringBrush,
              startAngle = -90f,
              sweepAngle = animatedSweep,
              useCenter = false,
              style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = if (isCharged) "210" else "${(charge * 2.1).roundToInt()}",
              style =
                MaterialTheme.typography.displayLarge.copy(
                  fontSize = 62.sp,
                  shadow =
                    if (isCharged) {
                      Shadow(
                        color = Color(0xFF9AC8EB).copy(alpha = 0.55f),
                        blurRadius = 18f,
                      )
                    } else null,
                ),
              color = if (isCharged) Color(0xFFF3F7FC) else MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = if (isCharged) "days committed" else "of 210 days",
              style = MaterialTheme.typography.bodySmall,
              color = if (isCharged) Color(0xFFD6C2AE) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = quote,
        style = MaterialTheme.typography.titleSmall,
        color = if (isCharged) ElectricCyan else NeonPink,
      )

      Spacer(modifier = Modifier.height(12.dp))

      if (!isCharged) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          listOf("BMI in seconds", "210+ day plan", "Workouts & meals").forEach { chip ->
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = Color.Transparent,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.weight(1f),
            ) {
              Text(
                text = chip,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
              )
            }
          }
        }
      } else {
        val oathLines =
          listOf(
            "I show up, even when I’m tired.",
            "I finish what I start.",
            "Day by day, I earn it.",
          )
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = ElectricCyan.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, ElectricCyan),
          modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp).testTag("pledge_card"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "YOUR PLEDGE",
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.6.sp,
                ),
              color = ElectricCyan,
            )
            oathLines.forEachIndexed { idx, line ->
              Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier =
                  Modifier.offset { IntOffset(0, oathOffsets[idx].value.roundToInt()) }
                    .alpha(oathAlphas[idx].value),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))
      Button(
        onClick = onStart,
        enabled = isCharged,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = ElectricCyanInk,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 360.dp)
            .height(54.dp)
            .scale(if (isCharged) pulseScale else 1f)
            .testTag("start_transformation_button"),
      ) {
        Text(
          text = if (isCharged) "I’m in. Start day 1" else "Start my transformation",
          style = MaterialTheme.typography.labelLarge,
        )
      }

      TextButton(
        onClick = onStart,
        modifier = Modifier.padding(top = 6.dp).testTag("skip_intro_button"),
      ) {
        Text(
          text = "Skip intro",
          textDecoration = TextDecoration.Underline,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    if (flashAlpha.value > 0.005f) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(ElectricCyan.copy(alpha = flashAlpha.value))
      )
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
  val liveBmi = draft.bmiResult

  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text("WHERE ARE YOU STARTING FROM?", style = MaterialTheme.typography.headlineLarge)
    Text(
      text = "Five quick answers. We’ll turn them into your BMI and a plan built around you.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Age
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Age", style = MaterialTheme.typography.titleSmall)
          Text("${draft.age} yrs", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
          value = draft.age.toFloat(),
          onValueChange = { onDetailsChange(it.roundToInt(), null, null, null, null, null, null, null) },
          valueRange = 14f..80f,
          modifier = Modifier.testTag("age_slider"),
        )

        // Height with cm / ft-in toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val heightText =
            if (draft.useMetricHeight) "${draft.heightCm.roundToInt()} cm"
            else {
              val (ft, inches) = TransformationCalculator.cmToFeetInches(draft.heightCm)
              "$ft ft $inches in"
            }
          Text("Height ($heightText)", style = MaterialTheme.typography.titleSmall)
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
            ) { Text("ft/in") }
          }
        }
        Slider(
          value = draft.heightCm.toFloat(),
          onValueChange = { onDetailsChange(null, null, it.toDouble(), null, null, null, null, null) },
          valueRange = 130f..210f,
          modifier = Modifier.testTag("height_slider"),
        )

        // Weight with kg / lb toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val weightText =
            if (draft.useMetricWeight) "${String.format(Locale.US, "%.1f", draft.weightKg)} kg"
            else "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(draft.weightKg))} lb"
          Text("Weight ($weightText)", style = MaterialTheme.typography.titleSmall)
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
        Slider(
          value = draft.weightKg.toFloat(),
          onValueChange = {
            val rounded = (it * 2f).roundToInt() / 2.0
            onDetailsChange(null, null, null, rounded, null, null, null, null)
          },
          valueRange = 35f..200f,
          modifier = Modifier.testTag("weight_slider"),
        )

        Text("Sex (used for calorie maths)", style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          Sex.entries.forEachIndexed { index, sex ->
            SegmentedButton(
              selected = draft.sex == sex,
              onClick = { onDetailsChange(null, sex, null, null, null, null, null, null) },
              shape = SegmentedButtonDefaults.itemShape(index, Sex.entries.size),
            ) { Text(sex.label) }
          }
        }

        Text("How active are you in a normal week?", style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          val shortLabels = listOf("Barely", "Light", "Mod", "Very")
          ActivityLevel.entries.forEachIndexed { index, level ->
            SegmentedButton(
              selected = draft.activityLevel == level,
              onClick = { onDetailsChange(null, null, null, null, null, null, level, null) },
              shape = SegmentedButtonDefaults.itemShape(index, ActivityLevel.entries.size),
            ) { Text(shortLabels[index]) }
          }
        }
      }
    }

    // Live BMI Pill matching HTML `.live`
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = MaterialTheme.colorScheme.primaryContainer,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text =
          buildAnnotatedString {
            append("Live BMI ")
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
              append(String.format(Locale.US, "%.1f", liveBmi.bmi))
            }
            append(" · ${liveBmi.category.label}")
          },
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
      )
    }

    // Medical Disclaimer Consent
    Surface(
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
          onCheckedChange = { onDetailsChange(null, null, null, null, null, null, null, it) },
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text("Fitness guidance only — not medical advice.", style = MaterialTheme.typography.labelLarge)
          Text(
            "Tap Safety above to read the full medical disclaimer.",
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
      Text("Show my BMI", style = MaterialTheme.typography.labelLarge)
      Spacer(modifier = Modifier.width(8.dp))
      Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
    }
    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun BmiRevealStep(
  draft: OnboardingDraft,
  onBack: () -> Unit,
  onContinue: () -> Unit,
) {
  val result = draft.bmiResult
  var startAnim by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { startAnim = true }
  val animatedBmi by
    animateFloatAsState(
      targetValue = if (startAnim) result.bmi.toFloat() else 0f,
      animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
      label = "bmi_count_up",
    )

  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
        Text("Your BMI", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
          text = String.format(Locale.US, "%.1f", animatedBmi),
          style = MaterialTheme.typography.displayLarge.copy(fontSize = 84.sp, lineHeight = 84.sp),
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.testTag("bmi_value_text"),
        )
        Text(result.category.label.uppercase(), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(result.friendlyMessage, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(14.dp))
        BmiSlidingGauge(bmi = result.bmi)
      }
    }

    TipListCard(title = "Exercise", icon = Icons.Default.FitnessCenter, tips = result.exerciseTips)
    TipListCard(title = "Diet", icon = Icons.Default.Restaurant, tips = result.dietTips)

    if (result.needsDoctorCheck) {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(Icons.Default.LocalHospital, contentDescription = "Doctor notice", tint = MaterialTheme.colorScheme.error)
          Text(
            text = "At this BMI, please check in with a doctor before starting a new program.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
          )
        }
      }
    }

    Text(
      text = "BMI is a rough guide. It can’t tell muscle from fat, so use it as a starting point, not a verdict.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(52.dp)) {
        Text("Back")
      }
      Button(
        onClick = onContinue,
        modifier = Modifier.weight(1f).height(52.dp).testTag("onboarding_step2_continue"),
      ) {
        Text("Pick my goal")
      }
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
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(title.uppercase(), style = MaterialTheme.typography.headlineSmall)
      }
      tips.forEach { tip ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("•", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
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
  onBack: () -> Unit,
  onContinue: () -> Unit,
) {
  val targetRange =
    TransformationCalculator.sensibleTargetWeightRange(draft.weightKg, draft.heightCm, draft.goal)
  val clampedTarget = draft.targetWeightKg.toFloat().coerceIn(targetRange.start, targetRange.endInclusive)

  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text("PICK YOUR DREAM PHYSIQUE", style = MaterialTheme.typography.headlineLarge)

    Card(
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Goal", style = MaterialTheme.typography.titleSmall)

        // 2x2 Goal Tile Grid matching HTML `.tiles`
        val goals = FitnessGoal.entries
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          goals.chunked(2).forEach { rowGoals ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              rowGoals.forEach { goal ->
                val selected = draft.goal == goal
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors =
                    CardDefaults.cardColors(
                      containerColor =
                        if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                  border =
                    BorderStroke(
                      if (selected) 2.dp else 1.dp,
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outlineVariant,
                    ),
                  modifier = Modifier.weight(1f).clickable { onGoalChange(goal) },
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Text(goal.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                      goal.tagline,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        if (draft.goal != FitnessGoal.MAINTAIN) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Target weight", style = MaterialTheme.typography.titleSmall)
            val display =
              if (draft.useMetricWeight) "${String.format(Locale.US, "%.1f", clampedTarget)} kg"
              else "${String.format(Locale.US, "%.1f", TransformationCalculator.kgToLb(clampedTarget.toDouble()))} lb"
            Text(display, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
          }
          Slider(
            value = clampedTarget,
            onValueChange = { onTargetWeightChange(((it * 2f).roundToInt() / 2.0)) },
            valueRange = targetRange,
            modifier = Modifier.testTag("target_weight_slider"),
          )
        }

        Text("Eating style", style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          EatingStyle.entries.forEachIndexed { idx, style ->
            SegmentedButton(
              selected = draft.eatingStyle == style,
              onClick = { onEatingStyleChange(style) },
              shape = SegmentedButtonDefaults.itemShape(idx, EatingStyle.entries.size),
            ) { Text(style.label) }
          }
        }

        Text("Where will you train?", style = MaterialTheme.typography.titleSmall)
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
              border =
                BorderStroke(
                  1.5.dp,
                  if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
              modifier = Modifier.weight(1f).clickable { onLocationChange(loc) },
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = if (loc == TrainingLocation.HOME) Icons.Default.Home else Icons.Default.FitnessCenter,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(loc.label, style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }

        Text("Any injuries or sensitive joints?", style = MaterialTheme.typography.titleSmall)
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

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(52.dp)) { Text("Back") }
      Button(
        onClick = onContinue,
        modifier = Modifier.weight(1f).height(52.dp).testTag("onboarding_step3_continue"),
      ) { Text("Set my timeline") }
    }
    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun TimelineStep(
  draft: OnboardingDraft,
  onTimelineChange: (Int) -> Unit,
  onJumpToSafeMinimum: () -> Unit,
  onBack: () -> Unit,
  onContinue: () -> Unit,
) {
  val plan = draft.caloriePlan
  val finishDateText =
    LocalDate.ofEpochDay(plan.estimatedFinishEpochDay)
      .format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US))
  val absWeekly = kotlin.math.abs(plan.weeklyChangeKg)
  val weeklyDisplay =
    if (draft.useMetricWeight) "${String.format(Locale.US, "%.2f", absWeekly)} kg a week"
    else "${String.format(Locale.US, "%.2f", TransformationCalculator.kgToLb(absWeekly))} lb a week"

  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text("HOW MANY DAYS DO YOU WANT?", style = MaterialTheme.typography.headlineLarge)
    Text(
      text = "Minimum 210 days. Real change takes time, and slower is easier to keep.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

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
          Text("Timeline", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "${draft.totalDays} days",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        val stepCount = ((728 - 210) / 7) - 1
        Slider(
          value = draft.totalDays.toFloat(),
          onValueChange = { onTimelineChange(it.roundToInt()) },
          valueRange = 210f..728f,
          steps = stepCount,
          colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan),
          modifier = Modifier.testTag("timeline_slider"),
        )

        if (draft.goal != FitnessGoal.MAINTAIN && kotlin.math.abs(draft.targetWeightKg - draft.weightKg) > 0.1) {
          if (plan.isSafePace) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = EmeraldMint.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.5f)),
            ) {
              Text(
                text = "That’s about $weeklyDisplay. A safe, realistic pace.",
                style = MaterialTheme.typography.bodyMedium,
                color = EmeraldMint,
                modifier = Modifier.fillMaxWidth().padding(12.dp),
              )
            }
          } else {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.errorContainer,
              modifier = Modifier.testTag("unsafe_pace_warning"),
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Default.Warning, contentDescription = "Warning", tint = MaterialTheme.colorScheme.error)
                  Text(
                    text =
                      if (plan.minSafeDays <= 728) {
                        "That’s about $weeklyDisplay, which is too fast. For this target, choose ${plan.minSafeDays} days or more."
                      } else {
                        "That’s about $weeklyDisplay, which exceeds safe limits even at 728 days. Step back and adjust your target weight."
                      },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
                if (plan.minSafeDays <= 728) {
                  OutlinedButton(
                    onClick = onJumpToSafeMinimum,
                    modifier = Modifier.fillMaxWidth().testTag("jump_safe_days_button"),
                  ) {
                    Text("Use ${plan.minSafeDays} days")
                  }
                }
              }
            }
          }
        }

        Text(
          text =
            buildAnnotatedString {
              append("You’ll reach your goal around ")
              withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
                append(finishDateText)
              }
              append(".")
            },
          style = MaterialTheme.typography.bodyMedium,
        )

        PhaseAllocationBar()

        Text(
          text = "Foundation to day ${(draft.totalDays * 0.2).roundToInt()}, Peak from day ${(draft.totalDays * 0.85).roundToInt()}.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Button(
          onClick = onContinue,
          enabled = plan.isSafePace,
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("generate_roadmap_button"),
        ) {
          Text("Build my roadmap", style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(50.dp)) {
      Text("Back")
    }
    Spacer(modifier = Modifier.height(24.dp))
  }
}

@Composable
private fun GeneratingRoadmapStep(goal: FitnessGoal, totalDays: Int) {
  Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      CircularProgressIndicator(
        color = ElectricCyan,
        trackColor = MaterialTheme.colorScheme.outlineVariant,
        strokeWidth = 6.dp,
        modifier = Modifier.size(64.dp),
      )
      Text(
        text = "BUILDING YOUR $totalDays-DAY ROADMAP",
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
