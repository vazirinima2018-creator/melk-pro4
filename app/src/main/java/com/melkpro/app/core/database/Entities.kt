package com.melkpro.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

// 21 Core Offline-First Entities with Multi-Agency Isolation, Soft Delete & Versioning

@Entity(tableName = "agencies")
data class AgencyEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val phone: String,
    val address: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1
)

@Entity(tableName = "roles")
data class RoleEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val code: String,
    val nameFa: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1
)

@Entity(tableName = "permissions")
data class PermissionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val roleId: String,
    val permissionKey: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val roleId: String,
    val roleCode: String,
    val fullName: String,
    val phone: String,
    val username: String,
    val passwordHash: String,
    val passwordSalt: String,
    val isActive: Boolean = true,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val userId: String,
    val deviceName: String,
    val lastActiveAt: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1
)

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val title: String,
    val description: String,
    val propertyType: String,
    val dealType: String,
    val priceToman: Long,
    val depositToman: Long = 0L,
    val rentToman: Long = 0L,
    val areaSqm: Int,
    val bedrooms: Int,
    val bathrooms: Int,
    val district: String,
    val address: String,
    val status: String = "ACTIVE",
    val isFavorite: Boolean = false,
    val consultantId: String,
    val consultantName: String,
    val consultantPhone: String,
    val coverImagePath: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "property_images")
data class PropertyImageEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val propertyId: String,
    val localPath: String,
    val isPrimary: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "property_documents")
data class PropertyDocumentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val propertyId: String,
    val title: String,
    val docType: String,
    val localPath: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val fullName: String,
    val phone: String,
    val customerType: String,
    val budgetMaxToman: Long,
    val notes: String = "",
    val stage: String = "NEW",
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "customer_requirements")
data class CustomerRequirementEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val customerId: String,
    val dealType: String,
    val propertyType: String,
    val preferredDistrict: String,
    val minAreaSqm: Int,
    val minBedrooms: Int,
    val maxPriceToman: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "property_matches")
data class PropertyMatchEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val propertyId: String,
    val customerId: String,
    val requirementId: String,
    val matchScore: Int,
    val status: String = "NEW",
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "visits")
data class VisitEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val propertyId: String,
    val customerId: String,
    val consultantId: String,
    val scheduledAt: Long,
    val status: String = "SCHEDULED",
    val notes: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "follow_ups")
data class FollowUpEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val customerId: String,
    val dueAt: Long,
    val status: String = "PENDING",
    val notes: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "contracts")
data class ContractEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val contractNumber: String,
    val propertyId: String,
    val customerId: String,
    val totalAmountToman: Long,
    val commissionAmountToman: Long,
    val signedAt: Long,
    val status: String = "SIGNED",
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val title: String,
    val type: String,
    val amountToman: Long,
    val occurredAt: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "commissions")
data class CommissionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val contractId: String,
    val consultantId: String,
    val netAmountToman: Long,
    val status: String = "UNPAID",
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val commissionId: String,
    val amountToman: Long,
    val paidAt: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val userId: String,
    val title: String,
    val remindAt: Long,
    val isCompleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val version: Int = 1,
    val createdBy: String
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val userId: String,
    val action: String,
    val entityType: String,
    val entityId: String,
    val createdAt: Long
)

@Entity(tableName = "backup_metadata")
data class BackupMetadataEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val fileName: String,
    val recordCount: Int,
    val createdAt: Long,
    val createdBy: String
)

@Entity(tableName = "sync_operations")
data class SyncOperationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val agencyId: String,
    val entityType: String,
    val entityId: String,
    val operation: String,
    val payloadJson: String,
    val syncStatus: String = "PENDING",
    val version: Int = 1,
    val createdAt: Long,
    val updatedAt: Long
)
