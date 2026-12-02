package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Draw
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.DocumentSignature
import com.example.data.model.HealthRecord
import com.example.ui.components.DocumentSignatureSheet
import com.example.ui.components.MedicalPdfExportCard
import com.example.ui.components.SignedDocumentsGalleryCard
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.LocalColorPrintPreview
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.MedicalSummaryExportPayload
import com.example.ui.util.OfficialSignerRole
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun HealthRecordsScreen(
    recordsState: UiState<List<HealthRecord>>,
    isSubmitting: Boolean,
    onAddRecord: (
        visitDate: String,
        doctorName: String,
        specialty: String,
        diagnosis: String,
        treatmentNotes: String,
        medications: String,
        followUpDate: String,
        onDone: () -> Unit,
    ) -> Unit,
    onUpdateRecord: (
        recordId: String,
        visitDate: String,
        doctorName: String,
        specialty: String,
        diagnosis: String,
        treatmentNotes: String,
        medications: String,
        followUpDate: String,
        onDone: () -> Unit,
    ) -> Unit,
    onDeleteRecord: (String) -> Unit,
    pdfExportPayload: MedicalSummaryExportPayload? = null,
    onNotifyMessage: (String) -> Unit = {},
    documentSignaturesState: UiState<List<DocumentSignature>> = UiState.Success(emptyList()),
    defaultSignerName: String = "",
    defaultSignerRole: OfficialSignerRole = OfficialSignerRole.PATIENT_USER,
    sessionEmail: String = "",
    onSaveDocumentSignature: (
        documentId: String,
        documentType: String,
        documentTitle: String,
        signerName: String,
        signerRole: String,
        signatureImageBase64: String,
        tamperDigest: String,
        signedAtLabel: String,
        onDone: () -> Unit,
    ) -> Unit = { _, _, _, _, _, _, _, _, onDone -> onDone() },
    onDeleteDocumentSignature: (String) -> Unit = {},
) {
    val strings = LocalClinicStrings.current
    val context = LocalContext.current
    val printPreview = LocalColorPrintPreview.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedRecordForDetail by remember { mutableStateOf<HealthRecord?>(null) }
    var showFormSheet by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<HealthRecord?>(null) }
    var signingTarget by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    val allRecords = (recordsState as? UiState.Success)?.data.orEmpty()
    val filteredRecords = remember(allRecords, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allRecords
        } else {
            allRecords.filter { rec ->
                rec.diagnosis.contains(q, ignoreCase = true) ||
                    rec.doctorName.contains(q, ignoreCase = true) ||
                    rec.specialty.contains(q, ignoreCase = true) ||
                    rec.treatmentNotes.contains(q, ignoreCase = true) ||
                    rec.medications.contains(q, ignoreCase = true) ||
                    rec.visitDate.contains(q, ignoreCase = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = strings.healthRecordsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = strings.healthRecordsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (allRecords.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RecordStatCard(
                            label = strings.totalRecordsLabel,
                            value = allRecords.size.toString(),
                            modifier = Modifier.weight(1f),
                        )
                        RecordStatCard(
                            label = strings.latestVisitLabel,
                            value = allRecords.firstOrNull()?.visitDate.orEmpty().ifBlank { "—" },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                val effectivePayload = remember(pdfExportPayload, allRecords) {
                    pdfExportPayload ?: MedicalSummaryExportPayload(
                        patientName = "",
                        patientEmail = "",
                        profile = null,
                        appointments = emptyList(),
                        outpatientBookings = emptyList(),
                        committeeCases = emptyList(),
                        healthRecords = allRecords,
                        vitals = emptyList(),
                    )
                }
                MedicalPdfExportCard(
                    payload = effectivePayload,
                    onNotifyMessage = onNotifyMessage,
                )
            }

            item {
                SignedDocumentsGalleryCard(
                    signaturesState = documentSignaturesState,
                    onSignNewClick = {
                        signingTarget = Triple(
                            "medical_record_${System.currentTimeMillis()}",
                            DocumentSignature.TYPE_MEDICAL_RECORD,
                            strings.healthRecordsTitle,
                        )
                    },
                    onDeleteSignature = onDeleteDocumentSignature,
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchRecordsHint) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = strings.searchRecordsHint,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = strings.cancel,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .testTag("health_records_search_input"),
                )
            }

            when (recordsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 720.dp),
                        ) {
                            Text(
                                text = recordsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(18.dp),
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    if (filteredRecords.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 720.dp)
                                    .testTag("empty_health_records_card"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(58.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.MedicalInformation,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(30.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = strings.emptyRecordsTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = strings.emptyRecordsBody,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            editingRecord = null
                                            showFormSheet = true
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("empty_add_health_record_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.addHealthRecordAction)
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 720.dp)
                                    .testTag("treatment_timeline_header"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timeline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "${strings.treatmentTimelineSectionTitle} (${filteredRecords.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                        itemsIndexed(filteredRecords, key = { _, rec -> rec.id }) { index, record ->
                            HealthRecordTimelineRow(
                                isFirst = index == 0,
                                isLast = index == filteredRecords.lastIndex,
                                record = record,
                                onClick = { selectedRecordForDetail = record },
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingRecord = null
                showFormSheet = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_health_record_fab"),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = strings.addHealthRecordAction,
            )
        }
    }

    val detailRecord = selectedRecordForDetail
    if (detailRecord != null) {
        val patientNameForPrint = pdfExportPayload?.patientName.orEmpty().ifBlank { defaultSignerName }
        val patientEmailForPrint = pdfExportPayload?.patientEmail.orEmpty().ifBlank { sessionEmail }
        HealthRecordDetailSheet(
            record = detailRecord,
            onDismiss = { selectedRecordForDetail = null },
            onPrintRecord = {
                selectedRecordForDetail = null
                if (printPreview != null) {
                    printPreview.previewHealthRecord(
                        record = detailRecord,
                        patientName = patientNameForPrint,
                        patientEmail = patientEmailForPrint,
                    )
                } else {
                    val ok = DigitalColorPrintManager.printHealthRecord(
                        context = context,
                        record = detailRecord,
                        patientName = patientNameForPrint,
                        patientEmail = patientEmailForPrint,
                    )
                    if (!ok) onNotifyMessage(strings.printUnavailableMsg)
                }
            },
            onSignDocument = {
                selectedRecordForDetail = null
                signingTarget = Triple(
                    detailRecord.id.ifBlank { "rec_${detailRecord.visitDate}" },
                    DocumentSignature.TYPE_MEDICAL_RECORD,
                    "${detailRecord.diagnosis} (${detailRecord.visitDate})",
                )
            },
            onEdit = {
                selectedRecordForDetail = null
                editingRecord = detailRecord
                showFormSheet = true
            },
            onDelete = {
                selectedRecordForDetail = null
                onDeleteRecord(detailRecord.id)
            },
        )
    }

    val activeSignTarget = signingTarget
    if (activeSignTarget != null) {
        DocumentSignatureSheet(
            initialDocumentId = activeSignTarget.first,
            initialDocumentType = activeSignTarget.second,
            initialDocumentTitle = activeSignTarget.third,
            signerName = defaultSignerName,
            signerRole = defaultSignerRole,
            sessionEmail = sessionEmail,
            isSubmitting = isSubmitting,
            onDismiss = { signingTarget = null },
            onSaveSignature = onSaveDocumentSignature,
        )
    }

    if (showFormSheet) {
        val currentEditing = editingRecord
        HealthRecordFormSheet(
            existingRecord = currentEditing,
            isSubmitting = isSubmitting,
            onDismiss = {
                showFormSheet = false
                editingRecord = null
            },
            onSave = { visitDate, doctorName, specialty, diagnosis, treatmentNotes, medications, followUpDate ->
                if (currentEditing == null) {
                    onAddRecord(
                        visitDate,
                        doctorName,
                        specialty,
                        diagnosis,
                        treatmentNotes,
                        medications,
                        followUpDate,
                    ) {
                        showFormSheet = false
                    }
                } else {
                    onUpdateRecord(
                        currentEditing.id,
                        visitDate,
                        doctorName,
                        specialty,
                        diagnosis,
                        treatmentNotes,
                        medications,
                        followUpDate,
                    ) {
                        showFormSheet = false
                        editingRecord = null
                    }
                }
            },
        )
    }
}

@Composable
private fun RecordStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HealthRecordTimelineRow(
    isFirst: Boolean,
    isLast: Boolean,
    record: HealthRecord,
    onClick: () -> Unit,
) {
    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    val dotColor = if (isFirst) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Canvas(
            modifier = Modifier
                .width(18.dp)
                .fillMaxHeight(),
        ) {
            val cx = size.width / 2f
            val dotY = 28.dp.toPx().coerceAtMost(size.height / 2f)
            if (!isFirst) {
                drawLine(
                    color = lineColor,
                    start = Offset(cx, 0f),
                    end = Offset(cx, dotY - 7.dp.toPx()),
                    strokeWidth = 2.5.dp.toPx(),
                )
            }
            if (!isLast) {
                drawLine(
                    color = lineColor,
                    start = Offset(cx, dotY + 7.dp.toPx()),
                    end = Offset(cx, size.height),
                    strokeWidth = 2.5.dp.toPx(),
                )
            }
            drawCircle(
                color = dotColor.copy(alpha = 0.22f),
                radius = 8.dp.toPx(),
                center = Offset(cx, dotY),
            )
            drawCircle(
                color = dotColor,
                radius = 4.5.dp.toPx(),
                center = Offset(cx, dotY),
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            HealthRecordCard(
                record = record,
                onClick = onClick,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HealthRecordCard(
    record: HealthRecord,
    onClick: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("health_record_card_${record.id}"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = strings.visitDateLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = record.visitDate,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                if (record.followUpDate.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EventRepeat,
                                contentDescription = strings.followUpDateLabel,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = record.followUpDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }

            Text(
                text = record.diagnosis,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.MedicalServices,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (record.specialty.isNotBlank()) {
                        "${record.doctorName} • ${record.specialty}"
                    } else {
                        record.doctorName
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = strings.treatmentNotesLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = record.treatmentNotes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (record.medications.isNotBlank()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Medication,
                                contentDescription = strings.medicationsLabel,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = record.medications,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Text(
                text = strings.viewDetailsHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HealthRecordDetailSheet(
    record: HealthRecord,
    onDismiss: () -> Unit,
    onPrintRecord: () -> Unit,
    onSignDocument: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = strings.visitDateLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${strings.visitDateLabel}: ${record.visitDate}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            Text(
                text = record.diagnosis,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            DetailInfoBlock(
                icon = Icons.Filled.MedicalServices,
                label = strings.doctorNameLabel,
                value = if (record.specialty.isNotBlank()) {
                    "${record.doctorName} (${record.specialty})"
                } else {
                    record.doctorName
                },
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            DetailInfoBlock(
                icon = Icons.AutoMirrored.Filled.Notes,
                label = strings.treatmentNotesLabel,
                value = record.treatmentNotes,
            )

            if (record.medications.isNotBlank()) {
                DetailInfoBlock(
                    icon = Icons.Filled.Medication,
                    label = strings.medicationsLabel,
                    value = record.medications,
                )
            }

            if (record.followUpDate.isNotBlank()) {
                DetailInfoBlock(
                    icon = Icons.Filled.EventRepeat,
                    label = strings.followUpDateLabel,
                    value = record.followUpDate,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onPrintRecord,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("print_health_record_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.printHealthRecordAction,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = onSignDocument,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("sign_health_record_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Draw,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.signMedicalDocumentAction,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("delete_health_record_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.deleteRecordAction)
                }

                Button(
                    onClick = onEdit,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(50.dp)
                        .testTag("edit_health_record_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.editAction)
                }
            }
        }
    }
}

@Composable
private fun DetailInfoBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HealthRecordFormSheet(
    existingRecord: HealthRecord?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        visitDate: String,
        doctorName: String,
        specialty: String,
        diagnosis: String,
        treatmentNotes: String,
        medications: String,
        followUpDate: String,
    ) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
    }
    val defaultDoc = remember(lang) { ClinicCatalog.doctors.first() }

    var visitDate by remember { mutableStateOf(existingRecord?.visitDate ?: todayIso) }
    var doctorName by remember {
        mutableStateOf(
            existingRecord?.doctorName ?: if (lang == ClinicLanguage.AR) defaultDoc.nameAr else defaultDoc.nameEn
        )
    }
    var specialty by remember {
        mutableStateOf(
            existingRecord?.specialty ?: if (lang == ClinicLanguage.AR) defaultDoc.specialtyAr else defaultDoc.specialtyEn
        )
    }
    var diagnosis by remember { mutableStateOf(existingRecord?.diagnosis ?: "") }
    var treatmentNotes by remember { mutableStateOf(existingRecord?.treatmentNotes ?: "") }
    var medications by remember { mutableStateOf(existingRecord?.medications ?: "") }
    var followUpDate by remember { mutableStateOf(existingRecord?.followUpDate ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    var showVisitDatePicker by remember { mutableStateOf(false) }
    var showFollowUpDatePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (existingRecord == null) strings.newHealthRecordTitle else strings.editHealthRecordTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Visit Date picker trigger
            OutlinedButton(
                onClick = { showVisitDatePicker = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("record_visit_date_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = strings.visitDateLabel,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("${strings.visitDateLabel}: $visitDate")
            }

            // Quick doctor chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClinicCatalog.doctors, key = { it.id }) { doc ->
                    val docDisplay = if (lang == ClinicLanguage.AR) doc.nameAr else doc.nameEn
                    val specDisplay = if (lang == ClinicLanguage.AR) doc.specialtyAr else doc.specialtyEn
                    FilterChip(
                        selected = doctorName == docDisplay,
                        onClick = {
                            doctorName = docDisplay
                            specialty = specDisplay
                        },
                        label = { Text(docDisplay) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }

            OutlinedTextField(
                value = doctorName,
                onValueChange = { if (it.length <= 120) doctorName = it },
                label = { Text(strings.doctorNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("record_doctor_input"),
            )

            OutlinedTextField(
                value = specialty,
                onValueChange = { if (it.length <= 80) specialty = it },
                label = { Text(strings.specialtyLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("record_specialty_input"),
            )

            OutlinedTextField(
                value = diagnosis,
                onValueChange = {
                    if (it.length <= 250) {
                        diagnosis = it
                        validationError = null
                    }
                },
                label = { Text(strings.diagnosisLabel) },
                placeholder = { Text(strings.diagnosisPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("record_diagnosis_input"),
            )

            OutlinedTextField(
                value = treatmentNotes,
                onValueChange = {
                    if (it.length <= 1000) {
                        treatmentNotes = it
                        validationError = null
                    }
                },
                label = { Text(strings.treatmentNotesLabel) },
                placeholder = { Text(strings.treatmentNotesPlaceholder) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("record_treatment_notes_input"),
            )

            OutlinedTextField(
                value = medications,
                onValueChange = { if (it.length <= 400) medications = it },
                label = { Text(strings.medicationsLabel) },
                placeholder = { Text(strings.medicationsPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("record_medications_input"),
            )

            OutlinedButton(
                onClick = { showFollowUpDatePicker = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("record_followup_date_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.EventRepeat,
                    contentDescription = strings.followUpDateLabel,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (followUpDate.isBlank()) strings.followUpDateLabel else "${strings.followUpDateLabel}: $followUpDate"
                )
            }

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Text(strings.cancel)
                }

                Button(
                    onClick = {
                        if (visitDate.isBlank() || doctorName.isBlank() || diagnosis.isBlank() || treatmentNotes.isBlank()) {
                            validationError = strings.recordValidationMsg
                        } else {
                            onSave(
                                visitDate,
                                doctorName,
                                specialty,
                                diagnosis,
                                treatmentNotes,
                                medications,
                                followUpDate,
                            )
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("save_health_record_button"),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(strings.saveRecordAction, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showVisitDatePicker) {
        RecordDatePickerDialog(
            initialIsoDate = visitDate,
            allowFutureDates = false,
            onDismiss = { showVisitDatePicker = false },
            onConfirmDate = { picked ->
                visitDate = picked
                showVisitDatePicker = false
            },
        )
    }

    if (showFollowUpDatePicker) {
        RecordDatePickerDialog(
            initialIsoDate = followUpDate.ifBlank { todayIso },
            allowFutureDates = true,
            onDismiss = { showFollowUpDatePicker = false },
            onConfirmDate = { picked ->
                followUpDate = picked
                showFollowUpDatePicker = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordDatePickerDialog(
    initialIsoDate: String,
    allowFutureDates: Boolean,
    onDismiss: () -> Unit,
    onConfirmDate: (String) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val todayUtcEnd = remember {
        val localCal = Calendar.getInstance()
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(localCal.get(Calendar.YEAR), localCal.get(Calendar.MONTH), localCal.get(Calendar.DAY_OF_MONTH))
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis - 1L
    }
    val initialMillis = remember(initialIsoDate) {
        runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(initialIsoDate)?.time
        }.getOrNull() ?: System.currentTimeMillis()
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return allowFutureDates || utcTimeMillis <= todayUtcEnd
            }
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        onConfirmDate(fmt.format(Date(millis)))
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(strings.confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}
