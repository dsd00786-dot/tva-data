package com.techvehicle.app.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.techvehicle.app.R
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.util.concurrent.TimeUnit

@Composable
fun EngineCameraScanner(
    framingHint: String,
    capturedBitmap: Bitmap?,
    isAnalyzing: Boolean,
    onFrameCapturedAndScan: (Bitmap) -> Unit,
    onRetake: () -> Unit,
    onReanalyzeCaptured: () -> Unit,
    onPickFromGalleryFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current

    var hasCameraPermission by remember {
        mutableStateOf(isCameraPermissionGranted(context))
    }
    var permissionRequestedOnce by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequestedOnce = true
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasCameraPermission = isCameraPermissionGranted(context)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("engine_camera_scanner_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        when {
            capturedBitmap != null -> {
                CapturedEngineFrameView(
                    bitmap = capturedBitmap,
                    isAnalyzing = isAnalyzing,
                    onRetake = onRetake,
                    onReanalyze = onReanalyzeCaptured
                )
            }

            !hasCameraPermission -> {
                CameraPermissionGateView(
                    wasDeniedBefore = permissionRequestedOnce,
                    onRequestPermission = {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onPickGallery = onPickFromGalleryFallback
                )
            }

            else -> {
                LiveCameraViewfinder(
                    framingHint = framingHint,
                    isAnalyzing = isAnalyzing,
                    onBitmapCaptured = onFrameCapturedAndScan,
                    onPickGallery = onPickFromGalleryFallback
                )
            }
        }
    }
}

