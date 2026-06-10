package com.example.epcalendar.di

import android.content.Context
import androidx.room.Room
import com.example.epcalendar.data.dao.LearningEntryDao
import com.example.epcalendar.data.dao.ReviewScheduleDao
import com.example.epcalendar.data.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "epcalendar_database"
        ).build()
    }

    @Provides
    fun provideLearningEntryDao(database: AppDatabase): LearningEntryDao {
        return database.learningEntryDao()
    }

    @Provides
    fun provideReviewScheduleDao(database: AppDatabase): ReviewScheduleDao {
        return database.reviewScheduleDao()
    }
}