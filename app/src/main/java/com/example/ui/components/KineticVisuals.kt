package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.WeightEntryUi
import com.example.services.TransformationCalculator
import com.example.ui.theme.CyberNightBg
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GaugeAmber
import com.example.ui.theme.GaugeBlue
import com.example.ui.theme.GaugeCoral
import com.example.ui.theme.GaugeGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PhaseBuildColor
import com.example.ui.theme.PhaseFoundationColor
import com.example.ui.theme.PhaseIntensifyColor
import com.example.ui.theme.PhasePeakColor
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AmbientCyberBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background == CyberNightBg
  Box(
    modifier =
      modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    if (isDark) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(ElectricCyan.copy(alpha = 0.22f), Color.Transparent),
              center = Offset(0f, 0f),
              radius = size.maxDimension * 0.58f,
            ),
          radius = size.maxDimension * 0.58f,
          center = Offset(0f, 0f),
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(NeonPink.copy(alpha = 0.20f), Color.Transparent),
              center = Offset(size.width, size.height),
              radius = size.maxDimension * 0.58f,
            ),
          radius = size.maxDimension * 0.58f,
          center = Offset(size.width, size.height),
        )
      }
    }
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
      content()
    }
  }
}

@Composable
fun OnboardingStepBar(
  currentStep: Int,
  totalSteps: Int = 5,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    repeat(totalSteps) { index ->
      val active = index <= currentStep
      Box(
        modifier =
          Modifier.weight(1f)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(
              if (active) ElectricCyan else MaterialTheme.colorScheme.outlineVariant
            )
      )
    }
  }
}

