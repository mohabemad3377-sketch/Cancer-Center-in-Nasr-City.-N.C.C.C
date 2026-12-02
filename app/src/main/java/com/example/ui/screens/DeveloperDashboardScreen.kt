package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppReleaseConfig
import com.example.data.model.RegistrationRequest
import com.example.ui.components.ApkDownloadCard
import com.example.ui.components.OfficialElectronicSignatureBanner
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.ApkShareManager
import com.example.ui.util.OfficialSignatureSeal
import com.example.ui.util.OfficialSignerRole
import com.example.ui.util.PhotoCodec
import com.example.ui.util.RemoteUrlVerificationResult
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch

private data class PhotoInspectTarget(
    val title: String,
    val subtitle: String,
    val bitmap: ImageBitmap,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperDashboardScreen(
    isDeveloperReviewer: Boolean,
    allRequestsState: UiState<List<RegistrationRequest>>,
    ownRequestState: UiState<RegistrationRequest?>,
    latestAppRelease: AppReleaseConfig? = null,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onReviewDecision: (requestId: String, approve: Boolean, reviewNote: String) -> Unit,
    onPublishAppRelease: (versionName: String, apkDownloadUrl: String, sha256Checksum: String, releaseNotes: String) -> Unit = { _, _, _, _ -> },
    onNotifyMessage: (String) -> Unit = {},
    onSubmitOwnProfileForReview: () -> Unit,
    onOpenProfileForResubmit: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current

    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var inspectedPhoto by remember { mutableStateOf<PhotoInspectTarget?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.developerDashboardTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.developerDashboardSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("developer_dashboard_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cancel,
                        )
                    }
                },
                actions = {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Text(
                            text = strings.clinicAbbreviation,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                windowInsets = WindowInsets(0.dp),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (!isDeveloperReviewer) {
            MemberSelfVerificationView(
                ownRequestState = ownRequestState,
                isSubmitting = isSubmitting,
                onSubmitOwnProfileForReview = onSubmitOwnProfileForReview,
                onOpenProfileForResubmit = onOpenProfileForResubmit,
                onInspectPhoto = { title, subtitle, bitmap ->
                    inspectedPhoto = PhotoInspectTarget(title, subtitle, bitmap)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        } else {
            val requests = (allRequestsState as? UiState.Success)?.data.orEmpty()
            val pendingCount = requests.count { it.status == RegistrationRequest.STATUS_PENDING }
            val approvedCount = requests.count { it.status == RegistrationRequest.STATUS_APPROVED }
            val rejectedCount = requests.count { it.status == RegistrationRequest.STATUS_REJECTED }

            val filteredRequests = remember(requests, searchQuery, statusFilter) {
                val query = searchQuery.trim().lowercase()
                requests.filter { req ->
                    val matchesStatus = statusFilter == null || req.status == statusFilter
                    val matchesQuery = query.isBlank() ||
                        req.fullName.lowercase().contains(query) ||
                        req.nationalId.lowercase().contains(query) ||
                        req.email.lowercase().contains(query) ||
                        req.phone.lowercase().contains(query)
                    matchesStatus && matchesQuery
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // KPI summary header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QueueMetricPill(
                            label = strings.statusPending,
                            count = pendingCount,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        QueueMetricPill(
                            label = strings.statusApproved,
                            count = approvedCount,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        QueueMetricPill(
                            label = strings.statusRejected,
                            count = rejectedCount,
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                item {
                    DeveloperApkReleasePublisherCard(
                        latestAppRelease = latestAppRelease,
                        isSubmitting = isSubmitting,
                        onPublishRelease = onPublishAppRelease,
                        onNotifyMessage = onNotifyMessage,
                    )
                }

                // Search bar + filter chips
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    if (lang == ClinicLanguage.AR) {
                                        "ابحث بالاسم أو الرقم القومي أو البريد أو الهاتف..."
                                    } else {
                                        "Search by name, National ID, email, or phone..."
                                    }
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = strings.clearSearchContentDesc,
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("developer_dashboard_search_input"),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = statusFilter == null,
                                onClick = { statusFilter = null },
                                label = { Text("${strings.allSpecialties} (${requests.size})") },
                            )
                            FilterChip(
                                selected = statusFilter == RegistrationRequest.STATUS_PENDING,
                                onClick = { statusFilter = RegistrationRequest.STATUS_PENDING },
                                label = { Text("${strings.statusPending} ($pendingCount)") },
                            )
                            FilterChip(
                                selected = statusFilter == RegistrationRequest.STATUS_APPROVED,
                                onClick = { statusFilter = RegistrationRequest.STATUS_APPROVED },
                                label = { Text("${strings.statusApproved} ($approvedCount)") },
                            )
                            FilterChip(
                                selected = statusFilter == RegistrationRequest.STATUS_REJECTED,
                                onClick = { statusFilter = RegistrationRequest.STATUS_REJECTED },
                                label = { Text("${strings.statusRejected} ($rejectedCount)") },
                            )
                        }
                    }
                }

                when (allRequestsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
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
                                    .widthIn(max = 760.dp),
                            ) {
                                Text(
                                    text = allRequestsState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(18.dp),
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (filteredRequests.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 760.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AdminPanelSettings,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp),
                                        )
                                        Text(
                                            text = strings.emptyQueueTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            text = strings.emptyQueueBody,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filteredRequests, key = { it.id }) { req ->
                                DeveloperReviewRequestCard(
                                    request = req,
                                    isSubmitting = isSubmitting,
                                    onInspectPhoto = { title, subtitle, bitmap ->
                                        inspectedPhoto = PhotoInspectTarget(title, subtitle, bitmap)
                                    },
                                    onApprove = { note ->
                                        onReviewDecision(req.id, true, note)
                                    },
                                    onReject = { note ->
                                        onReviewDecision(req.id, false, note)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val activeZoomTarget = inspectedPhoto
    if (activeZoomTarget != null) {
        Dialog(
            onDismissRequest = { inspectedPhoto = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 560.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeZoomTarget.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = activeZoomTarget.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { inspectedPhoto = null }) {
                            Icon(Icons.Filled.Close, contentDescription = strings.cancel)
                        }
                    }
                    Image(
                        bitmap = activeZoomTarget.bitmap,
                        contentDescription = activeZoomTarget.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                }
            }
        }
    }
}

@Composable
private fun QueueMetricPill(
    label: String,
    count: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DeveloperReviewRequestCard(
    request: RegistrationRequest,
    isSubmitting: Boolean,
    onInspectPhoto: (title: String, subtitle: String, bitmap: ImageBitmap) -> Unit,
    onApprove: (reviewNote: String) -> Unit,
    onReject: (reviewNote: String) -> Unit,
) {
    val strings = LocalClinicStrings.current
    var reviewNote by remember(request.id, request.reviewNote) { mutableStateOf(request.reviewNote) }
    var adminEsignConfirmed by remember(request.id) { mutableStateOf(false) }
    var showAdminEsignError by remember(request.id) { mutableStateOf(false) }

    val personalBitmap = remember(request.personalPhoto) {
        PhotoCodec.decodeBase64ToImageBitmap(request.personalPhoto)
    }
    val idFrontBitmap = remember(request.idFrontPhoto) {
        PhotoCodec.decodeBase64ToImageBitmap(request.idFrontPhoto)
    }
    val idBackBitmap = remember(request.idBackPhoto) {
        PhotoCodec.decodeBase64ToImageBitmap(request.idBackPhoto)
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .testTag("registration_request_card_${request.id}"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header row: selfie + name + status badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable(enabled = personalBitmap != null) {
                            if (personalBitmap != null) {
                                onInspectPhoto(strings.personalPhotoLabel, request.fullName, personalBitmap)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (personalBitmap != null) {
                        Image(
                            bitmap = personalBitmap,
                            contentDescription = strings.personalPhotoLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(
                            text = request.fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "M",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.fullName.ifBlank { "Member" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (request.personalPhotoVerified) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = strings.liveVerifiedBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                RegistrationStatusBadge(status = request.status)
            }

            // Applicant Details
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DetailIconRow(Icons.Filled.Badge, strings.nationalIdLabel, request.nationalId)
                    DetailIconRow(Icons.Filled.Phone, strings.phoneLabel, request.phone)
                    DetailIconRow(Icons.Filled.Email, strings.emailLabel, request.email)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${strings.bloodTypeLabel}: ${request.bloodType.ifBlank { "—" }} • ${strings.ageLabel}: ${request.age}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (request.insuranceProvider.isNotBlank()) {
                            Text(
                                text = request.insuranceProvider,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // Identity & National ID Photos Section
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.idVerificationPhotosTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.tapPhotoToInspectHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InspectablePhotoTile(
                        label = strings.personalPhotoLabel,
                        bitmap = personalBitmap,
                        testTag = "inspect_photo_${request.id}_personal",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (personalBitmap != null) {
                                onInspectPhoto(strings.personalPhotoLabel, request.fullName, personalBitmap)
                            }
                        },
                    )
                    InspectablePhotoTile(
                        label = strings.idFrontPhotoLabel,
                        bitmap = idFrontBitmap,
                        testTag = "inspect_photo_${request.id}_front",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (idFrontBitmap != null) {
                                onInspectPhoto(strings.idFrontPhotoLabel, request.nationalId, idFrontBitmap)
                            }
                        },
                    )
                    InspectablePhotoTile(
                        label = strings.idBackPhotoLabel,
                        bitmap = idBackBitmap,
                        testTag = "inspect_photo_${request.id}_back",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (idBackBitmap != null) {
                                onInspectPhoto(strings.idBackPhotoLabel, request.nationalId, idBackBitmap)
                            }
                        },
                    )
                }
            }

            if (request.reviewedBy.isNotBlank()) {
                Text(
                    text = "${strings.reviewedByLabel}: ${request.reviewedBy}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Reviewer note + Approve / Reject buttons
            OutlinedTextField(
                value = reviewNote,
                onValueChange = { if (it.length <= 350) reviewNote = it },
                label = { Text(strings.reviewNoteLabel) },
                placeholder = { Text(strings.reviewNotePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("review_note_input_${request.id}"),
            )

            // Admin / Staff Official Electronic Signature Confirmation
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (adminEsignConfirmed) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (showAdminEsignError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${OfficialSignerRole.ADMIN.displayLabel(strings)} / ${OfficialSignerRole.STAFF_EMPLOYEE.displayLabel(strings)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = strings.roleEsignAttestationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = adminEsignConfirmed,
                        onCheckedChange = {
                            adminEsignConfirmed = it
                            if (it) showAdminEsignError = false
                        },
                        modifier = Modifier.testTag("admin_confirm_esign_${request.id}"),
                    )
                }
            }

            if (showAdminEsignError) {
                Text(
                    text = strings.confirmEsignBeforePrintError,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (!adminEsignConfirmed) {
                            showAdminEsignError = true
                        } else {
                            val stamped = OfficialSignatureSeal.appendSignatureMetadataNote(
                                baseNotes = reviewNote,
                                documentType = "ADMIN_REVIEW_REJECT",
                                referenceKey = request.id,
                                timestamp = OfficialSignatureSeal.currentTimestampFormatted(),
                                hasPatientEsign = true,
                                isEmergency = false,
                                maxLen = 350,
                            )
                            onReject(stamped)
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("reject_request_${request.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.rejectRequestAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = {
                        if (!adminEsignConfirmed) {
                            showAdminEsignError = true
                        } else {
                            val stamped = OfficialSignatureSeal.appendSignatureMetadataNote(
                                baseNotes = reviewNote,
                                documentType = "ADMIN_REVIEW_APPROVE",
                                referenceKey = request.id,
                                timestamp = OfficialSignatureSeal.currentTimestampFormatted(),
                                hasPatientEsign = true,
                                isEmergency = false,
                                maxLen = 350,
                            )
                            onApprove(stamped)
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("approve_request_${request.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.approveRequestAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            OfficialElectronicSignatureBanner(
                documentTitle = "ADMIN / STAFF VERIFICATION",
                referenceId = request.id,
                compact = true,
            )
        }
    }
}

@Composable
private fun MemberSelfVerificationView(
    ownRequestState: UiState<RegistrationRequest?>,
    isSubmitting: Boolean,
    onSubmitOwnProfileForReview: () -> Unit,
    onOpenProfileForResubmit: () -> Unit,
    onInspectPhoto: (title: String, subtitle: String, bitmap: ImageBitmap) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    val ownReq = (ownRequestState as? UiState.Success)?.data

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.reviewerAccessRestrictedTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = strings.reviewerAccessRestrictedBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("own_registration_status_card"),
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
                        Text(
                            text = strings.membershipStatusTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (ownReq != null) {
                            RegistrationStatusBadge(status = ownReq.status)
                        }
                    }

                    if (ownRequestState is UiState.Loading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (ownReq == null) {
                        Text(
                            text = strings.mandatoryLoginSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onSubmitOwnProfileForReview,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("submit_own_verification_button"),
                        ) {
                            Text(strings.submitVerificationAction)
                        }
                    } else {
                        DetailIconRow(Icons.Filled.Badge, strings.nationalIdLabel, ownReq.nationalId)
                        DetailIconRow(Icons.Filled.Phone, strings.phoneLabel, ownReq.phone)
                        DetailIconRow(Icons.Filled.Email, strings.emailLabel, ownReq.email)

                        if (ownReq.reviewNote.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${strings.reviewNoteLabel}: ${ownReq.reviewNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        val personalBitmap = remember(ownReq.personalPhoto) {
                            PhotoCodec.decodeBase64ToImageBitmap(ownReq.personalPhoto)
                        }
                        val idFrontBitmap = remember(ownReq.idFrontPhoto) {
                            PhotoCodec.decodeBase64ToImageBitmap(ownReq.idFrontPhoto)
                        }
                        val idBackBitmap = remember(ownReq.idBackPhoto) {
                            PhotoCodec.decodeBase64ToImageBitmap(ownReq.idBackPhoto)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            InspectablePhotoTile(
                                label = strings.personalPhotoLabel,
                                bitmap = personalBitmap,
                                testTag = "own_photo_personal",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (personalBitmap != null) {
                                        onInspectPhoto(strings.personalPhotoLabel, ownReq.fullName, personalBitmap)
                                    }
                                },
                            )
                            InspectablePhotoTile(
                                label = strings.idFrontPhotoLabel,
                                bitmap = idFrontBitmap,
                                testTag = "own_photo_front",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (idFrontBitmap != null) {
                                        onInspectPhoto(strings.idFrontPhotoLabel, ownReq.nationalId, idFrontBitmap)
                                    }
                                },
                            )
                            InspectablePhotoTile(
                                label = strings.idBackPhotoLabel,
                                bitmap = idBackBitmap,
                                testTag = "own_photo_back",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (idBackBitmap != null) {
                                        onInspectPhoto(strings.idBackPhotoLabel, ownReq.nationalId, idBackBitmap)
                                    }
                                },
                            )
                        }

                        if (ownReq.status != RegistrationRequest.STATUS_APPROVED) {
                            OutlinedButton(
                                onClick = onOpenProfileForResubmit,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("resubmit_own_verification_button"),
                            ) {
                                Text(strings.resubmitVerificationAction)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RegistrationStatusBadge(status: String) {
    val strings = LocalClinicStrings.current
    val (label, containerColor, contentColor, icon) = when (status) {
        RegistrationRequest.STATUS_APPROVED -> QuadBadge(
            strings.statusApproved,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primary,
            Icons.Filled.CheckCircle,
        )
        RegistrationRequest.STATUS_REJECTED -> QuadBadge(
            strings.statusRejected,
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error,
            Icons.Filled.Cancel,
        )
        else -> QuadBadge(
            strings.statusPending,
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            Icons.Filled.HourglassTop,
        )
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )
        }
    }
}

private data class QuadBadge(
    val label: String,
    val containerColor: Color,
    val contentColor: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@Composable
private fun DetailIconRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun InspectablePhotoTile(
    label: String,
    bitmap: ImageBitmap?,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = bitmap != null,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
            .height(106.dp)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            if (bitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .clip(RoundedCornerShape(10.dp)),
                ) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .size(20.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.ZoomIn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Badge,
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DeveloperApkReleasePublisherCard(
    latestAppRelease: AppReleaseConfig?,
    isSubmitting: Boolean,
    onPublishRelease: (versionName: String, apkDownloadUrl: String, sha256Checksum: String, releaseNotes: String) -> Unit,
    onNotifyMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val strings = LocalClinicStrings.current
    val scope = rememberCoroutineScope()

    var versionName by remember(latestAppRelease?.versionName) {
        mutableStateOf(latestAppRelease?.versionName?.ifBlank { "1.0" } ?: "1.0")
    }
    var apkUrl by remember(latestAppRelease?.apkDownloadUrl) {
        mutableStateOf(latestAppRelease?.apkDownloadUrl.orEmpty())
    }
    var sha256 by remember(latestAppRelease?.sha256Checksum) {
        mutableStateOf(latestAppRelease?.sha256Checksum.orEmpty())
    }
    var releaseNotes by remember(latestAppRelease?.releaseNotes) {
        mutableStateOf(latestAppRelease?.releaseNotes.orEmpty())
    }
    var isVerifyingUrl by remember { mutableStateOf(false) }
    var verificationResult by remember { mutableStateOf<RemoteUrlVerificationResult?>(null) }

    LaunchedEffect(Unit) {
        val info = ApkShareManager.inspectInstalledApk(context)
        if (info != null) {
            if (sha256.isBlank()) sha256 = info.sha256Hex
            if (versionName == "1.0" && info.versionName.isNotBlank()) {
                versionName = info.versionName
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ApkDownloadCard(
            latestCloudRelease = latestAppRelease,
            onNotifyMessage = onNotifyMessage,
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("developer_publish_apk_card"),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = strings.apkPublishReleaseTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedTextField(
                    value = versionName,
                    onValueChange = { if (it.length <= 30) versionName = it },
                    label = { Text(strings.apkVersionLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("developer_apk_version_input"),
                )
                OutlinedTextField(
                    value = apkUrl,
                    onValueChange = {
                        if (it.length <= 450) {
                            apkUrl = it
                            verificationResult = null
                        }
                    },
                    label = { Text(strings.apkReleaseUrlLabel) },
                    placeholder = { Text(strings.apkReleaseUrlPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("developer_apk_url_input"),
                )
                verificationResult?.let { res ->
                    Text(
                        text = if (res.isReachable) {
                            String.format(strings.downloadLinkVerifiedFormat, res.httpCode, res.sizeFormatted)
                        } else {
                            String.format(strings.downloadLinkFailedFormat, res.httpCode, res.errorMessage)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (res.isReachable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                }
                OutlinedTextField(
                    value = sha256,
                    onValueChange = { if (it.length <= 100) sha256 = it },
                    label = { Text(strings.apkSha256Label) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = releaseNotes,
                    onValueChange = { if (it.length <= 400) releaseNotes = it },
                    label = { Text(strings.apkReleaseNotesLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val trimmed = apkUrl.trim()
                            if (!trimmed.startsWith("https://") || trimmed.length < 10) {
                                onNotifyMessage(strings.apkHttpsValidationMsg)
                            } else {
                                scope.launch {
                                    isVerifyingUrl = true
                                    verificationResult = ApkShareManager.verifyRemoteDownloadUrl(
                                        rawUrl = trimmed,
                                        requireHttps = true,
                                    )
                                    isVerifyingUrl = false
                                }
                            }
                        },
                        enabled = !isSubmitting && !isVerifyingUrl,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .heightIn(min = 48.dp)
                            .testTag("developer_verify_apk_url_button"),
                    ) {
                        Text(strings.verifyDownloadLinkAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = {
                            val trimmed = apkUrl.trim()
                            if (!trimmed.startsWith("https://") || trimmed.length < 10) {
                                onNotifyMessage(strings.apkHttpsValidationMsg)
                            } else {
                                onPublishRelease(versionName, trimmed, sha256, releaseNotes)
                            }
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .heightIn(min = 48.dp)
                            .testTag("developer_publish_apk_button"),
                    ) {
                        Text(strings.apkPublishReleaseAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
