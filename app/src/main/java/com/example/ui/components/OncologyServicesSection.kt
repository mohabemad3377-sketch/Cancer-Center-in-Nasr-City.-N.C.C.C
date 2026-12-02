package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.OncologyService
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.DigitalColorPrintManager

@Composable
fun OncologyServicesSection(
    onBookService: (departmentId: String) -> Unit,
    onNotifyMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current
    val printPreview = LocalColorPrintPreview.current
    var showAllServicesSheet by remember { mutableStateOf(false) }
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("oncology_services_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = strings.oncologyServicesTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = strings.oncologyServicesSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (printPreview != null) {
                            printPreview.previewClinicServicesDirectory(lang)
                        } else {
                            val launched = DigitalColorPrintManager.printClinicServicesDirectory(context, lang)
                            onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                        }
                    },
                    modifier = Modifier.testTag("print_oncology_services_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = strings.printServicesGuideAction,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                TextButton(
                    onClick = {
                        selectedCategoryFilter = null
                        showAllServicesSheet = true
                    },
                    modifier = Modifier.testTag("view_all_oncology_services_button"),
                ) {
                    Text(if (lang == ClinicLanguage.AR) "كل الخدمات (٨)" else "All 8 Services")
                }
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 4.dp),
        ) {
            items(ClinicCatalog.oncologyServices, key = { it.id }) { service ->
                OncologyServiceShowcaseCard(
                    service = service,
                    lang = lang,
                    bookActionLabel = strings.bookServiceConsultAction,
                    onInspect = {
                        selectedCategoryFilter = service.categoryKey
                        showAllServicesSheet = true
                    },
                    onBook = { onBookService(service.departmentId) },
                )
            }
        }
    }

    if (showAllServicesSheet) {
        AllOncologyServicesSheet(
            initialCategoryFilter = selectedCategoryFilter,
            onDismiss = { showAllServicesSheet = false },
            onNotifyMessage = onNotifyMessage,
            onBookService = { deptId ->
                showAllServicesSheet = false
                onBookService(deptId)
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OncologyServiceShowcaseCard(
    service: OncologyService,
    lang: ClinicLanguage,
    bookActionLabel: String,
    onInspect: () -> Unit,
    onBook: () -> Unit,
) {
    val palette = servicePalette(service.categoryKey)
    val primaryTitle = if (lang == ClinicLanguage.AR) service.titleAr else service.titleEn
    val secondaryTitle = if (lang == ClinicLanguage.AR) service.titleEn else service.titleAr
    val primarySubtitle = if (lang == ClinicLanguage.AR) service.subtitleAr else service.subtitleEn
    val secondarySubtitle = if (lang == ClinicLanguage.AR) service.subtitleEn else service.subtitleAr
    val primaryHighlights = if (lang == ClinicLanguage.AR) service.highlightsAr else service.highlightsEn

    Surface(
        onClick = onInspect,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .width(292.dp)
            .testTag("oncology_service_card_${service.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top gradient header strip with category icon and bilingual badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                palette.containerColor,
                                palette.secondaryContainerColor,
                            )
                        )
                    )
                    .padding(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = serviceIcon(service.categoryKey),
                                contentDescription = primaryTitle,
                                tint = palette.onAccent,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                        ) {
                            Text(
                                text = "${service.badgeAr} • ${service.badgeEn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = primaryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = secondaryTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = primarySubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = secondarySubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    primaryHighlights.take(3).forEach { highlight ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        ) {
                            Text(
                                text = highlight,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onBook,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("book_service_${service.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = bookActionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accent,
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AllOncologyServicesSheet(
    initialCategoryFilter: String?,
    onDismiss: () -> Unit,
    onNotifyMessage: (String) -> Unit,
    onBookService: (departmentId: String) -> Unit,
) {
    val context = LocalContext.current
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeFilter by remember(initialCategoryFilter) { mutableStateOf(initialCategoryFilter) }

    val categoryOptions = remember(lang) {
        listOf(
            null to (if (lang == ClinicLanguage.AR) "الكل (٨)" else "All (8)"),
            "chemotherapy" to (if (lang == ClinicLanguage.AR) "الكيماوي" else "Chemo"),
            "radiotherapy" to (if (lang == ClinicLanguage.AR) "الإشعاعي" else "Radiation"),
            "immunotherapy" to (if (lang == ClinicLanguage.AR) "المناعي والجيني" else "Immuno & Genetics"),
            "surgical" to (if (lang == ClinicLanguage.AR) "الجراحة" else "Surgery"),
            "diagnostics" to (if (lang == ClinicLanguage.AR) "التشخيص و PET-CT" else "Pathology & PET-CT"),
            "palliative" to (if (lang == ClinicLanguage.AR) "التلطيفية" else "Palliative"),
        )
    }

    val filteredServices = remember(activeFilter) {
        if (activeFilter == null) {
            ClinicCatalog.oncologyServices
        } else {
            ClinicCatalog.oncologyServices.filter { it.categoryKey == activeFilter }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.oncologyServicesTitle,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${strings.clinicAbbreviation} • ${strings.oncologyServicesSubtitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val sheetPrintPreview = LocalColorPrintPreview.current
                IconButton(
                    onClick = {
                        if (sheetPrintPreview != null) {
                            sheetPrintPreview.previewClinicServicesDirectory(lang)
                        } else {
                            val launched = DigitalColorPrintManager.printClinicServicesDirectory(context, lang)
                            onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                        }
                    },
                    modifier = Modifier.testTag("sheet_print_services_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = strings.printServicesGuideAction,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.cancel,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            OfficialElectronicSignatureBanner(
                documentTitle = strings.oncologyServicesTitle,
                referenceId = "NCCC-SERVICES",
                compact = true,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categoryOptions.forEach { (key, label) ->
                    FilterChip(
                        selected = activeFilter == key,
                        onClick = { activeFilter = key },
                        label = { Text(label) },
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(filteredServices, key = { it.id }) { service ->
                    val palette = servicePalette(service.categoryKey)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(palette.containerColor),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = serviceIcon(service.categoryKey),
                                        contentDescription = service.titleEn,
                                        tint = palette.accent,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = service.titleAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = service.titleEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accent,
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.containerColor.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = service.descriptionAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = service.descriptionEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Text(
                                text = strings.serviceProtocolsLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                service.highlightsAr.zip(service.highlightsEn).forEach { (ar, en) ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = palette.accent,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = "$ar • $en",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = { onBookService(service.departmentId) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(strings.bookServiceConsultAction)
                            }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

private data class ServicePalette(
    val accent: Color,
    val onAccent: Color,
    val containerColor: Color,
    val secondaryContainerColor: Color,
)

@Composable
private fun servicePalette(categoryKey: String): ServicePalette {
    val scheme = MaterialTheme.colorScheme
    return when (categoryKey) {
        "chemotherapy" -> ServicePalette(
            accent = scheme.primary,
            onAccent = scheme.onPrimary,
            containerColor = scheme.primaryContainer,
            secondaryContainerColor = scheme.secondaryContainer.copy(alpha = 0.7f),
        )
        "radiotherapy" -> ServicePalette(
            accent = scheme.secondary,
            onAccent = scheme.onSecondary,
            containerColor = scheme.secondaryContainer,
            secondaryContainerColor = scheme.primaryContainer.copy(alpha = 0.65f),
        )
        "surgical" -> ServicePalette(
            accent = scheme.tertiary,
            onAccent = scheme.onTertiary,
            containerColor = scheme.tertiaryContainer,
            secondaryContainerColor = scheme.secondaryContainer.copy(alpha = 0.6f),
        )
        "immunotherapy" -> ServicePalette(
            accent = scheme.primary,
            onAccent = scheme.onPrimary,
            containerColor = scheme.primaryContainer.copy(alpha = 0.85f),
            secondaryContainerColor = scheme.tertiaryContainer.copy(alpha = 0.55f),
        )
        "diagnostics" -> ServicePalette(
            accent = scheme.secondary,
            onAccent = scheme.onSecondary,
            containerColor = scheme.secondaryContainer.copy(alpha = 0.9f),
            secondaryContainerColor = scheme.surfaceVariant,
        )
        else -> ServicePalette(
            accent = scheme.tertiary,
            onAccent = scheme.onTertiary,
            containerColor = scheme.tertiaryContainer.copy(alpha = 0.85f),
            secondaryContainerColor = scheme.primaryContainer.copy(alpha = 0.5f),
        )
    }
}

private fun serviceIcon(categoryKey: String): ImageVector {
    return when (categoryKey) {
        "chemotherapy" -> Icons.Filled.Medication
        "radiotherapy" -> Icons.Filled.Flare
        "immunotherapy" -> Icons.Filled.Biotech
        "surgical" -> Icons.Filled.MedicalServices
        "diagnostics" -> Icons.Filled.Science
        "palliative" -> Icons.Filled.Favorite
        else -> Icons.Filled.LocalHospital
    }
}