@Composable
fun PhaseAllocationBar(modifier: Modifier = Modifier) {
  val phases =
    listOf(
      Triple("Foundation", 20f, PhaseFoundationColor),
      Triple("Build", 35f, PhaseBuildColor),
      Triple("Intensify", 30f, PhaseIntensifyColor),
      Triple("Peak", 15f, PhasePeakColor),
    )
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    phases.forEach { (label, weight, color) ->
      Box(
        modifier =
          Modifier.weight(weight)
            .clip(RoundedCornerShape(6.dp))
            .background(color)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = label,
          color = Color.White,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun BmiSlidingGauge(
  bmi: Double,
  modifier: Modifier = Modifier,
) {
  // Map BMI 15..40 onto 0f..1f matching the 4-zone HTML gauge
  val normalizedTarget = ((bmi.toFloat() - 15f) / (40f - 15f)).coerceIn(0.01f, 0.99f)
  val animatedMarker by
    animateFloatAsState(
      targetValue = normalizedTarget,
      animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
      label = "bmi_marker",
    )
  val markerColor = MaterialTheme.colorScheme.onSurface

  Column(
    modifier =
      modifier.fillMaxWidth().semantics {
        contentDescription = "BMI gauge marker at ${String.format("%.1f", bmi)}"
      }
  ) {
    Canvas(modifier = Modifier.fillMaxWidth().height(40.dp)) {
      val barTop = size.height * 0.32f
      val barHeight = 16.dp.toPx()
      val totalW = size.width

      drawRoundRect(
        brush =
          Brush.horizontalGradient(
            0.00f to GaugeBlue,
            0.14f to GaugeGreen,
            0.40f to GaugeAmber,
            0.60f to GaugeCoral,
            1.00f to GaugeCoral,
          ),
        topLeft = Offset(0f, barTop),
        size = Size(totalW, barHeight),
        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
      )

      val markerX = animatedMarker * totalW
      drawRoundRect(
        color = markerColor,
        topLeft = Offset(markerX - 3.dp.toPx(), barTop - 8.dp.toPx()),
        size = Size(6.dp.toPx(), barHeight + 16.dp.toPx()),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
      )
    }

    Spacer(modifier = Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      listOf("15", "18.5", "25", "30", "40").forEach { tick ->
        Text(
          text = tick,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun WeightTrendChart(
  entries: List<WeightEntryUi>,
  targetWeightKg: Double,
  useMetricWeight: Boolean,
  modifier: Modifier = Modifier,
) {
  if (entries.isEmpty()) {
    Box(
      modifier = modifier.fillMaxWidth().height(180.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        "Log your first check-in to plot your trend.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    return
  }

  val displayValues =
    entries.map { if (useMetricWeight) it.weightKg else TransformationCalculator.kgToLb(it.weightKg) }
  val displayTarget =
    if (useMetricWeight) targetWeightKg else TransformationCalculator.kgToLb(targetWeightKg)
  val unitLabel = if (useMetricWeight) "kg" else "lb"

  val minVal = (minOf(displayValues.min(), displayTarget) - 2.0).toFloat()
  val maxVal = (maxOf(displayValues.max(), displayTarget) + 2.0).toFloat()
  val range = (maxVal - minVal).coerceAtLeast(2f)

  val gridColor = MaterialTheme.colorScheme.outlineVariant
  val lineColor = ElectricCyan
  val targetColor = NeonPink
  val pointFill = MaterialTheme.colorScheme.surface

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "High: ${String.format("%.1f", displayValues.max())} $unitLabel",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "Target: ${String.format("%.1f", displayTarget)} $unitLabel",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = NeonPink,
      )
      Text(
        text = "Low: ${String.format("%.1f", displayValues.min())} $unitLabel",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Canvas(
      modifier =
        Modifier.fillMaxWidth().height(190.dp).padding(vertical = 8.dp).semantics {
          contentDescription = "Weight progress line chart with ${entries.size} entries"
        }
    ) {
      val padX = 12.dp.toPx()
      val padY = 12.dp.toPx()
      val chartW = size.width - padX * 2
      val chartH = size.height - padY * 2

      for (i in 0..3) {
        val y = padY + (chartH / 3f) * i
        drawLine(
          color = gridColor.copy(alpha = 0.55f),
          start = Offset(padX, y),
          end = Offset(size.width - padX, y),
          strokeWidth = 1.dp.toPx(),
        )
      }

      val targetY = padY + chartH * (1f - ((displayTarget.toFloat() - minVal) / range))
      drawLine(
        color = targetColor,
        start = Offset(padX, targetY),
        end = Offset(size.width - padX, targetY),
        strokeWidth = 2.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
      )

      val points =
        displayValues.mapIndexed { idx, value ->
          val x =
            if (displayValues.size == 1) padX + chartW / 2f
            else padX + (idx.toFloat() / (displayValues.size - 1)) * chartW
          val y = padY + chartH * (1f - ((value.toFloat() - minVal) / range))
          Offset(x, y)
        }

      if (points.size >= 2) {
        val strokePath = Path().apply {
          moveTo(points.first().x, points.first().y)
          for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val midX = (prev.x + curr.x) / 2f
            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
          }
        }
        val fillPath =
          Path().apply {
            addPath(strokePath)
            lineTo(points.last().x, padY + chartH)
            lineTo(points.first().x, padY + chartH)
            close()
          }
        drawPath(
          path = fillPath,
          brush =
            Brush.verticalGradient(
              colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.0f)),
              startY = padY,
              endY = padY + chartH,
            ),
        )
        drawPath(
          path = strokePath,
          color = lineColor,
          style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
        )
      }

      points.forEach { pt ->
        drawCircle(color = lineColor, radius = 5.5.dp.toPx(), center = pt)
        drawCircle(color = pointFill, radius = 2.8.dp.toPx(), center = pt)
      }
    }
  }
}

data class ConfettiBurst(
  val id: Long,
  val count: Int,
)

private data class ConfettiParticle(
  val angleRad: Float,
  val speed: Float,
  val color: Color,
  val sizeDp: Float,
)

@Composable
fun ConfettiBurstOverlay(
  burst: ConfettiBurst?,
  onFinished: () -> Unit,
) {
  if (burst == null) return

  val progress = remember(burst.id) { Animatable(0f) }
  val particles =
    remember(burst.id) {
      val palette = listOf(ElectricCyan, NeonPink, GaugeAmber, EmeraldMint, GaugeBlue)
      List(burst.count.coerceIn(12, 90)) { idx ->
        ConfettiParticle(
          angleRad = Random(idx + burst.id.toInt() * 31).nextFloat() * (2f * Math.PI.toFloat()),
          speed = 0.30f + Random(idx * 7 + burst.id.toInt()).nextFloat() * 0.70f,
          color = palette[idx % palette.size],
          sizeDp = 4.5f + (idx % 5) * 1.4f,
        )
      }
    }

  LaunchedEffect(burst.id) {
    progress.snapTo(0f)
    progress.animateTo(1f, animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing))
    onFinished()
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val t = progress.value
      val originX = size.width / 2f
      val originY = size.height * 0.45f
      val maxDist = size.minDimension * 0.62f
      val alpha = (1f - t).coerceIn(0f, 1f)

      particles.forEach { p ->
        val dist = maxDist * p.speed * t
        val gravity = 240.dp.toPx() * t * t
        val x = originX + cos(p.angleRad) * dist
        val y = originY + sin(p.angleRad) * dist + gravity
        drawCircle(
          color = p.color.copy(alpha = alpha),
          radius = p.sizeDp.dp.toPx() * (1f - t * 0.25f),
          center = Offset(x, y),
        )
      }
    }
  }
}

private data class EmberParticle(
  val xSpread: Float,
  val speed: Float,
  val phaseOffset: Float,
  val sizeDp: Float,
  val isCoolSpark: Boolean,
)

@Composable
fun FireLightningOrbAura(
  isCharged: Boolean,
  orbDiameterDp: Float = 210f,
  modifier: Modifier = Modifier,
) {
  if (!isCharged) return

  val shockwave = remember { Animatable(0f) }
  var elapsedSec by remember { mutableFloatStateOf(0f) }

  val embers = remember {
    List(28) { idx ->
      val rng = Random(idx * 97 + 13)
      EmberParticle(
        xSpread = (rng.nextFloat() - 0.5f) * 2f,
        speed = 0.28f + rng.nextFloat() * 0.42f,
        phaseOffset = rng.nextFloat(),
        sizeDp = 0.8f + rng.nextFloat() * 1.1f,
        isCoolSpark = idx % 4 == 0,
      )
    }
  }

  LaunchedEffect(isCharged) {
    repeat(3) {
      shockwave.snapTo(0f)
      shockwave.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
      )
    }
    shockwave.snapTo(0f)
  }

  LaunchedEffect(isCharged) {
    val startMs = withFrameMillis { it }
    while (true) {
      withFrameMillis { frameMs ->
        val diffMs = (frameMs - startMs).coerceAtLeast(0L)
        elapsedSec = diffMs / 1000f
      }
    }
  }

  // Muted, realistic, faded forge & atmospheric discharge palette
  val emberGlowDeep = Color(0xFFB3471E)
  val emberGlowWarm = Color(0xFFD98245)
  val emberCore = Color(0xFFF6DFC8)
  val lightningHalo = Color(0xFF7CA7C9)
  val lightningFilament = Color(0xFFD6E9F8)
  val warmLightningHalo = Color(0xFFC98A63)

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val center = Offset(cx, cy)
    val orbRadius = (orbDiameterDp.dp.toPx()) / 2f
    val breath = 0.85f + 0.15f * sin(elapsedSec * 2.4f)

    // 1. Quiet, smoldering atmospheric aura (no harsh neon saturation)
    drawCircle(
      brush =
        Brush.radialGradient(
          colorStops =
            arrayOf(
              0.46f to Color.Transparent,
              0.62f to emberGlowDeep.copy(alpha = 0.14f * breath),
              0.74f to lightningHalo.copy(alpha = 0.10f * breath),
              0.88f to emberGlowDeep.copy(alpha = 0.04f),
              1.00f to Color.Transparent,
            ),
          center = center,
          radius = orbRadius * 1.62f,
        ),
      radius = orbRadius * 1.62f,
      center = center,
    )

    // 2. Subtle volumetric heat haze rising softly around the upper ring
    for (h in 0 until 7) {
      val drift = (elapsedSec * 0.22f + h * 0.143f) % 1f
      val baseAngle = -Math.PI.toFloat() * 0.5f + sin(h * 1.9f + elapsedSec * 0.6f) * 0.72f
      val dist = orbRadius * (0.94f + drift * 0.34f)
      val puffCenter =
        Offset(
          cx + cos(baseAngle) * dist,
          cy + sin(baseAngle) * dist - 14.dp.toPx() * drift,
        )
      val puffAlpha = sin(drift * Math.PI.toFloat()).coerceIn(0f, 1f) * 0.11f
      val puffRadius = orbRadius * (0.22f + drift * 0.14f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                emberGlowWarm.copy(alpha = puffAlpha),
                emberGlowDeep.copy(alpha = puffAlpha * 0.45f),
                Color.Transparent,
              ),
            center = puffCenter,
            radius = puffRadius,
          ),
        radius = puffRadius,
        center = puffCenter,
      )
    }

    // 3. Expanding shockwave rings (3 pulses on lock-in)
    val wave = shockwave.value
    if (wave in 0.01f..0.99f) {
      val waveRadius = orbRadius * (1.0f + wave * 1.3f)
      val waveAlpha = (1f - wave).coerceIn(0f, 1f)
      drawCircle(
        color = ElectricCyan.copy(alpha = waveAlpha * 0.72f),
        radius = waveRadius,
        center = center,
        style = Stroke(width = 2.5.dp.toPx()),
      )
      drawCircle(
        color = emberGlowWarm.copy(alpha = waveAlpha * 0.18f),
        radius = waveRadius,
        center = center,
        style = Stroke(width = 7.dp.toPx()),
      )
    }

    // 4. Fine forge embers drifting gently upward
    embers.forEach { ember ->
      val life = (elapsedSec * ember.speed + ember.phaseOffset) % 1f
      val sway = sin(elapsedSec * 2.2f + ember.phaseOffset * 18f) * 8.dp.toPx()
      val startAngle = -Math.PI.toFloat() * 0.5f + ember.xSpread * 1.15f
      val startPt =
        Offset(
          cx + cos(startAngle) * orbRadius,
          cy + sin(startAngle) * orbRadius,
        )
      val x = startPt.x + sway + ember.xSpread * 10.dp.toPx() * life
      val y = startPt.y - (42.dp.toPx() * life)
      val alpha = sin(life * Math.PI.toFloat()).coerceIn(0f, 1f) * 0.68f
      val speckColor =
        when {
          ember.isCoolSpark -> lightningFilament
          life < 0.35f -> emberCore
          else -> emberGlowWarm
        }
      // Subtle ember glow + pinpoint hot core
      drawCircle(
        color = speckColor.copy(alpha = alpha * 0.28f),
        radius = (ember.sizeDp * 2.1f).dp.toPx(),
        center = Offset(x, y),
      )
      drawCircle(
        color = speckColor.copy(alpha = alpha),
        radius = ember.sizeDp.dp.toPx(),
        center = Offset(x, y),
      )
    }

    // 5. Realistic, faded, hair-thin branching lightning discharges
    // Each bolt has its own asynchronous flash-and-fade lifecycle so it breathes naturally.
    val slotCount = 6
    for (slot in 0 until slotCount) {
      val cycleSec = 1.15f + (slot % 3) * 0.38f
      val phaseTotal = (elapsedSec + slot * 0.47f) / cycleSec
      val cycleIdx = phaseTotal.toInt()
      val localT = phaseTotal - cycleIdx

      // Active for the first ~55% of each slot's cycle with crisp flash & smooth fade-out
      if (localT < 0.58f) {
        val fadeEnv =
          if (localT < 0.06f) {
            localT / 0.06f
          } else {
            val decay = 1f - ((localT - 0.06f) / 0.52f)
            decay * decay
          }.coerceIn(0f, 1f)

        val rng = Random(cycleIdx * 1009 + slot * 137 + 19)
        val baseAngle =
          (slot.toFloat() / slotCount) * (2f * Math.PI.toFloat()) +
            (rng.nextFloat() - 0.5f) * 0.9f
        val startR = orbRadius * 0.98f
        val endR = orbRadius * (1.24f + rng.nextFloat() * 0.26f)
        val segments = 10

        val pts = ArrayList<Offset>(segments + 1)
        var curAngle = baseAngle
        for (s in 0..segments) {
          val frac = s.toFloat() / segments
          val r = startR + (endR - startR) * frac
          if (s > 0) {
            curAngle += (rng.nextFloat() - 0.5f) * 0.14f
          }
          pts.add(Offset(cx + cos(curAngle) * r, cy + sin(curAngle) * r))
        }

        val isWarmArc = slot % 3 == 1
        val haloColor = if (isWarmArc) warmLightningHalo else lightningHalo
        val coreColor = if (isWarmArc) emberCore else lightningFilament

        // Draw segment-by-segment so lightning fades gently out toward the tips
        for (s in 0 until segments) {
          val segFrac = s.toFloat() / segments
          val tipFade = (1f - segFrac * 0.92f).coerceIn(0f, 1f)
          val segAlpha = fadeEnv * tipFade

          drawLine(
            color = haloColor.copy(alpha = segAlpha * 0.20f),
            start = pts[s],
            end = pts[s + 1],
            strokeWidth = (3.4f * (1f - segFrac * 0.55f)).dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = coreColor.copy(alpha = segAlpha * 0.62f),
            start = pts[s],
            end = pts[s + 1],
            strokeWidth = (0.85f * (1f - segFrac * 0.5f)).dp.toPx(),
            cap = StrokeCap.Round,
          )
        }

        // Delicate micro-fork branching cleanly off segment 3 or 4
        val branchStartIdx = 3 + (slot % 2)
        val origin = pts[branchStartIdx]
        val branchSteps = 5
        var bAngle = curAngle + (if (rng.nextBoolean()) 0.42f else -0.42f)
        var prevPt = origin
        val branchStepLen = (orbRadius * 0.20f) / branchSteps
        for (bs in 0 until branchSteps) {
          val bFade = (1f - (bs.toFloat() / branchSteps)) * fadeEnv * 0.72f
          bAngle += (rng.nextFloat() - 0.5f) * 0.25f
          val nextPt =
            Offset(
              prevPt.x + cos(bAngle) * branchStepLen,
              prevPt.y + sin(bAngle) * branchStepLen,
            )
          drawLine(
            color = haloColor.copy(alpha = bFade * 0.16f),
            start = prevPt,
            end = nextPt,
            strokeWidth = 2.0.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = coreColor.copy(alpha = bFade * 0.50f),
            start = prevPt,
            end = nextPt,
            strokeWidth = 0.55.dp.toPx(),
            cap = StrokeCap.Round,
          )
          prevPt = nextPt
        }
      }
    }

    // 6. Quiet surface corona arcs gliding along the ring edge
    for (aIdx in 0 until 4) {
      val cycleSec = 0.9f + aIdx * 0.35f
      val phaseTotal = (elapsedSec + aIdx * 0.61f) / cycleSec
      val cycleIdx = phaseTotal.toInt()
      val localT = phaseTotal - cycleIdx
      if (localT < 0.45f) {
        val env = sin((localT / 0.45f) * Math.PI.toFloat()).coerceIn(0f, 1f) * 0.65f
        val rng = Random(cycleIdx * 401 + aIdx * 73)
        val arcStart = rng.nextFloat() * (2f * Math.PI.toFloat())
        val arcSpan = 0.40f + rng.nextFloat() * 0.40f
        val steps = 10
        var prev: Offset? = null
        val isWarm = aIdx == 2
        val arcHalo = if (isWarm) warmLightningHalo else lightningHalo
        val arcCore = if (isWarm) emberCore else lightningFilament

        for (s in 0..steps) {
          val frac = s.toFloat() / steps
          val ang = arcStart + arcSpan * frac
          val radialOffset = if (s == 0 || s == steps) 0f else (rng.nextFloat() - 0.5f) * 6.dp.toPx()
          val r = orbRadius + radialOffset
          val pt = Offset(cx + cos(ang) * r, cy + sin(ang) * r)
          if (prev != null) {
            val edgeFade = sin(frac * Math.PI.toFloat()).coerceIn(0.15f, 1f)
            drawLine(
              color = arcHalo.copy(alpha = env * edgeFade * 0.24f),
              start = prev,
              end = pt,
              strokeWidth = 3.2.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = arcCore.copy(alpha = env * edgeFade * 0.72f),
              start = prev,
              end = pt,
              strokeWidth = 0.85.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
          prev = pt
        }
      }
    }
  }
}