@Composable
private fun CameraPermissionGateView(
    wasDeniedBefore: Boolean,
    onRequestPermission: () -> Unit,
    onPickGallery: () -> Unit
) {
    val tvaColors = LocalTvaColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        tvaColors.headerBg,
                        tvaColors.headerBg.copy(alpha = 0.94f)
                    )
                )
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = tvaColors.accentAmber.copy(alpha = 0.18f),
            shape = CircleShape,
            modifier = Modifier.size(60.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = tvaColors.accentAmber,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Text(
            text = stringResource(R.string.camera_permission_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = tvaColors.headerContent,
            textAlign = TextAlign.Center
        )

        Text(
            text = stringResource(R.string.camera_permission_rationale),
            style = MaterialTheme.typography.bodySmall,
            color = tvaColors.headerSubtle,
            textAlign = TextAlign.Center
        )

        if (wasDeniedBefore) {
            Surface(
                color = tvaColors.warningSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Camera permission is currently off. Tap below to allow access, or select an existing engine bay photo from your gallery.",
                    style = MaterialTheme.typography.labelSmall,
                    color = tvaColors.warning,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Button(
            onClick = onRequestPermission,
            colors = ButtonDefaults.buttonColors(
                containerColor = tvaColors.accentAmber,
                contentColor = tvaColors.onAccentAmber
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .semantics(mergeDescendants = true) {}
                .testTag("grant_camera_permission_button")
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.camera_grant_permission),
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton(
            onClick = onPickGallery,
            border = BorderStroke(1.dp, tvaColors.headerSubtle.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = tvaColors.headerContent),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("camera_fallback_gallery_button")
        ) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Or Select Engine Photo from Gallery")
        }
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun LiveCameraViewfinder(
    framingHint: String,
    isAnalyzing: Boolean,
    onBitmapCaptured: (Bitmap) -> Unit,
    onPickGallery: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val tvaColors = LocalTvaColors.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }

    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }

    var preferBackLens by rememberSaveable { mutableStateOf(true) }
    var hasMultipleCameras by remember { mutableStateOf(false) }
    var cameraUnavailable by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var isCapturingFrame by remember { mutableStateOf(false) }
    var captureErrorText by remember { mutableStateOf<String?>(null) }
    var focusTapNormalized by remember { mutableStateOf<Offset?>(null) }

    LaunchedEffect(context) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener(
            {
                runCatching { future.get() }
                    .onSuccess { provider -> cameraProvider = provider }
                    .onFailure { cameraUnavailable = true }
            },
            mainExecutor
        )
    }

    DisposableEffect(lifecycleOwner, cameraProvider, preferBackLens) {
        val provider = cameraProvider
        if (provider != null) {
            runCatching {
                val hasBack = runCatching {
                    provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                }.getOrDefault(false)
                val hasFront = runCatching {
                    provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                }.getOrDefault(false)

                hasMultipleCameras = hasBack && hasFront

                val selector = when {
                    preferBackLens && hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                    !preferBackLens && hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                    hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                    hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> null
                }

                if (selector == null) {
                    cameraUnavailable = true
                } else {
                    cameraUnavailable = false
                    provider.unbindAll()

                    val previewUseCase = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val captureUseCase = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    val boundCamera = provider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        previewUseCase,
                        captureUseCase
                    )

                    imageCapture = captureUseCase
                    activeCamera = boundCamera
                    torchEnabled = false

                    previewView.setOnTouchListener { view, event ->
                        if (event.action == MotionEvent.ACTION_UP && view.width > 0 && view.height > 0) {
                            val point = previewView.meteringPointFactory.createPoint(event.x, event.y)
                            val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF)
                                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                .build()
                            boundCamera.cameraControl.startFocusAndMetering(action)
                            focusTapNormalized = Offset(
                                x = (event.x / view.width).coerceIn(0.1f, 0.9f),
                                y = (event.y / view.height).coerceIn(0.1f, 0.9f)
                            )
                        }
                        true
                    }
                }
            }.onFailure {
                cameraUnavailable = true
            }
        }

        onDispose {
            runCatching { cameraProvider?.unbindAll() }
        }
    }

    if (cameraUnavailable) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(tvaColors.headerBg)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = null,
                tint = tvaColors.accentAmber,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = "No Camera Sensor Detected on This Device",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = tvaColors.headerContent
            )
            Text(
                text = "You can still run Gemini AI Engine Defect Analysis by choosing an engine bay photo from your device gallery.",
                style = MaterialTheme.typography.bodySmall,
                color = tvaColors.headerSubtle,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onPickGallery,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tvaColors.accentAmber,
                    contentColor = tvaColors.onAccentAmber
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("no_camera_gallery_button")
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Choose Engine Photo from Gallery", fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(tvaColors.headerBg)
                .testTag("camera_live_preview_box")
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            EngineScannerHudOverlay(
                accentColor = tvaColors.accentAmber,
                scanActive = isCapturingFrame || isAnalyzing,
                focusTapNormalized = focusTapNormalized
            )

            // Top HUD status pill + Torch / Lens controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = tvaColors.headerBg.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.camera_hud_alignment_hint),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.accentAmber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val hasFlash = activeCamera?.cameraInfo?.hasFlashUnit() == true
                    if (hasFlash) {
                        FilledIconButton(
                            onClick = {
                                val next = !torchEnabled
                                torchEnabled = next
                                activeCamera?.cameraControl?.enableTorch(next)
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (torchEnabled) tvaColors.accentAmber else tvaColors.headerBg.copy(alpha = 0.78f),
                                contentColor = if (torchEnabled) tvaColors.onAccentAmber else tvaColors.headerContent
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("camera_torch_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                contentDescription = stringResource(R.string.camera_torch_desc)
                            )
                        }
                    }

                    if (hasMultipleCameras) {
                        FilledIconButton(
                            onClick = { preferBackLens = !preferBackLens },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = tvaColors.headerBg.copy(alpha = 0.78f),
                                contentColor = tvaColors.headerContent
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("camera_switch_lens_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cameraswitch,
                                contentDescription = stringResource(R.string.camera_switch_lens_desc)
                            )
                        }
                    }
                }
            }

            // Bottom framing hint inside viewfinder
            Surface(
                color = tvaColors.headerBg.copy(alpha = 0.80f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = framingHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = tvaColors.headerContent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (captureErrorText != null) {
                Text(
                    text = captureErrorText ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = tvaColors.danger
                )
            }

            Button(
                onClick = {
                    val capture = imageCapture ?: return@Button
                    if (isCapturingFrame) return@Button
                    isCapturingFrame = true
                    captureErrorText = null

                    capture.takePicture(
                        mainExecutor,
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(image: ImageProxy) {
                                val bitmap = runCatching {
                                    imageProxyToUprightBitmap(image)
                                }.getOrNull()
                                isCapturingFrame = false
                                if (bitmap != null) {
                                    onBitmapCaptured(bitmap)
                                } else {
                                    captureErrorText = "Unable to decode camera frame. Please retry or use Gallery."
                                }
                            }

                            override fun onError(exception: ImageCaptureException) {
                                isCapturingFrame = false
                                captureErrorText = "Camera capture failed (${exception.message ?: "error"}). Try again or pick from Gallery."
                            }
                        }
                    )
                },
                enabled = !isCapturingFrame && !isAnalyzing && imageCapture != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tvaColors.accentAmber,
                    contentColor = tvaColors.onAccentAmber
                ),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .semantics(mergeDescendants = true) {}
                    .testTag("camera_capture_scan_button")
            ) {
                if (isCapturingFrame || isAnalyzing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = tvaColors.onAccentAmber
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Capturing & Running Gemini Vision...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.camera_capture_and_scan),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CapturedEngineFrameView(
    bitmap: Bitmap,
    isAnalyzing: Boolean,
    onRetake: () -> Unit,
    onReanalyze: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(tvaColors.headerBg)
        ) {
            Image(
                bitmap = imageBitmap,
                contentDescription = "Captured engine component scan frame",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            EngineScannerHudOverlay(
                accentColor = if (isAnalyzing) tvaColors.accentAmber else tvaColors.success,
                scanActive = isAnalyzing,
                focusTapNormalized = null
            )

            Surface(
                color = tvaColors.headerBg.copy(alpha = 0.85f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = if (isAnalyzing) "ANALYZING ENGINE COMPONENT..." else "ENGINE FRAME LOCKED",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isAnalyzing) tvaColors.accentAmber else tvaColors.success,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRetake,
                enabled = !isAnalyzing,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("camera_retake_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.camera_retake_photo))
            }

            Button(
                onClick = onReanalyze,
                enabled = !isAnalyzing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tvaColors.accentAmber,
                    contentColor = tvaColors.onAccentAmber
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("camera_reanalyze_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Re-Scan Frame", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EngineScannerHudOverlay(
    accentColor: Color,
    scanActive: Boolean,
    focusTapNormalized: Offset?
) {
    val infiniteTransition = rememberInfiniteTransition(label = "engine_hud_scan")
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanline_y"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val padX = size.width * 0.10f
        val padY = size.height * 0.15f
        val left = padX
        val right = size.width - padX
        val top = padY
        val bottom = size.height - padY
        val cornerLen = (size.minDimension * 0.11f).coerceAtLeast(20f)
        val stroke = 3.dp.toPx()

        // Top-Left Bracket
        drawLine(accentColor, Offset(left, top), Offset(left + cornerLen, top), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(accentColor, Offset(left, top), Offset(left, top + cornerLen), strokeWidth = stroke, cap = StrokeCap.Round)

        // Top-Right Bracket
        drawLine(accentColor, Offset(right, top), Offset(right - cornerLen, top), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(accentColor, Offset(right, top), Offset(right, top + cornerLen), strokeWidth = stroke, cap = StrokeCap.Round)

        // Bottom-Left Bracket
        drawLine(accentColor, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(accentColor, Offset(left, bottom), Offset(left, bottom - cornerLen), strokeWidth = stroke, cap = StrokeCap.Round)

        // Bottom-Right Bracket
        drawLine(accentColor, Offset(right, bottom), Offset(right - cornerLen, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(accentColor, Offset(right, bottom), Offset(right, bottom - cornerLen), strokeWidth = stroke, cap = StrokeCap.Round)

        // Subtle center reticle crosshair
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val cross = 8.dp.toPx()
        drawLine(accentColor.copy(alpha = 0.55f), Offset(cx - cross, cy), Offset(cx + cross, cy), strokeWidth = 1.5.dp.toPx())
        drawLine(accentColor.copy(alpha = 0.55f), Offset(cx, cy - cross), Offset(cx, cy + cross), strokeWidth = 1.5.dp.toPx())

        if (focusTapNormalized != null) {
            val fx = size.width * focusTapNormalized.x
            val fy = size.height * focusTapNormalized.y
            drawCircle(
                color = accentColor,
                radius = 18.dp.toPx(),
                center = Offset(fx, fy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }

        if (scanActive) {
            val scanY = size.height * scanProgress
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        accentColor,
                        Color.Transparent
                    ),
                    startX = left,
                    endX = right
                ),
                start = Offset(left, scanY),
                end = Offset(right, scanY),
                strokeWidth = 3.dp.toPx()
            )
        }
    }
}

private fun isCameraPermissionGranted(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
}

private fun imageProxyToUprightBitmap(image: ImageProxy): Bitmap {
    try {
        val rawBitmap = image.toBitmap()
        val rotation = image.imageInfo.rotationDegrees
        return if (rotation != 0) {
            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
            Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
        } else {
            rawBitmap
        }
    } finally {
        image.close()
    }
}
