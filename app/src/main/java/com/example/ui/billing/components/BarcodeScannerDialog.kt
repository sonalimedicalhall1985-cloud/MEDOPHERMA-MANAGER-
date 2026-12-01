package com.example.ui.billing.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.billing.LocalizedStrings
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

private class ScanDebounceTracker {
    var lastCode: String = ""
    var lastTimestampMs: Long = 0L
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerDialog(
    pendingUnknownBarcode: String?,
    continuousScanEnabled: Boolean,
    lastScannedFeedback: String?,
    strings: LocalizedStrings,
    onContinuousScanChange: (Boolean) -> Unit,
    onBarcodeDetected: (String) -> Unit,
    onAddNewFromBarcode: (String) -> Unit,
    onRetryScan: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val extendedColors = LocalSonaliColors.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var requestedOnce by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var manualBarcode by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !requestedOnce) {
            requestedOnce = true
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val currentPendingUnknown by rememberUpdatedState(pendingUnknownBarcode)
    val currentOnDetected by rememberUpdatedState(onBarcodeDetected)
    val debounceTracker = remember { ScanDebounceTracker() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .testTag("barcode_scanner_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
                    // Header bar: Title, Continuous Scan toggle, Torch, Close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = null,
                                tint = extendedColors.priceHighlight,
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = strings.scannerTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = extendedColors.inputWellBg,
                                border = BorderStroke(1.dp, extendedColors.cardBorder),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onContinuousScanChange(!continuousScanEnabled) }
                                    .testTag("scanner_continuous_toggle"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                                ) {
                                    Text(
                                        text = strings.continuousScanLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Switch(
                                        checked = continuousScanEnabled,
                                        onCheckedChange = onContinuousScanChange,
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = extendedColors.brightAddText,
                                            checkedTrackColor = extendedColors.priceHighlight,
                                        ),
                                    )
                                }
                            }

                            if (hasCameraPermission) {
                                IconButton(
                                    onClick = { torchEnabled = !torchEnabled },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("scanner_torch_button"),
                                ) {
                                    Icon(
                                        imageVector = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                        contentDescription = strings.torchToggleCd,
                                        tint = if (torchEnabled) extendedColors.warningAccent else extendedColors.mutedLabel,
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("scanner_close_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.cancel,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    // Camera Viewfinder OR Permission Fallback
                    ScannerViewfinderBox(
                        hasCameraPermission = hasCameraPermission,
                        torchEnabled = torchEnabled,
                        pendingUnknownBarcode = pendingUnknownBarcode,
                        lastScannedFeedback = lastScannedFeedback,
                        strings = strings,
                        onRawBarcodeDetected = { code ->
                            if (currentPendingUnknown != null) return@ScannerViewfinderBox
                            val now = System.currentTimeMillis()
                            if (code == debounceTracker.lastCode && (now - debounceTracker.lastTimestampMs) < 1500L) {
                                return@ScannerViewfinderBox
                            }
                            debounceTracker.lastCode = code
                            debounceTracker.lastTimestampMs = now
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentOnDetected(code)
                        },
                        onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        onOpenSettings = {
                            val settingsIntent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null),
                            )
                            runCatching { context.startActivity(settingsIntent) }
                        },
                        onAddNewFromBarcode = onAddNewFromBarcode,
                        onScanAgain = {
                            debounceTracker.lastCode = ""
                            onRetryScan()
                        },
                    )

                    // Manual Barcode Entry Fallback / Quick Counter Input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = manualBarcode,
                            onValueChange = { manualBarcode = it },
                            label = { Text(strings.manualBarcodeLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = extendedColors.inputWellBg,
                                unfocusedContainerColor = extendedColors.inputWellBg,
                                focusedBorderColor = extendedColors.priceHighlight,
                                unfocusedBorderColor = extendedColors.cardBorder,
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    val code = manualBarcode.trim()
                                    if (code.isNotEmpty()) {
                                        manualBarcode = ""
                                        onBarcodeDetected(code)
                                    }
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manual_barcode_input"),
                        )

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                val code = manualBarcode.trim()
                                if (code.isNotEmpty()) {
                                    manualBarcode = ""
                                    onBarcodeDetected(code)
                                }
                            },
                            enabled = manualBarcode.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extendedColors.brightAddBg,
                                contentColor = extendedColors.brightAddText,
                                disabledContainerColor = extendedColors.brightAddDisabledBg,
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("manual_barcode_submit_btn"),
                        ) {
                            Text(
                                text = strings.manualBarcodeApply,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
        }
    }
}

@Composable
private fun ScannerViewfinderBox(
    hasCameraPermission: Boolean,
    torchEnabled: Boolean,
    pendingUnknownBarcode: String?,
    lastScannedFeedback: String?,
    strings: LocalizedStrings,
    onRawBarcodeDetected: (String) -> Unit,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddNewFromBarcode: (String) -> Unit,
    onScanAgain: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(310.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        if (hasCameraPermission) {
            CameraBarcodePreview(
                torchEnabled = torchEnabled,
                onRawBarcodeDetected = onRawBarcodeDetected,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("scanner_camera_preview"),
            )

            ScannerReticleOverlay(
                accentColor = extendedColors.priceHighlight,
                guideHint = strings.scannerGuideHint,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            CameraPermissionFallbackCard(
                strings = strings,
                onRequestPermission = onRequestPermission,
                onOpenSettings = onOpenSettings,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
            )
        }

        AnimatedVisibility(
            visible = !lastScannedFeedback.isNullOrBlank() && pendingUnknownBarcode == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp, start = 12.dp, end = 12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = extendedColors.brightAddBg,
                modifier = Modifier
                    .semantics(mergeDescendants = true) {}
                    .testTag("scanner_feedback_banner"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = extendedColors.brightAddText,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = lastScannedFeedback.orEmpty(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.brightAddText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !pendingUnknownBarcode.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .padding(14.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                UnknownBarcodeActionCard(
                    unknownCode = pendingUnknownBarcode.orEmpty(),
                    strings = strings,
                    onAddNew = { onAddNewFromBarcode(pendingUnknownBarcode.orEmpty()) },
                    onScanAgain = onScanAgain,
                )
            }
        }
    }
}

@Composable
private fun CameraBarcodePreview(
    torchEnabled: Boolean,
    onRawBarcodeDetected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentCallback by rememberUpdatedState(onRawBarcodeDetected)

    val cameraController = remember(context) {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
        }
    }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_ITF,
                Barcode.FORMAT_QR_CODE,
            )
            .build()
        BarcodeScanning.getClient(options)
    }

    LaunchedEffect(torchEnabled) {
        runCatching { cameraController.enableTorch(torchEnabled) }
    }

    DisposableEffect(lifecycleOwner, cameraController, barcodeScanner) {
        val executor = ContextCompat.getMainExecutor(context)
        val analyzer = MlKitAnalyzer(
            listOf(barcodeScanner),
            ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED,
            executor,
        ) { result ->
            val barcodes = result?.getValue(barcodeScanner)
            val raw = barcodes?.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue?.trim()
            if (!raw.isNullOrBlank()) {
                currentCallback(raw)
            }
        }
        runCatching {
            cameraController.setImageAnalysisAnalyzer(executor, analyzer)
            cameraController.bindToLifecycle(lifecycleOwner)
        }
        onDispose {
            runCatching { cameraController.clearImageAnalysisAnalyzer() }
            runCatching { cameraController.unbind() }
            runCatching { barcodeScanner.close() }
        }
    }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                scaleType = PreviewView.ScaleType.FILL_CENTER
                controller = cameraController
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun ScannerReticleOverlay(
    accentColor: Color,
    guideHint: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.44f))

            val boxWidth = size.width * 0.74f
            val boxHeight = size.height * 0.46f
            val left = (size.width - boxWidth) / 2f
            val top = (size.height - boxHeight) / 2f
            val corner = 18.dp.toPx()

            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(boxWidth, boxHeight),
                cornerRadius = CornerRadius(corner, corner),
                blendMode = BlendMode.Clear,
            )

