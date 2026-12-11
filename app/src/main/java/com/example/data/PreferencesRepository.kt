package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.models.AppThemeMode
import com.example.models.ReminderSettings
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.kineticDataStore by preferencesDataStore(name = "kinetic210_prefs")

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
    val IS_PREMIUM = booleanPreferencesKey("is_premium")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val WATER_GLASSES = intPreferencesKey("water_glasses")
    val WATER_EPOCH_DAY = longPreferencesKey("water_epoch_day")
    val WORKOUT_REMINDER_ENABLED = booleanPreferencesKey("workout_reminder_enabled")
    val WORKOUT_REMINDER_HOUR = intPreferencesKey("workout_reminder_hour")
    val WORKOUT_REMINDER_MINUTE = intPreferencesKey("workout_reminder_minute")
    val MEAL_REMINDER_ENABLED = booleanPreferencesKey("meal_reminder_enabled")
    val MEAL_REMINDER_HOUR = intPreferencesKey("meal_reminder_hour")
    val MEAL_REMINDER_MINUTE = intPreferencesKey("meal_reminder_minute")
    val WIDGET_TODAY_TITLE = stringPreferencesKey("widget_today_title")
    val WIDGET_TODAY_SUB = stringPreferencesKey("widget_today_sub")
    val WIDGET_STREAK = intPreferencesKey("widget_streak")
  }

  val onboardingComplete: Flow<Boolean> =
    context.kineticDataStore.data.map { it[Keys.ONBOARDING_COMPLETE] ?: false }

  val isPremium: Flow<Boolean> =
    context.kineticDataStore.data.map { it[Keys.IS_PREMIUM] ?: false }

  val themeMode: Flow<AppThemeMode> =
    context.kineticDataStore.data.map { prefs ->
      val raw = prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name
      AppThemeMode.entries.firstOrNull { it.name == raw } ?: AppThemeMode.SYSTEM
    }

  val waterGlassesToday: Flow<Int> =
    context.kineticDataStore.data.map { prefs ->
      val savedDay = prefs[Keys.WATER_EPOCH_DAY] ?: -1L
      val today = LocalDate.now().toEpochDay()
      if (savedDay == today) (prefs[Keys.WATER_GLASSES] ?: 0) else 0
    }

  val reminderSettings: Flow<ReminderSettings> =
    context.kineticDataStore.data.map { prefs ->
      ReminderSettings(
        workoutEnabled = prefs[Keys.WORKOUT_REMINDER_ENABLED] ?: false,
        workoutHour = prefs[Keys.WORKOUT_REMINDER_HOUR] ?: 7,
        workoutMinute = prefs[Keys.WORKOUT_REMINDER_MINUTE] ?: 30,
        mealEnabled = prefs[Keys.MEAL_REMINDER_ENABLED] ?: false,
        mealHour = prefs[Keys.MEAL_REMINDER_HOUR] ?: 12,
        mealMinute = prefs[Keys.MEAL_REMINDER_MINUTE] ?: 30,
      )
    }

  suspend fun setOnboardingComplete(complete: Boolean) {
    context.kineticDataStore.edit { it[Keys.ONBOARDING_COMPLETE] = complete }
  }

  suspend fun setPremium(premium: Boolean) {
    context.kineticDataStore.edit { it[Keys.IS_PREMIUM] = premium }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.kineticDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun adjustWaterGlasses(delta: Int) {
    val today = LocalDate.now().toEpochDay()
    context.kineticDataStore.edit { prefs ->
      val current = if (prefs[Keys.WATER_EPOCH_DAY] == today) (prefs[Keys.WATER_GLASSES] ?: 0) else 0
      prefs[Keys.WATER_EPOCH_DAY] = today
      prefs[Keys.WATER_GLASSES] = (current + delta).coerceIn(0, 20)
    }
  }

  suspend fun updateReminderSettings(settings: ReminderSettings) {
    context.kineticDataStore.edit { prefs ->
      prefs[Keys.WORKOUT_REMINDER_ENABLED] = settings.workoutEnabled
      prefs[Keys.WORKOUT_REMINDER_HOUR] = settings.workoutHour
      prefs[Keys.WORKOUT_REMINDER_MINUTE] = settings.workoutMinute
      prefs[Keys.MEAL_REMINDER_ENABLED] = settings.mealEnabled
      prefs[Keys.MEAL_REMINDER_HOUR] = settings.mealHour
      prefs[Keys.MEAL_REMINDER_MINUTE] = settings.mealMinute
    }
  }

  suspend fun saveWidgetSnapshot(title: String, subtitle: String, streak: Int) {
    context.kineticDataStore.edit { prefs ->
      prefs[Keys.WIDGET_TODAY_TITLE] = title
      prefs[Keys.WIDGET_TODAY_SUB] = subtitle
      prefs[Keys.WIDGET_STREAK] = streak
    }
  }

  suspend fun readWidgetSnapshot(): Triple<String, String, Int> {
    val prefs = context.kineticDataStore.data.first()
    val title = prefs[Keys.WIDGET_TODAY_TITLE] ?: "Ready to start"
    val sub = prefs[Keys.WIDGET_TODAY_SUB] ?: "Open Kinetic 210 to build your roadmap"
    val streak = prefs[Keys.WIDGET_STREAK] ?: 0
    return Triple(title, sub, streak)
  }

  suspend fun isPremiumOnce(): Boolean {
    return context.kineticDataStore.data.first()[Keys.IS_PREMIUM] ?: false
  }

  suspend fun clearAll() {
    context.kineticDataStore.edit { it.clear() }
  }
}
