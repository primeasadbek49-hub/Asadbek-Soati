package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class NoteCategory(val labelResName: String) {
    PERSONAL("cat_personal"),
    IMPORTANT("cat_important"),
    WORK("cat_work"),
    HOLIDAY("cat_holiday");

    companion object {
        fun fromName(value: String): NoteCategory =
            entries.firstOrNull { it.name == value } ?: PERSONAL
    }
}

@Entity(tableName = "calendar_notes")
data class CalendarNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val title: String,
    val detail: String = "",
    val timeText: String = "",
    val categoryName: String = NoteCategory.PERSONAL.name,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "stopwatch_sessions")
data class StopwatchSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val totalMillis: Long,
    val lapCount: Int,
    val fastestLapMillis: Long,
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis(),
)
