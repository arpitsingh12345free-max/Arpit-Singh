package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    UserProfileEntity::class,
    RoadmapDayEntity::class,
    WeightLogEntity::class,
    ProgressPhotoEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class KineticDatabase : RoomDatabase() {
  abstract fun kineticDao(): KineticDao

  companion object {
    @Volatile private var instance: KineticDatabase? = null

    fun getInstance(context: Context): KineticDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                KineticDatabase::class.java,
                "kinetic210.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
