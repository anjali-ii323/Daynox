package com.example.daywell.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String = "",
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val targetDaysPerWeek: Int = 7,
    val scheduledDaysOfWeek: String = "1,2,3,4,5,6,7", // 1=Monday .. 7=Sunday
    val category: String = "Personal Growth",
    val iconName: String = "routine"
)
