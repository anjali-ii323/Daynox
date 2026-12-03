package com.example.daywell.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.daywell.data.local.entity.ActivityRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ActivityRecordEntity): Long

    @Update
    suspend fun updateRecord(record: ActivityRecordEntity)

    @Query("DELETE FROM activity_records WHERE activityId = :activityId AND date = :date AND userId = :userId")
    suspend fun deleteRecord(activityId: Int, date: String, userId: String)

    @Query("SELECT * FROM activity_records WHERE activityId = :activityId AND date = :date AND userId = :userId LIMIT 1")
    suspend fun getRecordDirect(activityId: Int, date: String, userId: String): ActivityRecordEntity?

    @Query("SELECT * FROM activity_records WHERE activityId = :activityId AND date = :date AND userId = :userId LIMIT 1")
    fun getRecordFlow(activityId: Int, date: String, userId: String): Flow<ActivityRecordEntity?>

    @Query("SELECT * FROM activity_records WHERE activityId = :activityId AND userId = :userId ORDER BY date DESC")
    fun getRecordsForActivity(activityId: Int, userId: String): Flow<List<ActivityRecordEntity>>

    @Query("SELECT * FROM activity_records WHERE activityId = :activityId AND userId = :userId ORDER BY date DESC")
    suspend fun getRecordsForActivityDirect(activityId: Int, userId: String): List<ActivityRecordEntity>

    @Query("SELECT * FROM activity_records WHERE date = :date AND userId = :userId")
    fun getRecordsForDate(date: String, userId: String): Flow<List<ActivityRecordEntity>>

    @Query("SELECT * FROM activity_records WHERE date = :date AND userId = :userId")
    suspend fun getRecordsForDateDirect(date: String, userId: String): List<ActivityRecordEntity>

    @Query("SELECT * FROM activity_records WHERE activityId = :activityId AND date LIKE :monthPrefix || '%' AND userId = :userId ORDER BY date ASC")
    fun getRecordsForMonth(activityId: Int, monthPrefix: String, userId: String): Flow<List<ActivityRecordEntity>>

    @Query("SELECT * FROM activity_records WHERE userId = :userId ORDER BY date DESC")
    fun getAllRecords(userId: String): Flow<List<ActivityRecordEntity>>

    @Query("DELETE FROM activity_records WHERE activityId = :activityId AND userId = :userId")
    suspend fun deleteAllRecordsForActivity(activityId: Int, userId: String)

    @Query("UPDATE activity_records SET userId = :toUid WHERE userId = :fromUid")
    suspend fun migrateRecordsUserId(fromUid: String, toUid: String)

    @Query("DELETE FROM activity_records WHERE userId = :userId")
    suspend fun deleteAllRecordsForUser(userId: String)

    @Query("SELECT photoUri FROM activity_records WHERE userId = :userId AND date LIKE :monthPrefix || '%' AND photoUri IS NOT NULL AND photoUri != ''")
    suspend fun getMonthPhotoUrisDirect(monthPrefix: String, userId: String): List<String>
}
