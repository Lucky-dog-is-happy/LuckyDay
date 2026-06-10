package com.example.epcalendar.data.repository

import com.example.epcalendar.data.dao.LearningEntryDao
import com.example.epcalendar.data.entity.LearningEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningEntryRepository @Inject constructor(
    private val learningEntryDao: LearningEntryDao
) {
    fun getAllEntries(): Flow<List<LearningEntry>> = learningEntryDao.getAllEntries()

    suspend fun getEntryById(id: Long): LearningEntry? = learningEntryDao.getEntryById(id)

    fun getEntryByIdFlow(id: Long): Flow<LearningEntry?> = learningEntryDao.getEntryByIdFlow(id)

    fun getEntriesByDate(date: LocalDate): Flow<List<LearningEntry>> = learningEntryDao.getEntriesByDate(date)

    fun getEntriesByDateRange(start: LocalDate, end: LocalDate): Flow<List<LearningEntry>> = learningEntryDao.getEntriesByDateRange(start, end)

    fun searchEntries(query: String): Flow<List<LearningEntry>> = learningEntryDao.searchEntries(query)

    suspend fun insertEntry(entry: LearningEntry): Long = learningEntryDao.insertEntry(entry)

    suspend fun updateEntry(entry: LearningEntry) = learningEntryDao.updateEntry(entry)

    suspend fun deleteEntry(entry: LearningEntry) = learningEntryDao.deleteEntry(entry)

    suspend fun updateArchivedStatus(id: Long, isArchived: Boolean) = learningEntryDao.updateArchivedStatus(id, isArchived)
}