            val bracketLen = 26.dp.toPx()
            val strokeW = 3.5.dp.toPx()
            val right = left + boxWidth
            val bottom = top + boxHeight

            // Top-left
            drawLine(accentColor, Offset(left, top + bracketLen), Offset(left, top), strokeW, StrokeCap.Round)
            drawLine(accentColor, Offset(left, top), Offset(left + bracketLen, top), strokeW, StrokeCap.Round)
            // Top-right
            drawLine(accentColor, Offset(right - bracketLen, top), Offset(right, top), strokeW, StrokeCap.Round)
            drawLine(accentColor, Offset(right, top), Offset(right, top + bracketLen), strokeW, StrokeCap.Round)
            // Bottom-left
            drawLine(accentColor, Offset(left, bottom - bracketLen), Offset(left, bottom), strokeW, StrokeCap.Round)
            drawLine(accentColor, Offset(left, bottom), Offset(left + bracketLen, bottom), strokeW, StrokeCap.Round)
            // Bottom-right
            drawLine(accentColor, Offset(right - bracketLen, bottom), Offset(right, bottom), strokeW, StrokeCap.Round)
            drawLine(accentColor, Offset(right, bottom), Offset(right, bottom - bracketLen), strokeW, StrokeCap.Round)

            // Center laser guide
            val midY = top + boxHeight / 2f
            drawLine(
                color = accentColor.copy(alpha = 0.8f),
                start = Offset(left + 16.dp.toPx(), midY),
                end = Offset(right - 16.dp.toPx(), midY),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.8f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = guideHint,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.inverseOnSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun CameraPermissionFallbackCard(
    strings: LocalizedStrings,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = modifier.testTag("scanner_permission_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = CircleShape,
                color = extendedColors.pillBackground,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = extendedColors.priceHighlight,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.cameraPermissionTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.cameraPermissionBody,
                style = MaterialTheme.typography.bodySmall,
                color = extendedColors.mutedLabel,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onRequestPermission,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("scanner_grant_permission_btn"),
                ) {
                    Text(strings.grantCameraPermissionAction, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenSettings,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("scanner_open_settings_btn"),
                ) {
                    Text(strings.openAppSettingsAction)
                }
            }
        }
    }
}

@Composable
private fun UnknownBarcodeActionCard(
    unknownCode: String,
    strings: LocalizedStrings,
    onAddNew: () -> Unit,
    onScanAgain: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, extendedColors.warningAccent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("unknown_barcode_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.unknownBarcodeTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = extendedColors.warningAccent,
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = extendedColors.pillBackground,
            ) {
                Text(
                    text = unknownCode,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("unknown_barcode_value"),
                )
            }
            Text(
                text = strings.unknownBarcodeBody(unknownCode),
                style = MaterialTheme.typography.bodySmall,
                color = extendedColors.mutedLabel,
                textAlign = TextAlign.Center,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onScanAgain,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("unknown_barcode_retry_btn"),
                ) {
                    Text(strings.scanAgainAction)
                }
                Button(
                    onClick = onAddNew,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("unknown_barcode_add_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(strings.addNewFromBarcodeAction, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
