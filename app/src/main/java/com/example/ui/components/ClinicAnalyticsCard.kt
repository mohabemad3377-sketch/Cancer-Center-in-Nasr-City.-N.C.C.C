package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.Appointment
import com.example.data.model.DoctorDailySchedule
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.theme.CrimsonCoralTertiary
import com.example.ui.theme.SapphireSecondary
import com.example.ui.theme.TealPrimary
import java.util.Locale

private enum class ClinicChartTab {
    PEAK_HOURS,
    AVAILABILITY_TRENDS,
}

private data class PeakHourBucket(
    val hourLabel: String,
    val shortLabel: String,
    val bookingIntensity: Int,
    val isOutpatientWindow: Boolean,
)

private data class DepartmentAvailabilityMetric(
    val departmentId: String,
    val departmentName: String,
    val doctorCount: Int,
    val totalDailyCapacity: Int,
    val bookedCount: Int,
    val availablePercent: Int,
)

@Composable
fun ClinicAnalyticsCard(
    appointments: List<Appointment> = emptyList(),
    doctorSchedules: Map<String, DoctorDailySchedule> = emptyMap(),
    onSelectDepartment: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current
    var activeTab by remember { mutableStateOf(ClinicChartTab.PEAK_HOURS) }

    val peakHoursData = remember(appointments) {
        val hourOrder = listOf(
            "09:00 AM" to "9 AM",
            "10:00 AM" to "10 AM",
            "11:00 AM" to "11 AM",
            "12:00 PM" to "12 PM",
            "01:00 PM" to "1 PM",
            "02:00 PM" to "2 PM",
            "03:00 PM" to "3 PM",
            "04:00 PM" to "4 PM",
        )
        val slotWeights = MutableList(hourOrder.size) { 0 }
        // Aggregate published doctor & outpatient clinic time-slot availability
        ClinicCatalog.doctors.forEach { doc ->
            doc.availableSlots.forEach { slot ->
                val idx = matchHourBucket(slot)
                if (idx in slotWeights.indices) {
                    slotWeights[idx] += 2
                }
            }
        }
        // Layer patient's live appointments on top so chart responds immediately to real bookings
        appointments.filter { it.status != Appointment.STATUS_CANCELLED }.forEach { appt ->
            val idx = matchHourBucket(appt.appointmentTime)
            if (idx in slotWeights.indices) {
                slotWeights[idx] += 3
            }
        }
        hourOrder.mapIndexed { idx, (full, short) ->
            PeakHourBucket(
                hourLabel = full,
                shortLabel = short,
                bookingIntensity = slotWeights[idx].coerceAtLeast(1),
                isOutpatientWindow = idx <= 6, // 9:00 AM - 3:00 PM official clinic window
            )
        }
    }

    var selectedHourIndex by remember(peakHoursData) {
        val peakIdx = peakHoursData.indices.maxByOrNull { peakHoursData[it].bookingIntensity } ?: 1
        mutableIntStateOf(peakIdx)
    }

    val departmentMetrics = remember(doctorSchedules, appointments, lang) {
        ClinicCatalog.departments.map { dept ->
            val docs = ClinicCatalog.doctors.filter { it.specialtyId == dept.id }
            val capPerDay = (docs.size.coerceAtLeast(1)) * Appointment.MAX_DAILY_APPOINTMENTS_PER_DOCTOR.toInt()
            val liveScheduleBooked = docs.sumOf { doc ->
                (doctorSchedules[doc.id]?.bookedCount ?: 0L).toInt()
            }
            val userApptsInDept = appointments.count { appt ->
                appt.status == Appointment.STATUS_CONFIRMED &&
                    docs.any { it.id == appt.doctorId }
            }
            val booked = (liveScheduleBooked + userApptsInDept).coerceIn(0, capPerDay)
            val available = (capPerDay - booked).coerceAtLeast(0)
            val pct = ((available.toFloat() / capPerDay.toFloat()) * 100f).toInt().coerceIn(0, 100)
            DepartmentAvailabilityMetric(
                departmentId = dept.id,
                departmentName = if (lang == ClinicLanguage.AR) dept.nameAr else dept.nameEn,
                doctorCount = docs.size,
                totalDailyCapacity = capPerDay,
                bookedCount = booked,
                availablePercent = pct,
            )
        }
    }

    val peakBucket = peakHoursData.getOrNull(selectedHourIndex) ?: peakHoursData.first()
    val maxIntensity = (peakHoursData.maxOfOrNull { it.bookingIntensity } ?: 1).coerceAtLeast(1)

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("clinic_analytics_chart_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.analyticsCardTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.analyticsCardSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = activeTab == ClinicChartTab.PEAK_HOURS,
                    onClick = { activeTab = ClinicChartTab.PEAK_HOURS },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text(strings.analyticsPeakHoursTab, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("analytics_peak_hours_tab"),
                )
                FilterChip(
                    selected = activeTab == ClinicChartTab.AVAILABILITY_TRENDS,
                    onClick = { activeTab = ClinicChartTab.AVAILABILITY_TRENDS },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text(strings.analyticsAvailabilityTab, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("analytics_availability_tab"),
                )
            }

            if (activeTab == ClinicChartTab.PEAK_HOURS) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${peakBucket.hourLabel} • ${
                                if (peakBucket.isOutpatientWindow) strings.analyticsOutpatientWindowTag
                                else strings.analyticsExtendedConsultTag
                            }",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = String.format(
                                Locale.getDefault(),
                                strings.analyticsSlotDensityFormat,
                                peakBucket.bookingIntensity,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                // Native Compose Canvas Bar + Trend Curve Chart
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                        .padding(top = 6.dp)
                        .testTag("analytics_peak_hours_canvas"),
                ) {
                    val count = peakHoursData.size
                    val chartTop = 12f
                    val chartBottom = size.height - 14f
                    val chartHeight = (chartBottom - chartTop).coerceAtLeast(1f)
                    val stepWidth = size.width / count.toFloat()
                    val barWidth = (stepWidth * 0.46f).coerceAtLeast(10f)

                    // Subtle horizontal grid lines
                    for (gridStep in 0..3) {
                        val y = chartTop + (chartHeight * (gridStep / 3f))
                        drawLine(
                            color = outlineColor.copy(alpha = 0.35f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.5f,
                        )
                    }

                    val curvePoints = mutableListOf<Offset>()
                    peakHoursData.forEachIndexed { index, bucket ->
                        val ratio = bucket.bookingIntensity.toFloat() / maxIntensity.toFloat()
                        val barHeight = (chartHeight * ratio).coerceAtLeast(12f)
                        val left = (index * stepWidth) + ((stepWidth - barWidth) / 2f)
                        val top = chartBottom - barHeight
                        val centerX = left + (barWidth / 2f)
                        curvePoints.add(Offset(centerX, top))

                        val isSelected = index == selectedHourIndex
                        val barBrush = Brush.verticalGradient(
                            colors = if (isSelected) {
                                listOf(CrimsonCoralTertiary, primaryColor)
                            } else if (bucket.isOutpatientWindow) {
                                listOf(TealPrimary, secondaryColor.copy(alpha = 0.8f))
                            } else {
                                listOf(SapphireSecondary.copy(alpha = 0.65f), trackColor)
                            },
                            startY = top,
                            endY = chartBottom,
                        )
                        drawRoundRect(
                            brush = barBrush,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(10f, 10f),
                        )
                    }

                    if (curvePoints.size >= 2) {
                        val path = Path().apply {
                            moveTo(curvePoints.first().x, curvePoints.first().y)
                            for (i in 1 until curvePoints.size) {
                                val prev = curvePoints[i - 1]
                                val curr = curvePoints[i]
                                val midX = (prev.x + curr.x) / 2f
                                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = tertiaryColor,
                            style = Stroke(width = 4f, cap = StrokeCap.Round),
                        )
                        curvePoints.forEachIndexed { idx, pt ->
                            drawCircle(
                                color = if (idx == selectedHourIndex) tertiaryColor else primaryColor,
                                radius = if (idx == selectedHourIndex) 7f else 4.5f,
                                center = pt,
                            )
                        }
                    }
                }

                // Tappable Hour Axis Labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    peakHoursData.forEachIndexed { index, bucket ->
                        val isSelected = index == selectedHourIndex
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedHourIndex = index }
                                .padding(vertical = 4.dp),
                        ) {
                            Text(
                                text = bucket.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 2.dp),
                            )
                        }
                    }
                }
            } else {
                // Department Doctor Availability Trends
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analytics_availability_list"),
                ) {
                    departmentMetrics.forEach { metric ->
                        Surface(
                            onClick = { onSelectDepartment(metric.departmentId) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${metric.departmentName} (${metric.doctorCount} ${strings.specialistsCountLabel})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = String.format(
                                            Locale.getDefault(),
                                            strings.analyticsAvailabilityRatioFormat,
                                            metric.availablePercent,
                                            metric.totalDailyCapacity - metric.bookedCount,
                                            metric.totalDailyCapacity,
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp),
                                ) {
                                    val availableFraction = (metric.availablePercent / 100f).coerceIn(0.04f, 1f)
                                    drawRoundRect(
                                        color = trackColor,
                                        topLeft = Offset.Zero,
                                        size = size,
                                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                                    )
                                    drawRoundRect(
                                        brush = Brush.horizontalGradient(
                                            listOf(primaryColor, secondaryColor)
                                        ),
                                        topLeft = Offset.Zero,
                                        size = Size(size.width * availableFraction, size.height),
                                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun matchHourBucket(timeLabel: String): Int {
    val clean = timeLabel.trim().uppercase(Locale.ENGLISH)
    return when {
        clean.startsWith("09:") || clean.startsWith("9:") -> 0
        clean.startsWith("10:") -> 1
        clean.startsWith("11:") -> 2
        clean.startsWith("12:") -> 3
        clean.startsWith("01:") || clean.startsWith("1:") -> 4
        clean.startsWith("02:") || clean.startsWith("2:") -> 5
        clean.startsWith("03:") || clean.startsWith("3:") -> 6
        clean.startsWith("04:") || clean.startsWith("4:") -> 7
        else -> 1
    }
}
