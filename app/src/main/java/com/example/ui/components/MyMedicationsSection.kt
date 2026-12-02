package com.example.ui.components

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PatientMedication
import com.example.notifications.MedicationReminderScheduler
import com.example.notifications.NotificationHelper
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val PRESET_DOSAGE_TIMES = listOf(
    "08:00 AM",
    "12:00 PM",
    "02:00 PM",
    "06:00 PM",
    "08:00 PM",
    "10:00 PM",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyMedicationsSection(
    medicationsState: UiState<List<PatientMedication>>,
    isSubmitting: Boolean,
    onAddMedication: (
        name: String,
        dosage: String,
        frequency: String,
        dosageTimes: List<String>,
        instructions: String,
        remindersEnabled: Boolean,
        onDone: () -> Unit,
    ) -> Unit,
    onToggleReminder: (medicationId: String, enabled: Boolean) -> Unit,
    onDeleteMedication: (medicationId: String) -> Unit,
    onNotifyMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    val context = LocalContext.current
    var showAddSheet by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            onNotifyMessage(strings.notificationPermissionDeniedMsg)
        }
    }

    val ensureNotificationPermissionOrAsk: () -> Boolean = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            false
        } else {
            true
        }
    }

    val medications = (medicationsState as? UiState.Success)?.data.orEmpty()
    val totalActiveAlerts = remember(medications) {
        medications.filter { it.remindersEnabled }.sumOf { it.dosageTimes.size }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("my_medications_section"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Medication,
                                contentDescription = strings.myMedicationsTitle,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.myMedicationsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = strings.myMedicationsSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = String.format(
                                Locale.getDefault(),
                                strings.medicationReminderScheduledFormat,
                                totalActiveAlerts,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }

                Button(
                    onClick = { showAddSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_medication_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = strings.addMedicationAction.removePrefix("+ ").trim(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            when (medicationsState) {
                is UiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.loadingText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                is UiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = medicationsState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                is UiState.Success -> {
                    if (medications.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = strings.emptyMedicationsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = strings.emptyMedicationsBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        medications.forEach { med ->
                            MedicationCardItem(
                                medication = med,
                                frequencyLabel = frequencyDisplayName(med.frequency),
                                onToggleReminder = { enabled ->
                                    if (enabled) {
                                        ensureNotificationPermissionOrAsk()
                                    }
                                    onToggleReminder(med.id, enabled)
                                },
                                onTestAlert = {
                                    if (ensureNotificationPermissionOrAsk()) {
                                        val firstTime = med.dosageTimes.firstOrNull() ?: "08:00 AM"
                                        MedicationReminderScheduler.sendMedicationTestAlert(
                                            context = context,
                                            medicationName = med.name,
                                            dosage = med.dosage,
                                            timeLabel = firstTime,
                                        )
                                        onNotifyMessage(strings.dosageAlertSentMsg)
                                    }
                                },
                                onDelete = { onDeleteMedication(med.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddMedicationModalSheet(
            isSubmitting = isSubmitting,
            onDismiss = { showAddSheet = false },
            onSave = { name, dosage, frequency, dosageTimes, instructions, remindersEnabled ->
                if (remindersEnabled) {
                    ensureNotificationPermissionOrAsk()
                }
                onAddMedication(
                    name,
                    dosage,
                    frequency,
                    dosageTimes,
                    instructions,
                    remindersEnabled,
                ) {
                    showAddSheet = false
                }
            },
            onNotifyValidation = { onNotifyMessage(strings.medicationValidationMsg) },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MedicationCardItem(
    medication: PatientMedication,
    frequencyLabel: String,
    onToggleReminder: (Boolean) -> Unit,
    onTestAlert: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
        border = BorderStroke(
            width = 1.dp,
            color = if (medication.remindersEnabled) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("medication_card_${medication.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = medication.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = medication.dosage,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = frequencyLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_medication_button_${medication.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = strings.deleteRecordAction,
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                medication.dosageTimes.forEach { time ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = time,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            if (medication.instructions.isNotBlank()) {
                Text(
                    text = medication.instructions,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (medication.remindersEnabled) {
                            Icons.Filled.NotificationsActive
                        } else {
                            Icons.Filled.NotificationsOff
                        },
                        contentDescription = null,
                        tint = if (medication.remindersEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (medication.remindersEnabled) {
                            strings.dosageRemindersToggleLabel
                        } else {
                            strings.medicationReminderPausedLabel
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onTestAlert,
                        modifier = Modifier.testTag("medication_test_alert_${medication.id}"),
                    ) {
                        Text(strings.testDosageAlertAction)
                    }
                    Switch(
                        checked = medication.remindersEnabled,
                        onCheckedChange = onToggleReminder,
                        modifier = Modifier.testTag("medication_reminder_switch_${medication.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun frequencyDisplayName(frequency: String): String {
    val strings = LocalClinicStrings.current
    return when (frequency) {
        PatientMedication.FREQ_TWICE_DAILY -> strings.freqTwiceDaily
        PatientMedication.FREQ_THREE_TIMES -> strings.freqThreeTimesDaily
        PatientMedication.FREQ_AS_NEEDED -> strings.freqAsNeeded
        else -> strings.freqOnceDaily
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddMedicationModalSheet(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        dosage: String,
        frequency: String,
        dosageTimes: List<String>,
        instructions: String,
        remindersEnabled: Boolean,
    ) -> Unit,
    onNotifyValidation: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf(PatientMedication.FREQ_ONCE_DAILY) }
    val selectedTimes = remember { mutableStateListOf("08:00 AM") }
    var instructions by remember { mutableStateOf("") }
    var remindersEnabled by remember { mutableStateOf(true) }

    val availableTimes = remember(selectedTimes.toList()) {
        (PRESET_DOSAGE_TIMES + selectedTimes).distinct()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = strings.addMedicationAction.removePrefix("+ ").trim(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 120) name = it },
                label = { Text(strings.medicationNameLabel) },
                placeholder = { Text(strings.medicationNamePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("med_name_input"),
            )

            OutlinedTextField(
                value = dosage,
                onValueChange = { if (it.length <= 60) dosage = it },
                label = { Text(strings.medicationDosageLabel) },
                placeholder = { Text(strings.medicationDosagePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("med_dosage_input"),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.medicationFrequencyLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val options = listOf(
                        PatientMedication.FREQ_ONCE_DAILY to strings.freqOnceDaily,
                        PatientMedication.FREQ_TWICE_DAILY to strings.freqTwiceDaily,
                        PatientMedication.FREQ_THREE_TIMES to strings.freqThreeTimesDaily,
                        PatientMedication.FREQ_AS_NEEDED to strings.freqAsNeeded,
                    )
                    options.forEach { (freqKey, label) ->
                        FilterChip(
                            selected = frequency == freqKey,
                            onClick = {
                                frequency = freqKey
                                selectedTimes.clear()
                                when (freqKey) {
                                    PatientMedication.FREQ_ONCE_DAILY -> selectedTimes.add("08:00 AM")
                                    PatientMedication.FREQ_TWICE_DAILY -> selectedTimes.addAll(listOf("08:00 AM", "08:00 PM"))
                                    PatientMedication.FREQ_THREE_TIMES -> selectedTimes.addAll(listOf("08:00 AM", "02:00 PM", "10:00 PM"))
                                    else -> selectedTimes.add("12:00 PM")
                                }
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("med_freq_chip_$freqKey"),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.dosageTimesLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance()
                            TimePickerDialog(
                                context,
                                { _, hourOfDay, minute ->
                                    val pickedCal = Calendar.getInstance().apply {
                                        set(Calendar.HOUR_OF_DAY, hourOfDay)
                                        set(Calendar.MINUTE, minute)
                                    }
                                    val formatted = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
                                        .format(pickedCal.time)
                                        .uppercase(Locale.ENGLISH)
                                    if (!selectedTimes.contains(formatted) && selectedTimes.size < 8) {
                                        selectedTimes.add(formatted)
                                    }
                                },
                                cal.get(Calendar.HOUR_OF_DAY),
                                cal.get(Calendar.MINUTE),
                                false,
                            ).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("med_custom_time_button"),
                    ) {
                        Icon(Icons.Filled.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addCustomDosageTimeAction)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    availableTimes.forEach { timeSlot ->
                        val isSelected = selectedTimes.contains(timeSlot)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) {
                                    if (selectedTimes.size > 1) {
                                        selectedTimes.remove(timeSlot)
                                    }
                                } else if (selectedTimes.size < 8) {
                                    selectedTimes.add(timeSlot)
                                }
                            },
                            label = { Text(timeSlot) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                            modifier = Modifier.testTag("med_time_chip_$timeSlot"),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = instructions,
                onValueChange = { if (it.length <= 300) instructions = it },
                label = { Text(strings.medicationInstructionsLabel) },
                placeholder = { Text(strings.medicationInstructionsPlaceholder) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("med_instructions_input"),
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = strings.dosageRemindersToggleLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = { remindersEnabled = it },
                        modifier = Modifier.testTag("med_reminder_enabled_switch"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        if (name.isBlank() || dosage.isBlank() || selectedTimes.isEmpty()) {
                            onNotifyValidation()
                        } else {
                            onSave(
                                name.trim(),
                                dosage.trim(),
                                frequency,
                                selectedTimes.toList(),
                                instructions.trim(),
                                remindersEnabled,
                            )
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("save_medication_button"),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(strings.saveChanges)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
