package com.example.daywell.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_records",
    indices = [
        Index(value = ["activityId", "date"], unique = true),
        Index(value = ["activityId"]),
        Index(value = ["date"]),
        Index(value = ["userId"])
    ]
)
data class ActivityRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "",
    val activityId: Int,
    val date: String, // Format: YYYY-MM-DD
    val completedAt: Long = System.currentTimeMillis(),
    val photoUri: String? = null,
    val note: String? = null
)
