package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ClinicMonthCalendar(
    selectedIsoDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current

    val todayCal = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val todayYear = todayCal.get(Calendar.YEAR)
    val todayMonth = todayCal.get(Calendar.MONTH)
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)

    val isoFormatter = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH) }
    val todayIso = remember(todayCal) { isoFormatter.format(todayCal.time) }

    var displayedYear by remember(selectedIsoDate) {
        val parsed = runCatching { isoFormatter.parse(selectedIsoDate) }.getOrNull()
        val cal = Calendar.getInstance().apply { if (parsed != null) time = parsed }
        mutableIntStateOf(cal.get(Calendar.YEAR))
    }
    var displayedMonth by remember(selectedIsoDate) {
        val parsed = runCatching { isoFormatter.parse(selectedIsoDate) }.getOrNull()
        val cal = Calendar.getInstance().apply { if (parsed != null) time = parsed }
        mutableIntStateOf(cal.get(Calendar.MONTH))
    }

    val monthTitle = remember(displayedYear, displayedMonth, lang) {
        val cal = Calendar.getInstance().apply {
            clear()
            set(displayedYear, displayedMonth, 1)
        }
        val locale = if (lang == ClinicLanguage.AR) Locale.forLanguageTag("ar") else Locale.ENGLISH
        SimpleDateFormat("MMMM yyyy", locale).format(cal.time)
    }

    val canGoPrev = displayedYear > todayYear || (displayedYear == todayYear && displayedMonth > todayMonth)

    val dayCells = remember(displayedYear, displayedMonth) {
        val cal = Calendar.getInstance().apply {
            clear()
            set(displayedYear, displayedMonth, 1)
        }
        val firstDayOffset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val totalSlots = ((firstDayOffset + daysInMonth + 6) / 7) * 7
        List(totalSlots) { index ->
            val dayNum = index - firstDayOffset + 1
            if (dayNum in 1..daysInMonth) dayNum else null
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Month Navigation Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (canGoPrev) {
                            if (displayedMonth == 0) {
                                displayedMonth = 11
                                displayedYear -= 1
                            } else {
                                displayedMonth -= 1
                            }
                        }
                    },
                    enabled = canGoPrev,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("calendar_prev_month"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                    )
                }

                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                IconButton(
                    onClick = {
                        if (displayedMonth == 11) {
                            displayedMonth = 0
                            displayedYear += 1
                        } else {
                            displayedMonth += 1
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("calendar_next_month"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                    )
                }
            }

            // Day of week headers
            Row(modifier = Modifier.fillMaxWidth()) {
                strings.dayOfWeekHeaders.forEach { header ->
                    Text(
                        text = header,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Calendar Weeks Grid
            dayCells.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    week.forEach { dayNum ->
                        if (dayNum == null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                            )
                        } else {
                            val cellIso = remember(displayedYear, displayedMonth, dayNum) {
                                val cal = Calendar.getInstance().apply {
                                    clear()
                                    set(displayedYear, displayedMonth, dayNum)
                                }
                                isoFormatter.format(cal.time)
                            }
                            val isPast = (displayedYear < todayYear) ||
                                (displayedYear == todayYear && displayedMonth < todayMonth) ||
                                (displayedYear == todayYear && displayedMonth == todayMonth && dayNum < todayDay)
                            val isSelected = cellIso == selectedIsoDate
                            val isToday = cellIso == todayIso

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                            else -> androidx.compose.ui.graphics.Color.Transparent
                                        }
                                    )
                                    .clickable(enabled = !isPast) {
                                        onDateSelected(cellIso)
                                    }
                                    .testTag("calendar_day_$cellIso"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "$dayNum",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        isPast -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                        isToday -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
