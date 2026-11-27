package mw.ac.must.fixedassets.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.awaitCancellation
import mw.ac.must.fixedassets.ui.theme.AppColors
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Live back-camera preview that reads barcodes and QR codes with ML Kit
 * (on-device, works offline). Calls [onCodeScanned] on the main thread with
 * the decoded text. The same code is not reported again within 2 seconds,
 * so a "not found" result does not loop.
 *
 * Asks for the CAMERA permission the first time it is shown.
 */
@Composable
fun CameraBarcodeScanner(
    onCodeScanned: (String) -> Unit,
    modifier: Modifier = Modifier,
    torchOn: Boolean = false,
) {
    // Android Studio previews have no camera: draw a dark placeholder there.
    if (LocalInspectionMode.current) {
        Box(modifier.background(AppColors.ScannerBg))
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    fun granted() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED

    var hasPermission by remember { mutableStateOf(granted()) }
    var askedOnce by remember { mutableStateOf(false) }
    /** Android won't show the dialog again ("Don't ask again" or refused twice): send people to Settings. */
    var blocked by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        askedOnce = true
        val activity = context.findActivity()
        blocked = !isGranted && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
    }

    // Coming back from Settings with access allowed: start the camera without another tap.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && !hasPermission && granted()) hasPermission = true
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (!hasPermission) {
        Box(
            modifier.background(AppColors.ScannerBg),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                Text(
                    text = when {
                        blocked -> "Camera access is turned off for this app. Turn it on in Settings to scan tags, or enter codes by hand."
                        askedOnce -> "Camera access was not allowed. Allow it to scan asset tags."
                        else -> "Camera access is needed to scan asset tags."
                    },
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                TextButton(
                    onClick = {
                        if (blocked) {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                ) {
                    Text(if (blocked) "Open Settings" else "Allow camera", color = Color.White)
                }
            }
        }
        return
    }

    CameraPreviewWithAnalysis(onCodeScanned = onCodeScanned, torchOn = torchOn, modifier = modifier)
}

@Composable
private fun CameraPreviewWithAnalysis(
    onCodeScanned: (String) -> Unit,
    torchOn: Boolean,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnCode by rememberUpdatedState(onCodeScanned)

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val analysisExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner: BarcodeScanner = remember { BarcodeScanning.getClient() }
    var camera by remember { mutableStateOf<Camera?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            barcodeScanner.close()
            analysisExecutor.shutdown()
        }
    }

    LaunchedEffect(lifecycleOwner) {
        val provider = ProcessCameraProvider.awaitInstance(context)
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also {
                it.setAnalyzer(analysisExecutor, BarcodeAnalyzer(barcodeScanner) { value ->
                    currentOnCode(value)
                })
            }
        try {
            provider.unbindAll()
            camera = provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                analysis,
            )
            awaitCancellation()
        } finally {
            camera = null
            provider.unbind(preview, analysis)
        }
    }

    LaunchedEffect(camera, torchOn) {
        camera?.let { cam ->
            if (cam.cameraInfo.hasFlashUnit()) cam.cameraControl.enableTorch(torchOn)
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

/** Runs ML Kit on each camera frame and reports the first readable code. */
private class BarcodeAnalyzer(
    private val scanner: BarcodeScanner,
    private val onCode: (String) -> Unit,
) : ImageAnalysis.Analyzer {

    private var lastValue: String? = null
    private var lastTime = 0L

    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        val mediaImage = image.image
        if (mediaImage == null) {
            image.close()
            return
        }
        val input = InputImage.fromMediaImage(mediaImage, image.imageInfo.rotationDegrees)
        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                // Success listeners run on the main thread.
                val value = barcodes.firstNotNullOfOrNull { b ->
                    b.rawValue?.trim()?.takeIf { it.isNotEmpty() }
                } ?: return@addOnSuccessListener
                val now = System.currentTimeMillis()
                if (value == lastValue && now - lastTime < 2_000) return@addOnSuccessListener
                lastValue = value
                lastTime = now
                onCode(value)
            }
            .addOnCompleteListener { image.close() }
    }
}
