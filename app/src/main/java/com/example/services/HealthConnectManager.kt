package com.example.services

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Mass
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

data class HealthSyncSnapshot(
  val sdkAvailable: Boolean,
  val hasPermissions: Boolean,
  val todaySteps: Long = 0L,
  val latestWeightKg: Double? = null,
  val statusMessage: String = "",
)

class HealthConnectManager(private val context: Context) {

  val requiredPermissions: Set<String> =
    setOf(
      HealthPermission.getReadPermission(StepsRecord::class),
      HealthPermission.getReadPermission(WeightRecord::class),
      HealthPermission.getWritePermission(WeightRecord::class),
    )

  fun createPermissionContract() = PermissionController.createRequestPermissionResultContract()

  fun isSdkAvailable(): Boolean {
    return HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
  }

  private fun clientOrNull(): HealthConnectClient? {
    return if (isSdkAvailable()) HealthConnectClient.getOrCreate(context) else null
  }

  suspend fun readSnapshot(): HealthSyncSnapshot {
    val client =
      clientOrNull()
        ?: return HealthSyncSnapshot(
          sdkAvailable = false,
          hasPermissions = false,
          statusMessage = "Health Connect is not available on this Android device.",
        )

    return runCatching {
        val granted = client.permissionController.getGrantedPermissions()
        val hasAll = granted.containsAll(requiredPermissions)
        if (!hasAll) {
          return HealthSyncSnapshot(
            sdkAvailable = true,
            hasPermissions = false,
            statusMessage = "Grant Health Connect permissions to sync steps and weight.",
          )
        }

        val zone = ZoneId.systemDefault()
        val startOfDay = LocalDate.now(zone).atStartOfDay(zone).toInstant()
        val now = Instant.now()

        val stepsResponse =
          client.aggregate(
            AggregateRequest(
              metrics = setOf(StepsRecord.COUNT_TOTAL),
              timeRangeFilter = TimeRangeFilter.between(startOfDay, now),
            )
          )
        val todaySteps = stepsResponse[StepsRecord.COUNT_TOTAL] ?: 0L

        val weightResponse =
          client.readRecords(
            ReadRecordsRequest(
              recordType = WeightRecord::class,
              timeRangeFilter = TimeRangeFilter.between(now.minusSeconds(60L * 60 * 24 * 30), now),
            )
          )
        val latestWeight = weightResponse.records.maxByOrNull { it.time }?.weight?.inKilograms

        HealthSyncSnapshot(
          sdkAvailable = true,
          hasPermissions = true,
          todaySteps = todaySteps,
          latestWeightKg = latestWeight,
          statusMessage = "Synced with Health Connect",
        )
      }
      .getOrElse { error ->
        HealthSyncSnapshot(
          sdkAvailable = true,
          hasPermissions = false,
          statusMessage = error.localizedMessage ?: "Unable to read Health Connect data",
        )
      }
  }

  suspend fun writeWeight(weightKg: Double): Result<Unit> {
    val client =
      clientOrNull()
        ?: return Result.failure(IllegalStateException("Health Connect unavailable"))
    return runCatching {
      val now = Instant.now()
      val offset = ZoneOffset.systemDefault().rules.getOffset(now)
      val record =
        WeightRecord(
          time = now,
          zoneOffset = offset,
          weight = Mass.kilograms(weightKg),
          metadata = Metadata.manualEntry(),
        )
      client.insertRecords(listOf(record))
    }
  }
}
