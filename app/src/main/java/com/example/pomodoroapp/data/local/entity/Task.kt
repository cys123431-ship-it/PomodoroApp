package com.example.pomodoroapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val date: Long,
    val isCompleted: Boolean = false,
    val category: String,
    val pomodoroTargetCount: Int,
    val pomodoroCompletedCount: Int = 0
)
