package com.melkpro.app.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** Extended offline-first records for the complete MELK PRO management suite. */

@Entity(tableName = "property_extras")
data class PropertyExtraEntity(
    @PrimaryKey val propertyId: String,
    val fileCode: String = "",
    val province: String = "تهران",
    val city: String = "تهران",
    val neighborhood: String = "",
    val landAreaSqm: Int = 0,
    val buildingAge: Int = 0,
    val floor: Int = 0,
    val totalFloors: Int = 0,
    val totalUnits: Int = 0,
    val deedStatus: String = "سند رسمی",
    val occupancy: String = "خالی",
    val direction: String = "جنوبی",
    val parking: String = "دارد",
    val storage: String = "دارد",
    val elevator: String = "دارد",
    val balcony: String = "دارد",
    val features: String = "",
    val paymentTerms: String = "",
    val negotiable: Boolean = true,
    val ownerName: String = "",
    val ownerPhone: String = "",
    val source: String = "مراجعه حضوری",
    val expiresAt: Long = 0L,
    val isConfidential: Boolean = false,
    val isTeamVisible: Boolean = true,
    val priceHistoryJson: String = "[]",
    val statusHistoryJson: String = "[]",
    val consultantHistoryJson: String = "[]",
    val updatedAt: Long = 0L
)

@Entity(tableName = "customer_extras")
data class CustomerExtraEntity(
    @PrimaryKey val customerId: String,
    val secondaryPhone: String = "",
    val nationalId: String = "",
    val priority: String = "متوسط",
    val readiness: String = "بررسی نیاز",
    val tags: String = "",
    val assignedConsultant: String = "",
    val paymentTerms: String = "",
    val timeframe: String = "",
    val privateNotes: String = "",
    val leadSource: String = "مراجعه حضوری",
    val archived: Boolean = false,
    val lastContactAt: Long = 0L,
    val updatedAt: Long = 0L
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val customerId: String,
    val propertyId: String = "",
    val kind: String = "تماس",
    val direction: String = "خروجی",
    val summary: String,
    val result: String = "",
    val nextFollowUpAt: Long = 0L,
    val contactedAt: Long,
    val createdAt: Long,
    val createdBy: String,
    val deletedAt: Long? = null
)

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val entityType: String = "ملک",
    val entityId: String = "",
    val title: String = "",
    val category: String = "سند",
    val localPath: String = "",
    val version: Int = 1,
    val isLocked: Boolean = false,
    val notes: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val createdBy: String = "",
    val deletedAt: Long? = null
)

@Entity(tableName = "deals")
data class DealEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val propertyId: String = "",
    val customerId: String = "",
    val sellerName: String = "",
    val buyerName: String = "",
    val consultantId: String = "",
    val coConsultantName: String = "",
    val amountToman: Long = 0L,
    val earnestToman: Long = 0L,
    val paymentTerms: String = "",
    val agreedAt: Long = 0L,
    val contractAt: Long = 0L,
    val deliveryAt: Long = 0L,
    val commissionToman: Long = 0L,
    val consultantShareToman: Long = 0L,
    val stage: String = "ایجاد پرونده",
    val failureReason: String = "",
    val notes: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val createdBy: String = "",
    val deletedAt: Long? = null
)

@Entity(tableName = "finance_records")
data class FinanceRecordEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val dealId: String = "",
    val title: String = "",
    val direction: String = "درآمد",
    val category: String = "کمیسیون",
    val amountToman: Long = 0L,
    val method: String = "نقدی",
    val partyName: String = "",
    val dueAt: Long = 0L,
    val paidAt: Long = 0L,
    val status: String = "پرداخت‌شده",
    val notes: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val createdBy: String = "",
    val deletedAt: Long? = null
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val type: String = "پیگیری",
    val entityType: String = "",
    val entityId: String = "",
    val title: String = "",
    val dueAt: Long = 0L,
    val status: String = "در انتظار",
    val assignedTo: String = "",
    val notes: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val createdBy: String = "",
    val deletedAt: Long? = null
)

