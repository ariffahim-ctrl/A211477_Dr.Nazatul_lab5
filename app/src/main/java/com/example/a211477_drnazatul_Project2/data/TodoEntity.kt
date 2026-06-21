package com.example.a211477_drnazatul_Project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskTitle: String,
    val isCompleted: Boolean = false
)
