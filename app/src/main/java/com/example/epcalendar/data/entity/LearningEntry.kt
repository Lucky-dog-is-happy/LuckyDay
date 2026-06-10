package com.example.epcalendar.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "learning_entry")
data class LearningEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String? = null,
    val category: String? = null,
    val createdAt: LocalDate,
    val isArchived: Boolean = false
)