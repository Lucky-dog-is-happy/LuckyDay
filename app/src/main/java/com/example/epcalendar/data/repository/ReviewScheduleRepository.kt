package com.example.epcalendar.data.repository

import com.example.epcalendar.data.dao.ReviewScheduleDao
import com.example.epcalendar.data.entity.ReviewSchedule
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewScheduleRepository @Inject constructor(
    private val reviewScheduleDao: ReviewScheduleDao
) {
    fun getAllReviewSchedules(): Flow<List<ReviewSchedule>> = reviewScheduleDao.getAllReviewSchedules()

    suspend fun getReviewScheduleById(id: Long): ReviewSchedule? = reviewScheduleDao.getReviewScheduleById(id)

    fun getReviewSchedulesByEntryId(entryId: Long): Flow<List<ReviewSchedule>> = reviewScheduleDao.getReviewSchedulesByEntryId(entryId)

    fun getPendingReviewsByDate(date: LocalDate): Flow<List<ReviewSchedule>> = reviewScheduleDao.getPendingReviewsByDate(date)

    fun getReviewsByDate(date: LocalDate): Flow<List<ReviewSchedule>> = reviewScheduleDao.getReviewsByDate(date)

    fun getReviewsByDateRange(start: LocalDate, end: LocalDate): Flow<List<ReviewSchedule>> = reviewScheduleDao.getReviewsByDateRange(start, end)

    suspend fun getPendingReviewCountByDate(date: LocalDate): Int = reviewScheduleDao.getPendingReviewCountByDate(date)

    suspend fun insertReviewSchedule(reviewSchedule: ReviewSchedule): Long = reviewScheduleDao.insertReviewSchedule(reviewSchedule)

    suspend fun insertReviewSchedules(reviewSchedules: List<ReviewSchedule>) = reviewScheduleDao.insertReviewSchedules(reviewSchedules)

    suspend fun updateReviewSchedule(reviewSchedule: ReviewSchedule) = reviewScheduleDao.updateReviewSchedule(reviewSchedule)

    suspend fun deleteReviewSchedule(reviewSchedule: ReviewSchedule) = reviewScheduleDao.deleteReviewSchedule(reviewSchedule)

    suspend fun updateReviewStatus(id: Long, status: Int, feedback: String?, completedAt: LocalDate?) = reviewScheduleDao.updateReviewStatus(id, status, feedback, completedAt)

    suspend fun deleteReviewSchedulesByEntryId(entryId: Long) = reviewScheduleDao.deleteReviewSchedulesByEntryId(entryId)

    suspend fun completeReviewTransaction(
        reviewId: Long,
        status: Int,
        feedback: String?,
        completedAt: java.time.LocalDate?,
        newSchedules: List<ReviewSchedule>,
        resetEntry: Boolean,
        entryId: Long,
        regeneratedSchedules: List<ReviewSchedule>?
    ) = reviewScheduleDao.completeReviewTransaction(
        reviewId, status, feedback, completedAt, newSchedules, resetEntry, entryId, regeneratedSchedules
    )
}