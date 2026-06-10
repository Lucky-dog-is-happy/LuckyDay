package com.example.epcalendar.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.epcalendar.data.entity.LearningEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface LearningEntryDao {
    @Query("SELECT * FROM learning_entry ORDER BY createdAt DESC")
    fun getAllEntries(): Flow<List<LearningEntry>>

    @Query("SELECT * FROM learning_entry WHERE id = :id")
    suspend fun getEntryById(id: Long): LearningEntry?

    @Query("SELECT * FROM learning_entry WHERE id = :id")
    fun getEntryByIdFlow(id: Long): Flow<LearningEntry?>

    @Query("SELECT * FROM learning_entry WHERE createdAt = :date")
    fun getEntriesByDate(date: LocalDate): Flow<List<LearningEntry>>

    @Query("SELECT * FROM learning_entry WHERE createdAt >= :start AND createdAt <= :end")
    fun getEntriesByDateRange(start: LocalDate, end: LocalDate): Flow<List<LearningEntry>>

    @Query("SELECT * FROM learning_entry WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchEntries(query: String): Flow<List<LearningEntry>>

    @Insert
    suspend fun insertEntry(entry: LearningEntry): Long

    @Update
    suspend fun updateEntry(entry: LearningEntry)

    @Delete
    suspend fun deleteEntry(entry: LearningEntry)

    @Query("UPDATE learning_entry SET isArchived = :isArchived WHERE id = :id")
    suspend fun updateArchivedStatus(id: Long, isArchived: Boolean)
}