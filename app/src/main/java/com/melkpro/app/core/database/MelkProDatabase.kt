package com.melkpro.app.core.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        AgencyEntity::class, RoleEntity::class, PermissionEntity::class, UserEntity::class, DeviceEntity::class,
        PropertyEntity::class, PropertyImageEntity::class, PropertyDocumentEntity::class,
        CustomerEntity::class, CustomerRequirementEntity::class, PropertyMatchEntity::class,
        VisitEntity::class, FollowUpEntity::class,
        ContractEntity::class, TransactionEntity::class, CommissionEntity::class, PaymentEntity::class,
        ReminderEntity::class, AuditLogEntity::class, BackupMetadataEntity::class, SyncOperationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MelkProDatabase : RoomDatabase() {
    abstract fun propertyDao(): PropertyDao
}
