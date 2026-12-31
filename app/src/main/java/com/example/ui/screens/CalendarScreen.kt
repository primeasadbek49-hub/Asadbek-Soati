package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppDate
import com.example.data.CalendarNoteEntity
import com.example.data.NoteCategory
import com.example.data.UzbekDateFormat
import com.example.data.YearMonthValue
import com.example.ui.theme.CategoryHolidayDark
import com.example.ui.theme.CategoryHolidayLight
import com.example.ui.theme.CategoryImportantDark
import com.example.ui.theme.CategoryImportantLight
import com.example.ui.theme.CategoryPersonalDark
import com.example.ui.theme.CategoryPersonalLight
import com.example.ui.theme.CategoryWorkDark
import com.example.ui.theme.CategoryWorkLight

@Composable
fun CalendarScreen(
    displayedMonth: YearMonthValue,
    selectedDate: AppDate,
    notesForSelectedDate: List<CalendarNoteEntity>,
    noteCountsByDate: Map<String, Int>,
    isDarkTheme: Boolean,
    onSelectDate: (AppDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit,
    onAddNote: (title: String, detail: String, timeText: String, category: NoteCategory) -> Unit,
    onToggleNoteDone: (CalendarNoteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onBackToClock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackToClock)

    val today = remember { AppDate.today() }
    var showAddDialog by remember { mutableStateOf(false) }
    val isCurrentMonth = displayedMonth.year == today.year && displayedMonth.month == today.month

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(modifier = Modifier.weight(1.05f)) {
                    CalendarMonthHeader(
                        displayedMonth = displayedMonth,
                        showTodayChip = !isCurrentMonth || selectedDate != today,
                        onPrevMonth = onPrevMonth,
                        onNextMonth = onNextMonth,
                        onGoToToday = onGoToToday
                    )
                    Spacer(Modifier.height(12.dp))
                    CalendarMonthGridCard(
                        displayedMonth = displayedMonth,
                        selectedDate = selectedDate,
                        today = today,
                        noteCountsByDate = noteCountsByDate,
                        onSelectDate = onSelectDate
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    SelectedDateNotesList(
                        selectedDate = selectedDate,
                        notes = notesForSelectedDate,
                        isDarkTheme = isDarkTheme,
                        onToggleNoteDone = onToggleNoteDone,
                        onDeleteNote = onDeleteNote,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    CalendarMonthHeader(
                        displayedMonth = displayedMonth,
                        showTodayChip = !isCurrentMonth || selectedDate != today,
                        onPrevMonth = onPrevMonth,
                        onNextMonth = onNextMonth,
                        onGoToToday = onGoToToday
                    )
                }

                item {
                    CalendarMonthGridCard(
                        displayedMonth = displayedMonth,
                        selectedDate = selectedDate,
                        today = today,
                        noteCountsByDate = noteCountsByDate,
                        onSelectDate = onSelectDate
                    )
                }

                item {
                    SelectedDateHeader(
                        selectedDate = selectedDate,
                        noteCount = notesForSelectedDate.size
                    )
                }

                if (notesForSelectedDate.isEmpty()) {
                    item { EmptyNotesCard() }
                } else {
                    items(notesForSelectedDate, key = { it.id }) { note ->
                        NoteItemCard(
                            note = note,
                            isDarkTheme = isDarkTheme,
                            onToggleDone = { onToggleNoteDone(note) },
                            onDelete = { onDeleteNote(note.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_note_fab")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.cd_add_note)
            )
        }
    }

    if (showAddDialog) {
        AddNoteDialog(
            selectedDate = selectedDate,
            isDarkTheme = isDarkTheme,
            onDismiss = { showAddDialog = false },
            onConfirm = { title, detail, timeText, category ->
                onAddNote(title, detail, timeText, category)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun CalendarMonthHeader(
    displayedMonth: YearMonthValue,
    showTodayChip: Boolean,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.nav_calendar).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = displayedMonth.title(),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (showTodayChip) {
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(CircleShape)
                        .testTag("calendar_today_button")
                        .clickable(onClick = onGoToToday),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Today,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.btn_today),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            IconButton(
                onClick = onPrevMonth,
                modifier = Modifier.testTag("calendar_prev_month")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.cd_prev_month),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onNextMonth,
                modifier = Modifier.testTag("calendar_next_month")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.cd_next_month),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun CalendarMonthGridCard(
    displayedMonth: YearMonthValue,
    selectedDate: AppDate,
    today: AppDate,
    noteCountsByDate: Map<String, Int>,
    onSelectDate: (AppDate) -> Unit,
) {
    val cells = remember(displayedMonth) { displayedMonth.buildCalendarGrid() }
    val weeks = remember(cells) { cells.chunked(7) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Weekday headers (Monday first)
            Row(modifier = Modifier.fillMaxWidth()) {
                UzbekDateFormat.weekdaysShort.forEachIndexed { index, label ->
                    val isWeekend = index >= 5
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isWeekend) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            weeks.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEachIndexed { colIndex, date ->
                        if (date == null) {
                            Spacer(modifier = Modifier.weight(1f).height(48.dp))
                        } else {
                            val isToday = date == today
                            val isSelected = date == selectedDate
                            val hasNotes = (noteCountsByDate[date.key] ?: 0) > 0
                            val isWeekend = colIndex >= 5

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (isToday && !isSelected) {
                                            Modifier.border(
                                                width = 1.5.dp,
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("calendar_day_${date.key}")
                                    .clickable { onSelectDate(date) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${date.day}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            isToday -> MaterialTheme.colorScheme.primary
                                            isWeekend -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    if (hasNotes) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) {
                                                        MaterialTheme.colorScheme.onPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.secondary
                                                    }
                                                )
                                        )
                                    } else {
                                        Spacer(Modifier.height(5.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDateNotesList(
    selectedDate: AppDate,
    notes: List<CalendarNoteEntity>,
    isDarkTheme: Boolean,
    onToggleNoteDone: (CalendarNoteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SelectedDateHeader(selectedDate = selectedDate, noteCount = notes.size)
        }
        if (notes.isEmpty()) {
            item { EmptyNotesCard() }
        } else {
            items(notes, key = { it.id }) { note ->
                NoteItemCard(
                    note = note,
                    isDarkTheme = isDarkTheme,
                    onToggleDone = { onToggleNoteDone(note) },
                    onDelete = { onDeleteNote(note.id) }
                )
            }
        }
    }
}

@Composable
private fun SelectedDateHeader(selectedDate: AppDate, noteCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = selectedDate.formattedFull(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.calendar_notes_title),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (noteCount > 0) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "$noteCount",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyNotesCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.EventAvailable,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.calendar_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.calendar_empty_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NoteItemCard(
    note: CalendarNoteEntity,
    isDarkTheme: Boolean,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit,
) {
    val category = NoteCategory.fromName(note.categoryName)
    val catColor = categoryColor(category, isDarkTheme)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier.testTag("note_toggle_${note.id}")
            ) {
                Icon(
                    imageVector = if (note.isDone) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = stringResource(R.string.cd_toggle_done),
                    tint = if (note.isDone) MaterialTheme.colorScheme.secondary else catColor
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (note.isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (note.isDone) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (note.detail.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = note.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = catColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = categoryLabel(category),
                            style = MaterialTheme.typography.labelSmall,
                            color = catColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (note.timeText.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = note.timeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("note_delete_${note.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_note),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddNoteDialog(
    selectedDate: AppDate,
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (title: String, detail: String, timeText: String, category: NoteCategory) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var timeText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(NoteCategory.PERSONAL) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = stringResource(R.string.dialog_add_note_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = selectedDate.formattedFull(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (showError && it.isNotBlank()) showError = false
                    },
                    label = { Text(stringResource(R.string.hint_note_title)) },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(stringResource(R.string.error_empty_title)) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input")
                )
                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    label = { Text(stringResource(R.string.hint_note_time)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_time_input")
                )
                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = { Text(stringResource(R.string.hint_note_detail)) },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_detail_input")
                )
                Text(
                    text = stringResource(R.string.label_category),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NoteCategory.entries.forEach { cat ->
                        val catColor = categoryColor(cat, isDarkTheme)
                        val selected = cat == category
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { category = cat },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) catColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) catColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = categoryLabel(cat),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) catColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        showError = true
                    } else {
                        onConfirm(title, detail, timeText, category)
                    }
                },
                modifier = Modifier.testTag("save_note_button")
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
private fun categoryLabel(category: NoteCategory): String = when (category) {
    NoteCategory.PERSONAL -> stringResource(R.string.cat_personal)
    NoteCategory.IMPORTANT -> stringResource(R.string.cat_important)
    NoteCategory.WORK -> stringResource(R.string.cat_work)
    NoteCategory.HOLIDAY -> stringResource(R.string.cat_holiday)
}

private fun categoryColor(category: NoteCategory, isDark: Boolean): Color = when (category) {
    NoteCategory.PERSONAL -> if (isDark) CategoryPersonalDark else CategoryPersonalLight
    NoteCategory.IMPORTANT -> if (isDark) CategoryImportantDark else CategoryImportantLight
    NoteCategory.WORK -> if (isDark) CategoryWorkDark else CategoryWorkLight
    NoteCategory.HOLIDAY -> if (isDark) CategoryHolidayDark else CategoryHolidayLight
}
