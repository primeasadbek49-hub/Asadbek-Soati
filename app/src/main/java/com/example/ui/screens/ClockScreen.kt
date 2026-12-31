package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClockDisplayMode
import com.example.data.ClockPrefs
import com.example.ui.ClockSnapshot
import com.example.ui.components.AnalogWatchDial
import java.util.Locale

@Composable
fun ClockScreen(
    snapshot: ClockSnapshot,
    prefs: ClockPrefs,
    todayNotesCount: Int,
    onToggleTheme: () -> Unit,
    onSet24Hour: (Boolean) -> Unit,
    onSetDisplayMode: (ClockDisplayMode) -> Unit,
    onOpenCalendarToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val greeting = when (snapshot.hour24) {
        in 5..11 -> stringResource(R.string.greeting_morning)
        in 12..17 -> stringResource(R.string.greeting_day)
        in 18..21 -> stringResource(R.string.greeting_evening)
        else -> stringResource(R.string.greeting_night)
    }

    val scrollState = rememberScrollState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        val isWide = maxWidth >= 680.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 880.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.clock_badge_personal).uppercase(Locale.ROOT),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (prefs.darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_theme),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Mode selector pill
            ClockModeSegmentedControl(
                selectedMode = prefs.displayMode,
                onSelectMode = onSetDisplayMode,
                modifier = Modifier.widthIn(max = 420.dp)
            )

            Spacer(Modifier.height(24.dp))

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 920.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (prefs.displayMode != ClockDisplayMode.DIGITAL) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            AnalogWatchDial(
                                snapshot = snapshot,
                                contentDesc = stringResource(R.string.cd_analog_clock),
                                modifier = Modifier.widthIn(max = 310.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1.1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DigitalTimeHero(
                            snapshot = snapshot,
                            is24Hour = prefs.is24Hour,
                            onSet24Hour = onSet24Hour,
                            showLargeDigits = prefs.displayMode == ClockDisplayMode.DIGITAL
                        )
                        Spacer(Modifier.height(20.dp))
                        PersonalDayStatsGrid(
                            snapshot = snapshot,
                            todayNotesCount = todayNotesCount,
                            onOpenCalendarToday = onOpenCalendarToday
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedContent(
                        targetState = prefs.displayMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "clock_mode_switch"
                    ) { mode ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (mode != ClockDisplayMode.DIGITAL) {
                                AnalogWatchDial(
                                    snapshot = snapshot,
                                    contentDesc = stringResource(R.string.cd_analog_clock),
                                    modifier = Modifier
                                        .widthIn(max = if (mode == ClockDisplayMode.ANALOG) 310.dp else 250.dp)
                                        .padding(vertical = 4.dp)
                                )
                                Spacer(Modifier.height(20.dp))
                            }

                            if (mode == ClockDisplayMode.ANALOG) {
                                DateAndZoneChipRow(snapshot = snapshot)
                            } else {
                                DigitalTimeHero(
                                    snapshot = snapshot,
                                    is24Hour = prefs.is24Hour,
                                    onSet24Hour = onSet24Hour,
                                    showLargeDigits = mode == ClockDisplayMode.DIGITAL
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    PersonalDayStatsGrid(
                        snapshot = snapshot,
                        todayNotesCount = todayNotesCount,
                        onOpenCalendarToday = onOpenCalendarToday
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ClockModeSegmentedControl(
    selectedMode: ClockDisplayMode,
    onSelectMode: (ClockDisplayMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = listOf(
        ClockDisplayMode.BOTH to stringResource(R.string.clock_mode_both),
        ClockDisplayMode.ANALOG to stringResource(R.string.clock_mode_analog),
        ClockDisplayMode.DIGITAL to stringResource(R.string.clock_mode_digital),
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { (mode, label) ->
                val isSelected = selectedMode == mode
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("clock_mode_${mode.name.lowercase(Locale.ROOT)}")
                        .clickable { onSelectMode(mode) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitalTimeHero(
    snapshot: ClockSnapshot,
    is24Hour: Boolean,
    onSet24Hour: (Boolean) -> Unit,
    showLargeDigits: Boolean,
) {
    val hourText = if (is24Hour) {
        String.format(Locale.US, "%02d", snapshot.hour24)
    } else {
        String.format(Locale.US, "%02d", snapshot.hour12)
    }
    val minuteText = String.format(Locale.US, "%02d", snapshot.minute)
    val secondText = String.format(Locale.US, "%02d", snapshot.second)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = if (showLargeDigits) 34.dp else 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$hourText:$minuteText",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (showLargeDigits) 68.sp else 54.sp,
                        lineHeight = if (showLargeDigits) 72.sp else 58.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(Modifier.width(6.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    if (!is24Hour) {
                        Text(
                            text = if (snapshot.isAm) "AM" else "PM",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(
                        text = secondText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            DateAndZoneChipRow(snapshot = snapshot)

            Spacer(Modifier.height(14.dp))

            // 24h / 12h format toggle pill
            Surface(
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .testTag("format_toggle_button")
                    .clickable { onSet24Hour(!is24Hour) },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = stringResource(R.string.cd_clock_format),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (is24Hour) {
                            stringResource(R.string.clock_format_24)
                        } else {
                            stringResource(R.string.clock_format_12)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun DateAndZoneChipRow(snapshot: ClockSnapshot) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = snapshot.date.formattedFull(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "${snapshot.timeZoneLabel} • ${snapshot.offsetLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PersonalDayStatsGrid(
    snapshot: ClockSnapshot,
    todayNotesCount: Int,
    onOpenCalendarToday: () -> Unit,
) {
    val minutesPassed = snapshot.hour24 * 60 + snapshot.minute
    val minutesLeft = (24 * 60 - minutesPassed).coerceAtLeast(0)
    val hoursLeft = minutesLeft / 60
    val minsLeftRem = minutesLeft % 60
    val dayProgress = (minutesPassed / 1440f).coerceIn(0f, 1f)

    val dayOfYear = snapshot.date.dayOfYear()
    val daysInYear = snapshot.date.daysInYear()
    val weekNum = snapshot.date.weekOfYear()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Day progress subtle card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HourglassBottom,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.clock_stat_left),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = stringResource(R.string.clock_hours_left, hoursLeft, minsLeftRem),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = MaterialTheme.typography.labelSmall.fontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { dayProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    strokeCap = StrokeCap.Round
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatMiniCard(
                icon = Icons.Outlined.CalendarMonth,
                label = stringResource(R.string.clock_stat_week),
                value = "#$weekNum",
                modifier = Modifier.weight(1f)
            )
            StatMiniCard(
                icon = Icons.Outlined.Today,
                label = stringResource(R.string.clock_stat_day_of_year),
                value = "$dayOfYear/$daysInYear",
                modifier = Modifier.weight(1f)
            )
        }

        // Interactive shortcut to today's notes in Calendar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .testTag("clock_today_notes_card")
                .clickable(onClick = onOpenCalendarToday),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EventNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.clock_stat_today_notes),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (todayNotesCount == 0) {
                                stringResource(R.string.calendar_empty_title)
                            } else {
                                "$todayNotesCount ta eslatma"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "$todayNotesCount",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = MaterialTheme.typography.displayLarge.fontFamily
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
