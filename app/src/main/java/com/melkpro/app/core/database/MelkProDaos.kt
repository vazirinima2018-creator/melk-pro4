package com.melkpro.app.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Additional DAOs for the remaining entities declared in Entities.kt

@Dao
interface PropertyImageDao {
    @Query("SELECT * FROM property_images WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeImages(agencyId: String): Flow<List<PropertyImageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(image: PropertyImageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(images: List<PropertyImageEntity>)

    @Query("UPDATE property_images SET isPrimary = :primary, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun setPrimary(id: String, agencyId: String, primary: Boolean, now: Long)

    @Query("UPDATE property_images SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface PropertyDocumentDao {
    @Query("SELECT * FROM property_documents WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeDocuments(agencyId: String): Flow<List<PropertyDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(document: PropertyDocumentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(documents: List<PropertyDocumentEntity>)

    @Query("UPDATE property_documents SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface PropertyMatchDao {
    @Query("SELECT * FROM property_matches WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY matchScore DESC")
    fun observeMatches(agencyId: String): Flow<List<PropertyMatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(match: PropertyMatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(matches: List<PropertyMatchEntity>)

    @Query("UPDATE property_matches SET status = :status, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun setStatus(id: String, agencyId: String, status: String, now: Long)

    @Query("UPDATE property_matches SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface FollowUpDao {
    @Query("SELECT * FROM follow_ups WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY dueAt ASC")
    fun observeFollowUps(agencyId: String): Flow<List<FollowUpEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(followUp: FollowUpEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(followUps: List<FollowUpEntity>)

    @Query("UPDATE follow_ups SET status = :status, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun setStatus(id: String, agencyId: String, status: String, now: Long)

    @Query("UPDATE follow_ups SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface ContractDao {
    @Query("SELECT * FROM contracts WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY signedAt DESC")
    fun observeContracts(agencyId: String): Flow<List<ContractEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(contract: ContractEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(contracts: List<ContractEntity>)

    @Query("UPDATE contracts SET status = :status, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun setStatus(id: String, agencyId: String, status: String, now: Long)

    @Query("UPDATE contracts SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface CommissionDao {
    @Query("SELECT * FROM commissions WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeCommissions(agencyId: String): Flow<List<CommissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(commission: CommissionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(commissions: List<CommissionEntity>)

    @Query("UPDATE commissions SET status = :status, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun setStatus(id: String, agencyId: String, status: String, now: Long)

    @Query("UPDATE commissions SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY paidAt DESC")
    fun observePayments(agencyId: String): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(payment: PaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(payments: List<PaymentEntity>)

    @Query("UPDATE payments SET paidAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun markPaid(id: String, agencyId: String, now: Long)

    @Query("UPDATE payments SET deletedAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun softDelete(id: String, agencyId: String, now: Long)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs WHERE agencyId = :agencyId ORDER BY createdAt DESC")
    fun observeLogs(agencyId: String): Flow<List<AuditLogEntity>>

    @Insert
    suspend fun insert(log: AuditLogEntity)
}

@Dao
interface BackupMetadataDao {
    @Query("SELECT * FROM backup_metadata WHERE agencyId = :agencyId ORDER BY createdAt DESC")
    fun observeBackupMetadata(agencyId: String): Flow<List<BackupMetadataEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(metadata: BackupMetadataEntity)
}

@Dao
interface SyncOperationDao {
    @Query("SELECT * FROM sync_operations WHERE agencyId = :agencyId ORDER BY createdAt DESC")
    fun observeSyncOperations(agencyId: String): Flow<List<SyncOperationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(operation: SyncOperationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(operations: List<SyncOperationEntity>)

    @Query("UPDATE sync_operations SET syncStatus = :status, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun setStatus(id: String, agencyId: String, status: String, now: Long)
}

@Dao
interface AgencyDao {
    @Query("SELECT * FROM agencies LIMIT 1")
    suspend fun getFirst(): AgencyEntity?

    @Query("SELECT * FROM agencies WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeAgencies(): Flow<List<AgencyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(agency: AgencyEntity)
}

@Dao
interface RoleDao {
    @Query("SELECT * FROM roles WHERE deletedAt IS NULL ORDER BY nameFa ASC")
    fun observeRoles(): Flow<List<RoleEntity>>

    @Query("SELECT * FROM roles WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY nameFa ASC")
    fun observeRoles(agencyId: String): Flow<List<RoleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(role: RoleEntity)
}

@Dao
interface PermissionDao {
    @Query("SELECT * FROM permissions WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun observePermissions(): Flow<List<PermissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(permission: PermissionEntity)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY fullName ASC")
    fun observeUsers(agencyId: String): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE deletedAt IS NULL")
    suspend fun countAll(): Int

    @Query("SELECT * FROM users WHERE username = :username AND deletedAt IS NULL LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id AND deletedAt IS NULL LIMIT 1")
    suspend fun findById(id: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(users: List<UserEntity>)

    @Query("UPDATE users SET isActive = :active, updatedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun setActive(id: String, agencyId: String, active: Boolean, now: Long)

    @Query("UPDATE users SET roleCode = :roleCode, updatedAt = :now WHERE id = :id AND agencyId = :agencyId")
    suspend fun setRole(id: String, agencyId: String, roleCode: String, now: Long)
}

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices WHERE agencyId = :agencyId AND deletedAt IS NULL ORDER BY lastActiveAt DESC")
    fun observeDevices(agencyId: String): Flow<List<DeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(device: DeviceEntity)

    @Query("UPDATE devices SET lastActiveAt = :now, updatedAt = :now, version = version + 1 WHERE id = :id AND agencyId = :agencyId")
    suspend fun touch(id: String, agencyId: String, now: Long)
}
