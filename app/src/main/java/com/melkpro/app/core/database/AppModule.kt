package com.melkpro.app.core.database



import android.content.Context

import androidx.room.Room

import dagger.Module

import dagger.Provides

import dagger.hilt.InstallIn

import dagger.hilt.android.qualifiers.ApplicationContext

import dagger.hilt.components.SingletonComponent

import javax.inject.Singleton



@Module

@InstallIn(SingletonComponent::class)

object AppModule {



    @Provides

    @Singleton

    fun provideMelkProDatabase(@ApplicationContext context: Context): MelkProDatabase =

        Room.databaseBuilder(

            context,

            MelkProDatabase::class.java,

            "melkpro_local.db"

        ).addMigrations(MelkProDatabase.MIGRATION_1_2, MelkProDatabase.MIGRATION_2_3)

            .fallbackToDestructiveMigration().build()



    @Provides fun providePropertyDao(db: MelkProDatabase): PropertyDao = db.propertyDao()

    @Provides fun provideCustomerDao(db: MelkProDatabase): CustomerDao = db.customerDao()

    @Provides fun provideCustomerRequirementDao(db: MelkProDatabase): CustomerRequirementDao = db.customerRequirementDao()

    @Provides fun provideTransactionDao(db: MelkProDatabase): TransactionDao = db.transactionDao()

    @Provides fun provideReminderDao(db: MelkProDatabase): ReminderDao = db.reminderDao()

    @Provides fun provideVisitDao(db: MelkProDatabase): VisitDao = db.visitDao()

    @Provides fun providePropertyImageDao(db: MelkProDatabase): PropertyImageDao = db.propertyImageDao()

    @Provides fun providePropertyDocumentDao(db: MelkProDatabase): PropertyDocumentDao = db.propertyDocumentDao()

    @Provides fun providePropertyMatchDao(db: MelkProDatabase): PropertyMatchDao = db.propertyMatchDao()

    @Provides fun provideFollowUpDao(db: MelkProDatabase): FollowUpDao = db.followUpDao()

    @Provides fun provideContractDao(db: MelkProDatabase): ContractDao = db.contractDao()

    @Provides fun provideCommissionDao(db: MelkProDatabase): CommissionDao = db.commissionDao()

    @Provides fun providePaymentDao(db: MelkProDatabase): PaymentDao = db.paymentDao()

    @Provides fun provideAuditLogDao(db: MelkProDatabase): AuditLogDao = db.auditLogDao()

    @Provides fun provideBackupMetadataDao(db: MelkProDatabase): BackupMetadataDao = db.backupMetadataDao()

    @Provides fun provideSyncOperationDao(db: MelkProDatabase): SyncOperationDao = db.syncOperationDao()

    @Provides fun provideAgencyDao(db: MelkProDatabase): AgencyDao = db.agencyDao()

    @Provides fun provideRoleDao(db: MelkProDatabase): RoleDao = db.roleDao()

    @Provides fun providePermissionDao(db: MelkProDatabase): PermissionDao = db.permissionDao()

    @Provides fun provideUserDao(db: MelkProDatabase): UserDao = db.userDao()

    @Provides fun provideDeviceDao(db: MelkProDatabase): DeviceDao = db.deviceDao()

    @Provides fun providePropertyExtraDao(db: MelkProDatabase): PropertyExtraDao = db.propertyExtraDao()
    @Provides fun provideCustomerExtraDao(db: MelkProDatabase): CustomerExtraDao = db.customerExtraDao()
    @Provides fun provideContactDao(db: MelkProDatabase): ContactDao = db.contactDao()
    @Provides fun provideDocumentDao(db: MelkProDatabase): DocumentDao = db.documentDao()
    @Provides fun provideDealDao(db: MelkProDatabase): DealDao = db.dealDao()
    @Provides fun provideFinanceDao(db: MelkProDatabase): FinanceDao = db.financeDao()
    @Provides fun provideTaskDao(db: MelkProDatabase): TaskDao = db.taskDao()
    @Provides fun provideActivityDao(db: MelkProDatabase): ActivityDao = db.activityDao()
    @Provides fun provideGoalDao(db: MelkProDatabase): GoalDao = db.goalDao()
    @Provides fun provideTeamDao(db: MelkProDatabase): TeamDao = db.teamDao()
    @Provides fun provideChecklistDao(db: MelkProDatabase): ChecklistDao = db.checklistDao()
    @Provides fun provideSavedSearchDao(db: MelkProDatabase): SavedSearchDao = db.savedSearchDao()

}

