package com.melkpro.app.core.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {
    @Query("SELECT * FROM properties WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeProperties(agencyId: String): Flow<List<PropertyEntity>>

    @Query("SELECT COUNT(*) FROM properties WHERE agencyId = :agencyId AND deletedAt IS NULL")
    suspend fun countActive(agencyId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(property: PropertyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(properties: List<PropertyEntity>)

    @Query("UPDATE properties SET isFavorite = :fav, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun setFavorite(id: String, agencyId: String, fav: Boolean, now: Long)

    @Query("UPDATE properties SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeCustomers(agencyId: String): Flow<List<CustomerEntity>>

    @Query("SELECT COUNT(*) FROM customers WHERE agencyId = :agencyId AND deletedAt IS NULL")
    suspend fun countActive(agencyId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(customer: CustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(customers: List<CustomerEntity>)

    @Query("UPDATE customers SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)

    @Query("UPDATE customers SET stage = :stage, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun setStage(id: String, agencyId: String, stage: String, now: Long)
}

@Dao
interface CustomerRequirementDao {
    @Query("SELECT * FROM customer_requirements WHERE agencyId = :agencyId AND deletedAt IS NULL")
    fun observeRequirements(agencyId: String): Flow<List<CustomerRequirementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(requirement: CustomerRequirementEntity)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY occurredAt DESC")
    fun observeTransactions(agencyId: String): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions WHERE agencyId = :agencyId AND deletedAt IS NULL")
    suspend fun countActive(agencyId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(transactions: List<TransactionEntity>)

    @Query("UPDATE transactions SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY remindAt ASC")
    fun observeReminders(agencyId: String): Flow<List<ReminderEntity>>

    @Query("SELECT COUNT(*) FROM reminders WHERE agencyId = :agencyId AND deletedAt IS NULL")
    suspend fun countActive(agencyId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(reminder: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(reminders: List<ReminderEntity>)

    @Query("UPDATE reminders SET isCompleted = :completed, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun setCompleted(id: String, agencyId: String, completed: Boolean, now: Long)

    @Query("UPDATE reminders SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY scheduledAt DESC")
    fun observeVisits(agencyId: String): Flow<List<VisitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(visit: VisitEntity)
}

@Database(
    entities = [
        AgencyEntity::class, RoleEntity::class, PermissionEntity::class, UserEntity::class, DeviceEntity::class,
        PropertyEntity::class, PropertyImageEntity::class, PropertyDocumentEntity::class,
        CustomerEntity::class, CustomerRequirementEntity::class, PropertyMatchEntity::class,
        VisitEntity::class, FollowUpEntity::class,
        ContractEntity::class, TransactionEntity::class, CommissionEntity::class, PaymentEntity::class,
        ReminderEntity::class, AuditLogEntity::class, BackupMetadataEntity::class, SyncOperationEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MelkProDatabase : RoomDatabase() {
    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN stage TEXT NOT NULL DEFAULT 'NEW'")
            }
        }
    }
    abstract fun propertyDao(): PropertyDao
    abstract fun customerDao(): CustomerDao
    abstract fun customerRequirementDao(): CustomerRequirementDao
    abstract fun transactionDao(): TransactionDao
    abstract fun reminderDao(): ReminderDao
    abstract fun visitDao(): VisitDao
    abstract fun propertyImageDao(): PropertyImageDao
    abstract fun propertyDocumentDao(): PropertyDocumentDao
    abstract fun propertyMatchDao(): PropertyMatchDao
    abstract fun followUpDao(): FollowUpDao
    abstract fun contractDao(): ContractDao
    abstract fun commissionDao(): CommissionDao
    abstract fun paymentDao(): PaymentDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun backupMetadataDao(): BackupMetadataDao
    abstract fun syncOperationDao(): SyncOperationDao
    abstract fun agencyDao(): AgencyDao
    abstract fun roleDao(): RoleDao
    abstract fun permissionDao(): PermissionDao
    abstract fun userDao(): UserDao
    abstract fun deviceDao(): DeviceDao
}
