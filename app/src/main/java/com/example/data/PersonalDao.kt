package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonalDao {
    @Query("SELECT * FROM calendar_notes ORDER BY isDone ASC, timeText ASC, createdAt DESC")
    fun observeAllNotes(): Flow<List<CalendarNoteEntity>>

    @Query("SELECT * FROM calendar_notes WHERE dateKey = :dateKey ORDER BY isDone ASC, timeText ASC, createdAt DESC")
    fun observeNotesForDate(dateKey: String): Flow<List<CalendarNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: CalendarNoteEntity)

    @Query("UPDATE calendar_notes SET isDone = :isDone WHERE id = :id")
    suspend fun setNoteDone(id: Long, isDone: Boolean)

    @Query("DELETE FROM calendar_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("SELECT * FROM stopwatch_sessions ORDER BY createdAt DESC")
    fun observeStopwatchSessions(): Flow<List<StopwatchSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStopwatchSession(session: StopwatchSessionEntity)

    @Query("DELETE FROM stopwatch_sessions WHERE id = :id")
    suspend fun deleteStopwatchSession(id: Long)
}
