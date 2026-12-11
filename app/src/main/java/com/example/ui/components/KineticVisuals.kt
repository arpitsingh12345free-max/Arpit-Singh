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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import com.example.models.WeightEntryUi
import com.example.services.TransformationCalculator
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.SignalYellow
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun OnboardingStepBar(
  currentStep: Int,
  totalSteps: Int = 4,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    repeat(totalSteps) { index ->
      val active = index <= currentStep
      Box(
        modifier =
          Modifier.weight(1f)
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
              if (active) SignalYellow
              else MaterialTheme.colorScheme.surfaceVariant
            )
      )
    }
  }
}

@Composable
fun BmiSlidingGauge(
  bmi: Double,
  modifier: Modifier = Modifier,
) {
  // Map BMI 12..38 onto 0f..1f
  val normalizedTarget = ((bmi.toFloat() - 12f) / (38f - 12f)).coerceIn(0.02f, 0.98f)
  val animatedMarker by
    animateFloatAsState(
      targetValue = normalizedTarget,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
      label = "bmi_marker",
    )

  Column(
    modifier =
      modifier.fillMaxWidth().semantics {
        contentDescription = "BMI gauge marker at ${String.format("%.1f", bmi)}"
      }
  ) {
    Canvas(modifier = Modifier.fillMaxWidth().height(42.dp)) {
      val barTop = size.height * 0.45f
      val barHeight = 16.dp.toPx()
      val totalW = size.width

      val underweightStop = ((18.5f - 12f) / 26f) * totalW
      val healthyStop = ((25.0f - 12f) / 26f) * totalW

      // Underweight segment
      drawRoundRect(
        color = ElectricCyan,
        topLeft = Offset(0f, barTop),
        size = Size(underweightStop - 2.dp.toPx(), barHeight),
        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
      )
      // Healthy segment
      drawRoundRect(
        color = EmeraldMint,
        topLeft = Offset(underweightStop + 2.dp.toPx(), barTop),
        size = Size((healthyStop - underweightStop) - 4.dp.toPx(), barHeight),
        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
      )
      // Above range segment
      drawRoundRect(
        color = SignalYellow,
        topLeft = Offset(healthyStop + 2.dp.toPx(), barTop),
        size = Size((totalW - healthyStop) - 2.dp.toPx(), barHeight),
        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
      )

      // Sliding marker pin
      val markerX = animatedMarker * totalW
      drawLine(
        color = CobaltBlue,
        start = Offset(markerX, barTop - 8.dp.toPx()),
        end = Offset(markerX, barTop + barHeight + 6.dp.toPx()),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawCircle(
        color = Color.White,
        radius = 8.dp.toPx(),
        center = Offset(markerX, barTop - 8.dp.toPx()),
      )
      drawCircle(
        color = CobaltBlue,
        radius = 5.5.dp.toPx(),
        center = Offset(markerX, barTop - 8.dp.toPx()),
      )
    }

    Spacer(modifier = Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text("Under <18.5", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
      Text("Healthy 18.5–24.9", style = MaterialTheme.typography.labelSmall, color = EmeraldMint)
      Text("Above 25+", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
  val lineColor = CobaltBlue
  val targetColor = SignalYellow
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
        color = MaterialTheme.colorScheme.primary,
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

      // Horizontal guide lines
      for (i in 0..3) {
        val y = padY + (chartH / 3f) * i
        drawLine(
          color = gridColor.copy(alpha = 0.45f),
          start = Offset(padX, y),
          end = Offset(size.width - padX, y),
          strokeWidth = 1.dp.toPx(),
        )
      }

      // Target weight dashed line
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

private data class ConfettiParticle(
  val angleRad: Float,
  val speed: Float,
  val color: Color,
  val sizeDp: Float,
)

@Composable
fun ConfettiBurstOverlay(
  triggerKey: Int?,
  onFinished: () -> Unit,
) {
  if (triggerKey == null) return

  val progress = remember(triggerKey) { Animatable(0f) }
  val particles =
    remember(triggerKey) {
      val palette = listOf(CobaltBlue, SignalYellow, EmeraldMint, ElectricCyan, CoralAlert)
      List(48) { idx ->
        ConfettiParticle(
          angleRad = Random(idx + triggerKey * 31).nextFloat() * (2f * Math.PI.toFloat()),
          speed = 0.35f + Random(idx * 7 + triggerKey).nextFloat() * 0.65f,
          color = palette[idx % palette.size],
          sizeDp = 5f + (idx % 5) * 1.5f,
        )
      }
    }

  LaunchedEffect(triggerKey) {
    progress.snapTo(0f)
    progress.animateTo(1f, animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing))
    onFinished()
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val t = progress.value
      val originX = size.width / 2f
      val originY = size.height * 0.36f
      val maxDist = size.minDimension * 0.62f
      val alpha = (1f - t).coerceIn(0f, 1f)

      particles.forEach { p ->
        val dist = maxDist * p.speed * t
        val gravity = 220.dp.toPx() * t * t
        val x = originX + cos(p.angleRad) * dist
        val y = originY + sin(p.angleRad) * dist + gravity
        drawCircle(
          color = p.color.copy(alpha = alpha),
          radius = p.sizeDp.dp.toPx() * (1f - t * 0.3f),
          center = Offset(x, y),
        )
      }
    }
  }
}
