package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.data.PreferencesRepository

class KineticWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = KineticGlanceWidget()
}

class KineticGlanceWidget : GlanceAppWidget() {

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val prefs = PreferencesRepository(context)
    val (title, subtitle, streak) = prefs.readWidgetSnapshot()
    val isPremium = prefs.isPremiumOnce()

    provideContent {
      WidgetContent(
        title = if (isPremium) title else "Kinetic 210 Today",
        subtitle = if (isPremium) subtitle else "Unlock Pro for live workout & streak sync",
        streak = streak,
        isPremium = isPremium,
      )
    }
  }

  @Composable
  private fun WidgetContent(
    title: String,
    subtitle: String,
    streak: Int,
    isPremium: Boolean,
  ) {
    val obsidian = ColorProvider(Color(0xFF070A14))
    val cyan = ColorProvider(Color(0xFF22E5FF))
    val white = ColorProvider(Color(0xFFEEF3FF))
    val muted = ColorProvider(Color(0xFF9AA6C4))
    val darkInk = ColorProvider(Color(0xFF04111A))

    Column(
      modifier =
        GlanceModifier.fillMaxSize()
          .background(obsidian)
          .cornerRadius(20.dp)
          .padding(14.dp)
          .clickable(actionStartActivity<MainActivity>()),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "KINETIC 210",
          style = TextStyle(color = cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp),
        )
        Spacer(modifier = GlanceModifier.defaultWeight())
        Box(
          modifier =
            GlanceModifier.background(cyan)
              .cornerRadius(12.dp)
              .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
          Text(
            text = if (isPremium) "$streak day streak" else "PRO",
            style = TextStyle(color = darkInk, fontWeight = FontWeight.Bold, fontSize = 11.sp),
          )
        }
      }

      Spacer(modifier = ModifierCompat.height8())

      Text(
        text = title,
        style = TextStyle(color = white, fontWeight = FontWeight.Bold, fontSize = 17.sp),
        maxLines = 1,
      )

      Spacer(modifier = GlanceModifier.height(4.dp))

      Text(
        text = subtitle,
        style = TextStyle(color = muted, fontSize = 12.sp),
        maxLines = 2,
      )
    }
  }

  companion object {
    suspend fun updateAllWidgets(context: Context) {
      KineticGlanceWidget().updateAll(context)
    }
  }
}

private object ModifierCompat {
  @Composable
  fun height8() = GlanceModifier.height(8.dp)
}
