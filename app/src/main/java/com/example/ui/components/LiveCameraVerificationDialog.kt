package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.theme.LiveScanningAmber
import com.example.ui.theme.LiveVerifiedGreen
import com.example.ui.util.PhotoCodec
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import kotlin.math.abs

data class LivePhotoCaptureResult(
    val base64: String,
    val verified: Boolean,
    val method: String,
    val capturedAtMillis: Long,
)

private enum class LivenessStage {
    SCANNING_FACE,
    AWAITING_HUMAN_ACTION,
    VERIFIED,
}

@Composable
fun LiveCameraVerificationDialog(
    onDismiss: () -> Unit,
    onCaptured: (LivePhotoCaptureResult) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = LocalClinicStrings.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var livenessStage by remember { mutableStateOf(LivenessStage.SCANNING_FACE) }
    var isCapturing by remember { mutableStateOf(false) }
    var captureError by remember { mutableStateOf<String?>(null) }
    var usingFrontCamera by remember { mutableStateOf(true) }
    var liveFramesSeen by remember { mutableIntStateOf(0) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column {
                            Text(
                                text = strings.liveCameraTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.liveCameraSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_live_camera_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.cancel,
                        )
                    }
                }

                if (!hasCameraPermission) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp),
                                )
                                Text(
                                    text = strings.cameraPermissionRequired,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                )
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("grant_camera_permission_button"),
                                ) {
                                    Text(strings.grantCameraPermission)
                                }
                            }
                        }
                    }
                } else {
                    // Live CameraX Preview + Oval Anti-Bot Guide
                    val guideColor by animateColorAsState(
                        targetValue = when (livenessStage) {
                            LivenessStage.SCANNING_FACE -> Color.White.copy(alpha = 0.85f)
                            LivenessStage.AWAITING_HUMAN_ACTION -> LiveScanningAmber
                            LivenessStage.VERIFIED -> LiveVerifiedGreen
                        },
                        label = "liveness_guide_color",
                    )

                    val previewView = remember(context) {
                        PreviewView(context).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        }
                    }

                    DisposableEffect(lifecycleOwner, hasCameraPermission) {
                        val cameraExecutor = Executors.newSingleThreadExecutor()
                        val detectorOptions = FaceDetectorOptions.Builder()
                            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                            .setMinFaceSize(0.22f)
                            .build()
                        val faceDetector = FaceDetection.getClient(detectorOptions)

                        var initialYaw: Float? = null
                        var initialPitch: Float? = null
                        var sawBlinkClosed = false
                        var sawEyeOpen = false
                        var sawSmile = false
                        var sawHeadMotion = false
                        var consecutiveFaceFrames = 0

                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        cameraProviderFuture.addListener(
                            {
                                val cameraProvider = runCatching { cameraProviderFuture.get() }.getOrNull()
                                    ?: return@addListener

                                val hasFront = runCatching {
                                    cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                                }.getOrDefault(false)
                                usingFrontCamera = hasFront
                                val selector = if (hasFront) {
                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                } else {
                                    CameraSelector.DEFAULT_BACK_CAMERA
                                }

                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }

                                val imageAnalysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()

                                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                    analyzeLivenessFrame(
                                        imageProxy = imageProxy,
                                        faceDetector = faceDetector,
                                        onFacesDetected = { faces ->
                                            liveFramesSeen += 1
                                            if (faces.size == 1) {
                                                val face = faces.first()
                                                consecutiveFaceFrames += 1
                                                val leftEye = face.leftEyeOpenProbability ?: -1f
                                                val rightEye = face.rightEyeOpenProbability ?: -1f
                                                val smile = face.smilingProbability ?: -1f

                                                if ((leftEye in 0f..0.40f) || (rightEye in 0f..0.40f)) {
                                                    sawBlinkClosed = true
                                                }
                                                if ((leftEye >= 0.65f) || (rightEye >= 0.65f)) {
                                                    sawEyeOpen = true
                                                }
                                                if (smile >= 0.65f) {
                                                    sawSmile = true
                                                }

                                                if (initialYaw == null) {
                                                    initialYaw = face.headEulerAngleY
                                                    initialPitch = face.headEulerAngleX
                                                } else {
                                                    val yawDelta = abs(face.headEulerAngleY - (initialYaw ?: 0f))
                                                    val pitchDelta = abs(face.headEulerAngleX - (initialPitch ?: 0f))
                                                    if (yawDelta >= 6.5f || pitchDelta >= 6.5f) {
                                                        sawHeadMotion = true
                                                    }
                                                }

                                                val blinked = sawBlinkClosed && sawEyeOpen
                                                val verifiedNow = consecutiveFaceFrames >= 4 &&
                                                    (blinked || sawSmile || sawHeadMotion)

                                                livenessStage = when {
                                                    livenessStage == LivenessStage.VERIFIED || verifiedNow ->
                                                        LivenessStage.VERIFIED
                                                    else -> LivenessStage.AWAITING_HUMAN_ACTION
                                                }
                                            } else {
                                                consecutiveFaceFrames = 0
                                                if (livenessStage != LivenessStage.VERIFIED) {
                                                    livenessStage = LivenessStage.SCANNING_FACE
                                                }
                                            }
                                        },
                                    )
                                }

                                runCatching {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        selector,
                                        preview,
                                        imageCapture,
                                        imageAnalysis,
                                    )
                                }.onFailure { err ->
                                    Log.e("LiveCamera", "Camera bind failed", err)
                                    captureError = err.localizedMessage ?: "Camera unavailable"
                                }
                            },
                            ContextCompat.getMainExecutor(context),
                        )

                        onDispose {
                            runCatching {
                                if (cameraProviderFuture.isDone) {
                                    cameraProviderFuture.get().unbindAll()
                                }
                            }
                            faceDetector.close()
                            cameraExecutor.shutdown()
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.Black),
                    ) {
                        AndroidView(
                            factory = { previewView },
                            modifier = Modifier.fillMaxSize(),
                        )

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val ovalW = size.width * 0.64f
                            val ovalH = size.height * 0.54f
                            val topLeft = Offset(
                                x = (size.width - ovalW) / 2f,
                                y = (size.height - ovalH) / 2f,
                            )
                            drawRoundRect(
                                color = guideColor,
                                topLeft = topLeft,
                                size = Size(ovalW, ovalH),
                                cornerRadius = CornerRadius(ovalW / 2f, ovalH / 2f),
                                style = Stroke(width = 6.dp.toPx()),
                            )
                        }

                        // Status Overlay Banner
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.68f),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = when (livenessStage) {
                                        LivenessStage.VERIFIED -> Icons.Filled.VerifiedUser
                                        else -> Icons.Filled.FaceRetouchingNatural
                                    },
                                    contentDescription = null,
                                    tint = guideColor,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = when (livenessStage) {
                                        LivenessStage.SCANNING_FACE -> strings.livenessScanningPrompt
                                        LivenessStage.AWAITING_HUMAN_ACTION -> strings.livenessActionPrompt
                                        LivenessStage.VERIFIED -> strings.livenessPassedPrompt
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                )
                            }
                        }

                        // Anti-Bot Badge at bottom of camera view
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.58f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(14.dp),
                        ) {
                            Text(
                                text = strings.livenessAntiBotNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    if (captureError != null) {
                        Text(
                            text = captureError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    // Capture button strictly gated by live liveness verification
                    val canCapture = livenessStage == LivenessStage.VERIFIED && !isCapturing
                    Button(
                        onClick = {
                            isCapturing = true
                            captureError = null
                            val mainExecutor = ContextCompat.getMainExecutor(context)
                            imageCapture.takePicture(
                                mainExecutor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val rotation = image.imageInfo.rotationDegrees
                                        val bitmap = runCatching { image.toBitmap() }.getOrNull()
                                        image.close()
                                        if (bitmap == null) {
                                            isCapturing = false
                                            captureError = "Unable to capture camera frame."
                                            return
                                        }
                                        scope.launch {
                                            val encoded = PhotoCodec.encodeBitmapToCompactBase64(
                                                bitmap = bitmap,
                                                rotationDegrees = rotation,
                                                mirrorHorizontal = usingFrontCamera,
                                            )
                                            if (!bitmap.isRecycled) bitmap.recycle()
                                            isCapturing = false
                                            if (!encoded.isNullOrBlank()) {
                                                onCaptured(
                                                    LivePhotoCaptureResult(
                                                        base64 = encoded,
                                                        verified = true,
                                                        method = "camerax_mlkit_liveness",
                                                        capturedAtMillis = System.currentTimeMillis(),
                                                    )
                                                )
                                            } else {
                                                captureError = "Failed to encode live photo."
                                            }
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        isCapturing = false
                                        captureError = exception.localizedMessage ?: "Capture failed"
                                    }
                                },
                            )
                        },
                        enabled = canCapture,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (livenessStage == LivenessStage.VERIFIED) {
                                LiveVerifiedGreen
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .height(54.dp)
                            .testTag("capture_live_photo_button"),
                    ) {
                        if (isCapturing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = if (livenessStage == LivenessStage.VERIFIED) {
                                    Icons.Filled.CheckCircle
                                } else {
                                    Icons.Filled.CameraAlt
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.captureLivePhotoAction,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
private fun analyzeLivenessFrame(
    imageProxy: ImageProxy,
    faceDetector: com.google.mlkit.vision.face.FaceDetector,
    onFacesDetected: (List<com.google.mlkit.vision.face.Face>) -> Unit,
) {
    val mediaImage = imageProxy.image
    if (mediaImage == null) {
        imageProxy.close()
        return
    }
    val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    faceDetector.process(inputImage)
        .addOnSuccessListener { faces ->
            onFacesDetected(faces)
        }
        .addOnFailureListener { err ->
            Log.w("LiveCamera", "Face detection frame error", err)
        }
        .addOnCompleteListener {
            imageProxy.close()
        }
}
