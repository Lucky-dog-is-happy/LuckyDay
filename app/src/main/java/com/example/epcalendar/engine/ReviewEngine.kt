package com.example.epcalendar.engine

import com.example.epcalendar.data.entity.ReviewSchedule
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewEngine @Inject constructor() {
    companion object {
        // 艾宾浩斯间隔天数：1, 2, 4, 7, 15, 30
        val INTERVALS = listOf(1, 2, 4, 7, 15, 30)
    }

    /**
     * 根据学习日期生成6次复习计划
     */
    fun generateReviewSchedule(learningEntryId: Long, learningDate: LocalDate): List<ReviewSchedule> {
        val reviewSchedules = mutableListOf<ReviewSchedule>()
        
        INTERVALS.forEachIndexed { index, interval ->
            val reviewDate = learningDate.plusDays(interval.toLong())
            val reviewSchedule = ReviewSchedule(
                entryId = learningEntryId,
                reviewDay = reviewDate,
                reviewRound = index + 1, // 1-6轮
                status = 0, // 待复习
                userFeedback = null,
                completedAt = null
            )
            reviewSchedules.add(reviewSchedule)
        }
        
        return reviewSchedules
    }

    /**
     * 根据用户反馈调整复习计划
     * @param currentSchedule 当前复习计划
     * @param feedback 用户反馈：记住了/模糊/忘了
     * @param allSchedules 该学习条目的所有复习计划
     * @return 需要更新或插入的复习计划列表
     */
    fun adjustReviewSchedule(
        currentSchedule: ReviewSchedule,
        feedback: String,
        allSchedules: List<ReviewSchedule>
    ): AdjustmentResult {
        return when (feedback) {
            "记住了" -> {
                // 维持原计划，标记完成
                AdjustmentResult(
                    updateCurrent = true,
                    newSchedules = emptyList(),
                    resetEntry = false
                )
            }
            "模糊" -> {
                // 在当前阶段插入一次额外复习
                val nextRound = currentSchedule.reviewRound + 1
                if (nextRound <= INTERVALS.size) {
                    val currentInterval = INTERVALS[currentSchedule.reviewRound - 1]
                    val nextInterval = INTERVALS[nextRound - 1]
                    val midInterval = (currentInterval + nextInterval) / 2
                    
                    val extraReviewDate = currentSchedule.reviewDay.plusDays(midInterval.toLong())
                    val extraSchedule = ReviewSchedule(
                        entryId = currentSchedule.entryId,
                        reviewDay = extraReviewDate,
                        reviewRound = nextRound, // 插入到下一轮之前
                        status = 0,
                        userFeedback = null,
                        completedAt = null
                    )
                    
                    AdjustmentResult(
                        updateCurrent = true,
                        newSchedules = listOf(extraSchedule),
                        resetEntry = false
                    )
                } else {
                    // 已经是最后一轮，只需标记完成
                    AdjustmentResult(
                        updateCurrent = true,
                        newSchedules = emptyList(),
                        resetEntry = false
                    )
                }
            }
            "忘了" -> {
                // 重置复习计划，从第1天重新开始
                AdjustmentResult(
                    updateCurrent = false,
                    newSchedules = emptyList(),
                    resetEntry = true
                )
            }
            else -> {
                // 默认维持原计划
                AdjustmentResult(
                    updateCurrent = true,
                    newSchedules = emptyList(),
                    resetEntry = false
                )
            }
        }
    }

    data class AdjustmentResult(
        val updateCurrent: Boolean,
        val newSchedules: List<ReviewSchedule>,
        val resetEntry: Boolean
    )
}