package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.Camera
import com.agendaqr.destinations.domain.QrAsset
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

@Composable
internal fun CameraQrCaptureOverlay(
    onQr: (QrAsset) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val scanSession = remember { QrScanSession() }
    var detected by remember { mutableStateOf(false) }
    var detectionToken by remember { mutableStateOf<Any?>(null) }

    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FluentTheme.colors.background.solid.base),
        ) {
            if (!detected) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CameraPreviewWithAnalysis(
                        lifecycleOwner = lifecycleOwner,
                        analysisExecutor = analysisExecutor,
                        onFrame = { proxy ->
                            val luminance = planeY(proxy)
                            val content = QrFrameAnalyzer.decodeLuminance(
                                y = luminance,
                                width = proxy.width,
                                height = proxy.height,
                                rotationDegrees = proxy.imageInfo.rotationDegrees,
                            )
                            val emitted = scanSession.onFrame(content)
                            if (emitted != null) {
                                val asset = assetFromFrame(proxy, emitted)
                                detected = true
                                detectionToken = Any()
                                onQr(asset)
                            }
                            proxy
                        },
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier.size(200.dp).background(FluentTheme.colors.control.default),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(imageVector = Icons.Regular.Camera, contentDescription = null)
                        }
                        Text(
                            text = if (detected) AppStrings.CodigoQrDetectado else AppStrings.EncuadreElCodigoQr,
                            style = FluentTheme.typography.caption,
                            color = FluentTheme.colors.text.text.secondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .semantics { if (detected) liveRegion = LiveRegionMode.Polite },
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.buttonSemantics(AppStrings.Volver, onClick = onDismiss),
                    ) {
                        Text(text = AppStrings.Volver)
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewWithAnalysis(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    analysisExecutor: java.util.concurrent.Executor,
    onFrame: (ImageProxy) -> ImageProxy?,
) {
    val context = LocalContext.current
    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }

    LaunchedEffect(onFrame) {
        val provider = suspendCancellableCoroutine<ProcessCameraProvider> { continuation ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener(
                {
                    runCatching { future.get() }
                        .onSuccess { continuation.resumeWith(Result.success(it)) }
                        .onFailure { continuation.resumeWith(Result.failure(it)) }
                },
                ContextCompat.getMainExecutor(context),
            )
        }
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        analysis.setAnalyzer(analysisExecutor) { proxy ->
            val result = onFrame(proxy)
            if (result != null) result.close()
        }
        try {
            provider.unbindAll()
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                analysis,
            )
        } catch (_: Exception) {
        }
    }

    androidx.compose.ui.viewinterop.AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize(),
    )
}

internal fun assetFromFrame(proxy: ImageProxy, content: String): QrAsset {
    val bitmap = runCatching { proxy.toGrayscaleBitmap() }.getOrNull()
    return if (bitmap != null) {
        val rotated = rotateBitmap(bitmap, proxy.imageInfo.rotationDegrees)
        val bytes = ByteArrayOutputStream().also {
            rotated.compress(Bitmap.CompressFormat.PNG, 100, it)
        }.toByteArray()
        QrAsset(
            encoded = Base64.encodeToString(bytes, Base64.NO_WRAP),
            mimeType = "image/png",
            content = content,
        )
    } else {
        QrAsset(encoded = "", mimeType = "image/png", content = content)
    }
}

private fun ImageProxy.toGrayscaleBitmap(): Bitmap {
    val y = planeY(this)
    val argb = IntArray(width * height) { i ->
        val v = y[i].toInt() and 0xFF
        (0xFF shl 24) or (v shl 16) or (v shl 8) or v
    }
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        setPixels(argb, 0, width, 0, 0, width, height)
    }
}

private fun rotateBitmap(bitmap: Bitmap, degrees: Int): Bitmap {
    if (degrees % 360 == 0) return bitmap
    val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

@Composable
internal fun CameraQrEntry(
    onOpen: () -> Unit,
    cellPresentation: Boolean = false,
    showDivider: Boolean = false,
) {
    val context = LocalContext.current
    var permissionError by rememberSaveable { mutableStateOf<UserFacingError?>(null) }
    var requestedBefore by rememberSaveable { mutableStateOf(false) }
    var permanentlyDenied by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val action = cameraPermissionAction(
            granted = granted,
            previouslyRequested = requestedBefore,
            shouldShowRationale = runCatching {
                (context as? android.app.Activity)
                    ?.let { androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA) }
            }.getOrNull() ?: true,
        )
        requestedBefore = true
        when (action) {
            CameraPermissionAction.Open -> {
                permissionError = null
                permanentlyDenied = false
                onOpen()
            }
            CameraPermissionAction.OpenSettings -> {
                permanentlyDenied = true
                permissionError = userFacingError(
                    SecurityException("camera permission denied"),
                    ErrorFlow.CameraPermission,
                )
            }
            CameraPermissionAction.AskAgain -> {
                permanentlyDenied = false
                permissionError = userFacingError(
                    SecurityException("camera permission denied"),
                    ErrorFlow.CameraPermission,
                )
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        permissionError?.let { error ->
            val actionLabel = if (permanentlyDenied) AppStrings.AbrirAjustes else error.action.label
            val onAction = {
                if (permanentlyDenied) {
                    val intent = android.content.Intent(
                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        android.net.Uri.fromParts("package", context.packageName, null),
                    )
                    ExternalFlowGates.tracker.markLaunch()
                    runCatching { context.startActivity(intent) }
                    Unit
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
            InfoBar(
                title = { Text(text = error.what + "\n" + error.dataStatus) },
                message = { Text(text = "") },
                action = {
                    Button(
                        onClick = onAction,
                        modifier = Modifier.buttonSemantics(actionLabel, onClick = onAction),
                    ) {
                        Text(text = actionLabel)
                    }
                },
                closeAction = {
                    Button(
                        onClick = { permissionError = null },
                        modifier = Modifier.buttonSemantics(AppStrings.Cerrar, onClick = { permissionError = null }),
                    ) {
                        Text(text = AppStrings.Cerrar)
                    }
                },
            )
        }
        val requestCamera = {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) onOpen() else permissionLauncher.launch(Manifest.permission.CAMERA)
        }
        if (cellPresentation) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = requestCamera)
                    .semantics {
                        contentDescription = AppStrings.Camara
                        text = AnnotatedString(AppStrings.Camara)
                        role = Role.Button
                        onClick(label = AppStrings.Camara) {
                            requestCamera()
                            true
                        }
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(imageVector = Icons.Regular.Camera, contentDescription = null)
                Column {
                    Text(text = AppStrings.Camara)
                    Text(text = AppStrings.PermisoCamaraContexto, style = FluentTheme.typography.caption)
                }
            }
        } else {
            Text(
                AppStrings.PermisoCamaraContexto,
                style = FluentTheme.typography.caption,
                color = FluentTheme.colors.text.text.secondary,
            )
            Button(
                onClick = requestCamera,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(text = AppStrings.Camara)
            }
        }
    }
}

private fun planeY(proxy: ImageProxy): ByteArray {
    val plane = proxy.planes[0]
    val buffer = plane.buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return if (plane.rowStride == proxy.width) {
        bytes
    } else {
        QrFrameAnalyzer.stripStride(bytes, proxy.width, proxy.height, plane.rowStride)
    }
}
