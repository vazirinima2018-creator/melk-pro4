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
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun providePropertyDao(database: MelkProDatabase): PropertyDao = database.propertyDao()
}
