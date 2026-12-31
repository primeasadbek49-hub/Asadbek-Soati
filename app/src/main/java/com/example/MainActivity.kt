package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.TimeViewModel
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ClockScreen
import com.example.ui.screens.StopwatchScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TimeViewModel = viewModel()
            val prefs by viewModel.clockPrefs.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = prefs.darkTheme) {
                MeningSoatimApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
private fun MeningSoatimApp(viewModel: TimeViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val clockSnapshot by viewModel.clockSnapshot.collectAsStateWithLifecycle()
    val prefs by viewModel.clockPrefs.collectAsStateWithLifecycle()
    val displayedMonth by viewModel.displayedMonth.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val noteCountsByDate by viewModel.noteCountsByDate.collectAsStateWithLifecycle()
    val stopwatchState by viewModel.stopwatchState.collectAsStateWithLifecycle()
    val stopwatchSessions by viewModel.stopwatchSessions.collectAsStateWithLifecycle()

    val notesForSelectedDate = remember(allNotes, selectedDate) {
        allNotes.filter { it.dateKey == selectedDate.key }
    }
    val todayNotesCount = remember(noteCountsByDate, clockSnapshot.date) {
        noteCountsByDate[clockSnapshot.date.key] ?: 0
    }

    val navItems = remember {
        listOf(
            NavItem(
                tab = AppTab.CLOCK,
                labelRes = R.string.nav_clock,
                selectedIcon = Icons.Filled.Schedule,
                unselectedIcon = Icons.Outlined.Schedule,
                testTag = "nav_clock"
            ),
            NavItem(
                tab = AppTab.CALENDAR,
                labelRes = R.string.nav_calendar,
                selectedIcon = Icons.Filled.CalendarMonth,
                unselectedIcon = Icons.Outlined.CalendarMonth,
                testTag = "nav_calendar"
            ),
            NavItem(
                tab = AppTab.STOPWATCH,
                labelRes = R.string.nav_stopwatch,
                selectedIcon = Icons.Filled.Timer,
                unselectedIcon = Icons.Outlined.Timer,
                testTag = "nav_stopwatch"
            )
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp
                    ) {
                        navItems.forEach { item ->
                            val isSelected = selectedTab == item.tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0.dp))
                    ) {
                        navItems.forEach { item ->
                            val isSelected = selectedTab == item.tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
                        },
                        label = "tab_content"
                    ) { tab ->
                        when (tab) {
                            AppTab.CLOCK -> ClockScreen(
                                snapshot = clockSnapshot,
                                prefs = prefs,
                                todayNotesCount = todayNotesCount,
                                onToggleTheme = viewModel::toggleDarkTheme,
                                onSet24Hour = viewModel::set24Hour,
                                onSetDisplayMode = viewModel::setClockDisplayMode,
                                onOpenCalendarToday = {
                                    viewModel.goToToday()
                                    viewModel.selectTab(AppTab.CALENDAR)
                                }
                            )

                            AppTab.CALENDAR -> CalendarScreen(
                                displayedMonth = displayedMonth,
                                selectedDate = selectedDate,
                                notesForSelectedDate = notesForSelectedDate,
                                noteCountsByDate = noteCountsByDate,
                                isDarkTheme = prefs.darkTheme,
                                onSelectDate = viewModel::selectDate,
                                onPrevMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onGoToToday = viewModel::goToToday,
                                onAddNote = viewModel::addNote,
                                onToggleNoteDone = viewModel::toggleNoteDone,
                                onDeleteNote = viewModel::deleteNote,
                                onBackToClock = { viewModel.selectTab(AppTab.CLOCK) }
                            )

                            AppTab.STOPWATCH -> StopwatchScreen(
                                state = stopwatchState,
                                savedSessions = stopwatchSessions,
                                onStartOrResume = viewModel::startOrResumeStopwatch,
                                onPause = viewModel::pauseStopwatch,
                                onLap = viewModel::recordLap,
                                onReset = viewModel::resetStopwatch,
                                onSaveSession = viewModel::saveCurrentStopwatchSession,
                                onDeleteSession = viewModel::deleteStopwatchSession,
                                onBackToClock = { viewModel.selectTab(AppTab.CLOCK) }
                            )
                        }
                    }
                }
            }
        }
    }
}
