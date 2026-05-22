package com.example.ui

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.util.Size
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.theme.BiometricGreenTertiary
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun FaceCaptureCamera(
    modifier: Modifier = Modifier,
    title: String,
    onImageCaptured: (Uri) -> Unit,
    onBitmapProcessed: (Bitmap) -> Unit = {}
) {
    val context = LocalContext.current
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (cameraPermissionState.status.isGranted) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
            ) {
                // Main CameraX preview or layout
                CameraXPreviewView(
                    onImageCaptured = onImageCaptured,
                    onBitmapProcessed = onBitmapProcessed
                )
            }
        } else {
            // Permission and interactive simulation fallback
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.9f))
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Technology radar scanner animations
                BiometricScannerUIOverlay()

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "مطلوب إذن الكاميرا",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "يرجى منح إذن استخدام الكاميرا لتشغيل النظام أو بدء المحاكاة التلقائية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { cameraPermissionState.launchPermissionRequest() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("منح الإذن")
                        }

                        // Test Simulator fallback helper
                        Button(
                            onClick = {
                                // Simulate face image generation and process it
                                generateSimulatedFaceImage(context, onImageCaptured, onBitmapProcessed)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BiometricGreenTertiary)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("محاكاة التقاط الوجه", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CameraXPreviewView(
    onImageCaptured: (Uri) -> Unit,
    onBitmapProcessed: (Bitmap) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val preview = remember { Preview.Builder().build() }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraSelector = remember { CameraSelector.DEFAULT_FRONT_CAMERA }
    val previewView = remember { PreviewView(context) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val cameraProviderRef = remember { mutableStateOf<ProcessCameraProvider?>(null) }

    var isCapturing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            val cameraProviderProvider = ProcessCameraProvider.getInstance(context)
            cameraProviderProvider.addListener({
                try {
                    val cameraProvider = cameraProviderProvider.get()
                    cameraProviderRef.value = cameraProvider
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )
                    preview.setSurfaceProvider(previewView.surfaceProvider)
                } catch (e: Exception) {
                    android.util.Log.e("CameraView", "Failed to bind camera lifecycle", e)
                }
            }, ContextCompat.getMainExecutor(context))
        } catch (e: Exception) {
            android.util.Log.e("CameraView", "Failed to get camera provider", e)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                cameraProviderRef.value?.unbindAll()
                cameraExecutor.shutdown()
            } catch (e: Exception) {
                android.util.Log.e("CameraView", "Error releasing camera resources", e)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay Face target lines
        BiometricScannerUIOverlay()

        // Capture Controls floating action button overlaid at the bottom
        IconButton(
            onClick = {
                if (isCapturing) return@IconButton
                isCapturing = true
                val outputDir = context.cacheDir
                val file = File(outputDir, "capture_${System.currentTimeMillis()}.jpg")
                val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()

                imageCapture.takePicture(
                    outputOptions,
                    cameraExecutor,
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            isCapturing = false
                            val savedUri = Uri.fromFile(file)
                            onImageCaptured(savedUri)
                            
                            // Process bitmap inside view model matching using memory-safe downsampling
                            val options = android.graphics.BitmapFactory.Options().apply {
                                inJustDecodeBounds = true
                            }
                            android.graphics.BitmapFactory.decodeFile(file.absolutePath, options)
                            
                            val reqSize = 720
                            var inSampleSize = 1
                            if (options.outHeight > reqSize || options.outWidth > reqSize) {
                                val halfHeight = options.outHeight / 2
                                val halfWidth = options.outWidth / 2
                                while ((halfHeight / inSampleSize) >= reqSize && (halfWidth / inSampleSize) >= reqSize) {
                                    inSampleSize *= 2
                                }
                            }
                            
                            val decodeOptions = android.graphics.BitmapFactory.Options().apply {
                                inSampleSize = inSampleSize
                            }
                            val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
                            if (bitmap != null) {
                                val scaledBitmap = if (bitmap.width > reqSize || bitmap.height > reqSize) {
                                    val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
                                    val (newW, newH) = if (bitmap.width > bitmap.height) {
                                        Pair(reqSize, (reqSize / ratio).toInt())
                                    } else {
                                        Pair((reqSize * ratio).toInt(), reqSize)
                                    }
                                    val scaled = Bitmap.createScaledBitmap(bitmap, newW, newH, true)
                                    if (scaled != bitmap) {
                                        bitmap.recycle()
                                    }
                                    scaled
                                } else {
                                    bitmap
                                }
                                onBitmapProcessed(scaledBitmap)
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            isCapturing = false
                        }
                    }
                )
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.dp, BiometricGreenTertiary, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Capture",
                tint = Color.Black,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

// Draw a beautiful tech-inspired biometric grid scanning overlay
@Composable
fun BiometricScannerUIOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarScanner")
    
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ScanLine"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Central focus circle representing Face-ID targeting zone
        val radius = (width.coerceAtMost(height) * 0.35f) * pulseScale
        val centerX = width / 2f
        val centerY = height / 2f

        val pathPaint = Paint().apply {
            color = Color(0x3300E676).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }
        
        val strokePaintForBox = Paint().apply {
            color = Color(0xFF00E676).toArgb() // Biometric emerald green
            style = Paint.Style.STROKE
            strokeWidth = 7f
            isAntiAlias = true
        }

        // Draw targeted oval face boundary
        drawContext.canvas.nativeCanvas.drawOval(
            centerX - (radius * 0.85f),
            centerY - (radius * 1.15f),
            centerX + (radius * 0.85f),
            centerY + (radius * 1.15f),
            pathPaint
        )

        // Draw HUD Bracket Corners
        val bracketLen = 40f
        val boxOffsetW = radius * 0.85f
        val boxOffsetH = radius * 1.15f

        // Top Left Bracket
        drawContext.canvas.nativeCanvas.drawLine(centerX - boxOffsetW, centerY - boxOffsetH, centerX - boxOffsetW + bracketLen, centerY - boxOffsetH, strokePaintForBox)
        drawContext.canvas.nativeCanvas.drawLine(centerX - boxOffsetW, centerY - boxOffsetH, centerX - boxOffsetW, centerY - boxOffsetH + bracketLen, strokePaintForBox)

        // Top Right Bracket
        drawContext.canvas.nativeCanvas.drawLine(centerX + boxOffsetW, centerY - boxOffsetH, centerX + boxOffsetW - bracketLen, centerY - boxOffsetH, strokePaintForBox)
        drawContext.canvas.nativeCanvas.drawLine(centerX + boxOffsetW, centerY - boxOffsetH, centerX + boxOffsetW, centerY - boxOffsetH + bracketLen, strokePaintForBox)

        // Bottom Left Bracket
        drawContext.canvas.nativeCanvas.drawLine(centerX - boxOffsetW, centerY + boxOffsetH, centerX - boxOffsetW + bracketLen, centerY + boxOffsetH, strokePaintForBox)
        drawContext.canvas.nativeCanvas.drawLine(centerX - boxOffsetW, centerY + boxOffsetH, centerX - boxOffsetW, centerY + boxOffsetH - bracketLen, strokePaintForBox)

        // Bottom Right Bracket
        drawContext.canvas.nativeCanvas.drawLine(centerX + boxOffsetW, centerY + boxOffsetH, centerX + boxOffsetW - bracketLen, centerY + boxOffsetH, strokePaintForBox)
        drawContext.canvas.nativeCanvas.drawLine(centerX + boxOffsetW, centerY + boxOffsetH, centerX + boxOffsetW, centerY + boxOffsetH - bracketLen, strokePaintForBox)

        // Sweeping Laser Scan horizontal pointer
        val laserY = height * scanLineY
        val laserPaint = Paint().apply {
            color = Color(0xFFFF3D00).toArgb() // Warning cyber red laser
            strokeWidth = 6f
            isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawLine(centerX - boxOffsetW, laserY, centerX + boxOffsetW, laserY, laserPaint)
    }
}

// Generate realistic mock face image to allow emulator testing without real camera
fun generateSimulatedFaceImage(
    context: Context,
    onImageCaptured: (Uri) -> Unit,
    onBitmapProcessed: (Bitmap) -> Unit
) {
    // Dynamically draw a stylized human face onto a local bitmap and save it!
    val bitmap = Bitmap.createBitmap(300, 300, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    
    val bgPaint = Paint().apply { color = 0xFF1E1E2E.toInt() }
    canvas.drawRect(Rect(0, 0, 300, 300), bgPaint)

    // Draw stylized head
    val headPaint = Paint().apply { color = 0xFFFFCC80.toInt() }
    canvas.drawCircle(150f, 130f, 75f, headPaint)

    // Eyes
    val eyePaint = Paint().apply { color = 0xFF3E2723.toInt() }
    canvas.drawCircle(120f, 115f, 10f, eyePaint)
    canvas.drawCircle(180f, 115f, 10f, eyePaint)

    // Nose
    val nosePaint = Paint().apply { color = 0xFFFFA726.toInt() }
    canvas.drawRect(144f, 115f, 156f, 150f, nosePaint)

    // Smile
    val mouthPaint = Paint().apply { color = 0xFFE65100.toInt(); strokeWidth = 5f; style = Paint.Style.STROKE }
    canvas.drawArc(115f, 140f, 185f, 180f, 0f, 180f, false, mouthPaint)

    // Save mock image file
    val file = File(context.cacheDir, "mock_face_${System.currentTimeMillis()}.jpg")
    ContextCompat.getMainExecutor(context).execute {
        try {
            val fos = java.io.FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            fos.close()
            
            onImageCaptured(Uri.fromFile(file))
            onBitmapProcessed(bitmap)
        } catch (e: Exception) {
            // Handle error
        }
    }
}
