package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StopwatchSessionEntity
import com.example.data.UzbekDateFormat
import com.example.ui.StopwatchLap
import com.example.ui.StopwatchStatus
import com.example.ui.StopwatchUiState
import com.example.ui.components.StopwatchDialCanvas
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopwatchScreen(
    state: StopwatchUiState,
    savedSessions: List<StopwatchSessionEntity>,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit,
    onSaveSession: (String) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onBackToClock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackToClock)

    var showSaveDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 700.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.clock_badge_personal).uppercase(Locale.ROOT),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.nav_stopwatch),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier.testTag("stopwatch_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = stringResource(R.string.cd_history),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        StopwatchHeroDial(state = state, dialMaxSize = 270.dp)
                        Spacer(Modifier.height(20.dp))
                        StopwatchControls(
                            status = state.status,
                            elapsedMillis = state.elapsedMillis,
                            onStartOrResume = onStartOrResume,
                            onPause = onPause,
                            onLap = onLap,
                            onReset = onReset,
                            onOpenSave = { showSaveDialog = true }
                        )
                    }
                    LapsPanel(
                        state = state,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StopwatchHeroDial(state = state, dialMaxSize = 264.dp)

                    Spacer(Modifier.height(20.dp))

                    StopwatchControls(
                        status = state.status,
                        elapsedMillis = state.elapsedMillis,
                        onStartOrResume = onStartOrResume,
                        onPause = onPause,
                        onLap = onLap,
                        onReset = onReset,
                        onOpenSave = { showSaveDialog = true }
                    )

                    Spacer(Modifier.height(18.dp))

                    LapsPanel(
                        state = state,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }

    if (showSaveDialog) {
        SaveSessionDialog(
            elapsedMillis = state.elapsedMillis,
            lapCount = state.laps.size,
            onDismiss = { showSaveDialog = false },
            onConfirm = { label ->
                onSaveSession(label)
                showSaveDialog = false
            }
        )
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            SavedSessionsSheetContent(
                sessions = savedSessions,
                onDelete = onDeleteSession
            )
        }
    }
}

@Composable
private fun StopwatchHeroDial(
    state: StopwatchUiState,
    dialMaxSize: androidx.compose.ui.unit.Dp,
) {
    val formatted = UzbekDateFormat.formatElapsed(state.elapsedMillis)
    val mainPart = formatted.substringBeforeLast('.')
    val centiPart = formatted.substringAfterLast('.')
    val isRunning = state.status == StopwatchStatus.RUNNING

    Box(
        modifier = Modifier.widthIn(max = dialMaxSize),
        contentAlignment = Alignment.Center
    ) {
        StopwatchDialCanvas(
            elapsedMillis = state.elapsedMillis,
            isRunning = isRunning,
            contentDesc = stringResource(R.string.cd_stopwatch_dial)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = mainPart,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = if (mainPart.length > 5) 32.sp else 42.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = ".$centiPart",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isRunning) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            if (state.laps.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = "${stringResource(R.string.stopwatch_current_lap)} ${UzbekDateFormat.formatLapShort(state.currentLapMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StopwatchControls(
    status: StopwatchStatus,
    elapsedMillis: Long,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit,
    onOpenSave: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (status) {
                StopwatchStatus.IDLE -> {
                    Button(
                        onClick = onStartOrResume,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("stopwatch_start_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_start),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                StopwatchStatus.RUNNING -> {
                    OutlinedButton(
                        onClick = onLap,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("stopwatch_lap_button"),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flag,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_lap),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Button(
                        onClick = onPause,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("stopwatch_pause_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_pause),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                StopwatchStatus.PAUSED -> {
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("stopwatch_reset_button"),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_reset),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Button(
                        onClick = onStartOrResume,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("stopwatch_resume_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_resume),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        if (status == StopwatchStatus.PAUSED && elapsedMillis > 0L) {
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .testTag("stopwatch_save_button")
                    .clickable(onClick = onOpenSave),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkAdd,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.stopwatch_save_session),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun LapsPanel(
    state: StopwatchUiState,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        if (state.laps.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.stopwatch_laps_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.stopwatch_empty_laps),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.stopwatch_col_lap),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.stopwatch_col_split),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.stopwatch_col_total),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.laps, key = { it.number }) { lap ->
                        LapRow(
                            lap = lap,
                            isFastest = lap.number == state.fastestLapNumber,
                            isSlowest = lap.number == state.slowestLapNumber
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LapRow(
    lap: StopwatchLap,
    isFastest: Boolean,
    isSlowest: Boolean,
) {
    val bgColor = when {
        isFastest -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        isSlowest -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f)
    }
    val splitColor = when {
        isFastest -> MaterialTheme.colorScheme.secondary
        isSlowest -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1.1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "#%02d", lap.number),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isFastest || isSlowest) {
                    Text(
                        text = if (isFastest) {
                            stringResource(R.string.stopwatch_fastest)
                        } else {
                            stringResource(R.string.stopwatch_slowest)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = splitColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = UzbekDateFormat.formatLapShort(lap.splitMillis),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                    fontFeatureSettings = "tnum"
                ),
                color = splitColor,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f)
            )
            Text(
                text = UzbekDateFormat.formatLapShort(lap.totalMillis),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.95f)
            )
        }
    }
}

@Composable
private fun SaveSessionDialog(
    elapsedMillis: Long,
    lapCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var label by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.stopwatch_save_session)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${UzbekDateFormat.formatElapsed(elapsedMillis)} • ${stringResource(R.string.stopwatch_laps_count, lapCount)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = MaterialTheme.typography.labelSmall.fontFamily
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(stringResource(R.string.stopwatch_session_label_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("session_label_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(label) },
                modifier = Modifier.testTag("confirm_save_session_button")
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
private fun SavedSessionsSheetContent(
    sessions: List<StopwatchSessionEntity>,
    onDelete: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            text = stringResource(R.string.stopwatch_saved_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(12.dp))
        if (sessions.isEmpty()) {
            Text(
                text = stringResource(R.string.stopwatch_saved_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items(sessions, key = { it.id }) { session ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${session.dateKey} • ${stringResource(R.string.stopwatch_laps_count, session.lapCount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = UzbekDateFormat.formatElapsed(session.totalMillis),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onDelete(session.id) },
                                modifier = Modifier.testTag("history_delete_${session.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_history),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
