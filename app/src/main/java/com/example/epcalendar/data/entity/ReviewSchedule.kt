package com.example.epcalendar.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "review_schedule",
    foreignKeys = [
        ForeignKey(
            entity = LearningEntry::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["entryId"])]
)
data class ReviewSchedule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entryId: Long,
    val reviewDay: LocalDate,
    val reviewRound: Int, // 1-6
    val status: Int = 0, // 0=待复习, 1=已完成, 2=跳过
    val userFeedback: String? = null, // 记住了/模糊/忘了
    val completedAt: LocalDate? = null
)