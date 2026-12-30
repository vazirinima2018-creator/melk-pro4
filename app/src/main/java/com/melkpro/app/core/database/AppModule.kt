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
        ).addMigrations(MelkProDatabase.MIGRATION_1_2)
            .fallbackToDestructiveMigration().build()

    @Provides fun providePropertyDao(db: MelkProDatabase): PropertyDao = db.propertyDao()
    @Provides fun provideCustomerDao(db: MelkProDatabase): CustomerDao = db.customerDao()
    @Provides fun provideCustomerRequirementDao(db: MelkProDatabase): CustomerRequirementDao = db.customerRequirementDao()
    @Provides fun provideTransactionDao(db: MelkProDatabase): TransactionDao = db.transactionDao()
    @Provides fun provideReminderDao(db: MelkProDatabase): ReminderDao = db.reminderDao()
    @Provides fun provideVisitDao(db: MelkProDatabase): VisitDao = db.visitDao()
}
