package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ClockDisplayMode {
    BOTH, ANALOG, DIGITAL;

    companion object {
        fun fromName(value: String?): ClockDisplayMode =
            entries.firstOrNull { it.name == value } ?: BOTH
    }
}

data class ClockPrefs(
    val darkTheme: Boolean = true,
    val is24Hour: Boolean = true,
    val displayMode: ClockDisplayMode = ClockDisplayMode.BOTH,
)

class PersonalRepository(
    private val dao: PersonalDao,
    context: Context,
) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("mening_soatim_prefs", Context.MODE_PRIVATE)

    private val _clockPrefs = MutableStateFlow(loadPrefs())
    val clockPrefs: StateFlow<ClockPrefs> = _clockPrefs.asStateFlow()

    val allNotes: Flow<List<CalendarNoteEntity>> = dao.observeAllNotes()
    val stopwatchSessions: Flow<List<StopwatchSessionEntity>> = dao.observeStopwatchSessions()

    fun observeNotesForDate(dateKey: String): Flow<List<CalendarNoteEntity>> =
        dao.observeNotesForDate(dateKey)

    suspend fun addNote(
        dateKey: String,
        title: String,
        detail: String,
        timeText: String,
        category: NoteCategory,
    ) {
        dao.insertNote(
            CalendarNoteEntity(
                dateKey = dateKey,
                title = title.trim(),
                detail = detail.trim(),
                timeText = timeText.trim(),
                categoryName = category.name,
            )
        )
    }

    suspend fun toggleNoteDone(id: Long, isDone: Boolean) {
        dao.setNoteDone(id, isDone)
    }

    suspend fun deleteNote(id: Long) {
        dao.deleteNote(id)
    }

    suspend fun saveStopwatchSession(
        label: String,
        totalMillis: Long,
        lapCount: Int,
        fastestLapMillis: Long,
    ) {
        dao.insertStopwatchSession(
            StopwatchSessionEntity(
                label = label.trim().ifEmpty { AppDate.today().formattedShort() },
                totalMillis = totalMillis,
                lapCount = lapCount,
                fastestLapMillis = fastestLapMillis,
                dateKey = AppDate.today().key,
            )
        )
    }

    suspend fun deleteStopwatchSession(id: Long) {
        dao.deleteStopwatchSession(id)
    }

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
        _clockPrefs.value = _clockPrefs.value.copy(darkTheme = enabled)
    }

    fun set24Hour(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_24H, enabled).apply()
        _clockPrefs.value = _clockPrefs.value.copy(is24Hour = enabled)
    }

    fun setDisplayMode(mode: ClockDisplayMode) {
        prefs.edit().putString(KEY_DISPLAY_MODE, mode.name).apply()
        _clockPrefs.value = _clockPrefs.value.copy(displayMode = mode)
    }

    private fun loadPrefs(): ClockPrefs = ClockPrefs(
        darkTheme = prefs.getBoolean(KEY_DARK_THEME, true),
        is24Hour = prefs.getBoolean(KEY_IS_24H, true),
        displayMode = ClockDisplayMode.fromName(prefs.getString(KEY_DISPLAY_MODE, null)),
    )

    companion object {
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_IS_24H = "is_24h"
        private const val KEY_DISPLAY_MODE = "display_mode"
    }
}
