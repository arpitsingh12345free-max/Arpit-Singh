package com.example.services

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.models.ReminderSettings
import java.util.Calendar

class ReminderBroadcastReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val type = intent.getStringExtra(EXTRA_TYPE) ?: TYPE_WORKOUT
    NotificationHelper.ensureChannel(context)

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val pendingOpen =
      PendingIntent.getActivity(
        context,
        type.hashCode(),
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val (title, body, notificationId) =
      if (type == TYPE_MEAL) {
        Triple(
          "Fuel your Kinetic 210 plan",
          "Check your protein and hydration targets for today's meals.",
          NOTIFICATION_ID_MEAL,
        )
      } else {
        Triple(
          "Time for today's Kinetic 210 workout",
          "Tap to open today's roadmap session and keep your streak alive.",
          NOTIFICATION_ID_WORKOUT,
        )
      }

    val notification =
      NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher_round)
        .setContentTitle(title)
        .setContentText(body)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .setContentIntent(pendingOpen)
        .build()

    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    manager.notify(notificationId, notification)
  }

  companion object {
    const val EXTRA_TYPE = "reminder_type"
    const val TYPE_WORKOUT = "workout"
    const val TYPE_MEAL = "meal"
    private const val NOTIFICATION_ID_WORKOUT = 2101
    private const val NOTIFICATION_ID_MEAL = 2102
  }
}

object NotificationHelper {
  const val CHANNEL_ID = "kinetic_210_reminders"

  fun ensureChannel(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (manager.getNotificationChannel(CHANNEL_ID) == null) {
      val channel =
        NotificationChannel(
            CHANNEL_ID,
            "Workout & Meal Reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
          )
          .apply { description = "Daily workout and nutrition check-in reminders from Kinetic 210." }
      manager.createNotificationChannel(channel)
    }
  }

  fun scheduleReminders(context: Context, settings: ReminderSettings) {
    ensureChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    scheduleDailyAlarm(
      context = context,
      alarmManager = alarmManager,
      enabled = settings.workoutEnabled,
      type = ReminderBroadcastReceiver.TYPE_WORKOUT,
      requestCode = 101,
      hour = settings.workoutHour,
      minute = settings.workoutMinute,
    )

    scheduleDailyAlarm(
      context = context,
      alarmManager = alarmManager,
      enabled = settings.mealEnabled,
      type = ReminderBroadcastReceiver.TYPE_MEAL,
      requestCode = 102,
      hour = settings.mealHour,
      minute = settings.mealMinute,
    )
  }

  fun cancelAll(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    cancelAlarm(context, alarmManager, ReminderBroadcastReceiver.TYPE_WORKOUT, 101)
    cancelAlarm(context, alarmManager, ReminderBroadcastReceiver.TYPE_MEAL, 102)
  }

  private fun scheduleDailyAlarm(
    context: Context,
    alarmManager: AlarmManager,
    enabled: Boolean,
    type: String,
    requestCode: Int,
    hour: Int,
    minute: Int,
  ) {
    val intent =
      Intent(context, ReminderBroadcastReceiver::class.java).apply {
        putExtra(ReminderBroadcastReceiver.EXTRA_TYPE, type)
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    if (!enabled) {
      alarmManager.cancel(pendingIntent)
      return
    }

    val calendar =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) {
          add(Calendar.DAY_OF_YEAR, 1)
        }
      }

    alarmManager.setInexactRepeating(
      AlarmManager.RTC_WAKEUP,
      calendar.timeInMillis,
      AlarmManager.INTERVAL_DAY,
      pendingIntent,
    )
  }

  private fun cancelAlarm(
    context: Context,
    alarmManager: AlarmManager,
    type: String,
    requestCode: Int,
  ) {
    val intent =
      Intent(context, ReminderBroadcastReceiver::class.java).apply {
        putExtra(ReminderBroadcastReceiver.EXTRA_TYPE, type)
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.cancel(pendingIntent)
  }
}
