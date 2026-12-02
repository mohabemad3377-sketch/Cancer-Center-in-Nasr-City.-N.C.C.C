package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.OutpatientBooking
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.theme.LocalClinicDarkTheme
import com.example.ui.theme.StatusCancelledBg
import com.example.ui.theme.StatusCancelledBgDark
import com.example.ui.theme.StatusCancelledText
import com.example.ui.theme.StatusCancelledTextDark
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedBgDark
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusCompletedTextDark
import com.example.ui.theme.StatusConfirmedBg
import com.example.ui.theme.StatusConfirmedBgDark
import com.example.ui.theme.StatusConfirmedText
import com.example.ui.theme.StatusConfirmedTextDark
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingBgDark
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusPendingTextDark
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppointmentTimelineCard(
    appointment: Appointment,
    isUpcomingPeriod: Boolean,
    isPastDateConfirmed: Boolean,
    onReschedule: () -> Unit,
    onComplete: () -> Unit,
    onCancelRequest: () -> Unit,
    onBookAgain: () -> Unit,
    onDelete: () -> Unit,
    onPrintClick: () -> Unit = {},
    onShowQrClick: () -> Unit = {},
) {
    val strings = LocalClinicStrings.current
    val isDark = LocalClinicDarkTheme.current
    val (badgeBg, badgeFg, statusLabel) = when (appointment.status) {
        Appointment.STATUS_COMPLETED -> Triple(
            if (isDark) StatusCompletedBgDark else StatusCompletedBg,
            if (isDark) StatusCompletedTextDark else StatusCompletedText,
            strings.statusCompleted,
        )
        Appointment.STATUS_CANCELLED -> Triple(
            if (isDark) StatusCancelledBgDark else StatusCancelledBg,
            if (isDark) StatusCancelledTextDark else StatusCancelledText,
            strings.statusCancelled,
        )
        else -> Triple(
            if (isDark) StatusConfirmedBgDark else StatusConfirmedBg,
            if (isDark) StatusConfirmedTextDark else StatusConfirmedText,
            strings.statusConfirmed,
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("appointment_card_${appointment.id}"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = strings.doctorVisitBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = appointment.doctorName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = appointment.specialty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isPastDateConfirmed) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = strings.pastDueBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeFg,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            if (appointment.dailyQueueNumber > 0L || appointment.wasCarriedOver) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (appointment.dailyQueueNumber > 0L) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("appointment_queue_badge_${appointment.id}"),
                        ) {
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    strings.queueSlotFormat,
                                    appointment.dailyQueueNumber.toInt(),
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (appointment.wasCarriedOver && appointment.requestedDate.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("appointment_carryover_badge_${appointment.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EventRepeat,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = String.format(
                                        Locale.getDefault(),
                                        strings.carriedOverFromFormat,
                                        appointment.requestedDate,
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = appointment.appointmentDate,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = appointment.appointmentTime,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (appointment.visitType == Appointment.VISIT_TYPE_VIDEO) {
                                Icons.Filled.VideoCall
                            } else {
                                Icons.Filled.LocalHospital
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "$${appointment.feeUsd}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            if (appointment.reason.isNotBlank()) {
                Text(
                    text = "${strings.reasonLabel}: ${appointment.reason}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (appointment.notes.isNotBlank()) {
                Text(
                    text = appointment.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OfficialElectronicSignatureBanner(
                documentTitle = strings.doctorVisitBadge,
                referenceId = appointment.id,
                compact = true,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            if (isUpcomingPeriod && appointment.status == Appointment.STATUS_CONFIRMED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onReschedule,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reschedule_appt_${appointment.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditCalendar,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(strings.rescheduleAction, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onComplete,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("complete_appt_${appointment.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(strings.markCompletedAction, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(
                        onClick = onShowQrClick,
                        modifier = Modifier.testTag("qr_appt_${appointment.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCode2,
                            contentDescription = strings.viewQrPassAction,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    IconButton(
                        onClick = onPrintClick,
                        modifier = Modifier.testTag("print_appt_${appointment.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Print,
                            contentDescription = strings.printAppointmentAction,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    TextButton(
                        onClick = onCancelRequest,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("cancel_appt_${appointment.id}"),
                    ) {
                        Text(
                            text = strings.cancel,
                            color = MaterialTheme.colorScheme.tertiary,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onBookAgain,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("book_again_appt_${appointment.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.bookFollowUpAction, style = MaterialTheme.typography.labelMedium)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isPastDateConfirmed) {
                            TextButton(
                                onClick = onComplete,
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text(strings.markCompletedAction)
                            }
                        }
                        IconButton(
                            onClick = onShowQrClick,
                            modifier = Modifier.testTag("qr_past_appt_${appointment.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.QrCode2,
                                contentDescription = strings.viewQrPassAction,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        IconButton(
                            onClick = onPrintClick,
                            modifier = Modifier.testTag("print_past_appt_${appointment.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Print,
                                contentDescription = strings.printAppointmentAction,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        TextButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("delete_appt_${appointment.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = strings.deleteRecordAction,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.deleteRecordAction,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OutpatientVisitTimelineCard(
    booking: OutpatientBooking,
    isUpcomingPeriod: Boolean,
    onOpenOutpatientClinics: () -> Unit,
    onCancelBooking: () -> Unit,
    onPrintClick: () -> Unit = {},
    onShowQrClick: () -> Unit = {},
) {
    val strings = LocalClinicStrings.current
    val isDark = LocalClinicDarkTheme.current
    val (badgeBg, badgeFg, statusLabel) = when (booking.approvalStatus) {
        OutpatientBooking.APPROVAL_PENDING_SIGNATURE -> Triple(
            if (isDark) StatusPendingBgDark else StatusPendingBg,
            if (isDark) StatusPendingTextDark else StatusPendingText,
            strings.pendingDoctorSignatureBadge,
        )
        OutpatientBooking.APPROVAL_SIGNED -> Triple(
            if (isDark) StatusConfirmedBgDark else StatusConfirmedBg,
            if (isDark) StatusConfirmedTextDark else StatusConfirmedText,
            strings.doctorSignedApprovedBadge,
        )
        OutpatientBooking.APPROVAL_REJECTED -> Triple(
            if (isDark) StatusCancelledBgDark else StatusCancelledBg,
            if (isDark) StatusCancelledTextDark else StatusCancelledText,
            strings.rejectedBadge,
        )
        OutpatientBooking.APPROVAL_CANCELLED -> Triple(
            if (isDark) StatusCancelledBgDark else StatusCancelledBg,
            if (isDark) StatusCancelledTextDark else StatusCancelledText,
            strings.statusCancelled,
        )
        else -> Triple(
            if (isDark) StatusConfirmedBgDark else StatusConfirmedBg,
            if (isDark) StatusConfirmedTextDark else StatusConfirmedText,
            strings.statusConfirmed,
        )
    }

    val tierLabel = if (booking.bookingTier == OutpatientBooking.TIER_EMERGENCY) {
        "${strings.emergencyTierLabel} • #${booking.queueNumber}/5"
    } else {
        "${strings.regularTierLabel} • #${booking.queueNumber}/25"
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("outpatient_visit_card_${booking.id}"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MedicalServices,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = strings.outpatientVisitBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                    Text(
                        text = booking.clinicName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = booking.doctorName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(50),
            ) {
                Text(
                    text = tierLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(text = booking.appointmentDate, style = MaterialTheme.typography.labelLarge)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(text = booking.appointmentTime, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (booking.reason.isNotBlank()) {
                Text(
                    text = "${strings.reasonLabel}: ${booking.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OfficialElectronicSignatureBanner(
                documentTitle = strings.outpatientVisitBadge,
                referenceId = booking.id,
                compact = true,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onOpenOutpatientClinics,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(strings.viewInOutpatientPortalAction, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onShowQrClick,
                        modifier = Modifier.testTag("qr_outpatient_${booking.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCode2,
                            contentDescription = strings.viewQrPassAction,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = onPrintClick,
                        modifier = Modifier.testTag("print_outpatient_${booking.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Print,
                            contentDescription = strings.printClinicPassAction,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    if (isUpcomingPeriod &&
                        booking.approvalStatus != OutpatientBooking.APPROVAL_CANCELLED &&
                        booking.approvalStatus != OutpatientBooking.APPROVAL_REJECTED
                    ) {
                        TextButton(
                            onClick = onCancelBooking,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("cancel_outpatient_${booking.id}"),
                        ) {
                            Text(
                                text = strings.cancel,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommitteeVisitTimelineCard(
    caseBooking: CommitteeCaseBooking,
    isUpcomingPeriod: Boolean,
    onOpenMedicalCommittee: () -> Unit,
    onCancelCase: () -> Unit,
    onPrintClick: () -> Unit = {},
    onShowQrClick: () -> Unit = {},
) {
    val strings = LocalClinicStrings.current
    val isDark = LocalClinicDarkTheme.current
    val (badgeBg, badgeFg, statusLabel) = when (caseBooking.status) {
        CommitteeCaseBooking.STATUS_REVIEWED -> Triple(
            if (isDark) StatusCompletedBgDark else StatusCompletedBg,
            if (isDark) StatusCompletedTextDark else StatusCompletedText,
            strings.statusReviewed,
        )
        CommitteeCaseBooking.STATUS_URGENT_ESCALATED -> Triple(
            if (isDark) StatusCancelledBgDark else StatusCancelledBg,
            if (isDark) StatusCancelledTextDark else StatusCancelledText,
            strings.statusEscalated,
        )
        CommitteeCaseBooking.STATUS_CANCELLED -> Triple(
            if (isDark) StatusCancelledBgDark else StatusCancelledBg,
            if (isDark) StatusCancelledTextDark else StatusCancelledText,
            strings.statusCancelled,
        )
        else -> Triple(
            if (isDark) StatusConfirmedBgDark else StatusConfirmedBg,
            if (isDark) StatusConfirmedTextDark else StatusConfirmedText,
            strings.statusScheduled,
        )
    }

    val severityLabel = when (caseBooking.severityLevel) {
        CommitteeCaseBooking.SEVERITY_CRITICAL -> strings.severityCriticalLabel
        CommitteeCaseBooking.SEVERITY_HIGH -> strings.severityHighLabel
        CommitteeCaseBooking.SEVERITY_MODERATE -> strings.severityModerateLabel
        else -> strings.severityStableLabel
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("committee_visit_card_${caseBooking.id}"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = strings.committeeVisitBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                    Text(
                        text = caseBooking.committeeName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${caseBooking.departmentName} • ${caseBooking.selectedByCvDoctor}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "$severityLabel • #${caseBooking.caseNumber}/10",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(text = caseBooking.committeeDate, style = MaterialTheme.typography.labelLarge)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(text = caseBooking.committeeTime, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (caseBooking.diagnosisSummary.isNotBlank()) {
                Text(
                    text = caseBooking.diagnosisSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (caseBooking.committeeDecisionNote.isNotBlank()) {
                Text(
                    text = "${strings.committeeDecisionLabel}: ${caseBooking.committeeDecisionNote}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            OfficialElectronicSignatureBanner(
                documentTitle = strings.committeeVisitBadge,
                referenceId = caseBooking.id,
                compact = true,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onOpenMedicalCommittee,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(strings.viewInCommitteePortalAction, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onShowQrClick,
                        modifier = Modifier.testTag("qr_committee_${caseBooking.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCode2,
                            contentDescription = strings.viewQrPassAction,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = onPrintClick,
                        modifier = Modifier.testTag("print_committee_${caseBooking.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Print,
                            contentDescription = strings.printCommitteeCaseAction,
                            tint = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    if (isUpcomingPeriod &&
                        caseBooking.status != CommitteeCaseBooking.STATUS_CANCELLED &&
                        caseBooking.status != CommitteeCaseBooking.STATUS_REVIEWED
                    ) {
                        TextButton(
                            onClick = onCancelCase,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("cancel_committee_${caseBooking.id}"),
                        ) {
                            Text(
                                text = strings.cancel,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
