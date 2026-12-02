package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Appointment
import com.example.data.model.DoctorDailySchedule
import com.example.ui.localization.LocalClinicStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun DoctorCapacityBanner(
    doctorId: String,
    selectedDate: String,
    doctorSchedules: Map<String, DoctorDailySchedule>,
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    val maxPerDay = Appointment.MAX_DAILY_APPOINTMENTS_PER_DOCTOR
    val bookedCount = (doctorSchedules[selectedDate]?.bookedCount ?: 0L).coerceIn(0L, maxPerDay)
    val isFull = bookedCount >= maxPerDay

    val nextAvailableDate = remember(doctorId, selectedDate, doctorSchedules) {
        if (!isFull) {
            selectedDate
        } else {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
            val baseCal = Calendar.getInstance().apply {
                runCatching { fmt.parse(selectedDate) }.getOrNull()?.let { time = it }
            }
            var foundDate: String? = null
            for (offset in 1..30) {
                val candidateCal = (baseCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, offset)
                }
                val candidateIso = fmt.format(candidateCal.time)
                val count = doctorSchedules[candidateIso]?.bookedCount ?: 0L
                if (count < maxPerDay) {
                    foundDate = candidateIso
                    break
                }
            }
            foundDate ?: selectedDate
        }
    }

    val containerColor = if (isFull) {
        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    }
    val accentColor = if (isFull) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("doctor_daily_capacity_banner"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor,
                ) {
                    Text(
                        text = strings.clinicAbbreviation,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = strings.dailyLimitBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isFull) Icons.Filled.EventRepeat else Icons.Filled.EventAvailable,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isFull) {
                        String.format(
                            Locale.getDefault(),
                            strings.dailyQuotaFullWarningFormat,
                            selectedDate,
                            nextAvailableDate,
                        )
                    } else {
                        String.format(
                            Locale.getDefault(),
                            strings.dailyQuotaInfoFormat,
                            selectedDate,
                            bookedCount.toInt(),
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            LinearProgressIndicator(
                progress = { (bookedCount.toFloat() / maxPerDay.toFloat()).coerceIn(0f, 1f) },
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
            )
        }
    }
}
