package com.example.daywell.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.daywell.data.local.entity.ActivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityEntity): Long

    @Query("SELECT * FROM activities WHERE isArchived = 0 AND userId = :userId ORDER BY createdAt DESC")
    fun getAllActivities(userId: String): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities WHERE isArchived = 0 AND userId = :userId")
    suspend fun getAllActiveActivitiesDirect(userId: String): List<ActivityEntity>

    @Query("SELECT * FROM activities WHERE isArchived = 1 AND userId = :userId ORDER BY createdAt DESC")
    fun getArchivedActivities(userId: String): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities WHERE id = :activityId AND userId = :userId LIMIT 1")
    fun getActivityById(activityId: Int, userId: String): Flow<ActivityEntity?>

    @Query("SELECT * FROM activities WHERE id = :activityId AND userId = :userId LIMIT 1")
    suspend fun getActivityByIdDirect(activityId: Int, userId: String): ActivityEntity?

    @Update
    suspend fun updateActivity(activity: ActivityEntity)

    @Query("UPDATE activities SET isArchived = 1 WHERE id = :activityId AND userId = :userId")
    suspend fun archiveActivity(activityId: Int, userId: String)

    @Query("UPDATE activities SET isArchived = 0 WHERE id = :activityId AND userId = :userId")
    suspend fun unarchiveActivity(activityId: Int, userId: String)

    @Query("DELETE FROM activities WHERE id = :activityId AND userId = :userId")
    suspend fun deleteActivity(activityId: Int, userId: String)

    @Query("SELECT DISTINCT userId FROM activities")
    suspend fun getDistinctUserIds(): List<String>

    @Query("SELECT COUNT(*) FROM activities WHERE userId = :userId")
    suspend fun countActivitiesForUser(userId: String): Int

    @Query("UPDATE activities SET userId = :toUid WHERE userId = :fromUid")
    suspend fun migrateActivitiesUserId(fromUid: String, toUid: String)

    @Query("DELETE FROM activities WHERE userId = :userId")
    suspend fun deleteAllActivitiesForUser(userId: String)
}
