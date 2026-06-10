package com.example.epcalendar.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.epcalendar.data.entity.ReviewSchedule
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ReviewScheduleDao {
    @Query("SELECT * FROM review_schedule ORDER BY reviewDay ASC")
    fun getAllReviewSchedules(): Flow<List<ReviewSchedule>>

    @Query("SELECT * FROM review_schedule WHERE id = :id")
    suspend fun getReviewScheduleById(id: Long): ReviewSchedule?

    @Query("SELECT * FROM review_schedule WHERE entryId = :entryId ORDER BY reviewDay ASC")
    fun getReviewSchedulesByEntryId(entryId: Long): Flow<List<ReviewSchedule>>

    @Query("SELECT * FROM review_schedule WHERE reviewDay = :date AND status = 0")
    fun getPendingReviewsByDate(date: LocalDate): Flow<List<ReviewSchedule>>

    @Query("SELECT * FROM review_schedule WHERE reviewDay = :date")
    fun getReviewsByDate(date: LocalDate): Flow<List<ReviewSchedule>>

    @Query("SELECT * FROM review_schedule WHERE reviewDay >= :start AND reviewDay <= :end")
    fun getReviewsByDateRange(start: LocalDate, end: LocalDate): Flow<List<ReviewSchedule>>

    @Query("SELECT COUNT(*) FROM review_schedule WHERE reviewDay = :date AND status = 0")
    suspend fun getPendingReviewCountByDate(date: LocalDate): Int

    @Insert
    suspend fun insertReviewSchedule(reviewSchedule: ReviewSchedule): Long

    @Insert
    suspend fun insertReviewSchedules(reviewSchedules: List<ReviewSchedule>)

    @Update
    suspend fun updateReviewSchedule(reviewSchedule: ReviewSchedule)

    @Delete
    suspend fun deleteReviewSchedule(reviewSchedule: ReviewSchedule)

    @Query("UPDATE review_schedule SET status = :status, userFeedback = :feedback, completedAt = :completedAt WHERE id = :id")
    suspend fun updateReviewStatus(id: Long, status: Int, feedback: String?, completedAt: LocalDate?)

    @Query("DELETE FROM review_schedule WHERE entryId = :entryId")
    suspend fun deleteReviewSchedulesByEntryId(entryId: Long)

    @Transaction
    suspend fun completeReviewTransaction(
        reviewId: Long,
        status: Int,
        feedback: String?,
        completedAt: LocalDate?,
        newSchedules: List<ReviewSchedule>,
        resetEntry: Boolean,
        entryId: Long,
        regeneratedSchedules: List<ReviewSchedule>?
    ) {
        updateReviewStatus(reviewId, status, feedback, completedAt)
        if (newSchedules.isNotEmpty()) {
            insertReviewSchedules(newSchedules)
        }
        if (resetEntry) {
            deleteReviewSchedulesByEntryId(entryId)
            regeneratedSchedules?.let { insertReviewSchedules(it) }
        }
    }
}
