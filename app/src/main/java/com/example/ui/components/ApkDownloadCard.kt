package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import com.example.data.model.AppReleaseConfig
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.ApkInspectionInfo
import com.example.ui.util.ApkShareManager
import com.example.ui.util.LocalApkHttpServer
import com.example.ui.util.QrBarcodeSecurityService
import com.example.ui.util.RemoteUrlVerificationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ApkDownloadCard(
    latestCloudRelease: AppReleaseConfig?,
    onNotifyMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val strings = LocalClinicStrings.current
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var apkInfo by remember { mutableStateOf<ApkInspectionInfo?>(null) }
    var activeLocalUrl by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var isVerifyingCloudUrl by remember { mutableStateOf(false) }
    var cloudVerificationResult by remember(latestCloudRelease?.apkDownloadUrl) {
        mutableStateOf<RemoteUrlVerificationResult?>(null)
    }
    var qrPreviewTargetUrl by remember { mutableStateOf<Pair<String, String>?>(null) }

    val localServer = remember { LocalApkHttpServer() }
    DisposableEffect(Unit) {
        onDispose { localServer.stop() }
    }

    LaunchedEffect(Unit) {
        apkInfo = ApkShareManager.inspectInstalledApk(context)
    }

    val saveApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessing = true
                val ok = ApkShareManager.writeApkToUri(context, uri)
                isProcessing = false
                onNotifyMessage(if (ok) strings.apkSavedSuccessMsg else strings.apkExportErrorMsg)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("apk_download_share_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary,
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Android,
                        contentDescription = strings.apkShareCardTitle,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.apkShareCardTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.apkShareCardSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Real Package Verification Metadata (from actual base.apk)
            val info = apkInfo
            if (info != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${strings.apkVersionLabel}: v${info.versionName} • ${info.sizeMbFormatted}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = info.fileName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "${strings.apkSha256Label}: ${info.sha256Hex.take(18)}…${info.sha256Hex.takeLast(12)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Optional Verified Cloud HTTPS Release published in Firestore
            if (latestCloudRelease != null && latestCloudRelease.apkDownloadUrl.startsWith("https://")) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apk_verified_cloud_release_box"),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDownload,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "${strings.apkCloudReleaseTitle} (v${latestCloudRelease.versionName})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                IconButton(
                                    onClick = {
                                        qrPreviewTargetUrl = strings.apkCloudReleaseTitle to latestCloudRelease.apkDownloadUrl
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("apk_cloud_qr_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.QrCode2,
                                        contentDescription = strings.showQrCodeAction,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(latestCloudRelease.apkDownloadUrl))
                                        onNotifyMessage(strings.apkLinkCopiedMsg)
                                    },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = strings.apkCopyLinkAction,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = latestCloudRelease.apkDownloadUrl,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (latestCloudRelease.releaseNotes.isNotBlank()) {
                            Text(
                                text = latestCloudRelease.releaseNotes,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        cloudVerificationResult?.let { res ->
                            Text(
                                text = if (res.isReachable) {
                                    String.format(strings.downloadLinkVerifiedFormat, res.httpCode, res.sizeFormatted)
                                } else {
                                    String.format(strings.downloadLinkFailedFormat, res.httpCode, res.errorMessage)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (res.isReachable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.testTag("apk_cloud_verification_status"),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        isVerifyingCloudUrl = true
                                        cloudVerificationResult = ApkShareManager.verifyRemoteDownloadUrl(
                                            rawUrl = latestCloudRelease.apkDownloadUrl,
                                            requireHttps = true,
                                        )
                                        isVerifyingCloudUrl = false
                                    }
                                },
                                enabled = !isVerifyingCloudUrl,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .heightIn(min = 48.dp)
                                    .testTag("apk_verify_cloud_link_button"),
                            ) {
                                Text(
                                    text = strings.verifyDownloadLinkAction,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Button(
                                onClick = {
                                    val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(latestCloudRelease.apkDownloadUrl))
                                    runCatching { context.startActivity(viewIntent) }
                                        .onFailure {
                                            clipboard.setText(AnnotatedString(latestCloudRelease.apkDownloadUrl))
                                            onNotifyMessage(strings.apkLinkCopiedMsg)
                                        }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.05f)
                                    .heightIn(min = 48.dp)
                                    .testTag("apk_cloud_download_button"),
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.apkCloudDownloadAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apk_cloud_release_pending_box"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = strings.cloudReleasePendingTitle,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = strings.cloudReleasePendingTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = strings.cloudReleasePendingBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Primary Real APK Export / Save Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            val shareIntent = ApkShareManager.createShareApkIntent(
                                context = context,
                                chooserTitle = strings.apkShareNowAction,
                            )
                            isProcessing = false
                            if (shareIntent != null) {
                                runCatching { context.startActivity(shareIntent) }
                                    .onFailure { onNotifyMessage(strings.apkExportErrorMsg) }
                            } else {
                                onNotifyMessage(strings.apkExportErrorMsg)
                            }
                        }
                    },
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("apk_share_real_button"),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.apkShareNowAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                OutlinedButton(
                    onClick = {
                        saveApkLauncher.launch(ApkShareManager.EXPORT_APK_FILENAME)
                    },
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(48.dp)
                        .testTag("apk_save_real_button"),
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.apkSaveToDownloadsAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            // Real Instant Local Wi-Fi HTTP Download Link Generator
            OutlinedButton(
                onClick = {
                    if (activeLocalUrl == null) {
                        localServer.start(
                            context = context,
                            scope = scope,
                            onStarted = { url -> activeLocalUrl = url },
                            onError = { err -> onNotifyMessage(err) },
                        )
                    } else {
                        localServer.stop()
                        activeLocalUrl = null
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("apk_wifi_link_toggle_button"),
            ) {
                Icon(
                    imageVector = if (activeLocalUrl == null) Icons.Filled.WifiTethering else Icons.Filled.StopCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (activeLocalUrl == null) strings.apkStartWifiLinkAction else strings.apkStopWifiLinkAction,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val currentWifiUrl = activeLocalUrl
            if (currentWifiUrl != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apk_active_wifi_link_box"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Link,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = strings.apkWifiLinkActiveLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Text(
                            text = currentWifiUrl,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(currentWifiUrl))
                                    onNotifyMessage(strings.apkLinkCopiedMsg)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("apk_copy_wifi_link_button"),
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.apkCopyLinkAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    qrPreviewTargetUrl = strings.apkWifiLinkActiveLabel to currentWifiUrl
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("apk_wifi_qr_button"),
                            ) {
                                Icon(Icons.Filled.QrCode2, contentDescription = strings.showQrCodeAction, modifier = Modifier.size(18.dp))
                            }
                            Button(
                                onClick = {
                                    val openIntent = Intent(Intent.ACTION_VIEW, Uri.parse(currentWifiUrl))
                                    runCatching { context.startActivity(openIntent) }
                                        .onFailure {
                                            clipboard.setText(AnnotatedString(currentWifiUrl))
                                            onNotifyMessage(strings.apkLinkCopiedMsg)
                                        }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("apk_open_wifi_link_button"),
                            ) {
                                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.apkCloudDownloadAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            Text(
                text = strings.crossDeviceCompatibilityNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("apk_real_compatibility_note"),
            )
        }
    }

    val qrTarget = qrPreviewTargetUrl
    if (qrTarget != null) {
        val qrBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = qrTarget.second) {
            value = withContext(Dispatchers.Default) {
                QrBarcodeSecurityService.generateQrCodeImageBitmap(qrTarget.second, sizePx = 360)
            }
        }
        AlertDialog(
            onDismissRequest = { qrPreviewTargetUrl = null },
            title = {
                Text(
                    text = qrTarget.first,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apk_trial_qr_dialog"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = strings.qrScanTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.size(220.dp),
                    ) {
                        val bmp = qrBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = qrTarget.first,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    Text(
                        text = qrTarget.second,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { qrPreviewTargetUrl = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.confirmText)
                }
            },
        )
    }
}
