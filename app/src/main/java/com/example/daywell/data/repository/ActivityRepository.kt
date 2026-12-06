package com.example.daywell.data.repository

import android.content.Context
import com.example.daywell.data.local.dao.ActivityDao
import com.example.daywell.data.local.dao.ActivityRecordDao
import com.example.daywell.data.local.entity.ActivityEntity
import com.example.daywell.data.local.entity.ActivityRecordEntity
import com.example.daywell.domain.model.ActivityItem
import com.example.daywell.domain.model.ActivityRecord
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.domain.model.StreakInsights
import com.example.daywell.domain.usecase.StreakCalculator
import com.example.daywell.preferences.DataStoreManager
import com.example.daywell.util.PhotoStorageHelper
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class ActivityRepository @Inject constructor(
    private val activityDao: ActivityDao,
    private val activityRecordDao: ActivityRecordDao,
    private val authRepository: AuthRepository,
    private val dataStoreManager: DataStoreManager,
    @param:ApplicationContext private val context: Context
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()
    private val syncedUids = mutableSetOf<String>()

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Exception) {
        null
    }

    private fun getUserId(): String = authRepository.getCurrentUserId()

    suspend fun clearSyncCache() {
        syncMutex.withLock {
            syncedUids.clear()
        }
    }

    suspend fun clearLocalUserData(uid: String) = withContext(Dispatchers.IO) {
        if (uid.isBlank()) return@withContext
        syncMutex.withLock {
            syncedUids.remove(uid)
            activityRecordDao.deleteAllRecordsForUser(uid)
            activityDao.deleteAllActivitiesForUser(uid)
        }
    }

    suspend fun ensureUserDataSynced() {
        val currentUser = authRepository.currentUser.value ?: return
        val uid = currentUser.uid
        if (uid.isBlank()) return

        syncMutex.withLock {
            if (syncedUids.contains(uid)) return

            try {
                // 1. Recover pre-Firebase offline activities for this same account (without leaking other accounts)
                if (!uid.startsWith("user_")) {
                    val savedEmail = dataStoreManager.userEmail.first()
                    val emailMatches = savedEmail.isBlank() ||
                        savedEmail.equals(currentUser.email, ignoreCase = true)

                    if (emailMatches) {
                        val allUids = activityDao.getDistinctUserIds()
                        val legacyUids = allUids.filter { it.isBlank() || it.startsWith("user_") }
                        for (legacyUid in legacyUids) {
                            activityDao.migrateActivitiesUserId(legacyUid, uid)
                            activityRecordDao.migrateRecordsUserId(legacyUid, uid)
                        }
                    }
                }

                // 2. If still empty locally, pull saved activities & records from Firestore cloud backup
                if (activityDao.countActivitiesForUser(uid) == 0 && firestore != null) {
                    pullFromFirestore(uid)
                } else if (firestore != null) {
                    // Best-effort push existing local items to keep cloud in sync
                    pushAllLocalToFirestore(uid)
                }

                syncedUids.add(uid)
            } catch (_: Exception) {
            }
        }
    }

    private suspend fun pullFromFirestore(uid: String) {
        val db = firestore ?: return
        try {
            withTimeoutOrNull(3500L) {
                val actSnap = db.collection("users").document(uid)
                    .collection("activities").get().await()

                for (doc in actSnap.documents) {
                    val id = (doc.getLong("id") ?: doc.id.toLongOrNull())?.toInt() ?: continue
                    val name = doc.getString("name")?.takeIf { it.isNotBlank() } ?: continue
                    val entity = ActivityEntity(
                        id = id,
                        userId = uid,
                        name = name,
                        description = doc.getString("description") ?: "",
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                        isArchived = doc.getBoolean("isArchived") ?: false,
                        targetDaysPerWeek = (doc.getLong("targetDaysPerWeek") ?: 7L).toInt().coerceIn(1, 7),
                        scheduledDaysOfWeek = doc.getString("scheduledDaysOfWeek") ?: "1,2,3,4,5,6,7",
                        category = doc.getString("category") ?: "Personal Growth",
                        iconName = doc.getString("iconName") ?: "routine"
                    )
                    activityDao.insertActivity(entity)
                }

                val recSnap = db.collection("users").document(uid)
                    .collection("records").get().await()

                for (doc in recSnap.documents) {
                    val activityId = doc.getLong("activityId")?.toInt() ?: continue
                    val date = doc.getString("date")?.takeIf { it.isNotBlank() } ?: continue
                    val record = ActivityRecordEntity(
                        userId = uid,
                        activityId = activityId,
                        date = date,
                        completedAt = doc.getLong("completedAt") ?: System.currentTimeMillis(),
                        photoUri = doc.getString("photoUri"),
                        note = doc.getString("note")
                    )
                    activityRecordDao.insertRecord(record)
                }
            }
        } catch (_: Exception) {
        }
    }

    private suspend fun pushAllLocalToFirestore(uid: String) {
        val active = activityDao.getAllActiveActivitiesDirect(uid)
        val archived = activityDao.getArchivedActivities(uid).first()
        for (entity in active + archived) {
            pushActivityAsync(entity)
            val records = activityRecordDao.getRecordsForActivityDirect(entity.id, uid)
            for (record in records) {
                pushRecordAsync(record)
            }
        }
    }

    suspend fun syncNow(): Result<Unit> = withContext(Dispatchers.IO) {
        val currentUser = authRepository.currentUser.value
        val uid = currentUser?.uid?.takeIf { it.isNotBlank() } ?: getUserId()
        if (uid.isBlank() || firestore == null) {
            return@withContext Result.failure(Exception("Cloud sync unavailable. Check your sign-in status."))
        }

        syncMutex.withLock {
            try {
                val synced = withTimeoutOrNull(8000L) {
                    pushAllLocalToFirestoreSuspend(uid)
                    pullMissingFromFirestore(uid)
                    syncedUids.add(uid)
                    true
                } ?: false

                if (synced) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Sync timed out. Check your internet connection."))
                }
            } catch (e: Exception) {
                Result.failure(Exception(e.localizedMessage ?: "Sync failed. Please try again.", e))
            }
        }
    }

    private suspend fun pullMissingFromFirestore(uid: String) {
        val db = firestore ?: return
        val actSnap = db.collection("users").document(uid)
            .collection("activities").get().await()

        for (doc in actSnap.documents) {
            val id = (doc.getLong("id") ?: doc.id.toLongOrNull())?.toInt() ?: continue
            val name = doc.getString("name")?.takeIf { it.isNotBlank() } ?: continue
            if (activityDao.getActivityByIdDirect(id, uid) == null) {
                val entity = ActivityEntity(
                    id = id,
                    userId = uid,
                    name = name,
                    description = doc.getString("description") ?: "",
                    createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                    isArchived = doc.getBoolean("isArchived") ?: false,
                    targetDaysPerWeek = (doc.getLong("targetDaysPerWeek") ?: 7L).toInt().coerceIn(1, 7),
                    scheduledDaysOfWeek = doc.getString("scheduledDaysOfWeek") ?: "1,2,3,4,5,6,7",
                    category = doc.getString("category") ?: "Personal Growth",
                    iconName = doc.getString("iconName") ?: "routine"
                )
                activityDao.insertActivity(entity)
            }
        }

        val recSnap = db.collection("users").document(uid)
            .collection("records").get().await()

        for (doc in recSnap.documents) {
            val activityId = doc.getLong("activityId")?.toInt() ?: continue
            val date = doc.getString("date")?.takeIf { it.isNotBlank() } ?: continue
            if (activityRecordDao.getRecordDirect(activityId, date, uid) == null) {
                val record = ActivityRecordEntity(
                    userId = uid,
                    activityId = activityId,
                    date = date,
                    completedAt = doc.getLong("completedAt") ?: System.currentTimeMillis(),
                    photoUri = doc.getString("photoUri"),
                    note = doc.getString("note")
                )
                activityRecordDao.insertRecord(record)
            }
        }
    }

    private suspend fun pushAllLocalToFirestoreSuspend(uid: String) {
        val active = activityDao.getAllActiveActivitiesDirect(uid)
        val archived = activityDao.getArchivedActivities(uid).first()
        for (entity in active + archived) {
            pushActivitySuspend(entity)
            val records = activityRecordDao.getRecordsForActivityDirect(entity.id, uid)
            for (record in records) {
                pushRecordSuspend(record)
            }
        }
    }

    private suspend fun pushActivitySuspend(entity: ActivityEntity) {
        val db = firestore ?: return
        if (entity.userId.isBlank()) return
        db.collection("users").document(entity.userId)
            .collection("activities").document(entity.id.toString())
            .set(
                mapOf(
                    "id" to entity.id,
                    "name" to entity.name,
                    "description" to entity.description,
                    "createdAt" to entity.createdAt,
                    "isArchived" to entity.isArchived,
                    "targetDaysPerWeek" to entity.targetDaysPerWeek,
                    "scheduledDaysOfWeek" to entity.scheduledDaysOfWeek,
                    "category" to entity.category,
                    "iconName" to entity.iconName
                ),
                SetOptions.merge()
            )
            .await()
    }

    private suspend fun pushRecordSuspend(record: ActivityRecordEntity) {
        val db = firestore ?: return
        if (record.userId.isBlank()) return
        db.collection("users").document(record.userId)
            .collection("records").document("${record.activityId}_${record.date}")
            .set(
                mapOf(
                    "activityId" to record.activityId,
                    "date" to record.date,
                    "completedAt" to record.completedAt,
                    "photoUri" to record.photoUri,
                    "note" to record.note
                ),
                SetOptions.merge()
            )
            .await()
    }

    private fun pushActivityAsync(entity: ActivityEntity) {
        val db = firestore ?: return
        if (entity.userId.isBlank()) return
        syncScope.launch {
            try {
                pushActivitySuspend(entity)
            } catch (_: Exception) {
            }
        }
    }

    private fun deleteActivityCloudAsync(uid: String, activityId: Int) {
        val db = firestore ?: return
        if (uid.isBlank()) return
        syncScope.launch {
            try {
                db.collection("users").document(uid)
                    .collection("activities").document(activityId.toString())
                    .delete()
                    .await()
                val recDocs = db.collection("users").document(uid)
                    .collection("records")
                    .whereEqualTo("activityId", activityId)
                    .get()
                    .await()
                for (doc in recDocs.documents) {
                    doc.reference.delete().await()
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun pushRecordAsync(record: ActivityRecordEntity) {
        if (firestore == null || record.userId.isBlank()) return
        syncScope.launch {
            try {
                pushRecordSuspend(record)
            } catch (_: Exception) {
            }
        }
    }

    private fun deleteRecordCloudAsync(uid: String, activityId: Int, dateStr: String) {
        val db = firestore ?: return
        if (uid.isBlank()) return
        syncScope.launch {
            try {
                db.collection("users").document(uid)
                    .collection("records").document("${activityId}_$dateStr")
                    .delete()
                    .await()
            } catch (_: Exception) {
            }
        }
    }

    fun getAllActivitiesWithStats(): Flow<List<ActivityWithStats>> {
        return authRepository.currentUser.flatMapLatest { user ->
            val uid = user?.uid ?: getUserId()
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
        }.flowOn(Dispatchers.Default)
    }

    fun getArchivedActivitiesWithStats(): Flow<List<ActivityWithStats>> {
        return authRepository.currentUser.flatMapLatest { user ->
            val uid = user?.uid ?: getUserId()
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
        }.flowOn(Dispatchers.Default)
    }

    fun getActivityDetailData(activityId: Int): Flow<Pair<ActivityWithStats?, StreakInsights?>> {
        return authRepository.currentUser.flatMapLatest { user ->
            val uid = user?.uid ?: getUserId()
            combine(
                activityDao.getActivityById(activityId, uid),
                activityRecordDao.getRecordsForActivity(activityId, uid)
            ) { entity, records ->
                if (entity == null) {
                    null to null
                } else {
                    val activityItem = entity.toDomain()
                    val domainRecords = records.map { it.toDomain() }
                    val today = LocalDate.now()
                    val stats = StreakCalculator.calculateStats(activityItem, domainRecords, today)
                    val insights = StreakCalculator.computeStreakInsights(activityItem, domainRecords, today)
                    stats to insights
                }
            }
        }.flowOn(Dispatchers.Default)
    }

    fun getActivityWithStats(activityId: Int): Flow<ActivityWithStats?> {
        return authRepository.currentUser.flatMapLatest { user ->
            val uid = user?.uid ?: getUserId()
            combine(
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
        }.flowOn(Dispatchers.Default)
    }

    fun getStreakInsights(activityId: Int): Flow<StreakInsights?> {
        return authRepository.currentUser.flatMapLatest { user ->
            val uid = user?.uid ?: getUserId()
            combine(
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
        }.flowOn(Dispatchers.Default)
    }

    fun getMonthlyRecords(activityId: Int, yearMonth: YearMonth): Flow<Map<LocalDate, ActivityRecord>> {
        val monthPrefix = String.format("%04d-%02d", yearMonth.year, yearMonth.monthValue)
        return authRepository.currentUser.flatMapLatest { user ->
            val uid = user?.uid ?: getUserId()
            activityRecordDao.getRecordsForMonth(activityId, monthPrefix, uid).map { list ->
                list.map { it.toDomain() }.associateBy { it.date }
            }
        }.flowOn(Dispatchers.Default)
    }

    suspend fun getCurrentMonthPhotoUris(): List<String> = withContext(Dispatchers.IO) {
        val uid = authRepository.currentUser.value?.uid?.takeIf { it.isNotBlank() } ?: getUserId()
        if (uid.isBlank()) return@withContext emptyList()
        val now = YearMonth.now()
        val monthPrefix = String.format(Locale.US, "%04d-%02d", now.year, now.monthValue)
        activityRecordDao.getMonthPhotoUrisDirect(monthPrefix, uid)
            .distinct()
            .filter { File(it).exists() }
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
        val newId = activityDao.insertActivity(entity)
        pushActivityAsync(entity.copy(id = newId.toInt()))
        return newId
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
        pushActivityAsync(updated)
    }

    suspend fun archiveActivity(activityId: Int) {
        val uid = getUserId()
        activityDao.archiveActivity(activityId, uid)
        activityDao.getActivityByIdDirect(activityId, uid)?.let { pushActivityAsync(it) }
    }

    suspend fun unarchiveActivity(activityId: Int) {
        val uid = getUserId()
        activityDao.unarchiveActivity(activityId, uid)
        activityDao.getActivityByIdDirect(activityId, uid)?.let { pushActivityAsync(it) }
    }

    suspend fun deleteActivity(activityId: Int) {
        val uid = getUserId()
        activityRecordDao.deleteAllRecordsForActivity(activityId, uid)
        activityDao.deleteActivity(activityId, uid)
        deleteActivityCloudAsync(uid, activityId)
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
            deleteRecordCloudAsync(uid, activityId, dateStr)
            false
        } else {
            val restoredPhoto = photoUri ?: PhotoStorageHelper.findLatestProofPhoto(context, activityId, dateStr)
            val record = ActivityRecordEntity(
                userId = uid,
                activityId = activityId,
                date = dateStr,
                completedAt = System.currentTimeMillis(),
                photoUri = restoredPhoto,
                note = note
            )
            activityRecordDao.insertRecord(record)
            pushRecordAsync(record)
            true
        }
    }

    suspend fun restoreOrphanedProofPhotos() = withContext(Dispatchers.IO) {
        val uid = authRepository.currentUser.value?.uid?.takeIf { it.isNotBlank() } ?: getUserId()
        if (uid.isBlank()) return@withContext
        val records = activityRecordDao.getAllRecords(uid).first()
        for (record in records) {
            val currentPath = record.photoUri
            val isMissing = currentPath.isNullOrBlank() || !File(currentPath).exists()
            if (isMissing) {
                val found = PhotoStorageHelper.findLatestProofPhoto(context, record.activityId, record.date)
                if (found != null) {
                    val updated = record.copy(photoUri = found)
                    activityRecordDao.updateRecord(updated)
                    pushRecordAsync(updated)
                }
            }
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
                val updated = existing.copy(
                    photoUri = photoUri ?: existing.photoUri,
                    note = note ?: existing.note
                )
                activityRecordDao.updateRecord(updated)
                pushRecordAsync(updated)
            } else {
                val inserted = ActivityRecordEntity(
                    userId = uid,
                    activityId = activityId,
                    date = dateStr,
                    completedAt = System.currentTimeMillis(),
                    photoUri = photoUri,
                    note = note
                )
                activityRecordDao.insertRecord(inserted)
                pushRecordAsync(inserted)
            }
        } else {
            if (existing != null) {
                activityRecordDao.deleteRecord(activityId, dateStr, uid)
                deleteRecordCloudAsync(uid, activityId, dateStr)
            }
        }
    }

    suspend fun attachPhotoProof(activityId: Int, date: LocalDate, photoUri: String) {
        val uid = getUserId()
        val dateStr = date.format(dateFormatter)
        val existing = activityRecordDao.getRecordDirect(activityId, dateStr, uid)
        if (existing != null) {
            val updated = existing.copy(photoUri = photoUri)
            activityRecordDao.updateRecord(updated)
            pushRecordAsync(updated)
        } else {
            val inserted = ActivityRecordEntity(
                userId = uid,
                activityId = activityId,
                date = dateStr,
                photoUri = photoUri
            )
            activityRecordDao.insertRecord(inserted)
            pushRecordAsync(inserted)
        }
    }

    suspend fun removePhotoProof(activityId: Int, date: LocalDate) {
        val uid = getUserId()
        val dateStr = date.format(dateFormatter)
        val existing = activityRecordDao.getRecordDirect(activityId, dateStr, uid)
        if (existing != null) {
            val updated = existing.copy(photoUri = null)
            activityRecordDao.updateRecord(updated)
            pushRecordAsync(updated)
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
                            val copied = record.copy(id = 0, activityId = keeper.id)
                            activityRecordDao.insertRecord(copied)
                            pushRecordAsync(copied)
                        }
                    }
                    deleteActivity(dup.id)
                }
            }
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
