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

        ReminderEntity::class, AuditLogEntity::class, BackupMetadataEntity::class, SyncOperationEntity::class,
        PropertyExtraEntity::class, CustomerExtraEntity::class, ContactEntity::class, DocumentEntity::class,
        DealEntity::class, FinanceRecordEntity::class, TaskEntity::class, ActivityEntity::class,
        GoalEntity::class, TeamEntity::class, ChecklistEntity::class, SavedSearchEntity::class

    ],

    version = 3,

    exportSchema = false

)

abstract class MelkProDatabase : RoomDatabase() {

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL("ALTER TABLE customers ADD COLUMN stage TEXT NOT NULL DEFAULT 'NEW'")

            }

        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS property_extras (
                        propertyId TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        fileCode TEXT NOT NULL DEFAULT '',
                        province TEXT NOT NULL DEFAULT '',
                        city TEXT NOT NULL DEFAULT '',
                        neighborhood TEXT NOT NULL DEFAULT '',
                        landAreaSqm INTEGER NOT NULL DEFAULT 0,
                        buildingAge INTEGER NOT NULL DEFAULT 0,
                        floor INTEGER NOT NULL DEFAULT 0,
                        totalFloors INTEGER NOT NULL DEFAULT 0,
                        totalUnits INTEGER NOT NULL DEFAULT 0,
                        deedStatus TEXT NOT NULL DEFAULT '',
                        occupancy TEXT NOT NULL DEFAULT '',
                        direction TEXT NOT NULL DEFAULT '',
                        parking TEXT NOT NULL DEFAULT '',
                        storage TEXT NOT NULL DEFAULT '',
                        elevator TEXT NOT NULL DEFAULT '',
                        balcony TEXT NOT NULL DEFAULT '',
                        features TEXT NOT NULL DEFAULT '',
                        paymentTerms TEXT NOT NULL DEFAULT '',
                        negotiable INTEGER NOT NULL DEFAULT 0,
                        ownerName TEXT NOT NULL DEFAULT '',
                        ownerPhone TEXT NOT NULL DEFAULT '',
                        source TEXT NOT NULL DEFAULT '',
                        expiresAt INTEGER NOT NULL DEFAULT 0,
                        isConfidential INTEGER NOT NULL DEFAULT 0,
                        isTeamVisible INTEGER NOT NULL DEFAULT 0,
                        priceHistoryJson TEXT NOT NULL DEFAULT '',
                        statusHistoryJson TEXT NOT NULL DEFAULT '',
                        consultantHistoryJson TEXT NOT NULL DEFAULT '',
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS customer_extras (
                        customerId TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        secondaryPhone TEXT NOT NULL DEFAULT '',
                        nationalId TEXT NOT NULL DEFAULT '',
                        priority TEXT NOT NULL DEFAULT '',
                        readiness TEXT NOT NULL DEFAULT '',
                        tags TEXT NOT NULL DEFAULT '',
                        assignedConsultant TEXT NOT NULL DEFAULT '',
                        paymentTerms TEXT NOT NULL DEFAULT '',
                        timeframe TEXT NOT NULL DEFAULT '',
                        privateNotes TEXT NOT NULL DEFAULT '',
                        leadSource TEXT NOT NULL DEFAULT '',
                        archived INTEGER NOT NULL DEFAULT 0,
                        lastContactAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS contacts (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        customerId TEXT NOT NULL DEFAULT '',
                        propertyId TEXT NOT NULL DEFAULT '',
                        kind TEXT NOT NULL DEFAULT '',
                        direction TEXT NOT NULL DEFAULT '',
                        summary TEXT NOT NULL DEFAULT '',
                        result TEXT NOT NULL DEFAULT '',
                        nextFollowUpAt INTEGER NOT NULL DEFAULT 0,
                        contactedAt INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        createdBy TEXT NOT NULL DEFAULT '',
                        deletedAt INTEGER
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS documents (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        entityType TEXT NOT NULL DEFAULT '',
                        entityId TEXT NOT NULL DEFAULT '',
                        title TEXT NOT NULL DEFAULT '',
                        category TEXT NOT NULL DEFAULT '',
                        localPath TEXT NOT NULL DEFAULT '',
                        version INTEGER NOT NULL DEFAULT 0,
                        isLocked INTEGER NOT NULL DEFAULT 0,
                        notes TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0,
                        createdBy TEXT NOT NULL DEFAULT '',
                        deletedAt INTEGER
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS deals (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        propertyId TEXT NOT NULL DEFAULT '',
                        customerId TEXT NOT NULL DEFAULT '',
                        sellerName TEXT NOT NULL DEFAULT '',
                        buyerName TEXT NOT NULL DEFAULT '',
                        consultantId TEXT NOT NULL DEFAULT '',
                        coConsultantName TEXT NOT NULL DEFAULT '',
                        amountToman INTEGER NOT NULL DEFAULT 0,
                        earnestToman INTEGER NOT NULL DEFAULT 0,
                        paymentTerms TEXT NOT NULL DEFAULT '',
                        agreedAt INTEGER NOT NULL DEFAULT 0,
                        contractAt INTEGER NOT NULL DEFAULT 0,
                        deliveryAt INTEGER NOT NULL DEFAULT 0,
                        commissionToman INTEGER NOT NULL DEFAULT 0,
                        consultantShareToman INTEGER NOT NULL DEFAULT 0,
                        stage TEXT NOT NULL DEFAULT '',
                        failureReason TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0,
                        createdBy TEXT NOT NULL DEFAULT '',
                        deletedAt INTEGER
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS finance_records (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        dealId TEXT NOT NULL DEFAULT '',
                        title TEXT NOT NULL DEFAULT '',
                        direction TEXT NOT NULL DEFAULT '',
                        category TEXT NOT NULL DEFAULT '',
                        amountToman INTEGER NOT NULL DEFAULT 0,
                        method TEXT NOT NULL DEFAULT '',
                        partyName TEXT NOT NULL DEFAULT '',
                        dueAt INTEGER NOT NULL DEFAULT 0,
                        paidAt INTEGER NOT NULL DEFAULT 0,
                        status TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0,
                        createdBy TEXT NOT NULL DEFAULT '',
                        deletedAt INTEGER
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS tasks (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        type TEXT NOT NULL DEFAULT '',
                        entityType TEXT NOT NULL DEFAULT '',
                        entityId TEXT NOT NULL DEFAULT '',
                        title TEXT NOT NULL DEFAULT '',
                        dueAt INTEGER NOT NULL DEFAULT 0,
                        status TEXT NOT NULL DEFAULT '',
                        assignedTo TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        updatedAt INTEGER NOT NULL DEFAULT 0,
                        createdBy TEXT NOT NULL DEFAULT '',
                        deletedAt INTEGER
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS activity_logs (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        actor TEXT NOT NULL DEFAULT '',
                        action TEXT NOT NULL DEFAULT '',
                        entityType TEXT NOT NULL DEFAULT '',
                        entityId TEXT NOT NULL DEFAULT '',
                        detail TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS goals (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        userId TEXT NOT NULL DEFAULT '',
                        period TEXT NOT NULL DEFAULT '',
                        title TEXT NOT NULL DEFAULT '',
                        targetAmountToman INTEGER NOT NULL DEFAULT 0,
                        achievedAmountToman INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS teams (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        name TEXT NOT NULL DEFAULT '',
                        branch TEXT NOT NULL DEFAULT '',
                        memberNames TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS checklists (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        formType TEXT NOT NULL DEFAULT '',
                        entityId TEXT NOT NULL DEFAULT '',
                        title TEXT NOT NULL DEFAULT '',
                        isDone INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS saved_searches (
                        id TEXT NOT NULL DEFAULT '' PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        label TEXT NOT NULL DEFAULT '',
                        query TEXT NOT NULL DEFAULT '',
                        entityType TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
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

    abstract fun propertyExtraDao(): PropertyExtraDao
    abstract fun customerExtraDao(): CustomerExtraDao
    abstract fun contactDao(): ContactDao
    abstract fun documentDao(): DocumentDao
    abstract fun dealDao(): DealDao
    abstract fun financeDao(): FinanceDao
    abstract fun taskDao(): TaskDao
    abstract fun activityDao(): ActivityDao
    abstract fun goalDao(): GoalDao
    abstract fun teamDao(): TeamDao
    abstract fun checklistDao(): ChecklistDao
    abstract fun savedSearchDao(): SavedSearchDao

}
