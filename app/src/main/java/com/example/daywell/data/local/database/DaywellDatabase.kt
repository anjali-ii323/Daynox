package com.example.daywell.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.daywell.data.local.dao.ActivityDao
import com.example.daywell.data.local.dao.ActivityRecordDao
import com.example.daywell.data.local.entity.ActivityEntity
import com.example.daywell.data.local.entity.ActivityRecordEntity

@Database(
    entities = [ActivityEntity::class, ActivityRecordEntity::class],
    version = 4,
    exportSchema = false
)
abstract class DaywellDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
    abstract fun activityRecordDao(): ActivityRecordDao
}
