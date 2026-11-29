package com.example.daywell.data.repository

import com.example.daywell.data.local.dao.ActivityDao
import com.example.daywell.data.local.dao.ActivityRecordDao
import com.example.daywell.data.local.entity.ActivityEntity
import com.example.daywell.data.local.entity.ActivityRecordEntity
import com.example.daywell.domain.model.ActivityItem
import com.example.daywell.domain.model.ActivityRecord
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.domain.model.StreakInsights
import com.example.daywell.domain.usecase.StreakCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class ActivityRepository @Inject constructor(
    private val activityDao: ActivityDao,
    private val activityRecordDao: ActivityRecordDao,
    private val authRepository: AuthRepository
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private fun getUserId(): String = authRepository.getCurrentUserId()

    fun getAllActivitiesWithStats(): Flow<List<ActivityWithStats>> {
        return authRepository.currentUser.flatMapLatest { user ->
            val uid = user?.uid ?: ""
            combine(
                activityDao.getAllActivities(uid),
                activityRecordDao.getAllRecords(uid)
            ) { entities, records ->
                val recordsByActivity = records.groupBy { it.activityId }
                val today = LocalDate.now()

                entities.map { entity ->
                    val activityItem = entity.toDomain()
                    val activityRecords = (recordsByActivity[entity.id] ?: emptyList()).map { it.toDomain() }
                    StreakCalculator.calculateStats(activityItem, activityRecords, today)
                }
            }
        }
    }

    fun getArchivedActivitiesWithStats(): Flow<List<ActivityWithStats>> {
        return authRepository.currentUser.flatMapLatest { user ->
            val uid = user?.uid ?: ""
            combine(
                activityDao.getArchivedActivities(uid),
                activityRecordDao.getAllRecords(uid)
            ) { entities, records ->
                val recordsByActivity = records.groupBy { it.activityId }
                val today = LocalDate.now()

                entities.map { entity ->
                    val activityItem = entity.toDomain()
                    val activityRecords = (recordsByActivity[entity.id] ?: emptyList()).map { it.toDomain() }
                    StreakCalculator.calculateStats(activityItem, activityRecords, today)
                }
            }
        }
    }

    fun getActivityWithStats(activityId: Int): Flow<ActivityWithStats?> {
        val uid = getUserId()
        return combine(
            activityDao.getActivityById(activityId, uid),
            activityRecordDao.getRecordsForActivity(activityId, uid)
        ) { entity, records ->
            if (entity == null) null
            else {
                val activityItem = entity.toDomain()
                val domainRecords = records.map { it.toDomain() }
                StreakCalculator.calculateStats(activityItem, domainRecords, LocalDate.now())
            }
        }
    }

    fun getStreakInsights(activityId: Int): Flow<StreakInsights?> {
        val uid = getUserId()
        return combine(
            activityDao.getActivityById(activityId, uid),
            activityRecordDao.getRecordsForActivity(activityId, uid)
        ) { entity, records ->
            if (entity == null) null
            else {
                val activityItem = entity.toDomain()
                val domainRecords = records.map { it.toDomain() }
                StreakCalculator.computeStreakInsights(activityItem, domainRecords, LocalDate.now())
            }
        }
    }

    fun getMonthlyRecords(activityId: Int, yearMonth: YearMonth): Flow<Map<LocalDate, ActivityRecord>> {
        val uid = getUserId()
        val monthPrefix = String.format("%04d-%02d", yearMonth.year, yearMonth.monthValue)
        return activityRecordDao.getRecordsForMonth(activityId, monthPrefix, uid).map { list ->
            list.map { it.toDomain() }.associateBy { it.date }
        }
    }

    suspend fun createActivity(
        name: String,
        description: String,
        targetDaysPerWeek: Int,
        scheduledDays: Set<Int>,
        category: String,
        iconName: String = "routine"
    ): Long {
        val uid = getUserId()
        val entity = ActivityEntity(
            userId = uid,
            name = name.trim(),
            description = description.trim(),
            targetDaysPerWeek = targetDaysPerWeek.coerceIn(1, 7),
            scheduledDaysOfWeek = scheduledDays.sorted().joinToString(","),
            category = category.trim().ifEmpty { "Personal Growth" },
            iconName = iconName
        )
        return activityDao.insertActivity(entity)
    }

    suspend fun updateActivity(
        id: Int,
        name: String,
        description: String,
        targetDaysPerWeek: Int,
        scheduledDays: Set<Int>,
        category: String,
        iconName: String = "routine"
    ) {
        val uid = getUserId()
        val existing = activityDao.getActivityByIdDirect(id, uid) ?: return
        val updated = existing.copy(
            name = name.trim(),
            description = description.trim(),
            targetDaysPerWeek = targetDaysPerWeek.coerceIn(1, 7),
            scheduledDaysOfWeek = scheduledDays.sorted().joinToString(","),
            category = category.trim().ifEmpty { "Personal Growth" },
            iconName = iconName
        )
        activityDao.updateActivity(updated)
    }

    suspend fun archiveActivity(activityId: Int) {
        activityDao.archiveActivity(activityId, getUserId())
    }

    suspend fun unarchiveActivity(activityId: Int) {
        activityDao.unarchiveActivity(activityId, getUserId())
    }

    suspend fun deleteActivity(activityId: Int) {
        val uid = getUserId()
        activityRecordDao.deleteAllRecordsForActivity(activityId, uid)
        activityDao.deleteActivity(activityId, uid)
    }

    suspend fun toggleTodayCompletion(activityId: Int): Boolean {
        return toggleDateCompletion(activityId, LocalDate.now())
    }

    suspend fun toggleDateCompletion(activityId: Int, date: LocalDate, photoUri: String? = null, note: String? = null): Boolean {
        val uid = getUserId()
        val dateStr = date.format(dateFormatter)
        val existing = activityRecordDao.getRecordDirect(activityId, dateStr, uid)
        return if (existing != null) {
            activityRecordDao.deleteRecord(activityId, dateStr, uid)
            false
        } else {
            activityRecordDao.insertRecord(
                ActivityRecordEntity(
                    userId = uid,
                    activityId = activityId,
                    date = dateStr,
                    completedAt = System.currentTimeMillis(),
                    photoUri = photoUri,
                    note = note
                )
            )
            true
        }
    }

    suspend fun setDateCompletion(
        activityId: Int,
        date: LocalDate,
        completed: Boolean,
        photoUri: String? = null,
        note: String? = null
    ) {
        val uid = getUserId()
        val dateStr = date.format(dateFormatter)
        val existing = activityRecordDao.getRecordDirect(activityId, dateStr, uid)
        if (completed) {
            if (existing != null) {
                activityRecordDao.updateRecord(
                    existing.copy(
                        photoUri = photoUri ?: existing.photoUri,
                        note = note ?: existing.note
                    )
                )
            } else {
                activityRecordDao.insertRecord(
                    ActivityRecordEntity(
                        userId = uid,
                        activityId = activityId,
                        date = dateStr,
                        completedAt = System.currentTimeMillis(),
                        photoUri = photoUri,
                        note = note
                    )
                )
            }
        } else {
            if (existing != null) {
                activityRecordDao.deleteRecord(activityId, dateStr, uid)
            }
        }
    }

    suspend fun attachPhotoProof(activityId: Int, date: LocalDate, photoUri: String) {
        val uid = getUserId()
        val dateStr = date.format(dateFormatter)
        val existing = activityRecordDao.getRecordDirect(activityId, dateStr, uid)
        if (existing != null) {
            activityRecordDao.updateRecord(existing.copy(photoUri = photoUri))
        } else {
            activityRecordDao.insertRecord(
                ActivityRecordEntity(
                    userId = uid,
                    activityId = activityId,
                    date = dateStr,
                    photoUri = photoUri
                )
            )
        }
    }

    suspend fun removePhotoProof(activityId: Int, date: LocalDate) {
        val uid = getUserId()
        val dateStr = date.format(dateFormatter)
        val existing = activityRecordDao.getRecordDirect(activityId, dateStr, uid)
        if (existing != null) {
            activityRecordDao.updateRecord(existing.copy(photoUri = null))
        }
    }

    suspend fun deduplicateActivities() {
        val uid = getUserId()
        val activeActivities = activityDao.getAllActiveActivitiesDirect(uid)
        val grouped = activeActivities.groupBy { it.name.trim().lowercase() }
        for ((_, group) in grouped) {
            if (group.size > 1) {
                val scored = group.map { entity ->
                    val records = activityRecordDao.getRecordsForActivityDirect(entity.id, uid)
                    entity to records
                }
                val sorted = scored.sortedWith(
                    compareByDescending<Pair<ActivityEntity, List<ActivityRecordEntity>>> { it.second.size }
                        .thenBy { it.first.createdAt }
                )
                val (keeper, keeperRecords) = sorted.first()
                val keeperDates = keeperRecords.map { it.date }.toSet()

                val duplicates = sorted.drop(1)
                for ((dup, dupRecords) in duplicates) {
                    for (record in dupRecords) {
                        if (!keeperDates.contains(record.date)) {
                            activityRecordDao.insertRecord(
                                record.copy(id = 0, activityId = keeper.id)
                            )
                        }
                    }
                    deleteActivity(dup.id)
                }
            }
        }
    }

    suspend fun seedStarterActivitiesIfEmpty() {
        val uid = getUserId()
        val existing = activityDao.getAllActiveActivitiesDirect(uid)
        if (existing.isEmpty()) {
            val now = System.currentTimeMillis()
            val starters = listOf(
                ActivityEntity(userId = uid, name = "Daily Reading", category = "Personal Growth", iconName = "reading", targetDaysPerWeek = 7, scheduledDaysOfWeek = "1,2,3,4,5,6,7", createdAt = now),
                ActivityEntity(userId = uid, name = "Deep Work", category = "Personal Growth", iconName = "work", targetDaysPerWeek = 7, scheduledDaysOfWeek = "1,2,3,4,5,6,7", createdAt = now + 1),
                ActivityEntity(userId = uid, name = "Morning Meditation", category = "Personal Growth", iconName = "meditation", targetDaysPerWeek = 7, scheduledDaysOfWeek = "1,2,3,4,5,6,7", createdAt = now + 2),
                ActivityEntity(userId = uid, name = "Physical Training", category = "Personal Growth", iconName = "workout", targetDaysPerWeek = 7, scheduledDaysOfWeek = "1,2,3,4,5,6,7", createdAt = now + 3)
            )
            starters.forEach { activityDao.insertActivity(it) }
        }
    }

    suspend fun doesActivityExist(name: String): Boolean {
        val uid = getUserId()
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        val active = activityDao.getAllActiveActivitiesDirect(uid)
        return active.any { it.name.trim().equals(trimmed, ignoreCase = true) }
    }

    private fun ActivityEntity.toDomain(): ActivityItem {
        val days = scheduledDaysOfWeek.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
            .ifEmpty { setOf(1, 2, 3, 4, 5, 6, 7) }

        return ActivityItem(
            id = id,
            name = name,
            description = description,
            createdAt = createdAt,
            isArchived = isArchived,
            targetDaysPerWeek = targetDaysPerWeek,
            scheduledDaysOfWeek = days,
            category = category,
            iconName = iconName
        )
    }

    private fun ActivityRecordEntity.toDomain(): ActivityRecord {
        val parsedDate = try {
            LocalDate.parse(date, dateFormatter)
        } catch (e: Exception) {
            LocalDate.now()
        }
        return ActivityRecord(
            id = id,
            activityId = activityId,
            date = parsedDate,
            completedAt = completedAt,
            photoUri = photoUri,
            note = note
        )
    }
}