@Entity(tableName = "activity_logs")
data class ActivityEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val actor: String,
    val action: String,
    val entityType: String,
    val entityId: String = "",
    val detail: String = "",
    val createdAt: Long
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val userId: String = "",
    val period: String = "ماهانه",
    val title: String = "هدف فروش",
    val targetAmountToman: Long = 0L,
    val achievedAmountToman: Long = 0L,
    val createdAt: Long
)

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val name: String,
    val branch: String = "شعبه اصلی",
    val memberNames: String = "",
    val createdAt: Long
)

@Entity(tableName = "checklists")
data class ChecklistEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val formType: String,
    val entityId: String = "",
    val title: String,
    val isDone: Boolean = false,
    val createdAt: Long
)

@Entity(tableName = "saved_searches")
data class SavedSearchEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val label: String,
    val query: String,
    val entityType: String = "همه",
    val createdAt: Long
)

@Dao
interface PropertyExtraDao {
    @Query("SELECT * FROM property_extras WHERE propertyId = :propertyId")
    suspend fun get(propertyId: String): PropertyExtraEntity?

    @Query("SELECT * FROM property_extras")
    fun observeAll(): Flow<List<PropertyExtraEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PropertyExtraEntity)
}

@Dao
interface CustomerExtraDao {
    @Query("SELECT * FROM customer_extras WHERE customerId = :customerId")
    suspend fun get(customerId: String): CustomerExtraEntity?

    @Query("SELECT * FROM customer_extras")
    fun observeAll(): Flow<List<CustomerExtraEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CustomerExtraEntity)
}

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY contactedAt DESC")
    fun observeContacts(agencyId: String): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ContactEntity)

    @Query("UPDATE contacts SET deletedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeDocuments(agencyId: String): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DocumentEntity)

    @Query("UPDATE documents SET isLocked = :locked, updatedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun setLocked(id: String, agencyId: String, locked: Boolean, now: Long)

    @Query("UPDATE documents SET deletedAt = :now WHERE id = :id AND agencyId = :agencyId AND isLocked = 0")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface DealDao {
    @Query("SELECT * FROM deals WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY updatedAt DESC")
    fun observeDeals(agencyId: String): Flow<List<DealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DealEntity)

    @Query("UPDATE deals SET stage = :stage, updatedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun setStage(id: String, agencyId: String, stage: String, now: Long)

    @Query("UPDATE deals SET deletedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance_records WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeRecords(agencyId: String): Flow<List<FinanceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: FinanceRecordEntity)

    @Query("UPDATE finance_records SET status = :status, paidAt = :paidAt, updatedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun setStatus(id: String, agencyId: String, status: String, paidAt: Long, now: Long)

    @Query("UPDATE finance_records SET deletedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY dueAt ASC")
    fun observeTasks(agencyId: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: TaskEntity)

    @Query("UPDATE tasks SET status = :status, updatedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun setStatus(id: String, agencyId: String, status: String, now: Long)

    @Query("UPDATE tasks SET deletedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activity_logs WHERE agencyId = :agencyId ORDER BY createdAt DESC LIMIT 300")
    fun observeActivity(agencyId: String): Flow<List<ActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ActivityEntity)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE agencyId = :agencyId ORDER BY createdAt DESC")
    fun observeGoals(agencyId: String): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: GoalEntity)
}

@Dao
interface TeamDao {
    @Query("SELECT * FROM teams WHERE agencyId = :agencyId ORDER BY createdAt DESC")
    fun observeTeams(agencyId: String): Flow<List<TeamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: TeamEntity)
}

@Dao
interface ChecklistDao {
    @Query("SELECT * FROM checklists WHERE agencyId = :agencyId")
    fun observeChecklists(agencyId: String): Flow<List<ChecklistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ChecklistEntity)

    @Query("UPDATE checklists SET isDone = :done WHERE id = :id AND agencyId = :agencyId")
    suspend fun setDone(id: String, agencyId: String, done: Boolean)
}

@Dao
interface SavedSearchDao {
    @Query("SELECT * FROM saved_searches WHERE agencyId = :agencyId ORDER BY createdAt DESC LIMIT 30")
    fun observeSearches(agencyId: String): Flow<List<SavedSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SavedSearchEntity)

    @Query("DELETE FROM saved_searches WHERE id = :id AND agencyId = :agencyId")
    suspend fun delete(id: String, agencyId: String)
}

