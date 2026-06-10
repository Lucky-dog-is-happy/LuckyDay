package com.example.epcalendar.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.epcalendar.data.dao.LearningEntryDao
import com.example.epcalendar.data.dao.ReviewScheduleDao
import com.example.epcalendar.data.entity.LearningEntry
import com.example.epcalendar.data.entity.ReviewSchedule

@Database(
    entities = [LearningEntry::class, ReviewSchedule::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun learningEntryDao(): LearningEntryDao
    abstract fun reviewScheduleDao(): ReviewScheduleDao
}