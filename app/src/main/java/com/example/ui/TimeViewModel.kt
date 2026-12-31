package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppDate
import com.example.data.CalendarNoteEntity
import com.example.data.ClockDisplayMode
import com.example.data.ClockPrefs
import com.example.data.NoteCategory
import com.example.data.PersonalRepository
import com.example.data.StopwatchSessionEntity
import com.example.data.UzbekDateFormat
import com.example.data.YearMonthValue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppTab {
    CLOCK, CALENDAR, STOPWATCH
}

enum class StopwatchStatus {
    IDLE, RUNNING, PAUSED
}

data class ClockSnapshot(
    val hour24: Int = 0,
    val hour12: Int = 12,
    val minute: Int = 0,
    val second: Int = 0,
    val millis: Int = 0,
    val isAm: Boolean = true,
    val date: AppDate = AppDate.today(),
    val timeZoneLabel: String = "",
    val offsetLabel: String = "",
)

data class StopwatchLap(
    val number: Int,
    val splitMillis: Long,
    val totalMillis: Long,
)

data class StopwatchUiState(
    val status: StopwatchStatus = StopwatchStatus.IDLE,
    val elapsedMillis: Long = 0L,
    val currentLapMillis: Long = 0L,
    val laps: List<StopwatchLap> = emptyList(),
    val fastestLapNumber: Int? = null,
    val slowestLapNumber: Int? = null,
)

class TimeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PersonalRepository(
        dao = AppDatabase.getInstance(application).personalDao(),
        context = application
    )

    val clockPrefs: StateFlow<ClockPrefs> = repository.clockPrefs

    private val _selectedTab = MutableStateFlow(AppTab.CLOCK)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _clockSnapshot = MutableStateFlow(captureClockSnapshot())
    val clockSnapshot: StateFlow<ClockSnapshot> = _clockSnapshot.asStateFlow()

    private val _displayedMonth = MutableStateFlow(YearMonthValue.current())
    val displayedMonth: StateFlow<YearMonthValue> = _displayedMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow(AppDate.today())
    val selectedDate: StateFlow<AppDate> = _selectedDate.asStateFlow()

    val allNotes: StateFlow<List<CalendarNoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val noteCountsByDate: StateFlow<Map<String, Int>> = allNotes
        .map { list -> list.groupingBy { it.dateKey }.eachCount() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val stopwatchSessions: StateFlow<List<StopwatchSessionEntity>> = repository.stopwatchSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _stopwatchState = MutableStateFlow(StopwatchUiState())
    val stopwatchState: StateFlow<StopwatchUiState> = _stopwatchState.asStateFlow()

    private var stopwatchJob: Job? = null
    private var accumulatedMillis: Long = 0L
    private var runStartElapsedRealtime: Long = 0L
    private var lastLapTotalMillis: Long = 0L

    init {
        startClockLoop()
    }

    private fun startClockLoop() {
        viewModelScope.launch {
            while (isActive) {
                val now = captureClockSnapshot()
                _clockSnapshot.value = now
                // Update smoothly at 50ms when Analog mode is active, otherwise align to second
                val mode = clockPrefs.value.displayMode
                val delayMs = if (_selectedTab.value == AppTab.CLOCK && mode != ClockDisplayMode.DIGITAL) {
                    120L
                } else {
                    (1000L - now.millis).coerceIn(100L, 1000L)
                }
                delay(delayMs)
            }
        }
    }

    private fun captureClockSnapshot(): ClockSnapshot {
        val tz = UzbekDateFormat.uzbekistanTimeZone
        val cal = Calendar.getInstance(tz)
        val offsetMillis = tz.getOffset(cal.timeInMillis)
        val offsetHours = offsetMillis / 3_600_000
        val offsetMinutes = kotlin.math.abs((offsetMillis / 60_000) % 60)
        val sign = if (offsetHours >= 0) "+" else "-"
        val offsetLabel = if (offsetMinutes == 0) {
            "UTC$sign${kotlin.math.abs(offsetHours)}"
        } else {
            String.format(java.util.Locale.US, "UTC%s%d:%02d", sign, kotlin.math.abs(offsetHours), offsetMinutes)
        }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val rawHour12 = cal.get(Calendar.HOUR)
        return ClockSnapshot(
            hour24 = hour24,
            hour12 = if (rawHour12 == 0) 12 else rawHour12,
            minute = cal.get(Calendar.MINUTE),
            second = cal.get(Calendar.SECOND),
            millis = cal.get(Calendar.MILLISECOND),
            isAm = hour24 < 12,
            date = AppDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            ),
            timeZoneLabel = "O‘zbekiston (Toshkent)",
            offsetLabel = offsetLabel,
        )
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun toggleDarkTheme() {
        repository.setDarkTheme(!clockPrefs.value.darkTheme)
    }

    fun set24Hour(is24Hour: Boolean) {
        repository.set24Hour(is24Hour)
    }

    fun setClockDisplayMode(mode: ClockDisplayMode) {
        repository.setDisplayMode(mode)
    }

    // Calendar actions
    fun selectDate(date: AppDate) {
        _selectedDate.value = date
        if (date.year != _displayedMonth.value.year || date.month != _displayedMonth.value.month) {
            _displayedMonth.value = YearMonthValue(date.year, date.month)
        }
    }

    fun goToToday() {
        val today = AppDate.today()
        _selectedDate.value = today
        _displayedMonth.value = YearMonthValue(today.year, today.month)
    }

    fun previousMonth() {
        _displayedMonth.value = _displayedMonth.value.previous()
    }

    fun nextMonth() {
        _displayedMonth.value = _displayedMonth.value.next()
    }

    fun addNote(title: String, detail: String, timeText: String, category: NoteCategory) {
        val targetDateKey = _selectedDate.value.key
        viewModelScope.launch {
            repository.addNote(
                dateKey = targetDateKey,
                title = title,
                detail = detail,
                timeText = timeText,
                category = category
            )
        }
    }

    fun toggleNoteDone(note: CalendarNoteEntity) {
        viewModelScope.launch {
            repository.toggleNoteDone(note.id, !note.isDone)
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
        }
    }

    // Stopwatch actions
    fun startOrResumeStopwatch() {
        if (_stopwatchState.value.status == StopwatchStatus.RUNNING) return
        runStartElapsedRealtime = SystemClock.elapsedRealtime()
        _stopwatchState.value = _stopwatchState.value.copy(status = StopwatchStatus.RUNNING)
        stopwatchJob?.cancel()
        stopwatchJob = viewModelScope.launch {
            while (isActive) {
                val total = accumulatedMillis + (SystemClock.elapsedRealtime() - runStartElapsedRealtime)
                _stopwatchState.value = _stopwatchState.value.copy(
                    elapsedMillis = total,
                    currentLapMillis = (total - lastLapTotalMillis).coerceAtLeast(0L)
                )
                delay(25L)
            }
        }
    }

    fun pauseStopwatch() {
        if (_stopwatchState.value.status != StopwatchStatus.RUNNING) return
        val total = accumulatedMillis + (SystemClock.elapsedRealtime() - runStartElapsedRealtime)
        accumulatedMillis = total
        stopwatchJob?.cancel()
        stopwatchJob = null
        _stopwatchState.value = _stopwatchState.value.copy(
            status = StopwatchStatus.PAUSED,
            elapsedMillis = total,
            currentLapMillis = (total - lastLapTotalMillis).coerceAtLeast(0L)
        )
    }

    fun recordLap() {
        val current = _stopwatchState.value
        if (current.status != StopwatchStatus.RUNNING) return
        val total = accumulatedMillis + (SystemClock.elapsedRealtime() - runStartElapsedRealtime)
        val split = (total - lastLapTotalMillis).coerceAtLeast(0L)
        lastLapTotalMillis = total
        val nextNum = current.laps.size + 1
        val newLap = StopwatchLap(
            number = nextNum,
            splitMillis = split,
            totalMillis = total
        )
        val updatedLaps = listOf(newLap) + current.laps
        val fastest = if (updatedLaps.size >= 2) updatedLaps.minByOrNull { it.splitMillis }?.number else null
        val slowest = if (updatedLaps.size >= 2) updatedLaps.maxByOrNull { it.splitMillis }?.number else null
        _stopwatchState.value = current.copy(
            elapsedMillis = total,
            currentLapMillis = 0L,
            laps = updatedLaps,
            fastestLapNumber = fastest,
            slowestLapNumber = slowest
        )
    }

    fun resetStopwatch() {
        stopwatchJob?.cancel()
        stopwatchJob = null
        accumulatedMillis = 0L
        runStartElapsedRealtime = 0L
        lastLapTotalMillis = 0L
        _stopwatchState.value = StopwatchUiState()
    }

    fun saveCurrentStopwatchSession(label: String) {
        val current = _stopwatchState.value
        if (current.elapsedMillis <= 0L) return
        val fastestLap = current.laps.minOfOrNull { it.splitMillis } ?: 0L
        viewModelScope.launch {
            repository.saveStopwatchSession(
                label = label,
                totalMillis = current.elapsedMillis,
                lapCount = current.laps.size,
                fastestLapMillis = fastestLap
            )
        }
    }

    fun deleteStopwatchSession(id: Long) {
        viewModelScope.launch {
            repository.deleteStopwatchSession(id)
        }
    }

    override fun onCleared() {
        stopwatchJob?.cancel()
        super.onCleared()
    }
}
