package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.preferences.ClinicThemeMode
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.OfficialSignatureSeal
import kotlinx.coroutines.delay

@Composable
fun OfficialElectronicSignatureBanner(
    documentTitle: String,
    referenceId: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val strings = LocalClinicStrings.current
    var liveTimestamp by remember { mutableStateOf(OfficialSignatureSeal.currentTimestampFormatted()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000L)
            liveTimestamp = OfficialSignatureSeal.currentTimestampFormatted()
        }
    }

    val digest = remember(documentTitle, referenceId, liveTimestamp.take(16)) {
        OfficialSignatureSeal.computeTamperDigest(
            documentType = documentTitle,
            referenceId = referenceId,
            timestamp = liveTimestamp.take(16),
        )
    }

    if (compact) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = modifier
                .fillMaxWidth()
                .testTag("official_signature_compact_strip"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = strings.officialSignatureSealTitle,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.officialSignerName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$liveTimestamp • SHA-256: $digest",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            tonalElevation = 1.dp,
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .testTag("official_signature_seal_banner"),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = strings.officialSignatureSealTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.officialSignatureSealTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = strings.officialSignerName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "$liveTimestamp • $documentTitle",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "${strings.tamperProofStampLabel}: $digest",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Text(
                    text = strings.officialSignatureNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ThemeToggleChipButton(
    themeMode: ClinicThemeMode,
    isDarkActive: Boolean,
    onToggleThemeMode: (ClinicThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    val nextMode = if (isDarkActive) ClinicThemeMode.LIGHT else ClinicThemeMode.DARK
    val icon = when (themeMode) {
        ClinicThemeMode.DARK -> Icons.Filled.DarkMode
        ClinicThemeMode.LIGHT -> Icons.Filled.LightMode
        ClinicThemeMode.SYSTEM -> if (isDarkActive) Icons.Filled.DarkMode else Icons.Filled.BrightnessAuto
    }
    val label = if (isDarkActive) strings.themeLightLabel else strings.themeDarkLabel

    Surface(
        onClick = { onToggleThemeMode(nextMode) },
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("theme_quick_toggle_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = strings.appearanceToggleHint,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ThemeModeSelectorCard(
    themeMode: ClinicThemeMode,
    onSelectThemeMode: (ClinicThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("profile_theme_selector_card"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.DarkMode,
                    contentDescription = strings.themeSettingTitle,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = strings.themeSettingTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val options = listOf(
                    Triple(ClinicThemeMode.SYSTEM, strings.themeSystemLabel, Icons.Filled.BrightnessAuto),
                    Triple(ClinicThemeMode.LIGHT, strings.themeLightLabel, Icons.Filled.LightMode),
                    Triple(ClinicThemeMode.DARK, strings.themeDarkLabel, Icons.Filled.DarkMode),
                )
                options.forEach { (mode, label, icon) ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onSelectThemeMode(mode) },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_chip_${mode.name.lowercase()}"),
                    )
                }
            }
        }
    }
}

@Composable
fun OptionalEmergencySignatureSection(
    signatureState: SignaturePadState,
    isEmergencyOrUrgent: Boolean,
    wishToSign: Boolean,
    onToggleWishToSign: (Boolean) -> Unit,
    showMissingSignatureError: Boolean,
    referenceId: String,
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    val effectiveExpanded = isEmergencyOrUrgent || wishToSign
    val containerColor = if (isEmergencyOrUrgent) {
        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.48f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
    val borderColor = if (isEmergencyOrUrgent) {
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("patient_esign_section"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (isEmergencyOrUrgent) Icons.Filled.WarningAmber else Icons.Filled.Draw,
                        contentDescription = null,
                        tint = if (isEmergencyOrUrgent) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = strings.patientEsignSectionTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (isEmergencyOrUrgent) {
                                strings.patientEsignEmergencyRequiredHint
                            } else {
                                strings.patientEsignOptionalHint
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isEmergencyOrUrgent) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
                if (!isEmergencyOrUrgent) {
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = wishToSign,
                        onCheckedChange = onToggleWishToSign,
                        modifier = Modifier.testTag("patient_esign_optional_switch"),
                    )
                }
            }

            if (effectiveExpanded) {
                SignaturePadCanvas(
                    state = signatureState,
                    title = strings.patientEsignSectionTitle,
                    hint = strings.signaturePadHint,
                    clearLabel = strings.clearSignatureAction,
                    canvasTag = "patient_signature_canvas",
                )
            }

            if (showMissingSignatureError) {
                Text(
                    text = strings.patientEsignMissingError,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            OfficialElectronicSignatureBanner(
                documentTitle = strings.patientEsignSectionTitle,
                referenceId = referenceId,
                compact = true,
            )
        }
    }
}
